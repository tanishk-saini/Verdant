/**
 * Artist Studio Dashboard Module
 */

const ArtistDashboard = {
  artworks: [],
  categories: [],
  sales: [],
  submissions: [],

  async init() {
    await App.checkAuth();
    if (!App.currentUser || (App.currentUser.role !== 'ROLE_ARTIST' && App.currentUser.role !== 'ROLE_ADMIN')) {
      window.location.href = '/login.html?redirect=/artist-dashboard.html';
      return;
    }

    this.setupTabs();
    await this.loadCategories();
    await this.loadArtworks();
    await this.loadSales();
    await this.loadExhibitionSubmissions();
    this.setupUploadModal();
    this.setupAuctionModal();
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

  async loadCategories() {
    try {
      const res = await fetch('/api/categories');
      const data = await res.json();
      if (data.success && data.data) {
        this.categories = data.data;
        const select = document.getElementById('artwork-category-select');
        if (select) {
          select.innerHTML = '<option value="">-- Select Medium/Category --</option>' +
            this.categories.map(c => `<option value="${c.id}">${c.name}</option>`).join('');
        }
      }
    } catch (e) {}
  },

  async loadArtworks() {
    try {
      const res = await fetch('/api/artworks/my-artworks');
      const data = await res.json();
      if (data.success && data.data) {
        this.artworks = data.data;
        this.renderStats();
        this.renderArtworksTable();
      }
    } catch (e) {}
  },

  async loadSales() {
    try {
      const res = await fetch('/api/purchases/my-sales');
      const data = await res.json();
      if (data.success && data.data) {
        this.sales = data.data;
        this.renderSalesTable();
      }
    } catch (e) {}
  },

  async loadExhibitionSubmissions() {
    try {
      const res = await fetch('/api/exhibitions/my-submissions');
      const data = await res.json();
      if (data.success && data.data) {
        this.submissions = data.data;
        this.renderSubmissionsTable();
      }
    } catch (e) {}
  },

  renderStats() {
    const totalArt = this.artworks.length;
    const approvedArt = this.artworks.filter(a => a.status === 'APPROVED').length;
    const pendingArt = this.artworks.filter(a => a.status === 'PENDING_APPROVAL').length;
    const soldArt = this.artworks.filter(a => a.status === 'SOLD').length;

    let totalEarnings = 0;
    this.sales.forEach(s => {
      totalEarnings += parseFloat(s.sellerPayout || s.pricePaid || 0);
    });

    const statTotal = document.getElementById('stat-total-artworks');
    if (statTotal) statTotal.textContent = totalArt;

    const statApproved = document.getElementById('stat-approved-artworks');
    if (statApproved) statApproved.textContent = approvedArt;

    const statPending = document.getElementById('stat-pending-artworks');
    if (statPending) statPending.textContent = pendingArt;

    const statEarnings = document.getElementById('stat-total-earnings');
    if (statEarnings) statEarnings.textContent = App.formatCurrency(totalEarnings);
  },

  renderArtworksTable() {
    const tbody = document.getElementById('artist-artworks-tbody');
    if (!tbody) return;

    if (this.artworks.length === 0) {
      tbody.innerHTML = '<tr><td colspan="7" style="text-align:center; padding:32px; color:var(--text-muted);">No artworks uploaded yet. Click "+ Upload New Artwork" to add your first creation.</td></tr>';
      return;
    }

    tbody.innerHTML = this.artworks.map(art => {
      let statusBadge = '';
      if (art.status === 'APPROVED') statusBadge = '<span class="badge badge-approved">Approved</span>';
      else if (art.status === 'PENDING_APPROVAL') statusBadge = '<span class="badge badge-pending">Pending Review</span>';
      else if (art.status === 'REJECTED') statusBadge = '<span class="badge badge-rejected" title="' + (art.moderationComment || '') + '">Rejected</span>';
      else if (art.status === 'SOLD') statusBadge = '<span class="badge badge-sold">Sold / Acquired</span>';
      else if (art.status === 'AUCTION_LISTED') statusBadge = '<span class="badge badge-auction">On Auction</span>';

      const canDelete = (art.status !== 'SOLD' && art.status !== 'AUCTION_LISTED');
      const canAuction = (art.status === 'APPROVED');

      return `
        <tr>
          <td style="width: 60px;">
            <img src="${art.thumbnailUrl || art.imageUrl}" alt="${art.title}" style="width: 50px; height: 50px; object-fit: cover; border-radius: var(--radius-sm); border: 1px solid var(--border-subtle);">
          </td>
          <td>
            <strong><a href="/artwork.html?id=${art.id}">${art.title}</a></strong>
            <div style="font-size: 0.75rem; color: var(--text-muted);">${art.medium || ''} &bull; ${art.dimensions || ''}</div>
          </td>
          <td>${art.category ? art.category.name : 'Fine Art'}</td>
          <td>
            <strong>${App.formatCurrency(art.finalPrice)}</strong>
            ${art.discountPercent > 0 ? `<div style="font-size:0.75rem; color:#DC2626;">-${Math.round(art.discountPercent)}% off</div>` : ''}
          </td>
          <td>${statusBadge}</td>
          <td>${art.viewsCount}</td>
          <td>
            <div style="display: flex; gap: 6px;">
              ${canAuction ? `<button onclick="ArtistDashboard.openAuctionModal(${art.id})" class="btn btn-sm btn-outline-green" title="Create Auction">Auction</button>` : ''}
              ${canDelete ? `<button onclick="ArtistDashboard.deleteArtwork(${art.id})" class="btn btn-sm btn-danger-outline" title="Delete">Delete</button>` : ''}
            </div>
          </td>
        </tr>
      `;
    }).join('');
  },

  renderSalesTable() {
    const tbody = document.getElementById('artist-sales-tbody');
    if (!tbody) return;

    if (this.sales.length === 0) {
      tbody.innerHTML = '<tr><td colspan="6" style="text-align:center; padding:32px; color:var(--text-muted);">No sales recorded yet.</td></tr>';
      return;
    }

    tbody.innerHTML = this.sales.map(s => `
      <tr>
        <td style="font-family: var(--font-mono); font-size: 0.8125rem;">${s.orderNumber}</td>
        <td>${App.formatDate(s.purchaseDate)}</td>
        <td><strong>${s.artwork.title}</strong></td>
        <td>${s.buyer.fullName}</td>
        <td>${App.formatCurrency(s.pricePaid)}</td>
        <td style="font-weight: 700; color: var(--color-green-primary);">${App.formatCurrency(s.sellerPayout)}</td>
      </tr>
    `).join('');
  },

  renderSubmissionsTable() {
    const tbody = document.getElementById('artist-submissions-tbody');
    if (!tbody) return;

    if (this.submissions.length === 0) {
      tbody.innerHTML = '<tr><td colspan="5" style="text-align:center; padding:32px; color:var(--text-muted);">You have not submitted artworks to any virtual exhibitions yet.</td></tr>';
      return;
    }

    tbody.innerHTML = this.submissions.map(sub => {
      let badge = '';
      if (sub.status === 'APPROVED') badge = '<span class="badge badge-approved">Curated / Accepted</span>';
      else if (sub.status === 'PENDING') badge = '<span class="badge badge-pending">Under Review</span>';
      else if (sub.status === 'REJECTED') badge = '<span class="badge badge-rejected">Not Selected</span>';

      return `
        <tr>
          <td><strong>${sub.exhibition.title}</strong></td>
          <td>${sub.artwork.title}</td>
          <td>${App.formatDate(sub.submissionDate)}</td>
          <td>${badge}</td>
          <td style="font-size: 0.8125rem; color: var(--text-secondary);">${sub.curatorNotes || '&mdash;'}</td>
        </tr>
      `;
    }).join('');
  },

  setupUploadModal() {
    const modal = document.getElementById('upload-artwork-modal');
    const openBtn = document.getElementById('open-upload-modal-btn');
    const closeBtn = document.getElementById('close-upload-modal-btn');
    const form = document.getElementById('upload-artwork-form');
    const fileInput = document.getElementById('artwork-file-input');
    const previewContainer = document.getElementById('artwork-upload-preview');

    if (openBtn && modal) {
      openBtn.addEventListener('click', () => modal.classList.add('open'));
    }
    if (closeBtn && modal) {
      closeBtn.addEventListener('click', () => modal.classList.remove('open'));
    }

    // Image Upload & Preview Handler
    if (fileInput) {
      fileInput.addEventListener('change', async () => {
        if (!fileInput.files || fileInput.files.length === 0) return;
        const file = fileInput.files[0];

        const formData = new FormData();
        formData.append('file', file);
        formData.append('folder', 'artworks');

        if (previewContainer) {
          previewContainer.innerHTML = '<span style="font-size:0.8125rem; color:var(--text-muted);">Uploading image file...</span>';
        }

        try {
          const res = await fetch('/api/upload/image', {
            method: 'POST',
            body: formData
          });
          const data = await res.json();

          if (data.success && data.data) {
            document.getElementById('artwork-image-url-input').value = data.data.url;
            if (previewContainer) {
              previewContainer.innerHTML = `<img src="${data.data.url}" style="width:100%; height:160px; object-fit:cover; border-radius:var(--radius-sm); border:1px solid var(--border-subtle);">`;
            }
            App.showToast('Image uploaded and processed successfully!', 'success');
          } else {
            App.showToast(data.message || 'Image upload failed.', 'error');
          }
        } catch (err) {
          App.showToast('Network error uploading image.', 'error');
        }
      });
    }

    if (form) {
      form.addEventListener('submit', async (e) => {
        e.preventDefault();
        const submitBtn = document.getElementById('upload-submit-btn');

        const title = document.getElementById('artwork-title-input').value.trim();
        const imageUrl = document.getElementById('artwork-image-url-input').value.trim();
        const categoryId = document.getElementById('artwork-category-select').value;
        const medium = document.getElementById('artwork-medium-input').value.trim();
        const dimensions = document.getElementById('artwork-dimensions-input').value.trim();
        const yearCreated = parseInt(document.getElementById('artwork-year-input').value) || new Date().getFullYear();
        const originalPrice = parseFloat(document.getElementById('artwork-price-input').value);
        const discountPercent = parseFloat(document.getElementById('artwork-discount-input').value) || 0;
        const description = document.getElementById('artwork-desc-input').value.trim();

        if (!title || !imageUrl || !originalPrice) {
          App.showToast('Please fill in title, image, and original price.', 'error');
          return;
        }

        submitBtn.disabled = true;
        submitBtn.textContent = 'Listing artwork...';

        try {
          const res = await fetch('/api/artworks', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
              title,
              imageUrl,
              categoryId: categoryId ? parseInt(categoryId) : null,
              medium,
              dimensions,
              yearCreated,
              originalPrice,
              discountPercent,
              description,
              forSale: true
            })
          });
          const data = await res.json();

          if (data.success) {
            App.showToast('Artwork uploaded! It is now pending curation review.', 'success');
            modal.classList.remove('open');
            form.reset();
            if (previewContainer) previewContainer.innerHTML = '';
            submitBtn.disabled = false;
            submitBtn.textContent = 'Submit Artwork';
            await this.loadArtworks();
          } else {
            App.showToast(data.message || 'Error listing artwork.', 'error');
            submitBtn.disabled = false;
            submitBtn.textContent = 'Submit Artwork';
          }
        } catch (err) {
          App.showToast('Network error listing artwork.', 'error');
          submitBtn.disabled = false;
          submitBtn.textContent = 'Submit Artwork';
        }
      });
    }
  },

  setupAuctionModal() {
    const modal = document.getElementById('create-auction-modal');
    const closeBtn = document.getElementById('close-auction-modal-btn');
    const form = document.getElementById('create-auction-form');

    if (closeBtn && modal) {
      closeBtn.addEventListener('click', () => modal.classList.remove('open'));
    }

    if (form) {
      form.addEventListener('submit', async (e) => {
        e.preventDefault();
        const submitBtn = document.getElementById('create-auction-submit-btn');

        const artworkId = parseInt(document.getElementById('auction-artwork-id-input').value);
        const title = document.getElementById('auction-title-input').value.trim();
        const startingPrice = parseFloat(document.getElementById('auction-start-price-input').value);
        const reservePrice = parseFloat(document.getElementById('auction-reserve-price-input').value) || null;
        const minBidIncrement = parseFloat(document.getElementById('auction-min-incr-input').value) || 25.00;
        const durationHours = parseInt(document.getElementById('auction-duration-select').value) || 48;
        const description = document.getElementById('auction-desc-input').value.trim();

        const startTime = new Date();
        const endTime = new Date(startTime.getTime() + durationHours * 60 * 60 * 1000);

        submitBtn.disabled = true;
        submitBtn.textContent = 'Creating Auction...';

        try {
          const res = await fetch('/api/auctions', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
              artworkId,
              title,
              startingPrice,
              reservePrice,
              minBidIncrement,
              startTime: startTime.toISOString().slice(0, 19),
              endTime: endTime.toISOString().slice(0, 19),
              description
            })
          });
          const data = await res.json();

          if (data.success) {
            App.showToast('Auction created and listed live!', 'success');
            modal.classList.remove('open');
            form.reset();
            submitBtn.disabled = false;
            submitBtn.textContent = 'Launch Live Auction';
            await this.loadArtworks();
          } else {
            App.showToast(data.message || 'Error creating auction.', 'error');
            submitBtn.disabled = false;
            submitBtn.textContent = 'Launch Live Auction';
          }
        } catch (err) {
          App.showToast('Network error creating auction.', 'error');
          submitBtn.disabled = false;
          submitBtn.textContent = 'Launch Live Auction';
        }
      });
    }
  },

  openAuctionModal(artworkId) {
    const art = this.artworks.find(a => a.id === artworkId);
    if (!art) return;

    const modal = document.getElementById('create-auction-modal');
    if (!modal) return;

    document.getElementById('auction-artwork-id-input').value = art.id;
    document.getElementById('auction-title-input').value = `Live Auction: ${art.title}`;
    document.getElementById('auction-start-price-input').value = Math.round(art.finalPrice * 0.75);
    document.getElementById('auction-reserve-price-input').value = Math.round(art.finalPrice * 0.9);

    modal.classList.add('open');
  },

  async deleteArtwork(id) {
    if (!confirm('Are you sure you want to delete this artwork listing? This action cannot be undone.')) {
      return;
    }

    try {
      const res = await fetch(`/api/artworks/${id}`, { method: 'DELETE' });
      const data = await res.json();
      if (data.success) {
        App.showToast('Artwork removed successfully.', 'info');
        await this.loadArtworks();
      } else {
        App.showToast(data.message || 'Failed to delete artwork.', 'error');
      }
    } catch (e) {
      App.showToast('Error deleting artwork.', 'error');
    }
  }
};
