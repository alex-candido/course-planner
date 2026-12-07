-- O campus é o espaço físico (ex.: Campus do Pici), não o município. Fortaleza é a cidade e CE o estado.
-- O curso ganha o perfil publicado no PPC/SISU (grau, modalidade e turno), e a matriz ganha a duração
-- em semestres. A carga horária total continua em curriculum.total_min_hours, porque é da matriz.
ALTER TABLE campus ADD COLUMN state   VARCHAR(2)  NOT NULL DEFAULT 'CE';
ALTER TABLE campus ADD COLUMN country VARCHAR(2)  NOT NULL DEFAULT 'BR';

-- O seed antigo chamava o campus de "Fortaleza". Corrige o registro existente da UFC.
UPDATE campus
SET slug = 'pici', name = 'Campus do Pici', city = 'Fortaleza', state = 'CE'
WHERE slug = 'fortaleza'
  AND institution_id = (SELECT id FROM institution WHERE slug = 'ufc');

ALTER TABLE campus ADD CONSTRAINT ck_campus_state CHECK (state ~ '^[A-Z]{2}$');
ALTER TABLE campus ADD CONSTRAINT ck_campus_country CHECK (country ~ '^[A-Z]{2}$');
COMMENT ON COLUMN campus.state IS 'UF do município do campus (ex.: CE)';
COMMENT ON COLUMN campus.country IS 'País do campus, ISO 3166-1 alfa-2 (ex.: BR)';

--   degree:   0 bacharelado, 1 licenciatura, 2 tecnólogo
--   modality: 0 presencial, 1 a distância, 2 semi-presencial
--   shift:    0 matutino, 1 vespertino, 2 noturno, 3 integral
ALTER TABLE course ADD COLUMN degree   SMALLINT NOT NULL DEFAULT 0;
ALTER TABLE course ADD COLUMN modality SMALLINT NOT NULL DEFAULT 0;
ALTER TABLE course ADD COLUMN shift    SMALLINT NOT NULL DEFAULT 3;

ALTER TABLE course ADD CONSTRAINT ck_course_degree CHECK (degree IN (0, 1, 2));
ALTER TABLE course ADD CONSTRAINT ck_course_modality CHECK (modality IN (0, 1, 2));
ALTER TABLE course ADD CONSTRAINT ck_course_shift CHECK (shift IN (0, 1, 2, 3));
COMMENT ON COLUMN course.degree IS '0 bacharelado, 1 licenciatura, 2 tecnólogo';
COMMENT ON COLUMN course.modality IS '0 presencial, 1 a distância, 2 semi-presencial';
COMMENT ON COLUMN course.shift IS '0 matutino, 1 vespertino, 2 noturno, 3 integral';

-- Duração da matriz em semestres: mínima, máxima e a padrão do PPC.
ALTER TABLE curriculum ADD COLUMN min_semesters      INTEGER NOT NULL DEFAULT 10;
ALTER TABLE curriculum ADD COLUMN max_semesters      INTEGER NOT NULL DEFAULT 15;
ALTER TABLE curriculum ADD COLUMN standard_semesters INTEGER NOT NULL DEFAULT 10;

-- A Elétrica 2023.1 admite integralização em 8 semestres, com padrão de 10.
UPDATE curriculum
SET min_semesters = 8
WHERE code = '2023.1'
  AND course_id IN (SELECT id FROM course WHERE slug = 'engenharia-eletrica');

ALTER TABLE curriculum ADD CONSTRAINT ck_curriculum_semesters CHECK (
    min_semesters > 0
    AND max_semesters >= min_semesters
    AND standard_semesters BETWEEN min_semesters AND max_semesters
);
COMMENT ON COLUMN curriculum.min_semesters IS 'Tempo mínimo de integralização em semestres';
COMMENT ON COLUMN curriculum.max_semesters IS 'Tempo máximo de integralização em semestres';
COMMENT ON COLUMN curriculum.standard_semesters IS 'Duração padrão do PPC em semestres';
