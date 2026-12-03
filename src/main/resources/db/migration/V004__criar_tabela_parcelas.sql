CREATE TABLE parcelas (
    id                  UUID            NOT NULL,
    contrato_id         UUID            NOT NULL,
    numero              INTEGER         NOT NULL,
    data_vencimento     DATE            NOT NULL,
    valor_principal     NUMERIC(19, 2)  NOT NULL,
    valor_juros         NUMERIC(19, 2)  NOT NULL,
    valor_total         NUMERIC(19, 2)  NOT NULL,
    valor_pago          NUMERIC(19, 2)  NOT NULL DEFAULT 0,
    valor_multa         NUMERIC(19, 2)  NOT NULL DEFAULT 0,
    valor_juros_mora    NUMERIC(19, 2)  NOT NULL DEFAULT 0,
    situacao            VARCHAR(20)     NOT NULL,
    data_pagamento      DATE            NULL,
    versao              BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT pk_parcelas PRIMARY KEY (id),
    CONSTRAINT fk_parcelas_contrato FOREIGN KEY (contrato_id) REFERENCES contratos (id),
    CONSTRAINT uk_parcelas_contrato_numero UNIQUE (contrato_id, numero),
    CONSTRAINT ck_parcelas_situacao CHECK (situacao IN ('PENDENTE', 'PAGA', 'ATRASADA'))
);

CREATE INDEX idx_parcelas_contrato_id ON parcelas (contrato_id);
CREATE INDEX idx_parcelas_situacao_vencimento ON parcelas (situacao, data_vencimento);
