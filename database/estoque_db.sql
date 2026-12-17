-- =====================================================
-- Sistema de Controle de Estoque - Script físico (MySQL 8)
-- Execute este arquivo ANTES de subir a aplicação.
-- =====================================================
CREATE DATABASE IF NOT EXISTS estoque_db
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE estoque_db;

-- -----------------------------------------------------
-- usuarios
-- (senha guarda o hash BCrypt, que tem 60 caracteres)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS usuarios (
  id_usuario BIGINT       NOT NULL AUTO_INCREMENT,
  nome       VARCHAR(100) NOT NULL,
  login      VARCHAR(50)  NOT NULL,
  senha      VARCHAR(100) NOT NULL,
  PRIMARY KEY (id_usuario),
  CONSTRAINT uk_usuarios_login UNIQUE (login)
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- categorias
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS categorias (
  id_categoria BIGINT       NOT NULL AUTO_INCREMENT,
  nome         VARCHAR(100) NOT NULL,
  descricao    VARCHAR(255) NULL,
  PRIMARY KEY (id_categoria)
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- produtos
-- ON DELETE RESTRICT: o banco também impede apagar uma
-- categoria/usuário que ainda tenha produtos (RF03).
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS produtos (
  id_produto   BIGINT         NOT NULL AUTO_INCREMENT,
  nome         VARCHAR(100)   NOT NULL,
  quantidade   INT            NOT NULL DEFAULT 0,
  preco        DECIMAL(10,2)  NOT NULL,
  id_categoria BIGINT         NOT NULL,
  id_usuario   BIGINT         NOT NULL,
  PRIMARY KEY (id_produto),
  CONSTRAINT ck_produtos_quantidade CHECK (quantidade >= 0),
  CONSTRAINT ck_produtos_preco      CHECK (preco >= 0),
  CONSTRAINT fk_produtos_categoria FOREIGN KEY (id_categoria)
    REFERENCES categorias (id_categoria) ON DELETE RESTRICT,
  CONSTRAINT fk_produtos_usuario FOREIGN KEY (id_usuario)
    REFERENCES usuarios (id_usuario) ON DELETE RESTRICT
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- movimentacoes
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS movimentacoes (
  id_movimentacao BIGINT      NOT NULL AUTO_INCREMENT,
  tipo            VARCHAR(10) NOT NULL,
  quantidade      INT         NOT NULL,
  data_hora       DATETIME(6) NOT NULL,
  id_produto      BIGINT      NOT NULL,
  id_usuario      BIGINT      NOT NULL,
  PRIMARY KEY (id_movimentacao),
  INDEX idx_mov_data_hora (data_hora), -- acelera o histórico (ORDER BY data_hora DESC)
  CONSTRAINT ck_mov_tipo       CHECK (tipo IN ('ENTRADA', 'SAIDA')),
  CONSTRAINT ck_mov_quantidade CHECK (quantidade > 0),
  CONSTRAINT fk_mov_produto FOREIGN KEY (id_produto)
    REFERENCES produtos (id_produto) ON DELETE RESTRICT,
  CONSTRAINT fk_mov_usuario FOREIGN KEY (id_usuario)
    REFERENCES usuarios (id_usuario) ON DELETE RESTRICT
) ENGINE = InnoDB;
