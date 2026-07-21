/**
 * Details Page Logic Controller
 * Fetches destination info, images, user reviews, and handles review submission & AI itinerary triggers.
 */
document.addEventListener('DOMContentLoaded', () => {
  DetailsPage.init();
});

class DetailsPage {
  static destinationId = null;

  static init() {
    const urlParams = new URLSearchParams(window.location.search);
    DetailsPage.destinationId = urlParams.get('id') || 1;

    DetailsPage.loadDetails();
    DetailsPage.loadReviews();
    DetailsPage.bindEvents();
  }

  static async loadDetails() {
    const skeleton = document.getElementById('detailsSkeleton');
    const mainContent = document.getElementById('detailsMainContent');

    try {
      const data = await FetchClient.get(`/api/v1/destinations/${DetailsPage.destinationId}`);
      if (!data) throw new Error('Không tìm thấy điểm đến');

      document.getElementById('destTitle').textContent = data.title || data.name || 'Điểm đến';
      document.getElementById('destLocation').textContent = `${data.city?.name || data.cityName || ''}, ${data.city?.country?.name || data.countryName || 'Việt Nam'}`;
      
      const categoryName = data.categories && data.categories[0] ? data.categories[0].name : (data.categoryName || 'Tour Nổi Bật');
      document.getElementById('destCategoryBadge').textContent = categoryName;
      document.getElementById('destDescription').textContent = data.detailedDescription || data.shortDescription || 'Chưa có mô tả cho điểm đến này.';
      
      // Align price with cards (USD to VND conversion if necessary)
      const rawPrice = data.averagePrice ?? data.price;
      const priceInVnd = (rawPrice !== null && rawPrice !== undefined && Number(rawPrice) > 0)
        ? (Number(rawPrice) < 10000 ? Number(rawPrice) * 25000 : Number(rawPrice))
        : 1500000;

      document.getElementById('destPrice').textContent = priceInVnd.toLocaleString('vi-VN');

      const rating = data.rating || data.averageRating || 4.8;
      const reviewCount = data.reviewCount || 120;
      document.getElementById('destRatingSummary').innerHTML = `<i class="bi bi-star-fill text-warning me-1"></i>${rating} (${reviewCount} đánh giá)`;

      // Render images
      const gallery = document.getElementById('destGallery');
      if (gallery) {
        let imgs = data.images ? [...data.images] : [];
        
        // Fill up to 3 images with high quality curated Unsplash images to guarantee a gorgeous mosaic layout
        const t = (data.title || '').toLowerCase();
        let fallbackUrls = [];
        if (t.includes('hạ long') || t.includes('halong')) {
          fallbackUrls = [
            'https://images.unsplash.com/photo-1524492412937-b28074a5d7da?auto=format&fit=crop&w=600&q=80',
            'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=600&q=80',
            'https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=600&q=80'
          ];
        } else if (t.includes('bà nà') || t.includes('bana')) {
          fallbackUrls = [
            'https://images.unsplash.com/photo-1555939594-58d7cb561ad1?auto=format&fit=crop&w=600&q=80',
            'https://images.unsplash.com/photo-1568402102990-bc541580b59f?auto=format&fit=crop&w=600&q=80',
            'https://images.unsplash.com/photo-1533104189397-12f5cecd285c?auto=format&fit=crop&w=600&q=80'
          ];
        } else if (t.includes('eiffel') || t.includes('paris')) {
          fallbackUrls = [
            'https://images.unsplash.com/photo-1502602898655-46b0994133b8?auto=format&fit=crop&w=600&q=80',
            'https://images.unsplash.com/photo-1499856871958-5b9627545d1a?auto=format&fit=crop&w=600&q=80',
            'https://images.unsplash.com/photo-1509060464153-44667396260f?auto=format&fit=crop&w=600&q=80'
          ];
        } else {
          fallbackUrls = [
            'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=600&q=80',
            'https://images.unsplash.com/photo-1519046904884-53103b34b206?auto=format&fit=crop&w=600&q=80',
            'https://images.unsplash.com/photo-1506929562872-bb421503ef21?auto=format&fit=crop&w=600&q=80'
          ];
        }

        // Replace relative placeholder paths or empty image URLs
        imgs = imgs.map((img, idx) => {
          let url = img.imageUrl;
          if (!url || url.startsWith('/images/')) {
            url = fallbackUrls[idx % fallbackUrls.length];
          }
          return { ...img, imageUrl: url };
        });

        // Ensure we always have exactly 3 images for the perfect 2fr 1fr 1fr layout
        while (imgs.length < 3) {
          imgs.push({ imageUrl: fallbackUrls[imgs.length], caption: 'Explore' });
        }

        gallery.innerHTML = imgs.slice(0, 3).map((img, idx) => {
          return `<img src="${img.imageUrl}" alt="${img.caption || 'Image'}" class="${idx === 0 ? 'main-img' : 'sub-img'}" onerror="this.src='https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=600&q=80';">`;
        }).join('');
      }

      // Check favorite button state
      await FavoriteButtonManager.loadUserFavorites();
      const favBtn = document.getElementById('btnFavoriteDetail');
      if (favBtn) {
        const isFav = FavoriteButtonManager.isFavorited(Number(DetailsPage.destinationId));
        favBtn.classList.toggle('active', isFav);
        favBtn.innerHTML = `<i class="bi ${isFav ? 'bi-heart-fill' : 'bi-heart'} me-1"></i> Yêu thích`;
      }

      if (skeleton) skeleton.classList.add('d-none');
      if (mainContent) mainContent.classList.remove('d-none');
    } catch (e) {
      console.warn('Failed to load destination details from API:', e);
      if (skeleton) skeleton.classList.add('d-none');
      if (mainContent) mainContent.classList.remove('d-none');
    }
  }

