/**
 * Collector Desk & Personal Vault Module
 */

const CollectorDashboard = {
  collection: [],
  wishlist: [],
  purchases: [],
  myBids: [],

  async init() {
    await App.checkAuth();
    if (!App.currentUser) {
      window.location.href = '/login.html?redirect=/collector-dashboard.html';
      return;
    }

    this.setupTabs();
    await this.loadCollection();
    await this.loadWishlist();
    await this.loadPurchases();
    await this.loadMyBids();
    this.setupResellAuctionModal();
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

  async loadCollection() {
    try {
      const res = await fetch('/api/artworks/my-collection');
      const data = await res.json();
      if (data.success && data.data) {
        this.collection = data.data;
        this.renderStats();
        this.renderCollectionGrid();
      }
    } catch (e) {}
  },

  async loadWishlist() {
    try {
      const res = await fetch('/api/wishlist');
      const data = await res.json();
      if (data.success && data.data) {
        this.wishlist = data.data;
        this.renderWishlistGrid();
      }
    } catch (e) {}
  },

  async loadPurchases() {
    try {
      const res = await fetch('/api/purchases/my-purchases');
      const data = await res.json();
      if (data.success && data.data) {
        this.purchases = data.data;
        this.renderPurchasesTable();
      }
    } catch (e) {}
  },

  async loadMyBids() {
    try {
      const res = await fetch('/api/auctions/my-bids');
      const data = await res.json();
      if (data.success && data.data) {
        this.myBids = data.data;
        this.renderBidsTable();
      }
    } catch (e) {}
  },

  renderStats() {
    const collCount = this.collection.length;
    const wishCount = this.wishlist.length;
    let totalSpent = 0;
    this.purchases.forEach(p => {
      totalSpent += parseFloat(p.pricePaid || 0);
    });

    const statColl = document.getElementById('stat-collector-vault');
    if (statColl) statColl.textContent = collCount;

    const statSpent = document.getElementById('stat-total-spent');
    if (statSpent) statSpent.textContent = App.formatCurrency(totalSpent);

    const statWish = document.getElementById('stat-wishlist-count');
    if (statWish) statWish.textContent = wishCount;
  },

  renderCollectionGrid() {
    const grid = document.getElementById('vault-artworks-grid');
    if (!grid) return;

    if (this.collection.length === 0) {
      grid.innerHTML = `
        <div style="grid-column: 1/-1; text-align: center; padding: 60px 20px; background-color: var(--bg-secondary); border: 1px solid var(--border-subtle); border-radius: var(--radius-sm);">
          <h3>Your Private Collection is Empty</h3>
          <p style="color: var(--text-muted); margin-top: 8px;">Explore the gallery and virtual exhibitions to acquire unique original artworks.</p>
          <a href="/gallery.html" class="btn btn-primary" style="margin-top: 16px;">Browse Curated Gallery</a>
        </div>
      `;
      return;
    }

    grid.innerHTML = this.collection.map(art => `
      <div class="artwork-card">
        <div class="artwork-card-img-wrapper">
          <a href="/artwork.html?id=${art.id}">
            <img src="${art.thumbnailUrl || art.imageUrl}" alt="${art.title}" class="artwork-card-img">
          </a>
          <span class="badge badge-sold" style="position: absolute; top: 8px; left: 8px;">In Your Vault</span>
        </div>
        <div class="artwork-card-body">
          <span class="artwork-card-category">${art.category ? art.category.name : 'Masterpiece'}</span>
          <h3 class="artwork-card-title">
            <a href="/artwork.html?id=${art.id}">${art.title}</a>
          </h3>
          <div class="artwork-card-artist">By ${art.artist.fullName}</div>
          <p style="font-size: 0.8125rem; color: var(--text-muted); margin-bottom: 12px;">${art.medium || ''} &bull; ${art.dimensions || ''}</p>
          <div class="artwork-card-footer">
            <button onclick="CollectorDashboard.openResellModal(${art.id})" class="btn btn-sm btn-outline-green" ${art.status === 'AUCTION_LISTED' ? 'disabled' : ''}>
              ${art.status === 'AUCTION_LISTED' ? 'Listed in Auction' : 'Resell on Auction'}
            </button>
            <a href="/artwork.html?id=${art.id}" class="btn btn-sm btn-outline">View Piece</a>
          </div>
        </div>
      </div>
    `).join('');
  },

  renderWishlistGrid() {
    const grid = document.getElementById('wishlist-grid');
    if (!grid) return;

    if (this.wishlist.length === 0) {
      grid.innerHTML = `
        <div style="grid-column: 1/-1; text-align: center; padding: 40px; color: var(--text-muted);">
          You have no saved artworks in your wishlist. Click the heart icon on any artwork to save it here.
        </div>
      `;
      return;
    }

    grid.innerHTML = this.wishlist.map(w => {
      const art = w.artwork;
      return `
        <div class="artwork-card">
          <div class="artwork-card-img-wrapper">
            <a href="/artwork.html?id=${art.id}">
              <img src="${art.thumbnailUrl || art.imageUrl}" alt="${art.title}" class="artwork-card-img">
            </a>
            <button class="artwork-card-wishlist-btn active" onclick="CollectorDashboard.removeWishlist(${art.id})">♥</button>
          </div>
          <div class="artwork-card-body">
            <h3 class="artwork-card-title">
              <a href="/artwork.html?id=${art.id}">${art.title}</a>
            </h3>
            <div class="artwork-card-artist">${art.artist.fullName}</div>
            <div class="artwork-card-footer">
              <span class="price-final">${App.formatCurrency(art.finalPrice)}</span>
              ${art.status === 'APPROVED' ? `<a href="/checkout.html?artworkId=${art.id}" class="btn btn-sm btn-primary">Acquire</a>` : `<span class="badge badge-sold">${art.status}</span>`}
            </div>
          </div>
        </div>
      `;
    }).join('');
  },

  renderPurchasesTable() {
    const tbody = document.getElementById('purchases-table-tbody');
    if (!tbody) return;

    if (this.purchases.length === 0) {
      tbody.innerHTML = '<tr><td colspan="6" style="text-align:center; padding:32px; color:var(--text-muted);">No acquisitions recorded yet.</td></tr>';
      return;
    }

    tbody.innerHTML = this.purchases.map(p => `
      <tr>
        <td style="font-family: var(--font-mono); font-size: 0.8125rem;">${p.orderNumber}</td>
        <td>${App.formatDate(p.purchaseDate)}</td>
        <td><strong>${p.artwork.title}</strong></td>
        <td>${p.seller.fullName}</td>
        <td style="font-weight: 700;">${App.formatCurrency(p.pricePaid)}</td>
        <td>
          <div style="display: flex; gap: 6px;">
            <a href="/checkout.html?artworkId=${p.artwork.id}" onclick="CollectorDashboard.viewReceipt('${p.orderNumber}'); return false;" class="btn btn-sm btn-outline">
              Receipt
            </a>
            <a href="/certificate/${p.orderNumber}" target="_blank" class="btn btn-sm btn-primary">
              Certificate
            </a>
          </div>
        </td>
      </tr>
    `).join('');
  },

  renderBidsTable() {
    const tbody = document.getElementById('my-bids-tbody');
    if (!tbody) return;

    if (this.myBids.length === 0) {
      tbody.innerHTML = '<tr><td colspan="5" style="text-align:center; padding:32px; color:var(--text-muted);">You have not placed any bids in auctions yet.</td></tr>';
      return;
    }

    tbody.innerHTML = this.myBids.map(b => `
      <tr>
        <td><strong>${b.auction.title}</strong></td>
        <td>${App.formatCurrency(b.amount)}</td>
        <td>
          ${b.winning ? '<span class="badge badge-approved">Leading Bid</span>' : '<span class="badge badge-rejected">Outbid</span>'}
        </td>
        <td>${App.formatDateTime(b.bidTime)}</td>
        <td>
          <a href="/auction-detail.html?id=${b.auction.id}" class="btn btn-sm btn-outline-green">Live Room</a>
        </td>
      </tr>
    `).join('');
  },

  async removeWishlist(artworkId) {
    try {
      await fetch(`/api/wishlist/${artworkId}`, { method: 'DELETE' });
      App.showToast('Removed from wishlist', 'info');
      await this.loadWishlist();
    } catch (e) {}
  },

  async viewReceipt(orderNumber) {
    try {
      const res = await fetch(`/api/purchases/order/${orderNumber}`);
      const data = await res.json();
      if (data.success && data.data) {
        const modal = document.getElementById('receipt-modal');
        const body = document.getElementById('receipt-modal-body');
        if (modal && body) {
          const p = data.data;
          body.innerHTML = `
            <div style="font-size: 0.875rem;">
              <p><strong>Order Number:</strong> ${p.orderNumber}</p>
              <p><strong>Date:</strong> ${App.formatDateTime(p.purchaseDate)}</p>
              <p><strong>Artwork:</strong> ${p.artwork.title} by ${p.artwork.artist.fullName}</p>
              <p><strong>Settled Amount:</strong> ${App.formatCurrency(p.pricePaid)}</p>
              <p><strong>Payment Status:</strong> Verified Simulated Settlement (${p.paymentReference})</p>
              <p><strong>Acquired By:</strong> ${p.billingName} (${p.billingEmail})</p>
            </div>
          `;
          modal.classList.add('open');
        }
      }
    } catch (e) {}
  },

  openResellModal(artworkId) {
    const art = this.collection.find(a => a.id === artworkId);
    if (!art) return;

    const modal = document.getElementById('resell-auction-modal');
    if (!modal) return;

    document.getElementById('resell-artwork-id-input').value = art.id;
    document.getElementById('resell-title-input').value = `Secondary Resale: ${art.title}`;
    document.getElementById('resell-start-price-input').value = Math.round(art.finalPrice * 0.8);
    document.getElementById('resell-reserve-price-input').value = Math.round(art.finalPrice);

    modal.classList.add('open');
  },

  setupResellAuctionModal() {
    const modal = document.getElementById('resell-auction-modal');
    const closeBtn = document.getElementById('close-resell-modal-btn');
    const form = document.getElementById('resell-auction-form');

    if (closeBtn && modal) {
      closeBtn.addEventListener('click', () => modal.classList.remove('open'));
    }

    if (form) {
      form.addEventListener('submit', async (e) => {
        e.preventDefault();
        const submitBtn = document.getElementById('resell-submit-btn');

        const artworkId = parseInt(document.getElementById('resell-artwork-id-input').value);
        const title = document.getElementById('resell-title-input').value.trim();
        const startingPrice = parseFloat(document.getElementById('resell-start-price-input').value);
        const reservePrice = parseFloat(document.getElementById('resell-reserve-price-input').value) || null;
        const minBidIncrement = parseFloat(document.getElementById('resell-min-incr-input').value) || 25.00;
        const durationHours = parseInt(document.getElementById('resell-duration-select').value) || 48;
        const description = document.getElementById('resell-desc-input').value.trim();

        const startTime = new Date();
        const endTime = new Date(startTime.getTime() + durationHours * 60 * 60 * 1000);

        submitBtn.disabled = true;
        submitBtn.textContent = 'Listing Auction...';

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
            App.showToast('Secondary auction created successfully!', 'success');
            modal.classList.remove('open');
            form.reset();
            submitBtn.disabled = false;
            submitBtn.textContent = 'Launch Secondary Resale Auction';
            await this.loadCollection();
          } else {
            App.showToast(data.message || 'Error listing auction.', 'error');
            submitBtn.disabled = false;
            submitBtn.textContent = 'Launch Secondary Resale Auction';
          }
        } catch (err) {
          App.showToast('Network error listing auction.', 'error');
          submitBtn.disabled = false;
          submitBtn.textContent = 'Launch Secondary Resale Auction';
        }
      });
    }
  }
};
