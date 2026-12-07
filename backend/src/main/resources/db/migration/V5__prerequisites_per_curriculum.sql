-- O pré-requisito depende da estrutura curricular: a mesma cadeira tem pré-requisitos diferentes em
-- cada curso (ex.: CB0707 exige CB0705 em Eng. Comp. 2024.1 e TL0018 em Eng. Elétrica 2023.1).
-- Ele passa da cadeira (curricular_component) para o item da matriz (curriculum_component), como a
-- natureza e o semestre. A equivalência continua na cadeira: na UFC ela é da disciplina.
CREATE TABLE curriculum_component_prerequisite (
    curriculum_component_id BIGINT NOT NULL REFERENCES curriculum_component (id),
    prerequisite_id         BIGINT NOT NULL REFERENCES curricular_component (id),
    CONSTRAINT pk_curriculum_component_prerequisite PRIMARY KEY (curriculum_component_id, prerequisite_id)
);

CREATE INDEX ix_curriculum_component_prerequisite_prerequisite
    ON curriculum_component_prerequisite (prerequisite_id);

-- Bancos que já tinham dados: o pré-requisito da cadeira passa a valer em cada matriz que a inclui.
INSERT INTO curriculum_component_prerequisite (curriculum_component_id, prerequisite_id)
SELECT item.id, cp.prerequisite_id
FROM component_prerequisite cp
JOIN curriculum_component item ON item.component_id = cp.component_id;

DROP TABLE component_prerequisite;
