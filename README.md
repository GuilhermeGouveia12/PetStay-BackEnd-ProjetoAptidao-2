# PetStay — API de reservas

API REST do sistema de reservas do **PetStay**, um hotel para cães e gatos.

**Tecnologias:** Java 21 · Spring Boot 3.5 · Spring Data JPA · Bean Validation · PostgreSQL

---

## Como rodar

1. **Crie o banco** no PostgreSQL (no DBeaver: botão direito em *Databases* > *Create New Database*):
   ```sql
   CREATE DATABASE petstay;
   ```
2. **Rode o script das tabelas** (seção abaixo) conectado ao banco `petstay`. No DBeaver: *SQL Editor* > colar o script > **Executar script (Alt+X)**.
3. **Defina a senha do banco** na variável de ambiente `DB_PASSWORD`
   (IntelliJ: Run > Edit Configurations > Environment variables > `DB_PASSWORD=sua_senha`).
   Usuário e URL ficam em `src/main/resources/application.properties`.
4. **Suba a API:**
   ```bash
   $env:DB_PASSWORD="sua_senha"   # PowerShell
   mvn spring-boot:run            # ou Run na configuração PetstayApplication do IntelliJ
   ```
   A API sobe em `http://localhost:8080`.
5. **Importe a collection** `postman/PetStay.postman_collection.json` no Postman.

> O Hibernate está com `ddl-auto=validate`: ele **não cria** tabelas, só confere se as entidades batem com o banco. Se faltar o script, a aplicação não sobe e diz qual tabela/coluna está faltando.

---

## Scripts do banco

O mesmo script está em [`database/script.sql`](database/script.sql).

```sql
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
```

> No PostgreSQL, nomes sem aspas viram minúsculas: no DBeaver as tabelas aparecem como `tbl_pet` e `tbl_reserva`. O Hibernate gera o SQL também sem aspas, então tudo bate.

### Modelo

```
TBL_PET (1) ──────< (N) TBL_RESERVA
SQ_PET (PK)              SQ_RESERVA (PK)
TX_NOME                  SQ_PET (FK)
TX_ESPECIE  CAO|GATO     DT_CADASTRO, DT_ENTRADA, DT_SAIDA
TX_PORTE    P|M|G        ST_BANHO, ST_RESERVA  AGENDADA|CANCELADA
DT_NASCIMENTO            VL_DIARIA, VL_DESCONTO, VL_BANHO, VL_TOTAL
DT_VALIDADE_VACINA       VL_MULTA, DT_CANCELAMENTO
TX_NOME_TUTOR, TX_TELEFONE_TUTOR
```

---

## Estrutura do projeto

```
src/main/java/br/com/petstay
├── controller   PetController, ReservaController        → recebem a requisição e devolvem ResponseEntity
├── service      PetService, ReservaService              → todas as regras de negócio
├── repository   PetRepository, ReservaRepository        → JpaRepository + @Query de sobreposição
├── model        PetEntity, ReservaEntity + enums        → entidades JPA (TBL_*, SQ_/TX_/DT_/ST_/VL_)
├── dto          *RequestDTO, *ResponseDTO               → o que entra e sai da API (com Bean Validation)
└── exceptions   ErrorResponse, DefaultExceptionHandler, GlobalDefaultExceptionHandler
```

---

## Endpoints

| Operação | Método | URL |
|---|---|---|
| Listar pets | GET | `/pets` |
| Consultar pet | GET | `/pets/{codPet}` |
| Cadastrar pet | POST | `/pets` |
| Editar pet | PUT | `/pets/{codPet}` |
| Excluir pet | DELETE | `/pets/{codPet}` |
| Listar reservas (filtro opcional) | GET | `/reservas` ou `/reservas?status=AGENDADA` / `CANCELADA` |
| Consultar reserva | GET | `/reservas/{codReserva}` |
| Cadastrar reserva | POST | `/reservas` |
| Editar reserva | PUT | `/reservas/{codReserva}` |
| Cancelar reserva | PATCH | `/reservas/{codReserva}/cancelamento` |

