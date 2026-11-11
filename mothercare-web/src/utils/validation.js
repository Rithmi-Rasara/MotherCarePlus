// Shared validation helpers for MotherCare+ Web Portal

export function isValidEmail(email) {
  if (!email || typeof email !== 'string') return false;
  return /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(email.trim());
}

export function isValidPhone(phone) {
  if (!phone || typeof phone !== 'string') return false;
  const cleaned = phone.replace(/[\s\-()]/g, '');
  // Sri Lankan local (0771234567 / 0112345678) or +94 format (+94771234567) or 9-15 digit international
  return /^(?:0\d{9}|\+94\d{9}|\+?\d{9,15})$/.test(cleaned);
}

export function isValidNIC(nic) {
  if (!nic || typeof nic !== 'string') return false;
  const trimmed = nic.trim();
  // Old 9-digit + V/X or New 12-digit Sri Lankan NIC
  return /^(?:\d{9}[vVxX]|\d{12})$/.test(trimmed);
}

export function isValidBloodPressure(bp) {
  if (!bp || typeof bp !== 'string') return false;
  const match = bp.trim().match(/^(\d{2,3})\s*\/\s*(\d{2,3})$/);
  if (!match) return false;
  const sys = Number(match[1]);
  const dia = Number(match[2]);
  return sys >= 60 && sys <= 260 && dia >= 35 && dia <= 160 && sys > dia;
}

export function isValidUrl(url) {
  if (!url || typeof url !== 'string') return false;
  const trimmed = url.trim();
  if (trimmed.startsWith('data:image/')) return true;
  try {
    const parsed = new URL(trimmed);
    return parsed.protocol === 'http:' || parsed.protocol === 'https:';
  } catch {
    return false;
  }
}

export function isReasonableDOB(dobStr) {
  if (!dobStr) return false;
  const dob = new Date(dobStr);
  if (Number.isNaN(dob.getTime())) return false;
  const now = new Date();
  if (dob > now) return false;
  const ageYears = (now - dob) / (1000 * 60 * 60 * 24 * 365.25);
  return ageYears >= 13 && ageYears <= 65;
}

export function isTodayOrFutureDate(dateStr) {
  if (!dateStr) return false;
  const todayStr = new Date().toISOString().slice(0, 10);
  return dateStr >= todayStr;
}

export function validateImageFile(file, maxSizeMb = 5) {
  if (!file) return 'No file selected.';
  const allowedTypes = ['image/jpeg', 'image/png', 'image/webp', 'image/gif'];
  if (!allowedTypes.includes(file.type)) {
    return 'Please select a valid image file (JPG, PNG, WEBP, or GIF).';
  }
  if (file.size > maxSizeMb * 1024 * 1024) {
    return `Image size must be under ${maxSizeMb} MB.`;
  }
  return null;
}

export function validateMotherForm(form) {
  const errors = {};
  const name = (form.name || '').trim();
  const email = (form.email || '').trim();
  const phone = (form.phone || '').trim();

  if (!name) {
    errors.name = 'Mother full name is required.';
  } else if (name.length < 2) {
    errors.name = 'Name must be at least 2 characters.';
  }

  if (!email) {
    errors.email = 'Email address is required.';
  } else if (!isValidEmail(email)) {
    errors.email = 'Enter a valid email address (e.g. name@example.com).';
  }

  if (!phone) {
    errors.phone = 'Contact phone number is required.';
  } else if (!isValidPhone(phone)) {
    errors.phone = 'Enter a valid 10-digit phone number (e.g. 0771234567).';
  }

  if (form.nic && form.nic.trim() && !isValidNIC(form.nic)) {
    errors.nic = 'Enter a valid NIC (9 digits + V/X or 12 digits).';
  }

  if (form.dateOfBirth && !isReasonableDOB(form.dateOfBirth)) {
    errors.dateOfBirth = 'Enter a valid date of birth (age between 13 and 65).';
  }

  if (form.currentWeek !== undefined && form.currentWeek !== '' && form.currentWeek !== null) {
    const wk = Number(form.currentWeek);
    if (!Number.isInteger(wk) || wk < 1 || wk > 42) {
      errors.currentWeek = 'Gestational week must be a whole number between 1 and 42.';
    }
  }

  return errors;
}

export function validateStaffForm(form, isMidwife = false, isCreate = true) {
  const errors = {};
  const name = (form.name || '').trim();
  const email = (form.email || '').trim();
  const phone = (form.phone || '').trim();
  const roleField = isMidwife ? 'area' : 'specialization';
  const roleVal = (form[roleField] || '').trim();

  if (!name) {
    errors.name = 'Full name is required.';
  } else if (name.length < 2) {
    errors.name = 'Name must be at least 2 characters.';
  }

  if (!roleVal) {
    errors[roleField] = isMidwife
      ? 'Assigned public health area / MOH ward is required.'
      : 'Clinical specialization is required.';
  }

  if (!email) {
    errors.email = 'Official email address is required.';
  } else if (!isValidEmail(email)) {
    errors.email = 'Enter a valid email address.';
  }

  if (!phone) {
    errors.phone = 'Contact phone number is required.';
  } else if (!isValidPhone(phone)) {
    errors.phone = 'Enter a valid phone number (e.g. 0771234567).';
  }

  if (form.password && form.password.trim().length > 0 && form.password.trim().length < 6) {
    errors.password = 'Password must be at least 6 characters.';
  } else if (!isCreate && form.password && form.password.trim().length < 6) {
    errors.password = 'Password must be at least 6 characters.';
  }

  if (form.password && form.password.trim().length > 0) {
    if (form.password !== (form.confirmPassword || '')) {
      errors.confirmPassword = 'Passwords do not match.';
    }
  }

  return errors;
}
