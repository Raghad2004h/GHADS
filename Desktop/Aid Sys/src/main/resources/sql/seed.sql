INSERT INTO organization (name, type, contact_info)
VALUES ('Global Relief HQ', 'UN', 'relief@global.org');

INSERT INTO users (username, password, full_name, email, role, org_id)
VALUES ('admin', 'admin12345', 'System Administrator', 'admin@aid.org', 'ADMIN', NULL);


INSERT INTO users (username, password, full_name, email, role, org_id)
VALUES ('raghad', 'raghad12345', 'System coord', 'coord@aid.org', 'COORDINATOR', NULL);