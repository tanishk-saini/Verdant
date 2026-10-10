/**
 * Online Art Exhibition Platform - Global App & Navigation Module
 */

const App = {
  currentUser: null,

  async init() {
    await this.checkAuth();
    this.renderNav();
    this.setupMobileMenu();
    this.setupNotifications();
  },

  async checkAuth() {
    try {
      const res = await fetch('/api/auth/me');
      const data = await res.json();
      if (data.success && data.data) {
        this.currentUser = data.data;
      } else {
        this.currentUser = null;
      }
    } catch (err) {
      this.currentUser = null;
    }
  },

  renderNav() {
    const navActions = document.getElementById('nav-actions');
    if (!navActions) return;

    if (this.currentUser) {
      let dashboardUrl = '/collector-dashboard.html';
      let dashboardLabel = 'Collector Desk';

      if (this.currentUser.role === 'ROLE_ADMIN') {
        dashboardUrl = '/admin-dashboard.html';
        dashboardLabel = 'Admin Portal';
      } else if (this.currentUser.role === 'ROLE_ARTIST') {
        dashboardUrl = '/artist-dashboard.html';
        dashboardLabel = 'Artist Studio';
      }

      navActions.innerHTML = `
        <a href="/messages.html" class="btn btn-sm btn-outline" title="Messages & Offers">
          <span>Inquiries</span>
          <span id="unread-msg-badge" class="badge badge-approved" style="display:none; margin-left:4px; font-size:10px;">0</span>
        </a>
        <a href="${dashboardUrl}" class="btn btn-sm btn-primary">${dashboardLabel}</a>
        <div style="display:flex; align-items:center; gap:8px; margin-left:6px;">
          <a href="${dashboardUrl}" title="View profile" style="display:flex; align-items:center; gap:6px;">
            <img src="${this.currentUser.avatarUrl || '/assets/avatar-default.svg'}" alt="${this.currentUser.fullName}" style="width:32px; height:32px; border-radius:50%; border:1px solid var(--border-subtle); object-fit:cover;">
          </a>
          <button onclick="App.logout()" class="btn btn-sm btn-outline" style="padding:4px 8px;" title="Sign out">Exit</button>
        </div>
      `;

      this.fetchUnreadBadges();
    } else {
      navActions.innerHTML = `
        <a href="/login.html" class="btn btn-sm btn-outline">Sign In</a>
        <a href="/register.html" class="btn btn-sm btn-primary">Join Platform</a>
      `;
    }
  },

  async fetchUnreadBadges() {
    if (!this.currentUser) return;
    try {
      const msgRes = await fetch('/api/messages/unread-count');
      const msgData = await msgRes.json();
      if (msgData.success && msgData.data && msgData.data.unreadCount > 0) {
        const badge = document.getElementById('unread-msg-badge');
        if (badge) {
          badge.textContent = msgData.data.unreadCount;
          badge.style.display = 'inline-flex';
        }
      }
    } catch (e) {}
  },

  async logout() {
    try {
      await fetch('/api/auth/logout', { method: 'POST' });
      this.showToast('You have been logged out.', 'info');
      setTimeout(() => {
        window.location.href = '/index.html';
      }, 400);
    } catch (err) {
      window.location.href = '/index.html';
    }
  },

  setupMobileMenu() {
    const toggleBtn = document.querySelector('.mobile-nav-toggle');
    const navLinks = document.querySelector('.nav-links');
    if (toggleBtn && navLinks) {
      toggleBtn.addEventListener('click', () => {
        navLinks.classList.toggle('open');
      });
    }
  },

  setupNotifications() {
    // Toast container init
    if (!document.getElementById('toast-container')) {
      const container = document.createElement('div');
      container.id = 'toast-container';
      document.body.appendChild(container);
    }
  },

  showToast(message, type = 'success') {
    const container = document.getElementById('toast-container');
    if (!container) return;

    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.innerHTML = `<span>${message}</span>`;
    container.appendChild(toast);

    setTimeout(() => {
      toast.style.opacity = '0';
      toast.style.transition = 'opacity 0.3s ease';
      setTimeout(() => toast.remove(), 300);
    }, 3500);
  },

  formatCurrency(amount) {
    if (amount === undefined || amount === null) return '$0.00';
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
      minimumFractionDigits: 2
    }).format(amount);
  },

  formatDate(dateString) {
    if (!dateString) return '';
    const d = new Date(dateString);
    return d.toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  },

  formatDateTime(dateString) {
    if (!dateString) return '';
    const d = new Date(dateString);
    return d.toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  },

  getTimeRemaining(endTimeStr) {
    const total = Date.parse(endTimeStr) - Date.parse(new Date());
    const seconds = Math.floor((total / 1000) % 60);
    const minutes = Math.floor((total / 1000 / 60) % 60);
    const hours = Math.floor((total / (1000 * 60 * 60)) % 24);
    const days = Math.floor(total / (1000 * 60 * 60 * 24));
    return { total, days, hours, minutes, seconds };
  }
};

document.addEventListener('DOMContentLoaded', () => {
  App.init();
});
