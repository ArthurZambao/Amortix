-- senha: admin123 (BCrypt)
INSERT INTO usuarios (id, email, senha_hash, perfil, cliente_id, ativo)
VALUES (
    '11111111-1111-1111-1111-111111111111',
    'admin@financiamento.local',
    '$2a$10$u.EvJkxanhmbooj4RnJu3OHFiy9UUTsgyUu9EIJtOb8Hf1tp47g9K',
    'ADMIN',
    NULL,
    TRUE
);
