-- Campus: o espaço físico onde a instituição oferece cursos (ex.: Pici).

CREATE TABLE campus (
    id             BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    institution_id BIGINT       NOT NULL REFERENCES institution (id),
    slug           VARCHAR(40)  NOT NULL,
    name           VARCHAR(100) NOT NULL,
    city           VARCHAR(100) NOT NULL,
    state          VARCHAR(2)   NOT NULL,
    country        VARCHAR(2)   NOT NULL,
    CONSTRAINT uq_campus_slug UNIQUE (institution_id, slug),
    CONSTRAINT ck_campus_slug CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    CONSTRAINT ck_campus_state CHECK (state ~ '^[A-Z]{2}$'),
    CONSTRAINT ck_campus_country CHECK (country ~ '^[A-Z]{2}$')
);
COMMENT ON COLUMN campus.state IS 'UF do município do campus (ex.: CE)';
COMMENT ON COLUMN campus.country IS 'País do campus, ISO 3166-1 alfa-2 (ex.: BR)';
