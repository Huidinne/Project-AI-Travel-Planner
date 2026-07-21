/**
 * ReviewCard & TimelineCard Component Builders
 */
class ReviewCardBuilder {
  /**
   * Render review card HTML markup.
   * @param {Object} review - ReviewResponse DTO
   */
  static render(review) {
    const author = review.userName || review.userFullName || 'Khách du lịch';
    const rating = review.rating || 5;
    const comment = review.comment || review.content || 'Trải nghiệm tuyệt vời, dịch vụ rất chu đáo!';
    const date = review.createdAt ? new Date(review.createdAt).toLocaleDateString('vi-VN') : 'Gần đây';
    const stars = Array.from({ length: 5 }, (_, i) => 
      `<i class="bi ${i < rating ? 'bi-star-fill text-warning' : 'bi-star text-muted'}"></i>`
    ).join('');

    return `
      <div class="review-card mb-3">
        <div class="d-flex align-items-center justify-content-between mb-2">
          <div class="d-flex align-items-center gap-3">
            <div class="user-avatar-circle">
              ${author.charAt(0).toUpperCase()}
            </div>
            <div>
              <h4 class="h6 mb-0 fw-bold">${author}</h4>
              <span class="text-muted small">${date}</span>
            </div>
          </div>
          <div class="d-flex gap-1 fs-6">
            ${stars}
          </div>
        </div>
        <p class="mb-0 text-secondary" style="font-size: 0.95rem;">${comment}</p>
      </div>
    `;
  }
}

class TimelineCardBuilder {
  /**
   * Render day itinerary timeline card.
   * @param {Object} dayData - TripDayResponse DTO
   */
  static render(dayData) {
    const dayNumber = dayData.dayNumber || 1;
    const title = dayData.title || `Ngày ${dayNumber}: Khám phá điểm đến`;
    const activities = dayData.activities || dayData.tripActivities || [];

    const activitiesHtml = activities.map(act => `
      <div class="timeline-item">
        <div class="timeline-dot"></div>
        <div class="d-flex align-items-center gap-2 mb-1">
          <span class="badge bg-primary-subtle text-primary fw-semibold rounded-pill px-2 py-1">${act.timeOfDay || act.time || '08:00'}</span>
          <h5 class="h6 mb-0 fw-bold text-dark">${act.activityName || act.title || 'Tham quan điểm nổi tiếng'}</h5>
        </div>
        <p class="small text-muted mb-1">${act.description || 'Khám phá cảnh quan và thưởng thức ẩm thực địa phương.'}</p>
        ${act.location ? `<span class="small text-secondary"><i class="bi bi-geo-alt me-1"></i>${act.location}</span>` : ''}
      </div>
    `).join('');

    return `
      <div class="card border-0 shadow-sm rounded-4 mb-4">
        <div class="card-header bg-white border-0 py-3 px-4">
          <h4 class="h5 mb-0 fw-bold text-primary"><i class="bi bi-calendar-event me-2"></i>Ngày ${dayNumber}: ${title}</h4>
        </div>
        <div class="card-body px-4 pb-2">
          <div class="timeline-wrapper">
            ${activitiesHtml || '<p class="text-muted small">Chưa có hoạt động cụ thể cho ngày này.</p>'}
          </div>
        </div>
      </div>
    `;
  }
}

window.ReviewCardBuilder = ReviewCardBuilder;
window.TimelineCardBuilder = TimelineCardBuilder;
