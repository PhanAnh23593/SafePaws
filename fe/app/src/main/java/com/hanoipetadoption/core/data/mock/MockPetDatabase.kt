package com.hanoipetadoption.core.data.mock

import com.hanoipetadoption.core.data.model.DongVat

/**
 * Mock Database lưu trữ danh sách thú cưng giả định phục vụ mục đích kiểm thử (test/preview UI).
 */
object MockPetDatabase {

    val petList: List<DongVat> = listOf(
        DongVat(
            maDongVat = "DV001",
            maYeuCau = "YC001",
            ten = "Milo",
            loai = "Cho",
            giong = "Cho co",
            gioiTinh = "Duc",
            tuoi = "Khoang 1 tuoi",
            mauSac = "Vang trang",
            canNang = 8.50,
            ngayTiepNhan = "2026-09-10",
            nguonTiepNhan = "Cuu ho tu YC001",
            tinhTrangSucKhoe = "Dang hoi phuc",
            thanThienVoiNguoi = true,
            thanThienVoiCho = true,
            thanThienVoiMeo = false,
            trangThaiNhanNuoi = "Chua nhan nuoi",
            hinhAnh = "https://images.unsplash.com/photo-1543466835-00a7907e9de1?q=80&w=600&auto=format&fit=crop",
            tinhTrangHoSo = "Day du"
        ),
        DongVat(
            maDongVat = "DV002",
            maYeuCau = "YC002",
            ten = "Miu",
            loai = "Meo",
            giong = "Meo tam the",
            gioiTinh = "Cai",
            tuoi = "3 thang",
            mauSac = "Trang den vang",
            canNang = 1.20,
            ngayTiepNhan = "2026-09-11",
            nguonTiepNhan = "Cuu ho tu YC002",
            tinhTrangSucKhoe = "On dinh",
            thanThienVoiNguoi = true,
            thanThienVoiCho = false,
            thanThienVoiMeo = true,
            trangThaiNhanNuoi = "Chua nhan nuoi",
            hinhAnh = "https://images.unsplash.com/photo-1574144611937-0df059b5ef3e?q=80&w=600&auto=format&fit=crop",
            tinhTrangHoSo = "Day du"
        ),
        DongVat(
            maDongVat = "DV003",
            maYeuCau = "YC002",
            ten = "Bong",
            loai = "Meo",
            giong = "Meo xiem",
            gioiTinh = "Duc",
            tuoi = "3 thang",
            mauSac = "Trang xam",
            canNang = 1.35,
            ngayTiepNhan = "2026-09-11",
            nguonTiepNhan = "Cuu ho tu YC002",
            tinhTrangSucKhoe = "On dinh",
            thanThienVoiNguoi = true,
            thanThienVoiCho = false,
            thanThienVoiMeo = true,
            trangThaiNhanNuoi = "Chua nhan nuoi",
            hinhAnh = "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?q=80&w=600&auto=format&fit=crop",
            tinhTrangHoSo = "Day du"
        ),
        DongVat(
            maDongVat = "DV004",
            maYeuCau = "YC003",
            ten = "Vang",
            loai = "Cho",
            giong = "Cho co",
            gioiTinh = "Cai",
            tuoi = "Khoang 2 tuoi",
            mauSac = "Vang",
            canNang = 12.00,
            ngayTiepNhan = "2026-09-12",
            nguonTiepNhan = "Cuu ho tu YC003",
            tinhTrangSucKhoe = "Can theo doi",
            thanThienVoiNguoi = false,
            thanThienVoiCho = false,
            thanThienVoiMeo = true,
            trangThaiNhanNuoi = "Dang cham soc",
            hinhAnh = "https://images.unsplash.com/photo-1583511655857-d19b40a7a54e?q=80&w=600&auto=format&fit=crop",
            tinhTrangHoSo = "Dang cap nhat"
        ),
        DongVat(
            maDongVat = "DV005",
            maYeuCau = null,
            ten = "Mun",
            loai = "Meo",
            giong = "Meo muop",
            gioiTinh = "Cai",
            tuoi = "Khoang 1 tuoi",
            mauSac = "Den vang",
            canNang = 3.10,
            ngayTiepNhan = "2026-09-14",
            nguonTiepNhan = "Nguoi dan tu nguyen dua den",
            tinhTrangSucKhoe = "On dinh",
            thanThienVoiNguoi = true,
            thanThienVoiCho = null,
            thanThienVoiMeo = true,
            trangThaiNhanNuoi = "Chua nhan nuoi",
            hinhAnh = "https://images.unsplash.com/photo-1533738363-b7f9aef128ce?q=80&w=600&auto=format&fit=crop",
            tinhTrangHoSo = "Day du"
        )
    )

    /**
     * Lấy toàn bộ danh sách thú cưng.
     */
    fun getAllPets(): List<DongVat> = petList

    /**
     * Tìm thú cưng theo mã động vật.
     */
    fun getPetById(maDongVat: String): DongVat? = petList.find { it.maDongVat == maDongVat }

    /**
     * Lọc danh sách thú cưng theo loài ("Cho", "Meo", ...).
     */
    fun getPetsByLoai(loai: String): List<DongVat> = petList.filter { it.loai.equals(loai, ignoreCase = true) }

    /**
     * Lọc danh sách thú cưng theo trạng thái nhận nuôi.
     */
    fun getPetsByTrangThaiNhanNuoi(trangThai: String): List<DongVat> = petList.filter { it.trangThaiNhanNuoi.equals(trangThai, ignoreCase = true) }

    /**
     * Tìm kiếm thú cưng theo tên.
     */
    fun searchPetsByName(query: String): List<DongVat> = petList.filter { it.ten.contains(query, ignoreCase = true) }
}
