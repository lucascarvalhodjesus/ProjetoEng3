# ControleGS

Sistema web que registra o caminho de cada lote de café pelas estações de rebenefício (peneirão, mesa e eletrônica), no lugar da ficha de papel que acompanha o lote.

Trabalho da disciplina Engenharia de Software III - IFTM Campus Patrocínio.

![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-green)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-blue)

![Tela de registro de etapa](docs/tela-registro.png)

## Funcionalidades

- Autentica o operador por login e senha
- Cadastra o lote com a ordem de serviço, o cliente e as metas de defeitos por peneira
- Registra cada etapa do lote com estação, peneira, tulha e resultado (OK, REV ou REC)
- Atualiza a situação do lote a cada etapa e recusa estação fora da ordem
- Conta os retrabalhos e devolve o lote para a mesa quando o resultado é REV ou REC
- Arquiva o lote quando a eletrônica dá resultado OK
- Consulta lotes por número, por OS ou por data de entrada
- Mostra o histórico do lote e a lista de lotes em andamento

## Tecnologias

- Java 25 e Spring Boot 4.2.0 (Web MVC, Data JPA, Validation)
- PostgreSQL 17 com a extensão pgcrypto
- BCrypt (spring-security-crypto) para conferir a senha
- Lombok
- PHP, HTML e CSS nas telas, servidos pelo Apache do XAMPP
- JUnit 5 e Selenium 4.51.0 nos testes

## Arquitetura

```
Telas PHP (Apache, porta 80) -> API Spring (porta 8080) -> PostgreSQL
```

A API segue Controller -> Service -> Repository:

- `controller`: recebe a requisição e chama o service
- `service`: regras de negócio (ordem das estações, retrabalho, arquivamento)
- `repository`: acesso ao banco com Spring Data JPA
- `model`: entidades e enums
- `dto`: entrada e saída da API, com as validações e mensagens
- `exception`: exceções do sistema e o `GlobalExceptionHandler` (`@RestControllerAdvice`)

As telas ficam em `apresentacao/` (`view`, `css` e `service/api.php`, que faz as chamadas à API).

## Como rodar

**Pré-requisitos:** JDK 25, PostgreSQL 17, XAMPP (Apache e PHP) e Google Chrome.

1. Clone o repositório dentro da pasta `htdocs` do XAMPP, com o nome `ControleGS`:

```bash
git clone https://github.com/lucascarvalhodjesus/ProjetoEng3.git ControleGS
```

2. Crie o banco `controleGS_db` no PostgreSQL e rode o script `ControleGS/banco.sql`. Ele cria as tabelas, o usuário inicial e as tulhas.

3. Em `ControleGS/src/main/resources/application.yaml`, informe o usuário e a senha do seu PostgreSQL.

4. Inicie o Apache pelo painel do XAMPP.

5. Suba a API:

```bash
cd ControleGS/ControleGS
./mvnw spring-boot:run
```

6. Acesse http://localhost/ControleGS/apresentacao/view/TelaLogin.php

### Login inicial

| Login | Senha |
|---|---|
| `operador` | `Operador@2026` |

Esse usuário é criado pelo `banco.sql`. Não existe tela de cadastro de usuário.

## Endpoints da API

| Método | Rota | Descrição |
|---|---|---|
| POST | `/autenticacao/login` | Confere login e senha |
| POST | `/lote/cadastrar` | Cadastra lote, OS e metas |
| GET | `/lote/buscar?numeroLote=` | Dados do lote para o registro de etapa |
| POST | `/etapa/registrar` | Registra uma etapa e atualiza a situação |
| GET | `/etapa/tulhas` | Lista as tulhas |
| GET | `/consulta/lotes?filtro=` | Busca por número, OS ou data |
| GET | `/consulta/timeline?numeroLote=` | Histórico do lote |
| GET | `/consulta/andamento` | Lotes em andamento |

## Testes

Com o Apache e a API no ar:

```bash
./mvnw test
```

São 15 testes de tela com Selenium (login, registro e consulta), que abrem o Chrome e usam o sistema como um operador, mais um teste que só sobe o contexto do Spring. Os testes de tela gravam lotes de teste no banco.

## Decisões técnicas

- **Senha com BCrypt:** o banco guarda só o hash, gerado no `banco.sql` com `pgcrypto`.
- **Validação nos DTOs:** as mensagens de campo obrigatório ficam nas anotações dos DTOs, e o controller só repassa para o service.
- **Um script SQL único:** o Hibernate roda com `ddl-auto: validate`, então a estrutura do banco vem só do `banco.sql`.
- **Telas separadas da API:** o PHP não acessa o banco; toda regra passa pela API.

## Limitações e próximos passos

- Não há perfil de administrador nem tela para gerenciar usuários.
- A API não exige autenticação nas rotas; o controle de sessão é feito só nas telas PHP.
- A senha do banco fica no `application.yaml`; o ideal é passar por variável de ambiente.
- Os testes são só de tela; não há testes unitários dos services.
- Não há documentação Swagger (dá para adicionar com o springdoc-openapi).

## Autor

Lucas Carvalho de Jesus Oliveira - [GitHub](https://github.com/lucascarvalhodjesus)
