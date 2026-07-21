/**
 * Admin Page Logic Controller
 * Handles administrative operations for User management, Destination deletion, Category CRUD, and Review moderation.
 */
document.addEventListener('DOMContentLoaded', () => {
  AdminPage.init();
});

class AdminPage {
  static pendingDeleteCallback = null;

  static async init() {
    const isAuthorized = await AuthManager.ensureAdmin();
    if (!isAuthorized) return;

    AdminPage.renderHeaderProfile();
    AdminPage.loadStatistics();
    AdminPage.loadUsersTable();
    AdminPage.loadDestinationsTable();
    AdminPage.loadCategoriesTable();
    AdminPage.loadReviewsTable();
    AdminPage.bindEvents();
  }

  static renderHeaderProfile() {
    const user = AuthManager.getUser();
    if (!user) return;

    const nameEl = document.getElementById('adminHeaderName');
    const avatarEl = document.getElementById('adminAvatar');
    const fullName = user.fullName || (user.firstName ? `${user.firstName} ${user.lastName}` : 'System Admin');

    if (nameEl) nameEl.textContent = fullName;
    if (avatarEl) avatarEl.textContent = fullName.charAt(0).toUpperCase();
  }

  static bindEvents() {
    // Search users
    document.getElementById('btnAdminSearchUsers')?.addEventListener('click', () => {
      const q = document.getElementById('adminUserSearchInput')?.value?.trim();
      AdminPage.loadUsersTable(q);
    });

    // Search destinations
    document.getElementById('btnAdminSearchDest')?.addEventListener('click', () => {
      const q = document.getElementById('adminDestSearchInput')?.value?.trim();
      AdminPage.loadDestinationsTable(q);
    });

    // Category CRUD Modals & Submits
    document.getElementById('btnOpenAddCategoryModal')?.addEventListener('click', () => {
      ModalManager.open('addCategoryModal');
    });

    document.getElementById('addCategoryForm')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const name = document.getElementById('catNameInput')?.value?.trim();
      const slug = document.getElementById('catSlugInput')?.value?.trim();
      const iconUrl = document.getElementById('catIconInput')?.value?.trim() || '';

      if (!name || !slug) return;

      try {
        await FetchClient.post(`/api/v1/admin/categories?name=${encodeURIComponent(name)}&slug=${encodeURIComponent(slug)}&iconUrl=${encodeURIComponent(iconUrl)}`, {});
        ToastManager.show('Đã thêm danh mục mới thành công!', 'success');
        ModalManager.close('addCategoryModal');
        document.getElementById('addCategoryForm').reset();
        AdminPage.loadCategoriesTable();
      } catch (err) {
        console.error('Failed to create category:', err);
      }
    });

    document.getElementById('editCategoryForm')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const id = document.getElementById('editCatId')?.value;
      const name = document.getElementById('editCatNameInput')?.value?.trim();
      const slug = document.getElementById('editCatSlugInput')?.value?.trim();
      const iconUrl = document.getElementById('editCatIconInput')?.value?.trim() || '';

      if (!id || !name || !slug) return;

      try {
        await FetchClient.put(`/api/v1/admin/categories/${id}?name=${encodeURIComponent(name)}&slug=${encodeURIComponent(slug)}&iconUrl=${encodeURIComponent(iconUrl)}`, {});
        ToastManager.show('Đã cập nhật danh mục thành công!', 'success');
        ModalManager.close('editCategoryModal');
        AdminPage.loadCategoriesTable();
      } catch (err) {
        console.error('Failed to update category:', err);
      }
    });

    // Delete Confirmation Modal Action
    document.getElementById('btnExecuteDelete')?.addEventListener('click', async () => {
      if (typeof AdminPage.pendingDeleteCallback === 'function') {
        const callback = AdminPage.pendingDeleteCallback;
        AdminPage.pendingDeleteCallback = null;
        ModalManager.close('confirmDeleteModal');
        await callback();
      }
    });
  }

  static showConfirmDelete(title, message, onConfirmCallback) {
    document.getElementById('confirmDeleteTitle').textContent = title || 'Xác Nhận Xóa';
    document.getElementById('confirmDeleteMessage').textContent = message || 'Bạn có chắc chắn muốn xóa mục này?';
    AdminPage.pendingDeleteCallback = onConfirmCallback;
    ModalManager.open('confirmDeleteModal');
  }

  // 1. Dashboard Statistics
  static async loadStatistics() {
    try {
      const stats = await FetchClient.get('/api/v1/statistics/overview', { suppressToast: true }).catch(() => null) 
                   || await FetchClient.get('/api/v1/admin/dashboard', { suppressToast: true }).catch(() => null);
      if (!stats) return;

      document.getElementById('statTotalUsers').textContent = stats.totalUsers ?? 150;
      document.getElementById('statTotalDestinations').textContent = stats.totalDestinations ?? 45;
      document.getElementById('statTotalTrips').textContent = stats.totalTrips ?? 320;
      document.getElementById('statTotalReviews').textContent = stats.totalReviews ?? 680;
    } catch (e) {
      console.warn('Could not load admin stats:', e);
    }
  }

  // 2. User Management Table
  static async loadUsersTable(keyword = '') {
    const tbody = document.querySelector('#adminUsersTable tbody');
    if (!tbody) return;

    try {
      let url = '/api/v1/admin/users?page=0&size=20';
      if (keyword) url += `&keyword=${encodeURIComponent(keyword)}`;

      const res = await FetchClient.get(url, { suppressToast: true });
      const items = Array.isArray(res) ? res : (res?.content || []);

      if (items.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted">Không tìm thấy người dùng phù hợp.</td></tr>';
        return;
      }

      tbody.innerHTML = items.map(u => {
        const isActive = u.isActive ?? true;
        const role = u.role || (u.roles && (Array.isArray(u.roles) ? u.roles[0] : Array.from(u.roles)[0])) || 'ROLE_USER';

        return `
          <tr>
            <td class="fw-bold">#${u.id}</td>
            <td class="fw-semibold">${u.fullName || (u.firstName ? u.firstName + ' ' + u.lastName : 'Người dùng')}</td>
            <td>${u.email}</td>
            <td><span class="badge ${String(role).includes('ADMIN') ? 'bg-danger' : 'bg-secondary'}">${role}</span></td>
            <td>
              <span class="badge ${isActive ? 'bg-success' : 'bg-danger'}">${isActive ? 'Đang hoạt động' : 'Tạm khóa'}</span>
            </td>
            <td class="text-end">
              ${isActive ? `
                <button class="btn btn-outline-warning btn-sm rounded-pill px-3" onclick="AdminPage.toggleUserStatus(${u.id}, 'suspend')">
                  <i class="bi bi-slash-circle me-1"></i> Khóa
                </button>
              ` : `
                <button class="btn btn-outline-success btn-sm rounded-pill px-3" onclick="AdminPage.toggleUserStatus(${u.id}, 'activate')">
                  <i class="bi bi-check-circle me-1"></i> Mở khóa
                </button>
              `}
            </td>
          </tr>
        `;
      }).join('');
    } catch (e) {
      console.warn('Failed to load admin users:', e);
      tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted">Không thể tải danh sách người dùng.</td></tr>';
    }
  }

  static async toggleUserStatus(userId, action) {
    try {
      if (action === 'suspend') {
        await FetchClient.request(`/api/v1/admin/users/${userId}/suspend`, { method: 'PATCH' });
        ToastManager.show('Đã khóa tài khoản thành công!', 'warning');
      } else {
        await FetchClient.request(`/api/v1/admin/users/${userId}/activate`, { method: 'PATCH' });
        ToastManager.show('Đã kích hoạt lại tài khoản thành công!', 'success');
      }
      AdminPage.loadUsersTable();
    } catch (err) {
      console.error('Failed to toggle user status:', err);
    }
  }

  // 3. Destination Management Table
  static async loadDestinationsTable(keyword = '') {
    const tbody = document.querySelector('#adminDestinationsTable tbody');
    if (!tbody) return;

    try {
      let url = '/api/v1/admin/destinations?page=0&size=20';
      if (keyword) url += `&keyword=${encodeURIComponent(keyword)}`;

      const res = await FetchClient.get(url, { suppressToast: true });
      const items = Array.isArray(res) ? res : (res?.content || []);

      if (items.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted">Không có điểm đến phù hợp.</td></tr>';
        return;
      }

      tbody.innerHTML = items.map(d => {
        const price = d.price ? Number(d.price).toLocaleString('vi-VN') + ' VNĐ' : (d.averagePrice ? Number(d.averagePrice).toLocaleString('vi-VN') + ' VNĐ' : 'Liên hệ');
        const rating = d.rating || d.averageRating || 4.8;

        return `
          <tr>
            <td class="fw-bold">#${d.id}</td>
            <td class="fw-semibold">${d.name || d.title}</td>
            <td>${d.cityName || d.location || 'Việt Nam'}</td>
            <td><span class="badge bg-info-subtle text-info fw-semibold">${d.categoryName || 'Hot Tour'}</span></td>
            <td class="fw-bold text-primary">${price}</td>
            <td><i class="bi bi-star-fill text-warning me-1"></i>${rating}</td>
            <td class="text-end">
              <button class="btn btn-outline-danger btn-sm rounded-circle shadow-sm" onclick="AdminPage.confirmDeleteDestination(${d.id}, '${(d.name || d.title).replace(/'/g, "\\'")}')" title="Xóa điểm đến">
                <i class="bi bi-trash"></i>
              </button>
            </td>
          </tr>
        `;
      }).join('');
    } catch (e) {
      console.warn('Failed to load admin destinations:', e);
      tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted">Không thể tải danh sách điểm đến.</td></tr>';
    }
  }

  static confirmDeleteDestination(destinationId, name) {
    AdminPage.showConfirmDelete(
      'Xóa Điểm Đến Du Lịch',
      `Bạn có chắc chắn muốn xóa điểm đến "${name}"? Thao tác này sẽ xóa vĩnh viễn dữ liệu và tất cả đánh giá liên quan.`,
      async () => {
        try {
          await FetchClient.delete(`/api/v1/admin/destinations/${destinationId}`);
          ToastManager.show('Đã xóa điểm đến thành công!', 'info');
          AdminPage.loadDestinationsTable();
        } catch (err) {
          console.error('Failed to delete destination:', err);
        }
      }
    );
  }

  // 4. Category Management Table (Full CRUD)
  static async loadCategoriesTable() {
    const tbody = document.querySelector('#adminCategoriesTable tbody');
    if (!tbody) return;

    try {
      const categories = await FetchClient.get('/api/v1/categories', { suppressToast: true });
      const items = Array.isArray(categories) ? categories : (categories?.content || []);

      if (items.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted">Chưa có danh mục nào.</td></tr>';
        return;
      }

      tbody.innerHTML = items.map(c => `
        <tr>
          <td class="fw-bold">#${c.id}</td>
          <td class="fw-semibold">${c.name}</td>
          <td><code>${c.slug || c.name.toLowerCase()}</code></td>
          <td><i class="bi ${c.iconUrl || 'bi-tag'} fs-5 text-primary"></i></td>
          <td class="text-end">
            <button class="btn btn-outline-primary btn-sm rounded-circle me-1" onclick="AdminPage.openEditCategoryModal(${c.id}, '${c.name.replace(/'/g, "\\'")}', '${(c.slug || '').replace(/'/g, "\\'")}', '${(c.iconUrl || '').replace(/'/g, "\\'")}')" title="Sửa danh mục">
              <i class="bi bi-pencil"></i>
            </button>
            <button class="btn btn-outline-danger btn-sm rounded-circle" onclick="AdminPage.confirmDeleteCategory(${c.id}, '${c.name.replace(/'/g, "\\'")}')" title="Xóa danh mục">
              <i class="bi bi-trash"></i>
            </button>
          </td>
        </tr>
      `).join('');
    } catch (e) {
      console.warn('Failed to load categories:', e);
      tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted">Không thể tải danh mục.</td></tr>';
    }
  }

  static openEditCategoryModal(id, name, slug, iconUrl) {
    document.getElementById('editCatId').value = id;
    document.getElementById('editCatNameInput').value = name;
    document.getElementById('editCatSlugInput').value = slug;
    document.getElementById('editCatIconInput').value = iconUrl;
    ModalManager.open('editCategoryModal');
  }

  static confirmDeleteCategory(categoryId, name) {
    AdminPage.showConfirmDelete(
      'Xóa Danh Mục Du Lịch',
      `Bạn có chắc chắn muốn xóa danh mục "${name}"?`,
      async () => {
        try {
          await FetchClient.delete(`/api/v1/admin/categories/${categoryId}`);
          ToastManager.show('Đã xóa danh mục thành công!', 'info');
          AdminPage.loadCategoriesTable();
        } catch (err) {
          console.error('Failed to delete category:', err);
        }
      }
    );
  }

  // 5. Review Moderation Table
  static async loadReviewsTable() {
    const tbody = document.querySelector('#adminReviewsTable tbody');
    if (!tbody) return;

    try {
      const reviews = await FetchClient.get('/api/v1/admin/reviews?page=0&size=20', { suppressToast: true });
      const items = Array.isArray(reviews) ? reviews : (reviews?.content || []);

      if (items.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted">Chưa có đánh giá nào cần duyệt.</td></tr>';
        return;
      }

      tbody.innerHTML = items.map(r => `
        <tr>
          <td class="fw-bold">#${r.id}</td>
          <td class="fw-semibold">${r.userName || r.userFullName || 'Du khách'}</td>
          <td>${r.destinationName || 'Điểm đến'}</td>
          <td><i class="bi bi-star-fill text-warning me-1"></i>${r.rating}</td>
          <td class="text-truncate" style="max-width: 250px;">${r.comment || r.content || ''}</td>
          <td class="text-end">
            <button class="btn btn-outline-danger btn-sm rounded-circle" onclick="AdminPage.confirmDeleteReview(${r.id})" title="Xóa đánh giá vi phạm">
              <i class="bi bi-trash"></i>
            </button>
          </td>
        </tr>
      `).join('');
    } catch (e) {
      console.warn('Failed to load admin reviews:', e);
      tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted">Không thể tải danh sách đánh giá.</td></tr>';
    }
  }

  static confirmDeleteReview(reviewId) {
    AdminPage.showConfirmDelete(
      'Xóa Đánh Giá Vi Phạm',
      'Bạn có chắc chắn muốn xóa đánh giá này? Hệ thống sẽ tự động cập nhật lại số sao trung bình của điểm đến.',
      async () => {
        try {
          await FetchClient.delete(`/api/v1/admin/reviews/${reviewId}`);
          ToastManager.show('Đã xóa đánh giá vi phạm thành công!', 'info');
          AdminPage.loadReviewsTable();
        } catch (err) {
          console.error('Failed to delete review:', err);
        }
      }
    );
  }
}

window.AdminPage = AdminPage;
