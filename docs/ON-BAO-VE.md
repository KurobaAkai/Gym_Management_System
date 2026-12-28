# Ôn bảo vệ GymPro trong 7 ngày

Nếu chỉ có một buổi, hãy thử tạo tài khoản, đăng nhập và mở danh sách hội viên bằng tài khoản quản trị. Sau đó lần theo cách ứng dụng ghi dữ liệu khi đăng ký gói tập và khi giao bài.

## Ba thao tác dễ nhầm

| Thao tác | Ai thực hiện | Phương thức trong GymController | Kết quả |
|---|---|---|---|
| Đăng ký tài khoản | Khách mới ở màn hình đăng nhập | `registerCustomer()` | Tạo hồ sơ và tài khoản hội viên, chưa có gói tập hoặc HLV |
| Cấp tài khoản | Quản trị viên chọn hồ sơ đã có | `createAccount()` | Liên kết tài khoản với hội viên hoặc HLV đã chọn |
| Đăng ký hoặc gia hạn gói tập | Nhân viên hoặc quản trị viên | `register()` | Cập nhật hạn tập và lập hóa đơn |

### Thử rollback khi trùng tên đăng nhập

1. Mở [màn hình đăng nhập](dang-nhap.png) của bản demo, chọn **Chưa có tài khoản? Đăng ký ngay**. Dùng thông tin giả và số điện thoại mới.
2. Trong [form đăng ký](dang-ky.png), nhập tên đăng nhập `admin`, đặt mật khẩu thử từ 8 ký tự và nhập lại cho khớp. Bấm **Tạo tài khoản**. Ứng dụng báo tên đăng nhập đã được sử dụng.
3. Chỉ đổi tên đăng nhập sang tên chưa dùng, giữ nguyên số điện thoại rồi thử lại. Sau khi thành công, nhập mật khẩu để đăng nhập và mở **Hồ sơ của tôi**. Kiểm tra trạng thái **Chưa đăng ký** và chưa phân công HLV.
4. Đăng xuất và thử tạo tài khoản khác với số điện thoại vừa dùng. Ứng dụng yêu cầu liên hệ quản trị viên, kể cả khi hồ sơ đã lưu trữ.

**Vì sao lần thứ hai dùng lại được số điện thoại?** Trong cùng một giao dịch, `MemberDao.insert()` thêm hồ sơ và lấy ID bằng `getGeneratedKeys()`. Sau đó `AccountDao.link()` kiểm tra tên đăng nhập, tạo tài khoản và liên kết ID. Nếu tên đã có, ngoại lệ khiến `Database.transaction()` gọi `rollback()`. Hồ sơ vừa thêm ở lần thử đầu cũng bị hủy.

[Trình tự đăng ký tài khoản](dang-ky-tai-khoan.png) · [Quan hệ giữa các bảng](du-lieu.svg) · [Kiểm thử nghiệp vụ](../src/test/java/gym/GymTest.java)

### Khi bấm Hội viên, bảng lấy dữ liệu từ đâu?

1. `MainPanel.open(1)` gọi `Pages.members()` khi nhân viên hoặc quản trị viên chọn **Hội viên**.
2. `GymController.members()` dùng `requireDesk()` để kiểm tra quyền, rồi gọi `MemberDao.all()`. DAO chạy `SELECT` và chuyển từng dòng chưa lưu trữ thành đối tượng `Member`.
3. `Pages.members()` dùng mã HLV để tra tên trong `Map`. `DataTable<Member>` gọi `toRow.apply(m)` để biến mỗi hội viên thành một dòng của bảng.
4. **Thêm hội viên** truyền `null` để mở form trống. **Sửa** truyền `grid.selected()` để điền sẵn dữ liệu. Sau khi sắp xếp, `convertRowIndexToModel()` giúp lấy đúng người trong danh sách gốc.

## Demo điểm khác biệt trong 90 giây

- Đăng nhập **Huấn luyện viên**. Đổi từ Trần Thu Giang sang Cao Anh Thư để chỉ ra hai người cùng HLV nhưng có mục tiêu và bài tập khác nhau. Quay lại Giang. Giao một bài cho hôm nay, ghi thời lượng và hướng dẫn.
- Đăng xuất rồi chọn **Hội viên**. Xem nội dung vừa giao, cập nhật hồ sơ thể trạng, chọn Hoàn thành và ghi phản hồi. Giải thích hội viên có thể phản hồi từ ngày được giao tập.
- Vào lại **Huấn luyện viên**. Mở đúng người, chỉ tiến độ và phản hồi vừa lưu. Mở Lịch hướng dẫn để xem lịch của những người đang phụ trách, lọc bài chưa tập.
- Khi được hỏi cách phân quyền, mở `GymController.checkMember()`. Tài khoản hội viên phải trùng mã hồ sơ. Với HLV, controller đọc lại phân công để ngăn truy cập sau khi đổi HLV. `WorkoutDao.complete()` kiểm tra đồng thời mã bài, hội viên, HLV, ngày và trạng thái.

