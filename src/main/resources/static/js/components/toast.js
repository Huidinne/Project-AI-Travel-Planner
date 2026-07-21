/**
 * ToastManager - Notification Toast Component
 */
class ToastManager {
  static container = null;

  static init() {
    if (!ToastManager.container) {
      ToastManager.container = document.createElement('div');
      ToastManager.container.className = 'toast-container-custom';
      ToastManager.container.setAttribute('aria-live', 'polite');
      ToastManager.container.setAttribute('aria-atomic', 'true');
      document.body.appendChild(ToastManager.container);
    }
  }

  /**
   * Shows a toast notification.
   * @param {string} message 
   * @param {'info'|'success'|'error'|'warning'} type 
   * @param {number} duration 
   */
  static show(message, type = 'info', duration = 3500) {
    ToastManager.init();

    const toast = document.createElement('div');
    toast.className = `toast-item ${type}`;

    let icon = 'bi-info-circle-fill';
    if (type === 'success') icon = 'bi-check-circle-fill';
    if (type === 'error') icon = 'bi-exclamation-triangle-fill';
    if (type === 'warning') icon = 'bi-exclamation-circle-fill';

    toast.innerHTML = `
      <div class="d-flex align-items-center gap-2">
        <i class="bi ${icon} fs-5"></i>
        <span>${message}</span>
      </div>
      <button type="button" class="btn-close ms-3" aria-label="Close"></button>
    `;

    const closeBtn = toast.querySelector('.btn-close');
    closeBtn.addEventListener('click', () => {
      toast.remove();
    });

    ToastManager.container.appendChild(toast);

    setTimeout(() => {
      if (toast.parentNode) {
        toast.style.opacity = '0';
        toast.style.transition = 'opacity 300ms ease-out';
        setTimeout(() => toast.remove(), 300);
      }
    }, duration);
  }
}

window.ToastManager = ToastManager;
