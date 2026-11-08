package com.zippy.animal.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Maps the supplied schema directly; its VARCHAR key and columns differ from auth's BaseEntity. */
@Entity @Table(name = "dong_vat") @Getter @Setter
public class Animal {
    @Id @Column(name = "madongvat", length = 10, nullable = false, updatable = false)
    private String maDongVat;

    @Column(name = "mayeucau", length = 10)
    private String maYeuCau;

    @Column(name = "ten", length = 100)
    private String ten;

    @Column(name = "loai", length = 50, nullable = false)
    private String loai;

    @Column(name = "giong", length = 80)
    private String giong;

    @Column(name = "gioitinh", length = 20)
    private String gioiTinh;

    @Column(name = "tuoi", length = 40)
    private String tuoi;

    @Column(name = "mausac", length = 50)
    private String mauSac;

    @Column(name = "cannang", precision = 6, scale = 2)
    private BigDecimal canNang;

    @Column(name = "ngaytiepnhan")
    private LocalDate ngayTiepNhan;

    @Column(name = "nguontiepnhan", columnDefinition = "text")
    private String nguonTiepNhan;

    @Column(name = "tinhtrangsuckhoe", columnDefinition = "text")
    private String tinhTrangSucKhoe;

    @Column(name = "thanthienvoinguoi")
    private Boolean thanThienVoiNguoi;

    @Column(name = "thanthienvoicho")
    private Boolean thanThienVoiCho;

    @Column(name = "thanthienvoimeo")
    private Boolean thanThienVoiMeo;

    @Column(name = "trangthainhannuoi", length = 40)
    private String trangThaiNhanNuoi;

    @Column(name = "hinhanh", columnDefinition = "text")
    private String hinhAnh;

    @Column(name = "tinhtranghoso", length = 40)
    private String tinhTrangHoSo;
}

