-- =====================================================================
-- GaraTech - Dữ liệu mẫu (Seed Data)
-- Mật khẩu tất cả tài khoản: Garatech@123
-- Áp dụng cho mô hình Phiếu Tiếp nhận - Sửa chữa thống nhất
-- =====================================================================

USE GaraTechDB;
GO

SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

PRINT N'-> Đang nạp dữ liệu mẫu vào GaraTechDB...';
GO

-- 1. NHÂN VIÊN
INSERT INTO NhanVien(maNV,hoTen,soDienThoai,email,diaChi,vaiTro,chuyenNganh,heSoLuong,luongCoBan) VALUES
 ('NV26001',N'Nguyễn Văn An','0901000001','an.ql@garatech.vn',N'Q.1, TP.HCM',N'Quản lý',NULL,3.00,15000000),
 ('NV26002',N'Trần Thị Bình','0901000002','binh.tn@garatech.vn',N'Q.3, TP.HCM',N'Nhân viên tiếp nhận',NULL,2.00,9000000),
 ('NV26003',N'Lê Minh Cường','0901000003','cuong.ktv@garatech.vn',N'Gò Vấp, TP.HCM',N'Kỹ thuật viên',N'Bảo dưỡng & Phanh',2.50,11000000),
 ('NV26004',N'Phạm Thu Dung','0901000004','dung.kho@garatech.vn',N'Q.7, TP.HCM',N'Nhân viên kho',NULL,2.00,9500000),
 ('NV26005',N'Trần Quốc Huy','0901000005','huy.ktv@garatech.vn',N'Tân Bình, TP.HCM',N'Kỹ thuật viên',N'Điện - Điều hòa',2.40,10500000),
 ('NV26006',N'Nguyễn Hoàng Nam','0901000006','nam.ktv@garatech.vn',N'Bình Thạnh, TP.HCM',N'Kỹ thuật viên',N'Động cơ & Gầm',2.60,11500000),
 ('NV26007',N'Vũ Thanh Tùng','0901000007','tung.ktv@garatech.vn',N'TP.Thủ Đức, TP.HCM',N'Kỹ thuật viên',N'Điều hòa',2.30,10500000),
 ('NV26008',N'Ngô Đức Thịnh','0901000008','thinh.ktv@garatech.vn',N'Q.Tân Bình, TP.HCM',N'Kỹ thuật viên',N'Thân vỏ & sơn',2.20,10200000),
 ('NV26009',N'Phan Gia Bảo','0901000009','bao.ktv@garatech.vn',N'Q.8, TP.HCM',N'Kỹ thuật viên',N'Hộp số & truyền động',2.80,12000000),
 ('NV26010',N'Trịnh Minh Khôi','0901000010','khoi.ktv@garatech.vn',N'Q.Phú Nhuận, TP.HCM',N'Kỹ thuật viên',N'Bảo dưỡng tổng quát',2.00,9800000),
 ('NV26011',N'Lý Thị Hạnh','0901000011','hanh.tn@garatech.vn',N'Q.10, TP.HCM',N'Nhân viên tiếp nhận',NULL,1.80,8500000),
 ('NV26012',N'Đỗ Văn Kiên','0901000012','kien.kho@garatech.vn',N'Q.Gò Vấp, TP.HCM',N'Nhân viên kho',NULL,1.80,8800000);
GO