Datas no formato `AAAA-MM-DD`. Telefone só com números (10 ou 11 dígitos). Para gato, `porte` é ignorado (fica nulo).

### Exemplos

**Cadastrar pet** — `POST /pets` → `201 Created`
```json
{
  "nome": "Rex",
  "especie": "CAO",
  "porte": "M",
  "dataNascimento": "2022-05-10",
  "dataValidadeVacina": "2027-12-31",
  "nomeTutor": "Guilherme Mutta",
  "telefoneTutor": "85999998888"
}
```

**Cadastrar reserva** — `POST /reservas` → `201 Created`
```json
{
  "codPet": 4,
  "dataEntrada": "2027-03-10",
  "dataSaida": "2027-03-17",
  "banho": true
}
```
Resposta (Thor, cão G, 7 diárias com banho: 700,00 − 10% = 630,00 + 40,00):
```json
{
  "codReserva": 1,
  "pet": { "codPet": 4, "nome": "Thor", "especie": "CAO", "porte": "G", "...": "..." },
  "dataCadastro": "2026-12-14",
  "dataEntrada": "2027-03-10",
  "dataSaida": "2027-03-17",
  "quantidadeDiarias": 7,
  "banho": true,
  "valorDiaria": 100.00,
  "valorDesconto": 70.00,
  "valorBanho": 40.00,
  "valorTotal": 670.00,
  "status": "AGENDADA",
  "valorMulta": null
}
```

**Editar reserva** — `PUT /reservas/1` (mesmo corpo do cadastro) → `200 OK`, valores recalculados.

**Cancelar reserva** — `PATCH /reservas/1/cancelamento` (sem corpo) → `200 OK`, `status: CANCELADA` e `valorMulta` preenchido (`0.00` ou 1 diária).

**Excluir pet** — `DELETE /pets/5` → `204 No Content`.

### Formato de erro

```json
{
  "errorCode": null,
  "statusCode": 400,
  "userMessage": "O pet Thor já possui reserva agendada entre 10/03/2027 e 17/03/2027.",
  "developerMessage": null,
  "exceptionMessage": null,
  "details": []
}
```
Erro de validação de campos (400):
```json
{
  "errorCode": null,
  "statusCode": 400,
  "userMessage": "Verifique os campos informados.",
  "developerMessage": null,
  "exceptionMessage": null,
  "details": ["nome: deve ter de 2 a 60 caracteres.", "telefoneTutor: deve ter 10 ou 11 dígitos, somente números."]
}
```

---

## Regras de negócio (todas no service)

| Regra | Onde | Mensagem |
|---|---|---|
| Saída depois da entrada | `ReservaService.preencherReserva` | A data de saída deve ser posterior à data de entrada. |
| Entrada não anterior ao cadastro | idem | A entrada não pode ser anterior à data de cadastro da reserva (dd/mm/aaaa). |
| Máximo 30 diárias (noites) | idem | A estadia pode ter no máximo 30 diárias (informado: N). |
| Vacina válida até a saída | idem | A vacina do pet X vence em ..., antes da saída em .... |
| Sem sobreposição (no banco) | `ReservaRepository.buscarReservasSobrepostas` | O pet X já possui reserva agendada entre ... e .... |
| Preço | `ReservaService.calcularValores` | — |
| Cancelamento e multa | `ReservaService.cancelar` | Somente reservas agendadas podem ser canceladas. |
| Edição só de AGENDADA | `ReservaService.editar` | Somente reservas agendadas podem ser editadas. |
| Pet com reserva AGENDADA não é excluído | `PetService.excluir` | O pet X possui reserva agendada e não pode ser excluído. |
| Cão precisa de porte | `PetService.preencherPet` | Informe o porte do cão (P, M ou G). |
| Não encontrado (404) | `buscarPet` / `buscarReserva` | Pet não encontrado. / Reserva não encontrada. |
