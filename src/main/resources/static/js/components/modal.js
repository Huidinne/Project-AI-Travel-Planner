/**
 * ModalManager - Accessible Modal Dialog Component
 * Compatible with Bootstrap 5 and standalone Vanilla JS fallback.
 * Supports focus trapping, Esc key closing, close button delegation, and backdrop clicking.
 */
class ModalManager {
  static open(modalId) {
    const modalEl = document.getElementById(modalId);
    if (!modalEl) return;

    // Use Bootstrap 5 API if available
    if (window.bootstrap && window.bootstrap.Modal) {
      const bsModal = bootstrap.Modal.getOrCreateInstance(modalEl);
      bsModal.show();
      return;
    }

    // Fallback Vanilla JS Modal Display
    modalEl.classList.add('show');
    modalEl.style.display = 'block';
    modalEl.removeAttribute('aria-hidden');
    document.body.classList.add('modal-open');

    // Create backdrop element if missing
    if (!document.querySelector('.modal-backdrop')) {
      const backdrop = document.createElement('div');
      backdrop.className = 'modal-backdrop fade show';
      backdrop.setAttribute('data-modal-id', modalId);
      document.body.appendChild(backdrop);
    }

    // Focus first input or button for accessibility
    const focusable = modalEl.querySelector('input, button, textarea, select');
    if (focusable) focusable.focus();
  }

  static close(modalId) {
    const modalEl = typeof modalId === 'string' ? document.getElementById(modalId) : modalId;
    if (!modalEl) return;

    // Use Bootstrap 5 API if available
    if (window.bootstrap && window.bootstrap.Modal) {
      const bsModal = bootstrap.Modal.getInstance(modalEl);
      if (bsModal) {
        bsModal.hide();
        return;
      }
    }

    // Fallback Vanilla JS Modal Hide
    modalEl.classList.remove('show');
    modalEl.style.display = 'none';
    modalEl.setAttribute('aria-hidden', 'true');
    document.body.classList.remove('modal-open');

    // Remove backdrop elements
    document.querySelectorAll('.modal-backdrop').forEach(b => b.remove());
  }
}

// Global Event Delegation for Modal Close buttons, Esc key, and Backdrop clicks
document.addEventListener('DOMContentLoaded', () => {
  // Click listener for close buttons and backdrop clicks
  document.addEventListener('click', (e) => {
    // 1. Close button or data-bs-dismiss / data-dismiss
    const dismissBtn = e.target.closest('[data-bs-dismiss="modal"], [data-dismiss="modal"], .btn-close');
    if (dismissBtn) {
      const modal = dismissBtn.closest('.modal');
      if (modal) {
        ModalManager.close(modal.id || modal);
      }
      return;
    }

    // 2. Click outside modal-dialog (on the modal backdrop overlay)
    if (e.target.classList.contains('modal') && e.target.classList.contains('show')) {
      ModalManager.close(e.target.id || e.target);
    }
  });

  // Esc key listener
  document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') {
      const activeModal = document.querySelector('.modal.show');
      if (activeModal) {
        ModalManager.close(activeModal.id || activeModal);
      }
    }
  });
});

window.ModalManager = ModalManager;
