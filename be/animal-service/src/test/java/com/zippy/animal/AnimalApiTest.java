package com.zippy.animal;

import com.zippy.animal.exception.ErrorCode;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.zippy.animal.exception.AppException;
import com.zippy.animal.repository.AnimalRepository;
import com.zippy.animal.security.AuthClient;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.*;
import org.springframework.test.web.servlet.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AnimalApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate jdbc;
    @Autowired com.zippy.animal.service.AnimalService service;
    @MockitoBean AuthClient auth;
    @MockitoSpyBean AnimalRepository repository;
    private static final String TOKEN = "Bearer staff-token";

    @BeforeEach void setup() {
        for (String table : List.of("phieu_cham_soc", "thong_bao", "lich_su", "phan_cong", "lien_he", "quyen_gop",
                "theo_doi_sau_nhan_nuoi", "ban_giao_nhan_nuoi", "don_nhan_nuoi", "nhat_ky_foster", "foster",
                "so_theo_doi_suc_khoe", "tinh_nguyen_vien", "dong_vat", "yeu_cau_cuu_ho", "tai_khoan")) {
            jdbc.update("DELETE FROM " + table);
        }
        when(auth.authenticate("staff-token")).thenReturn(new AuthClient.Identity(UUID.randomUUID(), List.of("ROLE_HPA_STAFF")));
        when(auth.authenticate("user-token")).thenReturn(new AuthClient.Identity(UUID.randomUUID(), List.of("ROLE_USER")));
    }

    private ObjectNode body(String name, String species) {
        ObjectNode body = mapper.createObjectNode();
        body.put("ten", name).put("loai", species).put("gioiTinh", "Chưa rõ");
        body.put("canNang", 1.25).put("ngayTiepNhan", "2026-09-10");
        body.putArray("hinhAnh").add("https://example.com/pet.png");
        return body;
    }

    private JsonNode create(ObjectNode body) throws Exception {
        var result = mvc.perform(post("/api/animals").header("Authorization", TOKEN)
                .contentType(MediaType.APPLICATION_JSON).content(body.toString()))
            .andExpect(status().isCreated()).andExpect(header().exists("Location")).andReturn();
        return mapper.readTree(result.getResponse().getContentAsString()).path("data");
    }

    @Test void crudPreservesIdentityAndNullableFields() throws Exception {
        JsonNode created = create(body("Miu", "Mèo"));
        String id = created.path("maDongVat").asText();
        assertThat(id).matches("DV[0-9]{8}");
        assertThat(created.path("loai").asText()).isEqualTo("Meo");
        assertThat(created.path("thanThienVoiNguoi").isNull()).isTrue();
        assertThat(created.path("trangThaiNhanNuoi").asText()).isEqualTo("Chua nhan nuoi");
        ObjectNode changes = body("Miu mới", "Meo");
        changes.putNull("canNang").put("thanThienVoiNguoi", false);
        changes.putArray("hinhAnh");
        mvc.perform(put("/api/animals/" + id).header("Authorization", TOKEN)
                .contentType(MediaType.APPLICATION_JSON).content(changes.toString()))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.maDongVat").value(id))
            .andExpect(jsonPath("$.data.ten").value("Miu mới"))
            .andExpect(jsonPath("$.data.thanThienVoiNguoi").value(false))
            .andExpect(jsonPath("$.data.hinhAnh").isEmpty());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM dong_vat", Integer.class)).isEqualTo(1);
        mvc.perform(get("/api/animals/" + id).header("Authorization", TOKEN))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.canNang").doesNotExist());
    }

    @Test void concurrentCreatesGetDistinctIdsWithoutOverwritingExistingProfiles() throws Exception {
        jdbc.update("INSERT INTO dong_vat(madongvat,loai,ten) VALUES ('DV001','Cho','Existing')");
        var request = mapper.treeToValue(body("Concurrent", "Cho"), com.zippy.animal.domain.dto.request.AnimalRequest.class);
        try (var pool = java.util.concurrent.Executors.newFixedThreadPool(6)) {
            var jobs = new ArrayList<java.util.concurrent.Callable<String>>();
            for (int i = 0; i < 12; i++) jobs.add(() -> service.create(request).maDongVat());
            var ids = new HashSet<String>();
            for (var future : pool.invokeAll(jobs)) ids.add(future.get());
            assertThat(ids).hasSize(12).doesNotContain("DV001");
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM dong_vat", Integer.class)).isEqualTo(13);
        assertThat(jdbc.queryForObject("SELECT ten FROM dong_vat WHERE madongvat='DV001'", String.class)).isEqualTo("Existing");
    }

    @Test void invalidUpdateRollsBackChangesToManagedJpaEntity() throws Exception {
        String id = create(body("Original", "Cho")).path("maDongVat").asText();
        var update = body("Must not persist", "Meo");
        update.putArray("hinhAnh").add("javascript:alert(1)");
        mvc.perform(put("/api/animals/" + id).header("Authorization", TOKEN)
                .contentType(MediaType.APPLICATION_JSON).content(update.toString()))
            .andExpect(status().isBadRequest());
        mvc.perform(get("/api/animals/" + id).header("Authorization", TOKEN))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.ten").value("Original"))
            .andExpect(jsonPath("$.data.loai").value("Cho"));
    }

    @Test void searchFiltersAndPaginationAreStable() throws Exception {
        var first = body("Milo", "Cho"); first.put("giong", "Poodle");
        String id = create(first).path("maDongVat").asText();
        create(body("Miu", "Meo"));
        create(body("Milo 2", "Cho"));
        for (String query : List.of(id, "MILO", "Poodle", "Cho")) {
            mvc.perform(get("/api/animals").param("q", query).header("Authorization", TOKEN))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.content[0].maDongVat").value(id));
        }
        mvc.perform(get("/api/animals").param("loai", "Chó").param("size", "1").param("page", "1")
                .param("trangThaiNhanNuoi", "Chua nhan nuoi").header("Authorization", TOKEN))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalElements").value(2))
            .andExpect(jsonPath("$.data.totalPages").value(2)).andExpect(jsonPath("$.data.content[0].ten").value("Milo 2"));
        mvc.perform(get("/api/animals").param("q", "%").header("Authorization", TOKEN))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalElements").value(0));
        mvc.perform(get("/api/animals").param("q", "' OR 1=1 --").header("Authorization", TOKEN))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalElements").value(0));
        mvc.perform(get("/api/animals").param("page", "99").header("Authorization", TOKEN))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.content").isEmpty());
    }

    @ParameterizedTest @CsvSource({"canNang,-1", "canNang,10000", "canNang,1.234", "loai,Rabbit", "gioiTinh,Unknown", "ngayTiepNhan,2026-99-99"})
    void rejectsInvalidFields(String field, String value) throws Exception {
        ObjectNode body = body("Invalid", "Cho");
        if (field.equals("canNang")) body.put(field, new java.math.BigDecimal(value)); else body.put(field, value);
        mvc.perform(post("/api/animals").header("Authorization", TOKEN).contentType(MediaType.APPLICATION_JSON).content(body.toString()))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errorCode").value("INVALID_INPUT"));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM dong_vat", Integer.class)).isZero();
    }

    @Test void rejectsUnknownFieldsMissingSpeciesAndTooManyImages() throws Exception {
        var input = body("Invalid", "Cho").put("maDongVat", "FORGED");
        mvc.perform(post("/api/animals").header("Authorization", TOKEN).contentType(MediaType.APPLICATION_JSON).content(input.toString()))
            .andExpect(status().isBadRequest());
        input.remove("maDongVat"); input.remove("loai");
        mvc.perform(post("/api/animals").header("Authorization", TOKEN).contentType(MediaType.APPLICATION_JSON).content(input.toString()))
            .andExpect(status().isBadRequest());
        input.put("loai", "Cho");
        var images = input.putArray("hinhAnh");
        for (int i = 0; i < 6; i++) images.add("https://example.com/" + i + ".png");
        mvc.perform(post("/api/animals").header("Authorization", TOKEN).contentType(MediaType.APPLICATION_JSON).content(input.toString()))
            .andExpect(status().isBadRequest());
        input.putArray("hinhAnh").add("javascript:alert(1)");
        mvc.perform(post("/api/animals").header("Authorization", TOKEN).contentType(MediaType.APPLICATION_JSON).content(input.toString()))
            .andExpect(status().isBadRequest());
    }

    @Test void enforcesSchemaLengthsAndRescueForeignKey() throws Exception {
        var input = body("x".repeat(101), "Cho");
        mvc.perform(post("/api/animals").header("Authorization", TOKEN).contentType(MediaType.APPLICATION_JSON).content(input.toString()))
            .andExpect(status().isBadRequest());
        input.put("ten", "Milo").put("maYeuCau", "YC_MISSING");
        mvc.perform(post("/api/animals").header("Authorization", TOKEN).contentType(MediaType.APPLICATION_JSON).content(input.toString()))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errorCode").value("RESCUE_REQUEST_NOT_FOUND"));
    }

    @Test void legacyImageAndSpeciesValuesRemainReadable() throws Exception {
        jdbc.update("INSERT INTO dong_vat(madongvat, loai, hinhanh) VALUES ('DV001', 'Chó', 'https://drive.google.com/file/d/abc/view')");
        mvc.perform(get("/api/animals").param("loai", "Cho").header("Authorization", TOKEN))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.content[0].hinhAnh[0]").value("https://drive.google.com/file/d/abc/view"));
    }

    @Test void confirmsThenHardDeletesUnreferencedAnimal() throws Exception {
        String id = create(body("Delete", "Cho")).path("maDongVat").asText();
        mvc.perform(get("/api/animals/" + id + "/deletion-preview").header("Authorization", TOKEN))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.action").value("DELETED"));
        mvc.perform(delete("/api/animals/" + id).header("Authorization", TOKEN)).andExpect(status().isBadRequest());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM dong_vat", Integer.class)).isEqualTo(1);
        mvc.perform(delete("/api/animals/" + id).param("confirmed", "true").header("Authorization", TOKEN))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.action").value("DELETED"));
        mvc.perform(get("/api/animals/" + id).header("Authorization", TOKEN)).andExpect(status().isNotFound());
    }

    @ParameterizedTest @ValueSource(strings = {"health", "foster", "adoption", "handover", "followup", "care", "history"})
    void retainsEveryKindOfDependentData(String dependency) throws Exception {
        String id = create(body("Retain", "Cho")).path("maDongVat").asText();
        addDependency(id, dependency);
        mvc.perform(get("/api/animals/" + id + "/deletion-preview").header("Authorization", TOKEN))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.action").value("ARCHIVED"));
        mvc.perform(delete("/api/animals/" + id).param("confirmed", "true").header("Authorization", TOKEN))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.action").value("ARCHIVED"));
        assertThat(jdbc.queryForObject("SELECT tinhtranghoso FROM dong_vat WHERE madongvat=?", String.class, id)).isEqualTo("Luu tru");
        mvc.perform(get("/api/animals").param("q", id).header("Authorization", TOKEN))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalElements").value(0));
        mvc.perform(get("/api/animals").param("q", id).param("includeArchived", "true").header("Authorization", TOKEN))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalElements").value(1));
        mvc.perform(put("/api/animals/" + id).header("Authorization", TOKEN).contentType(MediaType.APPLICATION_JSON).content(body("Edit", "Cho").toString()))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.errorCode").value("PROFILE_ARCHIVED"));
        mvc.perform(delete("/api/animals/" + id).param("confirmed", "true").header("Authorization", TOKEN))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.action").value("ARCHIVED"));
        String table = switch (dependency) {
            case "health" -> "so_theo_doi_suc_khoe"; case "foster" -> "foster"; case "adoption" -> "don_nhan_nuoi";
            case "handover" -> "ban_giao_nhan_nuoi"; case "followup" -> "theo_doi_sau_nhan_nuoi";
            case "care" -> "phieu_cham_soc"; default -> "lich_su";
        };
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class)).isEqualTo(1);
    }

    private void addDependency(String id, String dependency) {
        switch (dependency) {
            case "health" -> jdbc.update("INSERT INTO so_theo_doi_suc_khoe(masosuckhoe,madongvat,ngaylapso) VALUES ('SK001',?,CURRENT_DATE)", id);
            case "foster" -> {
                jdbc.update("INSERT INTO tinh_nguyen_vien(matnv,hoten,sdt) VALUES ('TNV001','Foster','0900000000')");
                jdbc.update("INSERT INTO foster(mafoster,madongvat,matnv,hoten,sdt,ngaynhan) VALUES ('FO001',?,'TNV001','Foster','0900000000',CURRENT_DATE)", id);
            }
            case "adoption" -> adoption(id);
            case "handover", "followup" -> {
                jdbc.update("INSERT INTO dong_vat(madongvat,loai) VALUES ('DVOTHER','Cho')");
                adoption("DVOTHER");
                jdbc.update("INSERT INTO ban_giao_nhan_nuoi(mabienban,madon,madongvat,hotenbenbangiao,hotenbennhannuoi,ngaybangiao) VALUES ('BG001','DN001',?,'Staff','Adopter',CURRENT_DATE)",
                    dependency.equals("handover") ? id : "DVOTHER");
                if (dependency.equals("followup")) jdbc.update("INSERT INTO theo_doi_sau_nhan_nuoi(matheodoi,mabienban,madongvat,ngaycapnhat) VALUES ('TD001','BG001',?,CURRENT_DATE)", id);
            }
            case "care" -> {
                jdbc.update("INSERT INTO tai_khoan(matk,email,matkhau,quyen,hoten) VALUES ('TK001','test@example.invalid','test','NhanVienHPA','Staff')");
                jdbc.update("INSERT INTO phieu_cham_soc(maphieuchamsoc,madongvat,matk,ngaygiochamsoc) VALUES ('CS001',?,'TK001',CURRENT_TIMESTAMP)", id);
            }
            case "history" -> jdbc.update("INSERT INTO lich_su(malichsu,tenhoatdong,loaidoituong,madoituong) VALUES ('LS001','Created','DONG_VAT',?)", id);
            default -> throw new IllegalArgumentException(dependency);
        }
    }

    private void adoption(String id) {
        jdbc.update("INSERT INTO don_nhan_nuoi(madon,madongvat,ngaynopdon,hotennguoinhannuoi,sdt) VALUES ('DN001',?,CURRENT_DATE,'Adopter','0900000000')", id);
    }

    @Test void deletionRechecksDependenciesAfterPreview() throws Exception {
        String id = create(body("Race", "Cho")).path("maDongVat").asText();
        mvc.perform(get("/api/animals/" + id + "/deletion-preview").header("Authorization", TOKEN))
            .andExpect(jsonPath("$.data.action").value("DELETED"));
        addDependency(id, "health");
        mvc.perform(delete("/api/animals/" + id).param("confirmed", "true").header("Authorization", TOKEN))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.action").value("ARCHIVED"));
    }

    @Test void rejectsMissingOrInsufficientCredentialsAndFailsClosedOnAuthOutage() throws Exception {
        mvc.perform(get("/api/animals")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/animals").header("Authorization", "Basic abc")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/animals").header("Authorization", "Bearer user-token")).andExpect(status().isForbidden());
        mvc.perform(post("/api/animals").header("Authorization", "Bearer user-token").contentType(MediaType.APPLICATION_JSON).content(body("Denied", "Cho").toString()))
            .andExpect(status().isForbidden());
        when(auth.authenticate("revoked")).thenThrow(new AppException(ErrorCode.AUTH_UNAUTHORIZED));
        mvc.perform(get("/api/animals").header("Authorization", "Bearer revoked")).andExpect(status().isUnauthorized());
        when(auth.authenticate("outage")).thenThrow(new AppException(ErrorCode.AUTH_DEPENDENCY_UNAVAILABLE));
        mvc.perform(get("/api/animals").header("Authorization", "Bearer outage")).andExpect(status().isServiceUnavailable());
    }

    @Test void databaseOutageReturnsGeneric503() throws Exception {
        doThrow(new org.springframework.jdbc.CannotGetJdbcConnectionException("secret connection details"))
            .when(repository).findById("DV001");
        mvc.perform(get("/api/animals/DV001").header("Authorization", TOKEN))
            .andExpect(status().isServiceUnavailable()).andExpect(jsonPath("$.errorCode").value("DATABASE_UNAVAILABLE"))
            .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("secret"))));
    }

    @ParameterizedTest @CsvSource({"page,-1", "size,0", "size,101", "page,text", "loai,Rabbit"})
    void rejectsInvalidListParameters(String key, String value) throws Exception {
        mvc.perform(get("/api/animals").param(key, value).header("Authorization", TOKEN)).andExpect(status().isBadRequest());
    }

    @Test void uploadsRealPngAndJpegAndProtectsImageReads() throws Exception {
        for (String format : List.of("png", "jpg")) {
            var bytes = new ByteArrayOutputStream();
            ImageIO.write(new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB), format, bytes);
            var file = new MockMultipartFile("files", "../../pet." + format, "application/octet-stream", bytes.toByteArray());
            var result = mvc.perform(multipart("/api/animals/images").file(file).header("Authorization", TOKEN))
                .andExpect(status().isCreated()).andReturn();
            String url = mapper.readTree(result.getResponse().getContentAsString()).path("data").get(0).asText();
            assertThat(url).matches("/api/animals/images/[a-f0-9-]{36}\\." + format);
            mvc.perform(get(url)).andExpect(status().isUnauthorized());
            mvc.perform(get(url).header("Authorization", TOKEN)).andExpect(status().isOk()).andExpect(content().bytes(bytes.toByteArray()));
            ObjectNode input = body("Image", "Cho"); input.putArray("hinhAnh").add(url);
            assertThat(create(input).path("hinhAnh").get(0).asText()).isEqualTo(url);
        }
    }

    @Test void rejectsSpoofedUploadsAndMissingImages() throws Exception {
        var fake = new MockMultipartFile("files", "fake.png", "image/png", "not an image".getBytes());
        mvc.perform(multipart("/api/animals/images").file(fake).header("Authorization", TOKEN))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errorCode").value("INVALID_IMAGES"));
        mvc.perform(multipart("/api/animals/images").file(fake).file(fake).file(fake).file(fake).file(fake).file(fake).header("Authorization", TOKEN))
            .andExpect(status().isBadRequest());
        mvc.perform(get("/api/animals/images/" + UUID.randomUUID() + ".png").header("Authorization", TOKEN))
            .andExpect(status().isNotFound());
    }

    @Test void swaggerIsAvailableAndCorsAllowsPutAndDelete() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
            .andExpect(jsonPath("$.paths['/api/animals/{id}'].delete").exists());
        mvc.perform(options("/api/animals/DV001").header("Origin", "http://localhost:5173")
                .header("Access-Control-Request-Method", "DELETE").header("Access-Control-Request-Headers", "Authorization"))
            .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }
}