![Trình tự giao bài](giao-bai.png)

### Ba câu hỏi về thiết kế

**Tại sao tách Account khỏi Member và Trainer?** Tài khoản dùng cho xác thực. Hồ sơ dùng cho nghiệp vụ. Có thể tạo hồ sơ trước khi cấp quyền đăng nhập. Bảng account_links liên kết username với mã hội viên hoặc mã HLV. Hai cột mã có ràng buộc duy nhất.

**Giáo án riêng được lưu thế nào?** FitnessProfile ghi điều hội viên muốn chia sẻ. Mỗi Workout lưu cặp memberId và trainerId cùng giờ, tên, khối lượng, hướng dẫn, trạng thái và phản hồi. Nhiều bài cùng giờ tạo thành một buổi. HLV đọc hồ sơ và quyết định giao bài. Không có thuật toán chẩn đoán.

**Nếu hai người có cùng mã số 1 thì sao?** ID của HLV và hội viên nằm trong hai bảng khác nhau. Vai trò quyết định cột liên kết phải đọc. Nút ẩn ở giao diện chỉ hỗ trợ trải nghiệm, controller vẫn kiểm tra quyền và DAO giới hạn dữ liệu theo người đăng nhập.

## Demo quản lý tại quầy khoảng 4 phút

1. **0–30 giây.** Mở bản demo bằng nút Quản trị viên. Chỉ số hội viên, người còn hạn và doanh thu tháng được tính từ dữ liệu. Ghi nhớ doanh thu ban đầu.
2. **30–75 giây.** Mở Hội viên, thêm một người với số điện thoại mới gồm 10 chữ số bắt đầu bằng 0. Gán HLV. Tìm bằng tên không dấu. Chọn người mới, thử Vào phòng để cho thấy chương trình chặn khi chưa có gói. Đóng thông báo và bấm Hủy.
3. **75–135 giây.** Chọn dòng vừa tạo, chọn Đăng ký / Gia hạn, gói Cơ bản 350.000 đ. Nhập 500000. Chỉ vào số tiền trả lại 150.000 đ. Xác nhận và mở Hóa đơn, xem đúng người, giá, ngày bắt đầu và hạn cuối.
4. **135–180 giây.** Trở lại Hội viên. Chọn người đó, vào phòng. Mở trang Vào / ra, chọn lượt đang tập, ghi nhận ra. Trở lại Tổng quan, đối chiếu doanh thu tăng đúng 350.000 đ.
5. **180–215 giây.** Thử gia hạn bằng chuyển khoản với mã giả chưa dùng. Kiểm tra ngày bắt đầu mới ngay sau hạn cũ. Thử lại với cùng mã. Cho thấy không phát sinh thêm hóa đơn sau khi bị chặn.
6. **215–240 giây.** Đăng xuất, vào tài khoản nhân viên. Mở HLV và Gói tập để minh họa quyền hạn. Chuẩn bị sẵn sơ đồ lớp và đoạn code kiểm tra quyền nếu được hỏi.

Khi tập lại, dùng số điện thoại và mã giao dịch khác hoặc giải nén lại vào thư mục mới. Thông tin demo là giả. Không dùng dữ liệu riêng của người khác.

## Đọc mã theo một chức năng

Thư mục gốc là `src/main/java/gym/`. Đọc theo đường đi của một lần bấm nút.

| File | Đặt breakpoint ở đâu | Cần quan sát |
|---|---|---|
| view/Pages.java | members() | Các nút của bảng hội viên gắn với hàm nào |
| view/Forms.java | register(), ngay trước c.register(...) | member, plan, kiểu thực tế của strategy |
| controller/GymController.java | register() | Kiểm tra phiên đăng nhập, khóa bản ghi, đọc lại giá |
| model/Member.java | nextStart() | expiry bằng null, hôm nay hoặc một ngày đã qua |
| model/Plan.java | endDate() | Tháng và ngày kết thúc |
| model/CashPayment.java hoặc BankTransfer.java | validate() | Quy tắc thực thi theo đối tượng được truyền vào |
| dao/MemberDao.java | setExpiry() | Cập nhật hạn tập |
| dao/ActivityDao.java | addInvoice() | Lưu thông tin đã thu và bản chụp tên, giá |
| dao/Database.java | transaction() | Commit hoặc rollback, khôi phục autoCommit |

