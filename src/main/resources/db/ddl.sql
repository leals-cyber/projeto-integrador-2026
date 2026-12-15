-- =============================================================================
-- Sist_interno_lab — Script DDL (MySQL 8+)
-- Alinhado ao Diagrama de Classes da Entrega 2 e às entidades JPA do projeto
-- =============================================================================

CREATE DATABASE IF NOT EXISTS sist_interno_lab
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE sist_interno_lab;

-- 1. Paciente
CREATE TABLE paciente (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    nome            VARCHAR(150) NOT NULL,
    cpf             VARCHAR(11)  NULL,
    data_nascimento DATE         NULL,
    CONSTRAINT pk_paciente PRIMARY KEY (id),
    CONSTRAINT uk_paciente_cpf UNIQUE (cpf)
) ENGINE=InnoDB;

-- 2. Usuário (Recepcionista, Técnico, Farmacêutico/Biomédico)
CREATE TABLE usuario (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    nome      VARCHAR(100) NOT NULL,
    matricula VARCHAR(20)  NOT NULL,
    perfil    ENUM('RECEPCIONISTA','TECNICO','FARMACEUTICO_BIOMEDICO') NOT NULL,
    CONSTRAINT pk_usuario PRIMARY KEY (id),
    CONSTRAINT uk_usuario_matricula UNIQUE (matricula)
) ENGINE=InnoDB;

-- 3. Setor (dependências físicas/lógicas do laboratório)
CREATE TABLE setor (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    nome_setor VARCHAR(80)  NOT NULL,
    descricao  VARCHAR(200) NULL,
    ativo      BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_setor PRIMARY KEY (id),
    CONSTRAINT uk_setor_nome UNIQUE (nome_setor)
) ENGINE=InnoDB;

-- 4. Amostra
CREATE TABLE amostra (
    id                   BIGINT      NOT NULL AUTO_INCREMENT,
    codigo_identificador VARCHAR(30) NOT NULL,
    tipo_material        VARCHAR(80) NOT NULL,
    status_atual         ENUM('COLETADA','EM_PROCESSAMENTO','EM_ANALISE','CONCLUIDA','RESERVA','DESCARTADA') NOT NULL DEFAULT 'COLETADA',
    data_coleta          DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    paciente_id          BIGINT      NOT NULL,
    setor_atual_id       BIGINT      NOT NULL,
    cadastrado_por_id    BIGINT      NOT NULL,
    CONSTRAINT pk_amostra PRIMARY KEY (id),
    CONSTRAINT uk_amostra_codigo UNIQUE (codigo_identificador),
    CONSTRAINT fk_amostra_paciente       FOREIGN KEY (paciente_id)       REFERENCES paciente (id),
    CONSTRAINT fk_amostra_setor_atual    FOREIGN KEY (setor_atual_id)    REFERENCES setor (id),
    CONSTRAINT fk_amostra_cadastrado_por FOREIGN KEY (cadastrado_por_id) REFERENCES usuario (id)
) ENGINE=InnoDB;

-- 5. Movimentação (auditoria: amostra 1..* movimentações; setor 1..0*; usuário 1..0*)
CREATE TABLE movimentacao (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    amostra_id      BIGINT       NOT NULL,
    setor_id        BIGINT       NOT NULL,
    usuario_id      BIGINT       NOT NULL,
    data_hora       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status_anterior ENUM('COLETADA','EM_PROCESSAMENTO','EM_ANALISE','CONCLUIDA','RESERVA','DESCARTADA') NULL,
    status_novo     ENUM('COLETADA','EM_PROCESSAMENTO','EM_ANALISE','CONCLUIDA','RESERVA','DESCARTADA') NOT NULL,
    observacao      VARCHAR(500) NULL,
    CONSTRAINT pk_movimentacao PRIMARY KEY (id),
    CONSTRAINT fk_mov_amostra FOREIGN KEY (amostra_id) REFERENCES amostra (id),
    CONSTRAINT fk_mov_setor   FOREIGN KEY (setor_id)   REFERENCES setor (id),
    CONSTRAINT fk_mov_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
) ENGINE=InnoDB;

-- 6. Descarte (amostra 1..0..1 descarte; usuário 1..0* descartes)
CREATE TABLE descarte (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    amostra_id    BIGINT       NOT NULL,
    usuario_id    BIGINT       NOT NULL,
    motivo        VARCHAR(300) NOT NULL,
    data_descarte DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_descarte PRIMARY KEY (id),
    CONSTRAINT uk_descarte_amostra UNIQUE (amostra_id),
    CONSTRAINT fk_descarte_amostra FOREIGN KEY (amostra_id) REFERENCES amostra (id),
    CONSTRAINT fk_descarte_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
) ENGINE=InnoDB;

-- Índices auxiliares para consultas de rastreabilidade (UC03)
CREATE INDEX idx_amostra_paciente ON amostra (paciente_id);
CREATE INDEX idx_amostra_status   ON amostra (status_atual);
CREATE INDEX idx_mov_amostra_data ON movimentacao (amostra_id, data_hora);
