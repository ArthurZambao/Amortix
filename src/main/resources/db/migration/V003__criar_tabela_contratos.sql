CREATE TABLE contratos (
    id                      UUID            NOT NULL,
    cliente_id              UUID            NOT NULL,
    valor_contratado        NUMERIC(19, 2)  NOT NULL,
    taxa_mensal             NUMERIC(9, 6)   NOT NULL,
    prazo_em_meses          INTEGER         NOT NULL,
    sistema_amortizacao     VARCHAR(10)     NOT NULL,
    saldo_devedor           NUMERIC(19, 2)  NOT NULL,
    situacao                VARCHAR(20)     NOT NULL,
    data_contratacao        DATE            NOT NULL,
    versao                  BIGINT          NOT NULL DEFAULT 0,
    criado_em               TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em           TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_contratos PRIMARY KEY (id),
    CONSTRAINT fk_contratos_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id),
    CONSTRAINT ck_contratos_valor CHECK (valor_contratado > 0),
    CONSTRAINT ck_contratos_prazo CHECK (prazo_em_meses > 0),
    CONSTRAINT ck_contratos_sistema CHECK (sistema_amortizacao IN ('SAC', 'PRICE')),
    CONSTRAINT ck_contratos_situacao CHECK (situacao IN ('ATIVO', 'INADIMPLENTE', 'QUITADO', 'CANCELADO', 'RENEGOCIADO'))
);

CREATE INDEX idx_contratos_cliente_id ON contratos (cliente_id);
CREATE INDEX idx_contratos_situacao ON contratos (situacao);
