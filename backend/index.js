const express = require('express');
const { PrismaClient } = require('@prisma/client');
const bcrypt = require('bcryptjs')

const app = express();
const port = 3000;
const prisma = new PrismaClient();
const cors = require('cors');
app.use(cors());
app.use(express.json());
app.use(express.urlencoded({ extended: true }));
// Import router
const authRoutes = require('./routes/auth');
app.use('/auth', authRoutes);

const predictRoutes = require('./routes/predict');
app.use('/predict', predictRoutes);


// Kiểm tra server
app.get('/test', async (req, res) => {
  try {
    const now = await prisma.$queryRaw`SELECT NOW()`;
    res.json({ serverTime: now });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.get('/', (req, res) => {
  res.send(' Backend server is running!');
});

app.listen(port, '0.0.0.0', () => {
  console.log(`Server listening at http://0.0.0.0:${port}`);
});
//app.listen(port, () => {
//  console.log(`🚀 Server đang chạy tại: http://localhost:${port}`);
//})