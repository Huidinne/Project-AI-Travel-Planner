/**
 * Auth Page Logic Controller
 * Submits auth forms via FetchClient, saves JWT tokens, and redirects upon authentication.
 */
document.addEventListener('DOMContentLoaded', () => {
  AuthPage.init();
});

class AuthPage {
  static init() {
    AuthPage.bindLoginForm();
    AuthPage.bindRegisterForm();
    AuthPage.checkTabFromUrl();
  }

  static checkTabFromUrl() {
    if (window.location.pathname === '/register') {
      const regTab = document.getElementById('register-tab');
      if (regTab) {
        const tab = new bootstrap.Tab(regTab);
        tab.show();
      }
    }
  }

  static bindLoginForm() {
    const form = document.getElementById('loginForm');
    if (!form) return;

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      const email = document.getElementById('loginEmail')?.value?.trim();
      const password = document.getElementById('loginPassword')?.value;

      if (!email || !password) return;

      try {
        const res = await FetchClient.post('/api/v1/auth/login', { email, password });
        const token = res?.accessToken || res?.token;
        const user = res?.user || res?.userProfile;

        if (token) {
          FetchClient.setToken(token);
          if (user) {
            AuthManager.setUser(user);
          } else {
            await AuthManager.refreshProfile();
          }
          ToastManager.show('Đăng nhập thành công! Đang chuyển hướng...', 'success');
          setTimeout(() => {
            window.location.href = '/dashboard';
          }, 600);
        }
      } catch (err) {
        console.error('Login error:', err);
      }
    });
  }

  static bindRegisterForm() {
    const form = document.getElementById('registerForm');
    if (!form) return;

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      const fullName = document.getElementById('regFullName')?.value?.trim();
      const email = document.getElementById('regEmail')?.value?.trim();
      const password = document.getElementById('regPassword')?.value;

      if (!fullName || !email || !password) return;

      try {
        await FetchClient.post('/api/v1/auth/register', {
          fullName,
          email,
          password
        });

        ToastManager.show('Đăng ký tài khoản thành công! Vui lòng đăng nhập.', 'success');
        const loginTab = document.getElementById('login-tab');
        if (loginTab) {
          const tab = new bootstrap.Tab(loginTab);
          tab.show();
        }
      } catch (err) {
        console.error('Registration error:', err);
      }
    });
  }
}
