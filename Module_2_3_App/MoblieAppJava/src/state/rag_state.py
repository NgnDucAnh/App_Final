from typing import List, Dict, Any
from pydantic import BaseModel
from langchain_core.documents import Document

class RAGState(BaseModel):
    question: str
    chat_history: List[Dict[str, Any]] = []
    standalone_question: str = ""
    retrieved_docs: List[Document] = []
    final_answer: str = ""  
    doc_relevance: str = ""