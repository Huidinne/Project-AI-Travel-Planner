/**
 * Profile Page Logic Controller
 * Manages the User Profile & Preferences editing, password changes, and avatar uploads.
 */
document.addEventListener('DOMContentLoaded', async () => {
  if (!await AuthManager.ensureLoggedIn()) return;
  ProfilePage.init();
});

class ProfilePage {
  static currentUser = null;

  static async init() {
    await ProfilePage.loadUserProfile();
    ProfilePage.bindEvents();
  }

  static async loadUserProfile() {
    try {
      const data = await FetchClient.get('/api/v1/users/me');
      if (!data) throw new Error('Không thể tải thông tin người dùng');

      ProfilePage.currentUser = data;

      // Update basic fields
      document.getElementById('profileUserFullName').textContent = `${data.firstName || ''} ${data.lastName || ''}`.trim() || 'Người dùng';
      document.getElementById('profileUserEmail').textContent = data.email || 'email@example.com';
      document.getElementById('profileUserRole').textContent = data.role === 'ROLE_ADMIN' ? 'Quản trị viên' : 'Khách du lịch';

      // Set input values
      document.getElementById('profileFirstName').value = data.firstName || '';
      document.getElementById('profileLastName').value = data.lastName || '';
      document.getElementById('profilePhone').value = data.phoneNumber || '';
      document.getElementById('profileGender').value = data.gender || '';
      document.getElementById('profileDob').value = data.dateOfBirth || '';
      document.getElementById('profileTimezone').value = data.timezone || 'Asia/Ho_Chi_Minh';
      document.getElementById('profileAddress').value = data.address || '';
      document.getElementById('profileBio').value = data.bio || '';
      document.getElementById('prefLanguage').value = data.preferredLanguage || 'vi';
      document.getElementById('prefCurrency').value = data.preferredCurrency || 'VND';

      // Load avatar
      const avatarUrl = data.profilePictureUrl || data.avatarUrl;
      const avatarPreview = document.getElementById('profileAvatarPreview');
      const deleteAvatarBtn = document.getElementById('btnDeleteAvatar');

      if (avatarUrl) {
        avatarPreview.innerHTML = `<img src="${avatarUrl}" alt="Avatar" class="w-100 h-100 object-fit-cover">`;
        if (deleteAvatarBtn) deleteAvatarBtn.classList.remove('d-none');
      } else {
        const initials = `${data.firstName ? data.firstName[0] : ''}${data.lastName ? data.lastName[0] : 'U'}`.toUpperCase();
        avatarPreview.textContent = initials;
        if (deleteAvatarBtn) deleteAvatarBtn.classList.add('d-none');
      }

      // Load travel preferences from localStorage
      const localPrefs = JSON.parse(localStorage.getItem(`aitp_user_preferences_${data.id}`) || '{}');
      if (localPrefs.defaultBudget) {
        document.getElementById('prefDefaultBudget').value = localPrefs.defaultBudget;
      }
      document.getElementById('prefBeach').checked = !!localPrefs.beach;
      document.getElementById('prefAdventure').checked = !!localPrefs.adventure;
      document.getElementById('prefCulinary').checked = !!localPrefs.culinary;
      document.getElementById('prefCulture').checked = !!localPrefs.culture;

    } catch (e) {
      console.error('Failed to load user profile details:', e);
      ToastManager.show('Lỗi tải thông tin hồ sơ.', 'error');
    }
  }

