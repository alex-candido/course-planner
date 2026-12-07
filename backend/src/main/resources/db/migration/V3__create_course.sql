-- Curso de graduação, oferecido em um campus.

CREATE TABLE course (
    id        BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    campus_id BIGINT       NOT NULL REFERENCES campus (id),
    slug      VARCHAR(80)  NOT NULL,
    name      VARCHAR(150) NOT NULL,
    icon      VARCHAR(50)  NOT NULL DEFAULT 'graduation-cap',
    color     VARCHAR(7),
    degree    SMALLINT     NOT NULL,
    modality  SMALLINT     NOT NULL,
    shift     SMALLINT     NOT NULL,
    CONSTRAINT uq_course_slug UNIQUE (campus_id, slug),
    CONSTRAINT ck_course_slug CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    CONSTRAINT ck_course_color CHECK (color ~ '^#[0-9a-f]{6}$'),
    CONSTRAINT ck_course_degree CHECK (degree IN (0, 1, 2)),
    CONSTRAINT ck_course_modality CHECK (modality IN (0, 1, 2)),
    CONSTRAINT ck_course_shift CHECK (shift IN (0, 1, 2, 3))
);
COMMENT ON COLUMN course.icon IS 'Nome de um ícone do Lucide';
COMMENT ON COLUMN course.color IS 'Cor do curso, ex.: #1f5fbf';
COMMENT ON COLUMN course.degree IS '0 bacharelado, 1 licenciatura, 2 tecnólogo';
COMMENT ON COLUMN course.modality IS '0 presencial, 1 a distância, 2 semi-presencial';
COMMENT ON COLUMN course.shift IS '0 matutino, 1 vespertino, 2 noturno, 3 integral';
