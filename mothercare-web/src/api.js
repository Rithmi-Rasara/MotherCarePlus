// MotherCare+ API Client with resilient live backend & demo-fallback capability
const BASE = '/api';

// Realistic In-Memory / LocalStorage Mock Database for offline/demo resilience
const MOCK_STORAGE_KEY = 'mothercare_mock_state_v2';

function getInitialMockData() {
  return {
    doctors: [
      { doctorId: 1, name: 'Dr. Nimal Wickramasinghe', email: 'doctor@mothercare.lk', phone: '0771234567', specialization: 'Consultant Obstetrician & Gynaecologist' },
      { doctorId: 2, name: 'Dr. Anusha Senanayake', email: 'anusha@mothercare.lk', phone: '0719876543', specialization: 'Maternal-Fetal Medicine Specialist' },
      { doctorId: 3, name: 'Dr. Rohan Jayasuriya', email: 'rohan@mothercare.lk', phone: '0754433221', specialization: 'Senior Neonatologist' }
    ],
    midwives: [
      { midwifeId: 1, name: 'Kumari Perera', email: 'kumari@mothercare.lk', phone: '0761122334', area: 'Colombo 07 - Cinnamon Gardens Ward' },
      { midwifeId: 2, name: 'Sunethra Rajapaksha', email: 'sunethra@mothercare.lk', phone: '0782233445', area: 'Dehiwala - Mount Lavinia North' },
      { midwifeId: 3, name: 'Menaka Dias', email: 'menaka@mothercare.lk', phone: '0703344556', area: 'Kotte - Rajagiriya Central' }
    ],
    mothers: [
      { motherId: 1, name: 'Dinithi Fernando', email: 'dinithi@gmail.com', phone: '0775551234', address: '42 Galle Road, Colombo 03', dateOfBirth: '1996-04-12', currentWeek: 26, dueDate: '2027-02-14', pregnancyStatus: 'Active', midwifeId: 1, midwifeName: 'Kumari Perera', bloodGroup: 'O+', riskLevel: 'Normal' },
      { motherId: 2, name: 'Fatima Razik', email: 'fatima@gmail.com', phone: '0714449876', address: '18 Peradeniya Rd, Kandy', dateOfBirth: '1993-08-25', currentWeek: 32, dueDate: '2027-01-02', pregnancyStatus: 'High Risk', midwifeId: 2, midwifeName: 'Sunethra Rajapaksha', bloodGroup: 'B+', riskLevel: 'High Risk', riskReason: 'Gestational Hypertension & Borderline Proteinuria' },
      { motherId: 3, name: 'Apeksha Samarawickrama', email: 'apeksha@gmail.com', phone: '0762228899', address: '85 Lake Drive, Rajagiriya', dateOfBirth: '1998-11-03', currentWeek: 14, dueDate: '2027-05-18', pregnancyStatus: 'Active', midwifeId: 3, midwifeName: 'Menaka Dias', bloodGroup: 'A+', riskLevel: 'Normal' },
      { motherId: 4, name: 'Sanduni De Silva', email: 'sanduni@gmail.com', phone: '0729993344', address: '12 Temple Lane, Negombo', dateOfBirth: '1991-02-19', currentWeek: 37, dueDate: '2026-11-20', pregnancyStatus: 'High Risk', midwifeId: 1, midwifeName: 'Kumari Perera', bloodGroup: 'AB-', riskLevel: 'Critical', riskReason: 'Late Trimester Oligohydramnios - Requires Weekly CTG' },
      { motherId: 5, name: 'Kavindi Weerasinghe', email: 'kavindi@gmail.com', phone: '0758882211', address: '33 Beach Road, Mount Lavinia', dateOfBirth: '2000-01-15', currentWeek: 8, dueDate: '2027-06-30', pregnancyStatus: 'Active', midwifeId: 2, midwifeName: 'Sunethra Rajapaksha', bloodGroup: 'O-', riskLevel: 'Normal' }
    ],
    appointments: [
      { appointmentId: 101, motherId: 2, motherName: 'Fatima Razik', doctorId: 1, doctorName: 'Dr. Nimal Wickramasinghe', appointmentDate: '2026-10-30', appointmentTime: '09:30 AM', reason: 'High Blood Pressure & Protein Check Follow-up', status: 'Pending' },
      { appointmentId: 102, motherId: 1, motherName: 'Dinithi Fernando', doctorId: 1, doctorName: 'Dr. Nimal Wickramasinghe', appointmentDate: '2026-10-30', appointmentTime: '11:00 AM', reason: 'Routine 26th-Week Glucose Screening & Ultrasound', status: 'Confirmed' },
      { appointmentId: 103, motherId: 4, motherName: 'Sanduni De Silva', doctorId: 1, doctorName: 'Dr. Nimal Wickramasinghe', appointmentDate: '2026-10-31', appointmentTime: '02:00 PM', reason: 'Emergency 37-Week Amniotic Fluid Assessment', status: 'Pending' },
      { appointmentId: 104, motherId: 3, motherName: 'Apeksha Samarawickrama', doctorId: 2, doctorName: 'Dr. Anusha Senanayake', appointmentDate: '2026-11-02', appointmentTime: '10:15 AM', reason: 'First Trimester Screening & Nuchal Scan Review', status: 'Confirmed' },
      { appointmentId: 105, motherId: 1, motherName: 'Dinithi Fernando', doctorId: 1, doctorName: 'Dr. Nimal Wickramasinghe', appointmentDate: '2026-10-15', appointmentTime: '09:00 AM', reason: '24-Week Anomaly Ultrasound', status: 'Completed' }
    ],
    articles: [
      { articleId: 1, title: 'Essential Nutrients During the Second Trimester', content: 'Focus on calcium, iron, and DHA intake. As your baby develops bones and brain tissue, include fortified dairy, spinach, and lean proteins in your daily diet.', imageUrl: 'https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?auto=format&fit=crop&w=600&q=80', createdAt: '2026-10-25' },
      { articleId: 2, title: 'Understanding Gestational Blood Pressure Variations', content: 'Regular monitoring of systolic and diastolic readings helps prevent preeclampsia. Always report persistent headaches, visual changes, or sudden hand swelling immediately.', imageUrl: 'https://images.unsplash.com/photo-1576091160550-2173dba999ef?auto=format&fit=crop&w=600&q=80', createdAt: '2026-10-26' },
      { articleId: 3, title: 'Safe Breathing & Relaxation Techniques for Labor', content: 'Controlled diaphragmatic breathing calms the nervous system and optimizes oxygenation for both mother and fetus during contractions.', imageUrl: 'https://images.unsplash.com/photo-1518611012118-696072aa579a?auto=format&fit=crop&w=600&q=80', createdAt: '2026-10-28' }
    ],
    exercisePlans: [
      { exerciseId: 1, title: 'Gentle Pelvic Floor & Kegel Conditioning', description: 'Daily 15-minute routine of guided pelvic tilts and isometric contractions to enhance core stability and support natural delivery.', createdAt: '2026-10-24' },
      { exerciseId: 2, title: 'Second Trimester Prenatal Yoga & Spine Alignment', description: 'Low-impact stretches designed to relieve lumbar strain and improve pelvic circulation safely without lying flat on your back.', createdAt: '2026-10-27' },
      { exerciseId: 3, title: 'Morning Aerobic Walking Program (20 mins)', description: 'Brisk walking with proper hydration maintaining a heart rate below 140 bpm, promoting insulin sensitivity.', createdAt: '2026-10-28' }
    ],
    nutritionGuides: [
      { nutritionId: 1, title: 'Rich Iron & Vitamin C Absorption Plate', description: 'Pair iron-rich lentils, spinach, and drumstick leaves with lemon or orange juice to double bioavailability and combat maternal anemia.', createdAt: '2026-10-20' },
      { nutritionId: 2, title: 'Hydration & Electrolyte Protocol (2.5L - 3L Daily)', description: 'Balanced fluids including king coconut water, fresh lime, and mineral water to sustain amniotic fluid volume and kidney clearance.', createdAt: '2026-10-22' }
    ],
    notifications: [
      { id: 1, title: 'Tetanus Toxoid Booster Clinic Reminder', message: 'All registered mothers between 20-28 weeks are requested to visit their PHM clinic this Thursday.', type: 'Broadcast', createdAt: '2026-10-28 09:00' },
      { id: 2, title: 'High Blood Pressure Alert - Fatima Razik', message: 'Recent BP reading exceeded 140/90 mmHg. Urgent medical consultation scheduled for tomorrow.', type: 'Urgent Alert', createdAt: '2026-10-29 11:30' },
      { id: 3, title: 'Hospital Bag Checklist & Registration', message: 'Mothers entering week 36 are reminded to register their maternity admission files.', type: 'General', createdAt: '2026-10-29 14:15' }
    ],
    feedback: [
      { feedbackId: 1, motherName: 'Dinithi Fernando', rating: 5, message: 'The care provided by Dr. Nimal and PHM Kumari has been exceptional. The digital appointment reminders made life so stress-free!', createdAt: '2026-10-27' },
      { feedbackId: 2, motherName: 'Fatima Razik', rating: 5, message: 'Prompt attention when my blood pressure spiked. Very grateful for the rapid hospital coordination and care.', createdAt: '2026-10-28' }
    ]
  };
}

