-- Apply to the auth database. Assign this role only to verified HPA staff.
INSERT INTO roles (id, name)
VALUES ('00000000-0000-4000-8000-000000000004', 'ROLE_HPA_STAFF')
ON CONFLICT (name) DO NOTHING;
