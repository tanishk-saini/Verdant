/**
 * Administrative Control Center Module
 */

const AdminDashboard = {
  users: [],
  pendingArtworks: [],
  allArtworks: [],
  exhibitions: [],
  pendingSubmissions: [],
  purchases: [],

  async init() {
    await App.checkAuth();
    if (!App.currentUser || App.currentUser.role !== 'ROLE_ADMIN') {
      window.location.href = '/login.html?redirect=/admin-dashboard.html';
      return;
    }

    this.setupTabs();
    await this.loadAnalytics();
    await this.loadPendingArtworks();
    await this.loadUsers();
    await this.loadExhibitions();
    await this.loadPendingSubmissions();
    await this.loadPurchases();
    await this.loadSettings();
    await this.loadJdbcInsights();

    this.setupNewExhibitionModal();
    this.setupAnnouncementForm();
    this.setupModerationModal();
  },

  setupTabs() {
    const tabBtns = document.querySelectorAll('.tab-btn');
    tabBtns.forEach(btn => {
      btn.addEventListener('click', (e) => {
        tabBtns.forEach(b => b.classList.remove('active'));
        document.querySelectorAll('.tab-pane').forEach(p => p.classList.remove('active'));

        e.target.classList.add('active');
        const targetId = e.target.getAttribute('data-target');
        const pane = document.getElementById(targetId);
        if (pane) pane.classList.add('active');
      });
    });
  },

  async loadAnalytics() {
    try {
      const res = await fetch('/api/admin/analytics');
      const data = await res.json();
      if (data.success && data.data) {
        const stats = data.data;
        document.getElementById('stat-admin-users').textContent = stats.totalUsers;
        document.getElementById('stat-admin-artists').textContent = stats.totalArtists;
        document.getElementById('stat-admin-artworks').textContent = stats.totalArtworks;
        document.getElementById('stat-admin-pending').textContent = stats.pendingArtworks;
        document.getElementById('stat-admin-exhibitions').textContent = stats.activeExhibitions;
        document.getElementById('stat-admin-auctions').textContent = stats.activeAuctions;
        document.getElementById('stat-admin-volume').textContent = App.formatCurrency(stats.totalSalesVolume);
        document.getElementById('stat-admin-fees').textContent = App.formatCurrency(stats.totalPlatformFees);
      }
    } catch (e) {}
  },

  async loadPendingArtworks() {
    try {
      const res = await fetch('/api/admin/artworks/pending');
      const data = await res.json();
      if (data.success && data.data) {
        this.pendingArtworks = data.data;
        this.renderPendingArtworksTable();
      }
    } catch (e) {}
  },

  renderPendingArtworksTable() {
    const tbody = document.getElementById('pending-artworks-tbody');
    if (!tbody) return;

    if (this.pendingArtworks.length === 0) {
      tbody.innerHTML = '<tr><td colspan="6" style="text-align:center; padding:32px; color:var(--text-muted);">No artworks pending moderation. All submissions are up to date.</td></tr>';
      return;
    }

    tbody.innerHTML = this.pendingArtworks.map(art => `
      <tr>
        <td style="width: 60px;">
          <img src="${art.thumbnailUrl || art.imageUrl}" alt="${art.title}" style="width: 50px; height: 50px; object-fit: cover; border-radius: var(--radius-sm); border: 1px solid var(--border-subtle);">
        </td>
        <td>
          <strong>${art.title}</strong>
          <div style="font-size: 0.75rem; color: var(--text-muted);">${art.medium || ''} &bull; ${art.dimensions || ''}</div>
        </td>
        <td>${art.artist.fullName}</td>
        <td>${art.category ? art.category.name : 'Fine Art'}</td>
        <td style="font-weight: 700;">${App.formatCurrency(art.finalPrice)}</td>
        <td>
          <div style="display: flex; gap: 6px;">
            <button onclick="AdminDashboard.moderateArtwork(${art.id}, 'APPROVED')" class="btn btn-sm btn-primary">Approve</button>
            <button onclick="AdminDashboard.openRejectModal(${art.id})" class="btn btn-sm btn-danger-outline">Reject</button>
          </div>
        </td>
      </tr>
    `).join('');
  },

  async moderateArtwork(id, status, comment = '') {
    try {
      const res = await fetch(`/api/admin/artworks/${id}/moderate`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ status, comment })
      });
      const data = await res.json();

      if (data.success) {
        App.showToast(`Artwork submission ${status.toLowerCase()}!`, 'success');
        await this.loadPendingArtworks();
        await this.loadAnalytics();
      } else {
        App.showToast(data.message || 'Error updating moderation.', 'error');
      }
    } catch (e) {
      App.showToast('Network error moderating artwork.', 'error');
    }
  },

  openRejectModal(id) {
    const reason = prompt('Please enter a reason for rejecting this artwork listing:');
    if (reason !== null) {
      this.moderateArtwork(id, 'REJECTED', reason);
    }
  },

  async loadUsers() {
    try {
      const res = await fetch('/api/admin/users?size=50');
      const data = await res.json();
      if (data.success && data.data) {
        this.users = data.data.content;
        this.renderUsersTable();
      }
    } catch (e) {}
  },

  renderUsersTable() {
    const tbody = document.getElementById('admin-users-tbody');
    if (!tbody) return;

    tbody.innerHTML = this.users.map(u => `
      <tr>
        <td style="font-family: var(--font-mono); font-size: 0.8125rem;">#${u.id}</td>
        <td><strong>${u.fullName}</strong></td>
        <td>${u.email}</td>
        <td>
          <select onchange="AdminDashboard.changeUserRole(${u.id}, this.value)" class="form-select" style="padding: 2px 6px; font-size: 0.8125rem; width: auto;">
            <option value="ROLE_COLLECTOR" ${u.role === 'ROLE_COLLECTOR' ? 'selected' : ''}>Collector</option>
            <option value="ROLE_ARTIST" ${u.role === 'ROLE_ARTIST' ? 'selected' : ''}>Artist</option>
            <option value="ROLE_ADMIN" ${u.role === 'ROLE_ADMIN' ? 'selected' : ''}>Admin</option>
          </select>
        </td>
        <td>
          <button onclick="AdminDashboard.toggleUserActive(${u.id}, ${!u.active})" class="btn btn-sm ${u.active ? 'btn-outline' : 'btn-danger'}">
            ${u.active ? 'Active' : 'Deactivated'}
          </button>
        </td>
      </tr>
    `).join('');
  },

  async changeUserRole(id, newRole) {
    try {
      const res = await fetch(`/api/admin/users/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ role: newRole })
      });
      const data = await res.json();
      if (data.success) {
        App.showToast('User role updated successfully.', 'success');
        await this.loadAnalytics();
      }
    } catch (e) {}
  },

  async toggleUserActive(id, newStatus) {
    try {
      const res = await fetch(`/api/admin/users/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ active: newStatus })
      });
      const data = await res.json();
      if (data.success) {
        App.showToast(`User status updated to ${newStatus ? 'Active' : 'Deactivated'}.`, 'info');
        await this.loadUsers();
      }
    } catch (e) {}
  },

  async loadExhibitions() {
    try {
      const res = await fetch('/api/exhibitions');
      const data = await res.json();
      if (data.success && data.data) {
        this.exhibitions = data.data;
        this.renderExhibitionsTable();
      }
    } catch (e) {}
  },

  renderExhibitionsTable() {
    const tbody = document.getElementById('admin-exhibitions-tbody');
    if (!tbody) return;

    tbody.innerHTML = this.exhibitions.map(ex => `
      <tr>
        <td><strong>${ex.title}</strong></td>
        <td>${App.formatDate(ex.startDate)} &mdash; ${App.formatDate(ex.endDate)}</td>
        <td><span class="badge badge-${ex.status.toLowerCase()}">${ex.status}</span></td>
        <td>${ex.locationType || 'Virtual Hall'}</td>
        <td>
          <a href="/exhibition-detail.html?id=${ex.id}" class="btn btn-sm btn-outline">View Hall</a>
        </td>
      </tr>
    `).join('');
  },

  async loadPendingSubmissions() {
    try {
      const res = await fetch('/api/exhibitions/submissions/pending');
      const data = await res.json();
      if (data.success && data.data) {
        this.pendingSubmissions = data.data;
        this.renderSubmissionsTable();
      }
    } catch (e) {}
  },

  renderSubmissionsTable() {
    const tbody = document.getElementById('admin-submissions-tbody');
    if (!tbody) return;

    if (this.pendingSubmissions.length === 0) {
      tbody.innerHTML = '<tr><td colspan="5" style="text-align:center; padding:32px; color:var(--text-muted);">No pending exhibition submissions to review.</td></tr>';
      return;
    }

    tbody.innerHTML = this.pendingSubmissions.map(sub => `
      <tr>
        <td><strong>${sub.exhibition.title}</strong></td>
        <td>${sub.artwork.title} (by ${sub.submittedBy.fullName})</td>
        <td>${App.formatDate(sub.submissionDate)}</td>
        <td style="font-size: 0.8125rem; color: var(--text-secondary);">${sub.curatorNotes || '&mdash;'}</td>
        <td>
          <div style="display: flex; gap: 6px;">
            <button onclick="AdminDashboard.moderateSubmission(${sub.id}, 'APPROVED')" class="btn btn-sm btn-primary">Curate In</button>
            <button onclick="AdminDashboard.moderateSubmission(${sub.id}, 'REJECTED')" class="btn btn-sm btn-danger-outline">Decline</button>
          </div>
        </td>
      </tr>
    `).join('');
  },

  async moderateSubmission(id, status) {
    try {
      const res = await fetch(`/api/exhibitions/submissions/${id}/moderate`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ status })
      });
      const data = await res.json();
      if (data.success) {
        App.showToast(`Submission ${status.toLowerCase()} for exhibition curation.`, 'success');
        await this.loadPendingSubmissions();
      }
    } catch (e) {}
  },

  async loadPurchases() {
    try {
      const res = await fetch('/api/admin/purchases?size=50');
      const data = await res.json();
      if (data.success && data.data) {
        this.purchases = data.data.content;
        this.renderPurchasesTable();
      }
    } catch (e) {}
  },

  renderPurchasesTable() {
    const tbody = document.getElementById('admin-purchases-tbody');
    if (!tbody) return;

    if (this.purchases.length === 0) {
      tbody.innerHTML = '<tr><td colspan="7" style="text-align:center; padding:32px; color:var(--text-muted);">No transactions recorded yet.</td></tr>';
      return;
    }

    tbody.innerHTML = this.purchases.map(p => `
      <tr>
        <td style="font-family: var(--font-mono); font-size: 0.8125rem;">${p.orderNumber}</td>
        <td>${App.formatDateTime(p.purchaseDate)}</td>
        <td><strong>${p.artwork.title}</strong></td>
        <td>${p.buyer.fullName}</td>
        <td>${p.seller.fullName}</td>
        <td style="font-weight: 700;">${App.formatCurrency(p.pricePaid)}</td>
        <td style="color: var(--color-green-primary); font-weight: 600;">${App.formatCurrency(p.platformFee)}</td>
      </tr>
    `).join('');
  },

  async loadSettings() {
    try {
      const res = await fetch('/api/admin/settings');
      const data = await res.json();
      if (data.success && data.data) {
        const container = document.getElementById('admin-settings-container');
        if (container) {
          container.innerHTML = data.data.map(s => `
            <div style="background-color: var(--bg-primary); border: 1px solid var(--border-subtle); padding: 16px; border-radius: var(--radius-sm); margin-bottom: 12px;">
              <div style="display: flex; justify-content: space-between; align-items: center;">
                <div>
                  <strong>${s.settingKey}</strong>
                  <p style="font-size: 0.8125rem; color: var(--text-muted); margin: 2px 0 0;">${s.description || ''}</p>
                </div>
                <div style="display: flex; gap: 8px;">
                  <input type="text" id="setting-${s.settingKey}" value="${s.settingValue}" class="form-input" style="width: 260px;">
                  <button onclick="AdminDashboard.saveSetting('${s.settingKey}')" class="btn btn-sm btn-outline">Save</button>
                </div>
              </div>
            </div>
          `).join('');
        }
      }
    } catch (e) {}
  },

  async loadJdbcInsights() {
    try {
      const [dbRes, catRes, artistRes] = await Promise.all([
        fetch('/api/system/db-status'),
        fetch('/api/admin/analytics/categories'),
        fetch('/api/admin/analytics/top-artists?limit=5')
      ]);

      const dbData = await dbRes.json();
      const telemetryCard = document.getElementById('db-telemetry-card');
      if (telemetryCard && dbData.success && dbData.data) {
        const info = dbData.data;
        const counts = info.tableCounts || {};
        telemetryCard.innerHTML = `
          <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 12px; margin-bottom: 14px;">
            <div><span style="font-size:0.75rem; color:var(--text-muted); display:block;">Engine</span><strong>${info.databaseProduct || 'Unknown'} ${info.databaseVersion || ''}</strong></div>
            <div><span style="font-size:0.75rem; color:var(--text-muted); display:block;">JDBC Driver</span><strong>${info.driverName || 'Unknown'}</strong></div>
            <div><span style="font-size:0.75rem; color:var(--text-muted); display:block;">Schema / Catalog</span><strong>${info.schemaCatalog || 'artexhibition'}</strong></div>
            <div><span style="font-size:0.75rem; color:var(--text-muted); display:block;">Connection Status</span><span class="badge badge-approved">${info.connected ? 'CONNECTED' : 'DISCONNECTED'}</span></div>
          </div>
          <div style="display: flex; flex-wrap: wrap; gap: 12px; font-size: 0.8125rem; color: var(--text-secondary); border-top: 1px solid var(--border-subtle); padding-top: 10px;">
            ${Object.entries(counts).map(([tbl, cnt]) => `<span><strong>${tbl}:</strong> ${cnt} rows</span>`).join(' &bull; ')}
          </div>
        `;
      }

      const catData = await catRes.json();
      const catTbody = document.getElementById('jdbc-categories-tbody');
      if (catTbody && catData.success && catData.data) {
        catTbody.innerHTML = catData.data.map(c => `
          <tr>
            <td><strong>${c.categoryName}</strong></td>
            <td>${c.artworkCount}</td>
            <td>${c.approvedCount}</td>
            <td>${App.formatCurrency(c.averagePrice)}</td>
            <td>${c.totalViews}</td>
          </tr>
        `).join('');
      }

      const artistData = await artistRes.json();
      const artistTbody = document.getElementById('jdbc-top-artists-tbody');
      if (artistTbody && artistData.success && artistData.data) {
        artistTbody.innerHTML = artistData.data.map(a => `
          <tr>
            <td><strong>${a.fullName}</strong><div style="font-size:0.75rem; color:var(--text-muted);">${a.location || ''}</div></td>
            <td>${a.artworksCount}</td>
            <td>${a.salesCount}</td>
            <td style="font-weight:700; color:var(--color-green-primary);">${App.formatCurrency(a.totalEarnings)}</td>
          </tr>
        `).join('');
      }
    } catch (e) {}
  },

  async saveSetting(key) {
    const input = document.getElementById(`setting-${key}`);
    if (!input) return;

    try {
      const res = await fetch('/api/admin/settings', {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ key, value: input.value.trim() })
      });
      const data = await res.json();
      if (data.success) {
        App.showToast(`Setting "${key}" updated successfully.`, 'success');
      }
    } catch (e) {}
  },

  setupNewExhibitionModal() {
    const modal = document.getElementById('new-exhibition-modal');
    const openBtn = document.getElementById('open-new-exhibition-btn');
    const closeBtn = document.getElementById('close-new-exhibition-btn');
    const form = document.getElementById('new-exhibition-form');

    if (openBtn && modal) {
      openBtn.addEventListener('click', () => modal.classList.add('open'));
    }
    if (closeBtn && modal) {
      closeBtn.addEventListener('click', () => modal.classList.remove('open'));
    }

    if (form) {
      form.addEventListener('submit', async (e) => {
        e.preventDefault();
        const submitBtn = document.getElementById('create-exhibition-submit-btn');

        const title = document.getElementById('exhibition-title-input').value.trim();
        const coverImageUrl = document.getElementById('exhibition-cover-url-input').value.trim();
        const startDate = document.getElementById('exhibition-start-date-input').value;
        const endDate = document.getElementById('exhibition-end-date-input').value;
        const description = document.getElementById('exhibition-desc-input').value.trim();
        const curatorStatement = document.getElementById('exhibition-curator-input').value.trim();

        if (!title || !coverImageUrl || !startDate || !endDate) {
          App.showToast('Please provide title, cover image URL, and exhibition dates.', 'error');
          return;
        }

        submitBtn.disabled = true;
        submitBtn.textContent = 'Publishing Exhibition...';

        try {
          const res = await fetch('/api/exhibitions', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
              title,
              coverImageUrl,
              startDate: `${startDate}T00:00:00`,
              endDate: `${endDate}T23:59:59`,
              description,
              curatorStatement
            })
          });
          const data = await res.json();

          if (data.success) {
            App.showToast('Virtual Exhibition created and published!', 'success');
            modal.classList.remove('open');
            form.reset();
            submitBtn.disabled = false;
            submitBtn.textContent = 'Create & Schedule Exhibition';
            await this.loadExhibitions();
            await this.loadAnalytics();
          } else {
            App.showToast(data.message || 'Failed to create exhibition.', 'error');
            submitBtn.disabled = false;
            submitBtn.textContent = 'Create & Schedule Exhibition';
          }
        } catch (err) {
          App.showToast('Network error creating exhibition.', 'error');
          submitBtn.disabled = false;
          submitBtn.textContent = 'Create & Schedule Exhibition';
        }
      });
    }
  },

  setupAnnouncementForm() {
    const form = document.getElementById('broadcast-announcement-form');
    if (!form) return;

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      const title = document.getElementById('announcement-title-input').value.trim();
      const message = document.getElementById('announcement-msg-input').value.trim();
      const link = document.getElementById('announcement-link-input').value.trim() || '/gallery.html';

      if (!title || !message) {
        App.showToast('Please provide an announcement title and message.', 'error');
        return;
      }

      try {
        const res = await fetch('/api/admin/announcements', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ title, message, link })
        });
        const data = await res.json();

        if (data.success) {
          App.showToast('Platform announcement broadcasted to all users!', 'success');
          form.reset();
        }
      } catch (e) {
        App.showToast('Error broadcasting announcement.', 'error');
      }
    });
  },

  setupModerationModal() {}
};
