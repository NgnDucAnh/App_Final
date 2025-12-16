from flask import Flask, request, jsonify

# import main as logic 
from google.cloud import firestore
import json
import os 
import firebase_admin
from firebase_admin import credentials
from firebase_admin import firestore
from sentence_transformers import SentenceTransformer, util


def initialize():
    

    print("tai model")
    model_path = './local_vietnamese_model'
    
    try:
        # Cố gắng dùng local model trước (nhanh hơn nếu có sẵn)
        model = SentenceTransformer(model_path, trust_remote_code=True, device='cpu')
        print("tai xong model (local)")
    except Exception as e:
        # Nếu local model không tồn tại, dùng model nhẹ hơn online
        print(f"Local model not found ({e}), using lightweight model...")
        model = SentenceTransformer('all-MiniLM-L6-v2', device='cpu')
        print("tai xong model (online lightweight)")
    
    if not firebase_admin._apps:
        print('dang ket noi')
        # Dùng path tương đối để chạy được trên cả Windows và Mac
        key_path = os.path.join(os.path.dirname(__file__), "firebase_key.json")
        cred = credentials.Certificate(key_path)
        firebase_admin.initialize_app(cred)
        print('ket noi thanh cong to firebase')
     
    print('lay data tu firebase')
    combinations_map = get_combinations_map()
    majors_data = fetch_collection("majors")   
    print('lay xong data')
    
    print('\n tao embedding cho cac nganh')
    major_names = [x.get("majorName") for x in majors_data]
    major_codes = [x.get("majorCode") for x in majors_data]
    
    major_embeddings = model.encode(major_names, convert_to_tensor=True)
    major_embeddings_mp = {code: emb for code, emb in zip(major_codes, major_embeddings)}
    
    print('\n tao xong embedding')
    
    return model, majors_data, combinations_map, major_embeddings_mp
    

def fetch_collection(collection_name):
    print(f"dang ket noi de lay collection '{collection_name}'")
    try:
        # print(f"Dang su dung key tai: {key_path}")
        db = firestore.client()
        docs_ref = db.collection(collection_name).stream()
        docs_list = [doc.to_dict() for doc in docs_ref]
        return docs_list
    except Exception as e:
        print(f"loi: '{collection_name}': {e}")
        return []



def get_combinations_map():
    combination_list = fetch_collection("combinations")
    
    combinations_map = {
        combo.get("code"): combo.get("subjectList")
        for combo in combination_list if combo.get("code") 
            and combo.get("subjectList")
    }
    return combinations_map

def load_user_profile(file_path):
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            return json.load(f)
    except Exception as e:
        print(f"loi: '{file_path}': {e}")
        return None
    
# xu li logic

def calculate_THPT_score(user_thpt_subject, major_combo, combination_mp):
    best_score = -1
    best_combo_code = None
    plus_score = user_thpt_subject.get("plus", 0)
    
    for combo_code in major_combo:
        subjects = combination_mp.get(combo_code)
        if not subjects:
            continue
        
        # print(f"\nĐang xét tổ hợp: {combo_code} với các môn: {subjects}") # Thêm dòng này

        current_combo_score = 0
        is_valid = True
        
        for subject in subjects:
            # Thêm dòng print ngay trước khi kiểm tra
            # print(f"  -> Đang kiểm tra môn: '{subject}' ... có trong danh sách điểm không?")
            if subject in user_thpt_subject:
                # print(f"    --> Có! Điểm là: {user_thpt_subject[subject]}")
                current_combo_score += user_thpt_subject[subject]
            else:
                # print(f"    --> KHÔNG CÓ! Dừng xét tổ hợp {combo_code}.")
                is_valid = False
                break
        
        if is_valid and current_combo_score > best_score:
            # print(f"*** Tìm thấy tổ hợp tốt hơn: {combo_code} với điểm {current_combo_score} > {best_score}")
            best_score = current_combo_score
            best_combo_code = combo_code
        
    if best_score != -1:
      best_score+=plus_score
           
    return {"score": best_score, "combo": best_combo_code}

def calculate_academic_fit(rate_score, max_score=100, spot_lower=0.95, spot_upper=1.05, penalty_factor=100):
    if rate_score < spot_lower:
        return 0
    elif rate_score <1.0:
        score = 0.8*max_score
        return score    
    elif rate_score <= spot_upper:
        return max_score
    else:
        penalty = (rate_score-spot_upper)*penalty_factor
        score = max_score - penalty
        return max(0, score)

def normalize_benmark(score, method_name, target_scal=100):
    if "THPT" in method_name:
        return (score/30)*target_scal
    elif "TSA" in method_name:
        return (score/100)*target_scal
    elif "HSA" in method_name:
        return (score/150)*target_scal
    else:
        return score


