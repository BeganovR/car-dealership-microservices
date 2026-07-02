--liquibase formatted sql

--changeset beganovr:03-fix-drive-enum-values
UPDATE cars SET drive = 'FRONT_WHEEL' WHERE drive = 'FRONT';
UPDATE cars SET drive = 'REAR_WHEEL' WHERE drive = 'REAR';
UPDATE cars SET drive = 'ALL_WHEEL' WHERE drive = 'ALL';

--changeset beganovr:03-fix-transmission-enum-values
UPDATE cars SET transmission_type = 'MANUAL' WHERE transmission_type = 'MECHANICAL';
