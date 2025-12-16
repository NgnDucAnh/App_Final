from flask import Flask, request, jsonify, send_from_directory, session
import os, sys, time
import tempfile  

from src.vectorstore.vectorstore import AdvancedVectorStore
from src.retrieval_enhancer.query_enhancer import QueryEnhancer
from src.graph_builder.graph_builder import GraphBuilder
from src.document_ingestion.document_processor import DocumentProcessor


try:
    from recommender_logic import initialize as initialize_recommender
    from recommender_logic import find_suitable_majors
except ImportError:
    print("LỖI: Không tìm thấy 'recommender_logic.py'.")
    print("Hãy đảm bảo bạn đã di chuyển file logic của Module 2 vào thư mục 'src'.")
    sys.exit(1)


app = Flask(__name__, static_folder='.', static_url_path='')
app.config['SECRET_KEY'] = 'lam-thuy-ngan-12345' 


def get_rag_system():
    """Khởi tạo "bộ não" của Module 3 (Chatbot RAG)."""
    try:
        vector_store = AdvancedVectorStore(
            persist_directory="./vectorstore/faiss_index",
            embedding_model="text-embedding-3-small",
            llm_model="gpt-4o-mini"
        )
        enhancer = QueryEnhancer()
        graph_builder = GraphBuilder(
            vector_store=vector_store,
            llm=vector_store.llm,
            enhancer=enhancer
        )
        graph = graph_builder.build()
        processor = DocumentProcessor(chunking_method="semantic")
        return {"vector_store": vector_store, "enhancer": enhancer, "graph": graph, "processor": processor}
    except Exception as e:
        print(f"--- [M3] LỖI KHỞI TẠO RAG CHATBOT ---")
        print(f"Lỗi: {e}")
        import traceback
        traceback.print_exc()
        return None

print("--- 🧠 [M3] Initializing RAG Chatbot ---")
rag_system = get_rag_system()
if rag_system:
    print("--- ✅ [M3] RAG Chatbot Ready ---")
else:
    print("--- ❌ [M3] RAG Chatbot FAILED to initialize ---")


print("--- 📈 [M2] Initializing Recommender (Loading models & Firebase data) ---")
try:
    (rec_model, 
     rec_majors, 
     rec_combos, 
     rec_embeddings) = initialize_recommender()
    print("--- ✅ [M2] Recommender Ready ---")
except Exception as e:
    print(f"--- ❌ [M2] Recommender FAILED to initialize ---")
    print(f"Lỗi: {e}")



@app.route('/')
def serve_html():
    return send_from_directory('.', 'index.html')

@app.route('/upload', methods=['POST'])
def upload_files():
    if not rag_system:
        return jsonify({"error": "Lỗi: Chatbot RAG chưa được khởi tạo."}), 500
        
    if 'files[]' not in request.files:
        return jsonify({"error": "No files uploaded"}), 400
    files = request.files.getlist('files[]')
    docs = []
    
    temp_dir = tempfile.gettempdir() 

    for file in files:
        file_path = os.path.join(temp_dir, file.filename) 
        file.save(file_path)
        chunks = rag_system["processor"].process([file_path])
        docs.extend(chunks)

    if docs:
        rag_system["vector_store"].add_documents(docs)
        return jsonify({"message": f"Added {len(docs)} chunks!"})
    return jsonify({"message": "No documents processed"})

@app.route('/ask', methods=['POST'])
def ask_question():
    if not rag_system:
        return jsonify({"error": "Lỗi: Chatbot RAG chưa được khởi tạo."}), 500
        
    data = request.get_json()
    question = data.get("question", "")
    if not question:
        return jsonify({"error": "Missing question"}), 400

    chat_history = session.get('chat_history', [])
    start = time.time()
    
    try:
        result_state = rag_system["graph"].invoke({
            "question": question,
            "chat_history": chat_history
        })
    except Exception as e:
        print(f"--- [M3] LỖI KHI INVOKE GRAPH ---")
        print(f"Lỗi: {e}")
        import traceback
        traceback.print_exc()
        return jsonify({"error": "Lỗi xử lý logic, vui lòng xem log server."}), 500

    elapsed = time.time() - start
    answer = result_state.get("final_answer", "No answer.")
    docs = result_state.get("retrieved_docs", [])

    new_history = chat_history + [
        {"role": "user", "content": question},
        {"role": "assistant", "content": answer}
    ]
    session['chat_history'] = new_history

    doc_previews = [
        {"source": d.metadata.get("source", "Unknown"), "content": d.page_content[:800]}
        for d in docs[:3]
    ]
    return jsonify({"answer": answer, "elapsed": round(elapsed, 2), "sources": doc_previews})


@app.route('/health', methods=['GET'])
def health_check():
    """Kiểm tra server có hoạt động không."""
    print("[M2/M3] Health check requested.")
    return jsonify({"status": "ok", "message": "Server is running (Modules 2 & 3)!"}), 200

@app.route('/recommend', methods=['POST'])
def handle_recommendation_request():
    print('\n[M2] Received recommendation request')
  
    user_data = request.get_json()
    if not user_data:
        print('[M2] Error: Invalid JSON')
        return jsonify({"error": "input ko hop le"}), 400
  
    try:
        results = find_suitable_majors(
            user_data=user_data, 
            majors=rec_majors, 
            combinations_mp=rec_combos, 
            model=rec_model, 
            major_embeddings_mp=rec_embeddings
        )
        
        print(f'[M2] Success: Found {len(results)} suitable majors')
        return jsonify({
            "success": True,
            "data": results
        })
    except Exception as e:
        print(f"[M2] Error: {e}")
        import traceback
        traceback.print_exc()
        return jsonify({"error": "loi o server"}), 500
        
if __name__ == '__main__':
    print("--- Starting Flask Server (Modules 2 & 3) ---")
    app.run(host='0.0.0.0', port=5000, debug=True, use_reloader=False)