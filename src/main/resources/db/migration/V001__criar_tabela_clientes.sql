CREATE TABLE clientes (
    id              UUID            NOT NULL,
    nome            VARCHAR(150)    NOT NULL,
    cpf             VARCHAR(11)     NOT NULL,
    email           VARCHAR(150)    NOT NULL,
    data_nascimento DATE            NOT NULL,
    criado_em       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_clientes PRIMARY KEY (id),
    CONSTRAINT uk_clientes_cpf UNIQUE (cpf),
    CONSTRAINT uk_clientes_email UNIQUE (email)
);

CREATE INDEX idx_clientes_nome ON clientes (nome);
