-- =========================================================================
-- CIDADAO CONSULTA - Projeto Integrador I - Etapa 4
-- Script de criacao e povoamento do banco de dados (MySQL Workbench)
--
-- Como usar:
--   1. Abra o MySQL Workbench e conecte-se ao seu servidor local.
--   2. Abra este arquivo (File > Open SQL Script...).
--   3. Execute o script inteiro (icone do raio / Ctrl+Shift+Enter).
--   4. Confira em ConexaoBD.java se USUARIO e SENHA batem com os do
--      seu servidor MySQL (por padrao: root / root).
-- =========================================================================

DROP DATABASE IF EXISTS cidadao_consulta;
CREATE DATABASE cidadao_consulta CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cidadao_consulta;

-- -------------------------------------------------------------------------
-- Tabela: usuario
-- Armazena os usuarios do sistema e seus perfis de acesso.
-- -------------------------------------------------------------------------
CREATE TABLE usuario (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    nome     VARCHAR(120) NOT NULL,
    login    VARCHAR(60)  NOT NULL UNIQUE,
    senha    VARCHAR(60)  NOT NULL,
    perfil   ENUM('ADMINISTRADOR', 'ENFERMEIRO', 'RECEPCIONISTA', 'AGENTE_SAUDE') NOT NULL,
    unidade  VARCHAR(120) NOT NULL,
    ativo    BOOLEAN      NOT NULL DEFAULT TRUE
);

-- -------------------------------------------------------------------------
-- Tabela: consulta
-- Cada linha representa uma guia/consulta encaminhada por uma unidade.
-- -------------------------------------------------------------------------
CREATE TABLE consulta (
    id                        INT AUTO_INCREMENT PRIMARY KEY,
    paciente                  VARCHAR(120) NOT NULL,
    unidade                   VARCHAR(120) NOT NULL,
    profissional_responsavel  VARCHAR(120) NOT NULL,
    data_solicitacao          DATE NOT NULL,
    status                    ENUM('SOLICITADA', 'EM_ANALISE', 'AUTORIZADA',
                                    'EM_TRANSPORTE', 'ENTREGUE', 'CANCELADA') NOT NULL
);

-- -------------------------------------------------------------------------
-- Tabela: movimentacao
-- Historico (linha do tempo) de cada consulta/guia.
-- -------------------------------------------------------------------------
CREATE TABLE movimentacao (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    consulta_id  INT NOT NULL,
    data_hora    DATETIME NOT NULL,
    status       ENUM('SOLICITADA', 'EM_ANALISE', 'AUTORIZADA',
                       'EM_TRANSPORTE', 'ENTREGUE', 'CANCELADA') NOT NULL,
    observacao   VARCHAR(255),
    responsavel  VARCHAR(120),
    CONSTRAINT fk_movimentacao_consulta
        FOREIGN KEY (consulta_id) REFERENCES consulta(id)
        ON DELETE CASCADE
);

-- -------------------------------------------------------------------------
-- Tabela: notificacao
-- Central de notificacoes internas exibida na tela 3.8.
-- -------------------------------------------------------------------------
CREATE TABLE notificacao (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    mensagem       VARCHAR(255) NOT NULL,
    setor_destino  VARCHAR(120) NOT NULL,
    data_hora      DATETIME NOT NULL,
    lida           BOOLEAN NOT NULL DEFAULT FALSE
);

-- =========================================================================
-- DADOS INICIAIS PARA TESTE
-- =========================================================================

-- ---- usuario ------------------------------------------------------------
-- (mesmos logins de teste usados nas etapas anteriores)
INSERT INTO usuario (nome, login, senha, perfil, unidade, ativo) VALUES
('Lucas Oliveira', 'admin',      'admin123', 'ADMINISTRADOR', 'Secretaria de Saúde',      TRUE),
('Marina Alves',   'enfermeira', 'enf123',   'ENFERMEIRO',    'UBS Central',              TRUE),
('Carla Souza',    'recepcao',   'rec123',   'RECEPCIONISTA', 'UBS Central',              TRUE),
('João Pereira',   'agente',     'agt123',   'AGENTE_SAUDE',  'UBS Jardim das Flores',    TRUE),
('Beatriz Lima',   'beatriz',    'beat123',  'RECEPCIONISTA', 'UBS Vila Nova',            FALSE);

