# TechStore | Quản lý cửa hàng điện thoại

TechStore là ứng dụng Java Swing quản lý sản phẩm, khách hàng, nhập hàng, bán hàng, nhân viên và thống kê. Ứng dụng chạy cục bộ bằng JDK 17, lưu dữ liệu trong thư mục `data/` và không cần cài thêm thư viện hay máy chủ cơ sở dữ liệu.

## Chạy trên Windows

1. Cài JDK 17 và kiểm tra bằng `java -version` trong PowerShell.
2. Tải ZIP từ GitHub rồi giải nén vào thư mục có quyền ghi, hoặc chạy `git clone https://github.com/cqhvn22/QL_cua_hang_dien_thoai.git`.
3. Mở thư mục chứa `TechStore.jar` và chạy [Chay-TechStore.cmd](Chay-TechStore.cmd). Nếu dùng PowerShell, chạy `java -jar TechStore.jar` tại chính thư mục đó.
4. Đăng nhập bằng một trong hai tài khoản mẫu. Dùng tài khoản quản lý để xem đầy đủ số liệu và chức năng.

| Vai trò | Tên đăng nhập | Mật khẩu mẫu | Quyền chính |
|---|---|---|---|
| Quản lý | `admin` | `admin123` | Có các quyền của nhân viên, quản lý tài khoản, xem doanh thu và thống kê, xóa sản phẩm hoặc khách hàng chưa gắn với chứng từ |
| Nhân viên | `nhanvien` | `123456` | Tra cứu, thêm và sửa danh mục, xem cảnh báo tồn kho, nhập hàng, bán hàng, xem doanh số cá nhân và xuất lại hóa đơn mình lập |

Mật khẩu phân biệt chữ hoa, chữ thường và khoảng trắng. Các tài khoản trên chỉ dùng để thực hành. Mỗi thư mục dữ liệu chỉ mở được trong **một cửa sổ TechStore** tại một thời điểm.

## Số liệu để đối chiếu khi demo

Bản tải từ GitHub đã có [thư mục dữ liệu](data/). Khi đăng nhập bằng `admin`, mở **Thống kê → Bỏ lọc** để xem toàn bộ hóa đơn của tất cả thu ngân. Bảng dưới đây ghi số liệu trước khi bạn thực hiện thêm giao dịch.

| Chỉ tiêu | Dữ liệu đi kèm GitHub | Cửa hàng mới khởi tạo |
|---|---:|---:|
| Tài khoản | 2 | 2 |
| Mã sản phẩm | 7 | 7 |
| Tổng số máy tồn kho | 63 | 66 |
| Mã sản phẩm còn tối đa 5 máy | 3 | 2 |
| Khách hàng | 3 | 3 |
| Phiếu nhập | 1 | 1 |
| Hóa đơn | 3 | 2 |
| Số máy đã bán | 6 | 3 |
| Tiền hàng trước giảm giá | 142.940.000 đ | 75.470.000 đ |
| Tổng giảm giá | 1.500.000 đ | 1.500.000 đ |
| **Doanh thu sau giảm giá** | **141.440.000 đ** | **73.970.000 đ** |

Ba hóa đơn đi kèm có số tiền thanh toán lần lượt là `HD001` (29.490.000 đ), `HD002` (44.480.000 đ) và `HD261222224946790` (67.470.000 đ). Ở **Tổng quan**, ba mã có cảnh báo tồn kho là `DT04` (5 máy), `DT06` (3 máy) và `DT07` (2 máy).

[Cơ chế khởi tạo](src/util/DataInitializer.java) tạo cửa hàng mẫu khi chưa có cả năm tệp `.dat` và chưa có thư mục `data/invoices/`. Để thử bộ số liệu mới khởi tạo, sao chép riêng `TechStore.jar` và `Chay-TechStore.cmd` sang một thư mục trống rồi chạy tại đó. Giữ nguyên thư mục dữ liệu gốc.

### Thử một giao dịch bán hàng

Dùng **bản sao cả thư mục dự án** nếu muốn giữ nguyên số liệu đi kèm GitHub. Thanh toán thành công sẽ ghi giao dịch vào dữ liệu của bản đang chạy.