-- 2. TÀI KHOẢN
INSERT INTO TaiKhoan(tenDangNhap,matKhau,maNV) VALUES
 ('NV26001','120000$Z2FyYXRlY2gtc2VlZC0wMQ==$KTRpwwHgF594JkWxfWHliAxXedeT7S5CsLtQlAr1ycs=','NV26001'),
 ('NV26002','120000$Z2FyYXRlY2gtc2VlZC0wMQ==$KTRpwwHgF594JkWxfWHliAxXedeT7S5CsLtQlAr1ycs=','NV26002'),
 ('NV26003','120000$Z2FyYXRlY2gtc2VlZC0wMQ==$KTRpwwHgF594JkWxfWHliAxXedeT7S5CsLtQlAr1ycs=','NV26003'),
 ('NV26004','120000$Z2FyYXRlY2gtc2VlZC0wMQ==$KTRpwwHgF594JkWxfWHliAxXedeT7S5CsLtQlAr1ycs=','NV26004'),
 ('NV26005','120000$Z2FyYXRlY2gtc2VlZC0wMQ==$KTRpwwHgF594JkWxfWHliAxXedeT7S5CsLtQlAr1ycs=','NV26005'),
 ('NV26006','120000$Z2FyYXRlY2gtc2VlZC0wMQ==$KTRpwwHgF594JkWxfWHliAxXedeT7S5CsLtQlAr1ycs=','NV26006'),
 ('NV26007','120000$Z2FyYXRlY2gtc2VlZC0wMQ==$KTRpwwHgF594JkWxfWHliAxXedeT7S5CsLtQlAr1ycs=','NV26007'),
 ('NV26008','120000$Z2FyYXRlY2gtc2VlZC0wMQ==$KTRpwwHgF594JkWxfWHliAxXedeT7S5CsLtQlAr1ycs=','NV26008'),
 ('NV26009','120000$Z2FyYXRlY2gtc2VlZC0wMQ==$KTRpwwHgF594JkWxfWHliAxXedeT7S5CsLtQlAr1ycs=','NV26009'),
 ('NV26010','120000$Z2FyYXRlY2gtc2VlZC0wMQ==$KTRpwwHgF594JkWxfWHliAxXedeT7S5CsLtQlAr1ycs=','NV26010'),
 ('NV26011','120000$Z2FyYXRlY2gtc2VlZC0wMQ==$KTRpwwHgF594JkWxfWHliAxXedeT7S5CsLtQlAr1ycs=','NV26011'),
 ('NV26012','120000$Z2FyYXRlY2gtc2VlZC0wMQ==$KTRpwwHgF594JkWxfWHliAxXedeT7S5CsLtQlAr1ycs=','NV26012');
GO

