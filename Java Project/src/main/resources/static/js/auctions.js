/**
 * Auctions Listing Module
 */

const Auctions = {
  countdownInterval: null,

  async init() {
    await this.fetchAuctions();
    this.startCountdownTimer();
  },

  async fetchAuctions() {
    const container = document.getElementById('auctions-grid');
    if (!container) return;

    container.innerHTML = '<div style="grid-column: 1/-1; text-align: center; padding: 40px; color: var(--text-muted);">Loading active and scheduled auctions...</div>';

    try {
      const res = await fetch('/api/auctions');
      const data = await res.json();

      if (data.success && data.data) {
        const auctions = data.data;

        if (auctions.length === 0) {
          container.innerHTML = `
            <div style="grid-column: 1/-1; text-align: center; padding: 60px 20px; background-color: var(--bg-secondary); border: 1px solid var(--border-subtle); border-radius: var(--radius-sm);">
              <h3>No active auctions currently scheduled</h3>
              <p style="color: var(--text-muted); margin-top: 8px;">Artists and collectors frequently post new unique pieces. Check back soon.</p>
            </div>
          `;
          return;
        }

        container.innerHTML = auctions.map(auc => this.renderAuctionCard(auc)).join('');
      }
    } catch (e) {
      container.innerHTML = '<div style="grid-column: 1/-1; text-align: center; color: #DC2626; padding: 40px;">Failed to load auctions.</div>';
    }
  },

  renderAuctionCard(auc) {
    const art = auc.artwork;
    const currentPrice = auc.currentHighestBid || auc.startingPrice;

    return `
      <div class="artwork-card" id="auction-${auc.id}">
        <div class="artwork-card-img-wrapper">
          <a href="/auction-detail.html?id=${auc.id}">
            <img src="${art.thumbnailUrl || art.imageUrl}" alt="${auc.title}" class="artwork-card-img">
          </a>
          <span class="badge badge-auction" style="position: absolute; top: 12px; left: 12px;">
            ${auc.status === 'ACTIVE' ? 'LIVE AUCTION' : 'UPCOMING'}
          </span>
        </div>
        <div class="artwork-card-body">
          <div style="font-size: 0.8125rem; color: var(--text-muted); text-transform: uppercase; margin-bottom: 4px;">
            ${auc.bidCount} ${auc.bidCount === 1 ? 'Bid Placed' : 'Bids Placed'}
          </div>
          <h3 class="artwork-card-title">
            <a href="/auction-detail.html?id=${auc.id}">${auc.title}</a>
          </h3>
          <div class="artwork-card-artist">
            By ${art.artist.fullName} &bull; Listed by ${auc.seller.fullName}
          </div>

          <div style="background-color: var(--bg-secondary); border: 1px solid var(--border-subtle); padding: 10px 12px; border-radius: var(--radius-sm); margin: 12px 0;">
            <div style="display: flex; justify-content: space-between; align-items: center; font-size: 0.8125rem;">
              <span style="color: var(--text-muted);">Current Bid</span>
              <span style="color: var(--text-muted);">Time Remaining</span>
            </div>
            <div style="display: flex; justify-content: space-between; align-items: baseline; margin-top: 2px;">
              <span style="font-size: 1.25rem; font-weight: 700; color: var(--color-green-primary);">${App.formatCurrency(currentPrice)}</span>
              <span class="auction-countdown" data-end="${auc.endTime}" style="font-family: var(--font-mono); font-weight: 600; color: var(--text-primary);">
                Calculating...
              </span>
            </div>
          </div>

          <div class="artwork-card-footer">
            <span style="font-size: 0.8125rem; color: var(--text-muted);">Min. Incr: ${App.formatCurrency(auc.minBidIncrement)}</span>
            <a href="/auction-detail.html?id=${auc.id}" class="btn btn-sm btn-primary">Enter Auction Room &rarr;</a>
          </div>
        </div>
      </div>
    `;
  },

  startCountdownTimer() {
    if (this.countdownInterval) clearInterval(this.countdownInterval);

    const updateClocks = () => {
      document.querySelectorAll('.auction-countdown').forEach(el => {
        const end = el.getAttribute('data-end');
        if (!end) return;

        const time = App.getTimeRemaining(end);
        if (time.total <= 0) {
          el.textContent = 'AUCTION CLOSED';
          el.style.color = '#DC2626';
        } else {
          const hours = String(time.hours + time.days * 24).padStart(2, '0');
          const mins = String(time.minutes).padStart(2, '0');
          const secs = String(time.seconds).padStart(2, '0');
          el.textContent = `${hours}h ${mins}m ${secs}s`;
        }
      });
    };

    updateClocks();
    this.countdownInterval = setInterval(updateClocks, 1000);
  }
};
