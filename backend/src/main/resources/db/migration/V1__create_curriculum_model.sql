-- Modelo do Planejador de Curso: curso, estrutura curricular, componentes e trilhas.
-- Tudo aqui é dado de referência (vem do seed). O que o aluno marca não é salvo.

-- O curso de graduação (ex.: Engenharia de Computação).
CREATE TABLE course (
    id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    slug  VARCHAR(80)  NOT NULL,
    name  VARCHAR(150) NOT NULL,
    icon  VARCHAR(50)  NOT NULL DEFAULT 'graduation-cap',  -- nome de um ícone do Lucide
    color VARCHAR(7),                                       -- cor do curso, ex.: #1f5fbf
    CONSTRAINT uq_course_slug UNIQUE (slug),
    CONSTRAINT ck_course_slug CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    CONSTRAINT ck_course_color CHECK (color ~ '^#[0-9a-f]{6}$')
);

-- Uma versão da matriz do curso (ex.: 2024.1), com as regras de formatura dela.
CREATE TABLE curriculum (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_id          BIGINT      NOT NULL REFERENCES course (id),
    code               VARCHAR(20) NOT NULL,
    current            BOOLEAN     NOT NULL DEFAULT FALSE,  -- a vigente para quem entra hoje
    total_min_hours    INTEGER     NOT NULL,
    mandatory_hours    INTEGER     NOT NULL,
    elective_min_hours INTEGER     NOT NULL,
    activity_hours     INTEGER     NOT NULL,
    min_hours_per_term INTEGER     NOT NULL,
    max_hours_per_term INTEGER     NOT NULL,
    CONSTRAINT uq_curriculum_code UNIQUE (course_id, code),
    CONSTRAINT ck_curriculum_hours CHECK (total_min_hours > 0 AND mandatory_hours >= 0
        AND elective_min_hours >= 0 AND activity_hours >= 0),
    CONSTRAINT ck_curriculum_term_hours CHECK (min_hours_per_term > 0
        AND max_hours_per_term >= min_hours_per_term)
);

-- O componente curricular: disciplina ou atividade (herança SINGLE_TABLE, coluna "kind").
-- Os enums são gravados como número fixo, declarado no enum Java (como o enum do Rails):
--   kind:          0 disciplina, 1 atividade
--   activity_type: 0 TCC, 1 estágio, 2 complementares, 3 extensão
-- Pré-requisitos e equivalências ficam como expressão, do jeito que a UFC publica:
-- "( CK0211 E CK0181 )", "( TI0142 OU CK0112 OU SMD0017 )".
CREATE TABLE curricular_component (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    kind           INTEGER      NOT NULL,
    code           VARCHAR(20)  NOT NULL,
    name           VARCHAR(200) NOT NULL,
    workload_hours INTEGER      NOT NULL,
    activity_type  SMALLINT,
    prerequisites  VARCHAR(500),
    equivalences   VARCHAR(500),
    CONSTRAINT uq_curricular_component_code UNIQUE (code),
    CONSTRAINT ck_curricular_component_workload CHECK (workload_hours > 0),
    CONSTRAINT ck_curricular_component_kind CHECK (
        (kind = 0 AND activity_type IS NULL)
        OR (kind = 1 AND activity_type BETWEEN 0 AND 3))
);

-- O componente dentro de uma estrutura curricular (nature: 0 obrigatória, 1 optativa).
-- A natureza e o semestre são do currículo,
-- não do componente (a mesma disciplina pode ser obrigatória num curso e optativa em outro).
CREATE TABLE curriculum_component (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    curriculum_id  BIGINT      NOT NULL REFERENCES curriculum (id),
    component_id   BIGINT      NOT NULL REFERENCES curricular_component (id),
    nature         SMALLINT    NOT NULL,
    suggested_term INTEGER,
    CONSTRAINT uq_curriculum_component UNIQUE (curriculum_id, component_id),
    CONSTRAINT ck_curriculum_component_nature CHECK (nature IN (0, 1)),
    CONSTRAINT ck_curriculum_component_term CHECK (suggested_term IS NULL OR suggested_term > 0)
);

-- Trilha (ênfase): área de aprofundamento oferecida por uma estrutura curricular.
CREATE TABLE track (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    curriculum_id BIGINT       NOT NULL REFERENCES curriculum (id),
    slug          VARCHAR(80)  NOT NULL,
    name          VARCHAR(100) NOT NULL,
    description   VARCHAR(500),
    CONSTRAINT uq_track_slug UNIQUE (curriculum_id, slug),
    CONSTRAINT ck_track_slug CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$')
);

-- Os componentes que a trilha agrupa (o componente existe fora dela e pode estar em várias).
CREATE TABLE track_component (
    track_id     BIGINT NOT NULL REFERENCES track (id),
    component_id BIGINT NOT NULL REFERENCES curricular_component (id),
    PRIMARY KEY (track_id, component_id)
);

CREATE INDEX ix_curriculum_component_curriculum ON curriculum_component (curriculum_id);
CREATE INDEX ix_track_curriculum ON track (curriculum_id);