function loadMockState() {
  try {
    const raw = localStorage.getItem(MOCK_STORAGE_KEY);
    if (raw) return JSON.parse(raw);
  } catch (e) {
    console.warn('Could not read mock storage', e);
  }
  const initial = getInitialMockData();
  saveMockState(initial);
  return initial;
}

function saveMockState(state) {
  try {
    localStorage.setItem(MOCK_STORAGE_KEY, JSON.stringify(state));
  } catch (e) {
    console.warn('Could not save mock storage', e);
  }
}

// Global flag to track if backend was reachable
let backendOnline = null;

function extractErrorMessage(errBody, status, statusText) {
  if (errBody && typeof errBody === 'object') {
    if (errBody.message) return errBody.message;
    if (errBody.error && typeof errBody.error === 'string' && errBody.error !== 'Bad Request') {
      return errBody.error;
    }
    if (errBody.errors && typeof errBody.errors === 'object') {
      const firstVal = Object.values(errBody.errors)[0];
      if (typeof firstVal === 'string') return firstVal;
      if (Array.isArray(firstVal) && firstVal[0]) return String(firstVal[0]);
    }
  }
  if (status === 401) return 'Session expired or unauthorized. Please sign in again.';
  if (status === 403) return 'You do not have permission to perform this action.';
  if (status === 404) return 'Requested record was not found.';
  if (status === 409) return 'A conflicting record already exists.';
  if (status >= 500) return 'Server encountered an unexpected error. Please try again.';
  return statusText || 'Request failed';
}

