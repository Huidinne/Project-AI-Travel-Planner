# TÀI LIỆU ĐẶC TẢ YÊU CẦU PHẦN MỀM (SRS) - HỆ THỐNG LẬP KẾ HOẠCH DU LỊCH THÔNG MINH (AI TRAVEL PLANNER)

# PHẦN 1. GIỚI THIỆU

## 1.1 Mục đích tài liệu
Tài liệu Đặc tả Yêu cầu Phần mềm (SRS) này được xây dựng nhằm mục đích đặc tả chi tiết các yêu cầu chức năng, phi chức năng, sơ đồ nghiệp vụ và giao diện của dự án **AI Travel Planner** (Hệ thống Lập kế hoạch Du lịch Thông minh). Tài liệu này đóng vai trò là căn cứ pháp lý và kỹ thuật cốt lõi để:
*   Đội ngũ Thiết kế & Phát triển (Solution Architect, Developers) thiết kế cơ sở dữ liệu, phát triển mã nguồn và tích hợp API.
*   Đội ngũ Kiểm thử (QA/QC) xây dựng kịch bản kiểm thử (Test Cases) và thực hiện kiểm thử chất lượng sản phẩm.
*   Quản lý dự án (Project Manager) và Khách hàng (Product Owner) theo dõi tiến độ phát triển và tiến hành nghiệm thu sản phẩm cuối cùng.

## 1.2 Phạm vi tài liệu
Tài liệu này áp dụng cho phiên bản sản phẩm khả dụng tối thiểu (MVP) của ứng dụng web AI Travel Planner, bao gồm các cấu phần phần mềm chính:
*   Hệ thống Đăng ký, Đăng nhập và Xác thực (Authentication).
*   Quản lý Hồ sơ Cá nhân và Thiết lập Sở thích (User Profile).
*   Quản lý Chuyến đi và Chia sẻ Lịch trình (Trip Management).
*   Lập Kế hoạch và Lộ trình Du lịch thông minh bằng AI (AI Planner).
*   Quản lý Tài chính và Chi tiêu Chuyến đi (Expense Management).
*   Bảng điều khiển và Thống kê Chi tiêu (Dashboard & Statistics).

## 1.3 Tổng quan ứng dụng
AI Travel Planner là một ứng dụng Web (Web Application) hiện đại được thiết kế để giải quyết tình trạng phân mảnh thông tin du lịch và đơn giản hóa quy trình lập kế hoạch chuyến đi của du khách tự túc. Ứng dụng giúp tích hợp toàn bộ quy trình từ lên ý tưởng, tự động thiết kế lộ trình tối ưu bằng AI, quản lý ngân sách và theo dõi chi tiêu thực tế vào một giao diện tập trung và trực quan. Trái tim của ứng dụng là mô hình trí tuệ nhân tạo (AI) giúp tối ưu hóa lịch trình dựa trên các tham số cá nhân hóa như điểm đến, số ngày di chuyển, ngân sách tối đa và sở thích đặc thù của người dùng.

## 1.4 Thuật ngữ và từ viết tắt
| Thuật ngữ / Viết tắt | Ý nghĩa |
| :--- | :--- |
| **SRS** | Software Requirements Specification (Đặc tả yêu cầu phần mềm) |
| **BRD** | Business Requirements Document (Tài liệu yêu cầu nghiệp vụ) |
| **AI** | Artificial Intelligence (Trí tuệ nhân tạo) |
| **MVP** | Minimum Viable Product (Sản phẩm khả dụng tối thiểu) |
| **UI / UX** | User Interface / User Experience (Giao diện / Trải nghiệm người dùng) |
| **OTP** | One-Time Password (Mật khẩu sử dụng một lần để xác thực) |
| **SSO** | Single Sign-On (Đăng nhập một chạm qua Google/Facebook) |
| **LLM** | Large Language Model (Mô hình ngôn ngữ lớn làm động cơ AI) |
| **PK / FK** | Primary Key (Khóa chính) / Foreign Key (Khóa ngoại) |

---

# PHẦN 2. YÊU CẦU TỔNG THỂ

## 2.1 Sơ đồ quan hệ đối tượng
Sơ đồ quan hệ đối tượng dưới đây thể hiện cấu trúc thực thể dữ liệu nghiệp vụ của hệ thống và các mối liên kết logic giữa chúng:

![Sơ đồ quan hệ đối tượng](images/object_relationship_diagram.png)

### Mô tả các Actor trong hệ thống:
1.  **Registered User (Người dùng đã đăng ký):** Là du khách sử dụng hệ thống để tạo lập kế hoạch chuyến đi, thiết lập sở thích, quản lý chi tiêu và xem thống kê báo cáo.
2.  **AI Engine (Hệ thống AI - API bên ngoài):** Là hệ thống AI dịch vụ nhận tham số đầu vào từ ứng dụng để phân tích và sinh ra lộ trình tối ưu cho chuyến đi.
3.  **Email Service (Hệ thống gửi Email - API bên ngoài):** Là dịch vụ gửi các email hệ thống như OTP kích hoạt tài khoản hoặc link khôi phục mật khẩu.
4.  **System Admin (Quản trị viên hệ thống):** Chịu trách nhiệm quản lý cấu hình hệ thống, theo dõi người dùng và quản lý dữ liệu mẫu.

### Mối quan hệ giữa các Actor:
*   Người dùng (Registered User) tương tác trực tiếp với giao diện Web để gửi yêu cầu lập lịch trình. Hệ thống sẽ xử lý và gửi yêu cầu này sang **AI Engine** (Actor hệ thống) để tạo đề xuất tự động.
*   Hệ thống xác thực gửi yêu cầu kích hoạt hoặc khôi phục mật khẩu thông qua **Email Service** để gửi tới địa chỉ email cá nhân của Người dùng.
*   Quản trị viên (System Admin) giám sát các hoạt động hệ thống và điều phối các thông tin cấu hình mà không can thiệp vào dữ liệu chi tiêu nội bộ của Người dùng.

## 2.2 Sơ đồ Use Case
Sơ đồ Use Case tổng thể xác định các ranh giới chức năng của hệ thống đối với các nhóm đối tượng sử dụng:

![Sơ đồ Use Case](images/usecase_diagram.png)

## 2.3 Sơ đồ luồng (Activity Diagram)
Sơ đồ luồng nghiệp vụ tổng thể thể hiện chuỗi các bước từ khâu người dùng đăng nhập, thiết lập sở thích, tạo chuyến đi mới, yêu cầu AI lập lịch trình, thực hiện ghi chép chi tiêu trong suốt hành trình và xem thống kê tổng kết:

![Sơ đồ luồng nghiệp vụ tổng thể](images/activity_diagram.png)

## 2.4 Sơ đồ chuyển trạng thái
Sơ đồ chuyển trạng thái dưới đây áp dụng cho đối tượng **Trip (Chuyến đi)** trong suốt vòng đời hoạt động của nó:

![Sơ đồ chuyển trạng thái](images/state_diagram.png)

### Giải thích các trạng thái của Chuyến đi (Trip):
*   **Draft (Bản nháp):** Chuyến đi mới được khởi tạo với các thông tin cơ bản ban đầu (ngày đi, điểm đến, ngân sách chung), chưa tiến hành lên lịch trình chi tiết.
*   **Planning (Đang lập kế hoạch):** Người dùng đang thực hiện lập lịch trình (bằng AI hoặc thủ công) và tối ưu hóa ngân sách dự kiến của chuyến đi.
*   **Active (Đang diễn ra):** Thời gian hiện tại nằm trong khoảng thời gian diễn ra chuyến đi (Từ Ngày bắt đầu đến Ngày kết thúc). Tính năng ghi chép chi tiêu được mở trên Dashboard chính.
*   **Completed (Đã hoàn thành):** Thời gian chuyến đi đã kết thúc (ngày hiện tại lớn hơn Ngày kết thúc chuyến đi).
*   **Archived (Đã lưu trữ):** Chuyến đi được người dùng đưa vào kho lưu trữ để dọn dẹp màn hình chính. Người dùng chỉ có quyền xem lịch sử mà không được phép chỉnh sửa chi tiêu nữa.

## 2.5 Phân quyền

### 2.5.1 Phân quyền chức năng
Bảng phân quyền chức năng quy định quyền hạn truy cập của các đối tượng người dùng đối với các tính năng trong hệ thống:

