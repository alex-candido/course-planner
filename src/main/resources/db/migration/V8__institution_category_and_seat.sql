-- A instituição ganha a categoria administrativa e a organização acadêmica (como no Censo da Educação
-- Superior) e a cidade/UF da sede, para a busca e os grupos da página inicial.
--   category:     0 federal, 1 estadual, 2 municipal, 3 particular
--   organization: 0 universidade, 1 instituto federal, 2 centro universitário, 3 faculdade
ALTER TABLE institution ADD COLUMN category     SMALLINT     NOT NULL DEFAULT 0;
ALTER TABLE institution ADD COLUMN organization SMALLINT     NOT NULL DEFAULT 0;
ALTER TABLE institution ADD COLUMN city         VARCHAR(100) NOT NULL DEFAULT 'Fortaleza';
ALTER TABLE institution ADD COLUMN state        VARCHAR(2)   NOT NULL DEFAULT 'CE';

-- Os valores padrão só servem para a UFC, que já existia; daqui em diante cada instituição informa os seus.
ALTER TABLE institution ALTER COLUMN category DROP DEFAULT;
ALTER TABLE institution ALTER COLUMN organization DROP DEFAULT;
ALTER TABLE institution ALTER COLUMN city DROP DEFAULT;
ALTER TABLE institution ALTER COLUMN state DROP DEFAULT;

ALTER TABLE institution ADD CONSTRAINT ck_institution_category CHECK (category IN (0, 1, 2, 3));
ALTER TABLE institution ADD CONSTRAINT ck_institution_organization CHECK (organization IN (0, 1, 2, 3));
ALTER TABLE institution ADD CONSTRAINT ck_institution_state CHECK (state ~ '^[A-Z]{2}$');
COMMENT ON COLUMN institution.category IS '0 federal, 1 estadual, 2 municipal, 3 particular';
COMMENT ON COLUMN institution.organization IS '0 universidade, 1 instituto federal, 2 centro universitário, 3 faculdade';
COMMENT ON COLUMN institution.city IS 'Município da sede';
COMMENT ON COLUMN institution.state IS 'UF da sede (ex.: CE)';
