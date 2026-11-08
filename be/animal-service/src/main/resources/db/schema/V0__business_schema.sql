-- Optional bootstrap for a NEW business database; schema from the supplied dtb (1).txt.
-- Contains table definitions only. No DROP, seed data, RLS changes or account credentials.
-- 1. TAI_KHOAN
create table if not exists TAI_KHOAN (
  MaTK VARCHAR(10) primary key,
  Email VARCHAR(120) not null unique,
  MatKhau VARCHAR(255) not null,
  Quyen VARCHAR(30) not null,
  NgayTao TIMESTAMP not null default CURRENT_TIMESTAMP,
  TrangThai VARCHAR(30) not null default 'Hoat dong',
  HoTen VARCHAR(100) not null,
  SDT VARCHAR(20)
);

-- 2. YEU_CAU_CUU_HO
create table if not exists YEU_CAU_CUU_HO (
  MaYeuCau VARCHAR(10) primary key,
  HoTenNguoiBao VARCHAR(100) not null,
  SDT VARCHAR(20) not null,
  DiaDiem TEXT not null,
  GPS VARCHAR(100),
  LoaiDongVat VARCHAR(50) not null,
  SoLuong INT not null check (SoLuong > 0),
  TinhTrang TEXT,
  MucDoKhanCap VARCHAR(30),
  MoTa TEXT,
  AnhVideo TEXT,
  ThoiGianPhatHien TIMESTAMP,
  TrangThai VARCHAR(30) not null default 'Moi tiep nhan',
  KetQuaCuuHo TEXT
);

-- 3. DONG_VAT
create table if not exists DONG_VAT (
  MaDongVat VARCHAR(10) primary key,
  MaYeuCau VARCHAR(10) references YEU_CAU_CUU_HO (MaYeuCau) on delete set null,
  Ten VARCHAR(100),
  Loai VARCHAR(50) not null,
  Giong VARCHAR(80),
  GioiTinh VARCHAR(20),
  Tuoi VARCHAR(40),
  MauSac VARCHAR(50),
  CanNang NUMERIC(6, 2) check (
    CanNang is null
    or CanNang >= 0
  ),
  NgayTiepNhan DATE,
  NguonTiepNhan TEXT,
  TinhTrangSucKhoe TEXT,
  ThanThienVoiNguoi BOOLEAN,
  ThanThienVoiCho BOOLEAN,
  ThanThienVoiMeo BOOLEAN,
  TrangThaiNhanNuoi VARCHAR(40) default 'Chua nhan nuoi',
  HinhAnh TEXT,
  TinhTrangHoSo VARCHAR(40) default 'Dang cap nhat'
);

-- 4. TINH_NGUYEN_VIEN
create table if not exists TINH_NGUYEN_VIEN (
  MaTNV VARCHAR(10) primary key,
  HoTen VARCHAR(100) not null,
  NgaySinh DATE,
  SDT VARCHAR(20) not null,
  Email VARCHAR(120),
  DiaChi TEXT,
  NgheNghiep VARCHAR(100),
  KyNang TEXT,
  KinhNghiemDongVat TEXT,
  LoaiCongViec TEXT,
  ThoiGianThamGia TEXT,
  PhuongTien VARCHAR(100),
  CoTheFoster BOOLEAN not null default false,
  GhiChu TEXT,
  TrangThaiHoSo VARCHAR(40) default 'Cho duyet',
  NgayDangKy DATE,
  MaTK VARCHAR(10) unique references TAI_KHOAN (MaTK) on delete set null
);

-- 5. SO_THEO_DOI_SUC_KHOE
create table if not exists SO_THEO_DOI_SUC_KHOE (
  MaSoSucKhoe VARCHAR(10) primary key,
  MaDongVat VARCHAR(10) not null references DONG_VAT (MaDongVat) on delete CASCADE,
  NgayLapSo DATE not null,
  CanNang NUMERIC(6, 2) check (
    CanNang is null
    or CanNang >= 0
  ),
  TienSuBenhLy TEXT,
  TinhTrangTrietSan TEXT,
  TiemVacXinPhongBenh TEXT,
  TiemVacXinDai TEXT,
  TayGiunTriVeRan TEXT,
  CheDoDinhDuong TEXT,
  ChamSocRieng TEXT,
  NhatKyKhamDieuTri TEXT,
  NguoiTheoDoiChinh VARCHAR(100),
  TrangThaiHoSo VARCHAR(40) default 'Dang theo doi'
);