-- 3. DANH MỤC DỊCH VỤ
INSERT INTO DichVu(maDichVu,tenDichVu,moTa,donGiaCong,thoiGianUocTinh,capDoBaoDuong) VALUES
 ('DV0001',N'Thay dầu động cơ',N'Xả dầu cũ, thay dầu và lọc dầu',150000,0.5,N'Cấp 1'),
 ('DV0002',N'Thay má phanh trước',N'Tháo, thay má phanh, kiểm tra đĩa',250000,1.0,N'Cấp 2'),
 ('DV0003',N'Bảo dưỡng định kỳ 10.000 km',N'Kiểm tra toàn diện 24 hạng mục',400000,2.0,N'Cấp 3'),
 ('DV0004',N'Vệ sinh kim phun & họng nạp',N'Xúc rửa kim phun bằng dung dịch chuyên dụng',200000,1.0,N'Cấp 2'),
 ('DV0005',N'Cân bằng động 4 bánh xe',N'Kiểm tra và cân chì bánh xe',300000,1.5,N'Cấp 2'),
 ('DV0006',N'Bảo dưỡng định kỳ 5.000 km',N'Thay dầu, lọc dầu, kiểm tra tổng quát 12 hạng mục',250000,1.0,N'Cấp 2'),
 ('DV0007',N'Bảo dưỡng định kỳ 20.000 km',N'Thay dầu, lọc gió, kiểm tra phanh, treo, 36 hạng mục',650000,3.0,N'Cấp 4'),
 ('DV0008',N'Bảo dưỡng định kỳ 40.000 km',N'Bảo dưỡng lớn: thay các loại lọc, dầu, kiểm tra toàn bộ gầm',950000,4.5,N'Cấp 4'),
 ('DV0009',N'Thay bugi',N'Tháo, thay bộ bugi, kiểm tra bobin đánh lửa',180000,0.8,N'Cấp 1'),
 ('DV0010',N'Thay dây curoa tổng',N'Thay dây curoa và kiểm tra bi tì, bi tăng',300000,1.5,N'Cấp 2'),
 ('DV0011',N'Thay bơm nước động cơ',N'Xả nước làm mát, thay bơm nước, châm nước làm mát',450000,2.5,N'Cấp 3'),
 ('DV0012',N'Thay van hằng nhiệt',N'Thay van hằng nhiệt, kiểm tra hệ thống làm mát',250000,1.5,N'Cấp 2'),
 ('DV0013',N'Chẩn đoán lỗi động cơ',N'Đọc lỗi bằng máy chẩn đoán, kiểm tra cảm biến',150000,0.5,N'Cấp 2'),
 ('DV0014',N'Vệ sinh buồng đốt & bướm ga',N'Làm sạch bướm ga, buồng đốt, cổ hút',220000,1.0,N'Cấp 2'),
 ('DV0015',N'Thay dầu hộp số tự động',N'Xả dầu cũ, thay dầu ATF, kiểm tra rò rỉ',350000,1.5,N'Cấp 3'),
 ('DV0016',N'Thay bộ ly hợp (côn)',N'Tháo hộp số, thay bộ ly hợp và bi T',1200000,5.0,N'Cấp 2'),
 ('DV0017',N'Thay má phanh sau',N'Tháo, thay má phanh sau, vệ sinh cụm phanh',220000,1.0,N'Cấp 2'),
 ('DV0018',N'Thay / tiện đĩa phanh',N'Thay hoặc tiện lại đĩa phanh, kiểm tra độ đảo',350000,1.5,N'Cấp 2'),
 ('DV0019',N'Thay dầu phanh',N'Xả khí, thay dầu phanh DOT4 toàn hệ thống',200000,1.0,N'Cấp 2'),
 ('DV0020',N'Thay giảm xóc trước (cặp)',N'Tháo, thay cặp giảm xóc trước và cao su chân',600000,3.0,N'Cấp 2'),
 ('DV0021',N'Thay rotuyn lái',N'Thay rotuyn lái trong / ngoài, kiểm tra thước lái',280000,1.5,N'Cấp 4'),
 ('DV0022',N'Cân chỉnh độ chụm bánh xe',N'Cân chỉnh góc đặt bánh bằng máy 3D',350000,1.5,N'Cấp 2'),
 ('DV0023',N'Kiểm tra hệ thống điện',N'Đo ắc quy, máy phát, kiểm tra dây điện và cầu chì',150000,0.8,N'Cấp 1'),
 ('DV0024',N'Thay ắc quy',N'Tháo, lắp ắc quy mới, kiểm tra hệ thống sạc',100000,0.5,N'Cấp 2'),
 ('DV0025',N'Thay bóng đèn pha',N'Thay bóng đèn pha / cos, căn chỉnh chùm sáng',80000,0.5,N'Cấp 2'),
 ('DV0026',N'Nạp gas điều hòa',N'Hút chân không, nạp gas R134a, kiểm tra áp suất',250000,1.0,N'Cấp 2'),
 ('DV0027',N'Vệ sinh dàn lạnh điều hòa',N'Vệ sinh dàn lạnh, khử mùi hôi',400000,2.0,N'Cấp 3'),
 ('DV0028',N'Thay lọc gió điều hòa',N'Thay lọc gió cabin',60000,0.3,N'Cấp 1'),
 ('DV0029',N'Vá / thay lốp (1 bánh)',N'Tháo lốp, vá hoặc thay lốp mới, cân bằng',60000,0.5,N'Cấp 2'),
 ('DV0030',N'Đảo lốp 4 bánh',N'Đảo lốp theo sơ đồ, kiểm tra áp suất',100000,0.7,N'Cấp 1'),
 ('DV0031',N'Phủ ceramic & đánh bóng',N'Đánh bóng sơn toàn xe và phủ lớp ceramic bảo vệ',1800000,8.0,N'Cấp 2'),
 ('DV0032',N'Xử lý trầy xước & dặm sơn',N'Làm phẳng, dặm sơn các vết trầy xước nhẹ',500000,3.0,N'Cấp 2'),
 ('DV0033',N'Rửa xe & vệ sinh nội thất',N'Rửa xe, hút bụi, vệ sinh nội thất',120000,1.0,N'Cấp 1'),
 ('DV0034',N'Cứu hộ xe 24/7',N'Cứu hộ và kéo xe trong nội thành (tạm ngừng)',400000,2.0,N'Cấp 4');
GO