| Nhóm chức năng | Khách vãng lai (Guest) | Người dùng (User) | Quản trị viên (Admin) |
| :--- | :--- | :--- | :--- |
| Đăng ký & Đăng nhập | Cho phép | Không áp dụng | Cho phép |
| Quên mật khẩu | Cho phép | Không áp dụng | Cho phép |
| Xem trang Landing Page | Cho phép | Cho phép | Cho phép |
| Xem lịch trình mẫu | Cho phép | Cho phép | Cho phép |
| Cập nhật Hồ sơ cá nhân | Không cho phép | Cho phép | Cho phép |
| Cài đặt sở thích du lịch | Không cho phép | Cho phép | Cho phép |
| Quản lý Chuyến đi (CRUD) | Không cho phép | Cho phép | Cho phép |
| Chia sẻ chuyến đi (Link) | Không cho phép | Cho phép | Cho phép |
| Lập lịch trình bằng AI | Chỉ tạo thử 1 lần/ngày | Cho phép | Cho phép |
| Điều chỉnh lịch trình (Kéo thả) | Không cho phép | Cho phép | Cho phép |
| Quản lý chi tiêu chuyến đi | Không cho phép | Cho phép | Không cho phép |
| Xem Dashboard & Thống kê | Không cho phép | Cho phép | Cho phép |
| Quản trị hệ thống & Cấu hình | Không cho phép | Không cho phép | Cho phép |

### 2.5.2 Phân quyền dữ liệu
Bảng phân quyền dữ liệu quy định phạm vi tác động dữ liệu đối với từng đối tượng:

| Thực thể dữ liệu | Khách vãng lai (Guest) | Người dùng (User) | Quản trị viên (Admin) |
| :--- | :--- | :--- | :--- |
| **Tài khoản người dùng** | Không được xem | Được xem/sửa tài khoản của chính mình | Được xem/khóa tài khoản của tất cả |
| **Sở thích du lịch** | Không được xem | Được xem/sửa sở thích của chính mình | Được xem dữ liệu tổng hợp (thống kê) |
| **Chuyến đi (Trips)** | Chỉ được xem qua link chia sẻ | Toàn quyền (CRUD) đối với chuyến đi của mình | Được xem danh sách/xóa nếu vi phạm chính sách |
| **Lịch trình (Itineraries)** | Chỉ được xem qua link chia sẻ | Toàn quyền (CRUD) đối với lịch trình của mình | Được xem/quản lý bản mẫu chung |
| **Chi tiêu (Expenses)** | Không được xem | Toàn quyền (CRUD) đối với chi tiêu của mình | Không được quyền xem chi tiết cá nhân |

## 2.6 Site Map
Sơ đồ cấu trúc Website (Site Map) dưới đây thể hiện sơ đồ phân cấp điều hướng của hệ thống:

![Sơ đồ cấu trúc Website](images/sitemap_diagram.png)

## 2.7 Biểu đồ lớp UML (UML Class Diagram)
Biểu đồ lớp UML dưới đây thể hiện cấu trúc thiết kế hướng đối tượng của hệ thống, phân định rõ ràng lớp Giao diện / Điều khiển (Controllers) liên kết với lớp Dịch vụ nghiệp vụ (Services) và mô hình hóa cấu trúc thực thể dữ liệu lập trình (Entities) trong mã nguồn:

![Biểu đồ lớp UML](images/class_diagram.png)

## 2.8 Thiết kế cơ sở dữ liệu vật lý (Physical Database Schema)
Phần này đặc tả chi tiết cấu trúc cơ sở dữ liệu vật lý (Data Dictionary) của hệ thống AI Travel Planner phục vụ việc thiết kế và lập trình cơ sở dữ liệu SQL.

### 2.8.1 Bảng `users` (Tài khoản người dùng)
*   **Mô tả:** Lưu giữ thông tin định danh xác thực đăng nhập chính của người dùng.
*   **Khóa ngoại:** Không có.

| Tên trường (Column) | Kiểu dữ liệu (SQL Type) | Khóa (Key) | Thuộc tính (Properties) | Mô tả (Description) |
| :--- | :--- | :--- | :--- | :--- |
| `id` | INT | PK | AUTO_INCREMENT, NOT NULL | ID duy nhất tự sinh của người dùng. |
| `email` | VARCHAR(150) | - | NOT NULL, UNIQUE | Địa chỉ email dùng để đăng nhập. |
| `password_hash` | VARCHAR(255) | - | NOT NULL | Chuỗi mật khẩu đã băm (Bcrypt). |
| `status` | VARCHAR(20) | - | NOT NULL, DEFAULT 'Inactive' | Trạng thái tài khoản: 'Active', 'Inactive', 'Blocked'. |
| `created_at` | TIMESTAMP | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm tài khoản được khởi tạo. |

### 2.8.2 Bảng `user_profiles` (Hồ sơ cá nhân & Sở thích)
*   **Mô tả:** Lưu trữ thông tin cá nhân và cấu hình sở thích của người dùng để cá nhân hóa gợi ý lịch trình.
*   **Khóa ngoại:** `user_id` liên kết đến `users.id` (1-1 relationship).

| Tên trường (Column) | Kiểu dữ liệu (SQL Type) | Khóa (Key) | Thuộc tính (Properties) | Mô tả (Description) |
| :--- | :--- | :--- | :--- | :--- |
| `id` | INT | PK | AUTO_INCREMENT, NOT NULL | ID duy nhất của hồ sơ. |
| `user_id` | INT | FK | NOT NULL, UNIQUE | Khóa ngoại tham chiếu đến bảng `users(id)`. |
| `full_name` | VARCHAR(100) | - | NOT NULL | Họ và tên đầy đủ của người dùng. |
| `phone_number` | VARCHAR(15) | - | NULL | Số điện thoại liên hệ. |
| `avatar_url` | VARCHAR(255) | - | NULL | Đường dẫn URL lưu ảnh đại diện. |
| `preferences` | TEXT | - | NULL | Dữ liệu dạng chuỗi JSON lưu danh sách tag sở thích. |
| `default_budget` | DECIMAL(15,2) | - | NOT NULL, DEFAULT 0.00 | Ngân sách mặc định đề xuất mỗi ngày đi. |
| `preferred_currency`| VARCHAR(10) | - | NOT NULL, DEFAULT 'VND' | Đơn vị tiền tệ chính sử dụng (VND, USD). |

### 2.8.3 Bảng `trips` (Thông tin chuyến đi)
*   **Mô tả:** Lưu trữ thông tin tổng quát về hành trình chuyến đi do người dùng tạo lập.
*   **Khóa ngoại:** `user_id` liên kết đến `users.id` (1-n relationship).

| Tên trường (Column) | Kiểu dữ liệu (SQL Type) | Khóa (Key) | Thuộc tính (Properties) | Mô tả (Description) |
| :--- | :--- | :--- | :--- | :--- |
| `id` | INT | PK | AUTO_INCREMENT, NOT NULL | ID duy nhất định danh chuyến đi. |
| `user_id` | INT | FK | NOT NULL | Khóa ngoại tham chiếu đến bảng `users(id)`. |
| `title` | VARCHAR(150) | - | NOT NULL | Tiêu đề đặt cho chuyến đi. |
| `destination` | VARCHAR(255) | - | NOT NULL | Thành phố / Quốc gia điểm đến. |
| `start_date` | DATE | - | NOT NULL | Ngày bắt đầu hành trình chuyến đi. |
| `end_date` | DATE | - | NOT NULL | Ngày kết thúc hành trình chuyến đi. |
| `budget` | DECIMAL(15,2) | - | NOT NULL | Tổng ngân sách đã đặt ra cho chuyến đi. |
| `currency` | VARCHAR(10) | - | NOT NULL, DEFAULT 'VND' | Đơn vị tiền tệ của chuyến đi. |
| `status` | VARCHAR(20) | - | NOT NULL, DEFAULT 'Draft' | Trạng thái: 'Draft', 'Planning', 'Active', 'Completed', 'Archived'. |
| `created_at` | TIMESTAMP | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo chuyến đi trong hệ thống. |

### 2.8.4 Bảng `itineraries` (Lịch trình du lịch)
*   **Mô tả:** Lưu thông tin đầu lịch trình của một chuyến đi cụ thể.
*   **Khóa ngoại:** `trip_id` liên kết đến `trips.id` (1-1 relationship).