1. Đăng nhập bằng `admin`, vào **Bán hàng**, tìm `DT04` và nhấp đúp để thêm 1 máy giá 21.990.000 đ.
2. Giữ **Khách lẻ**, nhập giảm giá `500000` và kiểm tra số tiền khách phải trả là **21.490.000 đ**.
3. Bấm **Thanh toán và xuất hóa đơn** một lần. Tệp TXT tự mở để bạn kiểm tra mã máy, tên đầy đủ, số lượng và số tiền.
4. Vào **Sản phẩm** để kiểm tra `DT04` còn **4 máy**. Trong **Thống kê**, chọn **Bỏ lọc**. Kết quả dự kiến là **4 hóa đơn, 7 máy đã bán và 162.930.000 đ doanh thu**.

## Quy tắc nghiệp vụ

### Sản phẩm và khách hàng

- Có thể nhập tồn ban đầu khi thêm sản phẩm. Khi sửa, ô tồn kho bị khóa. Nhập hàng và bán hàng sẽ cập nhật tồn kho theo chứng từ.
- Chọn một dòng trong bảng trước khi cập nhật hoặc xóa. Nếu giá bán, giá nhập hoặc tồn kho đã thay đổi kể từ lúc chọn, hãy chọn lại sản phẩm để xem số liệu mới.
- Mã `KH_LE` dành riêng cho khách lẻ. Khi thêm khách hàng vào danh mục, số điện thoại phải bắt đầu bằng 0 và có 10 hoặc 11 chữ số.

### Nhập hàng

Trong **Nhập hàng → Lập phiếu nhập hàng**, nhập nhà cung cấp, chọn sản phẩm, nhập số lượng và giá rồi bấm **+ Thêm vào phiếu**. Kiểm tra các dòng trước khi chọn **Lưu phiếu nhập hàng**.

Các dòng liên tiếp cùng mã và cùng giá được gộp. Các mức giá khác nhau được giữ theo thứ tự nhập. Giá vốn của mỗi sản phẩm cập nhật theo giá nhập dương cuối cùng trên phiếu. Giá nhập bằng 0 vẫn tăng tồn kho và giữ nguyên giá vốn trước đó. Sau khi lưu, phần mềm chọn phiếu vừa lập ở thẻ **Lịch sử nhập hàng**.

### Bán hàng và hóa đơn

- Số lượng phải là số nguyên dương. Giảm giá tính bằng đồng, từ 0 đến tổng tiền hàng. Xóa món cuối cùng sẽ đưa giảm giá về 0.
- Khi thanh toán, phần mềm kiểm tra lại giá và tồn kho. Nếu giá thay đổi, bỏ sản phẩm khỏi giỏ rồi thêm lại. Người lập hóa đơn và phiếu nhập được lấy từ phiên đăng nhập.
- Hóa đơn và thay đổi tồn kho được lưu cùng nhau. Sau khi xuất hoặc xuất lại, ứng dụng tự mở tệp TXT bằng trình đọc mặc định. Nếu không mở được, hãy xem tệp trong `data/invoices/`. Thống kê đọc từ `invoices.dat`, nên số tệp TXT có thể ít hơn số hóa đơn.
- Nếu phần mềm báo **đã lưu hóa đơn và trừ kho** nhưng xuất TXT thất bại, hãy chọn **Xuất lại TXT** thay vì thanh toán lần nữa. Nhân viên nhập mã hóa đơn mình lập ở **Bán hàng**. Quản lý có thể chọn bất kỳ hóa đơn nào trong **Thống kê** để xuất lại.

### Thống kê và nhân viên

