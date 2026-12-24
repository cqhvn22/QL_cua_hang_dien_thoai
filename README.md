# TechStore | Quản lý cửa hàng điện thoại

Ứng dụng Java Swing chạy cục bộ trên một máy, dùng JDK 17 và không cần thư viện ngoài.

## Chạy thử trên Windows

1. Giải nén gói TechStore-Nhom5.zip vào **thư mục mới có quyền ghi**.
2. Mở thư mục TechStore-Nhom5 và chạy `Chay-TechStore.cmd`. Hoặc mở PowerShell tại thư mục có `TechStore.jar` và gõ `java -jar TechStore.jar`.
3. Đăng nhập bằng một tài khoản mẫu trong bảng. Hai ô đăng nhập ban đầu để trống. Có thể nhấn Enter để đăng nhập.

| Vai trò | Tên đăng nhập | Mật khẩu mẫu | Quyền |
|---|---|---|---|
| Quản lý | admin | admin123 | Có các quyền của nhân viên, quản lý tài khoản, xóa bản ghi chưa liên kết chứng từ và xem thống kê theo thu ngân |
| Nhân viên | nhanvien | 123456 | Tra cứu, thêm và sửa danh mục, nhập hàng, bán hàng, xem cảnh báo kho |

Tài khoản mẫu dành cho thực hành. Cả hai vai trò có thể đổi mật khẩu từ menu Tài khoản. Chỉ quản lý được cấp tài khoản trong mục Nhân viên. Khi khởi tạo cửa hàng mới, số liệu mẫu gồm 7 sản phẩm, 3 khách hàng, 1 phiếu nhập và 2 hóa đơn với doanh thu 73.970.000 đồng. Bộ dữ liệu cũ được đối chiếu riêng có 5 hóa đơn với doanh thu 213.950.000 đồng và không nằm trong gói ZIP.

## Thao tác

- **Tổng quan** hiển thị các máy còn từ 5 chiếc trở xuống. Quản lý có thể xem thêm doanh thu, hóa đơn và sản phẩm bán chạy.
- **Sản phẩm và Khách hàng** hỗ trợ tìm kiếm, chọn dòng để sửa và làm mới biểu mẫu khi muốn nhập bản ghi khác.
- **Nhập hàng** cho phép thêm từng dòng trước khi lưu cả phiếu. Hai dòng cùng mã nhưng khác giá nhập được giữ riêng. Xem lại ở thẻ Lịch sử nhập hàng.
- **Bán hàng** cho phép nhấp đúp sản phẩm để thêm vào giỏ, sửa số lượng, chọn khách hàng hoặc giữ Khách lẻ. Nhập giảm giá nếu có, sau đó bấm **Thanh toán và xuất hóa đơn**. Phần mềm ghi nhận số tiền sau giảm giá, trừ kho và tự lưu hóa đơn TXT. Chọn **Mở hóa đơn** để xem ngay.
- **Xuất lại TXT** dùng khi giao dịch đã lưu nhưng chưa có bản in. Dùng mã hóa đơn của mình ở Bán hàng hoặc chọn hóa đơn trong Thống kê nếu là quản lý. Không thanh toán lần nữa. Tệp nằm trong `data/invoices/`.
- **Nhân viên → Thêm nhân viên** cho phép quản lý nhập họ tên, thông tin liên hệ, vai trò và mật khẩu tạm. Tên đăng nhập dài 3–32 ký tự gồm chữ cái không dấu, số hoặc các dấu . _ - và không thay đổi sau khi tạo.
- **Nhân viên → Sửa hồ sơ** dùng để đổi thông tin liên hệ và vai trò. Có thể tìm theo tên, tên đăng nhập, điện thoại hoặc email, rồi lọc theo vai trò và trạng thái. Chọn một dòng để xem số phiếu nhập và hóa đơn. Bấm **Xem hóa đơn** để chuyển sang Thống kê theo thu ngân đã chọn.
- **Đặt lại mật khẩu** cấp mật khẩu tạm. Sau khi tạo hoặc đặt lại, người dùng phải thay mật khẩu tạm trước khi vào ứng dụng. Mật khẩu mới dài 8–128 ký tự, khác mật khẩu hiện tại và không có khoảng trắng ở hai đầu. Khi đang đăng nhập, chọn **Tài khoản → Đổi mật khẩu** và nhập mật khẩu hiện tại.
- **Khóa** ngăn đăng nhập và giữ lịch sử chứng từ. Chọn **Mở khóa** để cho phép đăng nhập lại. Chỉ xóa được tài khoản đã khóa chưa lập hóa đơn hay phiếu nhập. Hệ thống chặn đổi vai trò, khóa, đặt lại mật khẩu và xóa đối với tài khoản đang đăng nhập và tài khoản admin mặc định.
- **Thống kê** cho phép lọc theo thời gian và thu ngân, tìm theo mã hóa đơn, tên khách hoặc số điện thoại. Các chỉ tiêu, biểu đồ và bảng bán chạy cùng sử dụng danh sách hóa đơn sau khi lọc. Nhấn **Bỏ lọc** để xem lại toàn bộ. Bảy ngày gần nhất gồm hôm nay và sáu ngày trước.
- **Tài khoản → Đăng xuất** xóa giỏ hàng và phiếu đang soạn. Hoàn tất giao dịch trước khi đổi người dùng.

