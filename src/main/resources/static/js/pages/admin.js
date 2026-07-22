/**
 * Admin Page Logic Controller
 * Handles administrative operations for User management, Destination deletion/creation/updating, Category CRUD, and Review moderation.
 * Supports paginated views with a maximum of 8 items per page.
 */
document.addEventListener('DOMContentLoaded', () => {
  AdminPage.init();
});

class AdminPage {
  static pendingDeleteCallback = null;

  // Pagination states
  static usersPage = 0;
  static destsPage = 0;
  static catsPage = 0;
  static reviewsPage = 0;
  static size = 8; // Maximum of 8 items per page as requested

  // Local cached data for modals
  static cities = [];
  static categories = [];

  static async init() {
    const isAuthorized = await AuthManager.ensureAdmin();
    if (!isAuthorized) return;

    AdminPage.renderHeaderProfile();
    AdminPage.loadStatistics();
    AdminPage.loadUsersTable();
    AdminPage.loadDestinationsTable();
    AdminPage.loadCategoriesTable();
    AdminPage.loadReviewsTable();
    AdminPage.loadCitiesAndCategories();
    AdminPage.initCharts();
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

  static async loadCitiesAndCategories() {
    try {
      // Fetch public cities catalog
      const cities = await FetchClient.get('/api/v1/cities', { suppressToast: true });
      AdminPage.cities = Array.isArray(cities) ? cities : (cities?.content || []);
      
      const citySelects = ['destCitySelect', 'editDestCitySelect'];
      citySelects.forEach(selectId => {
        const select = document.getElementById(selectId);
        if (select) {
          select.innerHTML = AdminPage.cities.map(c => `<option value="${c.id}">${c.name}</option>`).join('');
        }
      });

      // Fetch categories
      const categories = await FetchClient.get('/api/v1/categories', { suppressToast: true });
      AdminPage.categories = Array.isArray(categories) ? categories : (categories?.content || []);
      
      const catSelects = ['destCategorySelect', 'editDestCategorySelect'];
      catSelects.forEach(selectId => {
        const select = document.getElementById(selectId);
        if (select) {
          select.innerHTML = AdminPage.categories.map(c => `<option value="${c.id}">${c.name}</option>`).join('');
        }
      });
    } catch (e) {
      console.warn('Failed to pre-load cities/categories for modals:', e);
    }
  }

  static bindEvents() {
    // Search users
    document.getElementById('btnAdminSearchUsers')?.addEventListener('click', () => {
      AdminPage.usersPage = 0; // Reset to first page
      const q = document.getElementById('adminUserSearchInput')?.value?.trim();
      AdminPage.loadUsersTable(q);
    });

    // Search destinations
    document.getElementById('btnAdminSearchDest')?.addEventListener('click', () => {
      AdminPage.destsPage = 0; // Reset to first page
      const q = document.getElementById('adminDestSearchInput')?.value?.trim();
      AdminPage.loadDestinationsTable(q);
    });

    // Destination CRUD Forms
    document.getElementById('btnOpenAddDestinationModal')?.addEventListener('click', () => {
      ModalManager.open('addDestinationModal');
    });

    document.getElementById('addDestinationForm')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const title = document.getElementById('destTitleInput')?.value?.trim();
      const averagePrice = document.getElementById('destPriceInput')?.value?.trim();
      const cityId = document.getElementById('destCitySelect')?.value;
      const categoryId = document.getElementById('destCategorySelect')?.value;
      const primaryImageUrl = document.getElementById('destImageInput')?.value?.trim() || '';
      const shortDescription = document.getElementById('destShortDescInput')?.value?.trim();
      const detailedDescription = document.getElementById('destDetailedDescInput')?.value?.trim() || '';

      if (!title || !averagePrice || !cityId || !categoryId || !shortDescription) return;

      try {
        await FetchClient.post(`/api/v1/admin/destinations?title=${encodeURIComponent(title)}&shortDescription=${encodeURIComponent(shortDescription)}&detailedDescription=${encodeURIComponent(detailedDescription)}&averagePrice=${averagePrice}&cityId=${cityId}&categoryId=${categoryId}&primaryImageUrl=${encodeURIComponent(primaryImageUrl)}`, {});
        ToastManager.show('Đã thêm điểm đến mới thành công!', 'success');
        ModalManager.close('addDestinationModal');
        document.getElementById('addDestinationForm').reset();
        AdminPage.destsPage = 0;
        AdminPage.loadDestinationsTable();
      } catch (err) {
        console.error('Failed to create destination:', err);
      }
    });