| Tên trường (Column) | Kiểu dữ liệu (SQL Type) | Khóa (Key) | Thuộc tính (Properties) | Mô tả (Description) |
| :--- | :--- | :--- | :--- | :--- |
| `id` | INT | PK | AUTO_INCREMENT, NOT NULL | ID lịch trình. |
| `trip_id` | INT | FK | NOT NULL, UNIQUE | Khóa ngoại tham chiếu đến bảng `trips(id)`. |
| `generated_by_ai` | TINYINT(1) | - | NOT NULL, DEFAULT 1 | Đánh dấu lịch trình do AI tạo (1) hay do người dùng tự thiết kế (0). |
| `created_at` | TIMESTAMP | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời gian tạo lịch trình. |

### 2.8.5 Bảng `itinerary_days` (Chi tiết ngày đi)
*   **Mô tả:** Đại diện cho các ngày diễn ra trong chuyến đi để phân chia hoạt động (Day 1, Day 2...).
*   **Khóa ngoại:** `itinerary_id` liên kết đến `itineraries.id` (1-n relationship).

| Tên trường (Column) | Kiểu dữ liệu (SQL Type) | Khóa (Key) | Thuộc tính (Properties) | Mô tả (Description) |
| :--- | :--- | :--- | :--- | :--- |
| `id` | INT | PK | AUTO_INCREMENT, NOT NULL | ID ngày đi. |
| `itinerary_id` | INT | FK | NOT NULL | Khóa ngoại tham chiếu đến bảng `itineraries(id)`. |
| `day_number` | INT | - | NOT NULL | Số ngày (ví dụ: 1 = Ngày 1, 2 = Ngày 2). |
| `date_value` | DATE | - | NOT NULL | Ngày lịch dương cụ thể của ngày này. |

### 2.8.6 Bảng `itinerary_activities` (Hoạt động chi tiết trong ngày)
*   **Mô tả:** Lưu các sự kiện, hoạt động và địa điểm tham quan chi tiết trong một ngày cụ thể.
*   **Khóa ngoại:** `itinerary_day_id` liên kết đến `itinerary_days.id` (1-n relationship).

| Tên trường (Column) | Kiểu dữ liệu (SQL Type) | Khóa (Key) | Thuộc tính (Properties) | Mô tả (Description) |
| :--- | :--- | :--- | :--- | :--- |
| `id` | INT | PK | AUTO_INCREMENT, NOT NULL | ID hoạt động. |
| `itinerary_day_id` | INT | FK | NOT NULL | Khóa ngoại tham chiếu đến bảng `itinerary_days(id)`. |
| `time_start` | VARCHAR(5) | - | NOT NULL | Thời gian bắt đầu (Ví dụ: '08:00', '14:30'). |
| `time_end` | VARCHAR(5) | - | NOT NULL | Thời gian kết thúc (Ví dụ: '10:00', '17:00'). |
| `location_name` | VARCHAR(255) | - | NOT NULL | Tên địa điểm, quán ăn, khách sạn. |
| `description` | TEXT | - | NULL | Mô tả nội dung hoạt động / ghi chú. |
| `cost_estimate` | DECIMAL(15,2) | - | NOT NULL, DEFAULT 0.00 | Chi phí ước lượng do AI đề xuất. |
| `sequence_order` | INT | - | NOT NULL | Thứ tự ưu tiên sắp xếp khi hiển thị / kéo thả. |

### 2.8.7 Bảng `expenses` (Giao dịch chi tiêu thực tế)
*   **Mô tả:** Ghi chép các chi phí thực tế phát sinh trong suốt hành trình chuyến đi của người dùng.
*   **Khóa ngoại:** `trip_id` liên kết đến `trips.id` (1-n relationship).

| Tên trường (Column) | Kiểu dữ liệu (SQL Type) | Khóa (Key) | Thuộc tính (Properties) | Mô tả (Description) |
| :--- | :--- | :--- | :--- | :--- |
| `id` | INT | PK | AUTO_INCREMENT, NOT NULL | ID duy nhất của khoản chi. |
| `trip_id` | INT | FK | NOT NULL | Khóa ngoại tham chiếu đến bảng `trips(id)`. |
| `amount` | DECIMAL(15,2) | - | NOT NULL | Số tiền thực tế chi trả. |
| `category` | VARCHAR(50) | - | NOT NULL | Phân loại: 'Food', 'Transport', 'Hotel', 'Ticket', 'Shopping', 'Other'. |
| `description` | VARCHAR(255) | - | NULL | Mô tả ghi chú ngắn (ví dụ: ăn trưa hải sản). |
| `expense_date` | DATE | - | NOT NULL | Ngày thực hiện giao dịch chi tiêu thực tế. |
| `created_at` | TIMESTAMP | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời gian ghi nhận bản ghi vào cơ sở dữ liệu. |

---

# PHẦN 3. CHỨC NĂNG

## 3.1 Authentication (Xác thực tài khoản)

### 3.1.1 Đặc tả Use Case
*   **Tên Use Case:** Đăng nhập hệ thống (User Login)
*   **Actor:** Registered User
*   **Tiền điều kiện:** Người dùng đã hoàn tất đăng ký tài khoản và tài khoản đang ở trạng thái hoạt động (Active).
*   **Hậu điều kiện:** Đăng nhập thành công, hệ thống cấp mã Token xác thực, lưu trữ phiên đăng nhập và chuyển hướng người dùng về trang Dashboard chính.
*   **Luồng chính:**
    1.  Người dùng nhấn nút "Đăng nhập" trên thanh điều hướng.
    2.  Hệ thống hiển thị Form đăng nhập.
    3.  Người dùng nhập địa chỉ Email và Mật khẩu đăng nhập.
    4.  Người dùng nhấn nút "Đăng nhập" trên form.
    5.  Hệ thống thực hiện kiểm tra tính hợp lệ và đối chiếu dữ liệu xác thực.
    6.  Hệ thống ghi nhận phiên làm việc hợp lệ và chuyển hướng người dùng tới trang Dashboard.
*   **Luồng thay thế:**
    *   *Đăng nhập nhanh qua bên thứ ba (SSO):* Tại bước 3, người dùng nhấn chọn biểu tượng "Đăng nhập bằng Google" hoặc "Đăng nhập bằng Facebook". Hệ thống chuyển hướng xác thực của bên thứ ba. Nhận phản hồi thành công và tự động đăng nhập vào hệ thống.
*   **Ngoại lệ:**
    *   *Sai thông tin xác thực:* Tại bước 5, hệ thống phát hiện Email hoặc Mật khẩu không chính xác. Hệ thống hiển thị thông báo lỗi "Email hoặc mật khẩu không chính xác" và giữ nguyên giao diện đăng nhập cho người dùng nhập lại.
    *   *Tài khoản chưa được kích hoạt:* Tại bước 5, tài khoản hợp lệ nhưng trạng thái là "Inactive". Hệ thống chuyển hướng người dùng sang trang Nhập mã kích hoạt OTP đã gửi qua email.

### 3.1.2 Sơ đồ luồng và Biểu đồ tuần tự
Quy trình xử lý logic và sơ đồ tương tác các lớp xử lý nghiệp vụ khi đăng nhập hệ thống:

#### Sơ đồ luồng đăng nhập (Flowchart):
![Sơ đồ luồng Authentication](images/flow_auth.png)

#### Biểu đồ tuần tự đăng nhập (UML Sequence Diagram):
![Biểu đồ tuần tự Authentication](images/seq_auth.png)

### 3.1.3 Giao diện (Mockup/Bố cục)
*   **Bố cục giao diện:**
    *   Sử dụng kiểu thiết kế hộp thẻ căn giữa màn hình (Centered Card Layout).
    *   Phía bên trái của thẻ hiển thị ảnh phong cảnh du lịch sống động kèm slogan của ứng dụng.
    *   Phía bên phải chứa form đăng nhập: Tiêu đề lớn "Chào mừng trở lại!", ô nhập Email (có placeholder), ô nhập Mật khẩu (có nút bật/tắt hiển thị mật khẩu bằng biểu tượng mắt).
    *   Bên dưới là nút bấm lớn "Đăng nhập" (màu sắc nổi bật).
    *   Liên kết "Quên mật khẩu?" đặt lệch phải bên dưới ô mật khẩu.
    *   Cuối form là khu vực đăng nhập bằng tài khoản mạng xã hội (Google, Facebook) hiển thị bằng các nút bấm dẹt dạng tròn, kèm dòng chữ liên kết chuyển sang trang Đăng ký: "Bạn chưa có tài khoản? Đăng ký ngay".