-- ---- consulta -------------------------------------------------------------
INSERT INTO consulta (id, paciente, unidade, profissional_responsavel, data_solicitacao, status) VALUES
(1, 'Antônio Ferreira',  'UBS Central',            'Dra. Marina Alves', DATE_SUB(CURDATE(), INTERVAL 6 DAY),  'ENTREGUE'),
(2, 'Helena Martins',    'UBS Vila Nova',          'Dr. Ricardo Nunes', DATE_SUB(CURDATE(), INTERVAL 4 DAY),  'EM_TRANSPORTE'),
(3, 'Sebastião Rocha',   'UBS Jardim das Flores',  'Dra. Marina Alves', DATE_SUB(CURDATE(), INTERVAL 3 DAY),  'EM_ANALISE'),
(4, 'Cláudia Nogueira',  'UBS Central',            'Dr. Pedro Camargo', DATE_SUB(CURDATE(), INTERVAL 2 DAY),  'SOLICITADA'),
(5, 'Maria das Graças',  'UBS Vila Nova',          'Dra. Marina Alves', DATE_SUB(CURDATE(), INTERVAL 10 DAY), 'CANCELADA'),
(6, 'Roberto Dias',      'UBS Jardim das Flores',  'Dr. Ricardo Nunes', DATE_SUB(CURDATE(), INTERVAL 1 DAY),  'AUTORIZADA');

-- ---- movimentacao (historico de cada guia) -------------------------------
-- Guia 1 - Antônio Ferreira (ENTREGUE)
INSERT INTO movimentacao (consulta_id, data_hora, status, observacao, responsavel) VALUES
(1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '08:30:00'), 'SOLICITADA',    'Guia solicitada pela unidade.',              'Recepção'),
(1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '14:30:00'), 'EM_ANALISE',    'Guia em análise pela regulação.',            'Dra. Marina Alves'),
(1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '20:30:00'), 'AUTORIZADA',    'Guia autorizada para agendamento.',          'Dra. Marina Alves'),
(1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '02:30:00'), 'EM_TRANSPORTE', 'Encaminhada ao setor de transporte.',        'Dra. Marina Alves'),
(1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '08:30:00'), 'ENTREGUE',      'Entrega confirmada pelo agente de saúde.',   'Dra. Marina Alves');

-- Guia 2 - Helena Martins (EM_TRANSPORTE)
INSERT INTO movimentacao (consulta_id, data_hora, status, observacao, responsavel) VALUES
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '08:30:00'), 'SOLICITADA',    'Guia solicitada pela unidade.',              'Recepção'),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '14:30:00'), 'EM_ANALISE',    'Guia em análise pela regulação.',            'Dr. Ricardo Nunes'),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '20:30:00'), 'AUTORIZADA',    'Guia autorizada para agendamento.',          'Dr. Ricardo Nunes'),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '02:30:00'), 'EM_TRANSPORTE', 'Encaminhada ao setor de transporte.',        'Dr. Ricardo Nunes');

-- Guia 3 - Sebastião Rocha (EM_ANALISE)
INSERT INTO movimentacao (consulta_id, data_hora, status, observacao, responsavel) VALUES
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '08:30:00'), 'SOLICITADA', 'Guia solicitada pela unidade.',    'Recepção'),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '14:30:00'), 'EM_ANALISE', 'Guia em análise pela regulação.',  'Dra. Marina Alves');

-- Guia 4 - Cláudia Nogueira (SOLICITADA)
INSERT INTO movimentacao (consulta_id, data_hora, status, observacao, responsavel) VALUES
(4, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '08:30:00'), 'SOLICITADA', 'Guia solicitada pela unidade.', 'Recepção');

-- Guia 5 - Maria das Graças (CANCELADA)
INSERT INTO movimentacao (consulta_id, data_hora, status, observacao, responsavel) VALUES
(5, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 10 DAY), '08:30:00'), 'SOLICITADA', 'Guia solicitada pela unidade.',             'Recepção'),
(5, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 10 DAY), '11:30:00'), 'CANCELADA',  'Consulta cancelada a pedido do paciente.',  'Dra. Marina Alves');

-- Guia 6 - Roberto Dias (AUTORIZADA)
INSERT INTO movimentacao (consulta_id, data_hora, status, observacao, responsavel) VALUES
(6, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '08:30:00'), 'SOLICITADA', 'Guia solicitada pela unidade.',     'Recepção'),
(6, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '14:30:00'), 'EM_ANALISE', 'Guia em análise pela regulação.',   'Dr. Ricardo Nunes'),
(6, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '20:30:00'), 'AUTORIZADA', 'Guia autorizada para agendamento.', 'Dr. Ricardo Nunes');

-- ---- notificacao ----------------------------------------------------------
INSERT INTO notificacao (mensagem, setor_destino, data_hora, lida) VALUES
('Guia GUIA-0002 atualizada para "Em transporte".', 'Agente de Saúde', DATE_SUB(NOW(), INTERVAL 2 HOUR), FALSE),
('Guia GUIA-0004 registrada como "Solicitada".',     'Recepção',        DATE_SUB(NOW(), INTERVAL 5 HOUR), FALSE),
('Guia GUIA-0001 marcada como "Entregue".',          'Enfermagem',      DATE_SUB(NOW(), INTERVAL 1 DAY),  TRUE),
('Guia GUIA-0005 cancelada a pedido do paciente.',   'Recepção',        DATE_SUB(NOW(), INTERVAL 2 DAY),  TRUE);
