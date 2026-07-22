/**
 * Client-Side Internationalization (i18n) Manager
 * Scans the page DOM and translates Vietnamese text elements to English dynamically
 * when the user's preferredLanguage profile state is set to 'en'.
 */
class I18nManager {
  static translations = {
    // Navigation & General
    "Trang chủ": "Home",
    "Khám phá": "Explore",
    "Lên lịch trình AI": "AI Trip Planner",
    "Hồ sơ cá nhân": "My Profile",
    "Đăng xuất": "Log Out",
    "Đăng nhập": "Log In",
    "Đăng ký": "Register",
    "Trở lại Dashboard": "Back to Dashboard",
    "Admin Panel": "Admin Panel",
    "Tài khoản": "Account",
    "Khách du lịch": "Traveler",
    
    // User Profile Page
    "Thông tin cá nhân": "Personal Information",
    "Họ": "First Name",
    "Tên": "Last Name",
    "Số điện thoại": "Phone Number",
    "Giới tính": "Gender",
    "Chọn giới tính": "Select Gender",
    "Ngày sinh": "Date of Birth",
    "Múi giờ": "Timezone",
    "Địa chỉ": "Address",
    "Giới thiệu ngắn (Bio)": "Short Bio",
    "Giới thiệu ngắn": "Short Bio",
    "Sở thích du lịch": "Travel Preferences",
    "Nghỉ dưỡng biển": "Beach Resort",
    "Mạo hiểm & Leo núi": "Adventure & Climbing",
    "Khám phá ẩm thực": "Culinary & Food",
    "Văn hóa di sản": "Heritage & Culture",
    "Văn hóa di sản": "Heritage & Culture",
    "Văn hóa & di sản": "Heritage & Culture",
    "Văn hóa & di sản": "Heritage & Culture",
    "Văn hóa di sản": "Heritage & Culture",
    "Lưu thay đổi": "Save Changes",
    "Thiết lập mặc định": "Default Settings",
    "Tiền tệ ưu tiên": "Preferred Currency",
    "Ngôn ngữ": "Language",
    "Ngân sách mặc định (VND)": "Default Budget (VND)",
    "Ngân sách mặc định": "Default Budget",
    "Xóa ảnh đại diện": "Delete Avatar",
    "Đổi mật khẩu": "Change Password",
    "Mật khẩu cũ": "Current Password",
    "Mật khẩu mới": "New Password",
    "Xác nhận mật khẩu mới": "Confirm New Password",
    "Cập nhật mật khẩu": "Update Password",
    "Khách du lịch": "Traveler",

    // Dashboard Page
    "Dashboard Cá Nhân": "Personal Dashboard",
    "Chuyến đi của tôi": "My Trips",
    "Điểm đến đã lưu": "Saved Destinations",
    "Thông báo": "Notifications",
    "Thông báo ứng dụng": "App Notifications",
    "Bạn chưa có chuyến đi nào.": "You do not have any trips yet.",
    "Lên lịch trình với AI": "Plan Itinerary with AI",
    "Lên Lịch Trình Mới": "Plan New Trip",
    "Không có thông báo mới.": "No new notifications.",
    "Danh sách yêu thích đang trống.": "Your favorites list is empty.",
    "Khám phá điểm đến": "Explore Destinations",
    "Ngày": "Days",
    "Sắp khởi hành": "Upcoming",
    "Chưa định giá": "Not Priced",
    "Chi tiết": "Details",
    "Hủy": "Cancel",
    "Hủy bỏ": "Cancel",
    "Đồng ý xóa": "Confirm Delete",
    "Xác nhận hủy chuyến đi": "Confirm Cancel Trip",
    "Bạn có chắc chắn muốn hủy và xóa hoàn toàn lịch trình chuyến đi này không? Thao tác này không thể hoàn tác.": "Are you sure you want to cancel and permanently delete this trip itinerary? This action cannot be undone.",

    // Booking & AI Planner
    "Thông tin điểm đến": "Destination Details",
    "Tùy chọn AI & Budget": "AI Options & Budget",
    "Lịch trình & Xác nhận": "Itinerary & Confirmation",
    "Bước 1: Chọn Điểm Đến & Thời Gian": "Step 1: Choose Destination & Dates",
    "Nhập điểm đến bạn mong muốn hoặc chọn từ hệ thống.": "Enter your desired destination or select from the catalog.",
    "Điểm đến hoặc Tên Tour": "Destination or Tour Name",
    "Ngày bắt đầu": "Start Date",
    "Số ngày du lịch": "Number of Days",
    "Tiếp tục": "Continue",
    "Bước 2: Tùy Chỉnh Phong Cách & Ngân Sách": "Step 2: Customize Style & Budget",
    "AI sẽ tính toán lịch trình khớp với ngân sách và gu du lịch của bạn.": "AI will compute an itinerary matching your budget and travel preferences.",
    "Tổng ngân sách dự kiến (VNĐ)": "Expected Budget (VND)",
    "Phong cách trải nghiệm mong muốn": "Desired Experience Style",
    "Nghỉ dưỡng 5*": "5* Resort",
    "Khám phá Ẩm thực": "Culinary Explorer",
    "Di sản & Văn hóa": "Heritage & Culture",
    "Sống ảo / Check-in": "Social / Check-in",
    "Tạo lịch trình AI": "Generate AI Itinerary",
    "Quay lại": "Back",
    "Sửa tùy chọn": "Edit Options",
    "Đổi phương án": "Change Option",
    "Xác Nhận Lưu Chuyến Đi": "Confirm Save Trip",
    "AI đang phân tích và tạo lịch trình trực tuyến cho bạn...": "AI is analyzing and generating your online itinerary...",

    // Budget Tracker Widget
    "Quản lý Ngân sách Hợp trình": "Trip Budget Management",
    "So sánh chi phí dự kiến các hoạt động với ngân sách đề ra": "Compare estimated activity costs against your set budget",
    "Tổng ngân sách:": "Total Budget:",
    "Chi tiêu:": "Spent:",
    "Còn lại:": "Remaining:",
    "Hạng mục chi tiêu": "Expense Item",
    "Chi phí dự kiến": "Estimated Cost",
    "Thao tác": "Action",
    "Thêm": "Add",
    "Di chuyển": "Transport",
    "Lưu trú": "Accommodation",
    "Ăn uống": "Dining",
    "Vui chơi": "Entertainment",
    "Vui chơi / Khác": "Entertainment / Other",
    "Chỉnh sửa Chi phí": "Edit Expense",
    "Tên chi phí": "Expense Name",
    "Lưu lại": "Save",
    "Vượt hạn mức:": "Over budget:"
  };