def find_suitable_majors(user_data, majors, combinations_mp, model, major_embeddings_mp):
    
    
    expected_majors = user_data.get("Expected_major", [])
    expected_majors_embedding = model.encode(expected_majors, convert_to_tensor=True)
    
    
    user_thpt = user_data.get("THPT", {})
    user_hsa = user_data.get("HSA")
    user_tsa = user_data.get("TSA")
    # SỬA LỖI 1: Dùng .get()
    user_region = user_data.get("Region")
    user_city = user_data.get("City")
    PREFERENCE_BOOST = 50
    user_expected_univ = user_data.get("Expected_university", [])
    user_expected_uni = [uni.strip().lower() for uni in user_expected_univ]
    
    suitable_majors = []
    
    print("Bắt đầu tìm các ngành phù hợp...")
    
    for major in majors:
        # if major.get("universityId") == "PTA":
        #     print(major)
            
        if user_region and major.get("universityRegion") != user_region:
            continue
        
        if user_city and major.get("universityCity") != user_city: 
            continue
        
        potential_methods = []
        
        # SỬA LỖI 2: Truyền đúng combinations_mp
        best_thpt_result = calculate_THPT_score(user_thpt, major.get("combinations"), combinations_mp)
        
        ben_thpt = major.get("scoreTHPT")
        spot_lower = 0.95
        # print(ben_thpt, best_thpt_result)
        
        if ben_thpt and best_thpt_result["score"] >= ben_thpt*spot_lower:
            rate_score = best_thpt_result["score"] / ben_thpt if ben_thpt > 0 else 0
            potential_methods.append({
                "method": f"THPT ({best_thpt_result['combo']})",
                # SỬA LỖI 5: Gán đúng điểm
                "user_score": best_thpt_result["score"],
                "ben": ben_thpt,
                "rate_score": rate_score,
                "combination": best_thpt_result['combo']
            })
            
        ben_hsa = major.get("scoreHSA")
        if user_hsa and ben_hsa and user_hsa >= ben_hsa*spot_lower:
            rate_score = user_hsa / ben_hsa if ben_hsa > 0 else 0
            potential_methods.append({
                "method": "HSA",
                "user_score": user_hsa,
                "ben": ben_hsa,
                "rate_score": rate_score
            }) 
            
        ben_tsa = major.get("scoreTSA")
        if user_tsa and ben_tsa and user_tsa >= ben_tsa*spot_lower:
            rate_score = user_tsa / ben_tsa if ben_tsa > 0 else 0
            potential_methods.append({
                "method": "TSA",
                "user_score": user_tsa,
                # SỬA LỖI 3: Dùng đúng ben_tsa
                "ben": ben_tsa,
                "rate_score": rate_score
            }) 
        
        if not potential_methods:
            continue
        
        best_method = sorted(potential_methods, key=lambda x: x['rate_score'], reverse=True)[0]
        
        rate_score = best_method['rate_score']
        academic_fit_score = calculate_academic_fit(rate_score=rate_score)
        
        
        
        # tinh interst_match
        
        university_score = normalize_benmark(best_method['ben'], best_method['method'])
        
        major_embedding = major_embeddings_mp.get(major.get("majorCode"))
        major_similarity_score = 0
    
        
    
        if major_embedding is not None and expected_majors_embedding is not None:
            similarities = util.cos_sim(major_embedding, expected_majors_embedding)
            best_similarity = similarities.max().item()
            major_similarity_score = best_similarity*150
            
        # interest_score = academic_fit_score + university_score + major_simlarity_score
        # if score_match > 1: 
        #     score_match = 1
        # final_score = (score_match*70) + interest_score
        
        major_uni_name = major.get("universityName", "").strip().lower()
        preference_boost = 0
       
        if user_expected_uni and major_uni_name in user_expected_uni:
            preference_boost = PREFERENCE_BOOST
        
        final_score = academic_fit_score + university_score + major_similarity_score+preference_boost
        
        # if major.get("universityId") == "PTA":
        #     print ("thinh", final_score)
        
        suitable_majors.append({
            "major_name": f"{major.get('majorName')} - {major.get('universityName')}",
            "universityId": major.get("universityId"),
            "final_score": final_score,
            "score_match": rate_score,
            "method": best_method['method'],
            "benmark": best_method['ben'],
            "user_score": best_method['user_score'],
            "combination": best_method.get("combination"),
            "university_score": university_score,
            "major_simlarity_score": major_similarity_score,
            "academic_fit_score": academic_fit_score,
            "suitable_rate": round(final_score/4, 2)
        })
    return  sorted(suitable_majors, key=lambda x: x['final_score'], reverse=True)[:30]

model, majors_data, combination_data_mp, major_embedding_map = initialize()


  
