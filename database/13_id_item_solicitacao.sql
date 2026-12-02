BEGIN;

-- Executar uma vez no banco criado pelos scripts originais do grupo.
-- O PostgreSQL gera um ID também para cada vínculo existente.
ALTER TABLE public.item_solicitacao
    ADD COLUMN id_item_solicitacao BIGINT GENERATED ALWAYS AS IDENTITY;

ALTER TABLE public.item_solicitacao
    DROP CONSTRAINT item_solicitacao_pkey,
    ADD CONSTRAINT item_solicitacao_pkey PRIMARY KEY (id_item_solicitacao),
    ADD CONSTRAINT uq_item_solicitacao_residuo UNIQUE (id_solicitacao, id_residuo);

GRANT USAGE ON SEQUENCE public.item_solicitacao_id_item_solicitacao_seq
    TO app_reciclo;
GRANT ALL PRIVILEGES ON SEQUENCE public.item_solicitacao_id_item_solicitacao_seq
    TO admin_reciclo;

COMMIT;
