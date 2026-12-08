package entity;

public class ChiTietHoaDon {
	private String maChiTietHD;
	private HoaDon hoaDon;
	private String loaiChiTiet; // "DichVu" hoặc "PhuTung"
	private DichVu dichVu;
	private PhuTung phuTung;
	private String tenChiTiet;
	private String donViTinh;
	private int soLuong;
	private double donGia;
	private double giamGia;
	private double thanhTien;

	public ChiTietHoaDon() {
		super();
	}

	public ChiTietHoaDon(String maChiTietHD) {
		super();
		this.maChiTietHD = maChiTietHD;
	}

	public ChiTietHoaDon(String maChiTietHD, String loaiChiTiet, String tenChiTiet, int soLuong, double donGia,
			double giamGia, double thanhTien) {
		super();
		this.maChiTietHD = maChiTietHD;
		this.loaiChiTiet = loaiChiTiet;
		this.tenChiTiet = tenChiTiet;
		this.soLuong = soLuong;
		this.donGia = donGia;
		this.giamGia = giamGia;
		this.thanhTien = thanhTien;
	}

	public String getMaChiTietHD() {
		return maChiTietHD;
	}

	public void setMaChiTietHD(String maChiTietHD) {
		this.maChiTietHD = maChiTietHD;
	}

	public HoaDon getHoaDon() {
		return hoaDon;
	}

	public void setHoaDon(HoaDon hoaDon) {
		this.hoaDon = hoaDon;
	}

	public String getMaHoaDon() {
		return hoaDon != null ? hoaDon.getMaHoaDon() : null;
	}

	public void setMaHoaDon(String maHoaDon) {
		if (maHoaDon == null || maHoaDon.trim().isEmpty()) {
			this.hoaDon = null;
		} else if (this.hoaDon == null) {
			this.hoaDon = new HoaDon(maHoaDon.trim());
		} else {
			this.hoaDon.setMaHoaDon(maHoaDon.trim());
		}
	}

	public String getLoaiChiTiet() {
		return loaiChiTiet;
	}

	public void setLoaiChiTiet(String loaiChiTiet) {
		this.loaiChiTiet = loaiChiTiet;
	}

	public DichVu getDichVu() {
		return dichVu;
	}

	public void setDichVu(DichVu dichVu) {
		this.dichVu = dichVu;
	}

	public String getMaDichVu() {
		return dichVu != null ? dichVu.getMaDichVu() : null;
	}

	public void setMaDichVu(String maDichVu) {
		if (maDichVu == null || maDichVu.trim().isEmpty()) {
			this.dichVu = null;
		} else if (this.dichVu == null) {
			this.dichVu = new DichVu(maDichVu.trim());
		} else {
			this.dichVu.setMaDichVu(maDichVu.trim());
		}
	}

	public PhuTung getPhuTung() {
		return phuTung;
	}

	public void setPhuTung(PhuTung phuTung) {
		this.phuTung = phuTung;
	}

	public String getMaPhuTung() {
		return phuTung != null ? phuTung.getMaPhuTung() : null;
	}

	public void setMaPhuTung(String maPhuTung) {
		if (maPhuTung == null || maPhuTung.trim().isEmpty()) {
			this.phuTung = null;
		} else if (this.phuTung == null) {
			PhuTung pt = new PhuTung();
			pt.setMaPhuTung(maPhuTung.trim());
			this.phuTung = pt;
		} else {
			this.phuTung.setMaPhuTung(maPhuTung.trim());
		}
	}

	public String getTenChiTiet() {
		return tenChiTiet;
	}

	public void setTenChiTiet(String tenChiTiet) {
		this.tenChiTiet = tenChiTiet;
	}

	public String getDonViTinh() {
		return donViTinh;
	}

	public void setDonViTinh(String donViTinh) {
		this.donViTinh = donViTinh;
	}

	public int getSoLuong() {
		return soLuong;
	}

	public void setSoLuong(int soLuong) {
		this.soLuong = soLuong;
	}

	public double getDonGia() {
		return donGia;
	}

	public void setDonGia(double donGia) {
		this.donGia = donGia;
	}

	public double getGiamGia() {
		return giamGia;
	}

	public void setGiamGia(double giamGia) {
		this.giamGia = giamGia;
	}

	public double getThanhTien() {
		return thanhTien;
	}

	public void setThanhTien(double thanhTien) {
		this.thanhTien = thanhTien;
	}

	public void tinhThanhTien() {
	    this.thanhTien = Math.max(0.0, soLuong * donGia - giamGia);
	}

	@Override
	public String toString() {
		return "ChiTietHoaDon [maChiTietHD=" + maChiTietHD + ", loaiChiTiet=" + loaiChiTiet + ", tenChiTiet="
				+ tenChiTiet + ", soLuong=" + soLuong + ", donGia=" + donGia + ", giamGia=" + giamGia + ", thanhTien="
				+ thanhTien + "]";
	}
}
