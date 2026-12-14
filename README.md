# GymPro Student Edition

Ứng dụng quản lý phòng tập tại quầy cho đồ án Java OOP. Chạy trên máy tính bằng Java 21, Swing, FlatLaf và JDBC. Thư mục dự án hoạt động độc lập với bản web.

## Chạy demo trên Windows

1. Nếu có file `GymProStudent-Windows.zip`, giải nén **toàn bộ** vào thư mục có quyền ghi. Bản này kèm Java cho Windows x64.
2. Nhấp đúp **Chay-GymPro.cmd**. Chờ tạo dữ liệu lần đầu. Giữ cửa sổ lệnh mở trong lúc dùng.
3. Bấm **Quản trị viên** hoặc **Nhân viên** để điền sẵn thông tin, rồi chọn **Đăng nhập**.

| Vai trò | Tài khoản demo | Mật khẩu demo | Quyền |
|---|---|---|---|
| Quản trị viên | admin | admin12345 | Toàn bộ chức năng, gồm quản lý HLV, lương, gói, lưu trữ |
| Nhân viên | staff | staff12345 | Xem tổng quan, hồ sơ HLV trừ lương, gói, hóa đơn. Thêm và sửa hội viên, thu tiền và ghi nhận vào hoặc ra |

Bản demo có 28 hồ sơ mẫu, 3 HLV, 4 gói. Ngày tháng tính theo lần đầu mở app. H2 lưu ở `data/student.mv.db` trong thư mục chạy. Hãy đóng ứng dụng trước khi sao chép dữ liệu. Chỉ mở một bản tại một thời điểm. Muốn demo lại từ đầu, giải nén bản mới vào thư mục khác. Dùng dữ liệu giả vì mật khẩu demo được công khai.

![Tổng quan](docs/tong-quan.png)

## Mở mã nguồn

Mở thư mục chứa `pom.xml` bằng IntelliJ IDEA hoặc NetBeans, chọn JDK 21, tải các thư viện Maven rồi chạy `gym.Main`. Đặt thư mục làm việc là thư mục chứa `pom.xml`. Trên Windows, nếu đã cài JDK 21, có thể dùng PowerShell. Cần mạng trong lần tải Maven và thư viện đầu tiên.

```powershell
.\mvnw.cmd clean verify
java -jar target\GymProStudent.jar --check
.\Chay-GymPro.cmd
```

Lệnh `--check` khởi tạo dữ liệu nếu chưa có rồi in số hội viên và thoát. Sau khi sửa mã, chạy lại Maven hoặc chạy trực tiếp lớp Main trong IDE. File cmd ưu tiên JAR có sẵn. Trên macOS hoặc Linux dùng `./mvnw clean verify` rồi `java -jar target/GymProStudent.jar`.

## MySQL tùy chọn

Chế độ MySQL dùng một cơ sở dữ liệu mới. Mở MySQL Workbench bằng tài khoản có quyền tạo database và user. Thay chuỗi trong dấu nháy bằng mật khẩu riêng trước khi chạy, chọn tên mới nếu tên này đã được sử dụng.

```sql
CREATE DATABASE gym_student CHARACTER SET utf8mb4;
CREATE USER 'gym_student'@'localhost' IDENTIFIED BY 'THAY_BANG_MAT_KHAU_RIENG';
GRANT CREATE, REFERENCES, SELECT, INSERT, UPDATE ON gym_student.* TO 'gym_student'@'localhost';
```

Trong PowerShell tại thư mục ứng dụng, chạy đoạn dưới. Hai mật khẩu ứng dụng cần ít nhất 8 ký tự, chỉ dùng khi khởi tạo. Tên đăng nhập là `admin` và `staff`. Đóng phiên PowerShell sau khi dùng để xóa các biến phiên.

```powershell
$env:GYM_DB_URL = 'jdbc:mysql://localhost:3306/gym_student'
$env:GYM_DB_USER = 'gym_student'
$env:GYM_DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Mat khau MySQL' -AsSecureString)).Password
$env:GYM_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Mat khau admin' -AsSecureString)).Password
$env:GYM_STAFF_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Mat khau staff' -AsSecureString)).Password
.\Chay-GymPro.cmd --mysql
```

Các lần sau chỉ cần ba biến `GYM_DB_*` và tham số `--mysql`. App tự tạo bảng từ `src/main/resources/schema.sql`. MySQL ban đầu chỉ có hai tài khoản, hãy thêm HLV và gói trước khi đăng ký hội viên. Dữ liệu demo H2 và MySQL độc lập. Khi chạy bản MySQL, lỗi kết nối sẽ hiện thông báo và dừng.

## Chức năng và phạm vi

- Tổng quan tính doanh thu theo thời điểm thu trên hóa đơn, hiển thị sáu tháng gần nhất. Trang Hóa đơn tính tổng các dòng sau lọc. Gõ tháng/năm như `12/2026` để tìm theo thời gian thu.
- Tìm hội viên bằng mã, số điện thoại hoặc tên có dấu hay không dấu. Chọn dòng để sửa, đăng ký gói hoặc vào phòng. Bấm tiêu đề cột để sắp xếp. Dùng nút **Làm mới** để đọc lại dữ liệu.
- Lưu trữ sẽ ẩn đối tượng và giữ lịch sử. Số điện thoại đã dùng trong từng bảng và tên gói vẫn được giữ. Giao diện chưa hỗ trợ khôi phục. Hãy chuyển hội viên khỏi HLV trước khi lưu trữ HLV đó.
- Hạn cuối tính bằng `start.plusMonths(months).minusDays(1)`, gồm cả ngày cuối. Java tự điều chỉnh khi tháng tiếp theo ngắn hơn. Gói còn từ 0 đến 6 ngày tính từ hôm nay được gắn nhãn sắp hết hạn.
- Tiền lưu bằng số nguyên đồng. Nhân viên đối chiếu chuyển khoản thủ công rồi nhập mã duy nhất. Ứng dụng không kết nối ngân hàng, không thu tiền trực tuyến và không có cổng khách tự tạo tài khoản.
- Thiết kế cho quy mô lớp học với một kết nối JDBC, thao tác đồng bộ và tải danh sách vào bộ nhớ. Nếu dùng từ xa hoặc lượng dữ liệu lớn cần bổ sung xử lý nền, phân trang và quản lý phiên phù hợp.

## Tài liệu học và kiểm thử

- [Lộ trình 7 ngày, kịch bản demo và câu hỏi vấn đáp](docs/ON-BAO-VE.md)
- [Sơ đồ lớp](docs/lop.png) · [Use case](docs/chuc-nang.png) · [Sequence gia hạn](docs/gia-han.png). Mã PlantUML nằm cạnh từng ảnh.
- [Đăng nhập](docs/dang-nhap.png) · [Hội viên](docs/hoi-vien.png) · [Giao diện tối](docs/ban-dem.png)
- Mã nguồn có `GymTest` kiểm tra nghiệp vụ trên H2 trong bộ nhớ và `ScreenTest` kiểm tra Swing. Ảnh sau kiểm thử ở `target/`. Lệnh `clean` làm mới thư mục này, hãy giữ bản nén ở ngoài thư mục đó.
- Thư viện Maven gồm FlatLaf, H2, MySQL Connector/J và JUnit 5 cho kiểm thử. Bản Windows kèm runtime rút gọn từ Amazon Corretto 21. Thông báo của runtime ở `runtime/legal`. Xem phiên bản trong `pom.xml` của bản mã nguồn.
