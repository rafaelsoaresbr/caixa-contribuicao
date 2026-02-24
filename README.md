# Controle de Caixa

Sistema de controle de caixa de doações para igreja. Permite cadastrar membros, registrar pagamentos de mensalidades (PIX ou espécie), cadastrar despesas, visualizar o status de pagamento mês a mês e consultar o extrato mensal.

## Funcionalidades

- **Dashboard**: Lista de membros com status de pagamento dos últimos 12 meses (ícones indicando pago/não pago)
- **Membros**: Cadastro de membros (nome e data de nascimento) com CRUD completo
- **Pagamentos**: Registro de mensalidades com data, forma de pagamento (PIX/espécie) e mês de referência
- **Despesas**: Cadastro de despesas com descrição, data e valor
- **Extrato**: Extrato mensal com saldo anterior, entradas, saídas e saldo final
- **Configuração**: Definição do valor fixo da mensalidade

## Estrutura do Projeto

```
src/main/java/xyz/archbuild
├── base              # Componentes reutilizáveis (MainLayout, ViewToolbar)
├── configuracao      # Valor da mensalidade
├── membro            # Membros e pagamentos
├── despesa           # Despesas
├── dashboard         # Dashboard com status de pagamento
├── extrato           # Extrato mensal
└── Application.java
```

## Banco de Dados (PostgreSQL)

A aplicação usa PostgreSQL por padrão. Antes de iniciar, crie o banco e as tabelas:

```bash
# Criar o banco
psql -h 192.168.100.2 -U postgres -f scripts/create-db.sql

# Opcional: criar tabelas manualmente (ou deixe o Hibernate criar com ddl-auto=update)
psql -h 192.168.100.2 -U postgres -d caixa -f src/main/resources/schema-postgres.sql
```

Configuração em `application.properties`:
- Host: 192.168.100.2
- Banco: caixa
- Usuário: postgres

Para usar H2 em memória (desenvolvimento local), use o perfil `h2`:
```bash
./mvnw -Dspring.profiles.active=h2
```

## Executando a Aplicação

```bash
./mvnw
```

A aplicação estará disponível em http://localhost:8080

## Testes

```bash
./mvnw test
```

## Build para Produção

```bash
./mvnw -Pproduction package
```

## Docker

```bash
docker build -t caixa:latest .
```