### 3.1.4 Mô tả chi tiết
*   **Business Rule:**
    *   Mật khẩu người dùng gửi lên bắt buộc phải được mã hóa truyền tải.
    *   Khi người dùng đăng nhập sai quá 5 lần liên tiếp, hệ thống sẽ tạm thời khóa chức năng đăng nhập của tài khoản đó trong vòng 15 phút.
*   **Validation:**
    *   *Email:* Bắt buộc nhập, phải tuân thủ đúng định dạng email chuẩn `[name]@[domain].[ext]`.
    *   *Mật khẩu:* Bắt buộc nhập, độ dài tối thiểu là 8 ký tự, bao gồm ít nhất 1 chữ hoa, 1 chữ thường và 1 ký tự số.
*   **Thông báo lỗi:**
    *   Để trống Email: "Email không được phép để trống."
    *   Email sai định dạng: "Địa chỉ email không đúng định dạng."
    *   Thông tin không chính xác: "Email hoặc mật khẩu không chính xác. Vui lòng kiểm tra lại."
    *   Khóa tài khoản: "Tài khoản của bạn đã bị khóa tạm thời 15 phút do đăng nhập sai nhiều lần."
*   **Điều kiện hoạt động:** Tài khoản phải có trường `status` bằng `Active` trong cơ sở dữ liệu.

---

## 3.2 User Profile (Hồ sơ người dùng & Sở thích)

### 3.2.1 Đặc tả Use Case
*   **Tên Use Case:** Cập nhật hồ sơ & thiết lập sở thích du lịch (Update Profile & Preferences)
*   **Actor:** Registered User
*   **Tiền điều kiện:** Người dùng đã đăng nhập thành công vào hệ thống.
*   **Hậu điều kiện:** Thông tin cá nhân và cài đặt sở thích mới được lưu trữ thành công vào cơ sở dữ liệu, đồng bộ hóa tham số lập kế hoạch AI.
*   **Luồng chính:**
    1.  Người dùng nhấn chọn ảnh đại diện ở góc phải màn hình và chọn "Hồ sơ cá nhân".
    2.  Hệ thống chuyển hướng tới giao diện quản lý Hồ sơ người dùng.
    3.  Người dùng thay đổi thông tin cá nhân (Họ tên, Số điện thoại) hoặc cập nhật các tùy chọn sở thích du lịch (nghỉ dưỡng, mạo hiểm, khám phá ẩm thực) và cài đặt ngân sách mặc định.
    4.  Người dùng nhấn nút "Lưu thay đổi".
    5.  Hệ thống tiến hành xác thực tính hợp lệ của dữ liệu nhập vào.
    6.  Hệ thống lưu lại các thay đổi vào cơ sở dữ liệu và hiển thị thông báo thành công.
*   **Luồng thay thế:**
    *   *Thay đổi ảnh đại diện:* Tại bước 3, người dùng nhấn vào ảnh đại diện hiện tại để mở hộp thoại tải ảnh mới từ thiết bị cá nhân. Hệ thống tự động kiểm tra định dạng và kích thước ảnh trước khi tải lên.
*   **Ngoại lệ:**
    *   *Dữ liệu nhập không hợp lệ:* Tại bước 5, hệ thống phát hiện số điện thoại chứa ký tự chữ hoặc độ dài không hợp lệ. Hệ thống hiển thị thông báo lỗi chi tiết bên dưới trường nhập liệu và dừng xử lý lưu dữ liệu.

### 3.2.2 Sơ đồ luồng và Biểu đồ tuần tự
Quy trình cập nhật hồ sơ và cơ chế lưu trữ dữ liệu người dùng:

#### Sơ đồ luồng cập nhật thông tin (Flowchart):
![Sơ đồ luồng User Profile](images/flow_profile.png)

#### Biểu đồ tuần tự cập nhật hồ sơ (UML Sequence Diagram):
![Biểu đồ tuần tự User Profile](images/seq_profile.png)

### 3.2.3 Giao diện (Mockup/Bố cục)
*   **Bố cục giao diện:**
    *   Thiết kế dạng bảng biểu chia làm hai khu vực (Two-column Sidebar Layout).
    *   Bên trái là thanh điều hướng phụ gồm: Thông tin cá nhân, Cài đặt sở thích, Đổi mật khẩu.
    *   Bên phải là nội dung hiển thị tương ứng của từng tab:
        *   *Tab thông tin cá nhân:* Gồm ảnh đại diện dạng tròn lớn có nút "Thay đổi ảnh", ô nhập Họ tên, ô nhập Số điện thoại, ô nhập Email (bị vô hiệu hóa không cho phép sửa trực tiếp).
        *   *Tab cài đặt sở thích:* Gồm các nút chọn dạng thẻ bấm (Toggle Cards) chứa hình ảnh nhỏ minh họa cho các loại hình du lịch (Nghỉ dưỡng, Mạo hiểm, Ẩm thực, Tìm hiểu lịch sử, Đi phượt). Dưới cùng là ô chọn Đơn vị tiền tệ mặc định (VND, USD) và ô nhập Ngân sách chi tiêu mặc định mỗi ngày.

### 3.2.4 Mô tả chi tiết
*   **Business Rule:**
    *   Địa chỉ Email đăng ký là duy nhất và không cho phép thay đổi trực tiếp từ màn hình hồ sơ để đảm bảo an toàn tài khoản.
    *   Sở thích du lịch được lưu trữ dưới dạng danh sách nhãn (tags) để cấu hình trực tiếp vào tham số Prompts gửi tới mô hình AI.
*   **Validation:**
    *   *Họ tên:* Bắt buộc nhập, độ dài tối đa 50 ký tự, không chứa ký tự đặc biệt.
    *   *Số điện thoại:* Chỉ chứa ký tự số, độ dài từ 10 đến 11 số.
    *   *Ngân sách mặc định:* Phải là số dương hoặc bằng 0.
*   **Thông báo lỗi:**
    *   Tên quá dài: "Họ tên không được vượt quá 50 ký tự."
    *   Số điện thoại không hợp lệ: "Số điện thoại chỉ bao gồm số và có độ dài 10-11 ký tự."
    *   Ngân sách âm: "Ngân sách mặc định không được là số âm."
*   **Điều kiện hoạt động:** Người dùng phải có phiên đăng nhập hợp lệ (Session/Token còn hiệu lực).

---

## 3.3 Trip Management (Quản lý chuyến đi)

### 3.3.1 Đặc tả Use Case
*   **Tên Use Case:** Tạo chuyến đi mới (Create New Trip)
*   **Actor:** Registered User
*   **Tiền điều kiện:** Người dùng đã đăng nhập thành công vào hệ thống.
*   **Hậu điều kiện:** Chuyến đi mới được tạo ở trạng thái Bản nháp (Draft), lưu trữ vào cơ sở dữ liệu và hiển thị trên màn hình danh sách chuyến đi.
*   **Luồng chính:**
    1.  Tại màn hình quản lý danh sách chuyến đi, người dùng nhấn nút "Tạo chuyến đi mới".
    2.  Hệ thống hiển thị hộp thoại nổi (Modal Dialog) yêu cầu nhập thông tin chuyến đi.
    3.  Người dùng nhập: Tên chuyến đi, Điểm đến, Ngày bắt đầu, Ngày kết thúc và Ngân sách chuyến đi.
    4.  Người dùng nhấn nút "Xác nhận tạo".
    5.  Hệ thống thực hiện kiểm tra tính hợp lệ của dữ liệu đầu vào.
    6.  Hệ thống lưu trữ chuyến đi mới với trạng thái ban đầu là "Draft" và đóng hộp thoại.
    7.  Hệ thống cập nhật lại danh sách hiển thị chuyến đi.
*   **Luồng thay thế:**
    *   *Hủy bỏ thao tác:* Tại bước 4, người dùng nhấn nút "Hủy" hoặc nhấn ra ngoài hộp thoại. Hệ thống đóng hộp thoại và không lưu trữ bất kỳ thông tin nào.
*   **Ngoại lệ:**
    *   *Ngày đi không hợp lệ:* Tại bước 5, ngày bắt đầu được chọn nhỏ hơn ngày hiện tại hoặc ngày kết thúc trước ngày bắt đầu. Hệ thống hiển thị thông báo lỗi "Ngày kết thúc không được nhỏ hơn ngày bắt đầu" và giữ nguyên dữ liệu đã nhập.

### 3.3.2 Sơ đồ luồng và Biểu đồ tuần tự
Quy trình và tương tác logic khi khởi tạo chuyến đi mới:

