-- Operadores novos são vinculados por meio da API de gestão de usuários.
ALTER TABLE reciclo.usuario
    ADD COLUMN id_ponto BIGINT REFERENCES reciclo.ponto_coleta (id_ponto),
    ADD CONSTRAINT usuario_ponto_apenas_operador_check
        CHECK (id_ponto IS NULL OR tipo = 'OPERADOR');

CREATE INDEX usuario_ponto_idx ON reciclo.usuario (id_ponto);
