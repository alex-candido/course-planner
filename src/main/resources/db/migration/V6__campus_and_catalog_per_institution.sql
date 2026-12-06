-- Várias instituições, cada uma com vários campi e vários cursos (ex.: Medicina na UFC Fortaleza, na
-- UFC Sobral e na UFRJ).
--   campus: onde a instituição oferece o curso, como o campus da API do SISU (nome e município). O
--   curso passa a pertencer ao campus, e o slug do curso é único dentro dele.
--   catálogo: cada instituição tem os seus códigos de cadeira; o código é único por instituição.
CREATE TABLE campus (
    id             BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    institution_id BIGINT       NOT NULL REFERENCES institution (id),
    slug           VARCHAR(40)  NOT NULL,
    name           VARCHAR(100) NOT NULL,
    city           VARCHAR(100) NOT NULL,
    CONSTRAINT uq_campus_slug UNIQUE (institution_id, slug),
    CONSTRAINT ck_campus_slug CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$')
);

-- Bancos que já tinham cursos (todos da UFC, em Fortaleza): criam o campus e apontam para ele.
INSERT INTO campus (institution_id, slug, name, city)
SELECT DISTINCT institution_id, 'fortaleza', 'Fortaleza', 'Fortaleza' FROM course;

ALTER TABLE course ADD COLUMN campus_id BIGINT REFERENCES campus (id);
UPDATE course SET campus_id = (
    SELECT l.id FROM campus l WHERE l.institution_id = course.institution_id AND l.slug = 'fortaleza');
ALTER TABLE course ALTER COLUMN campus_id SET NOT NULL;
ALTER TABLE course DROP CONSTRAINT uq_course_slug;
ALTER TABLE course ADD CONSTRAINT uq_course_slug UNIQUE (campus_id, slug);
ALTER TABLE course DROP COLUMN institution_id;

-- Catálogo por instituição: as cadeiras que já existiam são da única instituição do seed (UFC).
ALTER TABLE curricular_component ADD COLUMN institution_id BIGINT REFERENCES institution (id);
UPDATE curricular_component SET institution_id = (SELECT min(id) FROM institution);
ALTER TABLE curricular_component ALTER COLUMN institution_id SET NOT NULL;
ALTER TABLE curricular_component DROP CONSTRAINT uq_curricular_component_code;
ALTER TABLE curricular_component ADD CONSTRAINT uq_curricular_component_code UNIQUE (institution_id, code);
