/**
 * Navbar Component Controller
 * Controls dynamic user session menu, active page state, and AI drawer triggers.
 */
document.addEventListener('DOMContentLoaded', () => {
  NavbarManager.init();
});

class NavbarManager {
  static init() {
    NavbarManager.renderUserMenu();
    NavbarManager.highlightActiveLink();
    NavbarManager.bindEvents();

    window.addEventListener('authStateChanged', () => {
      NavbarManager.renderUserMenu();
      if (window.I18nManager) I18nManager.apply();
    });
  }

  static highlightActiveLink() {
    const currentPath = window.location.pathname;
    const links = document.querySelectorAll('.nav-link-custom');
    links.forEach(link => {
      const href = link.getAttribute('href');
      if (href === currentPath || (href !== '/' && currentPath.startsWith(href))) {
        link.classList.add('active');
        link.setAttribute('aria-current', 'page');
      } else {
        link.classList.remove('active');
        link.removeAttribute('aria-current');
      }
    });
  }

  static renderUserMenu() {
    const userNavContainer = document.getElementById('userNavContainer');
    if (!userNavContainer) return;

    if (AuthManager.isLoggedIn()) {
      const user = AuthManager.getUser();
      const isAdmin = AuthManager.isAdmin();
      const displayName = user?.fullName || (user?.firstName ? `${user.firstName} ${user.lastName}`.trim() : 'Tài khoản');
      const avatarUrl = user?.profilePictureUrl || user?.avatarUrl;
      const avatarHtml = avatarUrl 
        ? `<img src="${avatarUrl}" alt="Avatar" class="rounded-circle object-fit-cover" style="width: 24px; height: 24px;">`
        : `<i class="bi bi-person-circle fs-5"></i>`;

      userNavContainer.innerHTML = `
        <div class="dropdown">
          <button class="btn btn-outline-primary rounded-pill d-flex align-items-center gap-2 px-3 py-1 dropdown-toggle" 
                  type="button" id="userDropdown" data-bs-toggle="dropdown" aria-expanded="false">
            ${avatarHtml}
            <span class="fw-semibold">${displayName}</span>
          </button>
          <ul class="dropdown-menu dropdown-menu-end shadow-lg border-0 rounded-4 mt-2" aria-labelledby="userDropdown">
            <li><a class="dropdown-item py-2" href="/dashboard"><i class="bi bi-speedometer2 me-2"></i> Dashboard</a></li>
            <li><a class="dropdown-item py-2" href="/profile"><i class="bi bi-person-gear me-2"></i> Hồ sơ cá nhân</a></li>
            ${isAdmin ? '<li><a class="dropdown-item py-2 text-danger fw-semibold" href="/admin"><i class="bi bi-shield-lock me-2"></i> Admin Panel</a></li>' : ''}
            <li><hr class="dropdown-divider"></li>
            <li><button class="dropdown-item py-2 text-danger" id="btnLogoutAction"><i class="bi bi-box-arrow-right me-2"></i> Đăng xuất</button></li>
          </ul>
        </div>
      `;

      document.getElementById('btnLogoutAction')?.addEventListener('click', () => {
        AuthManager.logout();
      });

      if (window.I18nManager) {
        setTimeout(() => I18nManager.apply(), 10);
      }
    } else {
      userNavContainer.innerHTML = `
        <a href="/login" class="btn btn-link text-decoration-none fw-semibold text-dark me-2">Đăng nhập</a>
        <a href="/register" class="btn btn-primary rounded-pill px-4 shadow-sm">Đăng ký</a>
      `;
    }
  }

  static bindEvents() {
    const aiTriggerBtn = document.getElementById('btnToggleAiDrawer');
    if (aiTriggerBtn) {
      aiTriggerBtn.addEventListener('click', () => {
        if (window.AiDrawer) {
          window.AiDrawer.toggle();
        }
      });
    }

    // Sticky header shadow effect on scroll
    const navbar = document.querySelector('.main-navbar');
    if (navbar) {
      window.addEventListener('scroll', () => {
        if (window.scrollY > 20) {
          navbar.classList.add('scrolled');
        } else {
          navbar.classList.remove('scrolled');
        }
      });
    }
  }
}

window.NavbarManager = NavbarManager;