-- 6. FOSTER
create table if not exists FOSTER (
  MaFoster VARCHAR(10) primary key,
  MaDongVat VARCHAR(10) not null references DONG_VAT (MaDongVat) on delete CASCADE,
  MaTNV VARCHAR(10) not null references TINH_NGUYEN_VIEN (MaTNV),
  HoTen VARCHAR(100) not null,
  SDT VARCHAR(20) not null,
  DiaChi TEXT,
  NgayNhan DATE not null,
  NgayDuKienTra DATE,
  TinhTrangLucNhan TEXT,
  ThuocCanSuDung TEXT,
  CheDoAn TEXT,
  YeuCauChamSocDacBiet TEXT,
  VatDungBanGiao TEXT,
  GhiChu TEXT,
  check (
    NgayDuKienTra is null
    or NgayDuKienTra >= NgayNhan
  )
);

-- 7. NHAT_KY_FOSTER
create table if not exists NHAT_KY_FOSTER (
  MaNhatKy VARCHAR(10) primary key,
  MaFoster VARCHAR(10) not null references FOSTER (MaFoster) on delete CASCADE,
  Ngay TIMESTAMP not null,
  TinhTrangAnUong TEXT,
  CanNang NUMERIC(6, 2) check (
    CanNang is null
    or CanNang >= 0
  ),
  SucKhoe TEXT,
  ThuocDaDung TEXT,
  HanhVi TEXT,
  AnhCapNhat TEXT,
  GhiChu TEXT
);

-- 8. DON_NHAN_NUOI
create table if not exists DON_NHAN_NUOI (
  MaDon VARCHAR(10) primary key,
  MaDongVat VARCHAR(10) not null references DONG_VAT (MaDongVat),
  NgayNopDon DATE not null,
  HoTenNguoiNhanNuoi VARCHAR(100) not null,
  NgaySinh DATE,
  GioiTinh VARCHAR(20),
  SDT VARCHAR(20) not null,
  DiaChi TEXT,
  NgheNghiep VARCHAR(100),
  TaiChinh TEXT,
  KhongGianSong TEXT,
  BienPhapAnToan TEXT,
  NguoiSongCung TEXT,
  KinhNghiemNuoiThuCung TEXT,
  LyDoNhanNuoi TEXT,
  XuLyKhiChuyenNha TEXT,
  CamKet TEXT,
  KetQuaXetDuyet VARCHAR(40) not null default 'Cho xet duyet'
);

-- 9. BAN_GIAO_NHAN_NUOI
create table if not exists BAN_GIAO_NHAN_NUOI (
  MaBienBan VARCHAR(10) primary key,
  MaDon VARCHAR(10) not null unique references DON_NHAN_NUOI (MaDon),
  MaDongVat VARCHAR(10) not null references DONG_VAT (MaDongVat),
  TenDongVat VARCHAR(100),
  HoTenBenBanGiao VARCHAR(100) not null,
  SDTBenBanGiao VARCHAR(20),
  HoTenBenNhanNuoi VARCHAR(100) not null,
  CCCD VARCHAR(20),
  SDTBenNhanNuoi VARCHAR(20),
  DiaChiNuoiDuong TEXT,
  NgayBanGiao DATE not null,
  TinhTrangSucKhoe TEXT,
  TinhTrangTiemChung TEXT,
  TinhTrangTrietSan TEXT,
  HoSoDoDungBanGiao TEXT,
  PhiHoTroYTe NUMERIC(12, 2) default 0 check (
    PhiHoTroYTe is null
    or PhiHoTroYTe >= 0
  ),
  CamKet TEXT
);

