-- Banco de dados do app GastoCerto
-- Execute este script no phpMyAdmin (aba SQL) ou no terminal do MySQL.

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS gastocerto
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE gastocerto;

DROP TABLE IF EXISTS transacoes;

CREATE TABLE transacoes (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  description     VARCHAR(120)   NOT NULL,
  amount          DECIMAL(10, 2) NOT NULL,
  date            DATETIME       NOT NULL,
  type            ENUM('INCOME', 'EXPENSE') NOT NULL,
  category        VARCHAR(50)    NOT NULL,
  observacao      VARCHAR(255)   NULL,
  forma_pagamento VARCHAR(30)    NOT NULL,
  INDEX idx_category (category)
) ENGINE = InnoDB;

INSERT INTO transacoes (description, amount, date, type, category, observacao, forma_pagamento) VALUES
('Salário',            3200.00, '2026-11-05 08:00:00', 'INCOME',  'Salário',     'Pagamento mensal',          'Pix'),
('Mercado',             120.50, '2026-11-06 14:30:00', 'EXPENSE', 'Alimentação', 'Compra do mês',             'Crédito'),
('Padaria',              18.90, '2026-11-07 07:45:00', 'EXPENSE', 'Alimentação', '',                          'Dinheiro'),
('Combustível',         150.00, '2026-11-08 18:10:00', 'EXPENSE', 'Transporte',  'Tanque cheio',              'Débito'),
('Aluguel',             900.00, '2026-11-10 09:00:00', 'EXPENSE', 'Moradia',     'Referente a novembro',      'Pix'),
('Farmácia',             42.30, '2026-11-11 19:20:00', 'EXPENSE', 'Saúde',       'Vitaminas',                 'Débito'),
('Cinema',               35.00, '2026-11-12 21:00:00', 'EXPENSE', 'Lazer',       'Sessão de sexta',           'Crédito'),
('Curso online',         79.90, '2026-11-12 10:00:00', 'EXPENSE', 'Educação',    'Mensalidade da plataforma', 'Crédito'),
('Venda de notebook',   650.00, '2026-11-13 16:00:00', 'INCOME',  'Outros',      'Notebook usado',            'Pix');
