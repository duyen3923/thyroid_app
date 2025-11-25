require('dotenv').config();
const express = require('express');
const cors = require('cors');
const bcrypt = require('bcryptjs');
const supabase = require('./lib/supabase');

const app = express();
const port = 3000;

// ===== Middleware =====
app.use(cors());
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

// Supabase client is provided by ./lib/supabase

// ===== Import routes =====
const authRoutes = require('./routes/auth');
const predictRoutes = require('./routes/predict');

app.use('/auth', authRoutes);
app.use('/predict', predictRoutes);

// ===== Kiểm tra server =====
app.get('/test', async (req, res) => {
  try {
    // Chỉ test thời gian hiện tại
    const now = new Date().toLocaleString('vi-VN', { timeZone: 'Asia/Ho_Chi_Minh' });
    res.json({ serverTime: now });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.get('/', (req, res) => {
  res.send('🚀 Backend server is running with Supabase!');
});

// ===== Start server =====
app.listen(port, '0.0.0.0', () => {
  console.log(`✅ Server listening at http://0.0.0.0:${port}`);
});
