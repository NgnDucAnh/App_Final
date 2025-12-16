from sentence_transformers import SentenceTransformer

# Tên model bạn muốn tải
model_name = 'dangvantuan/vietnamese-document-embedding'

# Đường dẫn thư mục bạn muốn lưu model (ví dụ: lưu vào thư mục 'local_vietnamese_model' ngay trong dự án)
save_path = './local_vietnamese_model'

print(f"Downloading model '{model_name}'...")

# Tải model (cần trust_remote_code=True cho model này)
model = SentenceTransformer(model_name, trust_remote_code=True)

# Lưu model vào đường dẫn đã chỉ định
model.save(save_path)

print(f"Model saved successfully to '{save_path}'")