async function request(url, options = {}, mockFallback = null) {
  const isWriteOp = options.method && options.method !== 'GET';
  const controller = new AbortController();
  const timeoutId = setTimeout(() => controller.abort(), 8000); // 8s timeout

  try {
    const token = localStorage.getItem('mc_token');

    const res = await fetch(`${BASE}${url}`, {
      cache: 'no-store',
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
        ...options.headers,
      },
      signal: controller.signal,
      ...options,
    });
    clearTimeout(timeoutId);

    const rawText = await res.text();
    let parsedBody = null;
    if (rawText) {
      try {
        parsedBody = JSON.parse(rawText);
      } catch {
        parsedBody = { message: rawText };
      }
    }

    if (!res.ok) {
      const httpErr = new Error(extractErrorMessage(parsedBody, res.status, res.statusText));
      httpErr.isHttpError = true;
      httpErr.status = res.status;
      throw httpErr;
    }

    backendOnline = true;
    return parsedBody !== null ? parsedBody : { success: true };
  } catch (err) {
    clearTimeout(timeoutId);
    if (err.isHttpError) {
      backendOnline = true;
      throw err;
    }
    backendOnline = false;
    // For write operations (POST/PUT/DELETE), never silently fall to mock — surface the error
    if (isWriteOp) {
      console.error(`[API] Backend write failed for ${url}:`, err.message);
      if (err.name === 'AbortError') {
        throw new Error('Request timed out. The server took too long to respond.');
      }
      throw new Error('Backend unreachable. Please ensure the server is running.');
    }
    // Read-only fallback to mock data when backend is down
    if (mockFallback !== null) {
      console.warn(`[API] Using mock fallback for GET ${url}`);
      return typeof mockFallback === 'function' ? mockFallback() : mockFallback;
    }
    if (err.name === 'AbortError') {
      throw new Error('Request timed out. Please check your connection.');
    }
    throw err;
  }
}