Cửa sổ khởi động trong vùng màn hình khả dụng, tối đa 1360 × 850. Khi thu nhỏ, menu bên chuyển thành danh sách phía trên, các vùng có thể xếp dọc. Cuộn trang và bảng để xem nội dung còn lại. Ở chiều rộng dưới 460 điểm ảnh có thể cần cuộn ngang.

## Bảo quản dữ liệu

Thư mục làm việc quyết định vị trí `data/`. Tệp CMD luôn chuyển về thư mục chứa nó. Khi mở từ IDE, đặt thư mục làm việc tại gốc dự án. Mỗi kho chỉ được mở một lần qua Main.

Đóng ứng dụng và sao lưu toàn bộ `data/` trước khi nâng cấp. Năm tệp chính là users.dat, products.dat, customers.dat, imports.dat và invoices.dat. Nếu tệp hỏng hoặc bộ tệp không đầy đủ, giữ nguyên thư mục và kiểm tra bản sao lưu cùng thời điểm. Không xóa từng tệp để đặt lại số liệu. Chỉ dùng dữ liệu từ nguồn tin cậy.

Thay đổi kho và chứng từ được ghi trong cùng một đợt. Dấu .pending giúp khôi phục lần ghi bị gián đoạn khi mở lại. Các tệp .bak chỉ dự phòng cho lần ghi gần nhất. Mật khẩu mới dùng PBKDF2 với salt riêng. Mật khẩu cũ chuyển sang dạng băm sau khi đăng nhập thành công. Bản sao lưu cũ có thể còn mật khẩu chưa băm, vì vậy cần giới hạn người truy cập.

## Biên dịch và kiểm thử

Mở PowerShell tại gốc dự án. Dùng hai lệnh sau để chạy trực tiếp mã nguồn sau khi sửa.

```powershell
javac -encoding UTF-8 -d bin -sourcepath src src/Main.java
java -cp bin Main
```

Để đóng gói lại từ các lớp vừa biên dịch, chạy `jar --create --file TechStore.jar --main-class Main -C bin .` bằng công cụ jar trong thư mục bin của JDK.

