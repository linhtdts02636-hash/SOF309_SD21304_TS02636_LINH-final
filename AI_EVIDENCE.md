# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

## Phần 1: Test Plan Ngắn gọn (Y2)
- **Mục tiêu:** Đảm bảo chất lượng ứng dụng **Pet Spa Mini** trên cả 3 tầng (Service, Servlet, E2E UI) bám sát đặc tả `BUSINESS_RULES.md`, không chỉnh sửa code DEV trong `src/main/`.
- **Phạm vi kiểm thử:**
  - **JUnit 5 (`com.demo.junit`):** `AuthService`, `PackageService`, `SpaBillService` (16 Test Cases / 37 parameterized & unit executions).
  - **TestNG + Mockito (`com.demo.testng`):** `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `PackageServlet` (12 Test Cases: 6 `smoke`, 6 `regression`).
  - **Selenium WebDriver POM (`com.demo.selenium`):** `/register`, `/login`, `/packages` (9 Test Cases) kèm ExtentReports & Screenshot.
- **Chiến lược dữ liệu test:**
  - JUnit 5 gọi `DataStore.getInstance().reset()` trong `@BeforeEach` để cô lập trạng thái.
  - TestNG dùng Mockito mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher` và inject service mock.
  - Selenium sinh dữ liệu động theo timestamp (`user_<6 số>`, `PK-<6 số>`) để chạy lặp lại nhiều lần không trùng dữ liệu.
- **Môi trường:** JDK 17, Maven 3.9+, Embedded Tomcat 10.1 (`AppServer`), Chrome / Headless Chrome (`--headless=new`).
- **Tiêu chí Pass/Fail:** Đạt ≥ 28 Test Cases, xuất đầy đủ Surefire / TestNG / ExtentReports + Screenshot, chạy tự động trên GitHub Actions, và báo cáo trung thực các test Fail do bug thật so với `BUSINESS_RULES.md`.

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

### Giai đoạn 1: Phân tích `BUSINESS_RULES.md` & Thiết kế Test Case
- **Prompt đã dùng:**
  > *"Đọc `BUSINESS_RULES.md` (Single Source of Truth) và `README.md`. Áp dụng Equivalence Partitioning, Boundary Value Analysis và Negative Testing để thiết kế tối thiểu 28 Test Cases chia 3 phần (JUnit 5, TestNG + Mockito, Selenium POM) vào `testcase.md`."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI trích xuất đầy đủ các quy tắc `BR-AUTH-01..04`, `BR-PKG-01..07`, `BR-SPA-01..04` và sinh 37 Test Cases (16 JUnit, 12 TestNG, 9 Selenium).
  - Sinh viên rà soát lại các mốc biên `PAW15` (`subtotal >= 600_000` vs `afterGroup >= 600_000`), giới hạn `basePrice` (`1..20_000_000`), `dailySlots` (`0..100`) và yêu cầu `smoke` group (≥ 3 TC) để đảm bảo không bỏ sót nhánh nghiệp vụ.

### Giai đoạn 2: Sinh code JUnit 5 (Service & Biên)
- **Prompt đã dùng:**
  > *"Sinh 4 class JUnit 5 theo chuẩn đặt tên `TC01..TC04_*Test.java` trong `com.demo.junit`, dùng `@BeforeEach` gọi `DataStore.getInstance().reset()` và `@ParameterizedTest` cho các giá trị biên."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI tạo 4 class `TC01_AuthServiceLoginTest` đến `TC04_SpaBillServiceCalculationTest` (37 executions).
  - Kết quả chạy `mvn test -Pjunit`: 36 Pass, 1 Fail ở `TC_JU_15` (`expected: <567000.0> but was: <481950.0>`), chứng minh AI thiết kế test bám đúng `BUSINESS_RULES.md` thay vì chạy theo bug trong code DEV.

### Giai đoạn 3: Sinh code TestNG + Mockito (Servlet & `smoke`)
- **Prompt đã dùng:**
  > *"Sinh test TestNG + Mockito cho `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `PackageServlet` trong `com.demo.testng`, gắn tag `groups = {"smoke", "regression"}` và kiểm tra chạy bằng `mvn test -Ptestng -Dgroups=smoke`."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI tận dụng constructor injection có sẵn của các Servlet (`new LoginServlet(authService)`, `new PackageServlet(packageService)`) để mock sạch sẽ không cần reflection.
  - Kết quả chạy `mvn test -Ptestng -Dgroups=smoke`: 5 Pass, 1 Fail (`TC_NG_12`); chạy full `mvn test -Ptestng`: 11 Pass, 1 Fail (`TC_NG_12` phát hiện `PackageServlet.doPost` thiếu kiểm tra đăng nhập).

### Giai đoạn 4: Sinh code Selenium POM + Screenshot/ExtentReport
- **Prompt đã dùng:**
  > *"Thiết kế Selenium Page Object Model tách 3 tầng `pages/`, `support/`, `tests/` trong `com.demo.selenium`. Tích hợp `ExtentReports` + `ITestListener` chụp screenshot khi fail và tại các bước chính, dùng dữ liệu động theo timestamp."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI tách biệt hoàn toàn locator/wait (`LoginPage`, `RegisterPage`, `PackagesPage`), lifecycle/reporting (`BaseTest`, `DriverFactory`, `TestListener`, `ExtentReportManager`), và test scenario (`TC09..TC11`).
  - Khi chạy thực tế phát hiện `mvn exec:java` gặp `ClassNotFoundException: org.apache.jasper.servlet.JspServlet` do classloader của `exec-maven-plugin`; đã xử lý bằng cách build classpath runtime (`mvn dependency:build-classpath`) và khởi chạy `java -cp ... com.demo.AppServer` cả ở local lẫn trong `.github/workflows/ci.yml`.

### Giai đoạn 5: Đối soát Bug thực tế & Hoàn thiện CI/CD
- **Các bug phát hiện được (Fail đúng theo `BUSINESS_RULES.md`):**
  1. **Bug #1 (`SpaBillService.java` dòng 48 — `TC_JU_15`):** Điều kiện áp dụng mã `PAW15` kiểm tra `subtotal >= 600_000` thay vì `afterGroup >= 600_000` (vi phạm `BR-SPA-03`). Ví dụ `210,000 * 3` cho `subtotal = 630,000`, `afterGroup = 567,000` nhưng vẫn bị giảm thêm thành `481,950` thay vì `567,000`.
  2. **Bug #2 (`PackageServlet.java` dòng 47 — `TC_NG_12`):** Hàm `doPost()` thiếu kiểm tra `isAuthenticated(req)`, cho phép request `POST /packages` chưa đăng nhập thực thi thao tác thêm/sửa/xóa thay vì redirect `/login` (vi phạm `BR-PKG-01`).
  3. **Bug #3 (`packages.jsp` dòng 53 — `TC_SE_08`):** Thẻ `<input type="hidden" id="package-id" name="packageId"/>` đặt `name="packageId"` trong khi `PackageServlet.doPost()` đọc `req.getParameter("id")`, khiến thao tác Sửa trên UI không cập nhật được bản ghi hiện có (vi phạm `BR-PKG-07`).
- **CI/CD:** Đã cấu hình `.github/workflows/ci.yml` chạy tuần tự JUnit 5, TestNG `smoke`, TestNG full, khởi chạy `AppServer`, chạy Selenium Headless Chrome và upload `target/surefire-reports/` cùng `target/extent-reports/` lên GitHub Actions Artifacts.changechange
