/**
 * Artwork Detail Page Module
 */

const ArtworkDetail = {
  artwork: null,
  isWishlisted: false,

  async init() {
    const params = new URLSearchParams(window.location.search);
    const artworkId = params.get('id');
    if (!artworkId) {
      window.location.href = '/gallery.html';
      return;
    }

    await this.fetchArtwork(artworkId);
    await this.checkWishlist(artworkId);
    this.setupModals();
  },

  async fetchArtwork(id) {
    const container = document.getElementById('artwork-detail-container');
    if (!container) return;

    try {
      const res = await fetch(`/api/artworks/${id}`);
      const data = await res.json();

      if (data.success && data.data) {
        this.artwork = data.data;
        this.renderDetail();
      } else {
        container.innerHTML = '<div style="text-align:center; padding:60px;"><h3>Artwork not found</h3><a href="/gallery.html" class="btn btn-outline" style="margin-top:16px;">Back to Gallery</a></div>';
      }
    } catch (e) {
      container.innerHTML = '<div style="text-align:center; color:#DC2626; padding:60px;">Error loading artwork details.</div>';
    }
  },

  async checkWishlist(id) {
    if (!App.currentUser) return;
    try {
      const res = await fetch(`/api/wishlist/check/${id}`);
      const data = await res.json();
      if (data.success && data.data) {
        this.isWishlisted = data.data.inWishlist;
        this.updateWishlistBtn();
      }
    } catch (e) {}
  },

  renderDetail() {
    const art = this.artwork;
    document.title = `${art.title} by ${art.artist.fullName} | Online Art Exhibition`;

    const imgEl = document.getElementById('artwork-main-image');
    if (imgEl) {
      imgEl.src = art.imageUrl;
      imgEl.alt = art.title;
    }

    const titleEl = document.getElementById('artwork-title');
    if (titleEl) titleEl.textContent = art.title;

    const artistNameEl = document.getElementById('artwork-artist-name');
    if (artistNameEl) {
      artistNameEl.innerHTML = `<a href="/artist.html?id=${art.artist.id}" style="color:var(--text-primary); font-weight:600;">${art.artist.fullName}</a>`;
    }

    const artistBioEl = document.getElementById('artwork-artist-bio');
    if (artistBioEl) artistBioEl.textContent = art.artist.bio || 'Professional exhibiting artist.';

    const categoryEl = document.getElementById('artwork-category');
    if (categoryEl) categoryEl.textContent = art.category ? art.category.name : 'Contemporary Art';

    const mediumEl = document.getElementById('artwork-medium');
    if (mediumEl) mediumEl.textContent = art.medium || 'Mixed Media';

    const dimensionsEl = document.getElementById('artwork-dimensions');
    if (dimensionsEl) dimensionsEl.textContent = art.dimensions || 'Dimensions on request';

    const yearEl = document.getElementById('artwork-year');
    if (yearEl) yearEl.textContent = art.yearCreated ? art.yearCreated.toString() : 'Recent work';

    const descEl = document.getElementById('artwork-description');
    if (descEl) descEl.textContent = art.description || 'No description provided for this work.';

    const viewsEl = document.getElementById('artwork-views');
    if (viewsEl) viewsEl.textContent = `${art.viewsCount} views`;

    // Pricing & Purchase Box
    const priceBox = document.getElementById('artwork-price-display');
    const hasDiscount = art.discountPercent && parseFloat(art.discountPercent) > 0;

    if (priceBox) {
      if (hasDiscount) {
        priceBox.innerHTML = `
          <div style="display:flex; align-items:baseline; gap:12px;">
            <span style="font-size:2rem; font-weight:700; color:var(--text-primary);">${App.formatCurrency(art.finalPrice)}</span>
            <span class="price-original-striked" style="font-size:1.125rem;">${App.formatCurrency(art.originalPrice)}</span>
            <span class="badge badge-discount">Save ${Math.round(art.discountPercent)}%</span>
          </div>
        `;
      } else {
        priceBox.innerHTML = `
          <span style="font-size:2rem; font-weight:700; color:var(--text-primary);">${App.formatCurrency(art.finalPrice)}</span>
        `;
      }
    }

    // Action Buttons
    const actionsContainer = document.getElementById('artwork-actions');
    if (actionsContainer) {
      const isOwner = App.currentUser && (App.currentUser.id === art.currentOwner.id);

      if (art.status === 'SOLD') {
        actionsContainer.innerHTML = `
          <div style="background-color:var(--bg-secondary); border:1px solid var(--border-subtle); padding:16px; border-radius:var(--radius-sm); text-align:center;">
            <span class="badge badge-sold" style="font-size:0.875rem; padding:4px 12px; margin-bottom:8px;">Acquired Piece</span>
            <p style="margin-top:8px; font-size:0.875rem; color:var(--text-secondary);">This artwork is part of a private collection and is currently not available for acquisition.</p>
          </div>
        `;
      } else if (art.status === 'AUCTION_LISTED') {
        actionsContainer.innerHTML = `
          <div style="background-color:var(--bg-secondary); border:1px solid var(--border-subtle); padding:16px; border-radius:var(--radius-sm);">
            <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:12px;">
              <span class="badge badge-auction">Currently on Live Auction</span>
            </div>
            <p style="font-size:0.875rem; color:var(--text-secondary); margin-bottom:16px;">This piece is currently scheduled or live on auction. You can view the live room and place bids.</p>
            <a href="/auctions.html" class="btn btn-primary" style="width:100%;">View in Live Auctions &rarr;</a>
          </div>
        `;
      } else if (isOwner) {
        actionsContainer.innerHTML = `
          <div style="background-color:var(--bg-secondary); border:1px solid var(--border-subtle); padding:16px; border-radius:var(--radius-sm);">
            <p style="font-size:0.875rem; color:var(--color-green-primary); font-weight:600; margin-bottom:8px;">You currently own this artwork listing.</p>
            <a href="/artist-dashboard.html" class="btn btn-sm btn-outline" style="width:100%;">Manage in Studio Dashboard</a>
          </div>
        `;
      } else {
        actionsContainer.innerHTML = `
          <div style="display:flex; flex-direction:column; gap:12px;">
            <a href="/checkout.html?artworkId=${art.id}" class="btn btn-lg btn-primary" style="width:100%;">
              Direct Acquisition &bull; ${App.formatCurrency(art.finalPrice)}
            </a>
            <div style="display:grid; grid-template-columns:1fr 1fr; gap:8px;">
              <button onclick="ArtworkDetail.openNegotiationModal()" class="btn btn-outline">
                Inquire & Negotiate
              </button>
              <button id="detail-wishlist-btn" onclick="ArtworkDetail.toggleWishlist()" class="btn btn-outline">
                ${this.isWishlisted ? '♥ Saved' : '♡ Save to Wishlist'}
              </button>
            </div>
          </div>
        `;
      }
    }
  },

  updateWishlistBtn() {
    const btn = document.getElementById('detail-wishlist-btn');
    if (btn) {
      btn.innerHTML = this.isWishlisted ? '♥ Saved to Wishlist' : '♡ Save to Wishlist';
      if (this.isWishlisted) {
        btn.style.color = '#DC2626';
        btn.style.borderColor = '#DC2626';
      } else {
        btn.style.color = '';
        btn.style.borderColor = '';
      }
    }
  },

  async toggleWishlist() {
    if (!App.currentUser) {
      App.showToast('Please sign in to save artworks to your wishlist.', 'info');
      setTimeout(() => window.location.href = '/login.html', 800);
      return;
    }

    try {
      if (this.isWishlisted) {
        await fetch(`/api/wishlist/${this.artwork.id}`, { method: 'DELETE' });
        this.isWishlisted = false;
        App.showToast('Removed from wishlist', 'info');
      } else {
        await fetch(`/api/wishlist/${this.artwork.id}`, { method: 'POST' });
        this.isWishlisted = true;
        App.showToast('Saved to your wishlist!', 'success');
      }
      this.updateWishlistBtn();
    } catch (e) {
      App.showToast('Could not update wishlist', 'error');
    }
  },

  setupModals() {
    const modal = document.getElementById('negotiation-modal');
    const closeBtn = document.getElementById('close-negotiation-modal');
    if (closeBtn && modal) {
      closeBtn.addEventListener('click', () => modal.classList.remove('open'));
    }
  },

  openNegotiationModal() {
    if (!App.currentUser) {
      App.showToast('Please sign in to send inquiries or negotiate prices.', 'info');
      setTimeout(() => window.location.href = '/login.html', 800);
      return;
    }

    const modal = document.getElementById('negotiation-modal');
    const modalArtTitle = document.getElementById('modal-artwork-title');
    const modalArtPrice = document.getElementById('modal-artwork-price');
    const offerInput = document.getElementById('offer-amount-input');

    if (modal) {
      if (modalArtTitle) modalArtTitle.textContent = this.artwork.title;
      if (modalArtPrice) modalArtPrice.textContent = App.formatCurrency(this.artwork.finalPrice);
      if (offerInput) offerInput.placeholder = `e.g. ${Math.round(this.artwork.finalPrice * 0.85)}`;
      modal.classList.add('open');
    }
  },

  async submitOffer(e) {
    e.preventDefault();
    const btn = document.getElementById('submit-offer-btn');
    const offerAmount = parseFloat(document.getElementById('offer-amount-input').value);
    const messageText = document.getElementById('offer-message-input').value.trim();

    if (!offerAmount || offerAmount <= 0) {
      App.showToast('Please enter a valid offer amount.', 'error');
      return;
    }

    btn.disabled = true;
    btn.textContent = 'Submitting Offer...';

    try {
      // 1. Start or find conversation
      const convRes = await fetch('/api/messages/conversations', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          artworkId: this.artwork.id,
          recipientId: this.artwork.currentOwner.id,
          message: messageText || `Hello, I would like to make an offer of $${offerAmount} on "${this.artwork.title}".`
        })
      });
      const convData = await convRes.json();

      if (!convData.success) {
        throw new Error(convData.message);
      }

      const conversationId = convData.data.id;

      // 2. Submit formal offer
      const offerRes = await fetch('/api/messages/offer', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          conversationId: conversationId,
          artworkId: this.artwork.id,
          offerAmount: offerAmount,
          note: messageText
        })
      });
      const offerData = await offerRes.json();

      if (offerData.success) {
        App.showToast('Offer submitted to artist! Redirecting to messages...', 'success');
        document.getElementById('negotiation-modal').classList.remove('open');
        setTimeout(() => {
          window.location.href = `/messages.html?conversationId=${conversationId}`;
        }, 800);
      } else {
        App.showToast(offerData.message || 'Failed to submit offer.', 'error');
        btn.disabled = false;
        btn.textContent = 'Send Official Offer';
      }
    } catch (err) {
      App.showToast(err.message || 'Error submitting offer.', 'error');
      btn.disabled = false;
      btn.textContent = 'Send Official Offer';
    }
  }
};