#### Sơ đồ luồng quản lý chuyến đi (Flowchart):
![Sơ đồ luồng Trip Management](images/flow_trip.png)

#### Biểu đồ tuần tự quản lý chuyến đi (UML Sequence Diagram):
![Biểu đồ tuần tự Trip Management](images/seq_trip.png)

### 3.3.3 Giao diện (Mockup/Bố cục)
*   **Bố cục giao diện:**
    *   Trang danh sách chuyến đi hiển thị các chuyến đi sắp tới theo dạng lưới (Grid View Card). Mỗi thẻ chuyến đi có một hình ảnh nền đặc trưng của địa điểm đến, tên chuyến đi, khoảng thời gian khởi hành, thanh phần trăm ngân sách chi tiêu và trạng thái chuyến đi (Draft, Planning, Active, Completed).
    *   Nút bấm nổi màu xanh lục "Tạo chuyến đi mới" nằm cố định ở góc trên bên phải trang.
    *   Hộp thoại Modal tạo chuyến đi sử dụng thiết kế 1 cột:
        *   Ô nhập Tên chuyến đi (ví dụ: Du hí Đà Nẵng hè 2026).
        *   Ô chọn Điểm đến hỗ trợ tự động gợi ý (Autocomplete Search).
        *   Hai ô chọn ngày đi và ngày về đặt song song ngang nhau sử dụng bộ lịch DatePicker.
        *   Ô nhập Ngân sách dự kiến và ô chọn đơn vị tiền tệ.
        *   Dưới cùng là nút "Tạo chuyến đi" và nút "Hủy".

### 3.3.4 Mô tả chi tiết
*   **Business Rule:**
    *   Một người dùng có thể sở hữu nhiều chuyến đi nhưng một chuyến đi chỉ thuộc về một người dùng duy nhất.
    *   Hệ thống tự động chuyển trạng thái của chuyến đi thành "Active" khi ngày hệ thống hiện tại chạm tới Ngày bắt đầu chuyến đi, và tự động chuyển sang "Completed" khi qua ngày kết thúc.
*   **Validation:**
    *   *Tên chuyến đi:* Không được để trống, độ dài từ 5 đến 100 ký tự.
    *   *Điểm đến:* Bắt buộc phải chọn một địa danh hợp lệ có sẵn trong hệ thống.
    *   *Ngày đi/về:* Không được để trống. Ngày kết thúc >= Ngày bắt đầu >= Ngày hiện tại.
    *   *Ngân sách chuyến đi:* Bắt buộc phải lớn hơn hoặc bằng 0.
*   **Thông báo lỗi:**
    *   Trùng ngày: "Ngày khởi hành phải lớn hơn hoặc bằng ngày hiện tại."
    *   Thời gian ngược: "Ngày kết thúc chuyến đi không được trước ngày bắt đầu."
    *   Tên quá ngắn: "Tên chuyến đi phải có độ dài tối thiểu 5 ký tự."
*   **Điều kiện hoạt động:** Người dùng sở hữu phiên đăng nhập hợp lệ.

---

## 3.4 AI Planner (Lập lịch trình bằng AI)

### 3.4.1 Đặc tả Use Case
*   **Tên Use Case:** Tự động tạo lịch trình bằng AI (Generate AI Itinerary)
*   **Actor:** Registered User, AI Engine (Secondary Actor)
*   **Tiền điều kiện:** Chuyến đi đã được khởi tạo và người dùng đang ở giao diện chi tiết chuyến đi đó.
*   **Hậu điều kiện:** Hệ thống nhận lịch trình đề xuất từ AI, hiển thị trực quan lộ trình chi tiết theo từng ngày và lưu tạm thời vào phiên làm việc.
*   **Luồng chính:**
    1.  Người dùng nhấn chọn tab "Lập lịch trình AI" trong trang chi tiết chuyến đi.
    2.  Hệ thống tự động điền các thông tin mặc định từ chuyến đi (Điểm đến, số ngày đi, ngân sách).
    3.  Người dùng có thể bổ sung các yêu cầu cụ thể hơn (ví dụ: đi du lịch cùng trẻ em, chỉ tham quan ngoài trời).
    4.  Người dùng nhấn nút "Tạo lịch trình bằng AI".
    5.  Hệ thống hiển thị màn hình chờ tải thông tin (Loading screen) và gửi yêu cầu cấu trúc hóa dữ liệu đến dịch vụ **AI Engine**.
    6.  **AI Engine** phân tích thông tin đầu vào và trả về cấu trúc dữ liệu lịch trình chi tiết (từng ngày, từng buổi sáng/chiều/tối, các địa điểm tham quan được sắp xếp hợp lý theo thứ tự địa lý).
    7.  Hệ thống xử lý cấu trúc dữ liệu và hiển thị lịch trình chi tiết lên màn hình cho người dùng kiểm tra.
*   **Luồng thay thế:**
    *   *Tạo lại lịch trình:* Nếu người dùng không hài lòng với kết quả đề xuất ban đầu, họ có thể bổ sung ghi chú yêu cầu mới (ví dụ: "giảm bớt hoạt động đi bộ", "tập trung vào ẩm thực hải sản") và nhấn nút "Tạo lại lịch trình". Hệ thống sẽ thực hiện lại từ bước 5.
*   **Ngoại lệ:**
    *   *Lỗi kết nối API AI:* Tại bước 6, nếu dịch vụ AI gặp sự cố không phản hồi hoặc hết hạn thời gian kết nối (timeout). Hệ thống hiển thị thông báo lỗi "Hệ thống AI đang bận, vui lòng thử lại sau" và khôi phục lại trạng thái giao diện trước khi gửi yêu cầu.

### 3.4.2 Sơ đồ luồng và Biểu đồ tuần tự
Luồng tương tác giữa Web Client, API Server, Database và dịch vụ AI bên ngoài:

#### Sơ đồ luồng lập lịch trình (Flowchart):
![Sơ đồ luồng AI Planner](images/flow_ai.png)

#### Biểu đồ tuần tự lập lịch trình (UML Sequence Diagram):
![Biểu đồ tuần tự AI Planner](images/seq_ai.png)

### 3.4.3 Giao diện (Mockup/Bố cục)
*   **Bố cục giao diện:**
    *   Sử dụng thiết kế hai phân vùng dọc màn hình (Split Panel Layout).
    *   *Bảng điều khiển bên trái (Width 60%):* Hiển thị lộ trình phân bổ theo từng ngày (Day 1, Day 2...). Mỗi ngày là một danh sách các hoạt động xếp chồng theo thứ tự thời gian. Mỗi hoạt động hiển thị: Khung giờ dự kiến, Tên địa điểm, Chi phí ước tính, Mô tả ngắn và nút xóa hoạt động (icon thùng rác). Các hoạt động có thể kéo thả để thay đổi vị trí.
    *   *Bảng hiển thị bên phải (Width 40%):* Bản đồ tương tác hiển thị vị trí các điểm tham quan trên lộ trình của ngày hiện tại dưới dạng các điểm đánh dấu (Markers) liên kết bằng đường vẽ nét đứt thể hiện hướng di chuyển.
    *   *Thanh công cụ phía trên:* Chứa nút "Hỏi AI tạo lại", nút "Thêm địa điểm thủ công" và nút lớn màu xanh lục "Lưu lịch trình".

### 3.4.4 Mô tả chi tiết
*   **Business Rule:**
    *   Các lịch trình do AI tạo ra chỉ được lưu tạm thời vào bộ nhớ đệm giao diện cho đến khi người dùng nhấn nút "Lưu lịch trình" để ghi nhận vĩnh viễn vào cơ sở dữ liệu.
    *   Lịch trình AI tạo ra không được vượt quá số ngày đi thực tế đã thiết lập cho chuyến đi đó.
*   **Validation:**
    *   *Số ngày chuyến đi:* Phải nằm trong giới hạn từ 1 đến 30 ngày để đảm bảo hiệu năng xử lý của mô hình ngôn ngữ lớn.
    *   *Điểm đến:* Phải là điểm đến được xác định rõ ràng, không chấp nhận nhập thông tin chung chung không rõ địa danh.
*   **Thông báo lỗi:**
    *   Thời gian vượt giới hạn: "Hệ thống chỉ hỗ trợ lập lịch trình AI cho chuyến đi dưới 30 ngày."
    *   Lỗi API AI: "Không thể kết nối với dịch vụ AI. Vui lòng kiểm tra kết nối mạng và thử lại."