Trong IDE, dùng Step Over để bỏ qua nội bộ Swing và JDBC. Chỉ Step Into khi thấy phương thức thuộc package `gym`. Sau mỗi lần dừng, tự đoán giá trị tiếp theo rồi mới chạy tiếp.

![Trình tự gia hạn](gia-han.png)

## Lịch ôn gợi ý

Mỗi ngày dành khoảng 60–90 phút. Ưu tiên tự viết lại được một phần nhỏ và giải thích bằng lời.

| Ngày | Mục tiêu | Bài tự làm và cách kiểm tra |
|---|---|---|
| 1 | Nắm bài toán và vai trò | Chạy demo bốn vai trò, vẽ lại [use case](chuc-nang.png). Ghi ra hai thao tác nhân viên bị chặn. |
| 2 | Hiểu lớp, đối tượng và kế thừa | Đọc Person, Member, Trainer. Tạo danh sách Person chứa cả hai kiểu con rồi gọi getCode() từng phần tử. Dự đoán mã trước khi chạy. |
| 3 | Hiểu hạn tập và quy tắc dữ liệu | Tự viết lại isActive và nextStart. Viết một test khi ngày hết hạn là hôm nay. Thử gói một tháng bắt đầu 31/1. |
| 4 | Nắm Strategy | Xem PaymentMethod và hai lớp triển khai. Debug một giao dịch tiền mặt và một giao dịch chuyển khoản. Giải thích vì sao controller gọi cùng một hàm. |
| 5 | Đọc được JDBC | Mở schema.sql, nối khóa ngoại bằng bút. Theo dõi MemberDao.save và all. Thử mã giao dịch trùng để quan sát rollback. |
| 6 | Nối giao diện với nghiệp vụ | Theo dõi sự kiện bấm nút trong Pages và Forms. Sắp xếp rồi sửa một dòng. Giải thích convertRowIndexToModel. Tự đổi một nhãn và build lại. |
| 7 | Tập trả lời không nhìn tài liệu | Demo hai lượt có bấm giờ. Nhờ bạn chọn ngẫu nhiên năm câu ở dưới. Chạy thử trên máy mang đi bảo vệ, giữ một bản ZIP sạch. |

## Những khái niệm OOP cần chỉ được trong code

![Lớp nghiệp vụ](lop.png)

- **Đóng gói.** Person giữ id, name và phone ở trường private final. Constructor kiểm tra dữ liệu trước khi gán. Khi sửa hồ sơ, Forms tạo đối tượng mới có cùng id. MemberDao.save chỉ cập nhật tên, điện thoại và HLV.
- **Kế thừa.** Member và Trainer kế thừa Person, gọi super để dùng phần chung. Hạn tập thuộc Member. Lịch làm và lương thuộc Trainer.
- **Trừu tượng.** Person mô tả những thuộc tính chung và yêu cầu lớp con cung cấp getCode. PaymentMethod mô tả việc xác thực một cách thanh toán. Hai kiểu này có mục đích khác nhau.
- **Đa hình.** Person.toString gọi getCode của kiểu con thực tế. Trong register, biến PaymentMethod có thể trỏ đến CashPayment hoặc BankTransfer. Java chọn phương thức validate khi chạy.
- **Nạp chồng.** Member có hai constructor với danh sách tham số khác nhau. GymController có ba hàm save nhận ba kiểu khác nhau. Trình biên dịch chọn theo kiểu đối số.
- **Ghi đè.** Hai lớp con cùng ghi đè getCode. Các lớp thanh toán triển khai validate theo cùng chữ ký.
- **Strategy.** Forms chọn đối tượng theo phương thức thu. GymController sử dụng hợp đồng PaymentMethod. Muốn thêm một cách thu mới cần tạo lớp triển khai, bổ sung lựa chọn ở Forms, kiểm tra cách lưu và cập nhật bộ lọc hóa đơn.
- **MVC và DAO.** View hiển thị dữ liệu và nhận thao tác. Controller kiểm tra quyền, điều phối thao tác. Model giữ dữ liệu và quy tắc. DAO chứa SQL, ánh xạ một dòng kết quả thành đối tượng. Database gom thao tác mở kết nối, gắn tham số và giao dịch.
- **Collection.** DAO trả List, thường tạo bằng ArrayList. Pages dùng HashMap ánh xạ mã HLV sang tên. Invoice và Visit là record, Java sinh sẵn constructor và các phương thức truy xuất như amount().

## Câu hỏi tự kiểm tra

**1. Vì sao dùng Person trừu tượng?** Phòng tập cần đối tượng hội viên hoặc HLV cụ thể. Cả hai có cùng tên, số điện thoại và quy tắc kiểm tra, nhưng cách tạo mã khác nhau.

