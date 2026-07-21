/**
 * Pagination UI Helpers
 */
class PaginationBuilder {
  /**
   * Generates dynamic accessible pagination controls HTML string.
   * @param {number} currentPage - 0-indexed or 1-indexed page
   * @param {number} totalPages 
   * @param {Function} onPageChangeCallbackName 
   */
  static render(currentPage, totalPages, onPageChangeCallbackName = 'onPageChange') {
    if (totalPages <= 1) return '';

    let itemsHtml = '';

    for (let p = 0; p < totalPages; p++) {
      const isCurrent = p === currentPage;
      itemsHtml += `
        <li class="page-item ${isCurrent ? 'active' : ''}">
          <button class="page-link rounded-circle mx-1 ${isCurrent ? 'btn-primary' : ''}" 
                  onclick="${onPageChangeCallbackName}(${p})" 
                  aria-label="Trang ${p + 1}"
                  ${isCurrent ? 'aria-current="page"' : ''}>
            ${p + 1}
          </button>
        </li>
      `;
    }

    return `
      <nav aria-label="Điều hướng trang" class="d-flex justify-content-center mt-4">
        <ul class="pagination pagination-md">
          <li class="page-item ${currentPage === 0 ? 'disabled' : ''}">
            <button class="page-link rounded-circle mx-1" 
                    onclick="${onPageChangeCallbackName}(${currentPage - 1})" 
                    aria-label="Trang trước" 
                    ${currentPage === 0 ? 'disabled' : ''}>
              <i class="bi bi-chevron-left"></i>
            </button>
          </li>
          ${itemsHtml}
          <li class="page-item ${currentPage >= totalPages - 1 ? 'disabled' : ''}">
            <button class="page-link rounded-circle mx-1" 
                    onclick="${onPageChangeCallbackName}(${currentPage + 1})" 
                    aria-label="Trang sau"
                    ${currentPage >= totalPages - 1 ? 'disabled' : ''}>
              <i class="bi bi-chevron-right"></i>
            </button>
          </li>
        </ul>
      </nav>
    `;
  }
}

window.PaginationBuilder = PaginationBuilder;
