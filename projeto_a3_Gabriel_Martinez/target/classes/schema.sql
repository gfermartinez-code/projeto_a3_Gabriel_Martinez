-- Execute com: psql -U gabrielmartinez -d gestao_projetos -f src/main/resources/schema.sql

CREATE TABLE IF NOT EXISTS usuario (
    id         BIGSERIAL PRIMARY KEY,
    nome       VARCHAR(150) NOT NULL,
    cpf        VARCHAR(14)  NOT NULL UNIQUE,
    email      VARCHAR(150) NOT NULL UNIQUE,
    cargo      VARCHAR(100),
    login      VARCHAR(50)  NOT NULL UNIQUE,
    senha      VARCHAR(255) NOT NULL,
    perfil     VARCHAR(20)  NOT NULL CHECK (perfil IN ('ADMINISTRADOR','GERENTE','COLABORADOR'))
);

CREATE TABLE IF NOT EXISTS projeto (
    id                BIGSERIAL PRIMARY KEY,
    nome              VARCHAR(150) NOT NULL,
    descricao         TEXT,
    data_inicio       DATE NOT NULL,
    data_fim_prevista DATE NOT NULL,
    status            VARCHAR(20) NOT NULL DEFAULT 'PLANEJADO'
                      CHECK (status IN ('PLANEJADO','EM_ANDAMENTO','CONCLUIDO','CANCELADO')),
    gerente_id        BIGINT NOT NULL,
    CONSTRAINT fk_projeto_gerente FOREIGN KEY (gerente_id) REFERENCES usuario(id)
);

CREATE TABLE IF NOT EXISTS equipe (
    id        BIGSERIAL PRIMARY KEY,
    nome      VARCHAR(150) NOT NULL,
    descricao TEXT
);

CREATE TABLE IF NOT EXISTS equipe_membro (
    equipe_id  BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    PRIMARY KEY (equipe_id, usuario_id),
    CONSTRAINT fk_em_equipe  FOREIGN KEY (equipe_id)  REFERENCES equipe(id)   ON DELETE CASCADE,
    CONSTRAINT fk_em_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id)  ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS equipe_projeto (
    equipe_id  BIGINT NOT NULL,
    projeto_id BIGINT NOT NULL,
    PRIMARY KEY (equipe_id, projeto_id),
    CONSTRAINT fk_ep_equipe  FOREIGN KEY (equipe_id)  REFERENCES equipe(id)   ON DELETE CASCADE,
    CONSTRAINT fk_ep_projeto FOREIGN KEY (projeto_id) REFERENCES projeto(id)  ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS tarefa (
    id             BIGSERIAL PRIMARY KEY,
    nome           VARCHAR(150) NOT NULL,
    descricao      TEXT,
    projeto_id     BIGINT NOT NULL,
    responsavel_id BIGINT,
    prazo          DATE NOT NULL,
    status         VARCHAR(20) NOT NULL DEFAULT 'PENDENTE'
                   CHECK (status IN ('PENDENTE','EM_ANDAMENTO','CONCLUIDA','ATRASADA')),
    CONSTRAINT fk_tarefa_projeto     FOREIGN KEY (projeto_id)     REFERENCES projeto(id)  ON DELETE CASCADE,
    CONSTRAINT fk_tarefa_responsavel FOREIGN KEY (responsavel_id) REFERENCES usuario(id)  ON DELETE SET NULL
);
