/**
 * Gallery Discovery Module
 */

const Gallery = {
  currentPage: 0,
  pageSize: 12,
  totalPages: 1,
  totalElements: 0,
  categories: [],
  wishlistSet: new Set(),

  async init() {
    await this.loadCategories();
    await this.loadWishlist();
    this.setupFilters();
    await this.fetchArtworks();
  },

  async loadCategories() {
    try {
      const res = await fetch('/api/categories');
      const data = await res.json();
      if (data.success) {
        this.categories = data.data;
        const select = document.getElementById('category-filter');
        if (select) {
          select.innerHTML = '<option value="">All Categories</option>' +
            this.categories.map(c => `<option value="${c.id}">${c.name}</option>`).join('');
        }
      }
    } catch (e) {}
  },

  async loadWishlist() {
    if (!App.currentUser) return;
    try {
      const res = await fetch('/api/wishlist');
      const data = await res.json();
      if (data.success && data.data) {
        this.wishlistSet = new Set(data.data.map(w => w.artwork.id));
      }
    } catch (e) {}
  },

  setupFilters() {
    const searchInput = document.getElementById('search-input');
    const categorySelect = document.getElementById('category-filter');
    const sortSelect = document.getElementById('sort-by');
    const minPriceInput = document.getElementById('min-price');
    const maxPriceInput = document.getElementById('max-price');
    const discountCheck = document.getElementById('discount-only');
    const resetBtn = document.getElementById('reset-filters-btn');

    let debounceTimer;
    if (searchInput) {
      searchInput.addEventListener('input', () => {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(() => {
          this.currentPage = 0;
          this.fetchArtworks();
        }, 300);
      });
    }

    if (categorySelect) {
      categorySelect.addEventListener('change', () => {
        this.currentPage = 0;
        this.fetchArtworks();
      });
    }

    if (sortSelect) {
      sortSelect.addEventListener('change', () => {
        this.currentPage = 0;
        this.fetchArtworks();
      });
    }

    if (minPriceInput) {
      minPriceInput.addEventListener('change', () => {
        this.currentPage = 0;
        this.fetchArtworks();
      });
    }

    if (maxPriceInput) {
      maxPriceInput.addEventListener('change', () => {
        this.currentPage = 0;
        this.fetchArtworks();
      });
    }

    if (discountCheck) {
      discountCheck.addEventListener('change', () => {
        this.currentPage = 0;
        this.fetchArtworks();
      });
    }

    if (resetBtn) {
      resetBtn.addEventListener('click', () => {
        if (searchInput) searchInput.value = '';
        if (categorySelect) categorySelect.value = '';
        if (sortSelect) sortSelect.value = 'newest';
        if (minPriceInput) minPriceInput.value = '';
        if (maxPriceInput) maxPriceInput.value = '';
        if (discountCheck) discountCheck.checked = false;
        this.currentPage = 0;
        this.fetchArtworks();
      });
    }
  },

  async fetchArtworks() {
    const grid = document.getElementById('artwork-grid');
    const countEl = document.getElementById('results-count');
    if (!grid) return;

    grid.innerHTML = '<div style="grid-column: 1/-1; text-align: center; padding: 40px; color: var(--text-muted);">Loading curated gallery artworks...</div>';

    const searchInput = document.getElementById('search-input');
    const categorySelect = document.getElementById('category-filter');
    const sortSelect = document.getElementById('sort-by');
    const minPriceInput = document.getElementById('min-price');
    const maxPriceInput = document.getElementById('max-price');
    const discountCheck = document.getElementById('discount-only');

    const params = new URLSearchParams();
    params.set('page', this.currentPage);
    params.set('size', this.pageSize);

    if (searchInput && searchInput.value.trim()) params.set('query', searchInput.value.trim());
    if (categorySelect && categorySelect.value) params.set('categoryId', categorySelect.value);
    if (sortSelect && sortSelect.value) params.set('sortBy', sortSelect.value);
    if (minPriceInput && minPriceInput.value) params.set('minPrice', minPriceInput.value);
    if (maxPriceInput && maxPriceInput.value) params.set('maxPrice', maxPriceInput.value);
    if (discountCheck && discountCheck.checked) params.set('discountedOnly', 'true');

    try {
      const res = await fetch(`/api/artworks?${params.toString()}`);
      const data = await res.json();

      if (data.success && data.data) {
        const pageData = data.data;
        this.totalPages = pageData.totalPages;
        this.totalElements = pageData.totalElements;

        if (countEl) {
          countEl.textContent = `Showing ${pageData.content.length} of ${pageData.totalElements} artworks`;
        }

        if (pageData.content.length === 0) {
          grid.innerHTML = `
            <div style="grid-column: 1/-1; text-align: center; padding: 60px 20px; background-color: var(--bg-secondary); border: 1px solid var(--border-subtle); border-radius: var(--radius-sm);">
              <h3 style="margin-bottom: 8px;">No artworks match your criteria</h3>
              <p style="color: var(--text-muted); margin-bottom: 16px;">Try adjusting your filters, price range, or search terms.</p>
              <button onclick="document.getElementById('reset-filters-btn').click()" class="btn btn-sm btn-outline">Clear Filters</button>
            </div>
          `;
          this.renderPagination();
          return;
        }

        grid.innerHTML = pageData.content.map(art => this.renderArtworkCard(art)).join('');
        this.renderPagination();
      }
    } catch (err) {
      grid.innerHTML = '<div style="grid-column: 1/-1; text-align: center; color: #DC2626; padding: 40px;">Failed to load artworks. Please check your connection.</div>';
    }
  },

  renderArtworkCard(art) {
    const isWishlisted = this.wishlistSet.has(art.id);
    const hasDiscount = art.discountPercent && parseFloat(art.discountPercent) > 0;

    let statusBadge = '';
    if (art.status === 'AUCTION_LISTED') {
      statusBadge = '<span class="badge badge-auction">On Auction</span>';
    } else if (art.status === 'SOLD') {
      statusBadge = '<span class="badge badge-sold">Acquired / Sold</span>';
    } else if (hasDiscount) {
      statusBadge = `<span class="badge badge-discount">-${Math.round(art.discountPercent)}%</span>`;
    }

    return `
      <div class="artwork-card" id="artwork-${art.id}">
        <div class="artwork-card-img-wrapper">
          <a href="/artwork.html?id=${art.id}">
            <img src="${art.thumbnailUrl || art.imageUrl}" alt="${art.title}" class="artwork-card-img" loading="lazy">
          </a>
          <button class="artwork-card-wishlist-btn ${isWishlisted ? 'active' : ''}" 
                  onclick="Gallery.toggleWishlist(${art.id}, this)" 
                  title="${isWishlisted ? 'Remove from wishlist' : 'Save to wishlist'}">
            ♥
          </button>
        </div>
        <div class="artwork-card-body">
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:4px;">
            <span class="artwork-card-category">${art.category ? art.category.name : 'Fine Art'}</span>
            ${statusBadge}
          </div>
          <h3 class="artwork-card-title">
            <a href="/artwork.html?id=${art.id}">${art.title}</a>
          </h3>
          <div class="artwork-card-artist">
            <a href="/artist.html?id=${art.artist.id}" style="color: var(--text-secondary);">${art.artist.fullName}</a>
          </div>
          <div class="artwork-card-footer">
            <div class="artwork-price-box">
              ${hasDiscount ? `<span class="price-original-striked">${App.formatCurrency(art.originalPrice)}</span>` : ''}
              <span class="price-final">${App.formatCurrency(art.finalPrice)}</span>
            </div>
            <a href="/artwork.html?id=${art.id}" class="btn btn-sm btn-outline-green">View Details</a>
          </div>
        </div>
      </div>
    `;
  },

  async toggleWishlist(artworkId, btn) {
    if (!App.currentUser) {
      App.showToast('Please sign in to save artworks to your wishlist.', 'info');
      setTimeout(() => window.location.href = '/login.html', 800);
      return;
    }

    const isSaved = this.wishlistSet.has(artworkId);
    try {
      if (isSaved) {
        await fetch(`/api/wishlist/${artworkId}`, { method: 'DELETE' });
        this.wishlistSet.delete(artworkId);
        btn.classList.remove('active');
        btn.title = 'Save to wishlist';
        App.showToast('Removed from wishlist', 'info');
      } else {
        await fetch(`/api/wishlist/${artworkId}`, { method: 'POST' });
        this.wishlistSet.add(artworkId);
        btn.classList.add('active');
        btn.title = 'Remove from wishlist';
        App.showToast('Saved to your wishlist!', 'success');
      }
    } catch (e) {
      App.showToast('Could not update wishlist', 'error');
    }
  },

  renderPagination() {
    const container = document.getElementById('pagination-container');
    if (!container) return;

    if (this.totalPages <= 1) {
      container.innerHTML = '';
      return;
    }

    let buttons = '';
    buttons += `
      <button class="btn btn-sm btn-outline" ${this.currentPage === 0 ? 'disabled' : ''} onclick="Gallery.goToPage(${this.currentPage - 1})">
        &larr; Prev
      </button>
    `;

    for (let i = 0; i < this.totalPages; i++) {
      buttons += `
        <button class="btn btn-sm ${i === this.currentPage ? 'btn-primary' : 'btn-outline'}" onclick="Gallery.goToPage(${i})">
          ${i + 1}
        </button>
      `;
    }

    buttons += `
      <button class="btn btn-sm btn-outline" ${this.currentPage === this.totalPages - 1 ? 'disabled' : ''} onclick="Gallery.goToPage(${this.currentPage + 1})">
        Next &rarr;
      </button>
    `;

    container.innerHTML = `<div style="display:flex; justify-content:center; gap:6px; margin-top:32px;">${buttons}</div>`;
  },

  goToPage(page) {
    if (page < 0 || page >= this.totalPages) return;
    this.currentPage = page;
    this.fetchArtworks();
    window.scrollTo({ top: 200, behavior: 'smooth' });
  }
};
