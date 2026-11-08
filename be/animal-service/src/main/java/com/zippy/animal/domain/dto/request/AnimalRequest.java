package com.zippy.animal.domain.dto.request;

import jakarta.validation.constraints.*;
import com.zippy.animal.constant.AnimalConstants;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Lengths and precision come from DONG_VAT, not extra business restrictions. */
public record AnimalRequest(
    @Size(max = 10) String maYeuCau,
    @Size(max = 100) String ten,
    @NotBlank @Pattern(regexp = "Chó|Cho|Mèo|Meo|Khác|Khac") String loai,
    @Size(max = 80) String giong,
    @Pattern(regexp = "Đực|Duc|Cái|Cai|Chưa rõ|Chua ro") String gioiTinh,
    @Size(max = 40) String tuoi,
    @Size(max = 50) String mauSac,
    @DecimalMin("0.00") @Digits(integer = 4, fraction = 2) BigDecimal canNang,
    LocalDate ngayTiepNhan,
    String nguonTiepNhan,
    String tinhTrangSucKhoe,
    Boolean thanThienVoiNguoi,
    Boolean thanThienVoiCho,
    Boolean thanThienVoiMeo,
    @Size(max = 40) String trangThaiNhanNuoi,
    @Size(max = AnimalConstants.MAX_IMAGES) List<@NotBlank String> hinhAnh,
    @Size(max = 40) String tinhTrangHoSo
) {}
