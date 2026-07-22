/**
 * Centralized FetchClient for AITravelPlanner
 * Preserves the Presentation Philosophy: All REST API calls flow exclusively through FetchClient.
 * Automatically manages JWT token headers, cookie synchronization, and ApiResponse<T> unwrapping.
 */
class FetchClient {
  static TOKEN_KEY = 'aitp_token';
  static USER_KEY = 'aitp_user';

  /**
   * Retrieves current JWT Bearer token from localStorage.
   */
  static getToken() {
    return localStorage.getItem(FetchClient.TOKEN_KEY);
  }

  /**
   * Stores JWT token in localStorage AND synchronizes to cookie for view navigations.
   * @param {string} token 
   * @param {boolean} rememberMe
   */
  static setToken(token, rememberMe = false) {
    if (!token) {
      localStorage.removeItem(FetchClient.TOKEN_KEY);
      document.cookie = 'token=; path=/; expires=Thu, 01 Jan 1970 00:00:00 GMT; SameSite=Strict';
      return;
    }
    localStorage.setItem(FetchClient.TOKEN_KEY, token);
    // Sync to cookie: 30 days if rememberMe is true, else 1 day (86400 seconds)
    const maxAge = rememberMe ? 2592000 : 86400;
    document.cookie = `token=${token}; path=/; max-age=${maxAge}; SameSite=Strict`;
  }

  /**
   * Base request method executing fetch calls.
   * @param {string} url - API Endpoint relative URL
   * @param {Object} options - Fetch options
   */
  static async request(url, options = {}) {
    const headers = {
      'Content-Type': 'application/json',
      'Accept': 'application/json',
      ...(options.headers || {})
    };

    const token = FetchClient.getToken();
    if (token) {
      headers['Authorization'] = `Bearer ${token}`;
    }

    const config = {
      ...options,
      headers
    };

    try {
      const response = await fetch(url, config);

      if (response.status === 401) {
        // Token expired or invalid -> clear session and notify
        FetchClient.setToken(null);
        localStorage.removeItem(FetchClient.USER_KEY);
        
        const isAuthRequest = url.includes('/api/v1/auth/login') || url.includes('/api/v1/auth/register');
        if (window.ToastManager && !isAuthRequest) {
          window.ToastManager.show('Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.', 'warning');
        }

        const apiResponse = await response.json().catch(() => null);
        const errorMsg = apiResponse?.data?.message || apiResponse?.message || 'Unauthorized';

        // Redirect to auth page if accessing protected route
        if (window.location.pathname === '/dashboard' || window.location.pathname === '/booking' || window.location.pathname === '/admin') {
          window.location.href = '/login';
        }
        throw new Error(errorMsg);
      }

      const apiResponse = await response.json().catch(() => null);

      if (!response.ok) {
        const errorMsg = apiResponse?.data?.message || apiResponse?.message || `Lỗi yêu cầu: HTTP ${response.status}`;
        if (window.ToastManager && !options.suppressToast) {
          window.ToastManager.show(errorMsg, 'error');
        }
        throw new Error(errorMsg);
      }

      // Check standard ApiResponse wrapper success flag
      if (apiResponse && typeof apiResponse.success === 'boolean' && !apiResponse.success) {
        const errorMsg = apiResponse.data?.message || apiResponse.message || 'Thao tác không thành công';
        if (window.ToastManager && !options.suppressToast) {
          window.ToastManager.show(errorMsg, 'error');
        }
        throw new Error(errorMsg);
      }

      // Return payload data if wrapped inside ApiResponse<T>, or raw json if direct
      return apiResponse && 'data' in apiResponse ? apiResponse.data : apiResponse;
    } catch (error) {
      console.error(`[FetchClient Error] ${options.method || 'GET'} ${url}:`, error);
      throw error;
    }
  }

  static get(url, options = {}) {
    return FetchClient.request(url, { ...options, method: 'GET' });
  }

  static post(url, body, options = {}) {
    return FetchClient.request(url, {
      ...options,
      method: 'POST',
      body: JSON.stringify(body)
    });
  }

  static put(url, body, options = {}) {
    return FetchClient.request(url, {
      ...options,
      method: 'PUT',
      body: JSON.stringify(body)
    });
  }

  static delete(url, options = {}) {
    return FetchClient.request(url, { ...options, method: 'DELETE' });
  }
}

window.FetchClient = FetchClient;