-- 4. PHỤ TÙNG
INSERT INTO PhuTung(maPhuTung,tenPhuTung,loaiPhuTung,donViTinh,donGiaNhap,donGiaBan,soLuongTon,tonKhoToiThieu,viTriLuuKho,thoiGianBaoHanh) VALUES
 ('PT0001',N'Dầu nhớt 5W-30 (1L)',N'Dầu nhớt',N'Lít',120000,180000,40,10,N'Kệ A1',0),
 ('PT0002',N'Lọc dầu động cơ',N'Động cơ',N'Cái',60000,100000,15,5,N'Kệ A2',3),
 ('PT0003',N'Má phanh trước chính hãng',N'Phanh',N'Bộ',450000,650000,10,5,N'Kệ B1',6),
 ('PT0004',N'Bugi Iridium',N'Động cơ',N'Cái',70000,110000,20,8,N'Kệ A3',6),
 ('PT0005',N'Lọc gió điều hòa',N'Điều hòa',N'Cái',90000,150000,8,5,N'Kệ B2',3),
 ('PT0006',N'Dầu nhớt 0W-20 tổng hợp (1L)',N'Dầu nhớt',N'Lít',140000,210000,24,10,N'Kệ A1',0),
 ('PT0007',N'Dầu nhớt 10W-40 bán tổng hợp (1L)',N'Dầu nhớt',N'Lít',95000,150000,30,10,N'Kệ A1',0),
 ('PT0008',N'Dầu hộp số tự động ATF (1L)',N'Dầu nhớt',N'Lít',160000,240000,5,6,N'Kệ A1',0),
 ('PT0009',N'Dầu phanh DOT4 (500ml)',N'Dầu nhớt',N'Chai',70000,110000,12,6,N'Kệ A1',0),
 ('PT0010',N'Nước làm mát động cơ (1L)',N'Làm mát',N'Lít',45000,80000,25,10,N'Kệ A4',0),
 ('PT0011',N'Lọc gió động cơ',N'Lọc',N'Cái',80000,130000,14,6,N'Kệ A2',3),
 ('PT0012',N'Lọc nhiên liệu',N'Lọc',N'Cái',120000,190000,9,4,N'Kệ A2',3),
 ('PT0013',N'Bugi niken tiêu chuẩn',N'Động cơ',N'Cái',35000,60000,30,12,N'Kệ A3',3),
 ('PT0014',N'Dây curoa tổng',N'Động cơ',N'Sợi',220000,330000,8,4,N'Kệ C1',6),
 ('PT0015',N'Bơm nước động cơ',N'Làm mát',N'Cái',380000,560000,2,3,N'Kệ C1',12),
 ('PT0016',N'Van hằng nhiệt',N'Làm mát',N'Cái',150000,240000,5,3,N'Kệ C1',12),
 ('PT0017',N'Gioăng nắp máy',N'Động cơ',N'Bộ',480000,720000,4,2,N'Kệ C2',12),
 ('PT0018',N'Cảm biến oxy',N'Động cơ',N'Cái',450000,680000,6,3,N'Kệ C2',12),
 ('PT0019',N'Má phanh sau',N'Phanh',N'Bộ',320000,480000,9,5,N'Kệ B1',6),
 ('PT0020',N'Đĩa phanh trước',N'Phanh',N'Cái',480000,720000,8,4,N'Kệ B1',12),
 ('PT0021',N'Đĩa phanh sau',N'Phanh',N'Cái',380000,570000,4,4,N'Kệ B1',12),
 ('PT0022',N'Giảm xóc trước',N'Treo & lái',N'Cái',650000,950000,6,4,N'Kệ D1',12),
 ('PT0023',N'Rotuyn lái ngoài',N'Treo & lái',N'Cái',180000,290000,10,4,N'Kệ D1',6),
 ('PT0024',N'Cao su cân bằng',N'Treo & lái',N'Cái',60000,110000,14,6,N'Kệ D1',3),
 ('PT0025',N'Bi moay-ơ bánh trước',N'Treo & lái',N'Cái',420000,640000,6,3,N'Kệ D2',12),
 ('PT0026',N'Ắc quy 12V 45Ah',N'Điện',N'Bình',1050000,1450000,5,3,N'Kệ E1',12),
 ('PT0027',N'Ắc quy 12V 60Ah',N'Điện',N'Bình',1350000,1850000,0,3,N'Kệ E1',12),
 ('PT0028',N'Bóng đèn pha LED H4',N'Đèn',N'Cái',180000,290000,12,6,N'Kệ E2',6),
 ('PT0029',N'Bóng đèn halogen H7',N'Đèn',N'Cái',55000,95000,16,8,N'Kệ E2',3),
 ('PT0030',N'Gạt mưa trước (cặp)',N'Đèn',N'Cặp',110000,180000,12,6,N'Kệ E2',3),
 ('PT0031',N'Cầu chì & rơ le (bộ)',N'Điện',N'Bộ',40000,75000,20,10,N'Kệ E3',0),
 ('PT0032',N'Gas lạnh R134a (lon 450g)',N'Điều hòa',N'Lon',85000,140000,24,10,N'Kệ B2',0),
 ('PT0033',N'Dầu lạnh PAG (lọ 100ml)',N'Điều hòa',N'Lọ',65000,110000,12,6,N'Kệ B2',0),
 ('PT0034',N'Lốp 195/65R15',N'Lốp',N'Chiếc',950000,1350000,8,4,N'Kệ F1',12),
 ('PT0035',N'Lốp 205/55R16',N'Lốp',N'Chiếc',1150000,1600000,3,4,N'Kệ F1',12),
 ('PT0036',N'Van lốp (bộ 4 cái)',N'Lốp',N'Bộ',25000,50000,24,10,N'Kệ F2',0),
 ('PT0037',N'Chì cân bằng bánh xe (hộp)',N'Lốp',N'Hộp',90000,150000,9,4,N'Kệ F2',0),
 ('PT0038',N'Bộ ly hợp (côn)',N'Truyền động',N'Bộ',1900000,2800000,0,2,N'Kệ G1',12),
 ('PT0039',N'Cao su cổ láp',N'Truyền động',N'Cái',120000,200000,8,4,N'Kệ G1',6),
 ('PT0040',N'Dầu láp / vi sai (1L)',N'Dầu nhớt',N'Lít',130000,200000,10,4,N'Kệ A1',0),
 ('PT0041',N'Gương chiếu hậu bên phụ',N'Thân vỏ',N'Cái',420000,650000,3,2,N'Kệ H1',6),
 ('PT0042',N'Sơn dặm (lọ)',N'Thân vỏ',N'Lọ',90000,150000,14,6,N'Kệ H2',0),
 ('PT0043',N'Bả matit (hộp)',N'Thân vỏ',N'Hộp',70000,120000,10,5,N'Kệ H2',0),
 ('PT0044',N'Cảm biến ABS bánh trước',N'Điện',N'Cái',390000,590000,6,3,N'Kệ E3',12),
 ('PT0045',N'Dung dịch vệ sinh kim phun',N'Hóa chất',N'Chai',110000,180000,15,6,N'Kệ A4',0);
