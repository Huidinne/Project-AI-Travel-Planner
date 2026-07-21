/**
 * Skeleton Loading Placeholder Builder component
 */
class SkeletonBuilder {
  /**
   * Renders skeleton cards during async content fetches.
   * @param {number} count 
   * @returns {string} HTML markup
   */
  static renderCards(count = 6) {
    let html = '';
    for (let i = 0; i < count; i++) {
      html += `
        <div class="col-12 col-md-6 col-lg-4">
          <div class="travel-card h-100 d-flex flex-column" style="opacity: 0.7;">
            <div class="card-image-wrapper placeholder-glow" style="height: 200px; background-color: var(--border-color); border-top-left-radius: var(--radius-lg); border-top-right-radius: var(--radius-lg);">
              <span class="placeholder w-100 h-100"></span>
            </div>
            <div class="card-body-content d-flex flex-column flex-grow-1 p-3 placeholder-glow">
              <div class="mb-2">
                <span class="placeholder col-4"></span>
              </div>
              <h3 class="h5 mb-3"><span class="placeholder col-8"></span></h3>
              <div class="mt-auto pt-3 border-top d-flex justify-content-between align-items-center">
                <span class="placeholder col-3"></span>
                <span class="placeholder col-4"></span>
              </div>
            </div>
          </div>
        </div>
      `;
    }
    return html;
  }
}

window.SkeletonBuilder = SkeletonBuilder;
