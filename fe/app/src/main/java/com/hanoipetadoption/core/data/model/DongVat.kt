package com.hanoipetadoption.core.data.model

/**
 * Data Model đại diện cho Động vật / Thú cưng (Table DONG_VAT)
 */
data class DongVat(
    val maDongVat: String,
    val maYeuCau: String? = null,
    val ten: String,
    val loai: String, // "Cho", "Meo"
    val giong: String,
    val gioiTinh: String, // "Duc", "Cai"
    val tuoi: String,
    val mauSac: String,
    val canNang: Double, // Cân nặng (kg)
    val ngayTiepNhan: String, // Format: YYYY-MM-DD
    val nguonTiepNhan: String,
    val tinhTrangSucKhoe: String,
    val thanThienVoiNguoi: Boolean? = null,
    val thanThienVoiCho: Boolean? = null,
    val thanThienVoiMeo: Boolean? = null,
    val trangThaiNhanNuoi: String, // "Chua nhan nuoi", "Dang cham soc", "Da nhan nuoi"
    val hinhAnh: String,
    val tinhTrangHoSo: String // "Day du", "Dang cap nhat"
)
