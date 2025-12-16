
from langgraph.graph import StateGraph, END
from src.state.rag_state import RAGState
from src.node.nodes import RAGNodes

class GraphBuilder:
    def __init__(self, vector_store, llm, enhancer=None):
        self.nodes = RAGNodes(vector_store, llm, enhancer)
        self.graph = None

    def build(self):
        builder = StateGraph(RAGState)

        builder.add_node("rewrite_question", self.nodes.rewrite_question)
        builder.add_node("retrieve", self.nodes.retrieve_docs)
        builder.add_node("grade_documents", self.nodes.grade_documents)
        builder.add_node("generate_llm", self.nodes.generate_llm)
        builder.add_node("generate_with_tools", self.nodes.generate_with_tools)
        
        builder.set_entry_point("rewrite_question")

        builder.add_edge("rewrite_question", "retrieve")
        builder.add_edge("retrieve", "grade_documents")
        
        builder.add_conditional_edges(
            "grade_documents", 
            self.should_generate_answer, 
            {
                "generate": "generate_llm", 
                "no_answer": "generate_with_tools" 
            }
        )
        
        builder.add_edge("generate_llm", END)
        builder.add_edge("generate_with_tools", END)
        self.graph = builder.compile()
        return self.graph
    
    def should_generate_answer(self, state: RAGState) -> str:
        """Quyết định xem có nên tạo câu trả lời hay trả lời "Tôi không biết"."""
        
        print(f"--- Checking relevance: {state.doc_relevance} ---")
        
        if state.doc_relevance == "yes":
            print("--- Decision: Documents are relevant. Proceeding to LLM-only generation. ---")
            return "generate"
        else:
            print("--- Decision: Documents are NOT relevant. Proceeding to tool-based generation. ---")
            return "no_answer"