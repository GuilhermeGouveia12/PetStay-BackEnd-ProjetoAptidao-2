-- =========================================================
-- PetStay - script do banco (PostgreSQL)
-- Rodar conectado ao banco "petstay" (no DBeaver: SQL Editor > Executar script / Alt+X)
-- =========================================================

-- 1) Sequences (uma por tabela, incremento 1 = allocationSize = 1 no JPA)
CREATE SEQUENCE SEQ_TBL_PET START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE SEQ_TBL_RESERVA START WITH 1 INCREMENT BY 1;

-- 2) Tabela de pets (o tutor fica no próprio pet)
CREATE TABLE TBL_PET (
    SQ_PET             BIGINT       NOT NULL DEFAULT NEXTVAL('SEQ_TBL_PET'),
    TX_NOME            VARCHAR(60)  NOT NULL,
    TX_ESPECIE         VARCHAR(4)   NOT NULL,
    TX_PORTE           CHAR(1),
    DT_NASCIMENTO      DATE         NOT NULL,
    DT_VALIDADE_VACINA DATE         NOT NULL,
    TX_NOME_TUTOR      VARCHAR(100) NOT NULL,
    TX_TELEFONE_TUTOR  VARCHAR(11)  NOT NULL,
    CONSTRAINT PK_TBL_PET PRIMARY KEY (SQ_PET),
    CONSTRAINT CK_TBL_PET_ESPECIE CHECK (TX_ESPECIE IN ('CAO', 'GATO')),
    CONSTRAINT CK_TBL_PET_PORTE CHECK (
        (TX_ESPECIE = 'CAO'  AND TX_PORTE IN ('P', 'M', 'G')) OR
        (TX_ESPECIE = 'GATO' AND TX_PORTE IS NULL)
    )
);

-- 3) Tabela de reservas (cada reserva é de um único pet)
CREATE TABLE TBL_RESERVA (
    SQ_RESERVA      BIGINT        NOT NULL DEFAULT NEXTVAL('SEQ_TBL_RESERVA'),
    SQ_PET          BIGINT        NOT NULL,
    DT_CADASTRO     DATE          NOT NULL,
    DT_ENTRADA      DATE          NOT NULL,
    DT_SAIDA        DATE          NOT NULL,
    ST_BANHO        BOOLEAN       NOT NULL DEFAULT FALSE,
    ST_RESERVA      VARCHAR(9)    NOT NULL,
    VL_DIARIA       NUMERIC(10,2) NOT NULL,
    VL_DESCONTO     NUMERIC(10,2) NOT NULL DEFAULT 0,
    VL_BANHO        NUMERIC(10,2) NOT NULL DEFAULT 0,
    VL_TOTAL        NUMERIC(10,2) NOT NULL,
    VL_MULTA        NUMERIC(10,2),
    DT_CANCELAMENTO TIMESTAMP,
    CONSTRAINT PK_TBL_RESERVA PRIMARY KEY (SQ_RESERVA),
    CONSTRAINT FK_TBL_RESERVA_TBL_PET FOREIGN KEY (SQ_PET) REFERENCES TBL_PET (SQ_PET),
    CONSTRAINT CK_TBL_RESERVA_STATUS CHECK (ST_RESERVA IN ('AGENDADA', 'CANCELADA')),
    CONSTRAINT CK_TBL_RESERVA_DATAS CHECK (DT_SAIDA > DT_ENTRADA)
);

-- Índice que atende a consulta de sobreposição (pet + status + período)
CREATE INDEX IX_TBL_RESERVA_PET_STATUS ON TBL_RESERVA (SQ_PET, ST_RESERVA, DT_ENTRADA, DT_SAIDA);

-- 4) Dados de exemplo (opcional) - os mesmos pets do projeto modelo
INSERT INTO TBL_PET (TX_NOME, TX_ESPECIE, TX_PORTE, DT_NASCIMENTO, DT_VALIDADE_VACINA, TX_NOME_TUTOR, TX_TELEFONE_TUTOR) VALUES
    ('Bidu',   'CAO',  'M',  '2019-06-01', '2026-12-23', 'Diego Alves', '85991234567'),
    ('Mel',    'GATO', NULL, '2021-02-03', '2027-01-08', 'Carlos Lima', '8532231100'),
    ('Paçoca', 'CAO',  'P',  '2023-11-20', '2027-07-02', 'Bruna Rocha', '85988776655'),
    ('Thor',   'CAO',  'G',  '2020-08-14', '2027-04-13', 'Ana Souza',   '85999990000');