  static translateText(text) {
    const t = text.trim();
    if (!t) return null;

    // Direct mapping
    if (I18nManager.translations[t]) {
      return I18nManager.translations[t];
    }

    // Partial key matching for colon lists
    for (const [key, value] of Object.entries(I18nManager.translations)) {
      if (t === key) {
        return value;
      }
    }
    return null;
  }

  static walkAndTranslate(node) {
    if (node.nodeType === Node.TEXT_NODE) {
      const translated = I18nManager.translateText(node.nodeValue);
      if (translated) {
        node.nodeValue = translated;
      }
    } else {
      if (node.nodeName !== 'SCRIPT' && node.nodeName !== 'STYLE' && node.nodeName !== 'TEXTAREA') {
        node.childNodes.forEach(I18nManager.walkAndTranslate);
      }
    }
  }

  static translateAttributes() {
    document.querySelectorAll('[placeholder]').forEach(el => {
      const p = el.getAttribute('placeholder');
      for (const [key, value] of Object.entries(I18nManager.translations)) {
        if (p === key) {
          el.setAttribute('placeholder', value);
        } else if (p && p.includes(key)) {
          el.setAttribute('placeholder', p.replace(key, value));
        }
      }
    });

    document.querySelectorAll('[title]').forEach(el => {
      const t = el.getAttribute('title');
      for (const [key, value] of Object.entries(I18nManager.translations)) {
        if (t === key) {
          el.setAttribute('title', value);
        } else if (t && t.includes(key)) {
          el.setAttribute('title', t.replace(key, value));
        }
      }
    });
  }

  static apply() {
    if (!window.AuthManager) return;
    const user = AuthManager.getUser();
    if (user && user.preferredLanguage === 'en') {
      I18nManager.walkAndTranslate(document.body);
      I18nManager.translateAttributes();
    }
  }
}

// Auto-run translation on load and register trigger hooks
document.addEventListener('DOMContentLoaded', () => {
  setTimeout(() => {
    I18nManager.apply();
  }, 100);
});

window.I18nManager = I18nManager;
