const express = require('express');
const mongoose = require('mongoose');
const cors = require('cors');
const User = require('./models/User');
const bcrypt = require('bcrypt');
const jwt = require('jsonwebtoken');
const multer = require('multer');
const path = require('path');
const fs = require('fs');
require('dotenv').config(); 

const app = express();
app.use(cors());
app.use(express.json());
app.use('/uploads', express.static('uploads')); 

const PORT = process.env.PORT || 3000;
const MONGO_URI = process.env.MONGO_URI;
const JWT_SECRET = process.env.JWT_SECRET;

mongoose.connect(MONGO_URI, {
  useNewUrlParser: true,
  useUnifiedTopology: true
}).then(() => console.log("✅ MongoDB connected"))
  .catch(err => console.error("❌ MongoDB error:", err));

// --------------------------- AUTH ---------------------------
app.post('/register', async (req, res) => {
  try {
    const { email, password } = req.body;
    const existingUser = await User.findOne({ email });
    if (existingUser) return res.status(409).json({ message: "Email already registered" });

    const hashedPassword = await bcrypt.hash(password, 10);
    const user = new User({ ...req.body, password: hashedPassword });
    await user.save();
    res.status(201).json({ message: "User registered!" });
  } catch (error) {
    res.status(500).json({ message: "Error: " + error.message });
  }
});

app.post('/login', async (req, res) => {
  try {
    const { email, password } = req.body;
    const user = await User.findOne({ email });

    if (!user) return res.status(404).send("User not found");
    const isMatch = await bcrypt.compare(password, user.password);
    if (!isMatch) return res.status(401).send("Invalid password");

    const token = jwt.sign({ id: user._id, email: user.email }, JWT_SECRET, { expiresIn: '25d' });

    res.status(200).json({
      token,
      user: {
        name: user.name,
        email: user.email,
        phone: user.phone,
        dob: user.dob,
        image: user.image || null
      }
    });
  } catch (error) {
    res.status(500).send("Server error: " + error.message);
  }
});

const authenticate = (req, res, next) => {
  const authHeader = req.headers.authorization;
  if (!authHeader) return res.status(401).send("Token missing");

  const token = authHeader.split(" ")[1];
  try {
    const decoded = jwt.verify(token, JWT_SECRET);
    req.user = decoded;
    next();
  } catch (err) {
    res.status(403).send("Invalid token");
  }
};

// --------------------------- IMAGE UPLOAD ---------------------------
const storage = multer.diskStorage({
  destination: (req, file, cb) => {
    const uploadPath = process.env.UPLOAD_FOLDER || 'uploads';
    if (!fs.existsSync(uploadPath)) fs.mkdirSync(uploadPath);
    cb(null, uploadPath);
  },
  filename: (req, file, cb) => {
    cb(null, Date.now() + path.extname(file.originalname));
  }
});
const upload = multer({ storage });

app.post('/upload-profile-pic', authenticate, upload.single('image'), async (req, res) => {
  try {
    const user = await User.findById(req.user.id);
    if (!user) return res.status(404).send("User not found");

    user.image = `/uploads/${req.file.filename}`;
    await user.save();

    res.json({ message: "Profile picture uploaded", imagePath: user.image });
  } catch (err) {
    res.status(500).send("Upload error: " + err.message);
  }
});

// --------------------------- REMINDERS ---------------------------
app.post('/api/user/addReminder', authenticate, async (req, res) => {
  try {
    const { medicine, time, dosage, repeat, days, note, icon } = req.body;
    const user = await User.findById(req.user.id);
    if (!user) return res.status(404).json({ error: "User not found" });

    const reminder = { medicineName: medicine, time, dosage, repeat, days, note, icon };
    user.reminders.push(reminder);
    await user.save();

    res.json({ success: true, reminders: user.reminders });
  } catch (error) {
    res.status(500).json({ error: "Failed to add reminder" });
  }
});

app.get('/api/user/reminders', authenticate, async (req, res) => {
  try {
    const user = await User.findById(req.user.id);
    if (!user) return res.status(404).json({ error: "User not found" });

    const remindersWithId = user.reminders.map(reminder => ({
      ...reminder.toObject(),
      id: reminder._id
    }));

    res.json(remindersWithId);
  } catch (error) {
    res.status(500).json({ error: "Failed to fetch reminders" });
  }
});

app.put('/api/user/updateReminder/:reminderId', authenticate, async (req, res) => {
  try {
    const user = await User.findById(req.user.id);
    if (!user) return res.status(404).json({ error: "User not found" });

    const { reminderId } = req.params;
    const updatedData = { ...req.body, medicineName: req.body.medicine };

    const reminder = user.reminders.id(reminderId);
    if (!reminder) return res.status(404).json({ error: "Reminder not found" });

    Object.assign(reminder, updatedData);
    await user.save();

    res.json({ success: true, message: "Reminder updated", reminders: user.reminders });
  } catch (error) {
    res.status(500).json({ error: "Failed to update reminder" });
  }
});

app.patch('/api/user/removeDay/:id', authenticate, async (req, res) => {
  const user = await User.findById(req.user.id);
  if (!user) return res.status(404).send("User not found");

  const reminderId = req.params.id;
  const dayToRemove = req.query.day;

  const reminder = user.reminders.id(reminderId);
  if (!reminder) return res.status(404).send("Reminder not found");

  // Remove the day
  reminder.days = reminder.days.filter(day => day !== dayToRemove);

  // If no days left, remove the entire reminder from array
  if (reminder.days.length === 0) {
    user.reminders = user.reminders.filter(r => r._id.toString() !== reminderId);
  }

  await user.save();
  res.send({ success: true });
});



app.get('/check-email', async (req, res) => {
  const email = req.query.email;
  const user = await User.findOne({ email });
  res.status(200).send({ exists: !!user });
});

// ---------------------------
app.listen(PORT, () => {
  console.log(`✅ Server started on http://localhost:${PORT}`);
});
