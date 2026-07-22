/**
 * Dashboard Page Logic Controller
 * Fetches user profile, created trips, saved favorites, and notifications from Backend APIs.
 */
document.addEventListener('DOMContentLoaded', () => {
  DashboardPage.init();
});

class DashboardPage {
  static pendingDeleteTripId = null;

  static async init() {
    const isAuthorized = await AuthManager.ensureLoggedIn();
    if (!isAuthorized) return;

    DashboardPage.renderUserProfile();
    DashboardPage.loadTrips();
    DashboardPage.loadFavorites();
    DashboardPage.loadNotifications();
    DashboardPage.bindModalEvents();
  }

  static renderUserProfile() {
    const user = AuthManager.getUser();
    if (!user) return;

    const nameEl = document.getElementById('dashUserFullName');
    const emailEl = document.getElementById('dashUserEmail');
    const avatarEl = document.getElementById('dashAvatar');

    const displayName = user.fullName || (user.firstName ? `${user.firstName} ${user.lastName}`.trim() : 'Người dùng');

    if (nameEl) nameEl.textContent = displayName;
    if (emailEl) emailEl.innerHTML = `<i class="bi bi-envelope me-1"></i>${user.email || ''}`;
    
    if (avatarEl) {
      const avatarUrl = user.profilePictureUrl || user.avatarUrl;
      if (avatarUrl) {
        avatarEl.innerHTML = `<img src="${avatarUrl}" alt="Avatar" class="w-100 h-100 rounded-circle object-fit-cover">`;
      } else {
        avatarEl.textContent = (displayName || 'U').charAt(0).toUpperCase();
      }
    }
  }

  static async loadTrips() {
    const grid = document.getElementById('dashTripsGrid');
    if (!grid) return;

    try {
      const trips = await FetchClient.get('/api/v1/trips', { suppressToast: true });
      const items = Array.isArray(trips) ? trips : (trips?.content || []);

      if (items.length === 0) {
        grid.innerHTML = `
          <div class="col-12 text-center py-5 text-muted">
            <i class="bi bi-suitcase-lg fs-1 mb-2 d-block"></i>
            <p class="fw-semibold">Bạn chưa có chuyến đi nào.</p>
            <a href="/booking" class="btn btn-primary rounded-pill btn-sm px-4">Lên lịch trình với AI</a>
          </div>
        `;
        return;
      }

      grid.innerHTML = items.map(trip => {
        // Extract real destination from title (e.g. "Chuyến đi Đà Nẵng" -> "Đà Nẵng")
        const destName = trip.title ? trip.title.replace('Chuyến đi ', '') : 'Việt Nam';
        const formattedBudget = trip.totalBudget ? Number(trip.totalBudget).toLocaleString('vi-VN') + ' VNĐ' : 'Chưa định giá';

        return `
          <div class="col-12 col-md-6 col-lg-4" id="trip-card-${trip.id}">
            <div class="card border-0 shadow-sm rounded-4 p-4 h-100 d-flex flex-column">
              <div class="d-flex align-items-center justify-content-between mb-3">
                <span class="badge bg-primary-subtle text-primary rounded-pill px-3 py-1 fw-semibold">${trip.totalDays || 3} Ngày</span>
                <span class="small text-muted">${trip.startDate || 'Sắp khởi hành'}</span>
              </div>
              <h3 class="h5 fw-bold mb-2">${trip.title || 'Chuyến đi'}</h3>
              <p class="text-muted small mb-3"><i class="bi bi-geo-alt me-1 text-danger"></i>${destName}</p>
              <div class="mt-auto pt-3 border-top d-flex justify-content-between align-items-center">
                <span class="fw-bold text-primary">${formattedBudget}</span>
                <div class="d-flex gap-2">
                  <button type="button" class="btn btn-outline-danger rounded-pill btn-sm px-2 btn-delete-trip" data-trip-id="${trip.id}" title="Hủy chuyến đi">
                    <i class="bi bi-trash"></i>
                  </button>
                  <a href="/booking?id=${trip.id}" class="btn btn-outline-primary rounded-pill btn-sm px-3">Chi tiết</a>
                </div>
              </div>
            </div>
          </div>
        `;
      }).join('');

      // Bind delete trip event handlers to show modal
      grid.querySelectorAll('.btn-delete-trip').forEach(btn => {
        btn.onclick = (e) => {
          e.preventDefault();
          const tripId = btn.getAttribute('data-trip-id');
          if (!tripId) return;

          DashboardPage.pendingDeleteTripId = tripId;
          ModalManager.open('confirmDeleteTripModal');
        };
      });

    } catch (e) {
      console.warn('Failed to load trips:', e);
      grid.innerHTML = '<div class="col-12 text-center py-5 text-muted">Không thể tải chuyến đi.</div>';
    }
  }