- Trong **Thống kê**, chọn **Theo tháng** hoặc **Theo năm** để mở danh sách các kỳ có hóa đơn, từ mới nhất đến cũ nhất. **7 ngày gần nhất** gồm hôm nay và 6 ngày trước.
- Thẻ **Hóa đơn và sản phẩm** cho phép tìm theo mã hóa đơn, tên khách hoặc số điện thoại. Quản lý có thể lọc theo thu ngân. Biểu đồ hiển thị doanh thu sau giảm giá theo ngày hoặc theo tháng khi xem cả năm. Bảng bán chạy tính tiền hàng trước giảm giá.
- Thẻ **Doanh số nhân viên** so sánh tất cả tài khoản trong kỳ đã chọn, kể cả quản lý bán hàng và người có doanh số bằng 0. Mỗi người có một thanh ngang, xếp từ doanh số sau giảm giá cao nhất xuống thấp nhất. Bộ lọc thu ngân và từ khóa của thẻ hóa đơn không làm ẩn nhân viên trên biểu đồ.
- Chọn **Xuất danh sách** để lưu tệp TXT theo kỳ đang xem. Mỗi nhân viên có một dòng gồm họ tên, tài khoản, số hóa đơn, số máy đã bán và doanh số sau giảm giá. Trong menu **Doanh số**, nhân viên chỉ xem và xuất dữ liệu của chính mình.
- Trong **Nhân viên**, quản lý có thể thêm tài khoản, sửa hồ sơ, lọc theo vai trò hoặc trạng thái và chọn **Xem hóa đơn** để đối chiếu giao dịch theo thu ngân.
- Tên đăng nhập dài 3–32 ký tự, gồm chữ cái không dấu, chữ số, dấu chấm, gạch dưới hoặc gạch ngang. Sau khi tạo tài khoản hoặc đặt lại mật khẩu, người dùng phải đổi mật khẩu tạm khi đăng nhập. Mật khẩu mới dài 8–128 ký tự, khác mật khẩu cũ và không có khoảng trắng ở hai đầu.
- Chỉ xóa được tài khoản đã khóa và chưa lập chứng từ. Với tài khoản đã có giao dịch, dùng **Khóa** để giữ lịch sử. Tài khoản `admin` mặc định và tài khoản đang đăng nhập được bảo vệ khỏi thao tác đổi vai trò, khóa, đặt lại mật khẩu và xóa.
- Cả hai vai trò có thể chọn **Tài khoản → Đổi mật khẩu**. Đăng xuất sẽ xóa giỏ hàng và phiếu nhập đang soạn.

## Bảo quản dữ liệu

Đóng ứng dụng trước khi sao lưu toàn bộ `data/`. Năm tệp chính là `users.dat`, `products.dat`, `customers.dat`, `imports.dat` và `invoices.dat`. Khi chạy từ IDE, đặt thư mục làm việc tại gốc dự án để mở đúng bộ dữ liệu.

Nếu thiếu hoặc hỏng tệp, giữ nguyên thư mục và kiểm tra bản sao lưu cùng thời điểm. Tệp `.pending` giúp phục hồi giao dịch bị gián đoạn khi mở lại. Các tệp `.bak` chỉ dự phòng cho lần ghi gần nhất. Chỉ mở dữ liệu từ nguồn tin cậy. Tránh đưa thông tin khách hàng, tài khoản và bản sao lưu thực tế lên kho mã nguồn.

## Biên dịch và kiểm thử

Từ thư mục gốc, dùng PowerShell với JDK 17 để biên dịch và chạy mã nguồn.

```powershell
javac -encoding UTF-8 -d bin -sourcepath src src/Main.java
java -cp bin Main
```

Sau khi đóng ứng dụng, có thể đóng gói lại bằng công cụ `jar` trong thư mục `bin` của JDK.

```powershell
jar --create --file TechStore.jar --main-class Main -C bin .
```

Chạy [bộ kiểm thử](tests/run.ps1) trên Windows có môi trường đồ họa.

```powershell
.\tests\run.ps1
```

Mỗi lần chạy tạo một thư mục `KiemThu-...` riêng chứa dữ liệu thử, nhật ký và ảnh giao diện. Lần chạy trên mã nguồn [`0c27494`](https://github.com/cqhvn22/QL_cua_hang_dien_thoai/commit/0c27494469874240f30ddeccf729804c13b0d4d1) ghi nhận **97 lượt kiểm tra đạt**, gồm các tình huống lưu và mở lại dữ liệu, lỗi ghi tệp, nhập hàng, thanh toán, phân quyền, thống kê và hiển thị Swing ở 10 kích thước cửa sổ.