GO

-- 5. NHÀ CUNG CẤP
INSERT INTO NhaCungCap(maNCC,tenNCC,soDienThoai,diaChi) VALUES 
 ('NCC001',N'Công ty Phụ tùng Hòa Phát','0283000111',N'Q.5, TP.HCM'),
 ('NCC002',N'Nhà phân phối Castrol Việt Nam','0283999222',N'Bình Thạnh, TP.HCM'),
 ('NCC003',N'Công ty Lốp & Mâm Đông Á','0283555333',N'Q.6, TP.HCM'),
 ('NCC004',N'Điện lạnh ô tô Phương Nam','0283777444',N'Q.Tân Phú, TP.HCM'),
 ('NCC005',N'Ắc quy & Điện ô tô Tín Phát','0283666555',N'Q.11, TP.HCM'),
 ('NCC006',N'Phanh & Treo Minh Khang','0283888666',N'Q.Bình Tân, TP.HCM'),
 ('NCC007',N'Thân vỏ & Sơn Bắc Nam','0283444777',N'Q.12, TP.HCM');
GO

-- 6. KHÁCH HÀNG & PHƯƠNG TIỆN
INSERT INTO KhachHang(maKH,hoTen,soDienThoai,diaChi) VALUES 
 ('KH-2610-001',N'Võ Văn Em','0912345678',N'Q.10, TP.HCM'),
 ('KH-2610-002',N'Nguyễn Thị Mai','0908765432',N'Q.Phú Nhuận, TP.HCM'),
 ('KH-2610-003',N'Trần Quốc Bảo','0987112233',N'TP.Thủ Đức, TP.HCM'),
 ('KH-2610-004',N'Lê Hoàng Phúc','0903456789',N'Q.1, TP.HCM'),
 ('KH-2610-005',N'Phạm Ngọc Anh','0934567890',N'Q.3, TP.HCM'),
 ('KH-2610-006',N'Đỗ Minh Tuấn','0945678901',N'Q.Bình Thạnh, TP.HCM'),
 ('KH-2610-007',N'Huỳnh Thị Kim Ngân','0356789012',N'Q.7, TP.HCM'),
 ('KH-2610-008',N'Bùi Văn Long','0377890123',N'Q.Gò Vấp, TP.HCM'),
 ('KH-2610-009',N'Ngô Thanh Hà','0388901234',N'TP.Thủ Đức, TP.HCM'),
 ('KH-2610-010',N'Dương Quốc Khánh','0399012345',N'Q.Tân Bình, TP.HCM'),
 ('KH-2610-011',N'Trương Mỹ Linh','0702345678',N'Q.5, TP.HCM'),
 ('KH-2610-012',N'Lâm Gia Huy','0713456789',N'Q.12, TP.HCM'),
 ('KH-2610-013',N'Mai Thị Thu Thảo','0724567890',N'Q.6, TP.HCM'),
 ('KH-2610-014',N'Cao Đức Thắng','0765678901',N'Q.Bình Tân, TP.HCM');
