/**
 * SecureDemo backend
 *
 * Minimal Express API for the SecureDemo Android demo app.
 * Endpoints:
 *   POST /login              -> { token }
 *   GET  /me                 -> user profile (requires Bearer token)
 *   GET  /premium/check      -> { premium: boolean } (requires Bearer token)
 *   POST /admin/toggle-premium -> flips the signed-in user's premium flag (demo convenience, not real admin auth)
 *
 * Run:
 *   npm install
 *   npm start
 * Then expose it with ngrok:
 *   ngrok http 3000
 */

const express = require("express");
const cors = require("cors");
const jwt = require("jsonwebtoken");

const app = express();
app.use(cors());
app.use(express.json());

const PORT = process.env.PORT || 3000;
const JWT_SECRET = process.env.JWT_SECRET || "securedemo-dev-secret-change-me";

// Two in-memory demo accounts: one free, one already premium. Not meant
// for production use - plaintext passwords, no persistence.
const USERS = [
  {
    id: 1001,
    username: "demo",
    password: "demo1234",
    email: "demo@securedemo.app",
    name: "Demo User",
    memberSince: "2025",
    premium: false,
  },
  {
    id: 1002,
    username: "premium",
    password: "premium1234",
    email: "premium@securedemo.app",
    name: "Premium User",
    memberSince: "2024",
    premium: true,
  },
];

function findUserByUsername(username) {
  return USERS.find((u) => u.username === username);
}

function findUserById(id) {
  return USERS.find((u) => u.id === id);
}

function authenticate(req, res, next) {
  const header = req.headers["authorization"] || "";
  const token = header.startsWith("Bearer ") ? header.slice(7) : null;
  if (!token) {
    return res.status(401).json({ error: "Missing token" });
  }
  try {
    const payload = jwt.verify(token, JWT_SECRET);
    const user = findUserById(payload.userId);
    if (!user) {
      return res.status(401).json({ error: "Unknown user" });
    }
    req.user = user;
    next();
  } catch (err) {
    return res.status(401).json({ error: "Invalid or expired token" });
  }
}

app.post("/login", (req, res) => {
  const { username, password } = req.body || {};

  if (!username || !password) {
    return res.status(400).json({ error: "Username and password are required" });
  }

  const user = findUserByUsername(username);
  if (!user || user.password !== password) {
    return res.status(401).json({ error: "Invalid credentials" });
  }

  const token = jwt.sign(
    { userId: user.id, username: user.username },
    JWT_SECRET,
    { expiresIn: "2h" }
  );

  res.json({ token });
});

app.get("/me", authenticate, (req, res) => {
  const user = req.user;
  res.json({
    id: user.id,
    username: user.username,
    email: user.email,
    name: user.name,
    memberSince: user.memberSince,
  });
});

app.get("/premium/check", authenticate, (req, res) => {
  res.json({ premium: req.user.premium });
});

// Demo-only convenience endpoint to flip premium state live during a talk,
// without needing a proxy. Not real admin auth - do not ship this as-is.
app.post("/admin/toggle-premium", authenticate, (req, res) => {
  req.user.premium = !req.user.premium;
  res.json({ premium: req.user.premium });
});

app.get("/health", (req, res) => {
  res.json({ status: "ok" });
});

app.listen(PORT, () => {
  console.log(`SecureDemo backend listening on port ${PORT}`);
  console.log(`Normal account  -> username: "demo", password: "demo1234" (premium: false)`);
  console.log(`Premium account -> username: "premium", password: "premium1234" (premium: true)`);
});
