/**
 * Home Page Logic Controller
 * Fetches real destination data via FetchClient and binds AI Prompt submissions to AiSession.
 */
document.addEventListener('DOMContentLoaded', () => {
  HomePage.init();
});

class HomePage {
  static init() {
    HomePage.bindHeroForm();
    HomePage.loadCategories();
    HomePage.loadFeaturedDestinations();
  }

  static bindHeroForm() {
    const heroForm = document.getElementById('heroAiForm');
    if (!heroForm) return;

    heroForm.addEventListener('submit', (e) => {
      e.preventDefault();
      const prompt = document.getElementById('heroPromptInput')?.value?.trim();
      const budget = document.getElementById('heroBudgetSelect')?.value;
      const days = document.getElementById('heroDaysInput')?.value;

      if (!prompt) return;

      // Update AiSession UX State
      AiSession.updateSession({
        prompt: prompt,
        budget: budget ? Number(budget) : null,
        days: days ? Number(days) : 3,
        history: [{ sender: 'user', text: prompt, timestamp: new Date().toISOString() }]
      });

      // Redirect to Booking AI planner page or Search
      window.location.href = `/booking?prompt=${encodeURIComponent(prompt)}`;
    });
  }

  static async loadCategories() {
    try {
      const categories = await FetchClient.get('/api/v1/categories', { suppressToast: true });
      if (!Array.isArray(categories) || categories.length === 0) return;

      const container = document.getElementById('categoryPillsContainer');
      if (!container) return;

      const pillsHtml = `
        <span class="category-pill active" data-category-id="">Tất cả điểm đến</span>
        ${categories.map(c => `
          <span class="category-pill" data-category-id="${c.id}">${c.name}</span>
        `).join('')}
      `;
      container.innerHTML = pillsHtml;

      container.querySelectorAll('.category-pill').forEach(pill => {
        pill.onclick = () => {
          container.querySelectorAll('.category-pill').forEach(p => p.classList.remove('active'));
          pill.classList.add('active');
          const catId = pill.getAttribute('data-category-id');
          HomePage.loadFeaturedDestinations(catId);
        };
      });
    } catch (e) {
      console.warn('Could not load categories:', e);
    }
  }

  static async loadFeaturedDestinations(categoryId = null) {
    const grid = document.getElementById('featuredDestinationsGrid');
    if (!grid) return;

    grid.innerHTML = SkeletonBuilder ? SkeletonBuilder.renderCards(6) : '<div class="text-center py-5">Đang tải...</div>';

    try {
      let endpoint = '/api/v1/destinations?page=0&size=6';
      if (categoryId) {
        endpoint += `&categoryId=${categoryId}`;
      }

      await FavoriteButtonManager.loadUserFavorites();
      const data = await FetchClient.get(endpoint, { suppressToast: true });
      const items = data?.content || (Array.isArray(data) ? data : []);

      if (items.length === 0) {
        grid.innerHTML = `
          <div class="col-12 text-center py-5 text-muted">
            <i class="bi bi-geo-alt fs-1 mb-2 d-block"></i>
            <p>Chưa có điểm đến nào trong danh mục này.</p>
          </div>
        `;
        return;
      }

      grid.innerHTML = items.map(item => DestinationCardBuilder.render(item)).join('');
      FavoriteButtonManager.bindEvents(grid);
    } catch (error) {
      console.error('Failed to load featured destinations:', error);
      grid.innerHTML = `
        <div class="col-12 text-center py-5 text-danger">
          <i class="bi bi-exclamation-triangle fs-2 mb-2 d-block"></i>
          <p>Không thể tải danh sách điểm đến. Vui lòng thử lại sau.</p>
        </div>
      `;
    }
  }
}