-- 10. THEO_DOI_SAU_NHAN_NUOI
create table if not exists THEO_DOI_SAU_NHAN_NUOI (
  MaTheoDoi VARCHAR(10) primary key,
  MaBienBan VARCHAR(10) not null references BAN_GIAO_NHAN_NUOI (MaBienBan) on delete CASCADE,
  MaDongVat VARCHAR(10) not null references DONG_VAT (MaDongVat),
  DotTheoDoi VARCHAR(50),
  NgayCapNhat DATE not null,
  CanNang NUMERIC(6, 2) check (
    CanNang is null
    or CanNang >= 0
  ),
  TinhTrangSucKhoe TEXT,
  TinhTrangAnUong TEXT,
  LichTiemPhong TEXT,
  LichTrietSan TEXT,
  AnhVideo TEXT,
  VanDePhatSinh TEXT,
  HuongXuLy TEXT
);

-- 11. QUYEN_GOP
create table if not exists QUYEN_GOP (
  MaQuyenGop VARCHAR(10) primary key,
  NguoiQuyenGop VARCHAR(100) not null,
  SDT VARCHAR(20),
  Email VARCHAR(120),
  Ngay DATE not null,
  HinhThuc VARCHAR(30) not null,
  SoTien NUMERIC(14, 2) check (
    SoTien is null
    or SoTien >= 0
  ),
  LoaiHienVat VARCHAR(100),
  SoLuong NUMERIC(10, 2) check (
    SoLuong is null
    or SoLuong >= 0
  ),
  NoiDungChuyenKhoan TEXT,
  MucDichSuDung TEXT,
  GhiChu TEXT
);

-- 12. LIEN_HE
create table if not exists LIEN_HE (
  MaLienHe VARCHAR(10) primary key,
  HoTen VARCHAR(100) not null,
  Email VARCHAR(120),
  TieuDe VARCHAR(200),
  NoiDung TEXT not null,
  NgayGui TIMESTAMP not null default CURRENT_TIMESTAMP,
  TrangThaiXuLy VARCHAR(40) not null default 'Chua xu ly',
  NoiDungPhanHoi TEXT
);

-- 13. PHAN_CONG
create table if not exists PHAN_CONG (
  MaPhanCong VARCHAR(10) primary key,
  MaTNV VARCHAR(10) not null references TINH_NGUYEN_VIEN (MaTNV),
  MaYeuCau VARCHAR(10) not null references YEU_CAU_CUU_HO (MaYeuCau),
  NhiemVu TEXT,
  DiaDiem TEXT,
  ThoiGianPhanCong TIMESTAMP not null,
  TrangThai VARCHAR(40) not null default 'Da phan cong',
  KetQua TEXT
);

-- 14. LICH_SU
create table if not exists LICH_SU (
  MaLichSu VARCHAR(10) primary key,
  TrangThai VARCHAR(40),
  TenHoatDong VARCHAR(150) not null,
  NgayTao TIMESTAMP not null default CURRENT_TIMESTAMP,
  MoTa TEXT,
  MaTK VARCHAR(10) references TAI_KHOAN (MaTK) on delete set null,
  LoaiDoiTuong VARCHAR(80),
  MaDoiTuong VARCHAR(10)
);

-- 15. THONG_BAO
create table if not exists THONG_BAO (
  MaThongBao VARCHAR(10) primary key,
  MaTK VARCHAR(10) not null references TAI_KHOAN (MaTK) on delete CASCADE,
  NoiDung TEXT not null,
  ThoiGian TIMESTAMP not null default CURRENT_TIMESTAMP,
  SuKienLienQuan VARCHAR(150)
);

-- 16. PHIEU_CHAM_SOC
create table if not exists PHIEU_CHAM_SOC (
  MaPhieuChamSoc VARCHAR(10) primary key,
  MaDongVat VARCHAR(10) not null references DONG_VAT (MaDongVat) on delete CASCADE,
  MaTK VARCHAR(10) not null references TAI_KHOAN (MaTK),
  NgayGioChamSoc TIMESTAMP not null,
  NoiDungChamSoc TEXT,
  ThucAnDaDung TEXT,
  ThuocDaDung TEXT,
  KetQuaChamSoc TEXT,
  GhiChu TEXT,
  MaSoSucKhoe VARCHAR(10) references SO_THEO_DOI_SUC_KHOE (MaSoSucKhoe) on delete set null
);

-- ============================================================
