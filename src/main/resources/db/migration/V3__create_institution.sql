-- Instituição de ensino (ex.: UFC). Cada curso pertence a uma instituição, e o slug do curso
-- passa a ser único só dentro dela (duas universidades podem ter "engenharia-de-computacao").
CREATE TABLE institution (
    id       BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    slug     VARCHAR(40)  NOT NULL,
    acronym  VARCHAR(20)  NOT NULL,
    name     VARCHAR(150) NOT NULL,
    CONSTRAINT uq_institution_slug UNIQUE (slug),
    CONSTRAINT ck_institution_slug CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$')
);

ALTER TABLE course ADD COLUMN institution_id BIGINT REFERENCES institution (id);

-- Bancos que já tinham cursos (todos do seed da UFC) passam a apontar para a UFC.
INSERT INTO institution (slug, acronym, name)
SELECT 'ufc', 'UFC', 'Universidade Federal do Ceará' WHERE EXISTS (SELECT 1 FROM course);
UPDATE course SET institution_id = (SELECT id FROM institution WHERE slug = 'ufc');

ALTER TABLE course ALTER COLUMN institution_id SET NOT NULL;
ALTER TABLE course DROP CONSTRAINT uq_course_slug;
ALTER TABLE course ADD CONSTRAINT uq_course_slug UNIQUE (institution_id, slug);
