# FinTrack

Sistema de controle de finanças pessoais via console, feito em Java puro.

## Funcionalidades

- Adicionar transações (receitas ou despesas)
- Adicionar transações mensais recorrentes (ex: salário fixo, assinaturas)
- Listar todas as transações
- Listar transações filtradas por tipo (receitas ou despesas)
- Mostrar saldo atual
- Remover uma transação por ID

## Estrutura de pacotes

```
FinTrack/
└── src/
    ├── app/          -> Main.java (menu interativo)
    ├── controller/    -> FinTracker.java (lógica de gerenciamento)
    ├── model/         -> Transacao.java, TransacaoMensal.java
    ├── exceptions/    -> EntradaInvalidaException.java, TransacaoNaoEncontradaException.java
    └── utils/         -> Formatador.java
```

## Como compilar e executar

Na pasta `FinTrack`:

```
javac -encoding UTF-8 -d out src/app/*.java src/controller/*.java src/model/*.java src/exceptions/*.java src/utils/*.java
java -cp out app.Main
```

Se os acentos aparecerem incorretos no console do Windows (cmd/PowerShell), rode antes:

```
chcp 65001
```
