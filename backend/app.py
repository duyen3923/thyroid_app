from flask import Flask, request, jsonify
import pandas as pd
import joblib
import traceback
from flask_cors import CORS
from supabase import create_client, Client
import os
from dotenv import load_dotenv

load_dotenv()
app = Flask(__name__)
CORS(app)

# 🔹 Load model & metadata
saved = joblib.load("best_model/best_final_model.pkl")
model = saved["model"]
scaler = saved["scaler"]
selected_columns = saved["selected_columns"]

SUPABASE_URL = os.getenv("SUPABASE_URL")
SUPABASE_KEY = os.getenv("SUPABASE_KEY")
supabase = create_client(SUPABASE_URL, SUPABASE_KEY)

categorical_cols = [
    "sex", "on_thyroxine", "pregnant", "thyroid_surgery", "I131_treatment",
    "query_hypothyroid", "query_hyperthyroid", "tumor", "psych",
    "TSH_measured", "T3_measured", "TT4_measured", "referral_source"
]
numerical_cols = ["TSH", "T3", "TT4", "FTI"]

# 🔹 Supabase client
SUPABASE_URL = os.getenv("SUPABASE_URL")
SUPABASE_KEY = os.getenv("SUPABASE_KEY")
supabase: Client = create_client(SUPABASE_URL, SUPABASE_KEY)

@app.route("/predict", methods=["POST"])
def predict():
    try:
        data = request.get_json()
        print("📩 Nhận dữ liệu từ Android:", data)

        # 🧩 Chuẩn hóa dữ liệu đầu vào thành DataFrame 1 dòng
        X_new = pd.DataFrame([{
            'sex': data.get('sex', 'F'),
            'on_thyroxine': 't' if data.get('on_thyroxine') else 'f',
            'pregnant': 't' if data.get('pregnant') else 'f',
            'thyroid_surgery': 't' if data.get('thyroid_surgery') else 'f',
            'I131_treatment': 't' if data.get('I131_treatment') else 'f',
            'query_hypothyroid': 't' if data.get('query_hypothyroid') else 'f',
            'query_hyperthyroid': 't' if data.get('query_hyperthyroid') else 'f',
            'tumor': 't' if data.get('tumor') else 'f',
            'psych': 't' if data.get('psych') else 'f',
            'TSH_measured': 't',
            'TSH': data.get('TSH', 0),
            'T3_measured': 't',
            'T3': data.get('T3', 0),
            'TT4_measured': 't',
            'TT4': data.get('TT4', 0),
            'FTI': data.get('FTI', 0),
            'referral_source': 'other'
        }])

        # 🧠 Encode categorical columns
        for col in categorical_cols:
            if col in X_new.columns:
                try:
                    encoder = joblib.load(f"best_model/encoder_{col}.joblib")
                    X_new[col] = encoder.transform(X_new[[col]])
                except Exception as e:
                    print(f"⚠️ Lỗi encode {col}: {e}")
                    X_new[col] = 0

        # 🔄 Reindex theo thứ tự huấn luyện
        X_new = X_new.reindex(columns=selected_columns, fill_value=0)

        # 🔢 Chuẩn hóa các cột số
        X_new[numerical_cols] = scaler.transform(X_new[numerical_cols])

        # 🔮 Dự đoán
        pred = model.predict(X_new)[0]

        # 🩺 Giải mã kết quả
        if pred == "normal":
            result = "Bình thường"
        elif pred == "hypothyroid":
            result = "Suy giáp (Hypothyroid)"
        else:
            result = "Cường giáp (Hyperthyroid)"

        # 🔹 Lưu vào Supabase
        user_id = data.get("userId")
        if user_id:
            supabase.table("prediction").insert({
                "userId": user_id,
                "on_thyroxine": data.get("on_thyroxine", False),
                "pregnant": data.get("pregnant", False),
                "thyroid_surgery": data.get("thyroid_surgery", False),
                "I131_treatment": data.get("I131_treatment", False),
                "query_hypothyroid": data.get("query_hypothyroid", False),
                "query_hyperthyroid": data.get("query_hyperthyroid", False),
                "tumor": data.get("tumor", False),
                "psych": data.get("psych", False),
                "tsh_measured": True,
                "tsh": float(data.get("TSH", 0)),
                "t3_measured": True,
                "t3": float(data.get("T3", 0)),
                "tt4_measured": True,
                "tt4": float(data.get("TT4", 0)),
                "tfi": float(data.get("FTI", 0)),
                "result": result
            }).execute()

        return jsonify({
            "status": "success",
            "prediction": result,
            "result": result
        })

    except Exception as e:
        print("❌ Lỗi tổng quát:", e)
        return jsonify({
            "status": "error",
            "error": str(e),
            "trace": traceback.format_exc()
        }), 500

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000)



