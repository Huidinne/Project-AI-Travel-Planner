/**
 * Auth Page Logic Controller
 * Submits auth forms via FetchClient, saves JWT tokens, and redirects upon authentication.
 * Implements custom client-side error states, Remember Me toggles, and Forgot Password recovery flows.
 */
document.addEventListener('DOMContentLoaded', () => {
  AuthPage.init();
});

class AuthPage {
  static init() {
    AuthPage.bindLoginForm();
    AuthPage.bindRegisterForm();
    AuthPage.bindForgotPasswordForm();
    AuthPage.bindResetPasswordForm();
    AuthPage.bindNavigationEvents();
    AuthPage.prefillRememberedEmail();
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

  static prefillRememberedEmail() {
    const rememberedEmail = localStorage.getItem('aitp_remembered_email');
    if (rememberedEmail) {
      const emailInput = document.getElementById('loginEmail');
      const rememberCheckbox = document.getElementById('loginRememberMe');
      if (emailInput) emailInput.value = rememberedEmail;
      if (rememberCheckbox) rememberCheckbox.checked = true;
    }
  }

  static switchPane(paneId) {
    // Clear errors first
    AuthPage.clearErrors('loginForm');
    AuthPage.clearErrors('registerForm');
    AuthPage.clearErrors('forgotPasswordForm');
    AuthPage.clearErrors('resetPasswordForm');

    // Deactivate nav pills
    document.querySelectorAll('#authTab .nav-link').forEach(el => el.classList.remove('active'));

    // Show target pane
    document.querySelectorAll('#authTabContent .tab-pane').forEach(el => el.classList.remove('show', 'active'));
    const targetPane = document.getElementById(paneId);
    if (targetPane) {
      targetPane.classList.add('show', 'active');
    }
  }

  static bindNavigationEvents() {
    // Forgot Password link click
    document.getElementById('btnShowForgotPassword')?.addEventListener('click', () => {
      AuthPage.switchPane('forgotPasswordPane');
    });

    // Back to login clicks
    document.querySelectorAll('.btnBackToLogin').forEach(btn => {
      btn.addEventListener('click', () => {
        AuthPage.switchPane('loginPane');
        const loginTabBtn = document.getElementById('login-tab');
        if (loginTabBtn) {
          loginTabBtn.classList.add('active');
        }
      });
    });

    // Listen for Bootstrap tab changes to clear custom styling error state
    document.querySelectorAll('#authTab button[data-bs-toggle="tab"]').forEach(tabBtn => {
      tabBtn.addEventListener('shown.bs.tab', () => {
        AuthPage.clearErrors('loginForm');
        AuthPage.clearErrors('registerForm');
        AuthPage.clearErrors('forgotPasswordForm');
        AuthPage.clearErrors('resetPasswordForm');
      });
    });
  }

  static showError(inputId, message) {
    const input = document.getElementById(inputId);
    if (!input) return;

    input.classList.add('is-invalid');

    // Create error message element
    const errorDiv = document.createElement('div');
    errorDiv.className = 'invalid-feedback d-block mt-1';
    errorDiv.style.fontSize = '0.8rem';
    errorDiv.textContent = message;

    // Check if input is inside an input-group
    const inputGroup = input.closest('.input-group');
    if (inputGroup) {
      inputGroup.parentNode.insertBefore(errorDiv, inputGroup.nextSibling);
    } else {
      input.parentNode.insertBefore(errorDiv, input.nextSibling);
    }
  }

  static clearErrors(formId) {
    const form = document.getElementById(formId);
    if (!form) return;

    // Remove is-invalid class from inputs
    form.querySelectorAll('.is-invalid').forEach(el => el.classList.remove('is-invalid'));

    // Remove old invalid-feedback helper elements
    form.querySelectorAll('.invalid-feedback').forEach(el => el.remove());
  }

  static bindLoginForm() {
    const form = document.getElementById('loginForm');
    if (!form) return;

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      AuthPage.clearErrors('loginForm');

      const emailInput = document.getElementById('loginEmail');
      const passwordInput = document.getElementById('loginPassword');
      const email = emailInput?.value?.trim();
      const password = passwordInput?.value;

      let hasError = false;

      if (!email) {
        AuthPage.showError('loginEmail', 'Email không được phép để trống.');
        hasError = true;
      } else {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!emailRegex.test(email)) {
          AuthPage.showError('loginEmail', 'Địa chỉ email không đúng định dạng.');
          hasError = true;
        }
      }

      if (!password) {
        AuthPage.showError('loginPassword', 'Mật khẩu không được phép để trống.');
        hasError = true;
      }

      if (hasError) return;

      try {
        const res = await FetchClient.post('/api/v1/auth/login', { email, password });
        const token = res?.accessToken || res?.token;
        const user = res?.user || res?.userProfile;

        if (token) {
          const rememberMe = document.getElementById('loginRememberMe')?.checked ?? false;
          if (rememberMe) {
            localStorage.setItem('aitp_remembered_email', email);
          } else {
            localStorage.removeItem('aitp_remembered_email');
          }

          FetchClient.setToken(token, rememberMe);
          if (user) {
            AuthManager.setUser(user);
          } else {
            await AuthManager.refreshProfile();
          }
          const redirectUrl = AuthManager.isAdmin() ? '/admin' : '/dashboard';
          ToastManager.show('Đăng nhập thành công! Đang chuyển hướng...', 'success');
          setTimeout(() => {
            window.location.href = redirectUrl;
          }, 600);
        }
      } catch (err) {
        console.error('Login error:', err);
        if (err.message && (err.message.includes('Bad credentials') || err.message.toLowerCase().includes('password') || err.message.toLowerCase().includes('xác thực') || err.message === 'Unauthorized')) {
          AuthPage.showError('loginEmail', 'Email hoặc mật khẩu không chính xác.');
          AuthPage.showError('loginPassword', 'Vui lòng kiểm tra lại mật khẩu.');
          ToastManager.show('Email hoặc mật khẩu không chính xác. Vui lòng kiểm tra lại.', 'error');
        } else if (err.message && err.message.includes('locked')) {
          ToastManager.show('Tài khoản của bạn đã bị khóa tạm thời 15 phút do đăng nhập sai nhiều lần.', 'error');
        }
      }
    });
  }

  static bindRegisterForm() {
    const form = document.getElementById('registerForm');
    if (!form) return;

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      AuthPage.clearErrors('registerForm');

      const fullName = document.getElementById('regFullName')?.value?.trim();
      const email = document.getElementById('regEmail')?.value?.trim();
      const password = document.getElementById('regPassword')?.value;

      let hasError = false;

      if (!fullName) {
        AuthPage.showError('regFullName', 'Họ và tên không được phép để trống.');
        hasError = true;
      }

      if (!email) {
        AuthPage.showError('regEmail', 'Email không được phép để trống.');
        hasError = true;
      } else {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!emailRegex.test(email)) {
          AuthPage.showError('regEmail', 'Địa chỉ email không đúng định dạng.');
          hasError = true;
        }
      }

      if (!password) {
        AuthPage.showError('regPassword', 'Mật khẩu không được phép để trống.');
        hasError = true;
      } else {
        const passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,}$/;
        if (!passwordRegex.test(password)) {
          AuthPage.showError('regPassword', 'Mật khẩu phải có ít nhất 8 ký tự, gồm 1 chữ hoa, 1 chữ thường và 1 chữ số.');
          hasError = true;
        }
      }

      if (hasError) return;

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

  static bindForgotPasswordForm() {
    const form = document.getElementById('forgotPasswordForm');
    if (!form) return;

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      AuthPage.clearErrors('forgotPasswordForm');

      const emailInput = document.getElementById('forgotEmail');
      const email = emailInput?.value?.trim();

      if (!email) {
        AuthPage.showError('forgotEmail', 'Email không được phép để trống.');
        return;
      }

      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
      if (!emailRegex.test(email)) {
        AuthPage.showError('forgotEmail', 'Địa chỉ email không đúng định dạng.');
        return;
      }

      try {
        await FetchClient.post('/api/v1/auth/forgot-password', { email });
        ToastManager.show('Mã khôi phục đã được gửi vào email của bạn!', 'success');
        // Transition to Reset Password pane
        AuthPage.switchPane('resetPasswordPane');
      } catch (err) {
        console.error('Forgot password error:', err);
        AuthPage.showError('forgotEmail', 'Email này không tồn tại trong hệ thống.');
      }
    });
  }

  static bindResetPasswordForm() {
    const form = document.getElementById('resetPasswordForm');
    if (!form) return;

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      AuthPage.clearErrors('resetPasswordForm');

      const tokenInput = document.getElementById('resetToken');
      const passwordInput = document.getElementById('resetPassword');
      const token = tokenInput?.value?.trim();
      const newPassword = passwordInput?.value;

      let hasError = false;

      if (!token) {
        AuthPage.showError('resetToken', 'Mã OTP không được phép để trống.');
        hasError = true;
      }

      if (!newPassword) {
        AuthPage.showError('resetPassword', 'Mật khẩu mới không được phép để trống.');
        hasError = true;
      } else {
        const passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,}$/;
        if (!passwordRegex.test(newPassword)) {
          AuthPage.showError('resetPassword', 'Mật khẩu phải có ít nhất 8 ký tự, gồm 1 chữ hoa, 1 chữ thường và 1 chữ số.');
          hasError = true;
        }
      }

      if (hasError) return;

      try {
        await FetchClient.post('/api/v1/auth/reset-password', {
          token,
          newPassword
        });

        ToastManager.show('Mật khẩu của bạn đã được đặt lại thành công! Vui lòng đăng nhập lại.', 'success');
        // Switch back to Login Tab using clean pane mechanism
        AuthPage.switchPane('loginPane');
        const loginTabBtn = document.getElementById('login-tab');
        if (loginTabBtn) {
          loginTabBtn.classList.add('active');
        }
      } catch (err) {
        console.error('Reset password error:', err);
        AuthPage.showError('resetToken', 'Mã OTP không hợp lệ hoặc đã hết hạn.');
      }
    });
  }
}

window.AuthPage = AuthPage;
