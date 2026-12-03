CREATE TABLE usuarios (
    id          UUID            NOT NULL,
    email       VARCHAR(150)    NOT NULL,
    senha_hash  VARCHAR(255)    NOT NULL,
    perfil      VARCHAR(20)     NOT NULL,
    cliente_id  UUID            NULL,
    ativo       BOOLEAN         NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_usuarios PRIMARY KEY (id),
    CONSTRAINT uk_usuarios_email UNIQUE (email),
    CONSTRAINT fk_usuarios_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id),
    CONSTRAINT ck_usuarios_perfil CHECK (perfil IN ('ADMIN', 'ANALISTA', 'CLIENTE'))
);

CREATE INDEX idx_usuarios_cliente_id ON usuarios (cliente_id);
