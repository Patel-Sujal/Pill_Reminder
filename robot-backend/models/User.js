const mongoose = require('mongoose');

const reminderSchema = new mongoose.Schema({
  medicineName: { type: String, required: true },
  time: { type: String, required: true },
  dosage: { type: String, required: true },
  repeat: { type: Boolean, default: false },
  days: { type: [String], default: [] },
  note: { type: String, default: "" },
  icon: { type: String, default: "set_medicine.png" }
}, { _id: true, timestamps: true });

const userSchema = new mongoose.Schema({
  name: { type: String, required: true },
  email: { type: String, unique: true, required: true, index: true },
  password: { type: String, required: true },
  phone: { type: String, default: "" },
  dob: { type: String, default: "" },
  image: { type: String, default: "" },
  reminders: { type: [reminderSchema], default: [] }
}, { timestamps: true });

module.exports = mongoose.model('User', userSchema);