*   **Điều kiện hoạt động:** Người dùng phải có quyền sở hữu đối với chuyến đi yêu cầu lập lịch trình.

---

## 3.5 Expense Management (Quản lý chi tiêu chuyến đi)

### 3.5.1 Đặc tả Use Case
*   **Tên Use Case:** Thêm khoản chi tiêu mới (Add Expense)
*   **Actor:** Registered User
*   **Tiền điều kiện:** Chuyến đi đang ở trạng thái hoạt động (Active) hoặc đang lập kế hoạch (Planning), và người dùng đang ở giao diện Quản lý chi tiêu của chuyến đi đó.
*   **Hậu điều kiện:** Khoản chi tiêu mới được ghi nhận vào chuyến đi, tổng số tiền chi tiêu thực tế được tính toán lại và cập nhật lên biểu đồ theo dõi ngân sách.
*   **Luồng chính:**
    1.  Người dùng truy cập vào tab "Quản lý chi tiêu" trong giao diện chi tiết chuyến đi.
    2.  Hệ thống hiển thị bảng tổng quan ngân sách và danh sách các khoản chi tiêu hiện tại.
    3.  Người dùng nhấn nút "Thêm chi tiêu".
    4.  Hệ thống mở Modal nhập thông tin chi tiêu mới.
    5.  Người dùng nhập số tiền chi, chọn Danh mục chi tiêu (Ăn uống, Di chuyển, Vé tham quan...) và điền ghi chú ngắn gọn.
    6.  Người dùng nhấn nút "Ghi nhận".
    7.  Hệ thống xác thực tính hợp lệ của dữ liệu chi tiêu.
    8.  Hệ thống ghi nhận khoản chi tiêu vào cơ sở dữ liệu, tự động tính toán lại số dư ngân sách thực tế và cập nhật hiển thị giao diện.
*   **Luồng thay thế:**
    *   *Xóa khoản chi tiêu:* Tại bước 3, người dùng có thể chọn một khoản chi tiêu cũ trong bảng danh sách và nhấn nút "Xóa". Hệ thống hiển thị thông báo xác nhận. Khi người dùng đồng ý, hệ thống xóa khoản chi tiêu đó và tính toán lại ngân sách.
*   **Ngoại lệ:**
    *   *Chi phí thực tế vượt ngân sách chuyến đi:* Tại bước 8, nếu tổng chi tiêu thực tế sau khi thêm khoản mới vượt quá ngân sách thiết lập cho chuyến đi, hệ thống sẽ thực hiện ghi nhận bình thường nhưng đồng thời kích hoạt cảnh báo đỏ "Vượt ngân sách chuyến đi" trên màn hình Dashboard và giao diện chi tiêu.

### 3.5.2 Sơ đồ luồng và Biểu đồ tuần tự
Quy trình xử lý giao dịch chi tiêu thực tế và cơ chế tính toán số dư ngân sách:

#### Sơ đồ luồng quản lý chi tiêu (Flowchart):
![Sơ đồ luồng Expense Management](images/flow_expense.png)

#### Biểu đồ tuần tự quản lý chi tiêu (UML Sequence Diagram):
![Biểu đồ tuần tự Expense Management](images/seq_expense.png)

### 3.5.3 Giao diện (Mockup/Bố cục)
*   **Bố cục giao diện:**
    *   Phần trên cùng của trang hiển thị Widget Hạn mức tài chính gồm:
        *   Tổng ngân sách ban đầu (bên trái), Tổng chi tiêu thực tế (ở giữa) và Số tiền còn lại (bên phải).
        *   Một thanh tiến trình (Progress Bar) lớn nằm ngang. Thanh này có màu xanh lục nếu chi tiêu thực tế < 80% ngân sách, chuyển sang màu vàng cam từ 80% - 99%, và chuyển thành màu đỏ nhấp nháy nếu chi tiêu thực tế >= 100% ngân sách chuyến đi.
    *   Phần dưới cùng chia làm 2 khu vực:
        *   *Bên trái:* Bảng danh sách chi tiêu (Cột: Ngày chi, Số tiền, Danh mục, Ghi chú, Hành động). Cuối bảng có nút "Thêm chi tiêu".
        *   *Bên phải:* Biểu đồ tròn thể hiện cơ cấu chi tiêu thực tế theo phần trăm danh mục giúp người dùng có cái nhìn tổng quan trực quan ngay lập tức.

### 3.5.4 Mô tả chi tiết
*   **Business Rule:**
    *   Each khoản chi tiêu bắt buộc phải liên kết trực tiếp với duy nhất một chuyến đi trong cơ sở dữ liệu.
    *   Đơn vị tiền tệ của khoản chi phải tự động đồng bộ theo đơn vị tiền tệ chính của chuyến đi để tránh sai lệch số học.
*   **Validation:**
    *   *Số tiền chi tiêu:* Bắt buộc nhập, phải là số dương lớn hơn 0.
    *   *Danh mục chi tiêu:* Bắt buộc chọn một trong các danh mục định sẵn (Ăn uống, Di chuyển, Lưu trú, Vé tham quan, Mua sắm, Chi phí khác).
*   **Thông báo lỗi:**
    *   Số tiền không hợp lệ: "Số tiền chi tiêu phải lớn hơn 0."
    *   Để trống danh mục: "Vui lòng chọn danh mục chi tiêu phù hợp."
*   **Điều kiện hoạt động:** Chuyến đi không ở trạng thái "Archived".

---

## 3.6 Dashboard & Statistics (Bảng điều khiển & Thống kê)

### 3.6.1 Đặc tả Use Case
*   **Tên Use Case:** Xem báo cáo thống kê tổng kết chuyến đi (View Dashboard & Statistics)
*   **Actor:** Registered User
*   **Tiền điều kiện:** Người dùng đã đăng nhập và đã có ít nhất một chuyến đi được tạo trong hệ thống.
*   **Hậu điều kiện:** Hệ thống truy vấn và hiển thị thành công toàn bộ dữ liệu thống kê, biểu đồ phân tích chi tiêu và đếm ngược hành trình.
*   **Luồng chính:**
    1.  Sau khi đăng nhập thành công hoặc khi nhấn chọn biểu tượng "Dashboard" trên thanh menu chính.
    2.  Hệ thống xác định danh tính tài khoản người dùng và gọi các hàm tính toán dữ liệu thống kê liên quan.
    3.  Hệ thống hiển thị màn hình Dashboard gồm các cấu phần biểu đồ cột, biểu đồ tròn và danh sách tóm tắt chuyến đi.
    4.  Người dùng xem các chỉ số tài chính, phân loại chi tiêu và lịch trình chuyến đi sắp tới.
*   **Luồng thay thế:**
    *   *Bộ lọc thời gian:* Người dùng thay đổi bộ lọc hiển thị (ví dụ: thống kê theo tháng, theo năm, hoặc theo từng chuyến đi riêng biệt). Hệ thống tính toán lại và vẽ lại các biểu đồ tương ứng.
*   **Ngoại lệ:**
    *   *Không có dữ liệu hiển thị:* Nếu tài khoản mới chưa có bất kỳ chuyến đi nào. Hệ thống sẽ hiển thị một trang trống kèm thông điệp hướng dẫn thân thiện: "Bạn chưa có chuyến đi nào được tạo. Hãy nhấn nút dưới đây để tạo chuyến đi đầu tiên bằng AI!" kèm nút CTA lớn.

### 3.6.2 Sơ đồ luồng và Biểu đồ tuần tự
Quy trình nạp và tổng hợp dữ liệu vẽ biểu đồ thống kê Dashboard:

#### Sơ đồ luồng Dashboard (Flowchart):
![Sơ đồ luồng Dashboard](images/flow_dashboard.png)

#### Biểu đồ tuần tự Dashboard (UML Sequence Diagram):
![Biểu đồ tuần tự Dashboard](images/seq_dashboard.png)

