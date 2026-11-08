-- Apply once to the business database after V0 or the existing supplied schema.
-- Safe to rerun; no existing animal/dependent records are removed.
BEGIN;
LOCK TABLE dong_vat IN SHARE ROW EXCLUSIVE MODE;
CREATE SEQUENCE IF NOT EXISTS dong_vat_id_seq MINVALUE 1 MAXVALUE 99999999 NO CYCLE;
SELECT setval('dong_vat_id_seq', GREATEST(
    COALESCE((SELECT MAX(SUBSTRING(madongvat FROM 3)::bigint) + 1
              FROM dong_vat WHERE madongvat ~ '^DV[0-9]{1,8}$'), 1),
    (SELECT last_value + CASE WHEN is_called THEN 1 ELSE 0 END FROM dong_vat_id_seq)
), false);
CREATE INDEX IF NOT EXISTS ix_dong_vat_loai ON dong_vat(loai);
CREATE INDEX IF NOT EXISTS ix_dong_vat_list ON dong_vat(ngaytiepnhan DESC NULLS LAST, madongvat);
CREATE INDEX IF NOT EXISTS ix_health_animal ON so_theo_doi_suc_khoe(madongvat);
CREATE INDEX IF NOT EXISTS ix_foster_animal ON foster(madongvat);
CREATE INDEX IF NOT EXISTS ix_adoption_animal ON don_nhan_nuoi(madongvat);
CREATE INDEX IF NOT EXISTS ix_handover_animal ON ban_giao_nhan_nuoi(madongvat);
CREATE INDEX IF NOT EXISTS ix_followup_animal ON theo_doi_sau_nhan_nuoi(madongvat);
CREATE INDEX IF NOT EXISTS ix_care_animal ON phieu_cham_soc(madongvat);
CREATE INDEX IF NOT EXISTS ix_history_object ON lich_su(loaidoituong, madoituong);
COMMIT;