  static async loadReviews() {
    const reviewsContainer = document.getElementById('reviewsContainer');
    if (!reviewsContainer) return;

    try {
      const reviews = await FetchClient.get(`/api/v1/reviews/destination/${DetailsPage.destinationId}`, { suppressToast: true });
      const items = Array.isArray(reviews) ? reviews : (reviews?.content || []);

      if (items.length === 0) {
        reviewsContainer.innerHTML = '<p class="text-muted small my-3">Chưa có đánh giá nào. Hãy là người đầu tiên để lại nhận xét!</p>';
        return;
      }

      reviewsContainer.innerHTML = items.map(rev => ReviewCardBuilder.render(rev)).join('');
    } catch (e) {
      console.warn('Could not load reviews:', e);
      reviewsContainer.innerHTML = '<p class="text-muted small my-3">Không thể tải danh sách đánh giá.</p>';
    }
  }

  static bindEvents() {
    // Open review modal
    document.getElementById('btnOpenAddReviewModal')?.addEventListener('click', () => {
      if (!AuthManager.isLoggedIn()) {
        ToastManager.show('Vui lòng đăng nhập để viết đánh giá.', 'warning');
        return;
      }
      ModalManager.open('addReviewModal');
    });

    // Add review form submit
    const reviewForm = document.getElementById('addReviewForm');
    if (reviewForm) {
      reviewForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const rating = document.getElementById('reviewRating')?.value;
        const comment = document.getElementById('reviewComment')?.value?.trim();

        if (!comment) return;

        try {
          await FetchClient.post('/api/v1/reviews', {
            destinationId: Number(DetailsPage.destinationId),
            rating: Number(rating),
            comment: comment
          });
          ToastManager.show('Cảm ơn bạn đã gửi đánh giá!', 'success');
          ModalManager.close('addReviewModal');
          reviewForm.reset();
          DetailsPage.loadReviews();
        } catch (err) {
          console.error('Submit review failed:', err);
        }
      });
    }

    // AI Itinerary Trigger
    document.getElementById('btnPlanAiForThis')?.addEventListener('click', () => {
      const title = document.getElementById('destTitle')?.textContent || '';
      const priceText = document.getElementById('destPrice')?.textContent || '5000000';
      const parsedPrice = Number(priceText.replace(/[^0-9]/g, '')) || 5000000;
      
      AiSession.updateSession({
        destination: title,
        prompt: `Lên lịch trình du lịch tại ${title}`,
        budget: parsedPrice,
        days: 3
      });
      window.location.href = `/booking?destinationId=${DetailsPage.destinationId}`;
    });

    // Book Now button
    document.getElementById('btnBookNowAction')?.addEventListener('click', () => {
      const title = document.getElementById('destTitle')?.textContent || '';
      const priceText = document.getElementById('destPrice')?.textContent || '5000000';
      const parsedPrice = Number(priceText.replace(/[^0-9]/g, '')) || 5000000;

      AiSession.updateSession({
        destination: title,
        prompt: `Lên lịch trình du lịch tại ${title}`,
        budget: parsedPrice,
        days: 3
      });
      window.location.href = `/booking?destinationId=${DetailsPage.destinationId}`;
    });

    // Favorite Button Details
    document.getElementById('btnFavoriteDetail')?.addEventListener('click', async () => {
      if (!AuthManager.isLoggedIn()) {
        ToastManager.show('Vui lòng đăng nhập để lưu yêu thích.', 'warning');
        return;
      }

      const idNum = Number(DetailsPage.destinationId);
      const isFav = FavoriteButtonManager.isFavorited(idNum);
      const btn = document.getElementById('btnFavoriteDetail');

      try {
        if (isFav) {
          await FetchClient.request(`/api/v1/favorites/${DetailsPage.destinationId}`, { method: 'DELETE' });
          FavoriteButtonManager.cachedFavorites.delete(idNum);
          if (btn) {
            btn.classList.remove('active');
            btn.innerHTML = `<i class="bi bi-heart me-1"></i> Yêu thích`;
          }
          ToastManager.show('Đã xóa khỏi danh sách yêu thích.', 'info');
        } else {
          await FetchClient.request(`/api/v1/favorites/${DetailsPage.destinationId}`, { method: 'POST' });
          FavoriteButtonManager.cachedFavorites.add(idNum);
          if (btn) {
            btn.classList.add('active');
            btn.innerHTML = `<i class="bi bi-heart-fill me-1"></i> Yêu thích`;
          }
          ToastManager.show('Đã lưu vào danh sách yêu thích!', 'success');
        }
      } catch (err) {
        console.error('Favorite toggle failed in details:', err);
      }
    });
  }
}

window.DetailsPage = DetailsPage;