# from flask import Flask, request, jsonify
# import pandas as pd
# import joblib
# import traceback
# from flask_cors import CORS
# from supabase import create_client, Client
# import os
#
# app = Flask(__name__)
# CORS(app)
#
# # 🔹 Load model & metadata
# saved = joblib.load("best_model/best_final_model.pkl")
# model = saved["model"]
# scaler = saved["scaler"]
# selected_columns = saved["selected_columns"]
#
# categorical_cols = [
#     "sex", "on_thyroxine", "pregnant", "thyroid_surgery", "I131_treatment",
#     "query_hypothyroid", "query_hyperthyroid", "tumor", "psych",
#     "TSH_measured", "T3_measured", "TT4_measured", "referral_source"
# ]
# numerical_cols = ["TSH", "T3", "TT4", "FTI"]
#
# # 🔹 Supabase client
# SUPABASE_URL = os.getenv("SUPABASE_URL")
# SUPABASE_KEY = os.getenv("SUPABASE_KEY")
# supabase: Client = create_client(SUPABASE_URL, SUPABASE_KEY)
#
#
# @app.route("/predict", methods=["POST"])
# def predict():
#     try:
#         data = request.get_json()
#         print("📩 Nhận dữ liệu từ Android:", data)
#
#         # 🧩 Chuẩn hóa dữ liệu đầu vào thành DataFrame 1 dòng
#         X_new = pd.DataFrame([{
#             'sex': data.get('sex', 'F'),
#             'on_thyroxine': 't' if data.get('on_thyroxine') else 'f',
#             'pregnant': 't' if data.get('pregnant') else 'f',
#             'thyroid_surgery': 't' if data.get('thyroid_surgery') else 'f',
#             'I131_treatment': 't' if data.get('I131_treatment') else 'f',
#             'query_hypothyroid': 't' if data.get('query_hypothyroid') else 'f',
#             'query_hyperthyroid': 't' if data.get('query_hyperthyroid') else 'f',
#             'tumor': 't' if data.get('tumor') else 'f',
#             'psych': 't' if data.get('psych') else 'f',
#             'TSH_measured': 't',
#             'TSH': data.get('TSH', 0),
#             'T3_measured': 't',
#             'T3': data.get('T3', 0),
#             'TT4_measured': 't',
#             'TT4': data.get('TT4', 0),
#             'FTI': data.get('FTI', 0),
#             'referral_source': 'other'
#         }])
#
#         # 🧠 Encode categorical columns
#         for col in categorical_cols:
#             if col in X_new.columns:
#                 try:
#                     encoder = joblib.load(f"best_model/encoder_{col}.joblib")
#                     X_new[col] = encoder.transform(X_new[[col]])
#                 except Exception as e:
#                     print(f"⚠️ Lỗi encode {col}: {e}")
#                     X_new[col] = 0
#
#         # 🔄 Reindex theo thứ tự huấn luyện
#         X_new = X_new.reindex(columns=selected_columns, fill_value=0)
#
#         # 🔢 Chuẩn hóa các cột số
#         X_new[numerical_cols] = scaler.transform(X_new[numerical_cols])
#
#         # 🔮 Dự đoán
#         pred = model.predict(X_new)[0]
#
#         # 🩺 Giải mã kết quả
#         if pred == "normal":
#             result = "Bình thường"
#         elif pred == "hypothyroid":
#             result = "Suy giáp (Hypothyroid)"
#         else:
#             result = "Cường giáp (Hyperthyroid)"
#
#         # 🔹 Lưu vào Supabase
#         user_id = data.get("userId")
#         if user_id:
#             supabase.table("predictions").insert({
#                 "userId": user_id,
#                 "on_thyroxine": data.get("on_thyroxine", False),
#                 "pregnant": data.get("pregnant", False),
#                 "thyroid_surgery": data.get("thyroid_surgery", False),
#                 "I131_treatment": data.get("I131_treatment", False),
#                 "query_hypothyroid": data.get("query_hypothyroid", False),
#                 "query_hyperthyroid": data.get("query_hyperthyroid", False),
#                 "tumor": data.get("tumor", False),
#                 "psych": data.get("psych", False),
#                 "tsh_measured": True,
#                 "tsh": float(data.get("TSH", 0)),
#                 "t3_measured": True,
#                 "t3": float(data.get("T3", 0)),
#                 "tt4_measured": True,
#                 "tt4": float(data.get("TT4", 0)),
#                 "tfi": float(data.get("FTI", 0)),
#                 "result": result
#             }).execute()
#
#         return jsonify({
#             "status": "success",
#             "prediction": result,
#             "result": result
#         })
#
#     except Exception as e:
#         print("❌ Lỗi tổng quát:", e)
#         return jsonify({
#             "status": "error",
#             "error": str(e),
#             "trace": traceback.format_exc()
#         }), 500
#
#
# @app.route("/prediction-history/<user_id>", methods=["GET"])
# def get_history(user_id):
#     try:
#         response = supabase.table("predictions")\
#             .select("*")\
#             .eq("userId", user_id)\
#             .order("createdAt", desc=True)\
#             .execute()
#         return jsonify({"success": True, "data": response.data})
#     except Exception as e:
#         print("❌ Lỗi lấy lịch sử:", e)
#         return jsonify({"success": False, "error": str(e)}), 500
#
#
# @app.route("/predictions/<int:id>", methods=["DELETE"])
# def delete_prediction(id):
#     try:
#         supabase.table("predictions").delete().eq("id", id).execute()
#         return jsonify({"success": True, "message": "Xoá thành công!"})
#     except Exception as e:
#         print("❌ Lỗi xoá:", e)
#         return jsonify({"success": False, "error": str(e)}), 500
#
#
# if __name__ == "__main__":
#     app.run(host="0.0.0.0", port=5000)
