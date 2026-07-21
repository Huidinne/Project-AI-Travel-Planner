/**
 * Destination Card & Favorite Button Reusable Component Builders
 */
class DestinationCardBuilder {
  /**
   * Renders HTML string for a DestinationSummaryResponse or TourPackage DTO.
   * @param {Object} item 
   * @returns {string} HTML markup
   */
  static render(item) {
    if (!item) return '';

    const id = item.id;
    const title = item.title || item.name || 'Điểm đến hấp dẫn';
    const location = item.cityName ? `${item.cityName}, ${item.countryName || ''}` : (item.location || 'Việt Nam');
    
    // Check averagePrice (Java DTO field), price, or discountPrice
    const rawPrice = item.averagePrice ?? item.price ?? item.discountPrice;
    
    // Exchange rate logic: if database price is in USD (e.g. 85.00, 120.00), multiply by 25,000 to display VND correctly
    const priceInVnd = (rawPrice !== null && rawPrice !== undefined && Number(rawPrice) > 0)
      ? (Number(rawPrice) < 10000 ? Number(rawPrice) * 25000 : Number(rawPrice))
      : 0;

    const price = priceInVnd > 0 ? priceInVnd.toLocaleString('vi-VN') : 'Liên hệ';

    const rating = item.rating || item.averageRating || 4.8;
    const reviewCount = item.reviewCount || item.reviewsCount || 1;
    
    // Curated primary image resolution with high quality fallbacks
    let imageUrl = item.primaryImageUrl || item.thumbnailUrl || item.imageUrl || (item.images && item.images[0]?.imageUrl);
    if (!imageUrl || imageUrl.startsWith('/images/')) {
      // If the image is a relative path (e.g., /images/halong.jpg) but the directory is missing, resolve to premium unsplash
      const query = title.toLowerCase();
      if (query.includes('hạ long') || query.includes('halong')) {
        imageUrl = 'https://images.unsplash.com/photo-1524492412937-b28074a5d7da?auto=format&fit=crop&w=600&q=80';
      } else if (query.includes('bà nà') || query.includes('bana')) {
        imageUrl = 'https://images.unsplash.com/photo-1555939594-58d7cb561ad1?auto=format&fit=crop&w=600&q=80';
      } else if (query.includes('eiffel') || query.includes('paris')) {
        imageUrl = 'https://images.unsplash.com/photo-1502602898655-46b0994133b8?auto=format&fit=crop&w=600&q=80';
      } else {
        imageUrl = 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=600&q=80';
      }
    }

    const badge = item.badge || item.categoryName || 'Hot Tour';
    
    // Check in-memory favorite set for persistent toggle status after reload
    const isFavorite = FavoriteButtonManager.isFavorited(id) || item.isFavorite || false;

    return `
      <div class="col-12 col-md-6 col-lg-4">
        <div class="travel-card h-100 d-flex flex-column">
          <div class="card-image-wrapper">
            <img src="${imageUrl}" alt="${title}" loading="lazy" onerror="this.onerror=null;this.src='https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=600&q=80';">
            <span class="badge-tag">${badge}</span>
            <button type="button" 
                    class="btn-favorite-heart ${isFavorite ? 'is-favorite' : ''}" 
                    data-destination-id="${id}"
                    aria-label="Thêm vào yêu thích">
              <i class="bi ${isFavorite ? 'bi-heart-fill text-danger' : 'bi-heart'} fs-5"></i>
            </button>
          </div>
          <div class="card-body-content d-flex flex-column flex-grow-1">
            <div class="d-flex align-items-center justify-content-between mb-2">
              <span class="text-muted small"><i class="bi bi-geo-alt-fill text-danger me-1"></i>${location}</span>
              <span class="rating-badge"><i class="bi bi-star-fill text-warning me-1"></i>${rating} <span class="text-muted fw-normal">(${reviewCount})</span></span>
            </div>
            <h3 class="h5 mb-2 fw-bold text-dark text-truncate">${title}</h3>
            <div class="mt-auto pt-3 border-top d-flex align-items-center justify-content-between">
              <div>
                <span class="text-muted small d-block">Giá chỉ từ</span>
                <span class="price-text">${price} <small class="fs-6 fw-normal text-muted">VNĐ</small></span>
              </div>
              <a href="/details?id=${id}" class="btn btn-outline-primary rounded-pill btn-sm px-3 fw-semibold">Xem chi tiết</a>
            </div>
          </div>
        </div>
      </div>
    `;
  }
}

class FavoriteButtonManager {
  static cachedFavorites = new Set();
  static isFetched = false;

  static async loadUserFavorites() {
    if (FavoriteButtonManager.isFetched) return;
    if (window.AuthManager && !AuthManager.isLoggedIn()) {
      FavoriteButtonManager.isFetched = true;
      return;
    }
    try {
      const res = await FetchClient.get('/api/v1/favorites?page=0&size=1000', { suppressToast: true });
      const items = res?.content || (Array.isArray(res) ? res : []);
      items.forEach(item => {
        if (item.id) {
          FavoriteButtonManager.cachedFavorites.add(Number(item.id));
        }
      });
      FavoriteButtonManager.isFetched = true;
    } catch (e) {
      console.warn('Failed to load user favorites:', e);
    }
  }

  static isFavorited(destinationId) {
    if (!destinationId) return false;
    return FavoriteButtonManager.cachedFavorites.has(Number(destinationId));
  }

  static bindEvents(container = document) {
    if (!container) return;
    const buttons = container.querySelectorAll('.btn-favorite-heart');
    buttons.forEach(btn => {
      btn.onclick = async (e) => {
        e.preventDefault();
        e.stopPropagation();

        if (window.AuthManager && !AuthManager.isLoggedIn()) {
          if (window.ToastManager) ToastManager.show('Vui lòng đăng nhập để lưu điểm đến yêu thích.', 'warning');
          return;
        }

        const destinationId = btn.getAttribute('data-destination-id');
        if (!destinationId) return;

        const idNum = Number(destinationId);
        const isCurrentlyFav = btn.classList.contains('is-favorite') || FavoriteButtonManager.isFavorited(idNum);

        try {
          if (isCurrentlyFav) {
            await FetchClient.request(`/api/v1/favorites/${destinationId}`, { method: 'DELETE' });
            FavoriteButtonManager.cachedFavorites.delete(idNum);
            btn.classList.remove('is-favorite');
            const icon = btn.querySelector('i');
            if (icon) {
              icon.className = 'bi bi-heart fs-5';
              icon.classList.remove('text-danger');
            }
            if (window.ToastManager) ToastManager.show('Đã xóa khỏi danh sách yêu thích.', 'info');
          } else {
            await FetchClient.request(`/api/v1/favorites/${destinationId}`, { method: 'POST' });
            FavoriteButtonManager.cachedFavorites.add(idNum);
            btn.classList.add('is-favorite');
            const icon = btn.querySelector('i');
            if (icon) {
              icon.className = 'bi bi-heart-fill text-danger fs-5';
            }
            if (window.ToastManager) ToastManager.show('Đã thêm vào danh sách yêu thích!', 'success');
          }
        } catch (err) {
          console.error('Favorite operation failed:', err);
        }
      };
    });
  }
}

window.DestinationCardBuilder = DestinationCardBuilder;
window.FavoriteButtonManager = FavoriteButtonManager;
