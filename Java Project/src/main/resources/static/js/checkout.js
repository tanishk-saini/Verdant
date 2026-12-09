/**
 * Checkout & Simulated Payment Processing Module
 */

const Checkout = {
  artwork: null,
  offer: null,
  isNegotiated: false,

  async init() {
    await App.checkAuth();
    if (!App.currentUser) {
      App.showToast('Please sign in to proceed to checkout.', 'info');
      setTimeout(() => {
        window.location.href = `/login.html?redirect=${encodeURIComponent(window.location.href)}`;
      }, 500);
      return;
    }

    const params = new URLSearchParams(window.location.search);
    const artworkId = params.get('artworkId');
    const offerId = params.get('offerId');

    if (offerId) {
      this.isNegotiated = true;
      await this.loadNegotiatedOffer(offerId);
    } else if (artworkId) {
      await this.loadArtwork(artworkId);
    } else {
      window.location.href = '/gallery.html';
      return;
    }

    this.prefillUserInfo();
    this.setupForm();
  },

  async loadArtwork(id) {
    try {
      const res = await fetch(`/api/artworks/${id}`);
      const data = await res.json();
      if (data.success && data.data) {
        this.artwork = data.data;
        this.renderOrderSummary();
      } else {
        App.showToast('Artwork not found', 'error');
        setTimeout(() => window.location.href = '/gallery.html', 1000);
      }
    } catch (e) { }
  },

  async loadNegotiatedOffer(offerId) {
    // In our system, the offer contains artwork details
    // We can fetch user conversations to find the offer or load from messages
    try {
      const convRes = await fetch('/api/messages/conversations');
      const convData = await convRes.json();
      if (convData.success && convData.data) {
        for (const c of convData.data) {
          const msgRes = await fetch(`/api/messages/conversations/${c.id}/messages`);
          const msgData = await msgRes.json();
          if (msgData.success && msgData.data) {
            const found = msgData.data.find(m => m.offer && m.offer.id == offerId);
            if (found && found.offer) {
              this.offer = found.offer;
              this.artwork = found.offer.artwork;
              this.renderOrderSummary();
              return;
            }
          }
        }
      }
      App.showToast('Could not load negotiated offer details', 'error');
    } catch (e) { }
  },

  prefillUserInfo() {
    if (App.currentUser) {
      const nameInput = document.getElementById('billing-name');
      const emailInput = document.getElementById('billing-email');
      if (nameInput) nameInput.value = App.currentUser.fullName || '';
      if (emailInput) emailInput.value = App.currentUser.email || '';
    }
  },

  renderOrderSummary() {
    const art = this.artwork;
    const summaryContainer = document.getElementById('checkout-summary-box');
    if (!summaryContainer) return;

    let priceToPay;
    let discountNotice = '';

    if (this.isNegotiated && this.offer) {
      priceToPay = this.offer.offerAmount;
      discountNotice = `<span class="badge badge-approved" style="margin-left:8px;">Accepted Offer: ${App.formatCurrency(this.offer.offerAmount)}</span>`;
    } else {
      priceToPay = art.finalPrice;
      if (art.discountPercent > 0) {
        discountNotice = `<span class="badge badge-discount" style="margin-left:8px;">-${Math.round(art.discountPercent)}% Promo</span>`;
      }
    }

    summaryContainer.innerHTML = `
      <div style="display: flex; gap: 16px; margin-bottom: 16px; align-items: center;">
        <img src="${art.thumbnailUrl || art.imageUrl}" alt="${art.title}" style="width: 80px; height: 80px; object-fit: cover; border: 1px solid var(--border-subtle); border-radius: var(--radius-sm);">
        <div>
          <h4 style="margin-bottom: 2px;">${art.title}</h4>
          <p style="font-size: 0.8125rem; color: var(--text-muted); margin: 0;">By ${art.artist.fullName}</p>
          <p style="font-size: 0.8125rem; color: var(--text-secondary); margin: 0;">${art.medium || 'Fine Art'}</p>
        </div>
      </div>

      <div style="border-top: 1px solid var(--border-subtle); padding-top: 12px; margin-top: 12px; display: flex; flex-direction: column; gap: 8px; font-size: 0.875rem;">
        <div style="display: flex; justify-content: space-between;">
          <span style="color: var(--text-secondary);">Listing Price</span>
          <span>${App.formatCurrency(art.originalPrice)}</span>
        </div>
        ${this.isNegotiated ? `
          <div style="display: flex; justify-content: space-between; color: var(--color-green-primary);">
            <span>Negotiated Discount</span>
            <span>- ${App.formatCurrency(art.originalPrice - this.offer.offerAmount)}</span>
          </div>
        ` : (art.discountPercent > 0 ? `
          <div style="display: flex; justify-content: space-between; color: var(--color-green-primary);">
            <span>Platform Discount</span>
            <span>- ${App.formatCurrency(art.originalPrice - art.finalPrice)}</span>
          </div>
        ` : '')}
        <div style="display: flex; justify-content: space-between;">
          <span style="color: var(--text-secondary);">Secure Archival Packaging & Handling</span>
          <span style="color: var(--color-green-primary); font-weight: 500;">Complimentary</span>
        </div>
        <div style="border-top: 1px solid var(--border-medium); padding-top: 12px; margin-top: 4px; display: flex; justify-content: space-between; align-items: baseline;">
          <span style="font-weight: 600; font-size: 1rem;">Total Acquisition Amount</span>
          <span style="font-size: 1.5rem; font-weight: 700; color: var(--text-primary);">${App.formatCurrency(priceToPay)}</span>
        </div>
      </div>
    `;

    const payBtn = document.getElementById('pay-submit-btn');
    if (payBtn) {
      payBtn.textContent = `Complete Acquisition • ${App.formatCurrency(priceToPay)}`;
    }
  },

  setupForm() {
    const form = document.getElementById('checkout-form');
    if (!form) return;

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      const btn = document.getElementById('pay-submit-btn');
      const billingName = document.getElementById('billing-name').value.trim();
      const billingEmail = document.getElementById('billing-email').value.trim();
      const cardNumber = document.getElementById('card-number').value.trim();

      if (!billingName || !billingEmail) {
        App.showToast('Please fill in required billing details.', 'error');
        return;
      }

      btn.disabled = true;
      btn.textContent = 'Processing Simulated Payment...';

      const last4 = cardNumber.length >= 4 ? cardNumber.slice(-4) : '4242';

      try {
        let endpoint = '/api/purchases/direct';
        let payload = {
          artworkId: this.artwork.id,
          billingName,
          billingEmail,
          paymentMethod: 'SIMULATED_CARD',
          cardNumberLast4: last4
        };

        if (this.isNegotiated && this.offer) {
          endpoint = '/api/purchases/negotiated';
          payload = {
            offerId: this.offer.id,
            billingName,
            billingEmail,
            paymentMethod: 'SIMULATED_CARD',
            cardNumberLast4: last4
          };
        }

        const res = await fetch(endpoint, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(payload)
        });
        const data = await res.json();

        if (data.success && data.data) {
          App.showToast('Acquisition completed successfully!', 'success');
          this.renderReceipt(data.data);
        } else {
          App.showToast(data.message || 'Payment processing failed.', 'error');
          btn.disabled = false;
          btn.textContent = 'Complete Acquisition';
        }
      } catch (err) {
        App.showToast('Network error processing checkout.', 'error');
        btn.disabled = false;
        btn.textContent = 'Complete Acquisition';
      }
    });
  },

  renderReceipt(purchase) {
    const checkoutContainer = document.getElementById('checkout-content');
    if (!checkoutContainer) return;

    checkoutContainer.innerHTML = `
      <div style="background-color: var(--bg-primary); border: 1px solid var(--border-medium); border-radius: var(--radius-sm); padding: 32px; max-width: 680px; margin: 0 auto;">
        <div style="text-align: center; border-bottom: 1px solid var(--border-subtle); padding-bottom: 24px; margin-bottom: 24px;">
          <div class="brand-badge" style="width: 16px; height: 16px; margin: 0 auto 12px;"></div>
          <h2 style="font-size: 1.5rem; margin-bottom: 4px;">Acquisition & Provenance Receipt</h2>
          <p style="font-size: 0.875rem; color: var(--text-muted); margin: 0;">Official Proof of Ownership Transfer &bull; Verdant Art Platform</p>
        </div>

        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 16px; font-size: 0.875rem; margin-bottom: 24px;">
          <div>
            <span style="color: var(--text-muted); display: block; font-size: 0.75rem; text-transform: uppercase;">Order Number</span>
            <strong style="font-family: var(--font-mono);">${purchase.orderNumber}</strong>
          </div>
          <div>
            <span style="color: var(--text-muted); display: block; font-size: 0.75rem; text-transform: uppercase;">Date & Time</span>
            <span>${App.formatDateTime(purchase.purchaseDate)}</span>
          </div>
          <div>
            <span style="color: var(--text-muted); display: block; font-size: 0.75rem; text-transform: uppercase;">New Owner (Buyer)</span>
            <span>${purchase.billingName} (${purchase.billingEmail})</span>
          </div>
          <div>
            <span style="color: var(--text-muted); display: block; font-size: 0.75rem; text-transform: uppercase;">Acquired From (Seller)</span>
            <span>${purchase.seller.fullName}</span>
          </div>
        </div>

        <div style="background-color: var(--bg-secondary); border: 1px solid var(--border-subtle); border-radius: var(--radius-sm); padding: 16px; margin-bottom: 24px;">
          <div style="display: flex; gap: 16px; align-items: center;">
            <img src="${purchase.artwork.thumbnailUrl || purchase.artwork.imageUrl}" alt="${purchase.artwork.title}" style="width: 70px; height: 70px; object-fit: cover; border: 1px solid var(--border-subtle);">
            <div>
              <h4 style="margin: 0 0 2px;">${purchase.artwork.title}</h4>
              <p style="margin: 0; font-size: 0.8125rem; color: var(--text-secondary);">Artist: ${purchase.artwork.artist.fullName}</p>
              <p style="margin: 0; font-size: 0.8125rem; color: var(--text-muted);">${purchase.artwork.medium || 'Original Artwork'}</p>
            </div>
          </div>
        </div>

        <div style="border-top: 1px solid var(--border-subtle); padding-top: 16px; margin-bottom: 24px; font-size: 0.875rem;">
          <div style="display: flex; justify-content: space-between; margin-bottom: 8px;">
            <span>Acquisition Amount Settled</span>
            <strong>${App.formatCurrency(purchase.pricePaid)}</strong>
          </div>
          <div style="display: flex; justify-content: space-between; margin-bottom: 8px;">
            <span style="color: var(--text-muted);">Payment Method</span>
            <span style="color: var(--text-muted);">Demo Simulated Gateway (${purchase.paymentReference || 'TX-SUCCESS'})</span>
          </div>
          <div style="display: flex; justify-content: space-between; margin-bottom: 8px;">
            <span style="color: var(--text-muted);">Payment Status</span>
            <span class="badge badge-approved">Settled &bull; Verified</span>
          </div>
        </div>

        <div style="display: flex; gap: 12px; justify-content: center; flex-wrap: wrap;">
          <a href="/certificate/${purchase.orderNumber}" target="_blank" class="btn btn-primary">Official Provenance Certificate</a>
          <a href="/collector-dashboard.html" class="btn btn-outline">Go to My Collection</a>
          <button onclick="window.print()" class="btn btn-outline">Print Receipt</button>
          <a href="/gallery.html" class="btn btn-outline">Browse Gallery</a>
        </div>
      </div>
    `;
  }
};