GO

INSERT INTO Xe(bienSo,maKH,hangXe,model,namSanXuat,mauXe,soKmHienTai) VALUES 
 ('51A-123.45','KH-2610-001',N'Toyota',N'Vios',2020,N'Trắng',45000),
 ('59C-678.90','KH-2610-002',N'Honda',N'City',2021,N'Đen',28000),
 ('51H-999.88','KH-2610-003',N'Mazda',N'CX-5',2022,N'Đỏ',62000),
 ('30A-111.22','KH-2610-004',N'Toyota',N'Camry',2019,N'Đen',41350),
 ('51F-246.80','KH-2610-004',N'Honda',N'Civic',2018,N'Xám',31200),
 ('29A-555.66','KH-2610-005',N'Honda',N'CR-V',2020,N'Trắng',52980),
 ('51G-222.33','KH-2610-006',N'Hyundai',N'Accent',2019,N'Bạc',62500),
 ('51K-345.67','KH-2610-007',N'Kia',N'Seltos',2022,N'Xanh',23400),
 ('51C-909.10','KH-2610-007',N'Hyundai',N'i10',2021,N'Trắng',12500),
 ('60A-789.01','KH-2610-008',N'Ford',N'Ranger',2018,N'Xám',98500),
 ('51D-135.79','KH-2610-009',N'Mitsubishi',N'Xpander',2021,N'Trắng',41980),
 ('51H-468.02','KH-2610-010',N'Toyota',N'Fortuner',2020,N'Đen',77150),
 ('51A-864.20','KH-2610-011',N'Hyundai',N'Santa Fe',2021,N'Đỏ',20350),
 ('51L-975.31','KH-2610-012',N'Suzuki',N'Ertiga',2020,N'Bạc',35320),
 ('51M-112.34','KH-2610-013',N'Kia',N'Morning',2017,N'Trắng',29850),
 ('51B-777.88','KH-2610-013',N'Kia',N'Carnival',2023,N'Đen',8300),
 ('50A-221.45','KH-2610-014',N'Toyota',N'Innova',2019,N'Nâu',63150),
 ('72A-333.21','KH-2610-014',N'Toyota',N'Vios',2017,N'Bạc',91200);
GO

-- 7. DỮ LIỆU MẪU: PHIẾU TIẾP NHẬN - SỬA CHỮA (ĐỦ 4 TRẠNG THÁI)
-- Tạm vô hiệu hóa trigger kiểm tra trạng thái khóa khi nạp dữ liệu mẫu hoàn tất ban đầu
ALTER TABLE ChiTietDichVu DISABLE TRIGGER trg_CTDV_KiemTra;
ALTER TABLE ChiTietLinhKien DISABLE TRIGGER trg_CTLK_KiemTra;
GO

-- Phiếu 1: HOAN_TAT (Đã sửa xong và nghiệm thu ngày 08/11/2026)
INSERT INTO PhieuTiepNhanSuaChua (
    maPhieu, bienSo, maNVTiepNhan, maNVKyThuat, ngayGioTiepNhan,
    yeuCauBanDau, tinhTrangXe, soKmTiepNhan, mucNhienLieu,
    thoiGianHenTra, thoiGianBatDau, thoiGianHoanThanh, ghiChuKyThuat, trangThai
) VALUES (
    'PSC-20261108-001', '51A-123.45', 'NV26002', 'NV26003', '2026-11-08 08:30:00',
    N'Xe đến kỳ bảo dưỡng, thay dầu nhớt và kiểm tra má phanh trước.',
    N'Xe trầy nhẹ cản sau bên phụ; máy êm, phanh có tiếng kêu nhẹ.',
    44800, 0.50,
    '2026-11-08 11:30:00', '2026-11-08 09:00:00', '2026-11-08 11:00:00',
    N'Đã thay 3L dầu nhớt 5W-30 và 1 lọc dầu; đã thay má phanh trước. Chạy thử xe đạt chuẩn.',
    'HOAN_TAT'
);

