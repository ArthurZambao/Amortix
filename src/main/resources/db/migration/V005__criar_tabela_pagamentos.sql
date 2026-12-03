CREATE TABLE pagamentos (
    id                  UUID            NOT NULL,
    parcela_id          UUID            NOT NULL,
    valor               NUMERIC(19, 2)  NOT NULL,
    tipo                VARCHAR(20)     NOT NULL,
    data_pagamento      TIMESTAMP       NOT NULL,
    chave_idempotencia  VARCHAR(100)    NOT NULL,
    criado_em           TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_pagamentos PRIMARY KEY (id),
    CONSTRAINT fk_pagamentos_parcela FOREIGN KEY (parcela_id) REFERENCES parcelas (id),
    CONSTRAINT uk_pagamentos_chave_idempotencia UNIQUE (chave_idempotencia),
    CONSTRAINT ck_pagamentos_valor CHECK (valor > 0),
    CONSTRAINT ck_pagamentos_tipo CHECK (tipo IN ('TOTAL', 'PARCIAL', 'ANTECIPADO'))
);

CREATE INDEX idx_pagamentos_parcela_id ON pagamentos (parcela_id);