export const api = {
  isBackendOnline: () => backendOnline,

  // ─── AUTH ───
  login: async (email, password) => {
    const res = await request('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    });
    if (res && res.success && res.token) {
      localStorage.setItem('mc_token', res.token);
    }
    return res;
  },

  forgotPassword: async (email, phone) => {
    return request('/auth/forgot-password', {
      method: 'POST',
      body: JSON.stringify({ email, phone }),
    });
  },

  resetPassword: async (email, otp, newPassword) => {
    return request('/auth/reset-password', {
      method: 'POST',
      body: JSON.stringify({ email, otp, newPassword }),
    });
  },

  // ─── ADMIN STATS & CORE ───
  adminStats: async () => {
    return request('/admin/stats', {}, () => {
      const db = loadMockState();
      return {
        totalMothers: db.mothers.length,
        totalDoctors: db.doctors.length,
        totalMidwives: db.midwives.length,
        totalAppointments: db.appointments.length,
        pendingAppointments: db.appointments.filter(a => a.status === 'Pending').length,
        completedAppointments: db.appointments.filter(a => a.status === 'Completed').length,
        highRiskPregnancies: db.mothers.filter(m => m.pregnancyStatus === 'High Risk' || m.riskLevel === 'High Risk' || m.riskLevel === 'Critical').length,
        recentMothers: db.mothers.slice(0, 5),
        recentAppointments: db.appointments.slice(0, 5),
      };
    });
  },

  // Doctors
  getDoctors: async () => request('/admin/doctors', {}, () => loadMockState().doctors),
  createDoctor: async (d) => request('/admin/doctors', { method: 'POST', body: JSON.stringify(d) }, () => {
    const db = loadMockState();
    const newDoc = { doctorId: Date.now(), ...d };
    db.doctors.push(newDoc);
    saveMockState(db);
    return newDoc;
  }),
  updateDoctor: async (id, d) => request(`/admin/doctors/${id}`, { method: 'PUT', body: JSON.stringify(d) }, () => {
    const db = loadMockState();
    db.doctors = db.doctors.map(doc => doc.doctorId === id ? { ...doc, ...d } : doc);
    saveMockState(db);
    return { ...d, doctorId: id };
  }),
  deleteDoctor: async (id) => request(`/admin/doctors/${id}`, { method: 'DELETE' }, () => {
    const db = loadMockState();
    db.doctors = db.doctors.filter(d => d.doctorId !== id);
    saveMockState(db);
    return { success: true };
  }),

  // Midwives
  getMidwives: async () => request('/admin/midwives', {}, () => loadMockState().midwives),
  createMidwife: async (m) => request('/admin/midwives', { method: 'POST', body: JSON.stringify(m) }, () => {
    const db = loadMockState();
    const newMid = { midwifeId: Date.now(), ...m };
    db.midwives.push(newMid);
    saveMockState(db);
    return newMid;
  }),
  updateMidwife: async (id, m) => request(`/admin/midwives/${id}`, { method: 'PUT', body: JSON.stringify(m) }, () => {
    const db = loadMockState();
    db.midwives = db.midwives.map(mid => mid.midwifeId === id ? { ...mid, ...m } : mid);
    saveMockState(db);
    return { ...m, midwifeId: id };
  }),
  deleteMidwife: async (id) => request(`/admin/midwives/${id}`, { method: 'DELETE' }, () => {
    const db = loadMockState();
    db.midwives = db.midwives.filter(m => m.midwifeId !== id);
    saveMockState(db);
    return { success: true };
  }),

  // Mothers
  getMothers: async () => request('/admin/mothers', {}, () => loadMockState().mothers),
  createMother: async (m) => request('/admin/mothers', { method: 'POST', body: JSON.stringify(m) }, () => {
    const db = loadMockState();
    const newMother = { motherId: Date.now(), ...m, pregnancyStatus: m.pregnancyStatus || 'Active' };
    db.mothers.unshift(newMother);
    saveMockState(db);
    return newMother;
  }),
  updateMother: async (id, m) => request(`/admin/mothers/${id}`, { method: 'PUT', body: JSON.stringify(m) }, () => {
    const db = loadMockState();
    db.mothers = db.mothers.map(mo => mo.motherId === id ? { ...mo, ...m } : mo);
    saveMockState(db);
    return { ...m, motherId: id };
  }),
  deleteMother: async (id) => request(`/admin/mothers/${id}`, { method: 'DELETE' }, () => {
    const db = loadMockState();
    db.mothers = db.mothers.filter(m => m.motherId !== id);
    saveMockState(db);
    return { success: true };
  }),
  assignMidwife: async (motherId, midwifeId) => request(`/admin/mothers/${motherId}/assign-midwife`, { method: 'POST', body: JSON.stringify({ midwifeId }) }, () => {
    const db = loadMockState();
    const mid = db.midwives.find(w => w.midwifeId === midwifeId);
    db.mothers = db.mothers.map(m => m.motherId === motherId ? { ...m, midwifeId, midwifeName: mid ? mid.name : '' } : m);
    saveMockState(db);
    return { success: true };
  }),

  // Appointments
  getAdminAppointments: async () => request('/admin/appointments', {}, () => loadMockState().appointments),
  createAppointment: async (a) => request('/admin/appointments', { method: 'POST', body: JSON.stringify(a) }, () => {
    const db = loadMockState();
    const mothers = db.mothers.find(m => m.motherId === Number(a.motherId));
    const doctors = db.doctors.find(d => d.doctorId === Number(a.doctorId));
    // Convert time "09:30" => "09:30 AM"
    let appointmentTime = a.appointmentTime || '';
    if (appointmentTime && !appointmentTime.includes('AM') && !appointmentTime.includes('PM')) {
      const [hStr, mStr] = appointmentTime.split(':');
      const h = parseInt(hStr, 10);
      const suffix = h >= 12 ? 'PM' : 'AM';
      const h12 = h % 12 || 12;
      appointmentTime = `${String(h12).padStart(2, '0')}:${mStr} ${suffix}`;
    }
    const newApp = {
      appointmentId: Date.now(),
      ...a,
      appointmentTime,
      motherName: mothers ? mothers.name : 'Unknown',
      doctorName: doctors ? doctors.name : 'Unknown',
      status: 'Pending',
    };
    db.appointments.unshift(newApp);
    saveMockState(db);
    return newApp;
  }),
  updateAdminAppointmentStatus: async (id, status) => request(`/admin/appointments/${id}/status`, { method: 'PUT', body: JSON.stringify({ status }) }, () => {
    const db = loadMockState();
    db.appointments = db.appointments.map(a => a.appointmentId === id ? { ...a, status } : a);
    saveMockState(db);
    return { success: true };
  }),

  // ─── DOCTOR MODULE ───
  doctorStats: async (doctorId) => request(`/doctor/stats?doctorId=${doctorId || ''}`, {}, () => {
    const db = loadMockState();
    return {
      totalAssignedAppointments: db.appointments.length,
      todayAppointmentsCount: db.appointments.filter(a => a.appointmentDate === '2026-10-30').length,
      pendingAppointmentsCount: db.appointments.filter(a => a.status === 'Pending').length,
      completedAppointmentsCount: db.appointments.filter(a => a.status === 'Completed').length,
      highRiskPatientsCount: db.mothers.filter(m => m.pregnancyStatus === 'High Risk' || m.riskLevel === 'High Risk').length,
      upcomingAppointments: db.appointments.filter(a => a.status !== 'Cancelled').slice(0, 4),
      assignedPatients: db.mothers.slice(0, 4),
    };
  }),

  doctorAppointments: async (doctorId) => request(`/doctor/appointments?doctorId=${doctorId || ''}`, {}, () => loadMockState().appointments),
  updateAppointmentStatus: async (id, status) => request(`/doctor/appointments/${id}/status`, { method: 'PUT', body: JSON.stringify({ status }) }, () => {
    const db = loadMockState();
    db.appointments = db.appointments.map(a => a.appointmentId === id ? { ...a, status } : a);
    saveMockState(db);
    return { success: true };
  }),

  doctorPatients: async (doctorId) => request(`/doctor/patients?doctorId=${doctorId || ''}`, {}, () => loadMockState().mothers),

  updatePatientRiskStatus: async (motherId, status) => request(`/doctor/patients/${motherId}/risk-status`, { method: 'PUT', body: JSON.stringify({ status }) }, () => {
    const db = loadMockState();
    db.mothers = db.mothers.map(mo => mo.motherId === Number(motherId) ? { ...mo, pregnancyStatus: status, riskLevel: status === 'High Risk' ? 'High Risk' : 'Normal' } : mo);
    saveMockState(db);
    return { success: true, motherId: Number(motherId), status };
  }),

  patientDossier: async (motherId) => request(`/doctor/patients/${motherId}/dossier`, {}, () => {
    const db = loadMockState();
    const mother = db.mothers.find(m => m.motherId === Number(motherId)) || db.mothers[0];
    const customRecords = (db.healthRecordsByMother && db.healthRecordsByMother[mother.motherId]) || [];
    const defaultRecords = [
      { recordDate: '2026-10-24', weight: '68.5', bloodPressure: '120/80', bloodSugar: '92 mg/dL', waterIntake: '2.8L', notes: 'Normal vitals, fetal heart rate 142 bpm' },
      { recordDate: '2026-10-10', weight: '66.8', bloodPressure: '118/78', bloodSugar: '89 mg/dL', waterIntake: '2.5L', notes: 'Routine check, prescribed Iron supplement' },
      { recordDate: '2026-09-25', weight: '65.2', bloodPressure: '115/75', bloodSugar: '90 mg/dL', waterIntake: '2.4L', notes: 'Mild nausea subsided, fetal movement active' },
    ];
    return {
      mother,
      pregnancy: {
        pregnancyId: 1,
        motherId: mother.motherId,
        startDate: '2026-04-20',
        dueDate: mother.dueDate || '2027-01-25',
        currentWeek: mother.currentWeek || 28,
        status: mother.pregnancyStatus || 'Active',
      },
      healthRecords: [...customRecords, ...defaultRecords],
      babyGrowths: [
        { week: 26, weight: '900', length: '35.6', notes: 'Crown-to-heel measurement on track, strong movement' },
        { week: 20, weight: '300', length: '25.6', notes: 'Anomaly scan confirmed normal spine and cardiac anatomy' },
        { week: 14, weight: '45', length: '8.7', notes: 'Early second trimester scan normal' },
      ],
      vaccinations: [
        { vaccineName: 'Tetanus Toxoid (TT 1)', vaccinationDate: '2026-06-15', nextDate: '2026-07-20', status: 'Completed' },
        { vaccineName: 'Tetanus Toxoid (TT 2)', vaccinationDate: '2026-07-20', nextDate: '2026-11-15', status: 'Completed' },
        { vaccineName: 'Influenza (Flu Vaccine)', vaccinationDate: '2026-08-10', nextDate: '—', status: 'Completed' },
      ],
      diagnoses: [
        {
          diagnosis: { diagnosis: 'Normal Intrauterine Gestation with Mild Anemia', diagnosisDate: '2026-10-10', notes: 'Hemoglobin at 10.8 g/dL. Continue dietary counseling with folic acid and ferrous fumarate.' },
          prescriptions: [
            { medicineName: 'Ferrous Sulfate', dosage: '200 mg', frequency: 'Once daily with meals', duration: '30 days' },
            { medicineName: 'Folic Acid', dosage: '5 mg', frequency: 'Once daily in morning', duration: '30 days' },
            { medicineName: 'Calcium Carbonate', dosage: '500 mg', frequency: 'Twice daily', duration: '60 days' },
          ],
        },
      ],
      appointments: db.appointments.filter(a => a.motherId === mother.motherId),
      medicalReports: [
        { reportId: 1, reportTitle: '20-Week Anomaly Ultrasound Scan.pdf', uploadDate: '2026-09-02' },
        { reportId: 2, reportTitle: 'Full Blood Count & OGTT Glucose Report.pdf', uploadDate: '2026-10-10' },
      ],
    };
  }),

  createDiagnosis: async (d) => request('/doctor/diagnoses', { method: 'POST', body: JSON.stringify(d) }, () => ({ success: true })),
  getDiagnosis: async (appointmentId) => request(`/doctor/diagnoses/${appointmentId}`, {}, () => null),
  addVaccination: async (v) => request('/doctor/vaccinations', { method: 'POST', body: JSON.stringify(v) }, () => ({ success: true, ...v })),
  addBabyGrowth: async (g) => request('/doctor/baby-growth', { method: 'POST', body: JSON.stringify(g) }, () => ({ success: true, ...g })),
  getDoctorReports: async (motherId, doctorId) => request(`/doctor/reports?motherId=${motherId || ''}&doctorId=${doctorId || ''}`, {}, () => []),
  saveMedicalReport: async (r) => request('/doctor/reports', { method: 'POST', body: JSON.stringify(r) }, () => ({ success: true })),
  deleteMedicalReport: async (id) => request(`/doctor/reports/${id}`, { method: 'DELETE' }, () => ({ success: true })),
  sendNotification: async (n) => request('/doctor/notifications', { method: 'POST', body: JSON.stringify(n) }, () => {
    const db = loadMockState();
    db.notifications.unshift({ id: Date.now(), ...n, createdAt: new Date().toISOString().replace('T', ' ').slice(0, 16) });
    saveMockState(db);
    return { success: true };
  }),
  getAdminProfile: async (id) => request(`/admin/profile/${id}`, {}, () => ({ adminId: Number(id) })),
  updateAdminProfile: async (id, d) => request(`/admin/profile/${id}`, { method: 'PUT', body: JSON.stringify(d) }, () => ({ success: true, ...d })),
  updateMotherPhoto: async (motherId, photoUrl) => request(`/mothers/${motherId}/photo`, { method: 'PUT', body: JSON.stringify({ photoUrl }) }, () => {
    const db = loadMockState();
    db.mothers = db.mothers.map(mo => mo.motherId === Number(motherId) ? { ...mo, photoUrl } : mo);
    saveMockState(db);
    return { success: true, motherId: Number(motherId), photoUrl };
  }),
  getDoctorProfile: async (id) => request(`/doctor/profile/${id}`, {}, () => {
    const db = loadMockState();
    return db.doctors.find(doc => doc.doctorId === Number(id)) || db.doctors[0];
  }),
  updateDoctorProfile: async (id, d) => request(`/doctor/profile/${id}`, { method: 'PUT', body: JSON.stringify(d) }, () => {
    const db = loadMockState();
    db.doctors = db.doctors.map(doc => doc.doctorId === Number(id) ? { ...doc, ...d } : doc);
    saveMockState(db);
    return { success: true, ...d };
  }),

  // ─── CONTENT CMS ───
  getArticles: async () => request('/articles', {}, () => loadMockState().articles),
  createArticle: async (a) => request('/articles', { method: 'POST', body: JSON.stringify(a) }, () => {
    const db = loadMockState();
    const newArt = { articleId: Date.now(), createdAt: new Date().toISOString().slice(0, 10), ...a };
    db.articles.unshift(newArt);
    saveMockState(db);
    return newArt;
  }),
  updateArticle: async (id, a) => request(`/articles/${id}`, { method: 'PUT', body: JSON.stringify(a) }, () => {
    const db = loadMockState();
    db.articles = db.articles.map(art => art.articleId === id ? { ...art, ...a } : art);
    saveMockState(db);
    return { success: true };
  }),
  deleteArticle: async (id) => request(`/articles/${id}`, { method: 'DELETE' }, () => {
    const db = loadMockState();
    db.articles = db.articles.filter(art => art.articleId !== id);
    saveMockState(db);
    return { success: true };
  }),

  getExercisePlans: async () => request('/exercise-plans', {}, () => loadMockState().exercisePlans),
  createExercisePlan: async (e) => request('/exercise-plans', { method: 'POST', body: JSON.stringify(e) }, () => {
    const db = loadMockState();
    const newEx = { exerciseId: Date.now(), createdAt: new Date().toISOString().slice(0, 10), ...e };
    db.exercisePlans.unshift(newEx);
    saveMockState(db);
    return newEx;
  }),
  updateExercisePlan: async (id, e) => request(`/exercise-plans/${id}`, { method: 'PUT', body: JSON.stringify(e) }, () => {
    const db = loadMockState();
    db.exercisePlans = db.exercisePlans.map(ex => ex.exerciseId === id ? { ...ex, ...e } : ex);
    saveMockState(db);
    return { success: true };
  }),
  deleteExercisePlan: async (id) => request(`/exercise-plans/${id}`, { method: 'DELETE' }, () => {
    const db = loadMockState();
    db.exercisePlans = db.exercisePlans.filter(ex => ex.exerciseId !== id);
    saveMockState(db);
    return { success: true };
  }),

  getNutritionGuides: async () => request('/nutrition-guides', {}, () => loadMockState().nutritionGuides),
  createNutritionGuide: async (n) => request('/nutrition-guides', { method: 'POST', body: JSON.stringify(n) }, () => {
    const db = loadMockState();
    const newNut = { nutritionId: Date.now(), createdAt: new Date().toISOString().slice(0, 10), ...n };
    db.nutritionGuides.unshift(newNut);
    saveMockState(db);
    return newNut;
  }),
  updateNutritionGuide: async (id, n) => request(`/nutrition-guides/${id}`, { method: 'PUT', body: JSON.stringify(n) }, () => {
    const db = loadMockState();
    db.nutritionGuides = db.nutritionGuides.map(nu => nu.nutritionId === id ? { ...nu, ...n } : nu);
    saveMockState(db);
    return { success: true };
  }),
  deleteNutritionGuide: async (id) => request(`/nutrition-guides/${id}`, { method: 'DELETE' }, () => {
    const db = loadMockState();
    db.nutritionGuides = db.nutritionGuides.filter(nu => nu.nutritionId !== id);
    saveMockState(db);
    return { success: true };
  }),

  getNotifications: async () => {
    const list = await request('/notifications', {}, () => loadMockState().notifications);
    if (!Array.isArray(list)) return [];
    const seen = new Map();
    const deduped = [];
    for (const item of list) {
      if (item.type === 'Broadcast') {
        const key = `${item.type}|${item.title || ''}|${item.message || ''}|${item.createdAt || ''}`;
        if (seen.has(key)) {
          seen.get(key).recipientCount += 1;
          continue;
        }
        const entry = { ...item, recipientCount: 1 };
        seen.set(key, entry);
        deduped.push(entry);
      } else {
        deduped.push(item);
      }
    }
    return deduped;
  },
  sendBroadcastNotification: async (n) => request('/notifications', { method: 'POST', body: JSON.stringify(n) }, () => {
    const db = loadMockState();
    const newNotif = { id: Date.now(), type: 'Broadcast', createdAt: new Date().toISOString().replace('T', ' ').slice(0, 16), ...n };
    db.notifications.unshift(newNotif);
    saveMockState(db);
    return newNotif;
  }),
  deleteNotification: async (id) => request(`/notifications/${id}`, { method: 'DELETE' }, () => {
    const db = loadMockState();
    db.notifications = db.notifications.filter(n => n.id !== id);
    saveMockState(db);
    return { success: true };
  }),

  addHealthRecord: async (motherId, record) => request(`/admin/mothers/${motherId}/health-records`, { method: 'POST', body: JSON.stringify(record) }, () => {
    const db = loadMockState();
    if (!db.healthRecordsByMother) db.healthRecordsByMother = {};
    if (!db.healthRecordsByMother[motherId]) db.healthRecordsByMother[motherId] = [];
    const newRec = {
      recordDate: new Date().toISOString().slice(0, 10),
      ...record,
    };
    db.healthRecordsByMother[motherId].unshift(newRec);
    saveMockState(db);
    return { success: true, record: newRec };
  }),

  getFeedback: async () => request('/feedback', {}, () => loadMockState().feedback),
  deleteFeedback: async (id) => request(`/feedback/${id}`, { method: 'DELETE' }, () => {
    const db = loadMockState();
    db.feedback = db.feedback.filter(f => f.feedbackId !== id);
    saveMockState(db);
    return { success: true };
  }),
};