INSERT INTO ChiTietDichVu(maPhieu, maDichVu, soLuong, donGiaThucHien, ghiChu) VALUES
 ('PSC-20261108-001', 'DV0001', 1, 150000, N'Thay dầu máy'),
 ('PSC-20261108-001', 'DV0002', 1, 250000, N'Công thay má phanh trước');

INSERT INTO ChiTietLinhKien(maPhieu, maPhuTung, soLuong, donGiaXuat, ghiChu) VALUES
 ('PSC-20261108-001', 'PT0001', 3, 180000, N'Dầu nhớt 5W-30'),
 ('PSC-20261108-001', 'PT0002', 1, 100000, N'Lọc dầu động cơ');

-- Phiếu 2: HOAN_TAT (Đã hoàn tất kỹ thuật, chờ tiếp nhận viên lập hóa đơn)
INSERT INTO PhieuTiepNhanSuaChua (
    maPhieu, bienSo, maNVTiepNhan, maNVKyThuat, ngayGioTiepNhan,
    yeuCauBanDau, tinhTrangXe, soKmTiepNhan, mucNhienLieu,
    thoiGianHenTra, thoiGianBatDau, thoiGianHoanThanh, ghiChuKyThuat, trangThai
) VALUES (
    'PSC-20261110-001', '59C-678.90', 'NV26002', 'NV26003', '2026-11-10 09:00:00',
    N'Bảo dưỡng định kỳ 10.000 km, xe tăng tốc hơi rung.',
    N'Hiện trạng nguyên vẹn, nội thất sạch sẽ.',
    28000, 0.75,
    '2026-11-10 16:00:00', '2026-11-10 09:30:00', '2026-11-10 16:00:00',
    N'Đã hoàn tất bảo dưỡng định kỳ 10.000 km, kiểm tra bugi và vệ sinh bướm ga.',
    'HOAN_TAT'
);

INSERT INTO ChiTietDichVu(maPhieu, maDichVu, soLuong, donGiaThucHien, ghiChu) VALUES
 ('PSC-20261110-001', 'DV0003', 1, 400000, N'Bảo dưỡng định kỳ 10.000 km');

-- Phiếu 3: CHO_LINH_KIEN (Tạm dừng chờ nhập thêm linh kiện)
INSERT INTO PhieuTiepNhanSuaChua (
    maPhieu, bienSo, maNVTiepNhan, maNVKyThuat, ngayGioTiepNhan,
    yeuCauBanDau, tinhTrangXe, soKmTiepNhan, mucNhienLieu,
    thoiGianHenTra, thoiGianBatDau, thoiGianHoanThanh, ghiChuKyThuat, trangThai
) VALUES (
    'PSC-20261110-002', '51H-999.88', 'NV26002', 'NV26003', '2026-11-10 10:15:00',
    N'Đèn Check Engine sáng, hao xăng, máy giật khi tăng ga.',
    N'Thân vỏ đẹp; lốp mòn đều.',
    62000, 0.25,
    '2026-11-11 15:00:00', '2026-11-10 10:45:00', NULL,
    N'Cần thay 4 Bugi Iridium chuyên dụng cho CX-5. Đang chờ xuất kho bổ sung.',
    'CHO_LINH_KIEN'
);

INSERT INTO ChiTietDichVu(maPhieu, maDichVu, soLuong, donGiaThucHien, ghiChu) VALUES
 ('PSC-20261110-002', 'DV0004', 1, 200000, N'Vệ sinh kim phun');