### 3.6.3 Giao diện (Mockup/Bố cục)
*   **Bố cục giao diện:**
    *   Thiết kế dạng Lưới thông minh (Responsive Grid Layout) gồm 4 khu vực Widget chính:
        1.  *Widget 1 (Góc trên bên trái - Cột dọc):* Danh sách chuyến đi sắp tới gần nhất, hiển thị đồng hồ đếm ngược (ví dụ: "Đà Nẵng của bạn sẽ bắt đầu trong 3 ngày nữa") kèm theo danh sách các công việc cần chuẩn bị (Packing checklist).
        2.  *Widget 2 (Góc trên bên phải - Dòng ngang):* 3 hộp chỉ số tài chính tổng hợp (KPI Cards): Tổng số tiền đã chi tiêu du lịch trong năm, số lượng địa điểm đã đi qua và tỷ lệ phần trăm tiết kiệm được.
        3.  *Widget 3 (Góc dưới bên trái):* Biểu đồ tròn hiển thị cơ cấu chi tiêu thực tế theo tỷ lệ phần trăm của từng danh mục (Ăn uống, Di chuyển, Vé tham quan...).
        4.  *Widget 4 (Góc dưới bên phải):* Biểu đồ cột hiển thị mức độ chi tiêu thực tế hàng ngày đối chiếu với ngân sách mục tiêu nhằm giúp người dùng phát hiện những ngày có biến động chi tiêu lớn nhất.

### 3.6.4 Mô tả chi tiết
*   **Business Rule:**
    *   Tất cả các biểu đồ thống kê phải cập nhật số liệu theo thời gian thực (Real-time update) ngay khi người dùng thêm mới, chỉnh sửa hoặc xóa bất kỳ khoản chi tiêu nào trong mô-đun Expense Management.
    *   Màn hình Dashboard mặc định sẽ tự động lấy dữ liệu của chuyến đi hoạt động gần nhất (Active Trip) để hiển thị báo cáo chi tiết.
*   **Validation:** Không có dữ liệu đầu vào trực tiếp từ người dùng trên giao diện Dashboard (chỉ hiển thị dữ liệu dạng Read-only).
*   **Thông báo lỗi:** Không có.
*   **Điều kiện hoạt động:** Có kết nối internet ổn định để tải các thư viện vẽ biểu đồ.

---

# PHẦN 4. COMPONENT DÙNG CHUNG, THÔNG BÁO, CẢNH BÁO VÀ KIỂM THỬ

## 4.1 Component dùng chung
Các thành phần giao diện dùng chung dưới đây được chuẩn hóa trong toàn bộ hệ thống để đảm bảo tính nhất quán về mặt UI/UX:

*   **Button (Nút bấm):**
    *   *Primary Button (Nút chính):* Nền màu xanh lục thương hiệu, chữ trắng viết hoa nhẹ, bo góc 6px. Dùng cho các hành động chốt như: Đăng nhập, Tạo chuyến đi, Lưu lịch trình.
    *   *Secondary Button (Nút phụ):* Nền trắng, viền xám nhạt, chữ màu xanh lục thương hiệu. Dùng cho các hành động phụ hoặc hủy bỏ: Hủy, Tạo lại lịch trình.
    *   *Danger Button (Nút nguy hiểm):* Nền đỏ, chữ trắng. Dùng cho các hành động xóa dữ liệu: Xóa chuyến đi, Xóa chi tiêu.
    *   *Disabled Button (Nút vô hiệu hóa):* Nền xám nhạt, chữ xám đậm. Dùng khi form chưa điền đủ thông tin hợp lệ.
*   **Textbox (Ô nhập liệu):**
    *   Viền ngoài màu xám nhạt, bo góc 4px. Khi người dùng click chọn (focus), viền chuyển sang màu xanh lục thương hiệu.
    *   Hỗ trợ hiển thị biểu tượng thông báo lỗi (màu đỏ) ở góc phải ô nhập liệu nếu phát sinh lỗi kiểm tra dữ liệu (validation error).
*   **DatePicker (Bộ chọn ngày):**
    *   Hiển thị bảng lịch tương tác trực quan khi click chọn. Hỗ trợ bôi đậm khoảng thời gian đã chọn (từ ngày đi đến ngày về).
    *   Vô hiệu hóa toàn bộ các ngày trong quá khứ nhỏ hơn ngày hiện tại khi tạo chuyến đi mới.
*   **Dropdown (Menu thả xuống):**
    *   Cho phép lựa chọn các phần tử định sẵn trong danh sách. Có hỗ trợ ô tìm kiếm nhanh (Search Filter) bên trong dropdown đối với danh mục có số lượng phần tử lớn.
*   **Modal (Hộp thoại nổi):**
    *   Xuất hiện đè lên giao diện chính, làm mờ nền phía sau (backdrop). Bắt buộc phải chứa tiêu đề, nút đóng ở góc trên bên phải (icon X) và các nút hành động rõ ràng dưới chân Modal.
*   **Notification (Thông báo nổi - Toast):**
    *   Xuất hiện ở góc trên bên phải màn hình dưới dạng thẻ nhỏ tự động ẩn sau 3 giây.
    *   Có 3 loại Toast chính: Thành công (màu xanh lá), Thất bại/Lỗi (màu đỏ) và Thông tin (màu xanh dương).
*   **Loading (Hiệu ứng tải dữ liệu):**
    *   *Spinner:* Vòng tròn quay đều hiển thị cho các tác vụ tải dữ liệu nhanh dưới 3 giây.
    *   *Skeleton Loading:* Hiển thị khung giao diện giả (màu xám nhạt chuyển động) để người dùng có cảm giác dữ liệu đang dần xuất hiện. Áp dụng cho trang Dashboard và chi tiết chuyến đi.
*   **Progress Bar (Thanh tiến trình):**
    *   Hiển thị tỷ lệ ngân sách chi tiêu, có thuộc tính đổi màu tự động theo mức độ sử dụng ngân sách để cảnh báo thị giác cho người dùng.

## 4.2 Thông báo hệ thống (System Messages)
Danh sách các thông báo phản hồi từ hệ thống được chuẩn hóa để hiển thị cho người dùng:

| Mã số thông báo | Tên thông báo | Nội dung hiển thị | Kênh hiển thị |
| :--- | :--- | :--- | :--- |
| **MSG-001** | Đăng nhập thành công | "Chào mừng bạn quay trở lại với AI Travel Planner!" | Toast (Thành công) |
| **MSG-002** | Đăng ký thành công | "Đăng ký tài khoản thành công! Vui lòng kiểm tra hộp thư email để nhận mã OTP kích hoạt tài khoản." | Trang đăng ký / Modal |
| **MSG-003** | Tạo chuyến đi thành công | "Chuyến đi [Tên chuyến đi] đã được khởi tạo thành công." | Toast (Thành công) |
| **MSG-004** | Cập nhật hồ sơ thành công | "Cập nhật thông tin hồ sơ cá nhân và sở thích thành công." | Toast (Thành công) |
| **MSG-005** | Lưu lịch trình thành công | "Đã lưu trữ toàn bộ lịch trình chuyến đi vào cơ sở dữ liệu." | Toast (Thành công) |
| **MSG-006** | Thêm chi tiêu thành công | "Ghi nhận khoản chi tiêu mới thành công." | Toast (Thành công) |
| **MSG-007** | Gọi AI thành công | "AI đã thiết kế xong lịch trình tối ưu của bạn!" | Toast (Thành công) |

## 4.3 Cảnh báo hệ thống (System Warnings)
Danh sách các cảnh báo bảo mật, tài chính và hệ thống hiển thị khi có sự cố hoặc vượt hạn mức:

| Mã số cảnh báo | Tên cảnh báo | Nội dung hiển thị | Kênh hiển thị |
| :--- | :--- | :--- | :--- |
| **WRN-001** | Thiếu thông tin bắt buộc | "Vui lòng điền đầy đủ các thông tin bắt buộc trước khi tiếp tục." | Banner lỗi form |
| **WRN-002** | Vượt ngân sách danh mục | "Cảnh báo: Khoản chi tiêu này khiến danh mục [Tên danh mục] vượt quá hạn mức ngân sách thiết lập!" | Modal / Dashboard |
| **WRN-003** | Vượt tổng ngân sách chuyến đi | "Cảnh báo nguy hiểm: Tổng chi tiêu thực tế đã vượt quá tổng ngân sách chuyến đi ban đầu!" | Banner đỏ trên Dashboard |
| **WRN-004** | Phiên đăng nhập hết hạn | "Phiên đăng nhập của bạn đã hết hạn. Vui lòng đăng nhập lại để tiếp tục sử dụng." | Modal khóa màn hình |
| **WRN-005** | Không có quyền truy cập | "Bạn không có quyền truy cập hoặc chỉnh sửa tài nguyên dữ liệu này." | Trang lỗi 403 / Banner |
| **WRN-006** | Xác nhận xóa dữ liệu | "Bạn có chắc chắn muốn xóa chuyến đi này? Toàn bộ lịch trình và dữ liệu chi tiêu liên quan sẽ bị xóa vĩnh viễn và không thể khôi phục lại." | Modal xác nhận (Danger) |