Chạy `.\tests\run.ps1` trên Windows có môi trường đồ họa và JDK 17. Mỗi lần chạy tạo thư mục KiemThu-... riêng có dữ liệu thử, nhật ký và ảnh. Bộ thử gồm 35 ca chính. Các ca TC21–TC35 trong tests/StaffCheck.java kiểm tra quản lý nhân viên, mật khẩu, phân quyền và thống kê theo thu ngân. Bộ thử biên dịch lại từ src, kiểm tra dịch vụ, lưu và đọc lại sau khi khởi động, lỗi tệp, giao diện và thanh toán. Chế độ kiểm tra bản sao dữ liệu cũ được thực hiện riêng, không nằm trong lần chạy mặc định.

Bộ thử Swing điều khiển thành phần và trình xử lý sự kiện, kết xuất ảnh từ cửa sổ ở 10 kích thước từ 355 × 320 đến 1920 × 1080. Kết quả phụ thuộc hệ điều hành, phông chữ và tỉ lệ hiển thị. Chưa khảo sát người dùng thực tế hay thử tải dài hạn.

Mã nguồn nằm trong src với các gói model, repository, service, controller, view, util và exception. Các tệp kiểm thử nằm trong tests. Thư mục Kiem-tra-TechStore nếu có trong bản làm việc lưu kết quả đối chiếu trước khi sửa.

## Tra cứu mã nguồn khi thuyết trình

Mở [bảng tra cứu](TRA_CUU.md) để tìm tên hàm, tên biến cũ và vị trí trong phiên bản tiếng Việt. Tên lớp, gói và đường dẫn dữ liệu giữ nguyên.

| Chức năng | Vị trí | Hàm | Nhiệm vụ |
|---|---|---|---|
| Đăng nhập | [LoginPanel.java · dòng 126](src/view/LoginPanel.java#L126) | `xuLyDangNhap()` | Nhận tài khoản, xử lý mật khẩu tạm và mở phiên. |
| Phân quyền | [MainLayout.java · dòng 141](src/view/MainLayout.java#L141) | `chuyenTrang()` | Chọn trang và kiểm tra quyền truy cập. |
| Nhân viên | [UserService.java · dòng 110](src/service/UserService.java#L110) | `taoTaiKhoan()` | Kiểm tra tên đăng nhập, băm mật khẩu tạm và lưu tài khoản. |
| Sản phẩm | [ProductService.java · dòng 35](src/service/ProductService.java#L35) | `themSanPham()` | Kiểm tra thông tin và từ chối mã đã tồn tại. |
| Khách hàng | [CustomerService.java · dòng 66](src/service/CustomerService.java#L66) | `timKhachHang()` | Tìm khách theo từ khóa. |
| Nhập hàng | [ImportService.java · dòng 32](src/service/ImportService.java#L32) | `lapPhieuNhap()` | Kiểm tra phiếu, cộng tồn và ghi phiếu nhập. |
| Giỏ hàng | [SalesPanel.java · dòng 341](src/view/SalesPanel.java#L341) | `themVaoGio()` | Kiểm tra số lượng, gộp sản phẩm cùng mã. |
| Tổng tiền | [SalesPanel.java · dòng 457](src/view/SalesPanel.java#L457) | `tinhLaiTien()` | Trừ giảm giá và cập nhật nút thanh toán. |
| Thanh toán | [SalesPanel.java · dòng 474](src/view/SalesPanel.java#L474) | `thanhToan()` | Tạo hóa đơn từ giỏ và gọi lớp nghiệp vụ. |
| Ghi hóa đơn | [SalesService.java · dòng 35](src/service/SalesService.java#L35) | `lapHoaDon()` | Kiểm tra giá và tồn, lưu hóa đơn, trừ kho và xuất TXT. |
| Thống kê | [StatisticsPanel.java · dòng 270](src/view/StatisticsPanel.java#L270) | `apDungBoLoc()` | Lọc hóa đơn theo thời gian, thu ngân và từ khóa. |
| Lưu dữ liệu | [FileIOUtil.java · dòng 62](src/util/FileIOUtil.java#L62) | `luuDongBo()` | Ghi các tệp trong cùng một giao dịch. |
