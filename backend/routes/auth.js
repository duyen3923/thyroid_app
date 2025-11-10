const express = require('express');
const router = express.Router();
const { PrismaClient } = require('@prisma/client');
const bcrypt = require('bcrypt');

const prisma = new PrismaClient();

/* =========================
    API: Đăng ký tài khoản
========================= */
router.post('/register', async (req, res) => {
  try {
    console.log("Received body:", req.body);
    console.log("Headers:", req.headers);

    const { name, phone, password} = req.body;
    // 1️⃣ Kiểm tra dữ liệu nhập vào
    if (!name || !phone || !password) {
      return res.status(400).json({ error: 'Vui lòng nhập đầy đủ thông tin.' });
    }

    // 2️⃣ Kiểm tra trùng số điện thoại
    const existingUser = await prisma.user.findUnique({
      where: { phone },
    });

    if (existingUser) {
      return res.status(400).json({ error: 'Số điện thoại đã được đăng ký.' });
    }

    // 3️⃣ Mã hóa mật khẩu
    const hashedPassword = await bcrypt.hash(password, 10);

    // 4️⃣ Tạo user mới trong database
    const newUser = await prisma.user.create({
      data: {
        name,
        phone,
        password: hashedPassword,
//        email: `${phone}@temp.local`, // email tạm nếu không có trường email trong giao diện
      },
    });

    // 5️⃣ Định dạng thời gian tạo tài khoản
    const formattedDate = new Date(newUser.createdAt).toLocaleString('vi-VN', {
      timeZone: 'Asia/Ho_Chi_Minh',
    });

    // 6️⃣ Trả về kết quả JSON
    res.status(201).json({
      message: 'Đăng ký tài khoản thành công!',
      user: {
        id: newUser.id,
        name: newUser.name,
        phone: newUser.phone,
        createdAt: formattedDate,
      },
    });
  } catch (err) {
    console.error(' Lỗi đăng ký:', err);
    res.status(500).json({ error: 'Lỗi máy chủ.' });
  }
});

// Login
router.post('/login', async (req, res) => {
  try {
    console.log('Login body:', req.body);
    const { phone, password } = req.body || {};

    const user = await prisma.user.findUnique({
      where: { phone },
      select: {
        id: true,
        name: true,
        phone: true,
        password: true,
        role: true,
        email: true,
      },
    });

    if (!user) {
      return res.status(401).json({ error: 'Số điện thoại chưa được đăng ký.' });
    }

    const match = await bcrypt.compare(password, user.password);
    if (!match) {
      return res.status(401).json({ error: 'Mật khẩu không chính xác!' });
    }

    return res.status(200).json({ message: 'Đăng nhập thành công', user: {
      id: user.id,
      name: user.name,
      phone: user.phone,
      role: user.role,
      email: user.email,
    } });
  } catch (err) {
    console.error('Lỗi login:', err);
    return res.status(500).json({ error: 'Lỗi máy chủ' });
  }
});
// 🔹 Lấy thông tin người dùng theo ID
router.get("/user/:id", async (req, res) => {
  try {
    const userId = parseInt(req.params.id);
    const user = await prisma.user.findUnique({
      where: { id: userId },
      select: {
        id: true,
        name: true,
        phone: true,
        email: true,
        gender: true,
      },
    });

    if (!user) {
      return res.status(404).json({ success: false, message: "Không tìm thấy người dùng!" });
    }

    res.json({ success: true, data: user });
  } catch (error) {
    console.error("❌ Lỗi khi lấy thông tin người dùng:", error);
    res.status(500).json({ success: false, message: "Lỗi server", error: error.message });
  }
});

/* =========================
    API: Xóa người dùng
========================= */
router.delete('/users/:id', async (req, res) => {
  try {
    await prisma.user.delete({
      where: { id: parseInt(req.params.id) },
    });
    res.json({ message: '🗑️ Xóa người dùng thành công.' });
  } catch (err) {
    res.status(400).json({ error: err.message });
  }
});



/* =========================
    Kiểm tra backend
========================= */
router.get('/', (req, res) => {
  res.send('Backend đang chạy. Dùng /auth/register để đăng ký tài khoản.');
});

module.exports = router;
