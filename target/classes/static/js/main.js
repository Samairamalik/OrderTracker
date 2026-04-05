/* ============================================================
   ORDER TRACKER — FRONTEND JS
   ============================================================ */

// ── Live clock in nav ───────────────────────────────────────
function updateClock() {
  const el = document.getElementById('live-time');
  if (el) {
    const now = new Date();
    const ms  = now.getMilliseconds().toString().padStart(3, '0');
    el.textContent = `NODE_ACTIVE // ${ms}ms`;
  }
}
setInterval(updateClock, 100);
updateClock();

// ── Live order status polling (track page) ──────────────────
const ORDER_ID = window.TRACKING_ORDER_ID || null;

function applyStatusToBadge(data) {
  const badge = document.getElementById('live-badge');
  if (!badge) return;
  badge.style.color       = data.hexColor;
  badge.style.borderColor = data.hexColor + '55';
  badge.querySelector('.badge-dot').style.background = data.hexColor;
  badge.querySelector('.badge-text').textContent = data.displayName;
}

function applyStatusToPipeline(step) {
  const steps = document.querySelectorAll('.pipeline-step');
  steps.forEach((el, i) => {
    el.classList.remove('done', 'active');
    const num = parseInt(el.dataset.step, 10);
    if (num < step)  el.classList.add('done');
    if (num === step) el.classList.add('active');
  });
}

let lastStatus = null;

function pollOrderStatus() {
  if (!ORDER_ID) return;
  fetch('/api/order/' + ORDER_ID)
    .then(r => r.json())
    .then(data => {
      if (data.error) return;
      if (data.status !== lastStatus) {
        lastStatus = data.status;
        applyStatusToBadge(data);
        applyStatusToPipeline(data.step);

        // If done, stop polling
        if (data.status === 'DELIVERED' || data.status === 'CANCELLED') {
          clearInterval(pollInterval);
          const liveTag = document.getElementById('live-tag');
          if (liveTag) liveTag.style.display = 'none';
        }
      }
    })
    .catch(() => {});
}

let pollInterval = null;
if (ORDER_ID) {
  pollInterval = setInterval(pollOrderStatus, 2000);
  pollOrderStatus();
}

// ── Dashboard stats live update ─────────────────────────────
function updateDashStats() {
  const el = document.getElementById('live-order-count');
  if (!el) return;
  fetch('/api/stats')
    .then(r => r.json())
    .then(data => {
      if (el) el.textContent = data.totalOrders || 0;
      const revEl = document.getElementById('live-revenue');
      if (revEl) revEl.textContent = '₹' + (data.totalRevenue || 0).toFixed(2);
      const actEl = document.getElementById('live-active');
      if (actEl) actEl.textContent = data.active || 0;
    })
    .catch(() => {});
}

if (document.getElementById('live-order-count')) {
  setInterval(updateDashStats, 5000);
}

// ── Track form submission redirect ─────────────────────────
const trackForm = document.getElementById('track-form');
if (trackForm) {
  trackForm.addEventListener('submit', function(e) {
    e.preventDefault();
    const val = document.getElementById('track-input').value.trim().toUpperCase();
    if (val) window.location.href = '/track/' + val;
  });
}

// ── Auto-copy order ID on click ─────────────────────────────
document.querySelectorAll('.copy-id').forEach(el => {
  el.style.cursor = 'pointer';
  el.title = 'Click to copy';
  el.addEventListener('click', function() {
    navigator.clipboard.writeText(this.textContent.trim()).then(() => {
      const orig = this.textContent;
      this.textContent = 'COPIED!';
      setTimeout(() => { this.textContent = orig; }, 1000);
    });
  });
});

// ── Color badge helper (called inline in templates via data-attr) ──
document.querySelectorAll('[data-status-color]').forEach(el => {
  const c = el.dataset.statusColor;
  el.style.color = c;
  el.style.borderColor = c + '55';
  const dot = el.querySelector('.badge-dot');
  if (dot) dot.style.background = c;
});
