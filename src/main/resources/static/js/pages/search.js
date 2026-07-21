/**
 * Search Page Logic Controller
 * Fetches destinations with multi-filter parameters, pagination, and backend search history.
 */
document.addEventListener('DOMContentLoaded', () => {
  SearchPage.init();
});

class SearchPage {
  static currentPage = 0;
  static pageSize = 9;

  static init() {
    SearchPage.loadFilterOptions();
    SearchPage.bindEvents();
    SearchPage.checkUrlParams();
    SearchPage.fetchDestinations();
  }

  static checkUrlParams() {
    const urlParams = new URLSearchParams(window.location.search);
    const q = urlParams.get('q') || urlParams.get('query');
    if (q) {
      const searchInput = document.getElementById('searchInput');
      if (searchInput) searchInput.value = q;
    }
  }

  static async loadFilterOptions() {
    try {
      const [countries, cities, categories] = await Promise.all([
        FetchClient.get('/api/v1/countries', { suppressToast: true }).catch(() => []),
        FetchClient.get('/api/v1/cities', { suppressToast: true }).catch(() => []),
        FetchClient.get('/api/v1/categories', { suppressToast: true }).catch(() => [])
      ]);

      const countrySelect = document.getElementById('filterCountry');
      if (countrySelect && Array.isArray(countries)) {
        countrySelect.innerHTML = '<option value="">Tất cả quốc gia</option>' + 
          countries.map(c => `<option value="${c.id}">${c.name}</option>`).join('');
      }

      const citySelect = document.getElementById('filterCity');
      if (citySelect && Array.isArray(cities)) {
        citySelect.innerHTML = '<option value="">Tất cả thành phố</option>' + 
          cities.map(c => `<option value="${c.id}">${c.name}</option>`).join('');
      }

      const catSelect = document.getElementById('filterCategory');
      if (catSelect && Array.isArray(categories)) {
        catSelect.innerHTML = '<option value="">Tất cả danh mục</option>' + 
          categories.map(c => `<option value="${c.id}">${c.name}</option>`).join('');
      }
    } catch (e) {
      console.warn('Failed to load filter select options:', e);
    }
  }

  static bindEvents() {
    document.getElementById('btnExecuteSearch')?.addEventListener('click', () => {
      SearchPage.currentPage = 0;
      SearchPage.fetchDestinations();
    });

    document.getElementById('searchInput')?.addEventListener('keydown', (e) => {
      if (e.key === 'Enter') {
        SearchPage.currentPage = 0;
        SearchPage.fetchDestinations();
      }
    });

    document.getElementById('btnApplySidebarFilters')?.addEventListener('click', () => {
      SearchPage.currentPage = 0;
      SearchPage.fetchDestinations();
    });

    document.getElementById('btnResetFilters')?.addEventListener('click', () => {
      document.getElementById('searchInput').value = '';
      document.getElementById('filterCountry').value = '';
      document.getElementById('filterCity').value = '';
      document.getElementById('filterCategory').value = '';
      document.getElementById('filterSort').value = 'name,asc';
      SearchPage.currentPage = 0;
      SearchPage.fetchDestinations();
    });
  }

  static async fetchDestinations() {
    const grid = document.getElementById('searchResultsGrid');
    const countEl = document.getElementById('searchResultsCount');
    if (!grid) return;

    grid.innerHTML = SkeletonBuilder ? SkeletonBuilder.renderCards(6) : '<div class="text-center py-5">Đang tải...</div>';

    const query = document.getElementById('searchInput')?.value?.trim() || '';
    const countryId = document.getElementById('filterCountry')?.value;
    const cityId = document.getElementById('filterCity')?.value;
    const categoryId = document.getElementById('filterCategory')?.value;
    const sort = document.getElementById('filterSort')?.value || 'name,asc';

    let endpoint = `/api/v1/destinations?page=${SearchPage.currentPage}&size=${SearchPage.pageSize}&sort=${sort}`;
    if (query) endpoint += `&keyword=${encodeURIComponent(query)}`;
    if (countryId) endpoint += `&countryId=${countryId}`;
    if (cityId) endpoint += `&cityId=${cityId}`;
    if (categoryId) endpoint += `&categoryId=${categoryId}`;

    try {
      await FavoriteButtonManager.loadUserFavorites();
      const response = await FetchClient.get(endpoint, { suppressToast: true });
      const items = response?.content || (Array.isArray(response) ? response : []);
      const totalElements = response?.totalElements ?? items.length;
      const totalPages = response?.totalPages ?? 1;

      if (countEl) {
        countEl.textContent = `Hiển thị ${items.length} trong tổng số ${totalElements} điểm đến`;
      }

      if (items.length === 0) {
        grid.innerHTML = `
          <div class="col-12 text-center py-5 text-muted">
            <i class="bi bi-search fs-1 mb-2 d-block"></i>
            <p class="fw-semibold">Không tìm thấy điểm đến phù hợp.</p>
            <p class="small text-muted">Vui lòng thử nhập từ khóa khác hoặc xóa bộ lọc.</p>
          </div>
        `;
        document.getElementById('searchPaginationContainer').innerHTML = '';
        return;
      }

      grid.innerHTML = items.map(item => DestinationCardBuilder.render(item)).join('');
      FavoriteButtonManager.bindEvents(grid);

      // Render Pagination
      const pagContainer = document.getElementById('searchPaginationContainer');
      if (pagContainer) {
        pagContainer.innerHTML = PaginationBuilder.render(SearchPage.currentPage, totalPages, 'SearchPage.onPageChange');
      }

      // Record Search History if logged in and query provided
      if (query && AuthManager.isLoggedIn()) {
        FetchClient.post('/api/v1/search-history', { keyword: query }, { suppressToast: true }).catch(() => {});
      }
    } catch (error) {
      console.error('Fetch destinations failed:', error);
      grid.innerHTML = `
        <div class="col-12 text-center py-5 text-danger">
          <i class="bi bi-exclamation-triangle fs-2 mb-2 d-block"></i>
          <p>Không thể tải dữ liệu điểm đến. Vui lòng thử lại sau.</p>
        </div>
      `;
    }
  }

  static onPageChange(pageIndex) {
    SearchPage.currentPage = pageIndex;
    SearchPage.fetchDestinations();
    window.scrollTo({ top: 200, behavior: 'smooth' });
  }
}

window.SearchPage = SearchPage;
