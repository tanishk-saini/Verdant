/**
 * Exhibition Detail & Virtual Hall Module
 */

const ExhibitionDetail = {
  exhibition: null,
  curatedArtworks: [],
  myApprovedArtworks: [],

  async init() {
    const params = new URLSearchParams(window.location.search);
    const exhibitionId = params.get('id');
    if (!exhibitionId) {
      window.location.href = '/exhibitions.html';
      return;
    }

    await this.fetchExhibition(exhibitionId);
    await this.fetchCuratedArtworks(exhibitionId);
    this.setupSubmitModal();
  },

  async fetchExhibition(id) {
    try {
      const res = await fetch(`/api/exhibitions/${id}`);
      const data = await res.json();
      if (data.success && data.data) {
        this.exhibition = data.data;
        this.renderHeader();
      }
    } catch (e) {}
  },

  async fetchCuratedArtworks(id) {
    const grid = document.getElementById('curated-artworks-grid');
    if (!grid) return;

    try {
      const res = await fetch(`/api/exhibitions/${id}/artworks`);
      const data = await res.json();
      if (data.success && data.data) {
        this.curatedArtworks = data.data;
        this.renderCuratedArtworks();
      }
    } catch (e) {
      grid.innerHTML = '<div style="grid-column: 1/-1; text-align:center; padding:40px; color:#DC2626;">Failed to load curated hall.</div>';
    }
  },

  renderHeader() {
    const ex = this.exhibition;
    document.title = `${ex.title} | Online Art Exhibition`;

    const titleEl = document.getElementById('exhibition-title');
    if (titleEl) titleEl.textContent = ex.title;

    const datesEl = document.getElementById('exhibition-dates');
    if (datesEl) {
      datesEl.textContent = `${App.formatDate(ex.startDate)} — ${App.formatDate(ex.endDate)}`;
    }

    const locEl = document.getElementById('exhibition-location');
    if (locEl) locEl.textContent = ex.locationType || 'Virtual Online Hall';

    const curatorEl = document.getElementById('exhibition-curator-statement');
    if (curatorEl) {
      curatorEl.textContent = ex.curatorStatement || ex.description || 'Curator statement in preparation.';
    }

    const bannerImg = document.getElementById('exhibition-cover-image');
    if (bannerImg) {
      bannerImg.src = ex.coverImageUrl;
      bannerImg.alt = ex.title;
    }

    // Artist submission button
    const actionContainer = document.getElementById('exhibition-header-actions');
    if (actionContainer && App.currentUser && (App.currentUser.role === 'ROLE_ARTIST' || App.currentUser.role === 'ROLE_ADMIN')) {
      if (ex.status === 'ACTIVE' || ex.status === 'UPCOMING') {
        actionContainer.innerHTML = `
          <button onclick="ExhibitionDetail.openSubmitModal()" class="btn btn-primary">
            + Submit Artwork for Curation
          </button>
        `;
      }
    }
  },

  renderCuratedArtworks() {
    const grid = document.getElementById('curated-artworks-grid');
    const countEl = document.getElementById('curated-count');
    if (!grid) return;

    if (countEl) {
      countEl.textContent = `${this.curatedArtworks.length} Curated Artworks on Display`;
    }

    if (this.curatedArtworks.length === 0) {
      grid.innerHTML = `
        <div style="grid-column: 1/-1; text-align:center; padding: 60px 20px; background-color: var(--bg-secondary); border: 1px solid var(--border-subtle); border-radius: var(--radius-sm);">
          <h3>No artworks currently on display</h3>
          <p style="color: var(--text-muted); margin-top: 8px;">Curator selections are being finalized for this exhibition hall.</p>
        </div>
      `;
      return;
    }

    grid.innerHTML = this.curatedArtworks.map(item => {
      const art = item.artwork;
      return `
        <div class="artwork-card">
          <div class="artwork-card-img-wrapper">
            <a href="/artwork.html?id=${art.id}">
              <img src="${art.thumbnailUrl || art.imageUrl}" alt="${art.title}" class="artwork-card-img">
            </a>
          </div>
          <div class="artwork-card-body">
            <span class="artwork-card-category">${art.category ? art.category.name : 'Curated Entry'}</span>
            <h3 class="artwork-card-title">
              <a href="/artwork.html?id=${art.id}">${art.title}</a>
            </h3>
            <div class="artwork-card-artist">${art.artist.fullName} &bull; ${art.medium || ''}</div>
            <div class="artwork-card-footer">
              <span class="price-final">${App.formatCurrency(art.finalPrice)}</span>
              <a href="/artwork.html?id=${art.id}" class="btn btn-sm btn-outline-green">Inspect Artwork</a>
            </div>
          </div>
        </div>
      `;
    }).join('');
  },

  async openSubmitModal() {
    const modal = document.getElementById('submit-artwork-modal');
    const select = document.getElementById('submit-artwork-select');
    if (!modal || !select) return;

    select.innerHTML = '<option value="">Loading your approved artworks...</option>';
    modal.classList.add('open');

    try {
      const res = await fetch('/api/artworks/my-artworks');
      const data = await res.json();
      if (data.success && data.data) {
        this.myApprovedArtworks = data.data.filter(a => a.status === 'APPROVED');
        if (this.myApprovedArtworks.length === 0) {
          select.innerHTML = '<option value="">No approved artworks available to submit</option>';
        } else {
          select.innerHTML = '<option value="">-- Choose an artwork --</option>' +
            this.myApprovedArtworks.map(a => `<option value="${a.id}">${a.title} (${App.formatCurrency(a.finalPrice)})</option>`).join('');
        }
      }
    } catch (e) {
      select.innerHTML = '<option value="">Error loading artworks</option>';
    }
  },

  setupSubmitModal() {
    const modal = document.getElementById('submit-artwork-modal');
    const closeBtn = document.getElementById('close-submit-modal');
    const form = document.getElementById('submit-artwork-form');

    if (closeBtn && modal) {
      closeBtn.addEventListener('click', () => modal.classList.remove('open'));
    }

    if (form) {
      form.addEventListener('submit', async (e) => {
        e.preventDefault();
        const btn = document.getElementById('submit-artwork-btn');
        const artworkId = document.getElementById('submit-artwork-select').value;
        const notes = document.getElementById('submit-notes-input').value.trim();

        if (!artworkId) {
          App.showToast('Please select an artwork to submit.', 'error');
          return;
        }

        btn.disabled = true;
        btn.textContent = 'Submitting...';

        try {
          const res = await fetch('/api/exhibitions/submit', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
              exhibitionId: this.exhibition.id,
              artworkId: parseInt(artworkId),
              curatorNotes: notes
            })
          });
          const data = await res.json();

          if (data.success) {
            App.showToast('Artwork submitted for exhibition curation review!', 'success');
            modal.classList.remove('open');
            form.reset();
            btn.disabled = false;
            btn.textContent = 'Submit to Exhibition';
          } else {
            App.showToast(data.message || 'Submission failed.', 'error');
            btn.disabled = false;
            btn.textContent = 'Submit to Exhibition';
          }
        } catch (err) {
          App.showToast('Error submitting artwork.', 'error');
          btn.disabled = false;
          btn.textContent = 'Submit to Exhibition';
        }
      });
    }
  }
};
