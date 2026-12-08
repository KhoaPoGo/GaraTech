-- =====================================================================
-- GaraTech - Bo sung du lieu mau cho Dashboard (01-08/12/2026)
-- Chay SAU 01_TaoBang.sql va 02_ThemDuLieu.sql
-- Khong DROP database. Co the chay lai: cac ma phieu/hoa don da ton tai se duoc bo qua.
-- Cac phieu hoan tat duoc tao o trang thai DANG_SUA, nap chi tiet,
-- sau do chuyen sang HOAN_TAT de tuan thu trigger khoa chi tiet.
-- =====================================================================

USE GaraTechDB;
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;
GO

BEGIN TRY
    BEGIN TRANSACTION;

    ------------------------------------------------------------------
    -- 1. PHIEU TIEP NHAN - SUA CHUA VA CHI TIET
    -- 7 phieu hoan tat, 1 cho linh kien, 1 dang sua, 1 cho xu ly.
    ------------------------------------------------------------------

    -- 01/12: Bao duong Camry, da hoan tat
    IF NOT EXISTS (SELECT 1 FROM PhieuTiepNhanSuaChua WHERE maPhieu = 'PSC-20261201-001')
    BEGIN
        INSERT INTO PhieuTiepNhanSuaChua (
            maPhieu, bienSo, maNVTiepNhan, maNVKyThuat, ngayGioTiepNhan,
            yeuCauBanDau, tinhTrangXe, soKmTiepNhan, mucNhienLieu,
            thoiGianHenTra, thoiGianBatDau, thoiGianHoanThanh, ghiChuKyThuat, trangThai
        ) VALUES (
            'PSC-20261201-001', '30A-111.22', 'NV26002', 'NV26010', '2026-12-01 08:00:00',
            N'Bảo dưỡng định kỳ, thay dầu và kiểm tra lọc dầu.',
            N'Động cơ hoạt động ổn định, thân xe có vài vết xước nhỏ.',
            42000, 0.60, '2026-12-01 12:00:00', '2026-12-01 08:30:00', NULL,
            N'Đã thay dầu động cơ, lọc dầu và hoàn tất bảo dưỡng.', 'DANG_SUA'
        );

        INSERT INTO ChiTietDichVu(maPhieu, maDichVu, soLuong, donGiaThucHien, ghiChu) VALUES
            ('PSC-20261201-001', 'DV0003', 1, 400000, N'Bảo dưỡng định kỳ'),
            ('PSC-20261201-001', 'DV0001', 1, 150000, N'Thay dầu động cơ');

        INSERT INTO ChiTietLinhKien(maPhieu, maPhuTung, soLuong, donGiaXuat, ghiChu) VALUES
            ('PSC-20261201-001', 'PT0001', 3, 180000, N'Dầu nhớt 5W-30'),
            ('PSC-20261201-001', 'PT0002', 1, 100000, N'Lọc dầu động cơ');

        UPDATE PhieuTiepNhanSuaChua
        SET trangThai = 'HOAN_TAT',
            thoiGianHoanThanh = '2026-12-01 11:30:00'
        WHERE maPhieu = 'PSC-20261201-001';
    END;

    -- 02/12: Kiem tra he thong dien, da hoan tat
    IF NOT EXISTS (SELECT 1 FROM PhieuTiepNhanSuaChua WHERE maPhieu = 'PSC-20261202-001')
    BEGIN
        INSERT INTO PhieuTiepNhanSuaChua (
            maPhieu, bienSo, maNVTiepNhan, maNVKyThuat, ngayGioTiepNhan,
            yeuCauBanDau, tinhTrangXe, soKmTiepNhan, mucNhienLieu,
            thoiGianHenTra, thoiGianBatDau, thoiGianHoanThanh, ghiChuKyThuat, trangThai
        ) VALUES (
            'PSC-20261202-001', '51F-246.80', 'NV26011', 'NV26005', '2026-12-02 08:20:00',
            N'Xe khó khởi động, cần kiểm tra hệ thống điện và ắc quy.',
            N'Đèn báo ắc quy sáng, bình điện đã sử dụng lâu ngày.',
            31800, 0.45, '2026-12-02 11:00:00', '2026-12-02 08:45:00', NULL,
            N'Đã kiểm tra hệ thống sạc và thay ắc quy mới.', 'DANG_SUA'
        );

        INSERT INTO ChiTietDichVu(maPhieu, maDichVu, soLuong, donGiaThucHien, ghiChu) VALUES
            ('PSC-20261202-001', 'DV0023', 1, 150000, N'Kiểm tra hệ thống điện'),
            ('PSC-20261202-001', 'DV0024', 1, 100000, N'Thay ắc quy');

        INSERT INTO ChiTietLinhKien(maPhieu, maPhuTung, soLuong, donGiaXuat, ghiChu) VALUES
            ('PSC-20261202-001', 'PT0026', 1, 1450000, N'Ắc quy 12V 45Ah');

        UPDATE PhieuTiepNhanSuaChua
        SET trangThai = 'HOAN_TAT',
            thoiGianHoanThanh = '2026-12-02 10:45:00'
        WHERE maPhieu = 'PSC-20261202-001';
    END;

    -- 03/12: Dang cho linh kien, chua lap hoa don
    IF NOT EXISTS (SELECT 1 FROM PhieuTiepNhanSuaChua WHERE maPhieu = 'PSC-20261203-001')
    BEGIN
        INSERT INTO PhieuTiepNhanSuaChua (
            maPhieu, bienSo, maNVTiepNhan, maNVKyThuat, ngayGioTiepNhan,
            yeuCauBanDau, tinhTrangXe, soKmTiepNhan, mucNhienLieu,
            thoiGianHenTra, thoiGianBatDau, thoiGianHoanThanh, ghiChuKyThuat, trangThai
        ) VALUES (
            'PSC-20261203-001', '29A-555.66', 'NV26002', 'NV26006', '2026-12-03 09:10:00',
            N'Đèn Check Engine bật, xe rung khi tăng tốc.',
            N'Xe vận hành được nhưng động cơ rung nhẹ.',
            53100, 0.35, '2026-12-04 16:00:00', '2026-12-03 09:40:00', NULL,
            N'Đã chẩn đoán, cần bổ sung cảm biến oxy PT0018 trước khi hoàn tất.', 'CHO_LINH_KIEN'
        );

        INSERT INTO ChiTietDichVu(maPhieu, maDichVu, soLuong, donGiaThucHien, ghiChu) VALUES
            ('PSC-20261203-001', 'DV0013', 1, 150000, N'Chẩn đoán lỗi động cơ'),
            ('PSC-20261203-001', 'DV0009', 4, 180000, N'Dự kiến thay 4 bugi');
    END;

    -- 04/12: Thay bo phanh, da hoan tat
    IF NOT EXISTS (SELECT 1 FROM PhieuTiepNhanSuaChua WHERE maPhieu = 'PSC-20261204-001')
    BEGIN
        INSERT INTO PhieuTiepNhanSuaChua (
            maPhieu, bienSo, maNVTiepNhan, maNVKyThuat, ngayGioTiepNhan,
            yeuCauBanDau, tinhTrangXe, soKmTiepNhan, mucNhienLieu,
            thoiGianHenTra, thoiGianBatDau, thoiGianHoanThanh, ghiChuKyThuat, trangThai
        ) VALUES (
            'PSC-20261204-001', '51G-222.33', 'NV26011', 'NV26003', '2026-12-04 08:15:00',
            N'Phanh trước và sau phát tiếng kêu, cần kiểm tra má phanh.',
            N'Má phanh mòn, đĩa phanh chưa có dấu hiệu hư hỏng nghiêm trọng.',
            62900, 0.55, '2026-12-04 13:00:00', '2026-12-04 08:40:00', NULL,
            N'Đã thay má phanh trước và sau, chạy thử đạt yêu cầu.', 'DANG_SUA'
        );

        INSERT INTO ChiTietDichVu(maPhieu, maDichVu, soLuong, donGiaThucHien, ghiChu) VALUES
            ('PSC-20261204-001', 'DV0002', 1, 250000, N'Thay má phanh trước'),
            ('PSC-20261204-001', 'DV0017', 1, 220000, N'Thay má phanh sau');

        INSERT INTO ChiTietLinhKien(maPhieu, maPhuTung, soLuong, donGiaXuat, ghiChu) VALUES
            ('PSC-20261204-001', 'PT0003', 1, 650000, N'Má phanh trước'),
            ('PSC-20261204-001', 'PT0019', 1, 480000, N'Má phanh sau');

        UPDATE PhieuTiepNhanSuaChua
        SET trangThai = 'HOAN_TAT',
            thoiGianHoanThanh = '2026-12-04 12:20:00'
        WHERE maPhieu = 'PSC-20261204-001';
    END;

    -- 05/12: Dang sua he thong dieu hoa, chua hoan tat
    IF NOT EXISTS (SELECT 1 FROM PhieuTiepNhanSuaChua WHERE maPhieu = 'PSC-20261205-001')
    BEGIN
        INSERT INTO PhieuTiepNhanSuaChua (
            maPhieu, bienSo, maNVTiepNhan, maNVKyThuat, ngayGioTiepNhan,
            yeuCauBanDau, tinhTrangXe, soKmTiepNhan, mucNhienLieu,
            thoiGianHenTra, thoiGianBatDau, thoiGianHoanThanh, ghiChuKyThuat, trangThai
        ) VALUES (
            'PSC-20261205-001', '51K-345.67', 'NV26002', 'NV26007', '2026-12-05 09:00:00',
            N'Điều hòa làm mát yếu, có mùi khó chịu.',
            N'Quạt gió hoạt động, khả năng làm lạnh giảm.',
            23800, 0.70, '2026-12-05 16:30:00', '2026-12-05 09:30:00', NULL,
            N'Đang vệ sinh dàn lạnh và kiểm tra lượng gas.', 'DANG_SUA'
        );

        INSERT INTO ChiTietDichVu(maPhieu, maDichVu, soLuong, donGiaThucHien, ghiChu) VALUES
            ('PSC-20261205-001', 'DV0026', 1, 250000, N'Nạp gas điều hòa'),
            ('PSC-20261205-001', 'DV0027', 1, 400000, N'Vệ sinh dàn lạnh');

        INSERT INTO ChiTietLinhKien(maPhieu, maPhuTung, soLuong, donGiaXuat, ghiChu) VALUES
            ('PSC-20261205-001', 'PT0032', 2, 140000, N'Gas lạnh R134a'),
            ('PSC-20261205-001', 'PT0033', 1, 110000, N'Dầu lạnh PAG');
    END;

    -- 06/12: Sua he thong gam va lai, da hoan tat
    IF NOT EXISTS (SELECT 1 FROM PhieuTiepNhanSuaChua WHERE maPhieu = 'PSC-20261206-001')
    BEGIN
        INSERT INTO PhieuTiepNhanSuaChua (
            maPhieu, bienSo, maNVTiepNhan, maNVKyThuat, ngayGioTiepNhan,
            yeuCauBanDau, tinhTrangXe, soKmTiepNhan, mucNhienLieu,
            thoiGianHenTra, thoiGianBatDau, thoiGianHoanThanh, ghiChuKyThuat, trangThai
        ) VALUES (
            'PSC-20261206-001', '60A-789.01', 'NV26011', 'NV26006', '2026-12-06 07:45:00',
            N'Xe bị xóc và lệch lái, cần kiểm tra hệ thống treo.',
            N'Giảm xóc trước yếu, rotuyn lái có độ rơ.',
            98900, 0.40, '2026-12-06 17:00:00', '2026-12-06 08:10:00', NULL,
            N'Đã thay giảm xóc, rotuyn và cân chỉnh độ chụm bánh xe.', 'DANG_SUA'
        );

        INSERT INTO ChiTietDichVu(maPhieu, maDichVu, soLuong, donGiaThucHien, ghiChu) VALUES
            ('PSC-20261206-001', 'DV0020', 1, 600000, N'Thay giảm xóc trước'),
            ('PSC-20261206-001', 'DV0021', 1, 280000, N'Thay rotuyn lái'),
            ('PSC-20261206-001', 'DV0022', 1, 350000, N'Cân chỉnh độ chụm bánh xe');

        INSERT INTO ChiTietLinhKien(maPhieu, maPhuTung, soLuong, donGiaXuat, ghiChu) VALUES
            ('PSC-20261206-001', 'PT0022', 2, 950000, N'Giảm xóc trước, 2 chiếc'),
            ('PSC-20261206-001', 'PT0023', 2, 290000, N'Rotuyn lái ngoài, 2 chiếc'),
            ('PSC-20261206-001', 'PT0024', 4, 110000, N'Cao su cân bằng');

        UPDATE PhieuTiepNhanSuaChua
        SET trangThai = 'HOAN_TAT',
            thoiGianHoanThanh = '2026-12-06 16:15:00'
        WHERE maPhieu = 'PSC-20261206-001';
    END;

    -- 07/12: Moi tiep nhan, dang cho phan cong KTV
    IF NOT EXISTS (SELECT 1 FROM PhieuTiepNhanSuaChua WHERE maPhieu = 'PSC-20261207-001')
    BEGIN
        INSERT INTO PhieuTiepNhanSuaChua (
            maPhieu, bienSo, maNVTiepNhan, maNVKyThuat, ngayGioTiepNhan,
            yeuCauBanDau, tinhTrangXe, soKmTiepNhan, mucNhienLieu,
            thoiGianHenTra, thoiGianBatDau, thoiGianHoanThanh, ghiChuKyThuat, trangThai
        ) VALUES (
            'PSC-20261207-001', '51D-135.79', 'NV26011', NULL, '2026-12-07 10:20:00',
            N'Xe cần kiểm tra tổng quát trước chuyến đi xa.',
            N'Chưa ghi nhận hư hỏng rõ rệt, cần KTV kiểm tra.',
            42300, 0.50, '2026-12-08 16:00:00', NULL, NULL,
            N'Đang chờ quản lý phân công kỹ thuật viên.', 'CHO_SUA'
        );
    END;

    -- 08/12: Bao duong Fortuner, da hoan tat
    IF NOT EXISTS (SELECT 1 FROM PhieuTiepNhanSuaChua WHERE maPhieu = 'PSC-20261208-001')
    BEGIN
        INSERT INTO PhieuTiepNhanSuaChua (
            maPhieu, bienSo, maNVTiepNhan, maNVKyThuat, ngayGioTiepNhan,
            yeuCauBanDau, tinhTrangXe, soKmTiepNhan, mucNhienLieu,
            thoiGianHenTra, thoiGianBatDau, thoiGianHoanThanh, ghiChuKyThuat, trangThai
        ) VALUES (
            'PSC-20261208-001', '51H-468.02', 'NV26002', 'NV26006', '2026-12-08 07:50:00',
            N'Bảo dưỡng lớn, thay lọc và kiểm tra động cơ.',
            N'Lọc gió bẩn, lọc nhiên liệu đến hạn thay.',
            77500, 0.65, '2026-12-08 14:00:00', '2026-12-08 08:20:00', NULL,
            N'Đã thay lọc, chẩn đoán động cơ và chạy thử.', 'DANG_SUA'
        );

        INSERT INTO ChiTietDichVu(maPhieu, maDichVu, soLuong, donGiaThucHien, ghiChu) VALUES
            ('PSC-20261208-001', 'DV0008', 1, 950000, N'Bảo dưỡng định kỳ 40.000 km'),
            ('PSC-20261208-001', 'DV0013', 1, 150000, N'Chẩn đoán lỗi động cơ');

        INSERT INTO ChiTietLinhKien(maPhieu, maPhuTung, soLuong, donGiaXuat, ghiChu) VALUES
            ('PSC-20261208-001', 'PT0011', 1, 130000, N'Lọc gió động cơ'),
            ('PSC-20261208-001', 'PT0012', 1, 190000, N'Lọc nhiên liệu');

        UPDATE PhieuTiepNhanSuaChua
        SET trangThai = 'HOAN_TAT',
            thoiGianHoanThanh = '2026-12-08 13:20:00'
        WHERE maPhieu = 'PSC-20261208-001';
    END;

    -- 08/12: Xu ly than vo va son, da hoan tat
    IF NOT EXISTS (SELECT 1 FROM PhieuTiepNhanSuaChua WHERE maPhieu = 'PSC-20261208-002')
    BEGIN
        INSERT INTO PhieuTiepNhanSuaChua (
            maPhieu, bienSo, maNVTiepNhan, maNVKyThuat, ngayGioTiepNhan,
            yeuCauBanDau, tinhTrangXe, soKmTiepNhan, mucNhienLieu,
            thoiGianHenTra, thoiGianBatDau, thoiGianHoanThanh, ghiChuKyThuat, trangThai
        ) VALUES (
            'PSC-20261208-002', '51A-864.20', 'NV26002', 'NV26008', '2026-12-08 08:30:00',
            N'Xử lý vết trầy ở cửa xe và đánh bóng sơn.',
            N'Cửa bên trái có vết trầy, lớp sơn xung quanh còn tốt.',
            20700, 0.55, '2026-12-08 17:00:00', '2026-12-08 09:00:00', NULL,
            N'Đã xử lý vết trầy, dặm sơn và đánh bóng bề mặt.', 'DANG_SUA'
        );

        INSERT INTO ChiTietDichVu(maPhieu, maDichVu, soLuong, donGiaThucHien, ghiChu) VALUES
            ('PSC-20261208-002', 'DV0031', 1, 1800000, N'Phủ ceramic và đánh bóng'),
            ('PSC-20261208-002', 'DV0032', 1, 500000, N'Xử lý trầy xước và dặm sơn');

        INSERT INTO ChiTietLinhKien(maPhieu, maPhuTung, soLuong, donGiaXuat, ghiChu) VALUES
            ('PSC-20261208-002', 'PT0042', 2, 150000, N'Sơn dặm'),
            ('PSC-20261208-002', 'PT0043', 1, 120000, N'Bả matit');

        UPDATE PhieuTiepNhanSuaChua
        SET trangThai = 'HOAN_TAT',
            thoiGianHoanThanh = '2026-12-08 16:20:00'
        WHERE maPhieu = 'PSC-20261208-002';
    END;

    -- 08/12: Bao duong Ertiga, hoan tat nhung chua thu tien
    IF NOT EXISTS (SELECT 1 FROM PhieuTiepNhanSuaChua WHERE maPhieu = 'PSC-20261208-003')
    BEGIN
        INSERT INTO PhieuTiepNhanSuaChua (
            maPhieu, bienSo, maNVTiepNhan, maNVKyThuat, ngayGioTiepNhan,
            yeuCauBanDau, tinhTrangXe, soKmTiepNhan, mucNhienLieu,
            thoiGianHenTra, thoiGianBatDau, thoiGianHoanThanh, ghiChuKyThuat, trangThai
        ) VALUES (
            'PSC-20261208-003', '51L-975.31', 'NV26011', 'NV26010', '2026-12-08 09:15:00',
            N'Bảo dưỡng định kỳ 5.000 km, thay dầu và kiểm tra lọc.',
            N'Xe hoạt động bình thường, đến hạn bảo dưỡng.',
            35600, 0.50, '2026-12-08 12:30:00', '2026-12-08 09:40:00', NULL,
            N'Đã thay dầu và lọc dầu, chờ khách hàng thanh toán.', 'DANG_SUA'
        );

        INSERT INTO ChiTietDichVu(maPhieu, maDichVu, soLuong, donGiaThucHien, ghiChu) VALUES
            ('PSC-20261208-003', 'DV0006', 1, 250000, N'Bảo dưỡng định kỳ 5.000 km');

        INSERT INTO ChiTietLinhKien(maPhieu, maPhuTung, soLuong, donGiaXuat, ghiChu) VALUES
            ('PSC-20261208-003', 'PT0006', 1, 210000, N'Dầu nhớt 0W-20'),
            ('PSC-20261208-003', 'PT0002', 1, 100000, N'Lọc dầu động cơ');

        UPDATE PhieuTiepNhanSuaChua
        SET trangThai = 'HOAN_TAT',
            thoiGianHoanThanh = '2026-12-08 12:00:00'
        WHERE maPhieu = 'PSC-20261208-003';
    END;

    ------------------------------------------------------------------
    -- 2. HOA DON, CHI TIET HOA DON VA GIAO DICH
    -- 4 hoa don da thanh toan, 3 hoa don chua thanh toan.
    ------------------------------------------------------------------

    -- Hoa don 01: da thanh toan - 1.309.000 d
    IF NOT EXISTS (SELECT 1 FROM HoaDon WHERE maHoaDon = 'HD20261201-0001')
    BEGIN
        INSERT INTO HoaDon (
            maHoaDon, maPhieu, maNV, maKM, ngayLap,
            tongTienDichVu, tongTienPhuTung, chiPhiKhac, giamGia, thueVAT,
            tongTienThanhToan, phuongThuc, maGiaoDich, trangThai
        ) VALUES (
            'HD20261201-0001', 'PSC-20261201-001', 'NV26002', NULL, '2026-12-01 11:35:00',
            550000, 640000, 0, 0, 10.00, 1309000,
            N'Chuyển khoản', 'VCB61201001', N'Đã thanh toán'
        );

        INSERT INTO ChiTietHoaDon(maChiTietHD, maHoaDon, loaiChiTiet, maDichVu, maPhuTung, tenChiTiet, soLuong, donGia, giamGia) VALUES
            ('CTHD00101', 'HD20261201-0001', 'DichVu', 'DV0003', NULL, N'Bảo dưỡng định kỳ 10.000 km', 1, 400000, 0),
            ('CTHD00102', 'HD20261201-0001', 'DichVu', 'DV0001', NULL, N'Thay dầu động cơ', 1, 150000, 0),
            ('CTHD00103', 'HD20261201-0001', 'PhuTung', NULL, 'PT0001', N'Dầu nhớt 5W-30 (1L)', 3, 180000, 0),
            ('CTHD00104', 'HD20261201-0001', 'PhuTung', NULL, 'PT0002', N'Lọc dầu động cơ', 1, 100000, 0);

        INSERT INTO GiaoDichThanhToan(maGiaoDich, maHoaDon, maNV, ngayThanhToan, soTien, phuongThuc, trangThai) VALUES
            ('GD-20261201-001', 'HD20261201-0001', 'NV26002', '2026-12-01 11:40:00', 1309000, N'Chuyển khoản', N'Đã thanh toán');
    END;

    -- Hoa don 02: chua thanh toan - 1.870.000 d
    IF NOT EXISTS (SELECT 1 FROM HoaDon WHERE maHoaDon = 'HD20261202-0001')
    BEGIN
        INSERT INTO HoaDon (
            maHoaDon, maPhieu, maNV, maKM, ngayLap,
            tongTienDichVu, tongTienPhuTung, chiPhiKhac, giamGia, thueVAT,
            tongTienThanhToan, phuongThuc, maGiaoDich, trangThai
        ) VALUES (
            'HD20261202-0001', 'PSC-20261202-001', 'NV26011', NULL, '2026-12-02 10:50:00',
            250000, 1450000, 0, 0, 10.00, 1870000,
            N'Chuyển khoản', NULL, N'Chưa thanh toán'
        );

        INSERT INTO ChiTietHoaDon(maChiTietHD, maHoaDon, loaiChiTiet, maDichVu, maPhuTung, tenChiTiet, soLuong, donGia, giamGia) VALUES
            ('CTHD00105', 'HD20261202-0001', 'DichVu', 'DV0023', NULL, N'Kiểm tra hệ thống điện', 1, 150000, 0),
            ('CTHD00106', 'HD20261202-0001', 'DichVu', 'DV0024', NULL, N'Thay ắc quy', 1, 100000, 0),
            ('CTHD00107', 'HD20261202-0001', 'PhuTung', NULL, 'PT0026', N'Ắc quy 12V 45Ah', 1, 1450000, 0);
    END;

    -- Hoa don 04: da thanh toan - 1.760.000 d
    IF NOT EXISTS (SELECT 1 FROM HoaDon WHERE maHoaDon = 'HD20261204-0001')
    BEGIN
        INSERT INTO HoaDon (
            maHoaDon, maPhieu, maNV, maKM, ngayLap,
            tongTienDichVu, tongTienPhuTung, chiPhiKhac, giamGia, thueVAT,
            tongTienThanhToan, phuongThuc, maGiaoDich, trangThai
        ) VALUES (
            'HD20261204-0001', 'PSC-20261204-001', 'NV26011', NULL, '2026-12-04 12:25:00',
            470000, 1130000, 0, 0, 10.00, 1760000,
            N'Tiền mặt', 'CASH61204001', N'Đã thanh toán'
        );

        INSERT INTO ChiTietHoaDon(maChiTietHD, maHoaDon, loaiChiTiet, maDichVu, maPhuTung, tenChiTiet, soLuong, donGia, giamGia) VALUES
            ('CTHD00108', 'HD20261204-0001', 'DichVu', 'DV0002', NULL, N'Thay má phanh trước', 1, 250000, 0),
            ('CTHD00109', 'HD20261204-0001', 'DichVu', 'DV0017', NULL, N'Thay má phanh sau', 1, 220000, 0),
            ('CTHD00110', 'HD20261204-0001', 'PhuTung', NULL, 'PT0003', N'Má phanh trước chính hãng', 1, 650000, 0),
            ('CTHD00111', 'HD20261204-0001', 'PhuTung', NULL, 'PT0019', N'Má phanh sau', 1, 480000, 0);

        INSERT INTO GiaoDichThanhToan(maGiaoDich, maHoaDon, maNV, ngayThanhToan, soTien, phuongThuc, trangThai) VALUES
            ('GD-20261204-001', 'HD20261204-0001', 'NV26011', '2026-12-04 12:30:00', 1760000, N'Tiền mặt', N'Đã thanh toán');
    END;

    -- Hoa don 06: da thanh toan - 4.565.000 d
    IF NOT EXISTS (SELECT 1 FROM HoaDon WHERE maHoaDon = 'HD20261206-0001')
    BEGIN
        INSERT INTO HoaDon (
            maHoaDon, maPhieu, maNV, maKM, ngayLap,
            tongTienDichVu, tongTienPhuTung, chiPhiKhac, giamGia, thueVAT,
            tongTienThanhToan, phuongThuc, maGiaoDich, trangThai
        ) VALUES (
            'HD20261206-0001', 'PSC-20261206-001', 'NV26011', NULL, '2026-12-06 16:20:00',
            1230000, 2920000, 0, 0, 10.00, 4565000,
            N'Chuyển khoản', 'VCB61206001', N'Đã thanh toán'
        );

        INSERT INTO ChiTietHoaDon(maChiTietHD, maHoaDon, loaiChiTiet, maDichVu, maPhuTung, tenChiTiet, soLuong, donGia, giamGia) VALUES
            ('CTHD00112', 'HD20261206-0001', 'DichVu', 'DV0020', NULL, N'Thay giảm xóc trước (cặp)', 1, 600000, 0),
            ('CTHD00113', 'HD20261206-0001', 'DichVu', 'DV0021', NULL, N'Thay rotuyn lái', 1, 280000, 0),
            ('CTHD00114', 'HD20261206-0001', 'DichVu', 'DV0022', NULL, N'Cân chỉnh độ chụm bánh xe', 1, 350000, 0),
            ('CTHD00115', 'HD20261206-0001', 'PhuTung', NULL, 'PT0022', N'Giảm xóc trước', 2, 950000, 0),
            ('CTHD00116', 'HD20261206-0001', 'PhuTung', NULL, 'PT0023', N'Rotuyn lái ngoài', 2, 290000, 0),
            ('CTHD00117', 'HD20261206-0001', 'PhuTung', NULL, 'PT0024', N'Cao su cân bằng', 4, 110000, 0);

        INSERT INTO GiaoDichThanhToan(maGiaoDich, maHoaDon, maNV, ngayThanhToan, soTien, phuongThuc, trangThai) VALUES
            ('GD-20261206-001', 'HD20261206-0001', 'NV26011', '2026-12-06 16:25:00', 4565000, N'Chuyển khoản', N'Đã thanh toán');
    END;

    -- Hoa don 08: da thanh toan - 1.562.000 d
    IF NOT EXISTS (SELECT 1 FROM HoaDon WHERE maHoaDon = 'HD20261208-0001')
    BEGIN
        INSERT INTO HoaDon (
            maHoaDon, maPhieu, maNV, maKM, ngayLap,
            tongTienDichVu, tongTienPhuTung, chiPhiKhac, giamGia, thueVAT,
            tongTienThanhToan, phuongThuc, maGiaoDich, trangThai
        ) VALUES (
            'HD20261208-0001', 'PSC-20261208-001', 'NV26002', NULL, '2026-12-08 13:25:00',
            1100000, 320000, 0, 0, 10.00, 1562000,
            N'Tiền mặt', 'CASH61208001', N'Đã thanh toán'
        );

        INSERT INTO ChiTietHoaDon(maChiTietHD, maHoaDon, loaiChiTiet, maDichVu, maPhuTung, tenChiTiet, soLuong, donGia, giamGia) VALUES
            ('CTHD00118', 'HD20261208-0001', 'DichVu', 'DV0008', NULL, N'Bảo dưỡng định kỳ 40.000 km', 1, 950000, 0),
            ('CTHD00119', 'HD20261208-0001', 'DichVu', 'DV0013', NULL, N'Chẩn đoán lỗi động cơ', 1, 150000, 0),
            ('CTHD00120', 'HD20261208-0001', 'PhuTung', NULL, 'PT0011', N'Lọc gió động cơ', 1, 130000, 0),
            ('CTHD00121', 'HD20261208-0001', 'PhuTung', NULL, 'PT0012', N'Lọc nhiên liệu', 1, 190000, 0);

        INSERT INTO GiaoDichThanhToan(maGiaoDich, maHoaDon, maNV, ngayThanhToan, soTien, phuongThuc, trangThai) VALUES
            ('GD-20261208-001', 'HD20261208-0001', 'NV26002', '2026-12-08 13:30:00', 1562000, N'Tiền mặt', N'Đã thanh toán');
    END;

    -- Hoa don 09: chua thanh toan - 2.992.000 d
    IF NOT EXISTS (SELECT 1 FROM HoaDon WHERE maHoaDon = 'HD20261208-0002')
    BEGIN
        INSERT INTO HoaDon (
            maHoaDon, maPhieu, maNV, maKM, ngayLap,
            tongTienDichVu, tongTienPhuTung, chiPhiKhac, giamGia, thueVAT,
            tongTienThanhToan, phuongThuc, maGiaoDich, trangThai
        ) VALUES (
            'HD20261208-0002', 'PSC-20261208-002', 'NV26002', NULL, '2026-12-08 16:25:00',
            2300000, 420000, 0, 0, 10.00, 2992000,
            N'Tiền mặt', NULL, N'Chưa thanh toán'
        );

        INSERT INTO ChiTietHoaDon(maChiTietHD, maHoaDon, loaiChiTiet, maDichVu, maPhuTung, tenChiTiet, soLuong, donGia, giamGia) VALUES
            ('CTHD00122', 'HD20261208-0002', 'DichVu', 'DV0031', NULL, N'Phủ ceramic và đánh bóng', 1, 1800000, 0),
            ('CTHD00123', 'HD20261208-0002', 'DichVu', 'DV0032', NULL, N'Xử lý trầy xước và dặm sơn', 1, 500000, 0),
            ('CTHD00124', 'HD20261208-0002', 'PhuTung', NULL, 'PT0042', N'Sơn dặm', 2, 150000, 0),
            ('CTHD00125', 'HD20261208-0002', 'PhuTung', NULL, 'PT0043', N'Bả matit', 1, 120000, 0);
    END;

    -- Hoa don 10: chua thanh toan - 616.000 d
    IF NOT EXISTS (SELECT 1 FROM HoaDon WHERE maHoaDon = 'HD20261208-0003')
    BEGIN
        INSERT INTO HoaDon (
            maHoaDon, maPhieu, maNV, maKM, ngayLap,
            tongTienDichVu, tongTienPhuTung, chiPhiKhac, giamGia, thueVAT,
            tongTienThanhToan, phuongThuc, maGiaoDich, trangThai
        ) VALUES (
            'HD20261208-0003', 'PSC-20261208-003', 'NV26011', NULL, '2026-12-08 12:05:00',
            250000, 310000, 0, 0, 10.00, 616000,
            N'Chuyển khoản', NULL, N'Chưa thanh toán'
        );

        INSERT INTO ChiTietHoaDon(maChiTietHD, maHoaDon, loaiChiTiet, maDichVu, maPhuTung, tenChiTiet, soLuong, donGia, giamGia) VALUES
            ('CTHD00126', 'HD20261208-0003', 'DichVu', 'DV0006', NULL, N'Bảo dưỡng định kỳ 5.000 km', 1, 250000, 0),
            ('CTHD00127', 'HD20261208-0003', 'PhuTung', NULL, 'PT0006', N'Dầu nhớt 0W-20 tổng hợp (1L)', 1, 210000, 0),
            ('CTHD00128', 'HD20261208-0003', 'PhuTung', NULL, 'PT0002', N'Lọc dầu động cơ', 1, 100000, 0);
    END;

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
GO

------------------------------------------------------------------
-- 3. KIEM TRA NHANH DU LIEU SAU KHI NAP
------------------------------------------------------------------
SELECT trangThai, COUNT(*) AS soLuongPhieu
FROM PhieuTiepNhanSuaChua
WHERE ngayGioTiepNhan >= '2026-12-01' AND ngayGioTiepNhan < '2026-12-09'
GROUP BY trangThai
ORDER BY trangThai;

SELECT trangThai, COUNT(*) AS soLuongHoaDon, SUM(tongTienThanhToan) AS tongGiaTriHoaDon
FROM HoaDon
WHERE ngayLap >= '2026-12-01' AND ngayLap < '2026-12-09'
GROUP BY trangThai
ORDER BY trangThai;

SELECT CONVERT(date, ngayThanhToan) AS ngay, SUM(soTien) AS doanhThuDaThu
FROM GiaoDichThanhToan
WHERE trangThai = N'Đã thanh toán'
  AND ngayThanhToan >= '2026-12-01' AND ngayThanhToan < '2026-12-09'
GROUP BY CONVERT(date, ngayThanhToan)
ORDER BY ngay;
GO
