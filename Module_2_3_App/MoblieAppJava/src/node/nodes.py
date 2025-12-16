from typing import List, Optional
import logging 
import datetime
from src.state.rag_state import RAGState
from src.retrieval_enhancer.query_enhancer import QueryEnhancer
from langchain_core.documents import Document
from langchain_core.tools import Tool
from langchain_core.messages import HumanMessage, SystemMessage, AIMessage
from langchain_core.prompts import ChatPromptTemplate, MessagesPlaceholder, PromptTemplate
from langgraph.prebuilt import create_react_agent
from langchain_community.utilities import WikipediaAPIWrapper
from langchain_community.tools.wikipedia.tool import WikipediaQueryRun
from src.vectorstore.vectorstore import AdvancedVectorStore
from langchain_core.output_parsers import StrOutputParser
from langchain_community.tools import DuckDuckGoSearchRun

logger = logging.getLogger(__name__) 

class RAGNodes:
    def __init__(self, vector_store: AdvancedVectorStore, llm, enhancer: Optional[QueryEnhancer] = None):
        self.vector_store = vector_store
        self.llm = llm
        self.enhancer = enhancer
        self._agent = None
        self._no_tools_agent = None
        
        self.rewrite_prompt = ChatPromptTemplate.from_messages([
            MessagesPlaceholder(variable_name="chat_history"),
            ("user", "Bạn là trợ lý tư vấn tuyển sinh. Dựa trên lịch sử tư vấn, hãy tạo một câu hỏi độc lập (standalone) từ câu hỏi mới nhất của thí sinh để tra cứu thông tin. Chỉ trả về câu hỏi đó."),
            ("user", "{question}")
        ])
        self.rewrite_chain = self.rewrite_prompt | self.llm
        
        grading_prompt_template = """Bạn là một chuyên gia tuyển sinh. 
        Hãy đánh giá xem các tài liệu sau đây có chứa thông tin để trả lời cho câu hỏi của thí sinh không.
        Chỉ trả lời "yes" (nếu liên quan) hoặc "no" (nếu không liên quan).

        Câu hỏi: {question}
        
        Tài liệu:
        {documents}
        """
        self.grading_prompt = PromptTemplate.from_template(grading_prompt_template)
        
        self.grading_chain = self.grading_prompt | self.llm | StrOutputParser()

    def rewrite_question(self, state: RAGState) -> dict:
        question = state.question
        chat_history = state.chat_history

        if not chat_history:
            return {"standalone_question": question, "chat_history": chat_history}

        messages = []
        for msg in chat_history:
            if msg.get("role") == "user":
                messages.append(HumanMessage(content=msg.get("content", "")))
            elif msg.get("role") == "assistant":
                messages.append(AIMessage(content=msg.get("content", "")))

        response = self.rewrite_chain.invoke({
            "chat_history": messages,
            "question": question
        })
        
        standalone_question = response.content
        print(f"--- Standalone Question: {standalone_question} ---")
        return {"standalone_question": standalone_question, "chat_history": chat_history}

    def retrieve_docs(self, state: RAGState) -> dict:
        
        query = state.standalone_question 
        print(f"--- Retrieving docs for: {query} ---")

        if self.enhancer:
            enhanced_queries = self.enhancer.get_enhanced_queries(query, use_expansion=True)
        else:
            enhanced_queries = [query]
        
        all_docs: List[Document] = []
        seen = set()
        for q in enhanced_queries:
            docs = self.vector_store.retrieve_hybrid(q, k=4, use_reranking=False) 
            
            for doc in docs:
                key = hash(doc.page_content[:200])
                if key not in seen:
                    seen.add(key)
                    all_docs.append(doc)
        
        if all_docs:
            logger.info(f"Reranking {len(all_docs)} total retrieved documents.")
            reranked_docs = self.vector_store.rerank_documents(all_docs, query) 
            return {"retrieved_docs": reranked_docs[:12]}
        
        return {"retrieved_docs": []}
    
    def grade_documents(self, state: RAGState) -> dict:
        
        question = state.standalone_question
        documents = state.retrieved_docs
        
        if not documents:
            return {"doc_relevance": "no"}

        docs_str = "\n\n".join([doc.page_content for doc in documents])
        
        result = self.grading_chain.invoke({
            "question": question,
            "documents": docs_str
        })
        
        print(f"--- Document Grader result: '{result.strip()}' ---")
        
        if "yes" in result.lower():
            return {"doc_relevance": "yes"}
        else:
            return {"doc_relevance": "no"}
    
    def _build_tools(self) -> List[Tool]:

        wiki = WikipediaQueryRun(api_wrapper=WikipediaAPIWrapper(top_k_results=2))
        wikipedia_tool = Tool(
            name="wikipedia",
            description="Tra cứu thông tin bách khoa chung về các trường đại học (ví dụ: lịch sử hình thành, thành tích) hoặc định nghĩa học thuật (ví dụ: 'Ngành Trí tuệ Nhân tạo là gì?').",
            func=wiki.run,
        )
        
        search = DuckDuckGoSearchRun()
        web_search_tool = Tool(
            name="web_search",
            description="Tìm kiếm trên Internet các thông tin tuyển sinh *mới nhất*, *thời sự* (ví dụ: hạn nộp hồ sơ, thông báo mới của Bộ/trường, tin tức tuyển sinh 2025).",
            func=search.run,
        )

        return [web_search_tool, wikipedia_tool]

    def _build_agent(self):
        tools = self._build_tools()
        
        system_prompt = (
            "Bạn là một trợ lý AI chuyên nghiệp, vai trò là *Chuyên gia Tư vấn Tuyển sinh*.\n"
            "Mục tiêu của bạn là cung cấp thông tin chính xác và chi tiết về tuyển sinh đại học.\n\n"
            "Bạn có 2 công cụ để tham khảo:\n"
            "1. web_search: Dùng để tìm các thông tin *mới nhất*, thông báo, hạn nộp hồ sơ, tin tức tuyển sinh.\n"
            "2. wikipedia: Dùng khi cần tra cứu thông tin bách khoa hoặc định nghĩa học thuật.\n\n"
            "QUY TẮC SỬ DỤNG CÔNG CỤ (RẤT QUAN TRỌNG):\n"
            "- Trước khi dùng web hoặc wikipedia, nếu dữ liệu nội bộ đã được truy xuất trước đó, hãy ưu tiên dùng thông tin nội bộ đó (nếu có).\n"
            "- Khi sử dụng web_search hoặc wikipedia, *LUÔN trích dẫn nguồn rõ ràng* (tên nguồn và/hoặc URL). Bắt buộc chèn câu như: 'Theo nguồn: <tên/URL>'.\n"
            "- Nếu không tìm thấy nguồn đáng tin cậy trên web, nói rõ bạn không tìm thấy thông tin đáng tin và đề nghị hỏi thêm hoặc mở rộng tìm kiếm.\n\n"
            "Hãy suy nghĩ từng bước, sử dụng công cụ phù hợp, và luôn trích nguồn khi dựa vào thông tin bên ngoài."
        )
        
        system_msg = SystemMessage(content=system_prompt)
        
        self._agent = create_react_agent(
            self.llm,
            tools=tools,
            messages_modifier=system_msg
        )

    def generate_with_tools(self, state: RAGState) -> dict:
        if self._agent is None:
            self._build_agent()

        question = state.question
        chat_history = state.chat_history
        retrieved_docs = state.retrieved_docs

        if retrieved_docs:
            result = []
            for i, d in enumerate(retrieved_docs):
                result.append(f"[{i+1}] {d.metadata.get('source', 'Unknown')} (Trích đoạn: {d.page_content[:1500]}...)")
            context = "\n\n".join(result)
        else:
            fallback_docs: List[Document] = []
            try:
                fallback_docs = self.vector_store.retrieve_enhanced(question, k=8, enhancer=self.enhancer)
            except Exception as e:
                logger.warning(f"Fallback internal retrieval failed: {e}")

            if fallback_docs:
                result = []
                for i, d in enumerate(fallback_docs):
                    result.append(f"[Fallback-{i+1}] {d.metadata.get('source', 'Unknown')} (Trích đoạn: {d.page_content[:1500]}...)")
                context = "\n\n".join(result)
                retrieved_docs = fallback_docs
            else:
                context = "Không tìm thấy tài liệu nào trong cơ sở dữ liệu nội bộ. Tôi sẽ thử tìm trên web và Wikipedia và trích nguồn nếu tìm thấy."

        history_str = ""
        for msg in chat_history:
            role = "Thí sinh" if msg.get("role") == "user" else "Tư vấn viên" 
            history_str += f"{role}: {msg.get('content')}\n"
            
        current_date = datetime.datetime.now().strftime("%d/%m/%Y")

        user_prompt = f"""Bạn là *Chuyên gia Tư vấn Tuyển sinh*.
        
            ### THÔNG TIN BỐI CẢNH ###
            - *Hôm nay là ngày:* {current_date}
            - *Nhiệm vụ:* Trả lời câu hỏi một cách hữu ích, dùng dữ liệu quá khứ làm cơ sở tham khảo.
            
            ### QUY TẮC TRẢ LỜI (ĐỌC KỸ) ###
            1.  *Ưu tiên thông tin:* Luôn ưu tiên sử dụng thông tin trong TÀI LIỆU ĐƯỢC CUNG CẤP (nguồn nội bộ).
            
            2.  *Xử lý Dữ liệu Quá khứ (QUAN TRỌNG):* - Nếu tài liệu chứa thông tin của năm trước (ví dụ: điểm chuẩn 2024, chỉ tiêu 2024, đề án 2024) và ngày tháng đã qua so với hôm nay ({current_date}), *ĐỪNG BỎ QUA NÓ*.
                - Hãy sử dụng thông tin đó như là *dữ liệu tham khảo quan trọng* cho năm nay.
                - *Cách diễn đạt:* Hãy nói rõ ràng: "Theo số liệu năm ngoái (2024)..." hoặc "Để tham khảo, năm ngoái trường lấy..." thay vì nói thông tin đã hết hạn.
                - Chỉ cảnh báo "hết hạn" nếu người dùng hỏi về một *lịch trình cụ thể* (ví dụ: "Hạn nộp hồ sơ là ngày nào?") mà ngày đó đã qua thực sự.

            3.  *Sử dụng công cụ bổ trợ:* Nếu người dùng hỏi về thông tin mới nhất của năm nay (2025) mà trong tài liệu chỉ có 2024, hãy trả lời thông tin 2024 để tham khảo trước. Khi sử dụng web_search hoặc wikipedia, *phải trích nguồn rõ ràng* (tên nguồn và/hoặc URL).
            
            4.  *Định dạng:* Viết câu trả lời dưới dạng đoạn văn tự nhiên, thân thiện. *TUYỆT ĐỐI KHÔNG* dùng các ký tự Markdown như #, ##, *, -.
            
            5.  *Ngữ cảnh:* Đọc kỹ LỊCH SỬ TƯ VẤN để trả lời nối tiếp mạch chuyện một cách tự nhiên.

            ### DỮ LIỆU ĐẦU VÀO ###
            
            LỊCH SỬ TƯ VẤN:
            {history_str}

            TÀI LIỆU ĐƯỢC CUNG CẤP:
            {context}

            CÂU HỎI MỚI CỦA THÍ SINH: {question}

            Hãy suy nghĩ và đưa ra câu trả lời tư vấn tốt nhất.
            """
            
        messages = []
        messages.append(SystemMessage(content="Bạn là Chuyên gia Tư vấn Tuyển sinh. Hãy tuân theo các chỉ dẫn và trả lời câu hỏi của thí sinh."))
        
        for msg in chat_history:
            if msg.get("role") == "user":
                messages.append(HumanMessage(content=msg.get("content", "")))
            elif msg.get("role") == "assistant":
                messages.append(AIMessage(content=msg.get("content", "")))
        
        messages.append(HumanMessage(content=user_prompt))

        result = self._agent.invoke({
            "messages": messages
        })

        answer = result["messages"][-1].content if result.get("messages") else "Xin lỗi, tôi chưa thể trả lời câu hỏi này."
        return {"final_answer": answer}

    def _build_no_tools_agent(self):
        system_prompt = (
            "Bạn là một trợ lý AI chuyên nghiệp, vai trò là Chuyên gia Tư vấn Tuyển sinh."
            "Hãy tuân thủ hướng dẫn và chỉ sử dụng kiến thức có sẵn trong lịch sử tư vấn và các tài liệu được cung cấp."
        )
        system_msg = SystemMessage(content=system_prompt)
        self._no_tools_agent = create_react_agent(
            self.llm,
            tools=[],
            messages_modifier=system_msg
        )

    def generate_llm(self, state: RAGState) -> dict:
        if self._no_tools_agent is None:
            self._build_no_tools_agent()

        question = state.question
        chat_history = state.chat_history
        retrieved_docs = state.retrieved_docs

        if retrieved_docs:
            result = []
            for i, d in enumerate(retrieved_docs):
                result.append(f"[{i+1}] {d.metadata.get('source', 'Unknown')} (Trích đoạn: {d.page_content[:1500]}...)")
            context = "\n\n".join(result)
        else:
            context = "Không tìm thấy tài liệu nào trong cơ sở dữ liệu nội bộ." 

        history_str = ""
        for msg in chat_history:
            role = "Thí sinh" if msg.get("role") == "user" else "Tư vấn viên" 
            history_str += f"{role}: {msg.get('content')}\n"
        
        current_date = datetime.datetime.now().strftime("%d/%m/%Y")

        user_prompt = f"""Bạn là *Chuyên gia Tư vấn Tuyển sinh*.
        \n\n        ### THÔNG TIN BỐI CẢNH ###
            - *Hôm nay là ngày:* {current_date}
            - *Nhiệm vụ:* Trả lời câu hỏi một cách hữu ích, dùng dữ liệu quá khứ làm cơ sở tham khảo.
            \n\n            ### QUY TẮC TRẢ LỜI (ĐỌC KỸ) ###
            1.  *Ưu tiên thông tin:* Luôn ưu tiên sử dụng thông tin trong TÀI LIỆU ĐƯỢC CUNG CẤP (nguồn nội bộ).
            \n\n            4.  *Định dạng:* Viết câu trả lời dưới dạng đoạn văn tự nhiên, thân thiện. *TUYỆT ĐỐI KHÔNG* dùng các ký tự Markdown như #, ##, *, -.
            \n\n            ### DỮ LIỆU ĐẦU VÀO ###
            \n\n            LỊCH SỬ TƯ VẤN:
            {history_str}
            \n\n            TÀI LIỆU ĐƯỢC CUNG CẤP:
            {context}
            \n\n            CÂU HỎI MỚI CỦA THÍ SINH: {question}
            \n\n            Hãy suy nghĩ và đưa ra câu trả lời tư vấn tốt nhất.
            """
        
        messages = []
        messages.append(SystemMessage(content="Bạn là Chuyên gia Tư vấn Tuyển sinh. Hãy tuân theo các chỉ dẫn và trả lời câu hỏi của thí sinh."))
        
        for msg in chat_history:
            if msg.get("role") == "user":
                messages.append(HumanMessage(content=msg.get("content", "")))
            elif msg.get("role") == "assistant":
                messages.append(AIMessage(content=msg.get("content", "")))
        
        messages.append(HumanMessage(content=user_prompt))

        result = self._no_tools_agent.invoke({
            "messages": messages
        })

        answer = result["messages"][-1].content if result.get("messages") else "Xin lỗi, tôi chưa thể trả lời câu hỏi này."
        return {"final_answer": answer}

    def generate_answer(self, state: RAGState) -> dict:
        return self.generate_with_tools(state)
    