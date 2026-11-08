package com.zippy.animal.service.impl;

import com.zippy.animal.exception.ErrorCode;

import com.zippy.animal.constant.AnimalConstants;
import com.zippy.animal.domain.dto.request.AnimalRequest;
import com.zippy.animal.domain.dto.response.*;
import com.zippy.animal.domain.entity.Animal;
import com.zippy.animal.exception.*;
import com.zippy.animal.repository.AnimalRepository;
import com.zippy.animal.service.AnimalService;
import com.zippy.animal.util.ImageReferences;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;
import java.util.Set;
import static com.zippy.animal.exception.ErrorCode.*;
import static com.zippy.animal.domain.enums.DeletionAction.*;

@Service @RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnimalServiceImpl implements AnimalService {
    private final AnimalRepository repository;
    private final ImageReferences images;

    @Override
    public PageResponse<AnimalResponse> search(String query, String species, String status,
                                               boolean includeArchived, int page, int size) {
        if (page < 0 || size < 1 || size > AnimalConstants.MAX_PAGE_SIZE || (long) page * size > Integer.MAX_VALUE) {
            throw new AppException(INVALID_PAGINATION);
        }
        String normalized = normalizeSpecies(species);
        if (!normalized.isEmpty() && !Set.of("Cho", "Meo", "Khac").contains(normalized)) {
            throw new AppException(INVALID_INPUT);
        }
        String displaySpecies = switch (normalized) {
            case "Cho" -> "Chó"; case "Meo" -> "Mèo"; case "Khac" -> "Khác"; default -> normalized;
        };
        String pattern = "%" + (query == null ? "" : query.strip().toLowerCase(Locale.ROOT)
            .replace("!", "!!").replace("%", "!%").replace("_", "!_")) + "%";
        var result = repository.search(pattern, normalized, displaySpecies,
            status == null || status.isBlank() ? "" : status, includeArchived, PageRequest.of(page, size));
        return PageResponse.of(result.getContent().stream().map(this::response).toList(), page, size, result.getTotalElements());
    }

    @Override public AnimalResponse get(String id) { return response(required(id, false)); }

    @Override @Transactional
    public AnimalResponse create(AnimalRequest request) {
        AnimalRequest data = normalize(request);
        Animal animal = new Animal();
        animal.setMaDongVat("DV" + String.format(Locale.ROOT, "%08d", repository.nextId()));
        apply(animal, data);
        return response(repository.saveAndFlush(animal));
    }

    @Override @Transactional
    public AnimalResponse update(String id, AnimalRequest request) {
        Animal animal = required(id, true);
        if (AnimalConstants.ARCHIVED.equals(animal.getTinhTrangHoSo())) throw new AppException(PROFILE_ARCHIVED);
        apply(animal, normalize(request));
        return response(repository.saveAndFlush(animal));
    }

    @Override public DeletionResponse deletionPreview(String id) { return deletionResult(required(id, false)); }

    @Override @Transactional
    public DeletionResponse delete(String id, boolean confirmed) {
        if (!confirmed) throw new AppException(DELETE_CONFIRMATION_REQUIRED);
        Animal animal = required(id, true);
        DeletionResponse result = deletionResult(animal);
        if (result.action() == ARCHIVED) {
            animal.setTinhTrangHoSo(AnimalConstants.ARCHIVED);
            repository.saveAndFlush(animal);
        } else {
            repository.delete(animal);
            repository.flush();
        }
        return result;
    }

    private DeletionResponse deletionResult(Animal animal) {
        boolean retain = AnimalConstants.ARCHIVED.equals(animal.getTinhTrangHoSo())
            || repository.hasRetainedData(animal.getMaDongVat());
        return new DeletionResponse(animal.getMaDongVat(), animal.getTen(), retain ? ARCHIVED : DELETED);
    }

    private Animal required(String id, boolean lock) {
        return (lock ? repository.findLockedById(id) : repository.findById(id))
            .orElseThrow(() -> new AppException(ANIMAL_NOT_FOUND));
    }

    private AnimalResponse response(Animal animal) {
        return AnimalResponse.from(animal, images.decode(animal.getHinhAnh()));
    }

    private void apply(Animal animal, AnimalRequest d) {
        animal.setMaYeuCau(d.maYeuCau());
        animal.setTen(d.ten());
        animal.setLoai(d.loai());
        animal.setGiong(d.giong());
        animal.setGioiTinh(d.gioiTinh());
        animal.setTuoi(d.tuoi());
        animal.setMauSac(d.mauSac());
        animal.setCanNang(d.canNang());
        animal.setNgayTiepNhan(d.ngayTiepNhan());
        animal.setNguonTiepNhan(d.nguonTiepNhan());
        animal.setTinhTrangSucKhoe(d.tinhTrangSucKhoe());
        animal.setThanThienVoiNguoi(d.thanThienVoiNguoi());
        animal.setThanThienVoiCho(d.thanThienVoiCho());
        animal.setThanThienVoiMeo(d.thanThienVoiMeo());
        animal.setTrangThaiNhanNuoi(d.trangThaiNhanNuoi());
        animal.setHinhAnh(images.encode(d.hinhAnh()));
        animal.setTinhTrangHoSo(d.tinhTrangHoSo());
    }

    private AnimalRequest normalize(AnimalRequest d) {
        if (AnimalConstants.ARCHIVED.equals(d.tinhTrangHoSo())) throw new AppException(USE_DELETE_TO_ARCHIVE);
        String rescue = d.maYeuCau() == null || d.maYeuCau().isBlank() ? null : d.maYeuCau().strip();
        if (rescue != null && !repository.rescueExists(rescue)) throw new AppException(RESCUE_REQUEST_NOT_FOUND);
        String gender = d.gioiTinh() == null ? null : switch (d.gioiTinh()) {
            case "Đực" -> "Duc"; case "Cái" -> "Cai"; case "Chưa rõ" -> "Chua ro"; default -> d.gioiTinh();
        };
        return new AnimalRequest(rescue, d.ten(), normalizeSpecies(d.loai()), d.giong(), gender,
            d.tuoi(), d.mauSac(), d.canNang(), d.ngayTiepNhan(), d.nguonTiepNhan(), d.tinhTrangSucKhoe(),
            d.thanThienVoiNguoi(), d.thanThienVoiCho(), d.thanThienVoiMeo(),
            d.trangThaiNhanNuoi() == null ? AnimalConstants.DEFAULT_ADOPTION_STATUS : d.trangThaiNhanNuoi(), d.hinhAnh(),
            d.tinhTrangHoSo() == null ? AnimalConstants.DEFAULT_PROFILE_STATUS : d.tinhTrangHoSo());
    }

    private String normalizeSpecies(String value) {
        if (value == null || value.isBlank()) return "";
        return switch (value) { case "Chó" -> "Cho"; case "Mèo" -> "Meo"; case "Khác" -> "Khac"; default -> value; };
    }
}

