# Tra cứu tên biến và hàm trong TechStore

## Các chức năng thường gặp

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

## Đối chiếu với tài liệu cũ

Dùng Ctrl + F để tìm theo tên lớp hoặc tên cũ. Bảng dưới liệt kê các hàm và thuộc tính đã đổi tên. Với biến cục bộ và tham số, xem trực tiếp trong hàm ở vị trí tương ứng. Số dòng áp dụng cho phiên bản này.

Các hàm do Java hoặc Swing quy định như main, toString và paintComponent giữ nguyên tên. Các lớp lưu dữ liệu dùng serialPersistentFields, readObject và writeObject để liên kết tên biến mới với tên trường trong tệp .dat cũ. Hai giá trị ADMIN và EMPLOYEE cũng được giữ nguyên cho dữ liệu đã lưu.

### src/controller/AppController.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [12](src/controller/AppController.java#L12) | Biến | `userRepository` | `khoTaiKhoan` |
| [13](src/controller/AppController.java#L13) | Biến | `productRepository` | `khoSanPham` |
| [14](src/controller/AppController.java#L14) | Biến | `customerRepository` | `khoKhachHang` |
| [15](src/controller/AppController.java#L15) | Biến | `importReceiptRepository` | `khoPhieuNhap` |
| [16](src/controller/AppController.java#L16) | Biến | `invoiceRepository` | `khoHoaDon` |
| [19](src/controller/AppController.java#L19) | Biến | `userService` | `xuLyTaiKhoan` |
| [20](src/controller/AppController.java#L20) | Biến | `productService` | `xuLySanPham` |
| [21](src/controller/AppController.java#L21) | Biến | `customerService` | `xuLyKhachHang` |
| [22](src/controller/AppController.java#L22) | Biến | `importService` | `xuLyNhapHang` |
| [23](src/controller/AppController.java#L23) | Biến | `salesService` | `xuLyBanHang` |
| [24](src/controller/AppController.java#L24) | Biến | `statisticsService` | `xuLyThongKe` |
| [27](src/controller/AppController.java#L27) | Biến | `currentUser` | `nguoiDangNhap` |
| [28](src/controller/AppController.java#L28) | Biến | `mainFrame` | `cuaSoChinh` |
| [63](src/controller/AppController.java#L63) | Hàm | `setMainFrame` | `datCuaSoChinh` |
| [67](src/controller/AppController.java#L67) | Hàm | `getMainFrame` | `layCuaSoChinh` |
| [71](src/controller/AppController.java#L71) | Hàm | `getCurrentUser` | `layNguoiDangNhap` |
| [75](src/controller/AppController.java#L75) | Hàm | `setCurrentUser` | `datNguoiDangNhap` |
| [79](src/controller/AppController.java#L79) | Hàm | `isAdmin` | `laQuanLy` |
| [83](src/controller/AppController.java#L83) | Hàm | `onLoginSuccess` | `khiDangNhapThanhCong` |
| [90](src/controller/AppController.java#L90) | Hàm | `onLogout` | `dangXuat` |
| [97](src/controller/AppController.java#L97) | Hàm | `hasDocuments` | `daLapChungTu` |
| [104](src/controller/AppController.java#L104) | Hàm | `getUserService` | `layDichVuTaiKhoan` |
| [108](src/controller/AppController.java#L108) | Hàm | `getProductService` | `layDichVuSanPham` |
| [112](src/controller/AppController.java#L112) | Hàm | `getCustomerService` | `layDichVuKhachHang` |
| [116](src/controller/AppController.java#L116) | Hàm | `getImportService` | `layDichVuNhapHang` |
| [120](src/controller/AppController.java#L120) | Hàm | `getSalesService` | `layDichVuBanHang` |
| [124](src/controller/AppController.java#L124) | Hàm | `getStatisticsService` | `layDichVuThongKe` |

### src/Main.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [8](src/Main.java#L8) | Biến | `channel` | `kenhTep` |
| [9](src/Main.java#L9) | Biến | `lock` | `khoaTep` |

### src/model/Customer.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [8](src/model/Customer.java#L8) | Biến | `id` | `maKhachHang` |
| [9](src/model/Customer.java#L9) | Biến | `name` | `ten` |
| [10](src/model/Customer.java#L10) | Biến | `phone` | `soDienThoai` |
| [11](src/model/Customer.java#L11) | Biến | `email` | `diaChiEmail` |
| [12](src/model/Customer.java#L12) | Biến | `address` | `diaChi` |
| [24](src/model/Customer.java#L24) | Hàm | `getId` | `layMa` |
| [28](src/model/Customer.java#L28) | Hàm | `setId` | `datMa` |
| [32](src/model/Customer.java#L32) | Hàm | `getName` | `layTen` |
| [36](src/model/Customer.java#L36) | Hàm | `setName` | `datTen` |
| [40](src/model/Customer.java#L40) | Hàm | `getPhone` | `laySoDienThoai` |
| [44](src/model/Customer.java#L44) | Hàm | `setPhone` | `datSoDienThoai` |
| [48](src/model/Customer.java#L48) | Hàm | `getEmail` | `layEmail` |
| [52](src/model/Customer.java#L52) | Hàm | `setEmail` | `datEmail` |
| [56](src/model/Customer.java#L56) | Hàm | `getAddress` | `layDiaChi` |
| [60](src/model/Customer.java#L60) | Hàm | `setAddress` | `datDiaChi` |

### src/model/ImportDetail.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [8](src/model/ImportDetail.java#L8) | Biến | `productId` | `maSanPham` |
| [9](src/model/ImportDetail.java#L9) | Biến | `productName` | `tenSanPham` |
| [10](src/model/ImportDetail.java#L10) | Biến | `quantity` | `soLuong` |
| [11](src/model/ImportDetail.java#L11) | Biến | `importPrice` | `giaNhap` |
| [12](src/model/ImportDetail.java#L12) | Biến | `totalAmount` | `thanhTien` |
| [24](src/model/ImportDetail.java#L24) | Hàm | `getProductId` | `layMaSanPham` |
| [28](src/model/ImportDetail.java#L28) | Hàm | `setProductId` | `datMaSanPham` |
| [32](src/model/ImportDetail.java#L32) | Hàm | `getProductName` | `layTenSanPham` |
| [36](src/model/ImportDetail.java#L36) | Hàm | `setProductName` | `datTenSanPham` |
| [40](src/model/ImportDetail.java#L40) | Hàm | `getQuantity` | `laySoLuong` |
| [44](src/model/ImportDetail.java#L44) | Hàm | `setQuantity` | `datSoLuong` |
| [49](src/model/ImportDetail.java#L49) | Hàm | `getImportPrice` | `layGiaNhap` |
| [53](src/model/ImportDetail.java#L53) | Hàm | `setImportPrice` | `datGiaNhap` |
| [58](src/model/ImportDetail.java#L58) | Hàm | `getTotalAmount` | `layThanhTien` |

### src/model/ImportReceipt.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [11](src/model/ImportReceipt.java#L11) | Biến | `id` | `maPhieuNhap` |
| [12](src/model/ImportReceipt.java#L12) | Biến | `importDate` | `ngayNhap` |
| [13](src/model/ImportReceipt.java#L13) | Biến | `supplier` | `nhaCungCap` |
| [14](src/model/ImportReceipt.java#L14) | Biến | `createdBy` | `nguoiLap` |
| [15](src/model/ImportReceipt.java#L15) | Biến | `totalAmount` | `tongTien` |
| [16](src/model/ImportReceipt.java#L16) | Biến | `details` | `dsChiTiet` |
| [32](src/model/ImportReceipt.java#L32) | Hàm | `getId` | `layMa` |
| [36](src/model/ImportReceipt.java#L36) | Hàm | `setId` | `datMa` |
| [40](src/model/ImportReceipt.java#L40) | Hàm | `getImportDate` | `layNgayNhap` |
| [44](src/model/ImportReceipt.java#L44) | Hàm | `setImportDate` | `datNgayNhap` |
| [48](src/model/ImportReceipt.java#L48) | Hàm | `getSupplier` | `layNhaCungCap` |
| [52](src/model/ImportReceipt.java#L52) | Hàm | `setSupplier` | `datNhaCungCap` |
| [56](src/model/ImportReceipt.java#L56) | Hàm | `getCreatedBy` | `layNguoiLap` |
| [60](src/model/ImportReceipt.java#L60) | Hàm | `setCreatedBy` | `datNguoiLap` |
| [64](src/model/ImportReceipt.java#L64) | Hàm | `getTotalAmount` | `layTongTien` |
| [68](src/model/ImportReceipt.java#L68) | Hàm | `setTotalAmount` | `datTongTien` |
| [72](src/model/ImportReceipt.java#L72) | Hàm | `getDetails` | `layChiTiet` |
| [76](src/model/ImportReceipt.java#L76) | Hàm | `setDetails` | `datChiTiet` |
| [81](src/model/ImportReceipt.java#L81) | Hàm | `addDetail` | `themChiTiet` |
| [86](src/model/ImportReceipt.java#L86) | Hàm | `calculateTotal` | `tinhTongTien` |

### src/model/Invoice.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [11](src/model/Invoice.java#L11) | Biến | `id` | `maHoaDon` |
| [12](src/model/Invoice.java#L12) | Biến | `invoiceDate` | `ngayLap` |
| [13](src/model/Invoice.java#L13) | Biến | `customerId` | `maKhachHang` |
| [14](src/model/Invoice.java#L14) | Biến | `customerName` | `tenKhachHang` |
| [15](src/model/Invoice.java#L15) | Biến | `customerPhone` | `sdtKhachHang` |
| [16](src/model/Invoice.java#L16) | Biến | `sellerUsername` | `tenDangNhapThuNgan` |
| [17](src/model/Invoice.java#L17) | Biến | `totalAmount` | `tongTien` |
| [18](src/model/Invoice.java#L18) | Biến | `discount` | `giamGia` |
| [19](src/model/Invoice.java#L19) | Biến | `finalAmount` | `tienPhaiTra` |
| [20](src/model/Invoice.java#L20) | Biến | `details` | `dsChiTiet` |
| [41](src/model/Invoice.java#L41) | Hàm | `getId` | `layMa` |
| [45](src/model/Invoice.java#L45) | Hàm | `setId` | `datMa` |
| [49](src/model/Invoice.java#L49) | Hàm | `getInvoiceDate` | `layNgayLap` |
| [53](src/model/Invoice.java#L53) | Hàm | `setInvoiceDate` | `datNgayLap` |
| [57](src/model/Invoice.java#L57) | Hàm | `getCustomerId` | `layMaKhachHang` |
| [61](src/model/Invoice.java#L61) | Hàm | `setCustomerId` | `datMaKhachHang` |
| [65](src/model/Invoice.java#L65) | Hàm | `getCustomerName` | `layTenKhachHang` |
| [69](src/model/Invoice.java#L69) | Hàm | `setCustomerName` | `datTenKhachHang` |
| [73](src/model/Invoice.java#L73) | Hàm | `getCustomerPhone` | `laySdtKhachHang` |
| [77](src/model/Invoice.java#L77) | Hàm | `setCustomerPhone` | `datSdtKhachHang` |
| [81](src/model/Invoice.java#L81) | Hàm | `getSellerUsername` | `layTenDangNhapThuNgan` |
| [85](src/model/Invoice.java#L85) | Hàm | `setSellerUsername` | `datTenDangNhapThuNgan` |
| [89](src/model/Invoice.java#L89) | Hàm | `getTotalAmount` | `layTongTien` |
| [93](src/model/Invoice.java#L93) | Hàm | `setTotalAmount` | `datTongTien` |
| [98](src/model/Invoice.java#L98) | Hàm | `getDiscount` | `layGiamGia` |
| [102](src/model/Invoice.java#L102) | Hàm | `setDiscount` | `datGiamGia` |
| [107](src/model/Invoice.java#L107) | Hàm | `getFinalAmount` | `layTienPhaiTra` |
| [111](src/model/Invoice.java#L111) | Hàm | `setFinalAmount` | `datTienPhaiTra` |
| [115](src/model/Invoice.java#L115) | Hàm | `getDetails` | `layChiTiet` |
| [119](src/model/Invoice.java#L119) | Hàm | `setDetails` | `datChiTiet` |
| [124](src/model/Invoice.java#L124) | Hàm | `addDetail` | `themChiTiet` |
| [129](src/model/Invoice.java#L129) | Hàm | `calculateTotal` | `tinhTongTien` |

### src/model/InvoiceDetail.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [8](src/model/InvoiceDetail.java#L8) | Biến | `productId` | `maSanPham` |
| [9](src/model/InvoiceDetail.java#L9) | Biến | `productName` | `tenSanPham` |
| [10](src/model/InvoiceDetail.java#L10) | Biến | `quantity` | `soLuong` |
| [11](src/model/InvoiceDetail.java#L11) | Biến | `unitPrice` | `donGia` |
| [12](src/model/InvoiceDetail.java#L12) | Biến | `totalAmount` | `thanhTien` |
| [24](src/model/InvoiceDetail.java#L24) | Hàm | `getProductId` | `layMaSanPham` |
| [28](src/model/InvoiceDetail.java#L28) | Hàm | `setProductId` | `datMaSanPham` |
| [32](src/model/InvoiceDetail.java#L32) | Hàm | `getProductName` | `layTenSanPham` |
| [36](src/model/InvoiceDetail.java#L36) | Hàm | `setProductName` | `datTenSanPham` |
| [40](src/model/InvoiceDetail.java#L40) | Hàm | `getQuantity` | `laySoLuong` |
| [44](src/model/InvoiceDetail.java#L44) | Hàm | `setQuantity` | `datSoLuong` |
| [49](src/model/InvoiceDetail.java#L49) | Hàm | `getUnitPrice` | `layDonGia` |
| [53](src/model/InvoiceDetail.java#L53) | Hàm | `setUnitPrice` | `datDonGia` |
| [58](src/model/InvoiceDetail.java#L58) | Hàm | `getTotalAmount` | `layThanhTien` |

### src/model/Product.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [8](src/model/Product.java#L8) | Biến | `id` | `maSanPham` |
| [9](src/model/Product.java#L9) | Biến | `name` | `ten` |
| [10](src/model/Product.java#L10) | Biến | `brand` | `hang` |
| [11](src/model/Product.java#L11) | Biến | `price` | `giaBan` |
| [12](src/model/Product.java#L12) | Biến | `costPrice` | `giaVon` |
| [13](src/model/Product.java#L13) | Biến | `stockQuantity` | `soLuongTon` |
| [14](src/model/Product.java#L14) | Biến | `description` | `moTa` |
| [29](src/model/Product.java#L29) | Hàm | `getId` | `layMa` |
| [33](src/model/Product.java#L33) | Hàm | `setId` | `datMa` |
| [37](src/model/Product.java#L37) | Hàm | `getName` | `layTen` |
| [41](src/model/Product.java#L41) | Hàm | `setName` | `datTen` |
| [45](src/model/Product.java#L45) | Hàm | `getBrand` | `layHang` |
| [49](src/model/Product.java#L49) | Hàm | `setBrand` | `datHang` |
| [53](src/model/Product.java#L53) | Hàm | `getPrice` | `layGiaBan` |
| [57](src/model/Product.java#L57) | Hàm | `setPrice` | `datGiaBan` |
| [61](src/model/Product.java#L61) | Hàm | `getCostPrice` | `layGiaVon` |
| [65](src/model/Product.java#L65) | Hàm | `setCostPrice` | `datGiaVon` |
| [69](src/model/Product.java#L69) | Hàm | `getStockQuantity` | `laySoLuongTon` |
| [73](src/model/Product.java#L73) | Hàm | `setStockQuantity` | `datSoLuongTon` |
| [77](src/model/Product.java#L77) | Hàm | `getDescription` | `layMoTa` |
| [81](src/model/Product.java#L81) | Hàm | `setDescription` | `datMoTa` |

### src/model/Role.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [10](src/model/Role.java#L10) | Biến | `displayName` | `tenHienThi` |
| [16](src/model/Role.java#L16) | Hàm | `getDisplayName` | `layTenHienThi` |
| [20](src/model/Role.java#L20) | Hàm | `fromString` | `tuChuoi` |

### src/model/User.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [9](src/model/User.java#L9) | Biến | `username` | `tenDangNhap` |
| [10](src/model/User.java#L10) | Biến | `password` | `matKhau` |
| [11](src/model/User.java#L11) | Biến | `fullName` | `hoTen` |
| [12](src/model/User.java#L12) | Biến | `role` | `vaiTro` |
| [13](src/model/User.java#L13) | Biến | `phone` | `soDienThoai` |
| [14](src/model/User.java#L14) | Biến | `email` | `diaChiEmail` |
| [15](src/model/User.java#L15) | Biến | `createdAt` | `ngayTao` |
| [32](src/model/User.java#L32) | Hàm | `getUsername` | `layTenDangNhap` |
| [36](src/model/User.java#L36) | Hàm | `setUsername` | `datTenDangNhap` |
| [40](src/model/User.java#L40) | Hàm | `getPassword` | `layMatKhau` |
| [44](src/model/User.java#L44) | Hàm | `setPassword` | `datMatKhau` |
| [48](src/model/User.java#L48) | Hàm | `getFullName` | `layHoTen` |
| [52](src/model/User.java#L52) | Hàm | `setFullName` | `datHoTen` |
| [56](src/model/User.java#L56) | Hàm | `getRole` | `layVaiTro` |
| [60](src/model/User.java#L60) | Hàm | `setRole` | `datVaiTro` |
| [64](src/model/User.java#L64) | Hàm | `getPhone` | `laySoDienThoai` |
| [68](src/model/User.java#L68) | Hàm | `setPhone` | `datSoDienThoai` |
| [72](src/model/User.java#L72) | Hàm | `getEmail` | `layEmail` |
| [76](src/model/User.java#L76) | Hàm | `setEmail` | `datEmail` |
| [80](src/model/User.java#L80) | Hàm | `getCreatedAt` | `layNgayTao` |
| [84](src/model/User.java#L84) | Hàm | `setCreatedAt` | `datNgayTao` |
| [89](src/model/User.java#L89) | Biến | `locked` | `biKhoa` |
| [90](src/model/User.java#L90) | Biến | `temporary` | `matKhauTam` |
| [92](src/model/User.java#L92) | Hàm | `isLocked` | `biKhoa` |
| [96](src/model/User.java#L96) | Hàm | `setLocked` | `datTrangThaiKhoa` |
| [100](src/model/User.java#L100) | Hàm | `isTemporary` | `dungMatKhauTam` |
| [104](src/model/User.java#L104) | Hàm | `setTemporary` | `datMatKhauTam` |
| [108](src/model/User.java#L108) | Hàm | `copy` | `saoChep` |

### src/repository/CustomerRepository.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [11](src/repository/CustomerRepository.java#L11) | Hàm | `search` | `timKiem` |

### src/repository/FileRepository.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [9](src/repository/FileRepository.java#L9) | Biến | `file` | `tenTep` |
| [10](src/repository/FileRepository.java#L10) | Biến | `id` | `hamLayMa` |
| [11](src/repository/FileRepository.java#L11) | Biến | `rows` | `duLieuTheoMa` |
| [23](src/repository/FileRepository.java#L23) | Hàm | `key` | `chuanHoaMa` |
| [27](src/repository/FileRepository.java#L27) | Hàm | `findAll` | `layTatCa` |
| [31](src/repository/FileRepository.java#L31) | Hàm | `findById` | `timTheoMa` |
| [35](src/repository/FileRepository.java#L35) | Hàm | `existsById` | `tonTaiMa` |
| [39](src/repository/FileRepository.java#L39) | Hàm | `change` | `taoThayDoi` |
| [44](src/repository/FileRepository.java#L44) | Hàm | `prepare` | `chuanBiLuu` |
| [51](src/repository/FileRepository.java#L51) | Hàm | `save` | `luu` |
| [55](src/repository/FileRepository.java#L55) | Hàm | `update` | `capNhat` |
| [59](src/repository/FileRepository.java#L59) | Hàm | `deleteById` | `xoaTheoMa` |

### src/repository/IRepository.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [7](src/repository/IRepository.java#L7) | Hàm | `findAll` | `layTatCa` |
| [8](src/repository/IRepository.java#L8) | Hàm | `findById` | `timTheoMa` |
| [9](src/repository/IRepository.java#L9) | Hàm | `existsById` | `tonTaiMa` |
| [10](src/repository/IRepository.java#L10) | Hàm | `save` | `luu` |
| [11](src/repository/IRepository.java#L11) | Hàm | `update` | `capNhat` |
| [12](src/repository/IRepository.java#L12) | Hàm | `deleteById` | `xoaTheoMa` |

### src/repository/ProductRepository.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [11](src/repository/ProductRepository.java#L11) | Hàm | `search` | `timKiem` |

### src/service/CustomerService.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [13](src/service/CustomerService.java#L13) | Biến | `customerRepository` | `khoKhachHang` |
| [15](src/service/CustomerService.java#L15) | Biến | `admin` | `laQuanLy` |
| [16](src/service/CustomerService.java#L16) | Biến | `referenced` | `daDuocSuDung` |
| [25](src/service/CustomerService.java#L25) | Hàm | `getAllCustomers` | `layDanhSachKhachHang` |
| [29](src/service/CustomerService.java#L29) | Hàm | `getCustomerById` | `timKhachTheoMa` |
| [34](src/service/CustomerService.java#L34) | Hàm | `addCustomer` | `themKhachHang` |
| [44](src/service/CustomerService.java#L44) | Hàm | `updateCustomer` | `suaKhachHang` |
| [55](src/service/CustomerService.java#L55) | Hàm | `deleteCustomer` | `xoaKhachHang` |
| [66](src/service/CustomerService.java#L66) | Hàm | `searchCustomers` | `timKhachHang` |
| [70](src/service/CustomerService.java#L70) | Hàm | `validateCustomer` | `kiemTraKhachHang` |

### src/service/ImportService.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [15](src/service/ImportService.java#L15) | Biến | `importReceiptRepository` | `khoPhieuNhap` |
| [16](src/service/ImportService.java#L16) | Biến | `productService` | `xuLySanPham` |
| [23](src/service/ImportService.java#L23) | Hàm | `getAllReceipts` | `layDanhSachPhieuNhap` |
| [27](src/service/ImportService.java#L27) | Hàm | `getReceiptById` | `timPhieuNhapTheoMa` |
| [32](src/service/ImportService.java#L32) | Hàm | `createImportReceipt` | `lapPhieuNhap` |

### src/service/ProductService.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [14](src/service/ProductService.java#L14) | Biến | `productRepository` | `khoSanPham` |
| [16](src/service/ProductService.java#L16) | Biến | `admin` | `laQuanLy` |
| [17](src/service/ProductService.java#L17) | Biến | `referenced` | `daDuocSuDung` |
| [26](src/service/ProductService.java#L26) | Hàm | `getAllProducts` | `layDanhSachSanPham` |
| [30](src/service/ProductService.java#L30) | Hàm | `getProductById` | `timSanPhamTheoMa` |
| [35](src/service/ProductService.java#L35) | Hàm | `addProduct` | `themSanPham` |
| [45](src/service/ProductService.java#L45) | Hàm | `updateProduct` | `suaSanPham` |
| [55](src/service/ProductService.java#L55) | Hàm | `deleteProduct` | `xoaSanPham` |
| [66](src/service/ProductService.java#L66) | Hàm | `searchProducts` | `timSanPham` |
| [70](src/service/ProductService.java#L70) | Hàm | `getLowStockProducts` | `laySanPhamSapHet` |
| [80](src/service/ProductService.java#L80) | Hàm | `stockCopy` | `saoChepTonKho` |
| [86](src/service/ProductService.java#L86) | Hàm | `prepareStock` | `chuanBiCapNhatKho` |
| [93](src/service/ProductService.java#L93) | Hàm | `validateProduct` | `kiemTraSanPham` |

### src/service/SalesService.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [18](src/service/SalesService.java#L18) | Biến | `invoiceRepository` | `khoHoaDon` |
| [19](src/service/SalesService.java#L19) | Biến | `productService` | `xuLySanPham` |
| [26](src/service/SalesService.java#L26) | Hàm | `getAllInvoices` | `layDanhSachHoaDon` |
| [30](src/service/SalesService.java#L30) | Hàm | `getInvoiceById` | `timHoaDonTheoMa` |
| [35](src/service/SalesService.java#L35) | Hàm | `createInvoice` | `lapHoaDon` |
| [98](src/service/SalesService.java#L98) | Hàm | `validateFileId` | `kiemTraMaHoaDon` |
| [104](src/service/SalesService.java#L104) | Hàm | `exportInvoiceToTxt` | `xuatHoaDonTxt` |

### src/service/StatisticsService.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [13](src/service/StatisticsService.java#L13) | Biến | `admin` | `laQuanLy` |
| [15](src/service/StatisticsService.java#L15) | Hàm | `requireAdmin` | `yeuCauQuyenQuanLy` |
| [20](src/service/StatisticsService.java#L20) | Biến | `productService` | `xuLySanPham` |
| [21](src/service/StatisticsService.java#L21) | Biến | `salesService` | `xuLyBanHang` |
| [22](src/service/StatisticsService.java#L22) | Biến | `importService` | `xuLyNhapHang` |
| [23](src/service/StatisticsService.java#L23) | Biến | `customerService` | `xuLyKhachHang` |
| [34](src/service/StatisticsService.java#L34) | Hàm | `getTotalRevenue` | `tinhTongDoanhThu` |
| [39](src/service/StatisticsService.java#L39) | Hàm | `getTotalInvoicesCount` | `demHoaDon` |
| [44](src/service/StatisticsService.java#L44) | Hàm | `getTotalProductsCount` | `demSanPham` |
| [48](src/service/StatisticsService.java#L48) | Hàm | `getTotalCustomersCount` | `demKhachHang` |
| [52](src/service/StatisticsService.java#L52) | Hàm | `getLowStockCount` | `demSanPhamSapHet` |
| [56](src/service/StatisticsService.java#L56) | Hàm | `getRevenueBetween` | `tinhDoanhThuTheoNgay` |
| [70](src/service/StatisticsService.java#L70) | Hàm | `getInvoicesBetween` | `layHoaDonTheoNgay` |
| [85](src/service/StatisticsService.java#L85) | Biến (TopProductItem) | `productId` | `maSanPham` |
| [86](src/service/StatisticsService.java#L86) | Biến (TopProductItem) | `productName` | `tenSanPham` |
| [87](src/service/StatisticsService.java#L87) | Biến (TopProductItem) | `totalSold` | `tongDaBan` |
| [88](src/service/StatisticsService.java#L88) | Biến (TopProductItem) | `totalRevenue` | `tongDoanhThu` |
| [97](src/service/StatisticsService.java#L97) | Hàm (TopProductItem) | `getProductId` | `layMaSanPham` |
| [101](src/service/StatisticsService.java#L101) | Hàm (TopProductItem) | `getProductName` | `layTenSanPham` |
| [105](src/service/StatisticsService.java#L105) | Hàm (TopProductItem) | `getTotalSold` | `layTongDaBan` |
| [109](src/service/StatisticsService.java#L109) | Hàm (TopProductItem) | `getTotalRevenue` | `layTongDoanhThu` |
| [114](src/service/StatisticsService.java#L114) | Hàm | `getTopSellingProducts` | `laySanPhamBanChay` |
| [119](src/service/StatisticsService.java#L119) | Hàm | `getTopSellingProducts` | `laySanPhamBanChay` |

### src/service/UserService.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [16](src/service/UserService.java#L16) | Biến | `users` | `khoTaiKhoan` |
| [17](src/service/UserService.java#L17) | Biến | `session` | `phienDangNhap` |
| [18](src/service/UserService.java#L18) | Biến | `referenced` | `daDuocSuDung` |
| [34](src/service/UserService.java#L34) | Biến (Profile) | `email` | `diaChiEmail` |
| [34](src/service/UserService.java#L34) | Biến (Profile) | `fullName` | `hoTen` |
| [34](src/service/UserService.java#L34) | Biến (Profile) | `phone` | `soDienThoai` |
| [34](src/service/UserService.java#L34) | Biến (Profile) | `role` | `vaiTro` |
| [34](src/service/UserService.java#L34) | Biến (Profile) | `username` | `tenDangNhap` |
| [35](src/service/UserService.java#L35) | Biến (Profile) | `createdAt` | `ngayTao` |
| [35](src/service/UserService.java#L35) | Biến (Profile) | `locked` | `biKhoa` |
| [35](src/service/UserService.java#L35) | Biến (Profile) | `temporary` | `matKhauTam` |
| [36](src/service/UserService.java#L36) | Hàm (Profile) | `status` | `trangThai` |
| [41](src/service/UserService.java#L41) | Hàm | `verify` | `kiemTraDangNhap` |
| [55](src/service/UserService.java#L55) | Hàm | `authenticate` | `dangNhap` |
| [68](src/service/UserService.java#L68) | Hàm | `requireAdmin` | `layQuanLyHienTai` |
| [76](src/service/UserService.java#L76) | Hàm | `editable` | `layTaiKhoanDeSua` |
| [83](src/service/UserService.java#L83) | Hàm | `checkOther` | `kiemTraQuyenSua` |
| [90](src/service/UserService.java#L90) | Hàm | `validatePassword` | `kiemTraMatKhau` |
| [96](src/service/UserService.java#L96) | Hàm | `setContact` | `capNhatLienHe` |
| [110](src/service/UserService.java#L110) | Hàm | `register` | `taoTaiKhoan` |
| [130](src/service/UserService.java#L130) | Hàm | `getAllUsers` | `layDanhSachTaiKhoan` |
| [141](src/service/UserService.java#L141) | Hàm | `updateProfile` | `capNhatHoSo` |
| [159](src/service/UserService.java#L159) | Hàm | `setLocked` | `datTrangThaiKhoa` |
| [167](src/service/UserService.java#L167) | Hàm | `resetPassword` | `datLaiMatKhau` |
| [174](src/service/UserService.java#L174) | Hàm | `changePassword` | `doiMatKhau` |
| [181](src/service/UserService.java#L181) | Hàm | `replacePassword` | `luuMatKhauMoi` |
| [190](src/service/UserService.java#L190) | Hàm | `deleteUser` | `xoaTaiKhoan` |

### src/util/DataInitializer.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [12](src/util/DataInitializer.java#L12) | Hàm | `isNewStore` | `laCuaHangMoi` |
| [26](src/util/DataInitializer.java#L26) | Hàm | `initializeSampleData` | `taoDuLieuMau` |

### src/util/FileIOUtil.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [9](src/util/FileIOUtil.java#L9) | Biến | `DATA` | `THU_MUC_DU_LIEU` |
| [10](src/util/FileIOUtil.java#L10) | Biến | `PENDING` | `TEP_CHO_GHI` |
| [11](src/util/FileIOUtil.java#L11) | Biến | `TABLES` | `CAC_TEP_DU_LIEU` |
| [21](src/util/FileIOUtil.java#L21) | Biến (Change) | `file` | `tenTep` |
| [21](src/util/FileIOUtil.java#L21) | Biến (Change) | `publish` | `capNhatBoNho` |
| [21](src/util/FileIOUtil.java#L21) | Biến (Change) | `rows` | `cacDong` |
| [23](src/util/FileIOUtil.java#L23) | Hàm | `replace` | `thayTep` |
| [27](src/util/FileIOUtil.java#L27) | Hàm | `checkFile` | `kiemTraTenTep` |
| [32](src/util/FileIOUtil.java#L32) | Hàm | `rollback` | `khoiPhucBanSao` |
| [53](src/util/FileIOUtil.java#L53) | Hàm | `recover` | `phucHoiDuLieu` |
| [62](src/util/FileIOUtil.java#L62) | Hàm | `commit` | `luuDongBo` |
| [110](src/util/FileIOUtil.java#L110) | Hàm | `loadListFromFile` | `docDanhSach` |
| [129](src/util/FileIOUtil.java#L129) | Hàm | `writeTextFile` | `ghiTepVanBan` |

### src/util/FormatUtil.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [10](src/util/FormatUtil.java#L10) | Biến | `CURRENCY_FORMAT` | `DINH_DANG_TIEN` |
| [12](src/util/FormatUtil.java#L12) | Biến | `NUMBER_FORMAT` | `DINH_DANG_SO` |
| [14](src/util/FormatUtil.java#L14) | Biến | `DATE_TIME_FORMATTER` | `DINH_DANG_NGAY_GIO` |
| [16](src/util/FormatUtil.java#L16) | Biến | `DATE_FORMATTER` | `DINH_DANG_NGAY` |
| [18](src/util/FormatUtil.java#L18) | Hàm | `formatCurrency` | `dinhDangTien` |
| [22](src/util/FormatUtil.java#L22) | Hàm | `formatNumber` | `dinhDangSo` |
| [26](src/util/FormatUtil.java#L26) | Hàm | `formatDateTime` | `dinhDangNgayGio` |
| [32](src/util/FormatUtil.java#L32) | Hàm | `formatDate` | `dinhDangNgay` |
| [38](src/util/FormatUtil.java#L38) | Hàm | `parseDouble` | `chuyenSangSoThuc` |
| [49](src/util/FormatUtil.java#L49) | Hàm | `parseInt` | `chuyenSangSoNguyen` |

### src/util/Passwords.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [11](src/util/Passwords.java#L11) | Biến | `PREFIX` | `TIEN_TO` |
| [13](src/util/Passwords.java#L13) | Hàm | `derive` | `taoKhoa` |
| [26](src/util/Passwords.java#L26) | Hàm | `hash` | `bamMatKhau` |
| [33](src/util/Passwords.java#L33) | Hàm | `encoded` | `daBam` |
| [37](src/util/Passwords.java#L37) | Hàm | `matches` | `khopMatKhau` |

### src/util/UIStyle.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [15](src/util/UIStyle.java#L15) | Biến | `PRIMARY` | `MAU_CHINH` |
| [16](src/util/UIStyle.java#L16) | Biến | `PRIMARY_HOVER` | `MAU_CHINH_KHI_TRO` |
| [17](src/util/UIStyle.java#L17) | Biến | `PRIMARY_LIGHT` | `MAU_CHINH_NHAT` |
| [19](src/util/UIStyle.java#L19) | Biến | `SECONDARY` | `MAU_PHU` |
| [20](src/util/UIStyle.java#L20) | Biến | `SUCCESS` | `MAU_THANH_CONG` |
| [21](src/util/UIStyle.java#L21) | Biến | `SUCCESS_HOVER` | `MAU_THANH_CONG_KHI_TRO` |
| [22](src/util/UIStyle.java#L22) | Biến | `DANGER` | `MAU_CANH_BAO` |
| [23](src/util/UIStyle.java#L23) | Biến | `DANGER_HOVER` | `MAU_CANH_BAO_KHI_TRO` |
| [24](src/util/UIStyle.java#L24) | Biến | `WARNING` | `MAU_LUU_Y` |
| [25](src/util/UIStyle.java#L25) | Biến | `INFO` | `MAU_THONG_TIN` |
| [27](src/util/UIStyle.java#L27) | Biến | `SIDEBAR_BG` | `NEN_THANH_BEN` |
| [28](src/util/UIStyle.java#L28) | Biến | `SIDEBAR_HOVER` | `NEN_MUC_KHI_TRO` |
| [29](src/util/UIStyle.java#L29) | Biến | `SIDEBAR_ACTIVE` | `NEN_MUC_DANG_CHON` |
| [30](src/util/UIStyle.java#L30) | Biến | `SIDEBAR_TEXT` | `CHU_THANH_BEN` |
| [31](src/util/UIStyle.java#L31) | Biến | `SIDEBAR_MUTED` | `CHU_PHU_THANH_BEN` |
| [33](src/util/UIStyle.java#L33) | Biến | `BG_MAIN` | `NEN_CHINH` |
| [34](src/util/UIStyle.java#L34) | Biến | `CARD_BG` | `NEN_THE` |
| [35](src/util/UIStyle.java#L35) | Biến | `BORDER_COLOR` | `MAU_VIEN` |
| [37](src/util/UIStyle.java#L37) | Biến | `TEXT_MAIN` | `MAU_CHU_CHINH` |
| [38](src/util/UIStyle.java#L38) | Biến | `TEXT_MUTED` | `MAU_CHU_PHU` |
| [40](src/util/UIStyle.java#L40) | Biến | `FONT_TITLE` | `CHU_TIEU_DE` |
| [41](src/util/UIStyle.java#L41) | Biến | `FONT_SUBTITLE` | `CHU_TIEU_DE_PHU` |
| [42](src/util/UIStyle.java#L42) | Biến | `FONT_HEADER` | `CHU_DAU_BANG` |
| [43](src/util/UIStyle.java#L43) | Biến | `FONT_BOLD` | `CHU_DAM` |
| [44](src/util/UIStyle.java#L44) | Biến | `FONT_REGULAR` | `CHU_THUONG` |
| [45](src/util/UIStyle.java#L45) | Biến | `FONT_SMALL` | `CHU_NHO` |
| [47](src/util/UIStyle.java#L47) | Hàm | `createPrimaryButton` | `taoNutChinh` |
| [51](src/util/UIStyle.java#L51) | Hàm | `createSuccessButton` | `taoNutXacNhan` |
| [55](src/util/UIStyle.java#L55) | Hàm | `createDangerButton` | `taoNutCanhBao` |
| [59](src/util/UIStyle.java#L59) | Hàm | `createSecondaryButton` | `taoNutPhu` |
| [63](src/util/UIStyle.java#L63) | Hàm | `createStyledButton` | `taoNut` |
| [65](src/util/UIStyle.java#L65) | Biến | `isHovered` | `dangTroChuot` |
| [128](src/util/UIStyle.java#L128) | Hàm | `createTextField` | `taoONhap` |
| [136](src/util/UIStyle.java#L136) | Hàm | `createPasswordField` | `taoOMatKhau` |
| [145](src/util/UIStyle.java#L145) | Hàm | `createComboBox` | `taoDanhSachChon` |
| [154](src/util/UIStyle.java#L154) | Hàm | `createCardPanel` | `taoKhung` |
| [161](src/util/UIStyle.java#L161) | Hàm | `styleTable` | `dinhDangBang` |
| [243](src/util/UIStyle.java#L243) | Hàm | `money` | `laCotTien` |
| [247](src/util/UIStyle.java#L247) | Hàm | `numeric` | `laCotSo` |
| [251](src/util/UIStyle.java#L251) | Hàm | `moneyField` | `dinhDangONhapTien` |

### src/util/ValidationUtil.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [8](src/util/ValidationUtil.java#L8) | Biến | `PHONE_PATTERN` | `MAU_SO_DIEN_THOAI` |
| [9](src/util/ValidationUtil.java#L9) | Biến | `EMAIL_PATTERN` | `MAU_EMAIL` |
| [11](src/util/ValidationUtil.java#L11) | Hàm | `requireNonEmpty` | `kiemTraBatBuoc` |
| [17](src/util/ValidationUtil.java#L17) | Hàm | `validatePhone` | `kiemTraSoDienThoai` |
| [26](src/util/ValidationUtil.java#L26) | Hàm | `validateEmail` | `kiemTraEmail` |
| [34](src/util/ValidationUtil.java#L34) | Hàm | `validMoney` | `tienHopLe` |
| [39](src/util/ValidationUtil.java#L39) | Hàm | `validatePositiveNumber` | `kiemTraSoKhongAm` |
| [55](src/util/ValidationUtil.java#L55) | Hàm | `validatePositiveInt` | `kiemTraSoNguyenKhongAm` |
| [71](src/util/ValidationUtil.java#L71) | Hàm | `validateStrictPositiveInt` | `kiemTraSoNguyenDuong` |

### src/view/AccountForms.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [15](src/view/AccountForms.java#L15) | Biến | `fields` | `cacTruong` |
| [16](src/view/AccountForms.java#L16) | Biến | `body` | `noiDung` |
| [17](src/view/AccountForms.java#L17) | Biến | `password` | `oMatKhau` |
| [18](src/view/AccountForms.java#L18) | Biến | `confirm` | `oXacNhan` |
| [25](src/view/AccountForms.java#L25) | Hàm | `field` | `themTruong` |
| [36](src/view/AccountForms.java#L36) | Hàm | `text` | `themONhap` |
| [43](src/view/AccountForms.java#L43) | Hàm | `passwords` | `themOMatKhau` |
| [53](src/view/AccountForms.java#L53) | Hàm | `checkedPassword` | `layMatKhauDaXacNhan` |
| [67](src/view/AccountForms.java#L67) | Hàm (Submit) | `save` | `luu` |
| [70](src/view/AccountForms.java#L70) | Hàm | `prompt` | `hienHopThoai` |
| [97](src/view/AccountForms.java#L97) | Hàm | `edit` | `nhapHoSo` |
| [124](src/view/AccountForms.java#L124) | Hàm | `reset` | `capLaiMatKhau` |
| [132](src/view/AccountForms.java#L132) | Hàm | `change` | `doiMatKhau` |

### src/view/CustomerPanel.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [18](src/view/CustomerPanel.java#L18) | Biến | `appController` | `dieuKhien` |
| [20](src/view/CustomerPanel.java#L20) | Biến | `tblCustomer` | `bangKhachHang` |
| [21](src/view/CustomerPanel.java#L21) | Biến | `tableModel` | `duLieuBang` |
| [23](src/view/CustomerPanel.java#L23) | Biến | `txtSearch` | `oTimKiem` |
| [24](src/view/CustomerPanel.java#L24) | Biến | `txtId` | `oMa` |
| [25](src/view/CustomerPanel.java#L25) | Biến | `txtName` | `oTen` |
| [26](src/view/CustomerPanel.java#L26) | Biến | `txtPhone` | `oSoDienThoai` |
| [27](src/view/CustomerPanel.java#L27) | Biến | `txtEmail` | `oEmail` |
| [28](src/view/CustomerPanel.java#L28) | Biến | `txtAddress` | `oDiaChi` |
| [30](src/view/CustomerPanel.java#L30) | Biến | `btnAdd` | `nutThem` |
| [31](src/view/CustomerPanel.java#L31) | Biến | `btnUpdate` | `nutSua` |
| [32](src/view/CustomerPanel.java#L32) | Biến | `btnDelete` | `nutXoa` |
| [33](src/view/CustomerPanel.java#L33) | Biến | `btnClear` | `nutLamMoi` |
| [40](src/view/CustomerPanel.java#L40) | Hàm | `initComponents` | `taoGiaoDien` |
| [165](src/view/CustomerPanel.java#L165) | Hàm | `addFormField` | `themOThongTin` |
| [181](src/view/CustomerPanel.java#L181) | Hàm | `loadData` | `taiDuLieu` |
| [194](src/view/CustomerPanel.java#L194) | Hàm | `updateRolePermissions` | `capNhatQuyen` |
| [200](src/view/CustomerPanel.java#L200) | Hàm | `searchCustomers` | `timKhachHang` |
| [211](src/view/CustomerPanel.java#L211) | Hàm | `selectCustomerFromTable` | `chonKhachTrongBang` |
| [229](src/view/CustomerPanel.java#L229) | Hàm | `addCustomer` | `themKhachHang` |
| [252](src/view/CustomerPanel.java#L252) | Hàm | `updateCustomer` | `suaKhachHang` |
| [278](src/view/CustomerPanel.java#L278) | Hàm | `deleteCustomer` | `xoaKhachHang` |
| [309](src/view/CustomerPanel.java#L309) | Hàm | `clearForm` | `xoaTrang` |

### src/view/DashboardPanel.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [18](src/view/DashboardPanel.java#L18) | Biến | `appController` | `dieuKhien` |
| [20](src/view/DashboardPanel.java#L20) | Biến | `chart` | `bieuDo` |
| [21](src/view/DashboardPanel.java#L21) | Biến | `orders` | `theHoaDon` |
| [21](src/view/DashboardPanel.java#L21) | Biến | `revenue` | `theDoanhThu` |
| [21](src/view/DashboardPanel.java#L21) | Biến | `top` | `theBanChay` |
| [22](src/view/DashboardPanel.java#L22) | Biến | `lblRevenueValue` | `nhanDoanhThu` |
| [23](src/view/DashboardPanel.java#L23) | Biến | `lblOrdersValue` | `nhanSoDon` |
| [24](src/view/DashboardPanel.java#L24) | Biến | `lblProductsValue` | `nhanSoSanPham` |
| [25](src/view/DashboardPanel.java#L25) | Biến | `lblLowStockValue` | `nhanSapHet` |
| [27](src/view/DashboardPanel.java#L27) | Biến | `topProductsTableModel` | `duLieuBanChay` |
| [28](src/view/DashboardPanel.java#L28) | Biến | `lowStockTableModel` | `duLieuSapHet` |
| [35](src/view/DashboardPanel.java#L35) | Hàm | `initComponents` | `taoGiaoDien` |
| [129](src/view/DashboardPanel.java#L129) | Hàm | `createKpiCard` | `taoTheThongKe` |
| [147](src/view/DashboardPanel.java#L147) | Hàm | `reloadData` | `taiLaiDuLieu` |

### src/view/ImportPanel.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [22](src/view/ImportPanel.java#L22) | Biến | `appController` | `dieuKhien` |
| [24](src/view/ImportPanel.java#L24) | Biến | `tabbedPane` | `cacThe` |
| [26](src/view/ImportPanel.java#L26) | Biến | `txtReceiptId` | `oMaPhieuNhap` |
| [27](src/view/ImportPanel.java#L27) | Biến | `txtSupplier` | `oNhaCungCap` |
| [28](src/view/ImportPanel.java#L28) | Biến | `cbProducts` | `chonSanPham` |
| [29](src/view/ImportPanel.java#L29) | Biến | `txtQuantity` | `oSoLuong` |
| [30](src/view/ImportPanel.java#L30) | Biến | `txtImportPrice` | `oGiaNhap` |
| [31](src/view/ImportPanel.java#L31) | Biến | `lblTotalImportAmount` | `nhanTongTienNhap` |
| [33](src/view/ImportPanel.java#L33) | Biến | `importItemTableModel` | `duLieuHangNhap` |
| [34](src/view/ImportPanel.java#L34) | Biến | `tblImportItems` | `bangHangNhap` |
| [35](src/view/ImportPanel.java#L35) | Biến | `currentDetails` | `chiTietPhieu` |
| [37](src/view/ImportPanel.java#L37) | Biến | `historyTableModel` | `duLieuLichSu` |
| [38](src/view/ImportPanel.java#L38) | Biến | `tblHistory` | `bangLichSu` |
| [39](src/view/ImportPanel.java#L39) | Biến | `historyDetailTableModel` | `duLieuChiTietPhieu` |
| [40](src/view/ImportPanel.java#L40) | Biến | `tblHistoryDetail` | `bangChiTietPhieu` |
| [47](src/view/ImportPanel.java#L47) | Hàm | `initComponents` | `taoGiaoDien` |
| [72](src/view/ImportPanel.java#L72) | Hàm | `createTabNewImport` | `taoTrangNhapHang` |
| [175](src/view/ImportPanel.java#L175) | Hàm | `createTabImportHistory` | `taoTrangLichSuNhap` |
| [226](src/view/ImportPanel.java#L226) | Hàm | `createFieldPanel` | `taoKhungNhap` |
| [236](src/view/ImportPanel.java#L236) | Hàm | `hasDraft` | `coDuLieuChuaLuu` |
| [240](src/view/ImportPanel.java#L240) | Hàm | `onProductSelected` | `khiChonSanPham` |
| [247](src/view/ImportPanel.java#L247) | Hàm | `loadData` | `taiDuLieu` |
| [267](src/view/ImportPanel.java#L267) | Hàm | `addItemToReceipt` | `themVaoPhieuNhap` |
| [300](src/view/ImportPanel.java#L300) | Hàm | `removeItemFromReceipt` | `boKhoiPhieuNhap` |
| [311](src/view/ImportPanel.java#L311) | Hàm | `refreshCurrentItemsTable` | `capNhatBangHangNhap` |
| [324](src/view/ImportPanel.java#L324) | Hàm | `saveImportReceipt` | `luuPhieuNhap` |
| [360](src/view/ImportPanel.java#L360) | Hàm | `viewHistoryDetail` | `xemChiTietPhieu` |
| [378](src/view/ImportPanel.java#L378) | Hàm | `resetCreateForm` | `lamMoiPhieuNhap` |

### src/view/LoginPanel.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [16](src/view/LoginPanel.java#L16) | Biến | `appController` | `dieuKhien` |
| [17](src/view/LoginPanel.java#L17) | Biến | `txtUsername` | `oTenDangNhap` |
| [18](src/view/LoginPanel.java#L18) | Biến | `txtPassword` | `oMatKhau` |
| [19](src/view/LoginPanel.java#L19) | Biến | `lblError` | `nhanLoi` |
| [26](src/view/LoginPanel.java#L26) | Hàm | `initComponents` | `taoGiaoDien` |
| [126](src/view/LoginPanel.java#L126) | Hàm | `performLogin` | `xuLyDangNhap` |
| [153](src/view/LoginPanel.java#L153) | Hàm | `clearFields` | `xoaThongTinNhap` |

### src/view/MainFrame.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [10](src/view/MainFrame.java#L10) | Biến | `appController` | `dieuKhien` |
| [12](src/view/MainFrame.java#L12) | Biến | `rootCardLayout` | `boCucChinh` |
| [13](src/view/MainFrame.java#L13) | Biến | `rootPanel` | `khungChinh` |
| [15](src/view/MainFrame.java#L15) | Biến | `loginPanel` | `trangDangNhap` |
| [16](src/view/MainFrame.java#L16) | Biến | `mainLayout` | `giaoDienChinh` |
| [24](src/view/MainFrame.java#L24) | Hàm | `initComponents` | `taoGiaoDien` |
| [47](src/view/MainFrame.java#L47) | Hàm | `showCard` | `hienManHinh` |
| [60](src/view/MainFrame.java#L60) | Hàm | `onLoginSuccess` | `khiDangNhapThanhCong` |

### src/view/MainLayout.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [12](src/view/MainLayout.java#L12) | Biến | `appController` | `dieuKhien` |
| [13](src/view/MainLayout.java#L13) | Biến | `lblUserInfo` | `nhanNguoiDung` |
| [14](src/view/MainLayout.java#L14) | Biến | `lblUserRole` | `nhanVaiTro` |
| [15](src/view/MainLayout.java#L15) | Biến | `contentCardLayout` | `boCucTrang` |
| [16](src/view/MainLayout.java#L16) | Biến | `contentPanel` | `khungNoiDung` |
| [17](src/view/MainLayout.java#L17) | Biến | `sidebar` | `thanhBen` |
| [18](src/view/MainLayout.java#L18) | Biến | `brand` | `nhanThuongHieu` |
| [19](src/view/MainLayout.java#L19) | Biến | `menu` | `danhMuc` |
| [20](src/view/MainLayout.java#L20) | Biến | `dashboardPanel` | `trangTongQuan` |
| [21](src/view/MainLayout.java#L21) | Biến | `productPanel` | `trangSanPham` |
| [22](src/view/MainLayout.java#L22) | Biến | `customerPanel` | `trangKhachHang` |
| [23](src/view/MainLayout.java#L23) | Biến | `importPanel` | `trangNhapHang` |
| [24](src/view/MainLayout.java#L24) | Biến | `salesPanel` | `trangBanHang` |
| [25](src/view/MainLayout.java#L25) | Biến | `statisticsPanel` | `trangThongKe` |
| [26](src/view/MainLayout.java#L26) | Biến | `staffPanel` | `trangNhanVien` |
| [27](src/view/MainLayout.java#L27) | Biến | `navButtons` | `cacNutChuyenTrang` |
| [28](src/view/MainLayout.java#L28) | Biến | `names` | `dsTen` |
| [30](src/view/MainLayout.java#L30) | Biến | `titles` | `cacTieuDe` |
| [32](src/view/MainLayout.java#L32) | Biến | `currentCard` | `trangHienTai` |
| [33](src/view/MainLayout.java#L33) | Biến | `updating` | `dangCapNhat` |
| [83](src/view/MainLayout.java#L83) | Hàm | `header` | `taoThanhTieuDe` |
| [121](src/view/MainLayout.java#L121) | Hàm | `changeOwnPassword` | `doiMatKhauCaNhan` |
| [141](src/view/MainLayout.java#L141) | Hàm | `showContentCard` | `chuyenTrang` |
| [170](src/view/MainLayout.java#L170) | Hàm | `refreshHeader` | `capNhatTieuDe` |
| [182](src/view/MainLayout.java#L182) | Hàm | `updateSessionUser` | `capNhatNguoiDung` |
| [195](src/view/MainLayout.java#L195) | Biến (NavIcon) | `index` | `viTri` |

### src/view/Page.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [8](src/view/Page.java#L8) | Biến | `narrowHeight` | `chieuCaoKhiHep` |
| [8](src/view/Page.java#L8) | Biến | `normalHeight` | `chieuCaoChuan` |
| [8](src/view/Page.java#L8) | Biến | `split` | `nguongChiaCot` |
| [10](src/view/Page.java#L10) | Hàm | `wrap` | `taoVungCuon` |
| [54](src/view/Page.java#L54) | Hàm | `grid` | `taoLuoi` |
| [82](src/view/Page.java#L82) | Hàm | `toolbar` | `taoThanhCongCu` |

### src/view/ProductPanel.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [21](src/view/ProductPanel.java#L21) | Biến | `appController` | `dieuKhien` |
| [23](src/view/ProductPanel.java#L23) | Biến | `tblProduct` | `bangSanPham` |
| [24](src/view/ProductPanel.java#L24) | Biến | `tableModel` | `duLieuBang` |
| [26](src/view/ProductPanel.java#L26) | Biến | `txtSearch` | `oTimKiem` |
| [27](src/view/ProductPanel.java#L27) | Biến | `txtId` | `oMa` |
| [28](src/view/ProductPanel.java#L28) | Biến | `txtName` | `oTen` |
| [29](src/view/ProductPanel.java#L29) | Biến | `cbBrand` | `chonHang` |
| [30](src/view/ProductPanel.java#L30) | Biến | `txtPrice` | `oGiaBan` |
| [31](src/view/ProductPanel.java#L31) | Biến | `txtCostPrice` | `oGiaVon` |
| [32](src/view/ProductPanel.java#L32) | Biến | `txtStock` | `oTonKho` |
| [33](src/view/ProductPanel.java#L33) | Biến | `txtDescription` | `oMoTa` |
| [35](src/view/ProductPanel.java#L35) | Biến | `btnAdd` | `nutThem` |
| [36](src/view/ProductPanel.java#L36) | Biến | `btnUpdate` | `nutSua` |
| [37](src/view/ProductPanel.java#L37) | Biến | `btnDelete` | `nutXoa` |
| [38](src/view/ProductPanel.java#L38) | Biến | `btnClear` | `nutLamMoi` |
| [40](src/view/ProductPanel.java#L40) | Biến | `BRANDS` | `DANH_SACH_HANG` |
| [48](src/view/ProductPanel.java#L48) | Hàm | `initComponents` | `taoGiaoDien` |
| [180](src/view/ProductPanel.java#L180) | Hàm | `addFormField` | `themOThongTin` |
| [196](src/view/ProductPanel.java#L196) | Hàm | `loadData` | `taiDuLieu` |
| [209](src/view/ProductPanel.java#L209) | Hàm | `updateRolePermissions` | `capNhatQuyen` |
| [215](src/view/ProductPanel.java#L215) | Hàm | `searchProducts` | `timSanPham` |
| [226](src/view/ProductPanel.java#L226) | Hàm | `selectProductFromTable` | `chonSanPhamTrongBang` |
| [246](src/view/ProductPanel.java#L246) | Hàm | `addProduct` | `themSanPham` |
| [272](src/view/ProductPanel.java#L272) | Hàm | `updateProduct` | `suaSanPham` |
| [301](src/view/ProductPanel.java#L301) | Hàm | `deleteProduct` | `xoaSanPham` |
| [332](src/view/ProductPanel.java#L332) | Hàm | `clearForm` | `xoaTrang` |

### src/view/RevenueChart.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [15](src/view/RevenueChart.java#L15) | Biến | `totals` | `doanhThuTheoNgay` |
| [16](src/view/RevenueChart.java#L16) | Biến | `DATE` | `MAU_NGAY` |
| [23](src/view/RevenueChart.java#L23) | Hàm | `showInvoices` | `hienDoanhThu` |

### src/view/SalesPanel.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [29](src/view/SalesPanel.java#L29) | Biến | `appController` | `dieuKhien` |
| [32](src/view/SalesPanel.java#L32) | Biến | `txtSearchProduct` | `oTimSanPham` |
| [33](src/view/SalesPanel.java#L33) | Biến | `tblProducts` | `bangSanPham` |
| [34](src/view/SalesPanel.java#L34) | Biến | `productTableModel` | `duLieuSanPham` |
| [35](src/view/SalesPanel.java#L35) | Biến | `spQuantity` | `chonSoLuong` |
| [38](src/view/SalesPanel.java#L38) | Biến | `txtInvoiceId` | `oMaHoaDon` |
| [39](src/view/SalesPanel.java#L39) | Biến | `cbCustomer` | `chonKhachHang` |
| [40](src/view/SalesPanel.java#L40) | Biến | `txtCustomerPhone` | `oSdtKhachHang` |
| [41](src/view/SalesPanel.java#L41) | Biến | `txtCustomerName` | `oTenKhachHang` |
| [43](src/view/SalesPanel.java#L43) | Biến | `tblCart` | `bangGioHang` |
| [44](src/view/SalesPanel.java#L44) | Biến | `cartTableModel` | `duLieuGioHang` |
| [45](src/view/SalesPanel.java#L45) | Biến | `cartItems` | `gioHang` |
| [47](src/view/SalesPanel.java#L47) | Biến | `lblTotalAmount` | `nhanTongTien` |
| [48](src/view/SalesPanel.java#L48) | Biến | `txtDiscount` | `oGiamGia` |
| [49](src/view/SalesPanel.java#L49) | Biến | `lblFinalAmount` | `nhanPhaiTra` |
| [50](src/view/SalesPanel.java#L50) | Biến | `btnCheckout` | `nutThanhToan` |
| [51](src/view/SalesPanel.java#L51) | Biến | `loading` | `dangTai` |
| [52](src/view/SalesPanel.java#L52) | Biến | `lastInvoice` | `maHoaDonVuaLap` |
| [53](src/view/SalesPanel.java#L53) | Biến | `guest` | `khachLe` |
| [65](src/view/SalesPanel.java#L65) | Hàm | `initComponents` | `taoGiaoDien` |
| [292](src/view/SalesPanel.java#L292) | Hàm | `createFieldPanel` | `taoKhungNhap` |
| [302](src/view/SalesPanel.java#L302) | Hàm | `loadData` | `taiDuLieu` |
| [321](src/view/SalesPanel.java#L321) | Hàm | `searchProducts` | `timSanPham` |
| [331](src/view/SalesPanel.java#L331) | Hàm | `onCustomerSelected` | `khiChonKhachHang` |
| [341](src/view/SalesPanel.java#L341) | Hàm | `addToCart` | `themVaoGio` |
| [393](src/view/SalesPanel.java#L393) | Hàm | `removeFromCart` | `boKhoiGio` |
| [404](src/view/SalesPanel.java#L404) | Hàm | `clearCart` | `xoaHetGio` |
| [410](src/view/SalesPanel.java#L410) | Hàm | `refreshCartTable` | `capNhatGioHang` |
| [421](src/view/SalesPanel.java#L421) | Hàm | `hasDraft` | `coDuLieuChuaLuu` |
| [425](src/view/SalesPanel.java#L425) | Hàm | `editQuantity` | `suaSoLuong` |
| [448](src/view/SalesPanel.java#L448) | Hàm | `error` | `baoLoi` |
| [452](src/view/SalesPanel.java#L452) | Hàm | `discount` | `layGiamGia` |
| [457](src/view/SalesPanel.java#L457) | Hàm | `recalculateAmounts` | `tinhLaiTien` |
| [474](src/view/SalesPanel.java#L474) | Hàm | `performCheckout` | `thanhToan` |
| [518](src/view/SalesPanel.java#L518) | Hàm | `finish` | `hoanTatBanHang` |
| [527](src/view/SalesPanel.java#L527) | Hàm | `resetSalesForm` | `lamMoiDonHang` |

### src/view/StaffPanel.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [20](src/view/StaffPanel.java#L20) | Biến | `app` | `dieuKhien` |
| [21](src/view/StaffPanel.java#L21) | Biến | `service` | `xuLyTaiKhoan` |
| [22](src/view/StaffPanel.java#L22) | Biến | `refreshHeader` | `capNhatTieuDe` |
| [23](src/view/StaffPanel.java#L23) | Biến | `search` | `oTimKiem` |
| [24](src/view/StaffPanel.java#L24) | Biến | `roles` | `locVaiTro` |
| [26](src/view/StaffPanel.java#L26) | Biến | `statuses` | `locTrangThai` |
| [28](src/view/StaffPanel.java#L28) | Biến | `rows` | `duLieuNhanVien` |
| [37](src/view/StaffPanel.java#L37) | Biến | `table` | `bang` |
| [38](src/view/StaffPanel.java#L38) | Biến | `count` | `nhanSoLuong` |
| [39](src/view/StaffPanel.java#L39) | Biến | `detail` | `nhanChiTiet` |
| [40](src/view/StaffPanel.java#L40) | Biến | `notice` | `nhanThongBao` |
| [41](src/view/StaffPanel.java#L41) | Biến | `edit` | `nutSua` |
| [42](src/view/StaffPanel.java#L42) | Biến | `reset` | `nutDatLai` |
| [43](src/view/StaffPanel.java#L43) | Biến | `lock` | `nutKhoa` |
| [44](src/view/StaffPanel.java#L44) | Biến | `delete` | `nutXoa` |
| [45](src/view/StaffPanel.java#L45) | Biến | `sales` | `nutXemHoaDon` |
| [46](src/view/StaffPanel.java#L46) | Biến | `profiles` | `dsHoSo` |
| [47](src/view/StaffPanel.java#L47) | Biến | `visible` | `dsHienThi` |
| [161](src/view/StaffPanel.java#L161) | Hàm | `loadData` | `taiDuLieu` |
| [168](src/view/StaffPanel.java#L168) | Hàm | `reload` | `taiLaiDanhSach` |
| [183](src/view/StaffPanel.java#L183) | Hàm | `clearFilters` | `xoaBoLoc` |
| [189](src/view/StaffPanel.java#L189) | Hàm | `filter` | `locDanhSach` |
| [219](src/view/StaffPanel.java#L219) | Hàm | `selected` | `layHoSoDangChon` |
| [224](src/view/StaffPanel.java#L224) | Hàm | `protectedAccount` | `laTaiKhoanDuocBaoVe` |
| [229](src/view/StaffPanel.java#L229) | Hàm | `updateSelection` | `capNhatLuaChon` |
| [265](src/view/StaffPanel.java#L265) | Hàm | `editProfile` | `suaHoSo` |
| [275](src/view/StaffPanel.java#L275) | Hàm | `confirmChange` | `xacNhanThayDoi` |

### src/view/StatisticsPanel.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [18](src/view/StatisticsPanel.java#L18) | Biến | `appController` | `dieuKhien` |
| [20](src/view/StatisticsPanel.java#L20) | Biến | `chart` | `bieuDo` |
| [21](src/view/StatisticsPanel.java#L21) | Biến | `cbTimeFilter` | `chonThoiGian` |
| [22](src/view/StatisticsPanel.java#L22) | Biến | `seller` | `chonThuNgan` |
| [23](src/view/StatisticsPanel.java#L23) | Biến | `query` | `oTraCuu` |
| [35](src/view/StatisticsPanel.java#L35) | Biến | `loading` | `dangTai` |
| [36](src/view/StatisticsPanel.java#L36) | Biến | `lblFilteredRevenue` | `nhanDoanhThu` |
| [37](src/view/StatisticsPanel.java#L37) | Biến | `lblFilteredOrders` | `nhanSoHoaDon` |
| [38](src/view/StatisticsPanel.java#L38) | Biến | `lblFilteredItemsSold` | `nhanSoMayDaBan` |
| [40](src/view/StatisticsPanel.java#L40) | Biến | `tblInvoices` | `bangHoaDon` |
| [41](src/view/StatisticsPanel.java#L41) | Biến | `invoiceTableModel` | `duLieuHoaDon` |
| [43](src/view/StatisticsPanel.java#L43) | Biến | `tblInvoiceDetails` | `bangChiTietHoaDon` |
| [44](src/view/StatisticsPanel.java#L44) | Biến | `detailTableModel` | `duLieuChiTiet` |
| [46](src/view/StatisticsPanel.java#L46) | Biến | `tblTopProducts` | `bangBanChay` |
| [47](src/view/StatisticsPanel.java#L47) | Biến | `topProductsTableModel` | `duLieuBanChay` |
| [54](src/view/StatisticsPanel.java#L54) | Hàm | `initComponents` | `taoGiaoDien` |
| [226](src/view/StatisticsPanel.java#L226) | Hàm | `createMetricCard` | `taoTheChiSo` |
| [237](src/view/StatisticsPanel.java#L237) | Hàm | `loadData` | `taiDuLieu` |
| [256](src/view/StatisticsPanel.java#L256) | Hàm | `showSeller` | `locTheoThuNgan` |
| [270](src/view/StatisticsPanel.java#L270) | Hàm | `applyFilter` | `apDungBoLoc` |
| [332](src/view/StatisticsPanel.java#L332) | Hàm | `showSelectedInvoiceDetails` | `hienChiTietHoaDon` |

### src/view/TextChange.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [6](src/view/TextChange.java#L6) | Biến | `action` | `thaoTac` |

### tests/Check.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [18](tests/Check.java#L18) | Biến | `a` | `dieuKhien` |
| [19](tests/Check.java#L19) | Biến | `p` | `xuLySanPham` |
| [20](tests/Check.java#L20) | Biến | `s` | `xuLyBanHang` |
| [21](tests/Check.java#L21) | Biến | `im` | `xuLyNhapHang` |
| [22](tests/Check.java#L22) | Biến | `st` | `xuLyThongKe` |
| [24](tests/Check.java#L24) | Hàm | `init` | `khoiTao` |
| [32](tests/Check.java#L32) | Hàm | `log` | `ghiNhatKy` |
| [36](tests/Check.java#L36) | Hàm | `test` | `kiemTra` |
| [43](tests/Check.java#L43) | Hàm (Op) | `run` | `thucHien` |
| [46](tests/Check.java#L46) | Hàm | `rejects` | `biTuChoi` |
| [57](tests/Check.java#L57) | Hàm | `prod` | `taoSanPhamThu` |
| [61](tests/Check.java#L61) | Hàm | `sale` | `taoHoaDonThu` |
| [69](tests/Check.java#L69) | Hàm | `receipt` | `taoPhieuNhapThu` |
| [75](tests/Check.java#L75) | Hàm | `stock` | `layTonKho` |
| [79](tests/Check.java#L79) | Hàm | `disk` | `docTonKhoTuTep` |
| [83](tests/Check.java#L83) | Hàm | `basic` | `kiemTraCoBan` |
| [157](tests/Check.java#L157) | Hàm | `resume` | `kiemTraSauKhiMoLai` |
| [205](tests/Check.java#L205) | Hàm | `faults` | `thuLoiTep` |

### tests/Pos.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [12](tests/Pos.java#L12) | Biến | `label` | `tenAnh` |
| [13](tests/Pos.java#L13) | Biến | `last` | `tieuDeCuoi` |
| [15](tests/Pos.java#L15) | Hàm | `closeDialogs` | `dongHopThoai` |
| [36](tests/Pos.java#L36) | Hàm | `runPos` | `kiemTraBanHang` |

### tests/StaffCheck.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [17](tests/StaffCheck.java#L17) | Hàm | `serviceChecks` | `kiemTraNghiepVu` |
| [106](tests/StaffCheck.java#L106) | Hàm | `collect` | `timThanhPhan` |
| [115](tests/StaffCheck.java#L115) | Biến | `dialogError` | `loiHopThoai` |
| [117](tests/StaffCheck.java#L117) | Hàm | `dialog` | `thaoTacHopThoai` |
| [153](tests/StaffCheck.java#L153) | Hàm | `swingChecks` | `kiemTraGiaoDien` |

### tests/UiCheck.java

| Dòng | Loại | Tên cũ | Tên mới |
|---:|---|---|---|
| [15](tests/UiCheck.java#L15) | Biến | `f` | `cuaSoChinh` |
| [16](tests/UiCheck.java#L16) | Biến | `m` | `giaoDienChinh` |
| [17](tests/UiCheck.java#L17) | Biến | `l` | `trangDangNhap` |
| [19](tests/UiCheck.java#L19) | Hàm | `get` | `layTruong` |
| [25](tests/UiCheck.java#L25) | Hàm | `box` | `layONhap` |
| [29](tests/UiCheck.java#L29) | Hàm | `tbl` | `layBang` |
| [33](tests/UiCheck.java#L33) | Hàm | `action` | `goiHam` |
| [39](tests/UiCheck.java#L39) | Hàm | `login` | `dangNhapThu` |
| [45](tests/UiCheck.java#L45) | Hàm | `capture` | `chupManHinh` |
| [57](tests/UiCheck.java#L57) | Hàm | `report` | `kiemTraBoCuc` |
| [70](tests/UiCheck.java#L70) | Hàm | `run` | `kiemTraManHinh` |
