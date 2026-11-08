package com.zippy.animal.domain.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import com.zippy.animal.domain.entity.Animal;

public record AnimalResponse(
    String maDongVat, String maYeuCau, String ten, String loai, String giong,
    String gioiTinh, String tuoi, String mauSac, BigDecimal canNang,
    LocalDate ngayTiepNhan, String nguonTiepNhan, String tinhTrangSucKhoe,
    Boolean thanThienVoiNguoi, Boolean thanThienVoiCho, Boolean thanThienVoiMeo,
    String trangThaiNhanNuoi, List<String> hinhAnh, String tinhTrangHoSo
) {
    public static AnimalResponse from(Animal animal, List<String> images) {
        return new AnimalResponse(
            animal.getMaDongVat(),
            animal.getMaYeuCau(),
            animal.getTen(),
            animal.getLoai(),
            animal.getGiong(),
            animal.getGioiTinh(),
            animal.getTuoi(),
            animal.getMauSac(),
            animal.getCanNang(),
            animal.getNgayTiepNhan(),
            animal.getNguonTiepNhan(),
            animal.getTinhTrangSucKhoe(),
            animal.getThanThienVoiNguoi(),
            animal.getThanThienVoiCho(),
            animal.getThanThienVoiMeo(),
            animal.getTrangThaiNhanNuoi(),
            images,
            animal.getTinhTrangHoSo());
    }
}
