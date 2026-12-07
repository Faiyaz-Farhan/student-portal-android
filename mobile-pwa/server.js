const http = require('http');
const fs = require('fs');
const path = require('path');
const os = require('os');
const crypto = require('crypto');

const PORT = Number(process.env.PORT) || 8080;
const DATA_FILE = path.join(__dirname, 'data.json');
const PUBLIC_DIR = path.join(__dirname, 'public');

function uuid() {
  return crypto.randomUUID();
}

function todayISO(offsetDays = 0) {
  const d = new Date(Date.now() + offsetDays * 86400000);
  return d.toISOString().slice(0, 10);
}

function nowISO() {
  return new Date().toISOString();
}

function computeLetter(score) {
  if (score >= 90) return 'A';
  if (score >= 80) return 'B';
  if (score >= 70) return 'C';
  if (score >= 60) return 'D';
  return 'F';
}

function letterToPoints(letter) {
  switch (letter) {
    case 'A': return 4.0;
    case 'B': return 3.0;
    case 'C': return 2.0;
    case 'D': return 1.0;
    default: return 0.0;
  }
}

function seedDefaults() {
  const admin = {
    id: uuid(), username: 'admin', password: 'admin123',
    fullName: 'System Administrator', email: 'admin@portal.edu', phone: '0000000000',
    role: 'ADMIN', active: true, createdAt: nowISO()
  };
  const t1 = {
    id: uuid(), username: 'teacher1', password: 'pass123',
    fullName: 'Dr. Alice Johnson', email: 'alice@portal.edu', phone: '1111111111',
    role: 'TEACHER', active: true, createdAt: nowISO(),
    teacherNumber: 'T001', department: 'Computer Science', title: 'Professor'
  };
  const t2 = {
    id: uuid(), username: 'teacher2', password: 'pass123',
    fullName: 'Mr. Bob Smith', email: 'bob@portal.edu', phone: '2222222222',
    role: 'TEACHER', active: true, createdAt: nowISO(),
    teacherNumber: 'T002', department: 'Mathematics', title: 'Lecturer'
  };
  const s1 = {
    id: uuid(), username: 'student1', password: 'pass123',
    fullName: 'John Doe', email: 'john@portal.edu', phone: '3333333333',
    role: 'STUDENT', active: true, createdAt: nowISO(),
    studentNumber: 'S001', major: 'Computer Science', year: 2,
    enrollmentDate: todayISO(), gpa: 3.0
  };
  const s2 = {
    id: uuid(), username: 'student2', password: 'pass123',
    fullName: 'Jane Roe', email: 'jane@portal.edu', phone: '4444444444',
    role: 'STUDENT', active: true, createdAt: nowISO(),
    studentNumber: 'S002', major: 'Mathematics', year: 1,
    enrollmentDate: todayISO(), gpa: 4.0
  };
  const s3 = {
    id: uuid(), username: 'student3', password: 'pass123',
    fullName: 'Mark Lee', email: 'mark@portal.edu', phone: '5555555555',
    role: 'STUDENT', active: true, createdAt: nowISO(),
    studentNumber: 'S003', major: 'Computer Science', year: 3,
    enrollmentDate: todayISO(), gpa: 2.0
  };

  const c1 = {
    id: uuid(), code: 'CS101', name: 'Intro to Programming',
    description: 'Basics of programming', credits: 3, teacherId: t1.id,
    semester: 'Fall 2026', capacity: 30, active: true
  };
  const c2 = {
    id: uuid(), code: 'CS201', name: 'Data Structures',
    description: 'DS and algorithms', credits: 4, teacherId: t1.id,
    semester: 'Fall 2026', capacity: 25, active: true
  };
  const c3 = {
    id: uuid(), code: 'MATH101', name: 'Calculus I',
    description: 'Differential calculus', credits: 4, teacherId: t2.id,
    semester: 'Fall 2026', capacity: 40, active: true
  };

  const e1 = { id: uuid(), studentId: s1.id, courseId: c1.id, enrolledDate: todayISO(), status: 'ACTIVE' };
  const e2 = { id: uuid(), studentId: s1.id, courseId: c2.id, enrolledDate: todayISO(), status: 'ACTIVE' };
  const e3 = { id: uuid(), studentId: s2.id, courseId: c1.id, enrolledDate: todayISO(), status: 'ACTIVE' };
  const e4 = { id: uuid(), studentId: s2.id, courseId: c3.id, enrolledDate: todayISO(), status: 'ACTIVE' };
  const e5 = { id: uuid(), studentId: s3.id, courseId: c2.id, enrolledDate: todayISO(), status: 'ACTIVE' };
  const e6 = { id: uuid(), studentId: s3.id, courseId: c3.id, enrolledDate: todayISO(), status: 'ACTIVE' };

  const grades = [
    { id: uuid(), studentId: s1.id, courseId: c1.id, enrollmentId: e1.id, score: 88.5, letterGrade: 'B', remarks: '', gradedDate: todayISO(), gradedBy: t1.id },
    { id: uuid(), studentId: s2.id, courseId: c1.id, enrollmentId: e3.id, score: 92.0, letterGrade: 'A', remarks: '', gradedDate: todayISO(), gradedBy: t1.id },
    { id: uuid(), studentId: s3.id, courseId: c2.id, enrollmentId: e5.id, score: 76.0, letterGrade: 'C', remarks: '', gradedDate: todayISO(), gradedBy: t1.id }
  ];

  const attendance = [
    { id: uuid(), studentId: s1.id, courseId: c1.id, date: todayISO(-1), status: 'PRESENT', note: '' },
    { id: uuid(), studentId: s2.id, courseId: c1.id, date: todayISO(-1), status: 'LATE', note: '' },
    { id: uuid(), studentId: s3.id, courseId: c2.id, date: todayISO(-1), status: 'ABSENT', note: '' }
  ];

  const notices = [
    { id: uuid(), title: 'Welcome to Student Portal', content: 'Welcome to the new student portal system. Explore your dashboard.', authorId: admin.id, targetRole: 'ALL', priority: 'NORMAL', createdAt: nowISO(), active: true },
    { id: uuid(), title: 'Exam Schedule', content: 'Midterm exams start next week. Check your course page.', authorId: admin.id, targetRole: 'STUDENT', priority: 'HIGH', createdAt: nowISO(), active: true },
    { id: uuid(), title: 'Faculty Meeting', content: 'Faculty meeting on Friday 3pm.', authorId: admin.id, targetRole: 'TEACHER', priority: 'NORMAL', createdAt: nowISO(), active: true }
  ];

  return {
    users: [admin, t1, t2, s1, s2, s3],
    courses: [c1, c2, c3],
    enrollments: [e1, e2, e3, e4, e5, e6],
    grades,
    attendance,
    notices
  };
}