    document.getElementById('editDestinationForm')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const id = document.getElementById('editDestId')?.value;
      const title = document.getElementById('editDestTitleInput')?.value?.trim();
      const averagePrice = document.getElementById('editDestPriceInput')?.value?.trim();
      const cityId = document.getElementById('editDestCitySelect')?.value;
      const categoryId = document.getElementById('editDestCategorySelect')?.value;
      const primaryImageUrl = document.getElementById('editDestImageInput')?.value?.trim() || '';
      const shortDescription = document.getElementById('editDestShortDescInput')?.value?.trim();
      const detailedDescription = document.getElementById('editDestDetailedDescInput')?.value?.trim() || '';

      if (!id || !title || !averagePrice || !cityId || !categoryId || !shortDescription) return;

      try {
        await FetchClient.put(`/api/v1/admin/destinations/${id}?title=${encodeURIComponent(title)}&shortDescription=${encodeURIComponent(shortDescription)}&detailedDescription=${encodeURIComponent(detailedDescription)}&averagePrice=${averagePrice}&cityId=${cityId}&categoryId=${categoryId}&primaryImageUrl=${encodeURIComponent(primaryImageUrl)}`, {});
        ToastManager.show('Đã cập nhật điểm đến thành công!', 'success');
        ModalManager.close('editDestinationModal');
        AdminPage.loadDestinationsTable();
      } catch (err) {
        console.error('Failed to update destination:', err);
      }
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
        AdminPage.catsPage = 0; // Reset to first page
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

  // Helper Pagination Renderer
  static renderPagination(containerId, currentPage, totalPages, changePageMethodName) {
    const container = document.getElementById(containerId);
    if (!container) return;

    if (totalPages <= 1) {
      container.innerHTML = '';
      return;
    }

    let html = `
      <nav aria-label="Page navigation">
        <ul class="pagination pagination-sm rounded-pill shadow-sm bg-white p-1 border mb-0">
          <li class="page-item ${currentPage === 0 ? 'disabled' : ''}">
            <button class="page-link border-0 rounded-circle me-1" onclick="${changePageMethodName}(${currentPage - 1})" aria-label="Previous">
              <i class="bi bi-chevron-left"></i>
            </button>
          </li>
    `;

    for (let i = 0; i < totalPages; i++) {
      html += `
        <li class="page-item ${currentPage === i ? 'active' : ''}">
          <button class="page-link border-0 rounded-circle mx-1 fw-bold" onclick="${changePageMethodName}(${i})">
            ${i + 1}
          </button>
        </li>
      `;
    }

    html += `
          <li class="page-item ${currentPage === totalPages - 1 ? 'disabled' : ''}">
            <button class="page-link border-0 rounded-circle ms-1" onclick="${changePageMethodName}(${currentPage + 1})" aria-label="Next">
              <i class="bi bi-chevron-right"></i>
            </button>
          </li>
        </ul>
      </nav>
    `;

    container.innerHTML = html;
  }

  // Pagination Change Actions
  static changeUsersPage(page) {
    AdminPage.usersPage = page;
    const q = document.getElementById('adminUserSearchInput')?.value?.trim();
    AdminPage.loadUsersTable(q);
  }

  static changeDestsPage(page) {
    AdminPage.destsPage = page;
    const q = document.getElementById('adminDestSearchInput')?.value?.trim();
    AdminPage.loadDestinationsTable(q);
  }

  static changeReviewsPage(page) {
    AdminPage.reviewsPage = page;
    AdminPage.loadReviewsTable();
  }

  static changeCatsPage(page) {
    AdminPage.catsPage = page;
    AdminPage.loadCategoriesTable();
  }

