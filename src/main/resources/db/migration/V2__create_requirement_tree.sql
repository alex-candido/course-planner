-- Requisitos como árvore no banco, no lugar do texto "( CK0211 E CK0181 )" (padrão Composite).
-- Cada nó é uma linha: uma cadeira exigida (folha) ou um grupo "E"/"OU" com filhos.
--   kind: 0 cadeira (folha, com code), 1 "E" (todos os filhos), 2 "OU" (pelo menos um filho)
-- O code da folha não tem chave estrangeira: as equivalências citam cadeiras antigas ou de outros
-- cursos, que não estão no catálogo.
CREATE TABLE requirement (
    id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    kind      INTEGER     NOT NULL,
    parent_id BIGINT      REFERENCES requirement (id),
    code      VARCHAR(20),
    CONSTRAINT ck_requirement_kind CHECK (
        (kind = 0 AND code IS NOT NULL)
        OR (kind IN (1, 2) AND code IS NULL))
);

CREATE INDEX ix_requirement_parent ON requirement (parent_id);
CREATE INDEX ix_requirement_code ON requirement (code);

-- A cadeira aponta para a raiz de cada árvore (nula quando não há requisito).
-- As expressões em texto saem: o seed carrega as árvores. Uma base local criada antes desta
-- migration perde os requisitos e deve ser recriada (docker compose down -v).
ALTER TABLE curricular_component
    DROP COLUMN prerequisites,
    DROP COLUMN equivalences,
    ADD COLUMN prerequisite_id BIGINT REFERENCES requirement (id),
    ADD COLUMN equivalence_id  BIGINT REFERENCES requirement (id),
    ADD CONSTRAINT uq_curricular_component_prerequisite UNIQUE (prerequisite_id),
    ADD CONSTRAINT uq_curricular_component_equivalence UNIQUE (equivalence_id);