function loadStore() {
  try {
    if (fs.existsSync(DATA_FILE)) {
      const raw = fs.readFileSync(DATA_FILE, 'utf8');
      const parsed = JSON.parse(raw);
      if (parsed && Array.isArray(parsed.users)) return parsed;
    }
  } catch (err) {
    console.error('Failed to read data.json:', err.message);
  }
  const seeded = seedDefaults();
  saveStore(seeded);
  return seeded;
}

function saveStore(store) {
  fs.writeFileSync(DATA_FILE, JSON.stringify(store, null, 2), 'utf8');
}

function recalculateStudentGpa(store, studentId) {
  const student = store.users.find(u => u.id === studentId && u.role === 'STUDENT');
  if (!student) return 0;
  const gs = store.grades.filter(g => g.studentId === studentId);
  let pts = 0;
  let crSum = 0;
  for (const g of gs) {
    const c = store.courses.find(x => x.id === g.courseId);
    const cr = c ? Number(c.credits || 0) : 0;
    crSum += cr;
    pts += letterToPoints(g.letterGrade) * cr;
  }
  student.gpa = crSum > 0 ? Number((pts / crSum).toFixed(2)) : 0.0;
  return student.gpa;
}

function readJsonBody(req) {
  return new Promise((resolve, reject) => {
    let body = '';
    req.on('data', chunk => {
      body += chunk;
      if (body.length > 1e6) {
        req.destroy();
        reject(new Error('Body too large'));
      }
    });
    req.on('end', () => {
      try {
        resolve(body ? JSON.parse(body) : {});
      } catch (e) {
        reject(new Error('Invalid JSON'));
      }
    });
    req.on('error', reject);
  });
}

