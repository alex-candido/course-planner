-- Item da matriz: a cadeira dentro de uma estrutura curricular, com natureza, semestre e pré-requisitos.

CREATE TABLE curriculum_component (
    id             BIGINT   GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    curriculum_id  BIGINT   NOT NULL REFERENCES curriculum (id),
    component_id   BIGINT   NOT NULL REFERENCES curricular_component (id),
    nature         SMALLINT NOT NULL,
    suggested_term INTEGER,
    CONSTRAINT uq_curriculum_component UNIQUE (curriculum_id, component_id),
    CONSTRAINT ck_curriculum_component_nature CHECK (nature IN (0, 1)),
    CONSTRAINT ck_curriculum_component_term CHECK (suggested_term IS NULL OR suggested_term > 0)
);
COMMENT ON COLUMN curriculum_component.nature IS '0 obrigatória, 1 optativa';
COMMENT ON COLUMN curriculum_component.suggested_term IS 'Semestre sugerido; vazio = optativa sem semestre';

CREATE TABLE curriculum_component_prerequisite (
    curriculum_component_id BIGINT NOT NULL REFERENCES curriculum_component (id),
    prerequisite_id         BIGINT NOT NULL REFERENCES curricular_component (id),
    CONSTRAINT pk_curriculum_component_prerequisite PRIMARY KEY (curriculum_component_id, prerequisite_id)
);

CREATE INDEX ix_curriculum_component_curriculum ON curriculum_component (curriculum_id);
CREATE INDEX ix_curriculum_component_prerequisite_prerequisite ON curriculum_component_prerequisite (prerequisite_id);
