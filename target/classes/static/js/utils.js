// ── Auth helpers ───────────────────────────────────────────────────────
const Auth = {
  token:      () => localStorage.getItem('token'),
  role:       () => localStorage.getItem('role'),
  userId:     () => localStorage.getItem('userId'),
  customerId: () => localStorage.getItem('customerId'),

  requireAdmin() {
    if (!this.token() || this.role() !== 'ADMIN') {
      window.location.href = '/';
    }
  },
  requireCustomer() {
    if (!this.token()) window.location.href = '/';
  },
  logout() {
    localStorage.clear();
    window.location.href = '/';
  }
};

// ── API helper ─────────────────────────────────────────────────────────
const api = {
  async request(method, url, body = null) {
    const opts = {
      method,
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${Auth.token()}`
      }
    };
    if (body) opts.body = JSON.stringify(body);

    const res = await fetch(url, opts);

    if (res.status === 401) { Auth.logout(); return; }
    if (!res.ok) {
      const err = await res.json().catch(() => ({ error: 'Request failed' }));
      throw new Error(err.error || 'Something went wrong');
    }
    const text = await res.text();
    return text ? JSON.parse(text) : null;
  },

  get:    (url)       => api.request('GET',    url),
  post:   (url, body) => api.request('POST',   url, body),
  put:    (url, body) => api.request('PUT',    url, body),
  patch:  (url, body) => api.request('PATCH',  url, body),
  delete: (url)       => api.request('DELETE', url),
};

// ── UI helpers ─────────────────────────────────────────────────────────
function badge(status) {
  const map = {
    PENDING: 'badge-pending', CONFIRMED: 'badge-confirmed',
    PROCESSING: 'badge-processing', OUT_FOR_DELIVERY: 'badge-processing',
    DELIVERED: 'badge-delivered', CANCELLED: 'badge-cancelled'
  };
  return `<span class="badge ${map[status] || ''}">${status}</span>`;
}

function formatCurrency(amount) {
  return '₹' + Number(amount || 0).toLocaleString('en-IN');
}

function formatDate(dateStr) {
  if (!dateStr) return '—';
  return new Date(dateStr).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' });
}

function showAlert(msg, type = 'error') {
  const el = document.getElementById('alert');
  if (!el) return;
  el.textContent = msg;
  el.className = `alert alert-${type}`;
  el.classList.remove('hidden');
  setTimeout(() => el.classList.add('hidden'), 5000);
}

function openModal(id)  { document.getElementById(id).classList.remove('hidden'); }
function closeModal(id) { document.getElementById(id).classList.add('hidden'); }

const categoryEmoji = {
  SEAFOOD: '🦐', POULTRY: '🍗', MEAT: '🍖',
  VEGETABLES: '🥦', READY_MEALS: '🍱', OTHER: '📦'
};