function sendJson(res, status, data) {
  res.writeHead(status, {
    'Content-Type': 'application/json; charset=utf-8',
    'Cache-Control': 'no-store'
  });
  res.end(JSON.stringify(data));
}

function sanitizeUser(u) {
  if (!u) return null;
  const copy = { ...u };
  delete copy.password;
  return copy;
}

const MIME_TYPES = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'application/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.webmanifest': 'application/manifest+json; charset=utf-8',
  '.svg': 'image/svg+xml',
  '.png': 'image/png',
  '.ico': 'image/x-icon'
};

const server = http.createServer(async (req, res) => {
  const url = new URL(req.url, `http://${req.headers.host || 'localhost'}`);
  const pathname = url.pathname;

  if (pathname.startsWith('/api/')) {
    const store = loadStore();
    try {
      if (req.method === 'GET' && pathname === '/api/health') {
        return sendJson(res, 200, { ok: true });
      }

      if (req.method === 'POST' && pathname === '/api/login') {
        const { username, password } = await readJsonBody(req);
        if (!username || !password) {
          return sendJson(res, 400, { error: 'Please enter username and password.' });
        }
        const user = store.users.find(
          u => u.username.toLowerCase() === String(username).trim().toLowerCase() &&
               u.password === String(password) &&
               u.active
        );
        if (!user) {
          return sendJson(res, 401, { error: 'Invalid credentials or inactive account.' });
        }
        return sendJson(res, 200, { user: sanitizeUser(user) });
      }

      if (req.method === 'GET' && pathname === '/api/data') {
        return sendJson(res, 200, {
          users: store.users.map(sanitizeUser),
          courses: store.courses,
          enrollments: store.enrollments,
          grades: store.grades,
          attendance: store.attendance,
          notices: store.notices
        });
      }

      if (req.method === 'POST' && pathname === '/api/reset') {
        const seeded = seedDefaults();
        saveStore(seeded);
        return sendJson(res, 200, { ok: true });
      }

      // Student profile update
      if (req.method === 'PUT' && pathname === '/api/student/profile') {
        const { studentId, fullName, email, phone, major, year } = await readJsonBody(req);
        const s = store.users.find(u => u.id === studentId && u.role === 'STUDENT');
        if (!s) return sendJson(res, 404, { error: 'Student not found.' });
        if (fullName !== undefined) s.fullName = String(fullName).trim();
        if (email !== undefined) s.email = String(email).trim();
        if (phone !== undefined) s.phone = String(phone).trim();
        if (major !== undefined) s.major = String(major).trim();
        if (year !== undefined && Number(year) >= 1 && Number(year) <= 4) s.year = Number(year);
        saveStore(store);
        return sendJson(res, 200, { user: sanitizeUser(s) });
      }

      // Student enroll
      if (req.method === 'POST' && pathname === '/api/student/enroll') {
        const { studentId, courseId } = await readJsonBody(req);
        const s = store.users.find(u => u.id === studentId && u.role === 'STUDENT');
        const c = store.courses.find(x => x.id === courseId && x.active);
        if (!s || !c) return sendJson(res, 404, { error: 'Student or course not found.' });
        const exists = store.enrollments.find(e => e.studentId === studentId && e.courseId === courseId);
        if (exists) return sendJson(res, 409, { error: 'Already enrolled.' });
        const activeCount = store.enrollments.filter(e => e.courseId === courseId && e.status === 'ACTIVE').length;
        if (c.capacity > 0 && activeCount >= c.capacity) {
          return sendJson(res, 409, { error: 'Course capacity reached.' });
        }
        const en = { id: uuid(), studentId, courseId, enrolledDate: todayISO(), status: 'ACTIVE' };
        store.enrollments.push(en);
        saveStore(store);
        return sendJson(res, 201, { enrollment: en });
      }

      // Teacher add course
      if (req.method === 'POST' && pathname === '/api/courses') {
        const { code, name, description, credits, teacherId, semester, capacity } = await readJsonBody(req);
        if (!code || !name || !teacherId) return sendJson(res, 400, { error: 'Code and name are required.' });
        const cr = Number(credits);
        const cap = Number(capacity);
        if (!Number.isFinite(cr) || !Number.isFinite(cap) || cr <= 0 || cap <= 0) {
          return sendJson(res, 400, { error: 'Credits and capacity must be positive numbers.' });
        }
        const course = {
          id: uuid(),
          code: String(code).trim(),
          name: String(name).trim(),
          description: String(description || '').trim(),
          credits: cr,
          teacherId,
          semester: String(semester || 'Fall 2026').trim(),
          capacity: cap,
          active: true
        };
        store.courses.push(course);
        saveStore(store);
        return sendJson(res, 201, { course });
      }

      // Delete course (teacher or admin)
      if (req.method === 'DELETE' && pathname.startsWith('/api/courses/')) {
        const id = pathname.split('/').pop();
        const idx = store.courses.findIndex(c => c.id === id);
        if (idx === -1) return sendJson(res, 404, { error: 'Course not found.' });
        store.courses.splice(idx, 1);
        saveStore(store);
        return sendJson(res, 200, { ok: true });
      }

      // Admin reassign course teacher
      if (req.method === 'PUT' && pathname.match(/^\/api\/courses\/[^/]+\/teacher$/)) {
        const id = pathname.split('/')[3];
        const { teacherId } = await readJsonBody(req);
        const c = store.courses.find(x => x.id === id);
        if (!c) return sendJson(res, 404, { error: 'Course not found.' });
        c.teacherId = teacherId;
        saveStore(store);
        return sendJson(res, 200, { course: c });
      }

      // Teacher save/update grade
      if (req.method === 'POST' && pathname === '/api/grades') {
        const { studentId, courseId, score, remarks, gradedBy } = await readJsonBody(req);
        const num = Number(score);
        if (!studentId || !courseId || !Number.isFinite(num) || num < 0 || num > 100) {
          return sendJson(res, 400, { error: 'Select course/student and enter score 0-100.' });
        }
        const en = store.enrollments.find(e => e.studentId === studentId && e.courseId === courseId);
        let existing = store.grades.find(g => g.studentId === studentId && g.courseId === courseId);
        if (existing) {
          existing.score = num;
          existing.letterGrade = computeLetter(num);
          existing.remarks = String(remarks || '').trim();
          existing.gradedBy = gradedBy;
          existing.gradedDate = todayISO();
        } else {
          existing = {
            id: uuid(),
            studentId,
            courseId,
            enrollmentId: en ? en.id : null,
            score: num,
            letterGrade: computeLetter(num),
            remarks: String(remarks || '').trim(),
            gradedDate: todayISO(),
            gradedBy
          };
          store.grades.push(existing);
        }
        recalculateStudentGpa(store, studentId);
        saveStore(store);
        return sendJson(res, 200, { grade: existing });
      }

      // Teacher save attendance batch
      if (req.method === 'POST' && pathname === '/api/attendance') {
        const { courseId, date, entries } = await readJsonBody(req);
        if (!courseId || !date || !Array.isArray(entries)) {
          return sendJson(res, 400, { error: 'Course, date, and entries are required.' });
        }
        for (const item of entries) {
          store.attendance = store.attendance.filter(
            a => !(a.studentId === item.studentId && a.courseId === courseId && a.date === date)
          );
          store.attendance.push({
            id: uuid(),
            studentId: item.studentId,
            courseId,
            date,
            status: item.status || 'PRESENT',
            note: item.note || ''
          });
        }
        saveStore(store);
        return sendJson(res, 200, { ok: true });
      }

      // Admin add user
      if (req.method === 'POST' && pathname === '/api/users') {
        const { username, password, fullName, email, role, extra } = await readJsonBody(req);
        if (!username || !password || !fullName) {
          return sendJson(res, 400, { error: 'Username, password, and full name are required.' });
        }
        const uname = String(username).trim();
        if (store.users.some(u => u.username.toLowerCase() === uname.toLowerCase())) {
          return sendJson(res, 409, { error: 'Username already exists.' });
        }
        const r = String(role || 'STUDENT').toUpperCase();
        let nu = {
          id: uuid(),
          username: uname,
          password: String(password).trim(),
          fullName: String(fullName).trim(),
          email: String(email || '').trim(),
          phone: '',
          role: r,
          active: true,
          createdAt: nowISO()
        };
        if (r === 'STUDENT') {
          nu = {
            ...nu,
            studentNumber: 'S' + (store.users.length + 1),
            major: String(extra || '').trim() || 'Undeclared',
            year: 1,
            enrollmentDate: todayISO(),
            gpa: 0.0
          };
        } else if (r === 'TEACHER') {
          nu = {
            ...nu,
            teacherNumber: 'T' + (store.users.length + 1),
            department: String(extra || '').trim() || 'General',
            title: 'Lecturer'
          };
        }
        store.users.push(nu);
        saveStore(store);
        return sendJson(res, 201, { user: sanitizeUser(nu) });
      }

      // Admin toggle user active
      if (req.method === 'PUT' && pathname.match(/^\/api\/users\/[^/]+\/toggle$/)) {
        const id = pathname.split('/')[3];
        const u = store.users.find(x => x.id === id);
        if (!u) return sendJson(res, 404, { error: 'User not found.' });
        u.active = !u.active;
        saveStore(store);
        return sendJson(res, 200, { user: sanitizeUser(u) });
      }

      // Admin delete user
      if (req.method === 'DELETE' && pathname.startsWith('/api/users/')) {
        const id = pathname.split('/').pop();
        const u = store.users.find(x => x.id === id);
        if (!u) return sendJson(res, 404, { error: 'User not found.' });
        if (u.role === 'ADMIN' && store.users.filter(x => x.role === 'ADMIN').length <= 1) {
          return sendJson(res, 400, { error: 'Cannot delete the last admin.' });
        }
        store.users = store.users.filter(x => x.id !== id);
        saveStore(store);
        return sendJson(res, 200, { ok: true });
      }

      // Admin post notice
      if (req.method === 'POST' && pathname === '/api/notices') {
        const { title, content, authorId, targetRole, priority } = await readJsonBody(req);
        if (!title || !String(title).trim()) {
          return sendJson(res, 400, { error: 'Title required.' });
        }
        const notice = {
          id: uuid(),
          title: String(title).trim(),
          content: String(content || '').trim(),
          authorId: authorId || '',
          targetRole: targetRole || 'ALL',
          priority: priority || 'NORMAL',
          createdAt: nowISO(),
          active: true
        };
        store.notices.push(notice);
        saveStore(store);
        return sendJson(res, 201, { notice });
      }

      // Admin delete notice
      if (req.method === 'DELETE' && pathname.startsWith('/api/notices/')) {
        const id = pathname.split('/').pop();
        store.notices = store.notices.filter(n => n.id !== id);
        saveStore(store);
        return sendJson(res, 200, { ok: true });
      }

      return sendJson(res, 404, { error: 'API route not found.' });
    } catch (err) {
      return sendJson(res, 400, { error: err.message || 'Bad request' });
    }
  }

  // Static files
  let relPath = pathname === '/' ? '/index.html' : pathname;
  relPath = path.normalize(relPath).replace(/^(\.\.[/\\])+/, '');
  const filePath = path.join(PUBLIC_DIR, relPath);
  if (!filePath.startsWith(PUBLIC_DIR)) {
    res.writeHead(403);
    return res.end('Forbidden');
  }
  fs.readFile(filePath, (err, content) => {
    if (err) {
      res.writeHead(404);
      return res.end('Not found');
    }
    const ext = path.extname(filePath);
    res.writeHead(200, { 'Content-Type': MIME_TYPES[ext] || 'application/octet-stream' });
    res.end(content);
  });
});

function getLanUrls(port) {
  const urls = [];
  const nets = os.networkInterfaces();
  for (const name of Object.keys(nets)) {
    for (const net of nets[name] || []) {
      if (net.family === 'IPv4' && !net.internal) {
        urls.push(`http://${net.address}:${port}`);
      }
    }
  }
  return urls;
}

if (require.main === module) {
  loadStore();
  server.listen(PORT, '0.0.0.0', () => {
    console.log('===============================================');
    console.log(' Student Portal Android/Mobile Server Running!');
    console.log(` Local URL : http://localhost:${PORT}`);
    for (const u of getLanUrls(PORT)) {
      console.log(` Phone URL : ${u}  <-- Open this in Android Chrome`);
    }
    console.log(' Tip: In Chrome on Android, tap Menu -> "Add to Home screen"');
    console.log('      or "Install app" to run it like a native Android app.');
    console.log('===============================================');
  });
}

module.exports = { server, loadStore, seedDefaults, DATA_FILE };
