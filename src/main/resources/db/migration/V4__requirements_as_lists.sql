-- Pré-requisitos e equivalências como listas (associações), no lugar da árvore genérica da V2.
-- Os dados da UFC nunca usam "OU" em pré-requisito nem misturam "E" e "OU": a árvore sobrava.
--   component_prerequisite: a cadeira exige outra do catálogo (todas as da lista).
--   component_equivalence: alternativas que substituem a cadeira. Linhas com o mesmo
--   alternative são exigidas juntas. O code não tem chave estrangeira: as equivalências citam
--   cadeiras antigas ou de outros cursos, que não estão no catálogo.
CREATE TABLE component_prerequisite (
    component_id    BIGINT NOT NULL REFERENCES curricular_component (id),
    prerequisite_id BIGINT NOT NULL REFERENCES curricular_component (id),
    CONSTRAINT pk_component_prerequisite PRIMARY KEY (component_id, prerequisite_id),
    CONSTRAINT ck_component_prerequisite_self CHECK (component_id <> prerequisite_id)
);

CREATE INDEX ix_component_prerequisite_prerequisite ON component_prerequisite (prerequisite_id);

CREATE TABLE component_equivalence (
    component_id BIGINT      NOT NULL REFERENCES curricular_component (id),
    alternative  INTEGER     NOT NULL,
    code         VARCHAR(20) NOT NULL,
    CONSTRAINT pk_component_equivalence PRIMARY KEY (component_id, alternative, code),
    CONSTRAINT ck_component_equivalence_alternative CHECK (alternative > 0)
);

-- Bancos que já tinham a árvore: as folhas de cada pré-requisito viram a lista.
WITH RECURSIVE prerequisite_node (component_id, node_id) AS (
    SELECT id, prerequisite_id FROM curricular_component WHERE prerequisite_id IS NOT NULL
    UNION ALL
    SELECT n.component_id, r.id
    FROM prerequisite_node n
    JOIN requirement r ON r.parent_id = n.node_id
)
INSERT INTO component_prerequisite (component_id, prerequisite_id)
SELECT DISTINCT n.component_id, c.id
FROM prerequisite_node n
JOIN requirement r ON r.id = n.node_id AND r.kind = 0
JOIN curricular_component c ON c.code = r.code
WHERE c.id <> n.component_id;

-- Equivalência: numa raiz "OU" (kind 2) cada filho é uma alternativa; numa raiz folha ou "E",
-- a árvore inteira é uma alternativa só.
WITH RECURSIVE equivalence_node (component_id, branch_id, node_id) AS (
    SELECT c.id, COALESCE(child.id, r.id), COALESCE(child.id, r.id)
    FROM curricular_component c
    JOIN requirement r ON r.id = c.equivalence_id
    LEFT JOIN requirement child ON r.kind = 2 AND child.parent_id = r.id
    UNION ALL
    SELECT n.component_id, n.branch_id, r.id
    FROM equivalence_node n
    JOIN requirement r ON r.parent_id = n.node_id
),
leaf AS (
    SELECT DISTINCT n.component_id, n.branch_id, r.code
    FROM equivalence_node n
    JOIN requirement r ON r.id = n.node_id AND r.kind = 0
)
INSERT INTO component_equivalence (component_id, alternative, code)
SELECT component_id, DENSE_RANK() OVER (PARTITION BY component_id ORDER BY branch_id), code
FROM leaf;

ALTER TABLE curricular_component
    DROP COLUMN prerequisite_id,
    DROP COLUMN equivalence_id;

DROP TABLE requirement;
