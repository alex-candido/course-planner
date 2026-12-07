-- Trilha de interesse de uma estrutura curricular e as cadeiras que ela agrupa.

CREATE TABLE track (
    id            BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    curriculum_id BIGINT       NOT NULL REFERENCES curriculum (id),
    slug          VARCHAR(80)  NOT NULL,
    name          VARCHAR(100) NOT NULL,
    description   VARCHAR(500),
    CONSTRAINT uq_track_slug UNIQUE (curriculum_id, slug),
    CONSTRAINT ck_track_slug CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$')
);

CREATE TABLE track_component (
    track_id     BIGINT NOT NULL REFERENCES track (id),
    component_id BIGINT NOT NULL REFERENCES curricular_component (id),
    PRIMARY KEY (track_id, component_id)
);

CREATE INDEX ix_track_curriculum ON track (curriculum_id);
