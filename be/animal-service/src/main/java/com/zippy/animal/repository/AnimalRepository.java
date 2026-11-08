package com.zippy.animal.repository;

import com.zippy.animal.domain.entity.Animal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface AnimalRepository extends JpaRepository<Animal, String> {
    String SEARCH_WHERE = """
        WHERE (:includeArchived OR COALESCE(tinhtranghoso, '') <> 'Luu tru')
          AND (LOWER(madongvat) LIKE :pattern ESCAPE '!' OR LOWER(ten) LIKE :pattern ESCAPE '!'
            OR LOWER(giong) LIKE :pattern ESCAPE '!' OR LOWER(loai) LIKE :pattern ESCAPE '!')
          AND (:species = '' OR loai IN (:species, :displaySpecies))
          AND (:status = '' OR trangthainhannuoi = :status)
        """;

    @Query(value = "SELECT * FROM dong_vat " + SEARCH_WHERE
        + " ORDER BY ngaytiepnhan DESC NULLS LAST, madongvat ASC",
        countQuery = "SELECT COUNT(*) FROM dong_vat " + SEARCH_WHERE, nativeQuery = true)
    Page<Animal> search(@Param("pattern") String pattern, @Param("species") String species,
        @Param("displaySpecies") String displaySpecies, @Param("status") String status,
        @Param("includeArchived") boolean includeArchived, Pageable pageable);

    // Explicit FOR UPDATE also blocks the KEY SHARE locks used by PostgreSQL child FK inserts.
    @Query(value = "SELECT * FROM dong_vat WHERE madongvat=:id FOR UPDATE", nativeQuery = true)
    Optional<Animal> findLockedById(@Param("id") String id);

    @Query(value = "SELECT nextval('dong_vat_id_seq')", nativeQuery = true)
    long nextId();

    @Query(value = "SELECT EXISTS(SELECT 1 FROM yeu_cau_cuu_ho WHERE mayeucau=:id)", nativeQuery = true)
    boolean rescueExists(@Param("id") String id);

    @Query(value = """
        SELECT EXISTS(SELECT 1 FROM so_theo_doi_suc_khoe WHERE madongvat=:id)
            OR EXISTS(SELECT 1 FROM foster WHERE madongvat=:id)
            OR EXISTS(SELECT 1 FROM don_nhan_nuoi WHERE madongvat=:id)
            OR EXISTS(SELECT 1 FROM ban_giao_nhan_nuoi WHERE madongvat=:id)
            OR EXISTS(SELECT 1 FROM theo_doi_sau_nhan_nuoi WHERE madongvat=:id)
            OR EXISTS(SELECT 1 FROM phieu_cham_soc WHERE madongvat=:id)
            OR EXISTS(SELECT 1 FROM lich_su WHERE loaidoituong='DONG_VAT' AND madoituong=:id)
        """, nativeQuery = true)
    boolean hasRetainedData(@Param("id") String id);
}