## 4.4 Kịch bản kiểm thử chi tiết (Test Cases)
Phần này xây dựng hệ thống các ca kiểm thử (Test Cases) định lượng làm cơ sở kiểm thử hộp đen (Black-box testing) cho hệ thống trước khi triển khai.

### 4.4.1 Kịch bản xác thực tài khoản (Authentication)
*   **TC-01: Đăng nhập thành công với thông tin hợp lệ**
    *   *Tiền điều kiện:* Người dùng có tài khoản `test@example.com` với mật khẩu `P@ssword123` ở trạng thái Active.
    *   *Các bước thực hiện:*
        1.  Truy cập trang đăng nhập.
        2.  Nhập Email: `test@example.com`.
        3.  Nhập Mật khẩu: `P@ssword123`.
        4.  Nhấn nút "Đăng nhập".
    *   *Kết quả mong đợi:* Hệ thống chuyển hướng người dùng về trang Dashboard, hiển thị Toast thông báo thành công: "Chào mừng bạn quay trở lại với AI Travel Planner!" (Mã: MSG-001).
*   **TC-02: Đăng nhập thất bại do nhập sai mật khẩu**
    *   *Tiền điều kiện:* Tài khoản `test@example.com` tồn tại trong hệ thống.
    *   *Các bước thực hiện:*
        1.  Truy cập trang đăng nhập.
        2.  Nhập Email: `test@example.com`.
        3.  Nhập Mật khẩu: `WrongPassword1`.
        4.  Nhấn nút "Đăng nhập".
    *   *Kết quả mong đợi:* Hệ thống không đăng nhập, hiển thị thông báo lỗi: "Email hoặc mật khẩu không chính xác. Vui lòng kiểm tra lại." (Mã: WRN-005) bên dưới form nhập liệu.

### 4.4.2 Kịch bản quản lý chuyến đi (Trip Management)
*   **TC-03: Tạo chuyến đi thất bại do chọn ngày về trước ngày đi**
    *   *Tiền điều kiện:* Người dùng đã đăng nhập thành công.
    *   *Các bước thực hiện:*
        1.  Nhấn nút "Tạo chuyến đi mới".
        2.  Nhập Tên chuyến đi: "Du lịch Đà Lạt".
        3.  Chọn Điểm đến: "Đà Lạt, Lâm Đồng".
        4.  Chọn Ngày bắt đầu: `15/07/2026`.
        5.  Chọn Ngày kết thúc: `10/07/2026` (Nhỏ hơn ngày bắt đầu).
        6.  Nhấn nút "Xác nhận tạo".
    *   *Kết quả mong đợi:* Hệ thống chặn hành động tạo, hiển thị thông báo lỗi: "Ngày kết thúc chuyến đi không được trước ngày bắt đầu." ngay bên dưới bộ chọn ngày.

### 4.4.3 Kịch bản lập lộ trình bằng AI (AI Planner)
*   **TC-04: Gọi AI sinh lộ trình 3 ngày thành công**
    *   *Tiền điều kiện:* Đã tạo chuyến đi "Khám phá Hà Nội" thời gian 3 ngày, người dùng đang ở tab "Lập lịch trình AI".
    *   *Các bước thực hiện:*
        1.  Chọn các sở thích đặc thù: 'Ẩm thực', 'Di tích lịch sử'.
        2.  Nhấn nút "Tạo lịch trình bằng AI".
    *   *Kết quả mong đợi:* Hệ thống hiển thị Skeleton Loading và thông điệp: "AI đang thiết kế lộ trình tối ưu cho bạn..." (Mã: MSG-006). Sau tối đa 15 giây, hiển thị bảng hoạt động chi tiết cho Ngày 1, Ngày 2, Ngày 3, đồng thời vẽ đường nét đứt nối các điểm Marker trên bản đồ bên phải.

### 4.4.4 Kịch bản quản lý chi tiêu (Expense Management)
*   **TC-05: Ghi nhận chi tiêu thực tế vượt ngân sách chuyến đi**
    *   *Tiền điều kiện:* Chuyến đi "Hạ Long" có tổng ngân sách là 5,000,000 VND. Số tiền đã chi thực tế trước đó là 4,500,000 VND.
    *   *Các bước thực hiện:*
        1.  Mở màn hình Quản lý chi tiêu chuyến đi Hạ Long.
        2.  Nhấn nút "Thêm chi tiêu".
        3.  Nhập Số tiền: `800,000` VND.
        4.  Chọn Danh mục: "Ăn uống".
        5.  Nhấn nút "Ghi nhận".
    *   *Kết quả mong đợi:* Khoản chi được ghi nhận thành công vào bảng dữ liệu. Thanh Progress Bar chuyển ngay lập tức sang màu đỏ nhấp nháy, hiển thị thông báo cảnh báo: "Cảnh báo nguy hiểm: Tổng chi tiêu thực tế đã vượt quá tổng ngân sách chuyến đi ban đầu!" (Mã: WRN-003).

## 4.5 Yêu cầu phi chức năng và Bảo mật hệ thống

### 4.5.1 Bảo mật hệ thống (Security Requirements)
*   **Mã hóa dữ liệu mật khẩu:** Hệ thống bắt buộc phải băm (hash) mật khẩu của người dùng bằng thuật toán **BCrypt** với số vòng băm muối (salt rounds) tối thiểu là 10 trước khi ghi nhận vào cơ sở dữ liệu. Nghiêm cấm lưu trữ mật khẩu dưới dạng văn bản thô (Plain Text).
*   **Bảo vệ chống tấn công CSRF (Cross-Site Request Forgery):** Hệ thống tích hợp cơ chế sinh mã **XSRF-TOKEN** cho mỗi phiên đăng nhập của người dùng. Các API thuộc nhóm thay đổi dữ liệu (POST, PUT, DELETE) bắt buộc phải kiểm tra tính hợp lệ của mã token gửi kèm trong HTTP Header để chặn các yêu cầu giả mạo từ trang web lạ.
*   **Bảo vệ chống tấn công XSS (Cross-Site Scripting):** 
    *   Toàn bộ dữ liệu nhập vào từ người dùng (Input Sanitization) phải được lọc bỏ các thẻ script HTML nguy hiểm trước khi ghi nhận vào DB.
    *   Khi hiển thị dữ liệu ra màn hình HTML, hệ thống phải thực hiện chuyển đổi ký tự đặc biệt (HTML Entity Encoding) như chuyển `<` thành `&lt;`, `>` thành `&gt;`.
*   **Cơ chế phân quyền JWT (JSON Web Token):** Phiên làm việc sử dụng token JWT tự sinh sau đăng nhập. Mã token phải chứa chữ ký bảo mật ở Server, lưu trữ an toàn ở Client (LocalStorage) và có thời gian hết hạn cố định là **24 giờ**.

### 4.5.2 Yêu cầu phi chức năng (Non-Functional Requirements)
*   **Hiệu năng & Thời gian phản hồi (Performance):**
    *   Thời gian phản hồi (Response Time) đối với các tác vụ truy vấn thông thường của hệ thống (tải trang, truy vấn dữ liệu chuyến đi, thêm chi tiêu) phải đạt mức dưới **2 giây** với băng thông mạng thông thường.
    *   Tác vụ gọi dịch vụ AI sinh lịch trình tự động phải hoàn tất xử lý và hiển thị kết quả cho người dùng trong vòng tối đa **15 giây**.
*   **Độ sẵn sàng (Reliability):**
    *   Độ sẵn sàng của hệ thống đạt chỉ số **Uptime >= 99.9%** (Không gián đoạn hoạt động quá 8.76 giờ trong một năm).
    *   Hệ thống cơ sở dữ liệu được cấu hình tự động sao lưu định kỳ (Daily Database Backup) vào lúc 02:00 sáng hàng ngày để đề phòng sự cố mất dữ liệu vật lý.
*   **Khả năng tương thích (Compatibility & Usability):** Giao diện ứng dụng phải tương thích hoàn toàn và hoạt động ổn định trên các trình duyệt phổ biến hiện nay (Google Chrome, Apple Safari, Mozilla Firefox, Microsoft Edge) và hỗ trợ co giãn giao diện hiển thị mượt mà trên thiết bị di động (Responsive Mobile Web).