  static bindEvents() {
    // Form update profile info
    const updateForm = document.getElementById('profileUpdateForm');
    updateForm?.addEventListener('submit', async (e) => {
      e.preventDefault();

      const submitBtn = updateForm.querySelector('button[type="submit"]');
      const originalHtml = submitBtn.innerHTML;
      submitBtn.disabled = true;
      submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span> Đang lưu...';

      try {
        const firstName = document.getElementById('profileFirstName').value.trim();
        const lastName = document.getElementById('profileLastName').value.trim();
        const phoneNumber = document.getElementById('profilePhone').value.trim();
        const gender = document.getElementById('profileGender').value;
        const dateOfBirth = document.getElementById('profileDob').value || null;
        const timezone = document.getElementById('profileTimezone').value;
        const address = document.getElementById('profileAddress').value.trim();
        const bio = document.getElementById('profileBio').value.trim();
        const preferredLanguage = document.getElementById('prefLanguage').value;
        const preferredCurrency = document.getElementById('prefCurrency').value;

        // Validation for Phone (Only digits, spaces, hyphens, plus sign)
        if (phoneNumber && !/^[0-9+\s\-]{8,20}$/.test(phoneNumber)) {
          throw new Error('Số điện thoại không đúng định dạng.');
        }

        const payload = {
          firstName,
          lastName,
          phoneNumber,
          gender,
          dateOfBirth,
          timezone,
          address,
          bio,
          preferredLanguage,
          preferredCurrency
        };

        const updated = await FetchClient.put('/api/v1/users/me', payload);
        const data = updated?.data || updated;

        // Save default budget and preference checkboxes locally
        const defaultBudget = Number(document.getElementById('prefDefaultBudget').value) || null;
        const localPrefs = {
          defaultBudget,
          beach: document.getElementById('prefBeach').checked,
          adventure: document.getElementById('prefAdventure').checked,
          culinary: document.getElementById('prefCulinary').checked,
          culture: document.getElementById('prefCulture').checked
        };
        localStorage.setItem(`aitp_user_preferences_${ProfilePage.currentUser.id}`, JSON.stringify(localPrefs));

        // Sync auth state
        const updatedUser = {
          ...AuthManager.getUser(),
          firstName: data.firstName,
          lastName: data.lastName,
          fullName: `${data.firstName || ''} ${data.lastName || ''}`.trim(),
          phoneNumber: data.phoneNumber,
          preferredLanguage: data.preferredLanguage,
          preferredCurrency: data.preferredCurrency
        };
        AuthManager.setUser(updatedUser);

        ToastManager.show('Cập nhật thông tin cá nhân và sở thích thành công!', 'success');
        
        // Refresh display
        await ProfilePage.loadUserProfile();
      } catch (err) {
        console.error('Profile update failed:', err);
        ToastManager.show(err.message || 'Cập nhật thông tin không thành công.', 'error');
      } finally {
        submitBtn.disabled = false;
        submitBtn.innerHTML = originalHtml;
      }
    });

    // Avatar Upload
    const avatarInput = document.getElementById('avatarUploadInput');
    avatarInput?.addEventListener('change', async () => {
      const file = avatarInput.files[0];
      if (!file) return;

      // File size validation (limit 5MB)
      if (file.size > 5 * 1024 * 1024) {
        ToastManager.show('Dung lượng ảnh đại diện không được vượt quá 5MB.', 'warning');
        return;
      }

      const originalHtml = document.getElementById('profileAvatarPreview').innerHTML;
      document.getElementById('profileAvatarPreview').innerHTML = `
        <div class="spinner-border text-primary" style="width: 3rem; height: 3rem;" role="status"></div>
      `;

      try {
        const formData = new FormData();
        formData.append('file', file);

        // Custom upload call using native fetch (FetchClient auto headers clash with multi-part content types)
        const token = FetchClient.getToken();
        const response = await fetch('/api/v1/users/avatar', {
          method: 'PUT',
          headers: {
            'Authorization': `Bearer ${token}`
          },
          body: formData
        });

        const result = await response.json();
        if (!response.ok || !result.success) {
          throw new Error(result.message || 'Lỗi tải ảnh lên');
        }

        const data = result.data;
        
        // Sync auth state
        const updatedUser = {
          ...AuthManager.getUser(),
          profilePictureUrl: data.profilePictureUrl
        };
        AuthManager.setUser(updatedUser);

        ToastManager.show('Ảnh đại diện đã được cập nhật!', 'success');
        await ProfilePage.loadUserProfile();
      } catch (e) {
        console.error('Avatar upload failed:', e);
        ToastManager.show(e.message || 'Không thể tải ảnh đại diện lên.', 'error');
        document.getElementById('profileAvatarPreview').innerHTML = originalHtml;
      }
    });

    // Delete Avatar
    const deleteAvatarBtn = document.getElementById('btnDeleteAvatar');
    deleteAvatarBtn?.addEventListener('click', async () => {
      if (!confirm('Bạn có chắc muốn xóa ảnh đại diện hiện tại không?')) return;

      try {
        const result = await FetchClient.delete('/api/v1/users/avatar');
        
        // Sync auth state
        const updatedUser = {
          ...AuthManager.getUser(),
          profilePictureUrl: null
        };
        AuthManager.setUser(updatedUser);

        ToastManager.show('Ảnh đại diện đã được xóa.', 'info');
        await ProfilePage.loadUserProfile();
      } catch (e) {
        console.error('Avatar deletion failed:', e);
        ToastManager.show('Không thể xóa ảnh đại diện.', 'error');
      }
    });

    // Change Password Form
    const pwForm = document.getElementById('changePasswordForm');
    pwForm?.addEventListener('submit', async (e) => {
      e.preventDefault();

      const oldPassword = document.getElementById('oldPassword').value;
      const newPassword = document.getElementById('newPassword').value;
      const confirmNewPassword = document.getElementById('confirmNewPassword').value;

      if (newPassword !== confirmNewPassword) {
        ToastManager.show('Xác nhận mật khẩu mới không khớp!', 'warning');
        return;
      }

      // SRS password rule validation (min 8 chars, 1 uppercase, 1 lowercase, 1 digit)
      const passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,}$/;
      if (!passwordRegex.test(newPassword)) {
        ToastManager.show('Mật khẩu mới phải có ít nhất 8 ký tự, gồm 1 chữ hoa, 1 chữ thường và 1 chữ số.', 'warning');
        return;
      }

      const submitBtn = pwForm.querySelector('button[type="submit"]');
      const originalHtml = submitBtn.innerHTML;
      submitBtn.disabled = true;
      submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span> Đang cập nhật...';

      try {
        await FetchClient.put('/api/v1/users/change-password', {
          currentPassword: oldPassword,
          newPassword: newPassword,
          confirmPassword: confirmNewPassword
        });

        ToastManager.show('Mật khẩu của bạn đã được đổi thành công!', 'success');
        pwForm.reset();
      } catch (err) {
        console.error('Password change failed:', err);
        ToastManager.show(err.message || 'Mật khẩu hiện tại không chính xác.', 'error');
      } finally {
        submitBtn.disabled = false;
        submitBtn.innerHTML = originalHtml;
      }
    });
  }
}

window.ProfilePage = ProfilePage;
