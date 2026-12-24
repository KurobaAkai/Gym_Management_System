# Ôn Java OOP qua từng thư mục của GymPro Student

**Buổi đầu, chỉ cần mở [Person.java](src/main/java/gym/model/Person.java), [Member.java](src/main/java/gym/model/Member.java) và [Trainer.java](src/main/java/gym/model/Trainer.java).** Mục tiêu là giải thích được vì sao cùng gọi `getCode()` mà hội viên có mã `HV0001`, còn huấn luyện viên có mã `HLV001`.

Mở thư mục chứa [pom.xml](pom.xml) trong IDE. Các liên kết bên dưới dẫn thẳng tới mã nguồn. Nếu đang dùng bản Windows chỉ có JAR và thư mục `runtime`, hãy mở bản `GymProStudent-source.zip` đã giải nén để đọc code.

[Tra thư mục](#ban-do) · [Model](#model) · [Controller](#controller) · [DAO](#dao) · [SQL](#sql) · [View](#view) · [Util](#util) · [Kiểm thử](#test) · [UML](#uml) · [Luyện demo](#demo)

<a id="ban-do"></a>
## 1. Tìm đường trong dự án

```text
GymProStudent/
├── pom.xml, mvnw.cmd, mvnw, Chay-GymPro.cmd
├── .mvn/wrapper/
├── src/
│   ├── main/
│   │   ├── java/gym/
│   │   │   ├── Main.java          Điểm khởi động
│   │   │   ├── model/             Đối tượng và quy tắc của từng đối tượng
│   │   │   ├── controller/        Quyền và các bước xử lý một thao tác
│   │   │   ├── dao/               Đọc, ghi dữ liệu bằng JDBC
│   │   │   ├── view/              Cửa sổ, bảng, biểu mẫu và sự kiện
│   │   │   └── util/              Hàm hỗ trợ kiểm tra mật khẩu
│   │   └── resources/schema.sql    Cấu trúc cơ sở dữ liệu
│   └── test/java/gym/             Kiểm thử nghiệp vụ
│       └── view/                  Kiểm thử giao diện
└── docs/                          UML, ảnh và tài liệu vấn đáp
```

`src` chứa mã nguồn. `main` là phần ứng dụng sử dụng khi chạy, `test` chứa mã kiểm tra ứng dụng. Trong `src/main/java`, đường dẫn `gym/model/Member.java` tương ứng với khai báo `package gym.model;`. Từ package khác, ta có thể dùng `import gym.model.Member;` để gọi lớp này bằng tên ngắn.

### Nếu thầy cô hỏi một chức năng nằm ở đâu

| Câu hỏi | Mở ở đâu trước | Tìm gì trong code |
|---|---|---|
| Ai quy định gói còn hạn đến ngày nào? | `model` | `Member.nextStart()` và `Plan.endDate()` |
| Ai chặn HLV giao bài cho người khác? | `controller` | `assign()` gọi `checkMember()` |
| Bài tập được ghi vào đâu? | `dao` và `resources` | `WorkoutDao.save()` và bảng `workouts` |
| Bấm nút nào để mở form giao bài? | `view` | Tìm chữ `Giao bài tập` trong `CoachingPanel` |
| Dựa vào đâu để biết đổi HLV không làm lộ giáo án? | `src/test` | Các kiểm tra trước và sau khi đổi HLV trong `CoachingTest` |

### Ứng dụng bắt đầu thế nào?

Đọc [Main.java](src/main/java/gym/Main.java) theo thứ tự thực thi. Hàm `main(String[] args)` nằm gần cuối file.

1. `Database.open(...)` chọn H2 lưu trên máy hoặc MySQL khi có `--mysql`. Constructor của `Database` đọc `schema.sql` để tạo các bảng còn thiếu.
2. `SampleData.initialize(...)` chuẩn bị tài khoản và dữ liệu mẫu tùy chế độ. Với `--check`, chương trình in số hội viên rồi thoát.
3. `SwingUtilities.invokeLater(...)` đưa công việc tạo giao diện lên luồng xử lý sự kiện của Swing. `new Main(...)` tạo controller và cửa sổ.
4. `Main.login()` xóa phiên cũ và hiện `LoginPanel`. Khi đăng nhập thành công, hàm được truyền vào `LoginPanel` thay màn hình bằng `MainPanel`. Khi đăng xuất, `this::login` đưa người dùng về bước này.

**Tự kiểm tra.** Đặt điểm dừng ở `main()`, `GymController.login()` và `MainPanel.open()`. Chạy Debug, đăng nhập rồi đăng xuất. Giải thích vì sao lúc đăng xuất cửa sổ vẫn còn mà tài khoản hiện tại đã bị xóa.

<a id="model"></a>
## 2. `model/` — học OOP từ các đối tượng

Một **lớp** mô tả dữ liệu và hành vi chung. Một **đối tượng** là một trường hợp cụ thể của lớp. Chẳng hạn, `Member` là lớp, còn hai hội viên có mã khác nhau là hai đối tượng.

### Bước 1. Đọc ba lớp về con người

| File | Đọc đoạn nào | Kiến thức cần giải thích |
|---|---|---|
| [Person](src/main/java/gym/model/Person.java) | Các trường `private final`, constructor `protected`, `getCode()` và `toString()` | Đóng gói và trừu tượng. Constructor chặn tên trống và số điện thoại sai. Lớp trừu tượng vẫn có constructor để khởi tạo phần chung cho lớp con. |
| [Member](src/main/java/gym/model/Member.java) | Hai constructor, `getCode()`, `isActive()`, `status()`, `nextStart()` | Kế thừa, nạp chồng, ghi đè và xử lý ngày. Hồ sơ mới có ID tạm bằng 0, hạn tập bằng `null`. |
| [Trainer](src/main/java/gym/model/Trainer.java) | `super(id, name, phone)`, `getCode()`, `isWorking()` | Tái sử dụng phần chung của `Person` và bổ sung chuyên môn, lịch làm, lương, trạng thái. |

Trong `Member`, `this(...)` gọi constructor khác của chính lớp đó. `super(...)` gọi constructor của lớp cha. Trong phép gán `this.expiry = expiry`, vế trái là thuộc tính của đối tượng, vế phải là tham số được truyền vào.

**Thử đoán kết quả trước khi chạy.** Tạo file nháp `ThuOOP.java` cạnh `pom.xml`, rồi chép đoạn sau vào. Ví dụ này chỉ tạo đối tượng trong bộ nhớ, không cần đăng nhập hay mở MySQL.

```java
import gym.model.*;
import java.time.LocalDate;
import java.util.List;

public class ThuOOP {
    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 12, 14);
        Member an = new Member(1, "An", "0900000001", 1, today);
        Trainer lan = new Trainer(1, "Lan", "0900000002", "Yoga", "Sáng", 8000000, true);

        List<Person> people = List.of(an, lan);
        for (Person p : people) {
            System.out.println(p);
        }
        System.out.println(an.isActive(today));
        System.out.println(an.nextStart(today));
    }
}
```

Trong PowerShell, đứng ở thư mục chứa `pom.xml` và dùng JDK 21. Lệnh đầu biên dịch các lớp của dự án. Lệnh sau chạy file nháp và tìm các lớp `gym.model` trong `target\classes`.

```powershell
.\mvnw.cmd compile
java -cp target\classes .\ThuOOP.java
```

<details>
<summary>Xem kết quả và giải thích đa hình</summary>

```text
HV0001 · An
HLV001 · Lan
true
2026-12-15
```

`println(p)` sử dụng `Person.toString()`. Hàm này gọi `getCode()`. Dù biến `p` có kiểu khai báo là `Person`, Java chọn phiên bản của `Member` hoặc `Trainer` theo đối tượng thực tế khi chạy. Đây là **đa hình**. Ngày hết hạn vẫn được tập nên gói nối tiếp bắt đầu hôm sau.

</details>

### Bước 2. Đọc các nhóm còn lại theo nghiệp vụ

| Nhóm file | Chúng phối hợp thế nào | Cần học |
|---|---|---|
| [Account](src/main/java/gym/model/Account.java) | `role` xác định quyền, `profileId` liên kết tới hội viên hoặc HLV. `isDesk()` đúng với Admin và Staff. | Phân biệt tài khoản đăng nhập với hồ sơ con người. |
| [Plan](src/main/java/gym/model/Plan.java), [Invoice](src/main/java/gym/model/Invoice.java), [Visit](src/main/java/gym/model/Visit.java) | Gói tính ngày kết thúc. Hóa đơn giữ tên và giá lúc thu. Lượt tập còn mở khi chưa có giờ ra. | `LocalDate`, `LocalDateTime`, `long` cho tiền đồng, `null` và `record`. |
| [PaymentMethod](src/main/java/gym/model/PaymentMethod.java), [CashPayment](src/main/java/gym/model/CashPayment.java), [BankTransfer](src/main/java/gym/model/BankTransfer.java) | `Forms` chọn cách thu tiền. Controller gọi `payment.validate(price)`. Tiền mặt kiểm tra đủ tiền và trả về `null` vì không có mã giao dịch. Chuyển khoản kiểm tra rồi chuẩn hóa mã. | `interface`, `implements`, mẫu thiết kế Strategy và đa hình. |
| [FitnessProfile](src/main/java/gym/model/FitnessProfile.java), [Workout](src/main/java/gym/model/Workout.java) | Hồ sơ lưu điều hội viên chia sẻ. HLV dựa vào đó để giao từng bài. Nhiều bài cùng thời điểm có thể thuộc một buổi. | `record`, constructor kiểm tra dữ liệu, phương thức truy xuất như `w.exercise()`. |
| [GymException](src/main/java/gym/model/GymException.java) | Khi quy tắc bị vi phạm, mã xử lý dùng `throw new GymException(...)`. Giao diện bắt lỗi để báo cho người dùng. | `RuntimeException`, `throw`, `try/catch` và đường đi khi có lỗi. |

**Tự kiểm tra.** Nếu đổi hạn của An thành `null`, ba hàm `isActive(today)`, `status(today)` và `nextStart(today)` trả về gì? Mở `Member.java` để đối chiếu với dự đoán `false`, `"Chưa đăng ký"` và chính ngày `today`.

<a id="controller"></a>
## 3. `controller/` — ai được phép làm gì?

[GymController.java](src/main/java/gym/controller/GymController.java) nhận yêu cầu của giao diện, xác định người đang đăng nhập, áp dụng quy tắc và gọi các DAO. Đọc theo từng nhóm phương thức.

| Đọc theo thứ tự | Điều cần nhận ra |
|---|---|
| `login()` → `account()` → `logout()` | Biến `current` giữ tài khoản trong phiên. `account()` báo lỗi khi chưa đăng nhập. |
| `requireAdmin()` và `requireDesk()` | Staff có thể thêm hội viên. Sửa giá gói hoặc cấp tài khoản cần Admin. |
| `save(Member)`, `save(Trainer)`, `save(Plan)` | Ba phương thức cùng tên, khác kiểu tham số. Đây là **nạp chồng**. Trình biên dịch chọn phương thức dựa trên kiểu đối số. So sánh với **ghi đè** `getCode()` ở phần 2. |
| `register()`, `checkIn()`, `checkOut()` | Theo dõi việc đọc hạn tập, chặn vào trùng, lưu hóa đơn và đóng lượt tập. |
| `myMember()`, `roster()`, `checkMember()`, `assign()`, `complete()` | HLV được xử lý người đang phụ trách. Hội viên được xác định từ phiên đăng nhập. Đọc tiếp điều kiện SQL trong `WorkoutDao`. |

**Bài tập.** Mở `save(Member m)`. Khi thay HLV, vì sao `closePending()` và `members.save(m)` phải nằm trong cùng một giao dịch? Nếu cập nhật hồ sơ thất bại, việc hủy các bài chờ cũng phải được hoàn tác. Nếu chỉ sửa số điện thoại và giữ nguyên HLV, `closePending()` không được gọi.

<a id="dao"></a>
## 4. `dao/` — từ đối tượng Java tới dòng dữ liệu

DAO là viết tắt của *Data Access Object*. JDBC là bộ API Java mà các lớp DAO sử dụng để gửi SQL và nhận kết quả. Bắt đầu bằng [MemberDao.java](src/main/java/gym/dao/MemberDao.java), rồi mới đọc [Database.java](src/main/java/gym/dao/Database.java).

### Lần theo một hội viên

1. **Thêm.** `Forms.member(null)` tạo `new Member(name, phone, trainerId)`. ID bằng 0 nên `MemberDao.save()` chọn `INSERT`. Database cấp ID. Khi màn hình đọc lại danh sách, hội viên có ID thật.
2. **Xem.** `all()` chạy `SELECT`. Mỗi lần `rs.next()` trả về `true`, `read(rs)` tạo một `Member` từ dòng hiện tại. DAO thêm đối tượng vào `ArrayList<Member>` và trả về qua kiểu `List<Member>`.
3. **Sửa.** Form tạo đối tượng mang ID cũ. `save()` chọn `UPDATE ... WHERE id=?`. Lệnh này chỉ sửa tên, số điện thoại và HLV. Hạn tập được xử lý riêng bởi `setExpiry()`.
4. **Lưu trữ.** `archive()` đặt `archived=TRUE` và bỏ phân công HLV. `all()` lọc `archived=FALSE`, còn hóa đơn cũ vẫn tham chiếu được hội viên. Đây là cách dự án thực hiện xóa mềm.

### Đọc tiếp từng DAO

| File | Nội dung cần học | Câu hỏi tự kiểm tra |
|---|---|---|
| [Database](src/main/java/gym/dao/Database.java) | `Connection` giữ kết nối. `prepare()` gắn tham số vào dấu `?` của `PreparedStatement`. `transaction()` dùng `commit`, `rollback` và `finally`. | Nếu cập nhật hạn thành công nhưng ghi hóa đơn lỗi, lệnh nào hoàn tác lần cập nhật? |
| [AccountDao](src/main/java/gym/dao/AccountDao.java) | `link()` cấp tài khoản. `login()` dùng `LEFT JOIN` để lấy hồ sơ nếu có. | Vì sao admin vẫn đăng nhập được dù không có dòng trong `account_links`? |
| [TrainerDao](src/main/java/gym/dao/TrainerDao.java) | `all(boolean admin)` xử lý trường lương theo quyền. `archive()` kiểm tra phân công. | Tại sao phải chuyển hội viên trước khi lưu trữ HLV? |
| [PlanDao](src/main/java/gym/dao/PlanDao.java) | `lock()` đọc gói với `FOR UPDATE`. Trong giao dịch gia hạn, controller đối chiếu tên, giá và thời hạn với gói trên form. | Điều gì xảy ra nếu giá thay đổi khi form đang mở? |
| [ActivityDao](src/main/java/gym/dao/ActivityDao.java) | `addInvoice()` lưu thông tin lúc thu. `requireOutside()`, `enter()` và `leave()` quản lý lượt tập. | Tại sao sửa giá gói không làm đổi doanh thu đã thu? |
| [WorkoutDao](src/main/java/gym/dao/WorkoutDao.java) | `saveProfile()`, `list()`, `save()`, `cancel()` và `complete()`. Đọc kỹ phần `WHERE`. | Vì sao chỉ biết mã bài tập vẫn chưa đủ để báo hoàn thành? |
| [SampleData](src/main/java/gym/dao/SampleData.java) | `initialize()` kiểm tra dữ liệu hiện có. `populate()` và `coaching()` chuẩn bị ví dụ demo. | Vì sao mở lại app không tạo thêm 28 hội viên? |

**Bài tập.** Trong `MemberDao.all()`, chỉ ra câu SQL, biến giữ kết quả và dòng biến dữ liệu thành đối tượng. Cú pháp `try (var ps = ...; var rs = ...)` gọi là *try-with-resources*. Java tự đóng hai tài nguyên khi ra khỏi khối, kể cả lúc có lỗi.

<a id="sql"></a>
## 5. `src/main/resources/` — hiểu 9 bảng trong `schema.sql`

Mở [schema.sql](src/main/resources/schema.sql). Đọc tên bảng, tìm khóa chính `PRIMARY KEY`, rồi lần theo khóa ngoại `FOREIGN KEY`. Đọc `UNIQUE` để biết giá trị nào không được lặp.

| Nhóm bảng | Quan hệ cần vẽ được |
|---|---|
| `accounts`, `account_links` | Một tài khoản có thể chưa gắn hồ sơ. Khi cấp tài khoản cho HLV hoặc hội viên, `AccountDao.link()` điền một trong hai cột mã tương ứng. |
| `trainers`, `members` | Một HLV có thể phụ trách nhiều hội viên. Mỗi hội viên có tối đa một HLV hiện tại. Chưa phân công thì `trainer_id` là `NULL` trong SQL, được biểu diễn bằng 0 trong `Member`. |
| `plans`, `invoices` | Mỗi hóa đơn tham chiếu một gói và một hội viên. Một hội viên có thể có nhiều hóa đơn qua các lần gia hạn. Mã chuyển khoản `transfer_ref` là duy nhất khi có giá trị. |
| `visits` | Một hội viên có nhiều lượt tập. Khi vào, `active_member` chứa mã hội viên và có ràng buộc duy nhất. Khi ra, cột này về `NULL`, còn `member_id` vẫn giữ lịch sử. |
| `fitness_profiles`, `workouts` | `fitness_profiles.member_id` vừa là khóa chính vừa là khóa ngoại. Mỗi hội viên có tối đa một hồ sơ thể trạng và có thể nhận nhiều bài tập. Mỗi bài lưu cả mã người giao và mã người nhận. |

**Tự kiểm tra.** Vẽ ba bảng `trainers`, `members`, `workouts`. Nếu đã có `members.trainer_id` thì vì sao bài tập vẫn cần `workouts.trainer_id`? Thử đổi HLV trên giấy. Một cột cho biết ai đang phụ trách, cột kia cho biết ai đã giao bài cụ thể.

<a id="view"></a>
## 6. `view/` — lần từ nút bấm đến phương thức Java

Swing xử lý giao diện theo sự kiện. Ví dụ trong [Pages.java](src/main/java/gym/view/Pages.java), `() -> forms.member(grid.selected())` là một hàm được truyền cho nút **Sửa**. Chỉ khi có sự kiện bấm nút thì chương trình mới lấy dòng đang chọn và mở form.

| Thứ tự | File | Cần học tới mức nào |
|---|---|---|
| 1 | [LoginPanel](src/main/java/gym/view/LoginPanel.java), [MainPanel](src/main/java/gym/view/MainPanel.java) | Biết `JTextField` và `JPasswordField` nhận dữ liệu, `JButton` phát sự kiện. Tìm chỗ chọn menu theo vai trò và `open()` thay nội dung trang. |
| 2 | [Pages](src/main/java/gym/view/Pages.java), [Forms](src/main/java/gym/view/Forms.java) | `Pages` tạo bảng và nút. `Forms` dùng hộp thoại, tạo đối tượng rồi gọi controller. Theo dõi `show()` khi lưu thành công, khi hủy và khi có `GymException`. |
| 3 | [CoachingPanel](src/main/java/gym/view/CoachingPanel.java) | `program()` lấy đúng hội viên và giáo án. `exercise()` dựng thẻ bài tập. Phân biệt với `Forms.exercise()` mở hộp thoại giao hoặc sửa bài. |
| 4 | [DataTable](src/main/java/gym/view/DataTable.java) | `DataTable<T>` dùng một lớp bảng cho nhiều kiểu dữ liệu. `selected()` đổi chỉ số dòng đang hiển thị sang chỉ số gốc sau khi sắp xếp hoặc lọc. |
| 5 | [Dashboard](src/main/java/gym/view/Dashboard.java) | Tìm vòng lặp đếm hội viên còn hạn, lượt vào hôm nay và cộng doanh thu theo tháng thu. |
| 6 | [Ui](src/main/java/gym/view/Ui.java), [Symbol](src/main/java/gym/view/Symbol.java) | `Ui.button()` gắn `addActionListener`. `Ui.run()` xử lý lỗi. `Ui.theme()` chọn giao diện FlatLaf. `Symbol.paintIcon()` vẽ biểu tượng. Có thể để phần tọa độ vẽ sau cùng. |

**Bài tập.** Mở trang Hội viên, sắp xếp tên rồi chọn dòng đầu và bấm Sửa. Kiểm tra tên trong form, sau đó bấm Hủy. Tìm `convertRowIndexToModel()` và giải thích lỗi có thể xảy ra nếu lấy thẳng `items.get(0)`.

<a id="util"></a>
## 7. `util/` — theo dõi một lần đăng nhập

[Passwords.java](src/main/java/gym/util/Passwords.java) chứa các phương thức `static`. `AccountDao` gọi trực tiếp `Passwords.hash(...)` và `Passwords.matches(...)`.

- Khi tạo tài khoản, `hash()` sinh một dãy byte ngẫu nhiên gọi là *salt*. `derive()` dùng PBKDF2 với mật khẩu và salt. Dữ liệu lưu gồm salt và kết quả tính, được biểu diễn bằng Base64.
- Khi đăng nhập, `matches()` lấy lại salt đã lưu, tính với mật khẩu vừa nhập rồi so sánh hai kết quả. Nếu khớp, `AccountDao.login()` còn kiểm tra vai trò và hồ sơ liên kết.

**Tự kiểm tra.** Hai người đặt cùng mật khẩu có nhất thiết nhận cùng chuỗi lưu trữ không? Không, vì mỗi lần tạo có salt ngẫu nhiên riêng. Khi ôn OOP, hãy tập trung giải thích phương thức `static` và cách hai lớp gọi nhau.

<a id="test"></a>
## 8. `src/test/java/gym/` — dùng test để hiểu quy tắc

| File | Đọc gì trước | Thử dự đoán |
|---|---|---|
| [GymTest](src/test/java/gym/GymTest.java) | `dateRules()`, `validation()` rồi `workflow()` | Hết hạn hôm nay có vào được không? Dùng lại mã chuyển khoản có làm tăng hạn không? |
| [CoachingTest](src/test/java/gym/CoachingTest.java) | `workflow()` tạo các phiên riêng cho quản lý, HLV và hội viên | Khi đã đổi HLV, HLV cũ còn giao được bài cho người đó không? |
| [view/ScreenTest](src/test/java/gym/view/ScreenTest.java) | `screens()` mô phỏng bấm nút, chuyển trang, tìm kiếm và vẽ ảnh | Khi đăng nhập bằng tài khoản hội viên, nút đăng ký gói tại quầy có xuất hiện không? |

`@Test` đánh dấu bài kiểm thử. `assertEquals(mongĐợi, thựcTế)` so sánh hai giá trị. `assertThrows(...)` xác nhận một thao tác phải phát sinh lỗi. Các bài JUnit dùng H2 trong bộ nhớ, tách khỏi dữ liệu demo.

Trong PowerShell tại thư mục chứa `pom.xml`, với JDK 21, chạy một bài trước rồi chạy cả bộ.

```powershell
.\mvnw.cmd "-Dtest=GymTest#dateRules" test
.\mvnw.cmd test
```

**Bài tập.** Dựa vào `dateRules()`, thử hai hạn `today.plusDays(6)` và `today.plusDays(7)`. Trường hợp đầu cho ra “Sắp hết hạn”, trường hợp sau là “Đang tập”. Tìm phép so sánh trong `Member.status()` quyết định ranh giới này.

<a id="uml"></a>
## 9. `docs/` và các thư mục hỗ trợ

Trong `docs/`, file `.png` là ảnh xem ngay, file `.puml` là mã PlantUML để sửa sơ đồ. Mỗi loại sơ đồ trả lời một câu hỏi khác nhau.

| Tài liệu | Cách luyện nói |
|---|---|
| [Use case](docs/chuc-nang.png) | Chọn một vai trò rồi kể hai việc họ làm được và một việc họ bị chặn. |
| [Class diagram](docs/lop.png) | Chỉ ra quan hệ kế thừa của `Person`, quan hệ triển khai `PaymentMethod` và quan hệ một HLV với nhiều hội viên. |
| [Sequence giao bài](docs/giao-bai.png) và [sequence gia hạn](docs/gia-han.png) | Đọc từ trên xuống. Với mỗi mũi tên, tìm bên gọi và phương thức được gọi trong IDE. |
| [Ôn bảo vệ](docs/ON-BAO-VE.md) | Dùng lịch học 7 ngày, bài tập và câu hỏi vấn đáp sau khi đã đọc các thư mục. |

### Các thư mục chỉ cần biết công dụng

Một số thư mục bên dưới xuất hiện sau khi chạy hoặc đóng gói. Bản ZIP mã nguồn có thể chưa có chúng.

| Vị trí | Công dụng và điều cần nhớ |
|---|---|
| [.mvn/wrapper](.mvn/wrapper/maven-wrapper.properties), `mvnw.cmd`, `mvnw` | Maven Wrapper chọn phiên bản Maven cho dự án. Dùng `mvnw.cmd` trên Windows. [pom.xml](pom.xml) khai báo Java 21, thư viện, kiểm thử và cách đóng gói JAR. |
| `target/` | Maven tạo `classes/` và `test-classes/` chứa mã đã biên dịch. `surefire-reports/` chứa báo cáo test. `generated-sources/`, `generated-test-sources/`, `maven-status/` và `maven-archiver/` phục vụ quá trình build. Lệnh `clean` dọn thư mục này. Hãy sửa mã ở `src/`. |
| `data/` | Chứa file H2 `student.mv.db` trong thư mục chạy. Chạy từ IDE và từ `dist/GymProStudent/` có thể mở hai file dữ liệu khác nhau. |
| `dist/` | Chứa bản nén mã nguồn và bản chạy Windows. Trong `dist/GymProStudent/`, `runtime/` chứa Java đi kèm, `docs/` chứa tài liệu, `data/` lưu dữ liệu demo sau khi mở. [Chay-GymPro.cmd](Chay-GymPro.cmd) ưu tiên chạy JAR có sẵn. |
| `.git/`, `.tools/` | Git quản lý lịch sử trong `.git/`. `.tools/` chứa công cụ và bản thử cục bộ. Không cần học mã trong hai thư mục này để trình bày nghiệp vụ. |

<a id="demo"></a>
## 10. Ghép các thư mục thành hai câu trả lời khi bảo vệ

### Tình huống A. HLV giao bài riêng cho hội viên

1. **View.** `CoachingPanel.program()` tải hồ sơ của người được chọn. HLV đọc mục tiêu và lưu ý, bấm **Giao bài tập**. `Forms.exercise()` nhận nội dung do HLV nhập.
2. **Model.** `new Workout(...)` kiểm tra tên bài, thời gian và khối lượng. Mỗi đối tượng mang mã hội viên và mã HLV.
3. **Controller.** `assign()` đối chiếu người giao với tài khoản đang đăng nhập. `checkMember()` đọc lại phân công hiện tại. Nếu đã đổi HLV thì thao tác bị chặn.
4. **DAO và SQL.** `WorkoutDao.save()` thêm bài vào `workouts` khi ID bằng 0. Khi sửa bài, câu SQL giới hạn đúng người, đúng HLV và đúng trạng thái.
5. **Phản hồi.** Hội viên bấm **Hoàn thành**. `GymController.complete()` lấy ID từ phiên. `WorkoutDao.complete()` chỉ cập nhật bài chưa hoàn thành, chưa hủy và đã đến ngày tập. HLV làm mới giáo án để đọc phản hồi.

**Nói thử trong 30 giây.** “Hội viên chia sẻ mục tiêu qua FitnessProfile. HLV đọc hồ sơ rồi chọn bài và khối lượng phù hợp. Mỗi Workout ghi người giao và người nhận. Hệ thống kiểm tra lại phân công trước khi ghi. Sau buổi tập, hội viên có thể gửi cảm nhận để HLV điều chỉnh buổi sau.”

### Tình huống B. Gia hạn gói khi gói cũ còn hiệu lực

Giả sử hôm nay là 14/12/2026, hạn hiện tại là 20/12/2026 và khách mua thêm một tháng.

| Điểm dừng trong IDE | Giá trị hoặc hành vi cần quan sát |
|---|---|
| `Forms.register()` | Gói đã chọn và kiểu thực tế của `strategy` là `CashPayment` hoặc `BankTransfer`. |
| `GymController.register()` | Kiểm tra quyền tại quầy, đọc lại hội viên và gói, đối chiếu thông tin gói. |
| `Member.nextStart()` và `Plan.endDate()` | Ngày bắt đầu là 21/12/2026. Cộng một tháng rồi trừ một ngày, hạn mới là 20/01/2027. |
| `MemberDao.setExpiry()` và `ActivityDao.addInvoice()` | Sau khi xác nhận cách thu tiền, hệ thống cập nhật hạn và ghi hóa đơn trong cùng giao dịch. |
| `Database.transaction()` | Hai lệnh thành công thì `commit()`. Nếu ghi hóa đơn lỗi do trùng mã chuyển khoản, `rollback()` đưa hạn về 20/12/2026. |

### Tự chấm trước khi đóng IDE

- [ ] Tôi giải thích được `this(...)`, `super(...)` và `@Override` bằng ba lớp đầu tiên.
- [ ] Tôi chỉ ra được một ví dụ nạp chồng, một ví dụ ghi đè và một ví dụ Strategy.
- [ ] Tôi lần được từ một nút Swing tới câu SQL rồi quay lại màn hình.
- [ ] Tôi giải thích được quyền của bốn vai trò và lý do phải kiểm tra lại phân công HLV.
- [ ] Tôi dự đoán được kết quả của hai tình huống trên và biết mở bài test nào để kiểm chứng.

Nếu hôm nay chỉ có **45 phút**, dành 15 phút đọc ba lớp đầu, 15 phút chạy ví dụ `ThuOOP` và 15 phút tự vẽ lại quan hệ giữa `Person`, `Member` và `Trainer`. Đến khi giải thích được bốn dòng kết quả bằng lời, hãy chuyển sang `PaymentMethod`.
