# FinTrack

Sistema de controle de finanças pessoais em Java, com interface gráfica (JavaFX), persistência em banco de dados (SQLite via JDBC) e testes automatizados (JUnit 5).

> A versão anterior, de console, está preservada na tag `v1-console`
> (`git checkout v1-console`).

## Funcionalidades

- Cadastrar receitas e despesas, com data escolhida em um calendário e observação opcional
- Editar e remover transações (com confirmação ao remover)
- Listar em tabela, com filtro por tipo (receita/despesa) e por mês
- Saldo atual sempre visível
- Transações mensais recorrentes (salário, assinaturas, aluguel): a cada mês o sistema gera automaticamente o lançamento real, sem duplicar e respeitando meses curtos (dia 31 vira o último dia de fevereiro, por exemplo)
- Tela de recorrências para consultar e remover regras (o histórico já gerado é mantido)
- Relatório com total de receitas, despesas, saldo e gráfico de pizza, por mês ou geral

## Tecnologias

| Conceito | Onde aparece |
|---|---|
| Generics | `Repositorio<T>`, `RepositorioGenerico<T>`, `DaoJdbc<T>`, `Colecoes` (curingas `?`, `? extends T`, `? super T`) |
| JavaFX + FXML + CSS | `src/main/resources/fxml`, `src/main/resources/css`, pacote `ui` |
| JDBC | `Conexao`, `TransacaoDAO`, `RecorrenciaDAO` (`PreparedStatement`, `ResultSet`, `commit`/`rollback`) |
| JUnit 5 | `src/test/java` (81 testes, DAOs testados com SQLite em memória) |

Valores monetários usam `BigDecimal` (duas casas), evitando erros de arredondamento de `double`.

## Estrutura

```
FinTrack/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/
    │   │   ├── app/          -> FinApp (inicia o JavaFX)
    │   │   ├── ui/           -> controllers das telas, Navegacao, Alertas
    │   │   ├── controller/   -> FinTracker (regras de negócio e geração de recorrências)
    │   │   ├── repository/   -> Repositorio<T>, RepositorioGenerico<T>
    │   │   ├── dao/          -> Conexao, DaoJdbc<T>, TransacaoDAO, RecorrenciaDAO
    │   │   ├── model/        -> Transacao, TransacaoMensal, TipoTransacao, Resumo, Entidade
    │   │   ├── exceptions/   -> exceções de domínio e de persistência
    │   │   └── utils/        -> Formatador, Colecoes
    │   └── resources/
    │       ├── fxml/         -> principal, transacao-form, relatorio, recorrencias
    │       └── css/          -> estilo.css
    └── test/java/            -> testes por pacote
```

`FinTracker` depende apenas da interface `Repositorio`, então as regras de negócio são testadas com a versão em memória, sem banco.

## Banco de dados

SQLite, em um arquivo `fintrack.db` criado automaticamente na pasta de execução (ignorado pelo Git). Bancos criados por versões anteriores são migrados automaticamente (a coluna `observacao` é adicionada sem perder dados).

```sql
CREATE TABLE recorrencias (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    descricao VARCHAR(100) NOT NULL,
    valor DECIMAL(10,2) NOT NULL,
    tipo VARCHAR(10) NOT NULL,
    data_inicio DATE NOT NULL,
    dia_do_mes INTEGER NOT NULL,
    gerado_ate VARCHAR(7),           -- último mês já gerado (AAAA-MM)
    observacao TEXT
);

CREATE TABLE transacoes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    descricao VARCHAR(100) NOT NULL,
    valor DECIMAL(10,2) NOT NULL,
    tipo VARCHAR(10) NOT NULL,       -- RECEITA ou DESPESA
    data DATE NOT NULL,
    recorrencia_id INTEGER REFERENCES recorrencias(id) ON DELETE SET NULL,
    observacao TEXT
);
```

## Como executar

Requisitos: JDK 17 ou superior e Maven. As dependências (JavaFX, SQLite JDBC, JUnit) são baixadas pelo Maven na primeira execução.

```
mvn javafx:run     # abre a aplicação
mvn test           # roda os testes
```
