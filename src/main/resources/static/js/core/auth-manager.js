/**
 * AuthManager for AITravelPlanner
 * Manages client-side authentication state and user profile cache.
 */
class AuthManager {
  static USER_KEY = 'aitp_user';

  static getUser() {
    try {
      const raw = localStorage.getItem(AuthManager.USER_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch (e) {
      return null;
    }
  }

  static setUser(user) {
    if (!user) {
      localStorage.removeItem(AuthManager.USER_KEY);
    } else {
      localStorage.setItem(AuthManager.USER_KEY, JSON.stringify(user));
    }
    window.dispatchEvent(new CustomEvent('authStateChanged', { detail: user }));
  }

  static isLoggedIn() {
    return !!FetchClient.getToken() && !!AuthManager.getUser();
  }

  static isAdmin(userParam) {
    const user = userParam || AuthManager.getUser();
    if (!user) return false;
    if (user.role === 'ROLE_ADMIN' || user.role === 'ADMIN') return true;
    if (Array.isArray(user.roles)) {
      return user.roles.includes('ROLE_ADMIN') || user.roles.includes('ADMIN');
    }
    return false;
  }

  /**
   * Fetches latest user profile from GET /api/v1/auth/me
   */
  static async refreshProfile() {
    if (!FetchClient.getToken()) return null;
    try {
      const profile = await FetchClient.get('/api/v1/auth/me', { suppressToast: true });
      if (profile) {
        AuthManager.setUser(profile);
      }
      return profile;
    } catch (e) {
      console.warn('Failed to refresh profile:', e);
      return null;
    }
  }

  /**
   * Ensures the user is logged in. Performs async profile refresh if user cache is absent.
   */
  static async ensureLoggedIn() {
    const token = FetchClient.getToken();
    if (!token) {
      ToastManager.show('Vui lòng đăng nhập để tiếp tục.', 'warning');
      setTimeout(() => window.location.href = '/login', 500);
      return false;
    }

    let user = AuthManager.getUser();
    if (!user) {
      user = await AuthManager.refreshProfile();
    }

    if (!user) {
      ToastManager.show('Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.', 'warning');
      setTimeout(() => window.location.href = '/login', 500);
      return false;
    }

    return true;
  }

  /**
   * Ensures the user has admin authority. Performs async profile refresh if needed.
   */
  static async ensureAdmin() {
    const token = FetchClient.getToken();
    if (!token) {
      ToastManager.show('Vui lòng đăng nhập bằng tài khoản Admin.', 'warning');
      setTimeout(() => window.location.href = '/login', 500);
      return false;
    }

    let user = AuthManager.getUser();
    if (!user || !AuthManager.isAdmin(user)) {
      user = await AuthManager.refreshProfile();
    }

    if (!AuthManager.isAdmin(user)) {
      ToastManager.show('Quyền truy cập bị từ chối. Trang này chỉ dành cho Admin.', 'error');
      setTimeout(() => window.location.href = '/', 800);
      return false;
    }

    return true;
  }

  /**
   * Performs full client logout.
   */
  static logout() {
    // Clear dynamic AI drawer history before deleting the user cookie/token
    if (window.AiSession) {
      AiSession.clearSession();
    }
    
    FetchClient.setToken(null);
    AuthManager.setUser(null);
    
    if (window.ToastManager) {
      window.ToastManager.show('Đã đăng xuất thành công.', 'info');
    }
    window.location.href = '/login';
  }
}

window.AuthManager = AuthManager;

// Auto-refresh profile on script load if token exists
document.addEventListener('DOMContentLoaded', () => {
  if (FetchClient.getToken()) {
    AuthManager.refreshProfile();
  }
});
