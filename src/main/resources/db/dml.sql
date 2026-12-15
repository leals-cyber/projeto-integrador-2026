-- =============================================================================
-- Sist_interno_lab — Script DML (MySQL 8+)
-- Povoamento inicial e dados de teste coerentes com o DDL e o modelo Java
-- =============================================================================

USE sist_interno_lab;

-- 1. Setores (o setor "Recepção" é o setor inicial usado no UC01)
INSERT INTO setor (nome_setor, descricao, ativo) VALUES
  ('Recepção',      'Recepção e triagem inicial das amostras', TRUE),
  ('Processamento', 'Preparo e processamento do material',      TRUE),
  ('Análise',       'Bancadas de análise laboratorial',         TRUE),
  ('Reserva',       'Armazenamento/reserva de amostras',        TRUE);

-- 2. Usuários
INSERT INTO usuario (nome, matricula, perfil) VALUES
  ('Ana Paula Souza',      'REC001', 'RECEPCIONISTA'),
  ('Carlos Eduardo Lima',  'TEC001', 'TECNICO'),
  ('Dr. Marcelo Ferreira', 'BIO001', 'FARMACEUTICO_BIOMEDICO');

-- 3. Pacientes
INSERT INTO paciente (nome, cpf, data_nascimento) VALUES
  ('Maria José da Silva',  '12345678901', '1985-04-12'),
  ('João Pedro Oliveira',  '98765432100', '1992-09-25'),
  ('Fernanda Costa Alves', '45678912302', '1978-11-03');

-- 4. Amostras
INSERT INTO amostra (codigo_identificador, tipo_material, status_atual, data_coleta, paciente_id, setor_atual_id, cadastrado_por_id) VALUES
  ('LAB-2026-0001', 'Sangue Total (EDTA)', 'EM_ANALISE', '2026-10-26 08:15:00', 1, 3, 1),
  ('LAB-2026-0002', 'Soro Bioquímico',     'CONCLUIDA',  '2026-10-26 08:40:00', 2, 3, 1),
  ('LAB-2026-0003', 'Urina Tipo I',        'DESCARTADA', '2026-10-26 09:05:00', 3, 1, 1);

-- 5. Movimentações (setor_id = setor em que a amostra ficou após o evento)
INSERT INTO movimentacao (amostra_id, setor_id, usuario_id, data_hora, status_anterior, status_novo, observacao) VALUES
  -- Amostra 1: Coletada -> Em Processamento -> Em Análise
  (1, 1, 1, '2026-10-26 08:15:00', NULL,               'COLETADA',         'Cadastro inicial da amostra'),
  (1, 2, 2, '2026-10-26 08:30:00', 'COLETADA',         'EM_PROCESSAMENTO', 'Encaminhada ao processamento'),
  (1, 3, 2, '2026-10-26 08:50:00', 'EM_PROCESSAMENTO', 'EM_ANALISE',       'Encaminhada para análise'),

  -- Amostra 2: Coletada -> Em Processamento -> Em Análise -> Concluída
  (2, 1, 1, '2026-10-26 08:40:00', NULL,               'COLETADA',         'Cadastro inicial da amostra'),
  (2, 2, 2, '2026-10-26 08:55:00', 'COLETADA',         'EM_PROCESSAMENTO', 'Encaminhada ao processamento'),
  (2, 3, 2, '2026-10-26 09:20:00', 'EM_PROCESSAMENTO', 'EM_ANALISE',       'Encaminhada para análise'),
  (2, 3, 3, '2026-10-26 10:10:00', 'EM_ANALISE',       'CONCLUIDA',        'Análise concluída'),

  -- Amostra 3: Coletada -> Descartada na Recepção
  (3, 1, 1, '2026-10-26 09:05:00', NULL,               'COLETADA',         'Cadastro inicial da amostra'),
  (3, 1, 2, '2026-10-26 09:12:00', 'COLETADA',         'DESCARTADA',       'Descartada por violação de recipiente');

-- 6. Descarte (somente amostras com status DESCARTADA)
INSERT INTO descarte (amostra_id, usuario_id, motivo, data_descarte) VALUES
  (3, 2, 'Recipiente avariado durante o transporte, risco de contaminação da amostra.', '2026-10-26 09:12:00');
