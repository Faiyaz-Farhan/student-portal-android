(() => {
  const LOCAL_STORE_KEY = 'sp_standalone_store_v1';

  const state = {
    mode: 'server', // 'server' | 'local'
    user: null,
    data: null,
    tab: null,
    adminUserFilter: 'ALL',
    teacherGradeCourseId: '',
    teacherAttCourseId: '',
    teacherAttDate: new Date().toISOString().slice(0, 10),
    deferredPrompt: null
  };

  const $ = id => document.getElementById(id);

  function esc(str) {
    return String(str ?? '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  let toastTimer = null;
  function showToast(msg) {
    const el = $('toast');
    el.textContent = msg;
    el.classList.remove('hidden');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => el.classList.add('hidden'), 2600);
  }

  function uuid() {
    if (crypto && crypto.randomUUID) return crypto.randomUUID();
    return 'id-' + Math.random().toString(36).slice(2) + Date.now().toString(36);
  }

  function todayISO(offsetDays = 0) {
    return new Date(Date.now() + offsetDays * 86400000).toISOString().slice(0, 10);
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

  function seedLocalDefaults() {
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

    const c1 = { id: uuid(), code: 'CS101', name: 'Intro to Programming', description: 'Basics of programming', credits: 3, teacherId: t1.id, semester: 'Fall 2026', capacity: 30, active: true };
    const c2 = { id: uuid(), code: 'CS201', name: 'Data Structures', description: 'DS and algorithms', credits: 4, teacherId: t1.id, semester: 'Fall 2026', capacity: 25, active: true };
    const c3 = { id: uuid(), code: 'MATH101', name: 'Calculus I', description: 'Differential calculus', credits: 4, teacherId: t2.id, semester: 'Fall 2026', capacity: 40, active: true };

    const e1 = { id: uuid(), studentId: s1.id, courseId: c1.id, enrolledDate: todayISO(), status: 'ACTIVE' };
    const e2 = { id: uuid(), studentId: s1.id, courseId: c2.id, enrolledDate: todayISO(), status: 'ACTIVE' };
    const e3 = { id: uuid(), studentId: s2.id, courseId: c1.id, enrolledDate: todayISO(), status: 'ACTIVE' };
    const e4 = { id: uuid(), studentId: s2.id, courseId: c3.id, enrolledDate: todayISO(), status: 'ACTIVE' };
    const e5 = { id: uuid(), studentId: s3.id, courseId: c2.id, enrolledDate: todayISO(), status: 'ACTIVE' };
    const e6 = { id: uuid(), studentId: s3.id, courseId: c3.id, enrolledDate: todayISO(), status: 'ACTIVE' };

    return {
      users: [admin, t1, t2, s1, s2, s3],
      courses: [c1, c2, c3],
      enrollments: [e1, e2, e3, e4, e5, e6],
      grades: [
        { id: uuid(), studentId: s1.id, courseId: c1.id, enrollmentId: e1.id, score: 88.5, letterGrade: 'B', remarks: '', gradedDate: todayISO(), gradedBy: t1.id },
        { id: uuid(), studentId: s2.id, courseId: c1.id, enrollmentId: e3.id, score: 92.0, letterGrade: 'A', remarks: '', gradedDate: todayISO(), gradedBy: t1.id },
        { id: uuid(), studentId: s3.id, courseId: c2.id, enrollmentId: e5.id, score: 76.0, letterGrade: 'C', remarks: '', gradedDate: todayISO(), gradedBy: t1.id }
      ],
      attendance: [
        { id: uuid(), studentId: s1.id, courseId: c1.id, date: todayISO(-1), status: 'PRESENT', note: '' },
        { id: uuid(), studentId: s2.id, courseId: c1.id, date: todayISO(-1), status: 'LATE', note: '' },
        { id: uuid(), studentId: s3.id, courseId: c2.id, date: todayISO(-1), status: 'ABSENT', note: '' }
      ],
      notices: [
        { id: uuid(), title: 'Welcome to Student Portal', content: 'Welcome to the new student portal system. Explore your dashboard.', authorId: admin.id, targetRole: 'ALL', priority: 'NORMAL', createdAt: nowISO(), active: true },
        { id: uuid(), title: 'Exam Schedule', content: 'Midterm exams start next week. Check your course page.', authorId: admin.id, targetRole: 'STUDENT', priority: 'HIGH', createdAt: nowISO(), active: true },
        { id: uuid(), title: 'Faculty Meeting', content: 'Faculty meeting on Friday 3pm.', authorId: admin.id, targetRole: 'TEACHER', priority: 'NORMAL', createdAt: nowISO(), active: true }
      ]
    };
  }

  function loadLocalStore() {
    try {
      const raw = localStorage.getItem(LOCAL_STORE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        if (parsed && Array.isArray(parsed.users)) return parsed;
      }
    } catch (_) {}
    const seeded = seedLocalDefaults();
    saveLocalStore(seeded);
    return seeded;
  }

  function saveLocalStore(store) {
    localStorage.setItem(LOCAL_STORE_KEY, JSON.stringify(store));
  }

  function sanitizeUser(u) {
    if (!u) return null;
    const copy = { ...u };
    delete copy.password;
    return copy;
  }

  function recalcLocalGpa(store, studentId) {
    const s = store.users.find(u => u.id === studentId && u.role === 'STUDENT');
    if (!s) return 0;
    const gs = store.grades.filter(g => g.studentId === studentId);
    let pts = 0, crSum = 0;
    for (const g of gs) {
      const c = store.courses.find(x => x.id === g.courseId);
      const cr = c ? Number(c.credits || 0) : 0;
      crSum += cr;
      pts += letterToPoints(g.letterGrade) * cr;
    }
    s.gpa = crSum > 0 ? Number((pts / crSum).toFixed(2)) : 0.0;
    return s.gpa;
  }

  function handleLocalApi(path, options = {}) {
    const method = (options.method || 'GET').toUpperCase();
    const body = options.body ? JSON.parse(options.body) : {};
    const store = loadLocalStore();

    if (method === 'POST' && path === '/api/login') {
      const u = store.users.find(
        x => x.username.toLowerCase() === String(body.username || '').trim().toLowerCase() &&
             x.password === String(body.password || '') && x.active
      );
      if (!u) throw new Error('Invalid credentials or inactive account.');
      return { user: sanitizeUser(u) };
    }

    if (method === 'GET' && path === '/api/data') {
      return {
        users: store.users.map(sanitizeUser),
        courses: store.courses,
        enrollments: store.enrollments,
        grades: store.grades,
        attendance: store.attendance,
        notices: store.notices
      };
    }

    if (method === 'PUT' && path === '/api/student/profile') {
      const s = store.users.find(u => u.id === body.studentId && u.role === 'STUDENT');
      if (!s) throw new Error('Student not found.');
      if (body.fullName !== undefined) s.fullName = String(body.fullName).trim();
      if (body.email !== undefined) s.email = String(body.email).trim();
      if (body.phone !== undefined) s.phone = String(body.phone).trim();
      if (body.major !== undefined) s.major = String(body.major).trim();
      if (body.year !== undefined) s.year = Number(body.year);
      saveLocalStore(store);
      return { user: sanitizeUser(s) };
    }

    if (method === 'POST' && path === '/api/student/enroll') {
      const c = store.courses.find(x => x.id === body.courseId && x.active);
      if (!c) throw new Error('Course not found.');
      if (store.enrollments.some(e => e.studentId === body.studentId && e.courseId === body.courseId)) {
        throw new Error('Already enrolled.');
      }
      const en = { id: uuid(), studentId: body.studentId, courseId: body.courseId, enrolledDate: todayISO(), status: 'ACTIVE' };
      store.enrollments.push(en);
      saveLocalStore(store);
      return { enrollment: en };
    }

    if (method === 'POST' && path === '/api/courses') {
      const course = {
        id: uuid(),
        code: String(body.code || '').trim(),
        name: String(body.name || '').trim(),
        description: String(body.description || '').trim(),
        credits: Number(body.credits || 3),
        teacherId: body.teacherId,
        semester: String(body.semester || 'Fall 2026').trim(),
        capacity: Number(body.capacity || 30),
        active: true
      };
      store.courses.push(course);
      saveLocalStore(store);
      return { course };
    }

    if (method === 'DELETE' && path.startsWith('/api/courses/')) {
      const id = path.split('/').pop();
      store.courses = store.courses.filter(c => c.id !== id);
      saveLocalStore(store);
      return { ok: true };
    }

    if (method === 'PUT' && /^\/api\/courses\/[^/]+\/teacher$/.test(path)) {
      const id = path.split('/')[3];
      const c = store.courses.find(x => x.id === id);
      if (!c) throw new Error('Course not found.');
      c.teacherId = body.teacherId;
      saveLocalStore(store);
      return { course: c };
    }

    if (method === 'POST' && path === '/api/grades') {
      const num = Number(body.score);
      if (!Number.isFinite(num) || num < 0 || num > 100) throw new Error('Score must be 0-100.');
      const en = store.enrollments.find(e => e.studentId === body.studentId && e.courseId === body.courseId);
      let existing = store.grades.find(g => g.studentId === body.studentId && g.courseId === body.courseId);
      if (existing) {
        existing.score = num;
        existing.letterGrade = computeLetter(num);
        existing.remarks = String(body.remarks || '').trim();
        existing.gradedBy = body.gradedBy;
        existing.gradedDate = todayISO();
      } else {
        existing = {
          id: uuid(),
          studentId: body.studentId,
          courseId: body.courseId,
          enrollmentId: en ? en.id : null,
          score: num,
          letterGrade: computeLetter(num),
          remarks: String(body.remarks || '').trim(),
          gradedDate: todayISO(),
          gradedBy: body.gradedBy
        };
        store.grades.push(existing);
      }
      recalcLocalGpa(store, body.studentId);
      saveLocalStore(store);
      return { grade: existing };
    }

    if (method === 'POST' && path === '/api/attendance') {
      for (const item of body.entries || []) {
        store.attendance = store.attendance.filter(
          a => !(a.studentId === item.studentId && a.courseId === body.courseId && a.date === body.date)
        );
        store.attendance.push({
          id: uuid(),
          studentId: item.studentId,
          courseId: body.courseId,
          date: body.date,
          status: item.status || 'PRESENT',
          note: ''
        });
      }
      saveLocalStore(store);
      return { ok: true };
    }

    if (method === 'POST' && path === '/api/users') {
      const uname = String(body.username || '').trim();
      if (!uname || !body.password || !body.fullName) throw new Error('Username, password, and full name are required.');
      if (store.users.some(u => u.username.toLowerCase() === uname.toLowerCase())) throw new Error('Username already exists.');
      const r = String(body.role || 'STUDENT').toUpperCase();
      let nu = {
        id: uuid(), username: uname, password: String(body.password).trim(),
        fullName: String(body.fullName).trim(), email: String(body.email || '').trim(),
        phone: '', role: r, active: true, createdAt: nowISO()
      };
      if (r === 'STUDENT') {
        nu = { ...nu, studentNumber: 'S' + (store.users.length + 1), major: String(body.extra || '').trim() || 'Undeclared', year: 1, enrollmentDate: todayISO(), gpa: 0.0 };
      } else if (r === 'TEACHER') {
        nu = { ...nu, teacherNumber: 'T' + (store.users.length + 1), department: String(body.extra || '').trim() || 'General', title: 'Lecturer' };
      }
      store.users.push(nu);
      saveLocalStore(store);
      return { user: sanitizeUser(nu) };
    }

    if (method === 'PUT' && /^\/api\/users\/[^/]+\/toggle$/.test(path)) {
      const id = path.split('/')[3];
      const u = store.users.find(x => x.id === id);
      if (!u) throw new Error('User not found.');
      u.active = !u.active;
      saveLocalStore(store);
      return { user: sanitizeUser(u) };
    }

    if (method === 'DELETE' && path.startsWith('/api/users/')) {
      const id = path.split('/').pop();
      const u = store.users.find(x => x.id === id);
      if (!u) throw new Error('User not found.');
      if (u.role === 'ADMIN' && store.users.filter(x => x.role === 'ADMIN').length <= 1) {
        throw new Error('Cannot delete the last admin.');
      }
      store.users = store.users.filter(x => x.id !== id);
      saveLocalStore(store);
      return { ok: true };
    }

    if (method === 'POST' && path === '/api/notices') {
      const notice = {
        id: uuid(),
        title: String(body.title || '').trim(),
        content: String(body.content || '').trim(),
        authorId: body.authorId || '',
        targetRole: body.targetRole || 'ALL',
        priority: body.priority || 'NORMAL',
        createdAt: nowISO(),
        active: true
      };
      store.notices.push(notice);
      saveLocalStore(store);
      return { notice };
    }

    if (method === 'DELETE' && path.startsWith('/api/notices/')) {
      const id = path.split('/').pop();
      store.notices = store.notices.filter(n => n.id !== id);
      saveLocalStore(store);
      return { ok: true };
    }

    throw new Error('Unsupported operation.');
  }

  async function api(path, options = {}) {
    if (state.mode === 'local') {
      return handleLocalApi(path, options);
    }
    const url = '.' + path;
    const res = await fetch(url, {
      headers: { 'Content-Type': 'application/json' },
      ...options
    });
    const json = await res.json().catch(() => ({}));
    if (!res.ok) throw new Error(json.error || `Request failed (${res.status})`);
    return json;
  }

  async function refreshData() {
    const data = await api('/api/data');
    state.data = data;
    if (state.user) {
      const fresh = data.users.find(u => u.id === state.user.id);
      if (fresh) state.user = fresh;
    }
  }

  function findCourse(id) {
    return state.data.courses.find(c => c.id === id);
  }

  function findUser(id) {
    return state.data.users.find(u => u.id === id);
  }

  function noticesForRole(role) {
    return state.data.notices
      .filter(n => n.active && (n.targetRole === 'ALL' || n.targetRole === role))
      .sort((a, b) => String(b.createdAt).localeCompare(String(a.createdAt)));
  }

  function getTabsForRole(role) {
    if (role === 'STUDENT') {
      return [
        { id: 'profile', label: 'Profile', icon: '👤' },
        { id: 'courses', label: 'Courses', icon: '📚' },
        { id: 'grades', label: 'Grades', icon: '🎓' },
        { id: 'attendance', label: 'Attend', icon: '🗓️' },
        { id: 'notices', label: 'Notices', icon: '📢' }
      ];
    }
    if (role === 'TEACHER') {
      return [
        { id: 'courses', label: 'Courses', icon: '📚' },
        { id: 'grades', label: 'Grades', icon: '📝' },
        { id: 'attendance', label: 'Attend', icon: '✅' },
        { id: 'students', label: 'Students', icon: '👥' },
        { id: 'notices', label: 'Notices', icon: '📢' }
      ];
    }
    return [
      { id: 'users', label: 'Users', icon: '👥' },
      { id: 'courses', label: 'Courses', icon: '📚' },
      { id: 'notices', label: 'Notices', icon: '📢' },
      { id: 'stats', label: 'Stats', icon: '📊' }
    ];
  }

  function render() {
    const topbar = $('topbar');
    const nav = $('bottom-nav');
    const main = $('main-content');

    if (!state.user) {
      topbar.classList.add('hidden');
      nav.classList.add('hidden');
      main.style.padding = '0';
      renderLogin(main);
      return;
    }

    main.style.padding = '';
    topbar.classList.remove('hidden');
    nav.classList.remove('hidden');
    $('topbar-title').textContent = state.user.fullName;
    $('topbar-role').textContent = state.user.role + (state.mode === 'local' ? ' • PHONE STORAGE' : '');

    const tabs = getTabsForRole(state.user.role);
    if (!state.tab || !tabs.some(t => t.id === state.tab)) {
      state.tab = tabs[0].id;
    }

    nav.innerHTML = tabs.map(t => `
      <button class="nav-item ${state.tab === t.id ? 'active' : ''}" data-tab="${t.id}">
        <span class="nav-icon">${t.icon}</span>
        <span>${t.label}</span>
      </button>
    `).join('');

    nav.querySelectorAll('.nav-item').forEach(btn => {
      btn.addEventListener('click', () => {
        state.tab = btn.dataset.tab;
        render();
      });
    });

    if (state.user.role === 'STUDENT') renderStudentTab(main);
    else if (state.user.role === 'TEACHER') renderTeacherTab(main);
    else renderAdminTab(main);
  }

  function renderLogin(root) {
    root.innerHTML = `
      <div class="login-wrap">
        <div class="login-hero">
          <div class="login-logo">SP</div>
          <h1 class="login-title">Student Portal</h1>
          <p class="login-subtitle">Sign in to operate on your phone</p>
        </div>

        <form id="login-form" class="card">
          <div class="field">
            <label for="login-username">Username</label>
            <input id="login-username" class="input" type="text" autocomplete="username" placeholder="e.g. student1" required />
          </div>
          <div class="field">
            <label for="login-password">Password</label>
            <input id="login-password" class="input" type="password" autocomplete="current-password" placeholder="Enter password" required />
          </div>
          <button type="submit" class="btn btn-primary btn-block">Sign In</button>
        </form>

        <div class="card">
          <div class="card-meta" style="margin-bottom:8px;"><strong>Quick Demo Tap</strong></div>
          <div class="chip-row">
            <button type="button" class="chip demo-btn" data-u="student1" data-p="pass123">Student (student1)</button>
            <button type="button" class="chip demo-btn" data-u="teacher1" data-p="pass123">Teacher (teacher1)</button>
            <button type="button" class="chip demo-btn" data-u="admin" data-p="admin123">Admin (admin)</button>
          </div>
        </div>
      </div>
    `;

    root.querySelectorAll('.demo-btn').forEach(b => {
      b.addEventListener('click', () => {
        $('login-username').value = b.dataset.u;
        $('login-password').value = b.dataset.p;
        $('login-form').requestSubmit();
      });
    });

    $('login-form').addEventListener('submit', async e => {
      e.preventDefault();
      const username = $('login-username').value.trim();
      const password = $('login-password').value;
      try {
        const res = await api('/api/login', {
          method: 'POST',
          body: JSON.stringify({ username, password })
        });
        state.user = res.user;
        sessionStorage.setItem('sp_user_id', res.user.id);
        await refreshData();
        state.tab = null;
        render();
        showToast(`Welcome, ${res.user.fullName}`);
      } catch (err) {
        showToast(err.message);
      }
    });
  }

  // ================= STUDENT =================
  function renderStudentTab(root) {
    const s = state.user;
    if (state.tab === 'profile') {
      const gs = state.data.grades.filter(g => g.studentId === s.id);
      let pts = 0, crSum = 0;
      for (const g of gs) {
        const c = findCourse(g.courseId);
        const cr = c ? Number(c.credits || 0) : 0;
        crSum += cr;
        pts += letterToPoints(g.letterGrade) * cr;
      }
      const gpa = crSum > 0 ? (pts / crSum).toFixed(2) : Number(s.gpa || 0).toFixed(2);
      const enrolledCount = state.data.enrollments.filter(e => e.studentId === s.id && e.status === 'ACTIVE').length;

      root.innerHTML = `
        <div class="stat-grid">
          <div class="stat-card">
            <div class="stat-value">${gpa}</div>
            <div class="stat-label">Current GPA</div>
          </div>
          <div class="stat-card">
            <div class="stat-value">${enrolledCount}</div>
            <div class="stat-label">Enrolled Courses</div>
          </div>
        </div>

        <div class="card">
          <div class="section-title">Student Details</div>
          <div class="kv-row"><span class="kv-k">Username</span><span class="kv-v">${esc(s.username)}</span></div>
          <div class="kv-row"><span class="kv-k">Student No.</span><span class="kv-v">${esc(s.studentNumber)}</span></div>
          <div class="kv-row"><span class="kv-k">Major</span><span class="kv-v">${esc(s.major)}</span></div>
          <div class="kv-row"><span class="kv-k">Year</span><span class="kv-v">Year ${esc(s.year)}</span></div>
          <div class="kv-row"><span class="kv-k">Enrolled Date</span><span class="kv-v">${esc(s.enrollmentDate)}</span></div>
        </div>

        <form id="student-profile-form" class="card">
          <div class="section-title">Update Profile</div>
          <div class="field"><label>Full Name</label><input name="fullName" class="input" value="${esc(s.fullName)}" required /></div>
          <div class="field"><label>Email</label><input name="email" type="email" class="input" value="${esc(s.email)}" /></div>
          <div class="field"><label>Phone</label><input name="phone" type="tel" class="input" value="${esc(s.phone)}" /></div>
          <div class="field"><label>Major</label><input name="major" class="input" value="${esc(s.major)}" /></div>
          <div class="field">
            <label>Year</label>
            <select name="year">
              ${[1, 2, 3, 4].map(y => `<option value="${y}" ${Number(s.year) === y ? 'selected' : ''}>Year ${y}</option>`).join('')}
            </select>
          </div>
          <button type="submit" class="btn btn-primary btn-block">Save Changes</button>
        </form>
      `;

      $('student-profile-form').addEventListener('submit', async e => {
        e.preventDefault();
        const fd = new FormData(e.target);
        try {
          const res = await api('/api/student/profile', {
            method: 'PUT',
            body: JSON.stringify({
              studentId: s.id,
              fullName: fd.get('fullName'),
              email: fd.get('email'),
              phone: fd.get('phone'),
              major: fd.get('major'),
              year: Number(fd.get('year'))
            })
          });
          state.user = res.user;
          await refreshData();
          render();
          showToast('Profile updated successfully.');
        } catch (err) {
          showToast(err.message);
        }
      });
      return;
    }

    if (state.tab === 'courses') {
      const ens = state.data.enrollments.filter(e => e.studentId === s.id);
      const enrolledIds = new Set(ens.map(e => e.courseId));
      const available = state.data.courses.filter(c => c.active && !enrolledIds.has(c.id));

      root.innerHTML = `
        <div class="section-title">Enrolled Courses (${ens.length})</div>
        ${ens.length === 0 ? `<div class="card card-meta">No enrolled courses.</div>` : ens.map(e => {
          const c = findCourse(e.courseId);
          if (!c) return '';
          const t = findUser(c.teacherId);
          return `
            <div class="card">
              <div class="card-header">
                <div class="card-title">${esc(c.code)} - ${esc(c.name)}</div>
                <span class="badge badge-green">${esc(e.status)}</span>
              </div>
              <div class="card-meta">
                Credits: ${esc(c.credits)} • ${esc(c.semester)}<br/>
                Teacher: ${esc(t ? t.fullName : 'Unassigned')}<br/>
                Enrolled: ${esc(e.enrolledDate)}
                ${c.description ? `<br/>${esc(c.description)}` : ''}
              </div>
            </div>
          `;
        }).join('')}

        <div class="section-title" style="margin-top:18px;">Available Courses (${available.length})</div>
        ${available.length === 0 ? `<div class="card card-meta">No more available courses to enroll.</div>` : available.map(c => {
          const t = findUser(c.teacherId);
          return `
            <div class="card">
              <div class="card-header">
                <div class="card-title">${esc(c.code)} - ${esc(c.name)}</div>
                <span class="badge badge-blue">${esc(c.credits)} cr</span>
              </div>
              <div class="card-meta">Teacher: ${esc(t ? t.fullName : 'Unassigned')} • ${esc(c.semester)}</div>
              <div class="card-actions">
                <button class="btn btn-primary btn-sm enroll-btn" data-course-id="${esc(c.id)}">Enroll Now</button>
              </div>
            </div>
          `;
        }).join('')}
      `;

      root.querySelectorAll('.enroll-btn').forEach(btn => {
        btn.addEventListener('click', async () => {
          try {
            await api('/api/student/enroll', {
              method: 'POST',
              body: JSON.stringify({ studentId: s.id, courseId: btn.dataset.courseId })
            });
            await refreshData();
            render();
            showToast('Enrolled successfully!');
          } catch (err) {
            showToast(err.message);
          }
        });
      });
      return;
    }

    if (state.tab === 'grades') {
      const gs = state.data.grades.filter(g => g.studentId === s.id);
      let pts = 0, crSum = 0;
      for (const g of gs) {
        const c = findCourse(g.courseId);
        const cr = c ? Number(c.credits || 0) : 0;
        crSum += cr;
        pts += letterToPoints(g.letterGrade) * cr;
      }
      const gpa = crSum > 0 ? (pts / crSum).toFixed(2) : '0.00';

      root.innerHTML = `
        <div class="card" style="background:var(--primary);color:#fff;">
          <div style="font-size:13px;opacity:0.8;">Cumulative GPA</div>
          <div style="font-size:32px;font-weight:800;">${gpa}</div>
          <div style="font-size:12px;opacity:0.85;">Based on ${gs.length} graded course(s)</div>
        </div>
        <div class="section-title">Course Grades</div>
        ${gs.length === 0 ? `<div class="card card-meta">No grades recorded yet.</div>` : gs.map(g => {
          const c = findCourse(g.courseId);
          return `
            <div class="card">
              <div class="card-header">
                <div class="card-title">${esc(c ? `${c.code} - ${c.name}` : g.courseId)}</div>
                <span class="badge badge-blue">Grade ${esc(g.letterGrade)}</span>
              </div>
              <div class="card-meta">
                Score: <strong>${Number(g.score).toFixed(1)}</strong> • Date: ${esc(g.gradedDate)}
                ${g.remarks ? `<br/>Remarks: ${esc(g.remarks)}` : ''}
              </div>
            </div>
          `;
        }).join('')}
      `;
      return;
    }

    if (state.tab === 'attendance') {
      const as = state.data.attendance.filter(a => a.studentId === s.id);
      const present = as.filter(a => a.status === 'PRESENT').length;
      const absent = as.filter(a => a.status === 'ABSENT').length;
      const late = as.filter(a => a.status === 'LATE').length;
      const badgeFor = st => st === 'PRESENT' ? 'badge-green' : st === 'ABSENT' ? 'badge-red' : st === 'LATE' ? 'badge-amber' : 'badge-gray';

      root.innerHTML = `
        <div class="stat-grid">
          <div class="stat-card"><div class="stat-value" style="color:var(--success);">${present}</div><div class="stat-label">Present</div></div>
          <div class="stat-card"><div class="stat-value" style="color:var(--danger);">${absent}</div><div class="stat-label">Absent</div></div>
          <div class="stat-card"><div class="stat-value" style="color:var(--warning);">${late}</div><div class="stat-label">Late</div></div>
          <div class="stat-card"><div class="stat-value">${as.length}</div><div class="stat-label">Total Sessions</div></div>
        </div>
        <div class="section-title">Attendance History</div>
        ${as.length === 0 ? `<div class="card card-meta">No attendance records.</div>` : as.map(a => {
          const c = findCourse(a.courseId);
          return `
            <div class="card">
              <div class="card-header">
                <div class="card-title">${esc(c ? c.code : a.courseId)}</div>
                <span class="badge ${badgeFor(a.status)}">${esc(a.status)}</span>
              </div>
              <div class="card-meta">Date: ${esc(a.date)}${a.note ? ` • ${esc(a.note)}` : ''}</div>
            </div>
          `;
        }).join('')}
      `;
      return;
    }

    if (state.tab === 'notices') {
      renderNoticesList(root, 'STUDENT');
    }
  }

  function renderNoticesList(root, role) {
    const ns = noticesForRole(role);
    const prioBadge = p => (p === 'URGENT' || p === 'HIGH') ? 'badge-red' : p === 'NORMAL' ? 'badge-blue' : 'badge-gray';
    root.innerHTML = `
      <div class="section-title">Notices & Announcements</div>
      ${ns.length === 0 ? `<div class="card card-meta">No notices.</div>` : ns.map(n => `
        <div class="card">
          <div class="card-header">
            <div class="card-title">${esc(n.title)}</div>
            <span class="badge ${prioBadge(n.priority)}">${esc(n.priority)}</span>
          </div>
          <div class="card-meta" style="margin-bottom:6px;">${esc(String(n.createdAt).slice(0, 10))}</div>
          <div style="font-size:14px;line-height:1.45;">${esc(n.content)}</div>
        </div>
      `).join('')}
    `;
  }

  // ================= TEACHER =================
  function renderTeacherTab(root) {
    const t = state.user;
    const myCourses = state.data.courses.filter(c => c.teacherId === t.id);

    if (state.tab === 'courses') {
      root.innerHTML = `
        <form id="teacher-add-course" class="card">
          <div class="section-title">Add New Course</div>
          <div class="field"><label>Code</label><input name="code" class="input" placeholder="e.g. CS301" required /></div>
          <div class="field"><label>Name</label><input name="name" class="input" placeholder="Course Name" required /></div>
          <div class="field"><label>Description</label><input name="description" class="input" placeholder="Short description" /></div>
          <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
            <div class="field"><label>Credits</label><input name="credits" type="number" class="input" value="3" min="1" required /></div>
            <div class="field"><label>Capacity</label><input name="capacity" type="number" class="input" value="30" min="1" required /></div>
          </div>
          <div class="field"><label>Semester</label><input name="semester" class="input" value="Fall 2026" required /></div>
          <button type="submit" class="btn btn-primary btn-block">Add Course</button>
        </form>

        <div class="section-title">My Courses (${myCourses.length})</div>
        ${myCourses.length === 0 ? `<div class="card card-meta">No courses assigned.</div>` : myCourses.map(c => {
          const enrolled = state.data.enrollments.filter(e => e.courseId === c.id && e.status === 'ACTIVE').length;
          return `
            <div class="card">
              <div class="card-header">
                <div class="card-title">${esc(c.code)} - ${esc(c.name)}</div>
                <span class="badge badge-blue">${enrolled}/${esc(c.capacity)}</span>
              </div>
              <div class="card-meta">Credits: ${esc(c.credits)} • ${esc(c.semester)}${c.description ? `<br/>${esc(c.description)}` : ''}</div>
              <div class="card-actions">
                <button class="btn btn-danger btn-sm del-course-btn" data-id="${esc(c.id)}">Delete Course</button>
              </div>
            </div>
          `;
        }).join('')}
      `;

      $('teacher-add-course').addEventListener('submit', async e => {
        e.preventDefault();
        const fd = new FormData(e.target);
        try {
          await api('/api/courses', {
            method: 'POST',
            body: JSON.stringify({
              code: fd.get('code'),
              name: fd.get('name'),
              description: fd.get('description'),
              credits: Number(fd.get('credits')),
              capacity: Number(fd.get('capacity')),
              semester: fd.get('semester'),
              teacherId: t.id
            })
          });
          await refreshData();
          render();
          showToast('Course added.');
        } catch (err) {
          showToast(err.message);
        }
      });

      root.querySelectorAll('.del-course-btn').forEach(btn => {
        btn.addEventListener('click', async () => {
          if (!confirm('Delete this course?')) return;
          try {
            await api(`/api/courses/${btn.dataset.id}`, { method: 'DELETE' });
            await refreshData();
            render();
            showToast('Course deleted.');
          } catch (err) {
            showToast(err.message);
          }
        });
      });
      return;
    }

    if (state.tab === 'grades') {
      if (!state.teacherGradeCourseId && myCourses.length) state.teacherGradeCourseId = myCourses[0].id;
      const enrolledStudents = state.teacherGradeCourseId
        ? state.data.enrollments
            .filter(e => e.courseId === state.teacherGradeCourseId && e.status === 'ACTIVE')
            .map(e => findUser(e.studentId))
            .filter(Boolean)
        : [];
      const myCourseIds = new Set(myCourses.map(c => c.id));
      const teacherGrades = state.data.grades.filter(g => myCourseIds.has(g.courseId));

      root.innerHTML = `
        <form id="teacher-grade-form" class="card">
          <div class="section-title">Grade Entry</div>
          <div class="field">
            <label>Course</label>
            <select id="grade-course-sel" name="courseId">
              ${myCourses.length === 0 ? `<option value="">No courses</option>` : myCourses.map(c =>
                `<option value="${esc(c.id)}" ${c.id === state.teacherGradeCourseId ? 'selected' : ''}>${esc(c.code)} - ${esc(c.name)}</option>`
              ).join('')}
            </select>
          </div>
          <div class="field">
            <label>Student</label>
            <select name="studentId">
              ${enrolledStudents.length === 0 ? `<option value="">No enrolled students</option>` : enrolledStudents.map(s =>
                `<option value="${esc(s.id)}">${esc(s.fullName)} (${esc(s.studentNumber)})</option>`
              ).join('')}
            </select>
          </div>
          <div class="field"><label>Score (0 - 100)</label><input name="score" type="number" step="0.1" min="0" max="100" class="input" placeholder="e.g. 89.5" required /></div>
          <div class="field"><label>Remarks</label><input name="remarks" class="input" placeholder="Optional remarks" /></div>
          <button type="submit" class="btn btn-primary btn-block" ${enrolledStudents.length === 0 ? 'disabled' : ''}>Save Grade</button>
        </form>

        <div class="section-title">Recorded Grades (${teacherGrades.length})</div>
        ${teacherGrades.length === 0 ? `<div class="card card-meta">No grades recorded yet.</div>` : teacherGrades.map(g => {
          const c = findCourse(g.courseId);
          const st = findUser(g.studentId);
          return `
            <div class="card">
              <div class="card-header">
                <div class="card-title">${esc(st ? st.fullName : g.studentId)}</div>
                <span class="badge badge-blue">${esc(g.letterGrade)} (${Number(g.score).toFixed(1)})</span>
              </div>
              <div class="card-meta">${esc(c ? c.code : g.courseId)} • ${esc(g.gradedDate)}${g.remarks ? ` • ${esc(g.remarks)}` : ''}</div>
            </div>
          `;
        }).join('')}
      `;

      $('grade-course-sel').addEventListener('change', e => {
        state.teacherGradeCourseId = e.target.value;
        render();
      });

      $('teacher-grade-form').addEventListener('submit', async e => {
        e.preventDefault();
        const fd = new FormData(e.target);
        try {
          await api('/api/grades', {
            method: 'POST',
            body: JSON.stringify({
              courseId: fd.get('courseId'),
              studentId: fd.get('studentId'),
              score: Number(fd.get('score')),
              remarks: fd.get('remarks'),
              gradedBy: t.id
            })
          });
          await refreshData();
          render();
          showToast('Grade saved.');
        } catch (err) {
          showToast(err.message);
        }
      });
      return;
    }

    if (state.tab === 'attendance') {
      if (!state.teacherAttCourseId && myCourses.length) state.teacherAttCourseId = myCourses[0].id;
      const enrolledStudents = state.teacherAttCourseId
        ? state.data.enrollments
            .filter(e => e.courseId === state.teacherAttCourseId && e.status === 'ACTIVE')
            .map(e => findUser(e.studentId))
            .filter(Boolean)
        : [];

      root.innerHTML = `
        <form id="teacher-att-form" class="card">
          <div class="section-title">Mark Attendance</div>
          <div class="field">
            <label>Course</label>
            <select id="att-course-sel">
              ${myCourses.length === 0 ? `<option value="">No courses</option>` : myCourses.map(c =>
                `<option value="${esc(c.id)}" ${c.id === state.teacherAttCourseId ? 'selected' : ''}>${esc(c.code)} - ${esc(c.name)}</option>`
              ).join('')}
            </select>
          </div>
          <div class="field">
            <label>Date</label>
            <input id="att-date-inp" type="date" class="input" value="${esc(state.teacherAttDate)}" />
          </div>
          ${enrolledStudents.length === 0 ? `<div class="card-meta" style="margin-bottom:12px;">No students enrolled in this course.</div>` : enrolledStudents.map(s => {
            const existing = state.data.attendance.find(
              a => a.studentId === s.id && a.courseId === state.teacherAttCourseId && a.date === state.teacherAttDate
            );
            const cur = existing ? existing.status : 'PRESENT';
            return `
              <div class="kv-row" style="align-items:center;">
                <span><strong>${esc(s.fullName)}</strong><br/><small style="color:var(--muted);">${esc(s.studentNumber)}</small></span>
                <select class="att-status-sel" data-student-id="${esc(s.id)}" style="width:auto;min-width:130px;padding:8px 10px;">
                  ${['PRESENT', 'ABSENT', 'LATE', 'EXCUSED'].map(st =>
                    `<option value="${st}" ${cur === st ? 'selected' : ''}>${st}</option>`
                  ).join('')}
                </select>
              </div>
            `;
          }).join('')}
          <button type="submit" class="btn btn-primary btn-block" style="margin-top:12px;" ${enrolledStudents.length === 0 ? 'disabled' : ''}>Save Attendance</button>
        </form>
      `;

      $('att-course-sel').addEventListener('change', e => {
        state.teacherAttCourseId = e.target.value;
        render();
      });
      $('att-date-inp').addEventListener('change', e => {
        state.teacherAttDate = e.target.value;
        render();
      });
      $('teacher-att-form').addEventListener('submit', async e => {
        e.preventDefault();
        const entries = Array.from(root.querySelectorAll('.att-status-sel')).map(sel => ({
          studentId: sel.dataset.studentId,
          status: sel.value
        }));
        try {
          await api('/api/attendance', {
            method: 'POST',
            body: JSON.stringify({
              courseId: state.teacherAttCourseId,
              date: state.teacherAttDate,
              entries
            })
          });
          await refreshData();
          render();
          showToast('Attendance saved.');
        } catch (err) {
          showToast(err.message);
        }
      });
      return;
    }

    if (state.tab === 'students') {
      const seen = new Set();
      const students = [];
      for (const c of myCourses) {
        for (const en of state.data.enrollments.filter(e => e.courseId === c.id && e.status === 'ACTIVE')) {
          if (seen.has(en.studentId)) continue;
          seen.add(en.studentId);
          const s = findUser(en.studentId);
          if (s) students.push(s);
        }
      }
      root.innerHTML = `
        <div class="section-title">Students in My Courses (${students.length})</div>
        ${students.length === 0 ? `<div class="card card-meta">No students enrolled yet.</div>` : students.map(s => `
          <div class="card">
            <div class="card-header">
              <div class="card-title">${esc(s.fullName)}</div>
              <span class="badge badge-blue">${esc(s.studentNumber)}</span>
            </div>
            <div class="card-meta">Major: ${esc(s.major)} • Year ${esc(s.year)}<br/>Email: ${esc(s.email)}</div>
          </div>
        `).join('')}
      `;
      return;
    }

    if (state.tab === 'notices') {
      renderNoticesList(root, 'TEACHER');
    }
  }

  // ================= ADMIN =================
  function renderAdminTab(root) {
    if (state.tab === 'users') {
      const filtered = state.data.users.filter(u => state.adminUserFilter === 'ALL' || u.role === state.adminUserFilter);

      root.innerHTML = `
        <form id="admin-add-user" class="card">
          <div class="section-title">Add New User</div>
          <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
            <div class="field"><label>Username</label><input name="username" class="input" required /></div>
            <div class="field"><label>Password</label><input name="password" class="input" required /></div>
          </div>
          <div class="field"><label>Full Name</label><input name="fullName" class="input" required /></div>
          <div class="field"><label>Email</label><input name="email" type="email" class="input" /></div>
          <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
            <div class="field">
              <label>Role</label>
              <select name="role">
                <option value="STUDENT">STUDENT</option>
                <option value="TEACHER">TEACHER</option>
                <option value="ADMIN">ADMIN</option>
              </select>
            </div>
            <div class="field"><label>Major / Dept</label><input name="extra" class="input" placeholder="e.g. CS" /></div>
          </div>
          <button type="submit" class="btn btn-primary btn-block">Add User</button>
        </form>

        <div class="section-title">Users (${filtered.length})</div>
        <div class="chip-row" style="margin-bottom:12px;">
          ${['ALL', 'STUDENT', 'TEACHER', 'ADMIN'].map(r =>
            `<button class="chip filter-chip ${state.adminUserFilter === r ? 'active' : ''}" data-role="${r}">${r}</button>`
          ).join('')}
        </div>

        ${filtered.map(u => `
          <div class="card">
            <div class="card-header">
              <div class="card-title">${esc(u.fullName)}</div>
              <span class="badge ${u.active ? 'badge-green' : 'badge-red'}">${u.active ? 'Active' : 'Inactive'}</span>
            </div>
            <div class="card-meta">@${esc(u.username)} • ${esc(u.role)}${u.email ? ` • ${esc(u.email)}` : ''}</div>
            <div class="card-actions">
              <button class="btn btn-secondary btn-sm toggle-user-btn" data-id="${esc(u.id)}">${u.active ? 'Deactivate' : 'Activate'}</button>
              <button class="btn btn-danger btn-sm del-user-btn" data-id="${esc(u.id)}">Delete</button>
            </div>
          </div>
        `).join('')}
      `;

      $('admin-add-user').addEventListener('submit', async e => {
        e.preventDefault();
        const fd = new FormData(e.target);
        try {
          await api('/api/users', {
            method: 'POST',
            body: JSON.stringify({
              username: fd.get('username'),
              password: fd.get('password'),
              fullName: fd.get('fullName'),
              email: fd.get('email'),
              role: fd.get('role'),
              extra: fd.get('extra')
            })
          });
          await refreshData();
          render();
          showToast('User added.');
        } catch (err) {
          showToast(err.message);
        }
      });

      root.querySelectorAll('.filter-chip').forEach(c => {
        c.addEventListener('click', () => {
          state.adminUserFilter = c.dataset.role;
          render();
        });
      });

      root.querySelectorAll('.toggle-user-btn').forEach(b => {
        b.addEventListener('click', async () => {
          try {
            await api(`/api/users/${b.dataset.id}/toggle`, { method: 'PUT' });
            await refreshData();
            render();
            showToast('User status updated.');
          } catch (err) {
            showToast(err.message);
          }
        });
      });

      root.querySelectorAll('.del-user-btn').forEach(b => {
        b.addEventListener('click', async () => {
          if (!confirm('Delete this user?')) return;
          try {
            await api(`/api/users/${b.dataset.id}`, { method: 'DELETE' });
            await refreshData();
            render();
            showToast('User deleted.');
          } catch (err) {
            showToast(err.message);
          }
        });
      });
      return;
    }

    if (state.tab === 'courses') {
      const teachers = state.data.users.filter(u => u.role === 'TEACHER');
      root.innerHTML = `
        <div class="section-title">All Courses (${state.data.courses.length})</div>
        ${state.data.courses.length === 0 ? `<div class="card card-meta">No courses.</div>` : state.data.courses.map(c => {
          const enrolled = state.data.enrollments.filter(e => e.courseId === c.id && e.status === 'ACTIVE').length;
          return `
            <div class="card">
              <div class="card-header">
                <div class="card-title">${esc(c.code)} - ${esc(c.name)}</div>
                <span class="badge badge-blue">${enrolled}/${esc(c.capacity)}</span>
              </div>
              <div class="card-meta" style="margin-bottom:8px;">Credits: ${esc(c.credits)} • ${esc(c.semester)}</div>
              <div class="field" style="margin-bottom:8px;">
                <label>Assigned Teacher</label>
                <select class="reassign-teacher" data-course-id="${esc(c.id)}">
                  ${teachers.map(t => `<option value="${esc(t.id)}" ${t.id === c.teacherId ? 'selected' : ''}>${esc(t.fullName)}</option>`).join('')}
                </select>
              </div>
              <button class="btn btn-danger btn-sm admin-del-course" data-id="${esc(c.id)}">Delete Course</button>
            </div>
          `;
        }).join('')}
      `;

      root.querySelectorAll('.reassign-teacher').forEach(sel => {
        sel.addEventListener('change', async () => {
          try {
            await api(`/api/courses/${sel.dataset.courseId}/teacher`, {
              method: 'PUT',
              body: JSON.stringify({ teacherId: sel.value })
            });
            await refreshData();
            showToast('Teacher reassigned.');
          } catch (err) {
            showToast(err.message);
          }
        });
      });

      root.querySelectorAll('.admin-del-course').forEach(btn => {
        btn.addEventListener('click', async () => {
          if (!confirm('Delete this course?')) return;
          try {
            await api(`/api/courses/${btn.dataset.id}`, { method: 'DELETE' });
            await refreshData();
            render();
            showToast('Course deleted.');
          } catch (err) {
            showToast(err.message);
          }
        });
      });
      return;
    }

    if (state.tab === 'notices') {
      const notices = [...state.data.notices].sort((a, b) => String(b.createdAt).localeCompare(String(a.createdAt)));
      root.innerHTML = `
        <form id="admin-notice-form" class="card">
          <div class="section-title">Post Notice</div>
          <div class="field"><label>Title</label><input name="title" class="input" required /></div>
          <div class="field"><label>Content</label><textarea name="content" rows="3" class="input" placeholder="Announcement details..."></textarea></div>
          <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
            <div class="field">
              <label>Target</label>
              <select name="targetRole">
                <option value="ALL">ALL</option>
                <option value="STUDENT">STUDENT</option>
                <option value="TEACHER">TEACHER</option>
                <option value="ADMIN">ADMIN</option>
              </select>
            </div>
            <div class="field">
              <label>Priority</label>
              <select name="priority">
                <option value="NORMAL">NORMAL</option>
                <option value="LOW">LOW</option>
                <option value="HIGH">HIGH</option>
                <option value="URGENT">URGENT</option>
              </select>
            </div>
          </div>
          <button type="submit" class="btn btn-primary btn-block">Publish Notice</button>
        </form>

        <div class="section-title">Posted Notices (${notices.length})</div>
        ${notices.map(n => `
          <div class="card">
            <div class="card-header">
              <div class="card-title">${esc(n.title)}</div>
              <span class="badge badge-blue">${esc(n.priority)} • ${esc(n.targetRole)}</span>
            </div>
            <div class="card-meta" style="margin-bottom:6px;">${esc(String(n.createdAt).slice(0, 10))}</div>
            <div style="font-size:14px;">${esc(n.content)}</div>
            <div class="card-actions">
              <button class="btn btn-danger btn-sm del-notice-btn" data-id="${esc(n.id)}">Delete</button>
            </div>
          </div>
        `).join('')}
      `;

      $('admin-notice-form').addEventListener('submit', async e => {
        e.preventDefault();
        const fd = new FormData(e.target);
        try {
          await api('/api/notices', {
            method: 'POST',
            body: JSON.stringify({
              title: fd.get('title'),
              content: fd.get('content'),
              targetRole: fd.get('targetRole'),
              priority: fd.get('priority'),
              authorId: state.user.id
            })
          });
          await refreshData();
          render();
          showToast('Notice published.');
        } catch (err) {
          showToast(err.message);
        }
      });

      root.querySelectorAll('.del-notice-btn').forEach(b => {
        b.addEventListener('click', async () => {
          if (!confirm('Delete notice?')) return;
          try {
            await api(`/api/notices/${b.dataset.id}`, { method: 'DELETE' });
            await refreshData();
            render();
            showToast('Notice deleted.');
          } catch (err) {
            showToast(err.message);
          }
        });
      });
      return;
    }

    if (state.tab === 'stats') {
      const d = state.data;
      const stats = [
        ['Total Users', d.users.length],
        ['Students', d.users.filter(u => u.role === 'STUDENT').length],
        ['Teachers', d.users.filter(u => u.role === 'TEACHER').length],
        ['Admins', d.users.filter(u => u.role === 'ADMIN').length],
        ['Active Users', d.users.filter(u => u.active).length],
        ['Total Courses', d.courses.length],
        ['Active Enrollments', d.enrollments.filter(e => e.status === 'ACTIVE').length],
        ['Total Grades', d.grades.length],
        ['Attendance Records', d.attendance.length],
        ['Notices', d.notices.length]
      ];
      root.innerHTML = `
        <div class="section-title">System Statistics</div>
        <div class="stat-grid">
          ${stats.map(([label, val]) => `
            <div class="stat-card">
              <div class="stat-value">${val}</div>
              <div class="stat-label">${esc(label)}</div>
            </div>
          `).join('')}
        </div>
      `;
    }
  }

  $('logout-btn').addEventListener('click', () => {
    state.user = null;
    state.tab = null;
    sessionStorage.removeItem('sp_user_id');
    render();
  });

  window.addEventListener('beforeinstallprompt', e => {
    e.preventDefault();
    state.deferredPrompt = e;
    $('install-btn').classList.remove('hidden');
  });

  $('install-btn').addEventListener('click', async () => {
    if (!state.deferredPrompt) return;
    state.deferredPrompt.prompt();
    await state.deferredPrompt.userChoice;
    state.deferredPrompt = null;
    $('install-btn').classList.add('hidden');
  });

  if ('serviceWorker' in navigator) {
    navigator.serviceWorker.register('./sw.js').catch(() => {});
  }

  async function init() {
    try {
      const probe = await fetch('./api/health', { cache: 'no-store' });
      const contentType = probe.headers.get('content-type') || '';
      if (probe.ok && contentType.includes('application/json')) {
        state.mode = 'server';
      } else {
        state.mode = 'local';
      }
    } catch (_) {
      state.mode = 'local';
    }

    await refreshData();
    const savedId = sessionStorage.getItem('sp_user_id');
    if (savedId) {
      const u = state.data.users.find(x => x.id === savedId && x.active);
      if (u) state.user = u;
    }
    render();
  }

  init();
})();
