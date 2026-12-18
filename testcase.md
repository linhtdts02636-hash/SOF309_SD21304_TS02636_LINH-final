# Danh sách Test Case — Pet Spa Mini (SOF309)

## 1. Bảng tổng hợp
| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Kết quả chạy thực tế |
| :--- | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | 16 TC (37 invocations) | 36 Pass, 1 Fail (`TC_JU_15` — Seeded Bug #1) |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | 12 TC (6 `smoke`, 6 `regression`) | `smoke`: 5 Pass, 1 Fail; Full: 11 Pass, 1 Fail (`TC_NG_12` — Seeded Bug #2) |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | 9 TC | 8 Pass, 1 Fail (`TC_SE_08` — Seeded Bug #3) |
| **Tổng cộng** | **≥ 28** | **37 TC (58 executions)** | **55 Pass, 3 Fail (phát hiện đủ 3 Seeded Bugs)** |

---

## 2. JUnit 5 Test Cases (`AuthService`, `PackageService`, `SpaBillService`)

| ID | Tên Test Case | Loại / Độ ưu tiên | Điều kiện trước & Dữ liệu đầu vào | Kết quả mong đợi (Expected Result) | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Đăng nhập thành công với tài khoản hợp lệ | Functional / High | `DataStore.reset()`. `username="admin"`, `password="Admin123"` (và `"staff"` / `"Staff123"`, `" admin "`) | Trả về `User` khác `null`, đúng `username` và `role` (`ADMIN` / `USER`) | Trả về đúng `User` và `role` cho cả 3 bộ dữ liệu | **Pass** |
| TC_JU_02 | Đăng nhập thất bại khi sai mật khẩu hoặc không tồn tại | Negative / High | `DataStore.reset()`. `("admin", "Wrong123")`, `("unknownUser", "Admin123")`, `("staff", "staff123")` | Trả về `null` | Trả về `null` ở cả 3 trường hợp | **Pass** |
| TC_JU_03 | Đăng nhập thất bại khi input null hoặc rỗng | Boundary / Medium | `DataStore.reset()`. `(null, "Admin123")`, `("", "Admin123")`, `("   ", "Admin123")`, `("admin", null)`, `("admin", "")` | Trả về `null` | Trả về `null` cho toàn bộ tổ hợp | **Pass** |
| TC_JU_04 | Đăng nhập tài khoản bị khóa | Negative / High | `DataStore.reset()`. `username="locked"`, `password="Locked123"` (`active=false`) | Ném `IllegalStateException` chứa thông báo tài khoản bị khóa | Ném `IllegalStateException("Tài khoản đã bị khóa")` | **Pass** |
| TC_JU_05 | Kiểm tra quy tắc mật khẩu (`isValidPassword`) tại các giá trị biên | BVA / High | Hợp lệ: 6 & 32 ký tự; Không hợp lệ: `null`, `""`, 5 ký tự, 33 ký tự, có khoảng trắng, thiếu số, thiếu chữ | `true` cho biên hợp lệ (6..32); `false` cho các case lỗi | 2 case hợp lệ trả `true`, 7 case lỗi trả `false` | **Pass** |
| TC_JU_06 | Đăng ký tài khoản mới thành công | Functional / High | `DataStore.reset()`. `username=" new_user01 "`, `email=" new01@petspa.vn "`, `password="Pass1234"`, `confirmPassword="Pass1234"` | Trả về `User` mới có `id > 0`, `role="USER"`, `active=true`; lưu trong `DataStore` | Tạo `User` thành công, lưu vào `DataStore` | **Pass** |
| TC_JU_07 | Đăng ký thất bại khi username/email không hợp lệ hoặc trùng lặp | Negative / High | `DataStore.reset()`. Username `<3`, ký tự lạ, trùng `"admin"`; Email sai định dạng, trùng `"admin@petspa.vn"`; `confirmPassword` lệch | Ném `IllegalArgumentException` tương ứng cho từng trường hợp | Ném `IllegalArgumentException` ở cả 6 trường hợp | **Pass** |
| TC_JU_08 | Tạo gói mới thành công và chuẩn hóa mã gói | Functional / High | `DataStore.reset()`. `code=" pk-099 "`, `name="  Tắm Thư Giãn  "`, `basePrice=250000`, `dailySlots=15`, `petType=" Chó "` | Trả về `PetPackage` với `code="PK-099"`, `name="Tắm Thư Giãn"`, `petType="Chó"` | Chuẩn hóa và lưu thành công | **Pass** |
| TC_JU_09 | Tạo gói thất bại khi mã gói không hợp lệ hoặc trùng không phân biệt hoa thường | Negative / High | `DataStore.reset()`. `code="pk-001"`, `"PK"`, `"PK_001"`, `""`, `"   "`, 16 ký tự | Ném `IllegalArgumentException` | Ném `IllegalArgumentException` cho cả 6 input | **Pass** |
| TC_JU_10 | Kiểm tra giá trị biên `basePrice`, `dailySlots`, `name`, `petType` khi tạo gói | BVA / High | Biên hợp lệ: `basePrice=1`, `20_000_000`, `dailySlots=0`, `100`, `name` 2 & 100 ký tự, `petType` 2 & 40 ký tự. Biên lỗi ngoài khoảng | Hợp lệ tạo thành công; ngoài biên ném `IllegalArgumentException` | Biên hợp lệ tạo thành công; 6 biên lỗi đều ném `IllegalArgumentException` | **Pass** |
| TC_JU_11 | Cập nhật gói giữ nguyên mã cũ và cập nhật thất bại khi ID không tồn tại | Functional & Negative / Medium | `DataStore.reset()`. Update `id=1` giữ nguyên `code="PK-001"`; update `id=9999` | Update `id=1` thành công; `id=9999` ném `IllegalArgumentException` | `id=1` cập nhật đúng; `id=9999` ném `IllegalArgumentException` | **Pass** |
| TC_JU_12 | Tìm kiếm và xóa gói chăm sóc | Functional & Negative / Medium | `DataStore.reset()`. `search(null)`, `search("   ")`, `search("mèo")`, xóa `id=1`, xóa `id=9999` | `search` rỗng trả 5 gói; `"mèo"` lọc đúng; xóa `id=1` thành công; `id=9999` ném ngoại lệ | Đúng toàn bộ hành vi tìm kiếm và xóa | **Pass** |
| TC_JU_13 | Tính hóa đơn Spa theo bậc giảm giá nhóm (1, 2–4, 5–20 bé) | BVA & EP / High | `basePrice=100_000`, `memberCode=null`, `petsCount` = `1, 2, 4, 5, 20` | `100_000`, `180_000`, `360_000`, `425_000`, `1_700_000` | Trả về chính xác cả 5 mốc | **Pass** |
| TC_JU_14 | Tính hóa đơn Spa với đầu vào không hợp lệ (`basePrice <= 0`, `petsCount` ngoài `1..20`, `memberCode` lạ) | Negative / High | `basePrice=0`, `petsCount=0`, `petsCount=21`, `memberCode="INVALID_CODE"` | Ném `IllegalArgumentException` | Ném `IllegalArgumentException` cho cả 4 case | **Pass** |
| TC_JU_15 | Áp dụng mã `PAW15` khi `subtotal >= 600_000` nhưng `afterGroup < 600_000` (**Phát hiện Bug #1**) | BVA / Critical | `basePrice=210_000`, `petsCount=3`, `memberCode="PAW15"` (`subtotal=630_000`, `afterGroup=567_000`) | Kỳ vọng `567_000.0` (không giảm thêm vì `afterGroup < 600_000`) | Thực tế trả về `481950.0` (code kiểm tra ngưỡng trên `subtotal` thay vì `afterGroup`) | **Fail (Bug #1)** |
| TC_JU_16 | Áp dụng mã `PAW15` đủ điều kiện (chạm trần `300_000`) và `VIPPET25` (chạm trần `600_000`) | Functional & BVA / High | `PAW15` (`500_000 x 5`), `VIPPET25` (`100_000 x 1` và `600_000 x 5`) | `1_825_000`, `75_000`, `1_950_000` | Trả về chính xác cả 3 trường hợp | **Pass** |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `PackageServlet`)

| ID | Group | Tên Test Case | Điều kiện / Mock | Kết quả mong đợi (Expected Result) | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | `smoke`, `regression` | `LoginServlet.doGet` khi chưa đăng nhập | `req.getSession(false)` trả `null` | Forward tới `/WEB-INF/views/login.jsp` | Forward đúng `login.jsp` | **Pass** |
| TC_NG_02 | `regression` | `LoginServlet.doGet` khi đã đăng nhập sẵn | `session` có `currentUser` | `resp.sendRedirect("/packages")` | Redirect đúng `/packages` | **Pass** |
| TC_NG_03 | `smoke`, `regression` | `LoginServlet.doPost` đăng nhập thành công | `authService.login("admin", "Admin123")` trả `User` | Lưu `currentUser` vào session, redirect `/packages` | Tạo session, set `currentUser`, redirect `/packages` | **Pass** |
| TC_NG_04 | `regression` | `LoginServlet.doPost` sai thông tin đăng nhập | `authService.login(...)` trả `null` | Set attribute `error`, forward `/WEB-INF/views/login.jsp` | Set `error` và forward đúng `login.jsp` | **Pass** |
| TC_NG_05 | `regression` | `LoginServlet.doPost` tài khoản bị khóa | `authService.login(...)` ném `IllegalStateException` | Set attribute `error`, forward `/WEB-INF/views/login.jsp` | Set `error="Tài khoản đã bị khóa"` và forward | **Pass** |
| TC_NG_06 | `regression` | `RegisterServlet.doGet` hiển thị trang đăng ký | Mock `req`, `resp`, `RequestDispatcher` | Forward tới `/WEB-INF/views/register.jsp` | Forward đúng `register.jsp` | **Pass** |
| TC_NG_07 | `smoke`, `regression` | `RegisterServlet.doPost` đăng ký hợp lệ | `authService.register(...)` thành công | Redirect `/login?registered=true` | Redirect đúng `/login?registered=true` | **Pass** |
| TC_NG_08 | `regression` | `RegisterServlet.doPost` dữ liệu không hợp lệ | `authService.register(...)` ném `IllegalArgumentException` | Set `error`, forward `/WEB-INF/views/register.jsp` | Set `error` và forward đúng `register.jsp` | **Pass** |
| TC_NG_09 | `smoke`, `regression` | `LogoutServlet.doGet` hủy session và chuyển hướng | `req.getSession(false)` trả `session` mock | `session.invalidate()` và redirect `/login` | Gọi `invalidate()` và redirect `/login` | **Pass** |
| TC_NG_10 | `smoke`, `regression` | `PackageServlet.doGet` khi chưa đăng nhập | `req.getSession(false)` trả `null` | Redirect `/login`, không gọi `PackageService` | Redirect `/login`, `verifyNoInteractions(packageService)` | **Pass** |
| TC_NG_11 | `regression` | `PackageServlet.doGet` đã đăng nhập với từ khóa tìm kiếm | `session` có `currentUser`, `keyword="Mèo"` | Gọi `packageService.search("Mèo")`, forward `packages.jsp` | Lọc và forward đúng `packages.jsp` | **Pass** |
| TC_NG_12 | `smoke`, `regression` | `PackageServlet.doPost` khi chưa đăng nhập (**Phát hiện Bug #2**) | `req.getSession(false)` trả `null`, `action="delete", id="1"` | Redirect `/login` và không gọi `packageService.delete` | Không gọi `sendRedirect("/login")`, đi thẳng vào xử lý `doPost` (`PackageServlet.doPost` thiếu `isAuthenticated`) | **Fail (Bug #2)** |

---

## 4. Selenium POM Test Cases (`register.jsp`, `login.jsp`, `packages.jsp`)

| ID | Tên Test Case | Điều kiện trước | Các bước thực hiện | Kết quả mong đợi (Expected Result) | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng ký tài khoản mới thành công | `AppServer` chạy; dữ liệu động `user_<timestamp>` | Mở `/register` -> điền form hợp lệ -> bấm `#btn-register` | Chuyển hướng `/login?registered=true`, hiện `#success-msg` | Redirect `/login?registered=true`, hiển thị `#success-msg` | **Pass** |
| TC_SE_02 | Đăng ký thất bại khi mật khẩu xác nhận không khớp | `AppServer` chạy | Mở `/register` -> nhập `confirmPassword` khác `password` -> bấm `#btn-register` | Vẫn ở `/register`, hiện `#error-msg` | Ở lại `/register`, hiển thị `#error-msg` | **Pass** |
| TC_SE_03 | Đăng nhập thành công với tài khoản `admin` | `AppServer` chạy | Mở `/login` -> nhập `admin` / `Admin123` -> bấm `#btn-login` | Chuyển hướng `/packages`, `#welcome-user` chứa `admin` | Redirect `/packages`, `#welcome-user` hiển thị `admin` | **Pass** |
| TC_SE_04 | Đăng nhập thất bại với tài khoản bị khóa `locked` | `AppServer` chạy | Mở `/login` -> nhập `locked` / `Locked123` -> bấm `#btn-login` | Vẫn ở `/login`, hiện `#error-msg` thông báo khóa | Ở lại `/login`, hiển thị thông báo tài khoản bị khóa | **Pass** |
| TC_SE_05 | Đăng nhập thất bại với mật khẩu sai | `AppServer` chạy | Mở `/login` -> nhập `admin` / `WrongPass1` -> bấm `#btn-login` | Vẫn ở `/login`, hiện `#error-msg` | Ở lại `/login`, hiển thị thông báo sai thông tin | **Pass** |
| TC_SE_06 | Thêm gói chăm sóc mới thành công | Đã đăng nhập `admin`; mã động `PK-<6 số>` | Điền form gói mới -> bấm `#btn-save` | Hiện `#success-msg`, bảng có mã gói mới | Hiện `#success-msg`, bảng hiển thị dòng mới | **Pass** |
| TC_SE_07 | Tìm kiếm gói chăm sóc theo từ khóa | Đã đăng nhập `admin` | Nhập `"PK-001"` vào `#search-input` -> bấm `#btn-search` | Bảng chỉ hiển thị dòng `PK-001` | Bảng hiển thị đúng 1 dòng `PK-001` | **Pass** |
| TC_SE_08 | Cập nhật gói chăm sóc từ nút Sửa (**Phát hiện Bug #3**) | Đã đăng nhập `admin`; tạo gói test `targetId` | Bấm `#btn-edit-{targetId}` -> đổi `#name` -> bấm `#btn-save` | Tổng số dòng giữ nguyên và tên của `targetId` được cập nhật | Tên của `targetId` vẫn giữ nguyên tên cũ (do `packages.jsp` đặt `name="packageId"` thay vì `name="id"`) | **Fail (Bug #3)** |
| TC_SE_09 | Xóa gói chăm sóc vừa tạo | Đã đăng nhập `admin`; tạo gói test `targetId` | Bấm `#btn-delete-{targetId}` | Hiện `#success-msg`, dòng bị xóa khỏi bảng | Hiện `#success-msg`, dòng biến mất khỏi bảng | **Pass** |