  static bindModalEvents() {
    const confirmBtn = document.getElementById('btnConfirmDeleteTripAction');
    if (confirmBtn) {
      confirmBtn.onclick = async () => {
        if (!DashboardPage.pendingDeleteTripId) return;

        confirmBtn.disabled = true;
        confirmBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-1" role="status" aria-hidden="true"></span> Đang xóa...';

        try {
          await FetchClient.delete(`/api/v1/trips/${DashboardPage.pendingDeleteTripId}`);
          ToastManager.show('Đã hủy chuyến đi thành công.', 'info');
          ModalManager.close('confirmDeleteTripModal');
          DashboardPage.loadTrips();
        } catch (err) {
          console.error('Delete trip failed:', err);
        } finally {
          confirmBtn.disabled = false;
          confirmBtn.innerHTML = 'Đồng ý xóa';
          DashboardPage.pendingDeleteTripId = null;
        }
      };
    }
  }

  static async loadFavorites() {
    const grid = document.getElementById('dashFavoritesGrid');
    if (!grid) return;

    try {
      await FavoriteButtonManager.loadUserFavorites();
      const favorites = await FetchClient.get('/api/v1/favorites', { suppressToast: true });
      const items = Array.isArray(favorites) ? favorites : (favorites?.content || []);

      if (items.length === 0) {
        grid.innerHTML = `
          <div class="col-12 text-center py-5 text-muted">
            <i class="bi bi-heart fs-1 mb-2 d-block"></i>
            <p class="fw-semibold">Danh sách yêu thích đang trống.</p>
            <a href="/search" class="btn btn-outline-primary rounded-pill btn-sm px-4">Khám phá điểm đến</a>
          </div>
        `;
        return;
      }

      grid.innerHTML = items.map(item => DestinationCardBuilder.render(item.destination || item)).join('');
      FavoriteButtonManager.bindEvents(grid);
    } catch (e) {
      console.warn('Failed to load favorites:', e);
      grid.innerHTML = '<div class="col-12 text-center py-5 text-muted">Không thể tải danh sách yêu thích.</div>';
    }
  }

  static async loadNotifications() {
    const list = document.getElementById('dashNotificationsList');
    if (!list) return;

    try {
      const notifs = await FetchClient.get('/api/v1/notifications', { suppressToast: true });
      const items = Array.isArray(notifs) ? notifs : (notifs?.content || []);

      if (items.length === 0) {
        list.innerHTML = '<p class="text-muted small">Không có thông báo mới.</p>';
        return;
      }

      list.innerHTML = items.map(n => `
        <div class="p-3 border-bottom d-flex align-items-center justify-content-between">
          <div>
            <h4 class="h6 mb-1 fw-bold">${n.title || 'Thông báo hệ thống'}</h4>
            <p class="text-muted small mb-0">${n.message || n.content || ''}</p>
          </div>
          <span class="small text-muted">${n.createdAt ? new Date(n.createdAt).toLocaleDateString('vi-VN') : ''}</span>
        </div>
      `).join('');
    } catch (e) {
      console.warn('Failed to load notifications:', e);
      list.innerHTML = '<p class="text-muted small">Không thể tải thông báo.</p>';
    }
  }
}

window.DashboardPage = DashboardPage;