**2. Vì sao dùng interface cho thanh toán?** Controller chỉ cần tên phương thức và cách kiểm tra. Tiền mặt giữ số tiền khách đưa, chuyển khoản giữ mã đối chiếu. Hai lớp không cần chia sẻ cùng bộ thuộc tính.

**3. Vì sao hóa đơn ghi 350.000 khi khách đưa 500.000?** Doanh thu bằng giá gói. 150.000 còn lại được trả khách. Hệ thống chỉ lưu số tiền thực thu theo giá gói.

**4. Gói hết hạn hôm nay có vào phòng được không?** Có. isActive kiểm tra ngày hết hạn không đứng trước hôm nay. Gia hạn trong ngày sẽ bắt đầu từ ngày mai.

**5. Nếu đăng ký ngày 31/1/2026 thì gói một tháng hết hạn khi nào?** Theo quy ước hiện tại, plusMonths(1) cho 28/2/2026, trừ một ngày còn 27/2/2026. Đây là hành vi cần thống nhất với phòng tập nếu thay đổi quy ước.

**6. Vì sao không chỉ ẩn nút sửa gói?** Người dùng có thể gọi logic qua đường khác. GymController.save(Plan) vẫn gọi requireAdmin. GymTest thử thao tác này với staff và chờ GymException.

**7. Điều gì xảy ra nếu ghi hóa đơn thất bại?** Database.transaction đặt autoCommit bằng false. Khi có SQLException hoặc ngoại lệ lúc chạy, rollback hoàn tác lần sửa expiry. Cuối cùng khôi phục autoCommit.

**8. Vì sao khóa bản ghi khi gia hạn?** SELECT FOR UPDATE buộc hai giao dịch cùng cập nhật hội viên theo thứ tự. Giao dịch tiếp theo đọc được hạn vừa ghi. Tên, giá và số tháng của gói cũng được đối chiếu trước khi thu.

**9. Làm sao ngăn vào hai lần?** requireOutside kiểm tra lượt mở. visits.active_member là UNIQUE và chứa mã hội viên khi đang tập. Ghi nhận ra sẽ đặt nó về NULL, lịch sử vẫn còn member_id.

**10. Vì sao không xóa hẳn hội viên?** Cột archived giữ quan hệ với lịch sử vào ra và hóa đơn. Đổi lại, số điện thoại vẫn bị ràng buộc duy nhất và bản này chưa có chức năng khôi phục.

**11. PreparedStatement dùng làm gì?** DAO viết SQL với dấu hỏi, Database.prepare gắn từng giá trị theo thứ tự. Chuỗi người dùng nhập được truyền riêng với cú pháp SQL.

**12. JDBC khác MySQL ra sao?** JDBC là API Java để làm việc với cơ sở dữ liệu. MySQL và H2 là hai hệ quản trị có driver JDBC riêng. Demo mặc định ghi file H2. Chế độ MySQL cần máy chủ và database riêng.

**13. Vì sao tìm kiếm rồi sửa vẫn đúng người?** JTable có thứ tự hiển thị sau lọc và sắp xếp. selected chuyển chỉ số màn hình về chỉ số trong model rồi lấy đối tượng từ List ban đầu.

**14. Nếu cô yêu cầu sửa tại chỗ thì làm thế nào?** Ví dụ đổi thời gian cảnh báo từ 7 thành 5 ngày. Tìm Member.status, đổi plusDays(7) thành plusDays(5), kiểm thử còn 4 ngày và 5 ngày, chạy lại app rồi so sánh. Không cần sửa SQL.

**15. Hạn chế lớn nhất của bản này là gì?** Ứng dụng tải cả danh sách và xử lý JDBC trên luồng giao diện nên kết nối chậm có thể làm màn hình khựng. Khách mới có thể tạo tài khoản trên ứng dụng Swing. Số điện thoại chưa được xác minh bằng OTP. Nhân viên vẫn đăng ký gói và xác nhận thanh toán tại quầy.

## Bài tập 10 phút trước khi thi

Trong một bản sao của dự án, thêm bài test dưới đây vào GymTest. Trước khi chạy, hãy nói rõ tại sao ngày thứ bảy tính từ hôm nay vẫn hiện cảnh báo nếu tính hôm nay là ngày thứ nhất.

```java
@Test void warningBoundary() {
    LocalDate today = LocalDate.of(2026, 12, 14);
    Member a = new Member(1, "An", "0900000001", 0, today.plusDays(6));
    Member b = new Member(2, "Bình", "0900000002", 0, today.plusDays(7));
    assertEquals("Sắp hết hạn", a.status(today));
    assertEquals("Đang tập", b.status(today));
}
```

Chạy `mvnw.cmd test`. Sau đó thử thay một kỳ vọng bằng giá trị sai và đọc thông báo của JUnit. Khôi phục bài test trước khi build lần cuối.