-- Phiếu 4: CHO_SUA (Vừa tiếp nhận, chờ KTV chính nhận xe)
INSERT INTO PhieuTiepNhanSuaChua (
    maPhieu, bienSo, maNVTiepNhan, maNVKyThuat, ngayGioTiepNhan,
    yeuCauBanDau, tinhTrangXe, soKmTiepNhan, mucNhienLieu,
    thoiGianHenTra, thoiGianBatDau, thoiGianHoanThanh, ghiChuKyThuat, trangThai
) VALUES (
    'PSC-20261110-003', '51A-123.45', 'NV26002', 'NV26003', '2026-11-10 14:00:00',
    N'Vệ sinh kim phun và cân bằng động bánh xe sau chuyến đi dài.',
    N'Gầm xe dính bùn đất; kính chắn gió có vết ố nhỏ.',
    45000, 0.50,
    '2026-11-10 17:30:00', NULL, NULL,
    NULL,
    'CHO_SUA'
);

INSERT INTO ChiTietDichVu(maPhieu, maDichVu, maNVKyThuat, soLuong, donGiaThucHien, trangThai, ghiChu) VALUES
 ('PSC-20261110-003', 'DV0004', 'NV26006', 1, 200000, 'CHO_SUA', N'Vệ sinh kim phun (Chuyên Động cơ)'),
 ('PSC-20261110-003', 'DV0005', 'NV26003', 1, 300000, 'CHO_SUA', N'Cân bằng động 4 bánh (Chuyên Bảo dưỡng & Phanh)');
GO

-- 8. KHUYẾN MÃI, HÓA ĐƠN & THANH TOÁN
INSERT INTO KhuyenMai (maKM, maNV, tenChuongTrinh, mucGiamPhanTram, ngayBatDau, ngayKetThuc, ghiChu) VALUES
 ('KM001', 'NV26002', N'Ưu đãi bảo dưỡng định kỳ', 10.0, '2026-10-01', '2026-12-31', N'Giảm 10% toàn bộ dịch vụ và linh kiện'),
 ('KM002', 'NV26002', N'Khuyến mãi thay nhớt & lọc dầu', 15.0, '2026-10-15', '2026-11-30', N'Giảm 15% cho phụ tùng nhớt và lọc'),
 ('KM003', 'NV26002', N'Tri ân khách hàng thân thiết', 5.0, '2026-09-01', '2026-12-31', N'Giảm 5% trên tổng hóa đơn thanh toán');
GO

INSERT INTO HoaDon (
    maHoaDon, maPhieu, maNV, maKM, ngayLap,
    tongTienDichVu, tongTienPhuTung, chiPhiKhac, giamGia, thueVAT,
    tongTienThanhToan, phuongThuc, maGiaoDich, trangThai
) VALUES (
    'HD20261108-0001', 'PSC-20261108-001', 'NV26002', NULL, '2026-11-08 11:15:00',
    400000, 640000, 0, 0, 10.00,
    1144000, N'Chuyển khoản', 'VCB98234182', N'Đã thanh toán'
);

INSERT INTO ChiTietHoaDon(maChiTietHD, maHoaDon, loaiChiTiet, maDichVu, maPhuTung, tenChiTiet, soLuong, donGia, giamGia) VALUES
 ('CTHD00001', 'HD20261108-0001', 'DichVu', 'DV0001', NULL, N'Thay dầu động cơ', 1, 150000, 0),
 ('CTHD00002', 'HD20261108-0001', 'DichVu', 'DV0002', NULL, N'Thay má phanh trước', 1, 250000, 0),
 ('CTHD00003', 'HD20261108-0001', 'PhuTung', NULL, 'PT0001', N'Dầu nhớt 5W-30 (1L)', 3, 180000, 0),
 ('CTHD00004', 'HD20261108-0001', 'PhuTung', NULL, 'PT0002', N'Lọc dầu động cơ', 1, 100000, 0);

INSERT INTO GiaoDichThanhToan(maGiaoDich, maHoaDon, maNV, ngayThanhToan, soTien, phuongThuc, trangThai) VALUES
 ('GD-20261108-001', 'HD20261108-0001', 'NV26002', '2026-11-08 11:20:00', 1144000, N'Chuyển khoản', N'Đã thanh toán');
GO

-- Kích hoạt lại các trigger kiểm tra
ALTER TABLE ChiTietDichVu ENABLE TRIGGER trg_CTDV_KiemTra;
ALTER TABLE ChiTietLinhKien ENABLE TRIGGER trg_CTLK_KiemTra;
GO

PRINT N'-> Đã nạp thành công toàn bộ dữ liệu mẫu vào GaraTechDB!';
GO