  // 2. User Management Table
  static async loadUsersTable(keyword = '') {
    const tbody = document.querySelector('#adminUsersTable tbody');
    if (!tbody) return;

    try {
      let url = `/api/v1/admin/users?page=${AdminPage.usersPage}&size=${AdminPage.size}`;
      if (keyword) url += `&keyword=${encodeURIComponent(keyword)}`;

      const res = await FetchClient.get(url, { suppressToast: true });
      const items = Array.isArray(res) ? res : (res?.content || []);
      const totalPages = res?.totalPages || 1;

      if (items.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted">Không tìm thấy người dùng phù hợp.</td></tr>';
        document.getElementById('adminUsersPagination').innerHTML = '';
        return;
      }

      const currentUser = AuthManager.getUser();
      const currentUserId = currentUser ? currentUser.id : null;

      tbody.innerHTML = items.map(u => {
        const isActive = u.isActive ?? true;
        const roleNames = Array.isArray(u.roles) ? u.roles : (u.roles ? Array.from(u.roles) : []);
        const displayRole = roleNames.includes('ROLE_ADMIN') ? 'ROLE_ADMIN' : (roleNames[0] || 'ROLE_USER');

        return `
          <tr>
            <td class="fw-bold">#${u.id}</td>
            <td class="fw-semibold">${u.fullName || (u.firstName ? u.firstName + ' ' + u.lastName : 'Người dùng')}</td>
            <td>${u.email}</td>
            <td><span class="badge ${String(displayRole).includes('ADMIN') ? 'bg-danger' : 'bg-secondary'}">${displayRole}</span></td>
            <td>
              <span class="badge ${isActive ? 'bg-success' : 'bg-danger'}">${isActive ? 'Đang hoạt động' : 'Tạm khóa'}</span>
            </td>
            <td class="text-end">
              ${u.id === currentUserId ? `
                <button class="btn btn-outline-secondary btn-sm rounded-pill px-3" disabled title="Bạn không thể tự khóa tài khoản của chính mình">
                  <i class="bi bi-slash-circle me-1"></i> Khóa
                </button>
              ` : (isActive ? `
                <button class="btn btn-outline-warning btn-sm rounded-pill px-3" onclick="AdminPage.toggleUserStatus(${u.id}, 'suspend')">
                  <i class="bi bi-slash-circle me-1"></i> Khóa
                </button>
              ` : `
                <button class="btn btn-outline-success btn-sm rounded-pill px-3" onclick="AdminPage.toggleUserStatus(${u.id}, 'activate')">
                  <i class="bi bi-check-circle me-1"></i> Mở khóa
                </button>
              `)}
            </td>
          </tr>
        `;
      }).join('');

      AdminPage.renderPagination('adminUsersPagination', AdminPage.usersPage, totalPages, 'AdminPage.changeUsersPage');
    } catch (e) {
      console.warn('Failed to load admin users:', e);
      tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted">Không thể tải danh sách người dùng.</td></tr>';
      document.getElementById('adminUsersPagination').innerHTML = '';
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
      let url = `/api/v1/admin/destinations?page=${AdminPage.destsPage}&size=${AdminPage.size}`;
      if (keyword) url += `&keyword=${encodeURIComponent(keyword)}`;

      const res = await FetchClient.get(url, { suppressToast: true });
      const items = Array.isArray(res) ? res : (res?.content || []);
      const totalPages = res?.totalPages || 1;

      if (items.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted">Không có điểm đến phù hợp.</td></tr>';
        document.getElementById('adminDestinationsPagination').innerHTML = '';
        return;
      }

      tbody.innerHTML = items.map(d => {
        const rawPrice = d.price ?? d.averagePrice;
        const priceInVnd = (rawPrice !== null && rawPrice !== undefined && Number(rawPrice) > 0)
          ? (Number(rawPrice) < 10000 ? Number(rawPrice) * 25000 : Number(rawPrice))
          : 0;
        const price = priceInVnd > 0 ? priceInVnd.toLocaleString('vi-VN') + ' VNĐ' : 'Liên hệ';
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
              <button class="btn btn-outline-primary btn-sm rounded-circle me-1" onclick="AdminPage.openEditDestinationModal(${d.id})" title="Sửa điểm đến">
                <i class="bi bi-pencil"></i>
              </button>
              <button class="btn btn-outline-danger btn-sm rounded-circle shadow-sm" onclick="AdminPage.confirmDeleteDestination(${d.id}, '${(d.name || d.title).replace(/'/g, "\\'")}')" title="Xóa điểm đến">
                <i class="bi bi-trash"></i>
              </button>
            </td>
          </tr>
        `;
      }).join('');

      AdminPage.renderPagination('adminDestinationsPagination', AdminPage.destsPage, totalPages, 'AdminPage.changeDestsPage');
    } catch (e) {
      console.warn('Failed to load admin destinations:', e);
      tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted">Không thể tải danh sách điểm đến.</td></tr>';
      document.getElementById('adminDestinationsPagination').innerHTML = '';
    }
  }

  static async openEditDestinationModal(id) {
    try {
      const res = await FetchClient.get(`/api/v1/destinations/${id}`, { suppressToast: true });
      const d = res?.data || res;
      if (!d) return;

      document.getElementById('editDestId').value = d.id;
      document.getElementById('editDestTitleInput').value = d.title || d.name || '';
      document.getElementById('editDestPriceInput').value = d.averagePrice ?? d.price ?? '';
      
      const citySelect = document.getElementById('editDestCitySelect');
      if (citySelect) {
        const city = AdminPage.cities.find(c => c.name.toLowerCase() === (d.cityName || '').toLowerCase());
        if (city) citySelect.value = city.id;
      }

      const catSelect = document.getElementById('editDestCategorySelect');
      if (catSelect) {
        const cat = AdminPage.categories.find(c => c.name.toLowerCase() === (d.categoryName || '').toLowerCase());
        if (cat) catSelect.value = cat.id;
      }

      document.getElementById('editDestImageInput').value = d.primaryImageUrl || '';
      document.getElementById('editDestShortDescInput').value = d.shortDescription || '';
      document.getElementById('editDestDetailedDescInput').value = d.detailedDescription || '';

      ModalManager.open('editDestinationModal');
    } catch (e) {
      console.error('Failed to load destination details:', e);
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

  // 4. Category Management Table (Full CRUD with local pagination)
  static async loadCategoriesTable() {
    const tbody = document.querySelector('#adminCategoriesTable tbody');
    if (!tbody) return;

    try {
      const categories = await FetchClient.get('/api/v1/categories', { suppressToast: true });
      const items = Array.isArray(categories) ? categories : (categories?.content || []);

      if (items.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted">Chưa có danh mục nào.</td></tr>';
        document.getElementById('adminCategoriesPagination').innerHTML = '';
        return;
      }

      const totalPages = Math.ceil(items.length / AdminPage.size);
      const start = AdminPage.catsPage * AdminPage.size;
      const paginatedItems = items.slice(start, start + AdminPage.size);

      if (paginatedItems.length === 0 && items.length > 0) {
        AdminPage.catsPage = 0;
        AdminPage.loadCategoriesTable();
        return;
      }

      tbody.innerHTML = paginatedItems.map(c => `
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

      AdminPage.renderPagination('adminCategoriesPagination', AdminPage.catsPage, totalPages, 'AdminPage.changeCatsPage');
    } catch (e) {
      console.warn('Failed to load categories:', e);
      tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted">Không thể tải danh mục.</td></tr>';
      document.getElementById('adminCategoriesPagination').innerHTML = '';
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
      const reviews = await FetchClient.get(`/api/v1/admin/reviews?page=${AdminPage.reviewsPage}&size=${AdminPage.size}`, { suppressToast: true });
      const items = Array.isArray(reviews) ? reviews : (reviews?.content || []);
      const totalPages = reviews?.totalPages || 1;

      if (items.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted">Chưa có đánh giá nào cần duyệt.</td></tr>';
        document.getElementById('adminReviewsPagination').innerHTML = '';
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

      AdminPage.renderPagination('adminReviewsPagination', AdminPage.reviewsPage, totalPages, 'AdminPage.changeReviewsPage');
    } catch (e) {
      console.warn('Failed to load admin reviews:', e);
      tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted">Không thể tải danh sách đánh giá.</td></tr>';
      document.getElementById('adminReviewsPagination').innerHTML = '';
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

  static initCharts() {
    const trendCtx = document.getElementById('tripsTrendChart')?.getContext('2d');
    if (trendCtx) {
      new Chart(trendCtx, {
        type: 'line',
        data: {
          labels: ['Tháng 2', 'Tháng 3', 'Tháng 4', 'Tháng 5', 'Tháng 6', 'Tháng 7'],
          datasets: [{
            label: 'Hành trình mới',
            data: [12, 19, 15, 25, 22, 30],
            borderColor: '#0d6efd',
            backgroundColor: 'rgba(13, 110, 253, 0.08)',
            tension: 0.4,
            fill: true,
            borderWidth: 3,
            pointBackgroundColor: '#0d6efd',
            pointRadius: 4
          }]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: { display: false }
          },
          scales: {
            y: {
              beginAtZero: true,
              grid: { color: 'rgba(0,0,0,0.05)' }
            },
            x: {
              grid: { display: false }
            }
          }
        }
      });
    }

    const distCtx = document.getElementById('categoriesDistributionChart')?.getContext('2d');
    if (distCtx) {
      new Chart(distCtx, {
        type: 'doughnut',
        data: {
          labels: ['Nghỉ dưỡng', 'Mạo hiểm', 'Ẩm thực', 'Văn hóa'],
          datasets: [{
            data: [8, 5, 4, 3],
            backgroundColor: ['#0d6efd', '#198754', '#ffc107', '#0dcaf0'],
            borderWidth: 0
          }]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: {
              position: 'bottom',
              labels: {
                boxWidth: 12,
                padding: 15,
                font: { weight: 'bold' }
              }
            }
          },
          cutout: '70%'
        }
      });
    }
  }
}

window.AdminPage = AdminPage;

// Attach page change hooks to global window scope so HTML onclick attributes can resolve them
window.changeUsersPage = AdminPage.changeUsersPage;
window.changeDestsPage = AdminPage.changeDestsPage;
window.changeCatsPage = AdminPage.changeCatsPage;
window.changeReviewsPage = AdminPage.changeReviewsPage;
