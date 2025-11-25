require('dotenv').config();
const express = require('express');
const bcrypt = require('bcryptjs');
const router = express.Router();
const supabase = require('../lib/supabase');

/* =========================
   API: Đăng ký tài khoản
   ========================= */
router.post('/register', async (req, res) => {
  try {
    const { name, phone, password } = req.body;
    console.log("Received body:", req.body);

    if (!name || !phone || !password) {
      return res.status(400).json({ error: 'Vui lòng nhập đầy đủ thông tin.' });
    }

    // Kiểm tra trùng số điện thoại
    const { data: existingUser } = await supabase
      .from('users')
      .select('*')
      .eq('phone', phone)
      .single();

    if (existingUser) {
      return res.status(400).json({ error: 'Số điện thoại đã được đăng ký.' });
    }

    // Mã hóa mật khẩu
    const hashedPassword = await bcrypt.hash(password, 10);

    // Tạo user mới trong bảng users
    const { data: newUser, error: insertError } = await supabase
      .from('users')
      .insert([{ name, phone, password: hashedPassword }])
      .select()
      .single();

    if (insertError) throw insertError;

    res.status(201).json({
      message: 'Đăng ký tài khoản thành công!',
      user: {
        id: newUser.id,
        name: newUser.name,
        phone: newUser.phone,
        createdAt: newUser.created_at,
      },
    });
  } catch (err) {
    console.error('Lỗi đăng ký:', err);
    res.status(500).json({ error: 'Lỗi máy chủ.' });
  }
});

/* =========================
   API: Đăng nhập
   ========================= */
router.post('/login', async (req, res) => {
  try {
    const { phone, password } = req.body;

    if (!phone || !password) {
      return res.status(400).json({ error: 'Vui lòng nhập số điện thoại và mật khẩu.' });
    }

    // Lấy user từ bảng users
    const { data: user } = await supabase
      .from('users')
      .select('*')
      .eq('phone', phone)
      .single();

    if (!user) {
      return res.status(401).json({ error: 'Số điện thoại chưa được đăng ký.' });
    }

    const match = await bcrypt.compare(password, user.password);
    if (!match) {
      return res.status(401).json({ error: 'Mật khẩu không chính xác!' });
    }

    // Trả về thông tin user (có thể thêm token nếu muốn)
    res.status(200).json({
      message: 'Đăng nhập thành công',
      user: {
        id: user.id,
        name: user.name,
        phone: user.phone,
        role: user.role || null,
        email: user.email || null,
      },
    });
  } catch (err) {
    console.error('Lỗi login:', err);
    res.status(500).json({ error: 'Lỗi máy chủ.' });
  }
});

/* =========================
   API: Lấy thông tin người dùng theo ID
   ========================= */
router.get('/user/:id', async (req, res) => {
  try {
    // Accept string id (UUID) rather than parsing to int
    const userId = req.params.id;

    const { data: user } = await supabase
      .from('users')
      .select('id, name, phone, email, role')
      .eq('id', userId)
      .single();

    if (!user) {
      return res.status(404).json({ success: false, message: 'Không tìm thấy người dùng!' });
    }

    res.json({ success: true, data: user });
  } catch (err) {
    console.error('Lỗi lấy user:', err);
    res.status(500).json({ success: false, message: 'Lỗi server.' });
  }
});

/* =========================
   API: Xóa người dùng
   ========================= */
router.delete('/user/:id', async (req, res) => {
  try {
    const userId = req.params.id;

    const { error } = await supabase
      .from('users')
      .delete()
      .eq('id', userId);

    if (error) throw error;

    res.json({ message: 'Xóa người dùng thành công.' });
  } catch (err) {
    console.error('Lỗi xóa user:', err);
    res.status(400).json({ error: err.message });
  }
});

router.get('/', (req, res) => {
  res.send('Backend đang chạy. Dùng /register hoặc /login để thử.');
});

module.exports = router;