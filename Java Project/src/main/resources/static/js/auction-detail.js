/**
 * Live Auction Room Module
 */

const AuctionDetail = {
  auction: null,
  bids: [],
  intervalId: null,

  async init() {
    const params = new URLSearchParams(window.location.search);
    const auctionId = params.get('id');
    if (!auctionId) {
      window.location.href = '/auctions.html';
      return;
    }

    await this.fetchAuction(auctionId);
    await this.fetchBids(auctionId);
    this.setupBidForm();
    this.startLiveTimer();
  },

  async fetchAuction(id) {
    try {
      const res = await fetch(`/api/auctions/${id}`);
      const data = await res.json();
      if (data.success && data.data) {
        this.auction = data.data;
        this.renderAuction();
      }
    } catch (e) {}
  },

  async fetchBids(id) {
    try {
      const res = await fetch(`/api/auctions/${id}/bids`);
      const data = await res.json();
      if (data.success && data.data) {
        this.bids = data.data;
        this.renderBidsTable();
      }
    } catch (e) {}
  },

  renderAuction() {
    const auc = this.auction;
    const art = auc.artwork;
    document.title = `${auc.title} | Live Auction`;

    const imgEl = document.getElementById('auction-artwork-img');
    if (imgEl) imgEl.src = art.imageUrl;

    const titleEl = document.getElementById('auction-title');
    if (titleEl) titleEl.textContent = auc.title;

    const artistEl = document.getElementById('auction-artist');
    if (artistEl) {
      artistEl.innerHTML = `Artwork by <strong>${art.artist.fullName}</strong> &bull; Seller: <strong>${auc.seller.fullName}</strong>`;
    }

    const descEl = document.getElementById('auction-desc');
    if (descEl) descEl.textContent = auc.description || art.description || '';

    const startPriceEl = document.getElementById('auction-start-price');
    if (startPriceEl) startPriceEl.textContent = App.formatCurrency(auc.startingPrice);

    const minIncrEl = document.getElementById('auction-min-incr');
    if (minIncrEl) minIncrEl.textContent = App.formatCurrency(auc.minBidIncrement);

    const currentBidEl = document.getElementById('auction-current-bid');
    const currentPrice = auc.currentHighestBid || auc.startingPrice;
    if (currentBidEl) currentBidEl.textContent = App.formatCurrency(currentPrice);

    const bidderEl = document.getElementById('auction-highest-bidder');
    if (bidderEl) {
      if (auc.highestBidder) {
        bidderEl.textContent = `Leading Bidder: ${auc.highestBidder.fullName}`;
      } else {
        bidderEl.textContent = 'No bids placed yet. Be the first to bid!';
      }
    }

    // Reserve Price Status
    const reserveStatusEl = document.getElementById('auction-reserve-status');
    if (reserveStatusEl) {
      if (!auc.reservePrice) {
        reserveStatusEl.innerHTML = '<span style="color:var(--text-muted);">No Reserve</span>';
      } else if (auc.currentHighestBid && auc.currentHighestBid >= auc.reservePrice) {
        reserveStatusEl.innerHTML = '<span style="color:var(--color-green-primary); font-weight:600;">Reserve Met</span>';
      } else {
        reserveStatusEl.innerHTML = '<span style="color:#D97706; font-weight:500;">Reserve Not Yet Met</span>';
      }
    }

    // Next Min Bid calculation
    let nextMin;
    if (!auc.currentHighestBid) {
      nextMin = auc.startingPrice;
    } else {
      nextMin = parseFloat(auc.currentHighestBid) + parseFloat(auc.minBidIncrement);
    }

    const nextMinEl = document.getElementById('auction-next-min-bid');
    if (nextMinEl) nextMinEl.textContent = App.formatCurrency(nextMin);

    const bidInput = document.getElementById('bid-amount-input');
    if (bidInput && !bidInput.value) {
      bidInput.value = nextMin;
      bidInput.min = nextMin;
      bidInput.step = auc.minBidIncrement;
    }

    // Quick Increment Buttons
    const quickButtons = document.getElementById('quick-bid-buttons');
    if (quickButtons) {
      quickButtons.innerHTML = `
        <button type="button" class="btn btn-sm btn-outline" onclick="AuctionDetail.setBidAmount(${nextMin})">Min (${App.formatCurrency(nextMin)})</button>
        <button type="button" class="btn btn-sm btn-outline" onclick="AuctionDetail.setBidAmount(${nextMin + 50})">+ $50</button>
        <button type="button" class="btn btn-sm btn-outline" onclick="AuctionDetail.setBidAmount(${nextMin + 100})">+ $100</button>
        <button type="button" class="btn btn-sm btn-outline" onclick="AuctionDetail.setBidAmount(${nextMin + 250})">+ $250</button>
      `;
    }

    // Status Banner / Outcome
    const statusBox = document.getElementById('auction-status-banner');
    if (statusBox) {
      if (auc.status === 'ENDED_WON') {
        statusBox.innerHTML = `
          <div style="background-color:var(--color-green-light); border:1px solid var(--color-green-border); padding:16px; border-radius:var(--radius-sm); text-align:center;">
            <h4 style="color:var(--color-green-primary); margin-bottom:4px;">Auction Successfully Concluded</h4>
            <p style="margin:0; font-size:0.875rem;">Winning Bid: ${App.formatCurrency(auc.currentHighestBid)} by ${auc.highestBidder ? auc.highestBidder.fullName : 'Winner'}</p>
          </div>
        `;
        document.getElementById('bid-form-container').style.display = 'none';
      } else if (auc.status === 'ENDED_RESERVE_NOT_MET') {
        statusBox.innerHTML = `
          <div style="background-color:#FEF3C7; border:1px solid #FCD34D; padding:16px; border-radius:var(--radius-sm); text-align:center;">
            <h4 style="color:#92400E; margin-bottom:4px;">Auction Closed &bull; Reserve Price Not Met</h4>
            <p style="margin:0; font-size:0.875rem;">Highest bid was ${App.formatCurrency(auc.currentHighestBid)}. Artwork returned to gallery inventory.</p>
          </div>
        `;
        document.getElementById('bid-form-container').style.display = 'none';
      } else if (auc.status === 'ENDED_NO_BIDS') {
        statusBox.innerHTML = `
          <div style="background-color:var(--bg-secondary); border:1px solid var(--border-subtle); padding:16px; border-radius:var(--radius-sm); text-align:center;">
            <h4 style="margin-bottom:4px;">Auction Closed &bull; No Bids Received</h4>
            <p style="margin:0; font-size:0.875rem;">Artwork has been returned to gallery inventory.</p>
          </div>
        `;
        document.getElementById('bid-form-container').style.display = 'none';
      }
    }
  },

  renderBidsTable() {
    const tbody = document.getElementById('bids-table-body');
    const countEl = document.getElementById('bid-count-display');
    if (!tbody) return;

    if (countEl) countEl.textContent = `${this.bids.length} Bids`;

    if (this.bids.length === 0) {
      tbody.innerHTML = '<tr><td colspan="4" style="text-align:center; color:var(--text-muted); padding:24px;">No bids recorded yet. Be the first to place a bid!</td></tr>';
      return;
    }

    tbody.innerHTML = this.bids.map((b, idx) => `
      <tr style="${b.winning ? 'background-color: var(--color-green-light); font-weight:600;' : ''}">
        <td>
          ${b.winning ? '<span class="badge badge-approved" style="margin-right:6px;">Leading</span>' : `#${this.bids.length - idx}`}
        </td>
        <td>${b.bidder.fullName}</td>
        <td style="font-weight:700; color:var(--text-primary);">${App.formatCurrency(b.amount)}</td>
        <td style="color:var(--text-muted);">${App.formatDateTime(b.bidTime)}</td>
      </tr>
    `).join('');
  },

  setBidAmount(amount) {
    const input = document.getElementById('bid-amount-input');
    if (input) input.value = amount;
  },

  setupBidForm() {
    const form = document.getElementById('place-bid-form');
    if (!form) return;

    form.addEventListener('submit', async (e) => {
      e.preventDefault();

      if (!App.currentUser) {
        App.showToast('Please sign in to place a bid.', 'info');
        setTimeout(() => window.location.href = '/login.html', 800);
        return;
      }

      if (App.currentUser.id === this.auction.seller.id) {
        App.showToast('You cannot bid on your own auction.', 'error');
        return;
      }

      const btn = document.getElementById('place-bid-btn');
      const amount = parseFloat(document.getElementById('bid-amount-input').value);

      if (!amount || amount <= 0) {
        App.showToast('Please enter a valid bid amount.', 'error');
        return;
      }

      btn.disabled = true;
      btn.textContent = 'Submitting Bid...';

      try {
        const res = await fetch(`/api/auctions/${this.auction.id}/bid`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ amount })
        });
        const data = await res.json();

        if (data.success) {
          App.showToast(`Bid of ${App.formatCurrency(amount)} placed successfully! You are the leading bidder.`, 'success');
          await this.fetchAuction(this.auction.id);
          await this.fetchBids(this.auction.id);
          btn.disabled = false;
          btn.textContent = 'Place Bid';
        } else {
          App.showToast(data.message || 'Bid failed.', 'error');
          btn.disabled = false;
          btn.textContent = 'Place Bid';
        }
      } catch (err) {
        App.showToast('Network error placing bid.', 'error');
        btn.disabled = false;
        btn.textContent = 'Place Bid';
      }
    });
  },

  startLiveTimer() {
    if (this.intervalId) clearInterval(this.intervalId);

    const updateClock = () => {
      if (!this.auction) return;
      const clockEl = document.getElementById('live-auction-clock');
      if (!clockEl) return;

      const time = App.getTimeRemaining(this.auction.endTime);
      if (time.total <= 0) {
        clockEl.textContent = '00:00:00 (ENDED)';
        clockEl.style.color = '#DC2626';
        if (this.auction.status === 'ACTIVE') {
          this.fetchAuction(this.auction.id);
        }
      } else {
        const hours = String(time.hours + time.days * 24).padStart(2, '0');
        const mins = String(time.minutes).padStart(2, '0');
        const secs = String(time.seconds).padStart(2, '0');
        clockEl.textContent = `${hours}:${mins}:${secs}`;
      }
    };

    updateClock();
    this.intervalId = setInterval(updateClock, 1000);
  }
};
