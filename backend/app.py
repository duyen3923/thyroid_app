from flask import Flask, request, jsonify
import pandas as pd
import numpy as np
import joblib
import traceback
from flask_cors import CORS
import requests

app = Flask(__name__)
CORS(app)

# 🔹 Load model và metadata
saved = joblib.load("best_model/best_final_model.pkl")
model = saved["model"]
scaler = saved["scaler"]
selected_columns = saved["selected_columns"]

categorical_cols = [
    "sex", "on_thyroxine", "pregnant", "thyroid_surgery", "I131_treatment",
    "query_hypothyroid", "query_hyperthyroid", "tumor", "psych",
    "TSH_measured", "T3_measured", "TT4_measured", "referral_source"
]
numerical_cols = ["TSH", "T3", "TT4", "FTI"]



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

        print("📊 Dữ liệu đầu vào DataFrame:")
        print(X_new)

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

        print("✅ Sau khi encode & scale:")
        print(X_new)

        # 🔮 Dự đoán
        pred = model.predict(X_new)[0]

        # 🩺 Giải mã kết quả
        if pred == "normal":
            result = "Bình thường"
        elif pred == "hypothyroid":
            result = "Suy giáp (Hypothyroid)"
        else:
            result = "Cường giáp (Hyperthyroid)"

        try:
            # Gửi kết quả về Node backend để lưu DB
            payload = {
                "userId": data.get("userId"),  # gửi ID người dùng đang đăng nhập
                "on_thyroxine": data.get("on_thyroxine"),
                "pregnant": data.get("pregnant"),
                "thyroid_surgery": data.get("thyroid_surgery"),
                "I131_treatment": data.get("I131_treatment"),
                "query_hypothyroid": data.get("query_hypothyroid"),
                "query_hyperthyroid": data.get("query_hyperthyroid"),
                "tumor": data.get("tumor"),
                "psych": data.get("psych"),
                "tsh_measured": True,
                "tsh": data.get("TSH"),
                "t3_measured": True,
                "t3": data.get("T3"),
                "tt4_measured": True,
                "tt4": data.get("TT4"),
                "tfi": data.get("FTI"),
                "result": result
            }
            BASE_URL = get_base_url()
            requests.post(f"{BASE_URL}/predictions", json=payload)
        except Exception as e:
            print(f"⚠️ Không thể lưu vào DB: {e}")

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

def get_base_url():
    path = os.path.join(
        r"C:\Users\Administrator\AndroidStudioProjects\Benh_Tuyen_Giap",
        "local.properties"
    )
    if not os.path.exists(path):
        print("⚠️ Không tìm thấy file local.properties, dùng mặc định")
        return "http://127.0.0.1:3000"
    with open(path, "r", encoding="utf-8") as f:
        for line in f:
            if line.startswith("BASE_URL="):
                return line.strip().split("=", 1)[1]
    return "http://127.0.0.1:3000"

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000)
