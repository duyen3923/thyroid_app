const express = require("express");
const axios = require("axios");
const { PrismaClient } = require("@prisma/client");
const router = express.Router();
const prisma = new PrismaClient();

require("dotenv").config();

// 🔮 API: Gửi dữ liệu sang Flask để dự đoán & lưu kết quả vào DB
router.post("/predict-thyroid", async (req, res) => {
    console.log(" Nhận dữ liệu từ Android:", req.body);
  try {
    const flaskUrl = `${process.env.FLASK_URL}/predict`;
    const { userId, ...inputData } = req.body;

    if (!userId) {
      return res.status(400).json({ success: false, message: "Thiếu userId!" });
    }

    // Gửi dữ liệu sang Flask để dự đoán
    const response = await axios.post(flaskUrl, inputData);
    const predictionData = response.data;

    // Lưu vào database
    const savedPrediction = await prisma.prediction.create({
      data: {
        userId: parseInt(userId), // 👈 Truyền userId từ Android qua
        on_thyroxine: inputData.on_thyroxine ?? false,
        pregnant: inputData.pregnant ?? false,
        thyroid_surgery: inputData.thyroid_surgery ?? false,
        I131_treatment: inputData.I131_treatment ?? false,
        query_hypothyroid: inputData.query_hypothyroid ?? false,
        query_hyperthyroid: inputData.query_hyperthyroid ?? false,
        tumor: inputData.tumor ?? false,
        psych: inputData.psych ?? false,
        tsh_measured: true,
        tsh: inputData.TSH ? parseFloat(inputData.TSH) : null,
        t3_measured: true,
        t3: inputData.T3 ? parseFloat(inputData.T3) : null,
        tt4_measured: true,
        tt4: inputData.TT4 ? parseFloat(inputData.TT4) : null,
        tfi: inputData.FTI ? parseFloat(inputData.FTI) : null,
        result: predictionData.result || "Không xác định",
      },
    });

    // 🔁 Gửi kết quả về lại Android
    res.json({
      success: true,
      message: "Dự đoán thành công và đã lưu vào DB.",
      userId,
      result: predictionData.result,
      prediction: predictionData.prediction,
      saved: savedPrediction,
    });
  } catch (error) {
    console.error("❌ Lỗi khi gọi Flask hoặc lưu DB:", error);
    res.status(500).json({
      success: false,
      message: "Lỗi khi dự đoán hoặc lưu kết quả.",
      error: error.message,
    });
  }
});

// 📜 API: Lấy toàn bộ lịch sử dự đoán của 1 người dùng
router.get("/prediction-history/:userId", async (req, res) => {
  try {
    const { userId } = req.params;

    const predictions = await prisma.prediction.findMany({
      where: { userId: parseInt(userId) },
      orderBy: { createdAt: "desc" },
      select: {
          id: true,
          userId: true,
          result: true,
          createdAt: true,
          tsh: true,
          t3: true,
          tt4: true,
          tfi: true,
          on_thyroxine: true,
          pregnant: true,
          thyroid_surgery: true,
          I131_treatment: true,
          query_hypothyroid: true,
          query_hyperthyroid: true,
          tumor: true,
          psych: true,
        }
    });

    res.json({
      success: true,
      message: "Lấy lịch sử dự đoán thành công",
      data: predictions,
    });
  } catch (error) {
    console.error("Lỗi khi lấy lịch sử dự đoán:", error);
    res.status(500).json({
      success: false,
      message: "Không thể lấy lịch sử dự đoán",
      error: error.message,
    });
  }
});

// 🗑️ API: Xoá 1 dự đoán theo ID
router.delete("/predictions/:id", async (req, res) => {
  try {
    const { id } = req.params;

    // Kiểm tra ID hợp lệ
    if (!id || isNaN(id)) {
      return res.status(400).json({ success: false, message: "ID không hợp lệ!" });
    }

    // Kiểm tra xem dự đoán có tồn tại không
    const existing = await prisma.prediction.findUnique({
      where: { id: parseInt(id) },
    });

    if (!existing) {
      return res.status(404).json({ success: false, message: "Không tìm thấy dự đoán!" });
    }

    // Xoá dự đoán
    await prisma.prediction.delete({
      where: { id: parseInt(id) },
    });

    res.json({ success: true, message: "Đã xoá dự đoán thành công!" });
  } catch (error) {
    console.error("❌ Lỗi khi xoá dự đoán:", error);
    res.status(500).json({
      success: false,
      message: "Không thể xoá dự đoán",
      error: error.message,
    });
  }
});


module.exports = router;
