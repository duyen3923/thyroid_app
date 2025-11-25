require("dotenv").config();
const express = require("express");
const axios = require("axios");
const router = express.Router();
const supabase = require('../lib/supabase');

/**
 * 🔮 API: Dự đoán bằng Flask + Lưu vào Supabase
 */
router.post("/predict-thyroid", async (req, res) => {
  try {
    console.log("📩 Nhận dữ liệu từ Android:", req.body);

    const flaskUrl = `${process.env.FLASK_URL}/predict`;

    const { userId, ...inputData } = req.body;

    if (!userId) {
      return res.status(400).json({ success: false, message: "Thiếu userId!" });
    }

    // Gửi dữ liệu sang Flask
    const flaskRes = await axios.post(flaskUrl, inputData);
    const predictionData = flaskRes.data;

    // LƯU VÀO SUPABASE
    const { data, error } = await supabase
      .from("predictions")
      .insert([
        {
          userId: userId,
          on_thyroxine: inputData.on_thyroxine ?? false,
          pregnant: inputData.pregnant ?? false,
          thyroid_surgery: inputData.thyroid_surgery ?? false,
          I131_treatment: inputData.I131_treatment ?? false,
          query_hypothyroid: inputData.query_hypothyroid ?? false,
          query_hyperthyroid: inputData.query_hyperthyroid ?? false,
          tumor: inputData.tumor ?? false,
          psych: inputData.psych ?? false,
          tsh_measured: true,
          tsh: parseFloat(inputData.TSH) || null,
          t3_measured: true,
          t3: parseFloat(inputData.T3) || null,
          tt4_measured: true,
          tt4: parseFloat(inputData.TT4) || null,
          tfi: parseFloat(inputData.FTI) || null,
          result: predictionData.result || "Không xác định",
        },
      ])
      .select()
      .single();

    if (error) {
      console.error("❌ Supabase insert error:", error);
      return res.status(500).json({
        success: false,
        message: "Lỗi khi lưu vào Supabase!",
        error,
      });
    }

    res.json({
      success: true,
      message: "Dự đoán thành công & đã lưu vào Supabase.",
      result: predictionData.result,
      saved: data,
    });
  } catch (err) {
    console.error("🔥 Lỗi dự đoán:", err);
    res.status(500).json({
      success: false,
      message: "Lỗi khi dự đoán hoặc lưu vào DB",
      error: err.message,
    });
  }
});

/**
 * 📜 API: Lấy lịch sử dự đoán của 1 user
 */
router.get("/prediction-history/:userId", async (req, res) => {
  try {
    const { userId } = req.params;

    const { data, error } = await supabase
      .from("predictions")
      .select("*")
      .eq("userId", userId)
      .order("createdAt", { ascending: false });

    if (error) throw error;

    res.json({
      success: true,
      data,
    });
  } catch (err) {
    console.error("❌ Lỗi lấy lịch sử:", err);
    res.status(500).json({
      success: false,
      message: "Không thể lấy lịch sử dự đoán",
      error: err.message,
    });
  }
});

/**
 * 🗑️ API: Xoá 1 prediction
 */
router.delete("/predictions/:id", async (req, res) => {
  try {
    const { id } = req.params;

    const { error } = await supabase.from("predictions").delete().eq("id", id);

    if (error) throw error;

    res.json({ success: true, message: "Xoá thành công!" });
  } catch (err) {
    console.error("❌ Lỗi xoá:", err);
    res.status(500).json({
      success: false,
      message: "Không thể xoá",
      error: err.message,
    });
  }
});

module.exports = router;
