/**
 * Virtual Exhibitions Module
 */

const Exhibitions = {
  currentTab: 'ALL',

  async init() {
    this.setupTabs();
    await this.fetchExhibitions();
  },

  setupTabs() {
    const tabs = document.querySelectorAll('.tab-btn');
    tabs.forEach(tab => {
      tab.addEventListener('click', (e) => {
        tabs.forEach(t => t.classList.remove('active'));
        e.target.classList.add('active');
        this.currentTab = e.target.getAttribute('data-status');
        this.fetchExhibitions();
      });
    });
  },

  async fetchExhibitions() {
    const container = document.getElementById('exhibitions-grid');
    if (!container) return;

    container.innerHTML = '<div style="grid-column: 1/-1; text-align: center; padding: 40px; color: var(--text-muted);">Loading virtual exhibitions...</div>';

    let url = '/api/exhibitions';
    if (this.currentTab && this.currentTab !== 'ALL') {
      url += `?status=${this.currentTab}`;
    }

    try {
      const res = await fetch(url);
      const data = await res.json();

      if (data.success && data.data) {
        const exhibitions = data.data;

        if (exhibitions.length === 0) {
          container.innerHTML = `
            <div style="grid-column: 1/-1; text-align: center; padding: 60px 20px; background-color: var(--bg-secondary); border: 1px solid var(--border-subtle); border-radius: var(--radius-sm);">
              <h3>No exhibitions found in this category</h3>
              <p style="color: var(--text-muted); margin-top: 8px;">Check back soon for new curated virtual hall openings.</p>
            </div>
          `;
          return;
        }

        container.innerHTML = exhibitions.map(ex => this.renderExhibitionCard(ex)).join('');
      }
    } catch (e) {
      container.innerHTML = '<div style="grid-column: 1/-1; text-align: center; color: #DC2626; padding: 40px;">Failed to load exhibitions.</div>';
    }
  },

  renderExhibitionCard(ex) {
    let badge = '';
    if (ex.status === 'ACTIVE') {
      badge = '<span class="badge badge-active">Live Exhibition</span>';
    } else if (ex.status === 'UPCOMING') {
      badge = '<span class="badge badge-upcoming">Opening Soon</span>';
    } else if (ex.status === 'PAST') {
      badge = '<span class="badge badge-past">Archived</span>';
    }

    return `
      <div class="artwork-card" style="border-radius: var(--radius-sm);">
        <div style="position: relative; width: 100%; aspect-ratio: 16 / 9; background-color: var(--bg-tertiary); overflow: hidden;">
          <a href="/exhibition-detail.html?id=${ex.id}">
            <img src="${ex.coverImageUrl}" alt="${ex.title}" style="width: 100%; height: 100%; object-fit: cover;">
          </a>
          <div style="position: absolute; top: 12px; left: 12px;">
            ${badge}
          </div>
        </div>
        <div class="artwork-card-body">
          <div style="font-size: 0.8125rem; color: var(--color-green-primary); font-weight: 600; margin-bottom: 4px;">
            ${App.formatDate(ex.startDate)} &mdash; ${App.formatDate(ex.endDate)}
          </div>
          <h3 style="font-size: 1.25rem; font-weight: 600; margin-bottom: 8px;">
            <a href="/exhibition-detail.html?id=${ex.id}">${ex.title}</a>
          </h3>
          <p style="font-size: 0.875rem; color: var(--text-secondary); margin-bottom: 16px; display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden;">
            ${ex.description || ex.curatorStatement || ''}
          </p>
          <div class="artwork-card-footer">
            <span style="font-size: 0.8125rem; color: var(--text-muted);">${ex.locationType || 'Virtual Online Hall'}</span>
            <a href="/exhibition-detail.html?id=${ex.id}" class="btn btn-sm btn-outline-green">Enter Exhibition &rarr;</a>
          </div>
        </div>
      </div>
    `;
  }
};
