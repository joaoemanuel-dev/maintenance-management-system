# Maintenance Management System

**API REST para gestão de manutenções industriais, com autenticação JWT, autorização por perfil e controle do ciclo de vida de equipamentos e serviços.**

Desenvolvida com **Java 17, Spring Boot, Spring Security e PostgreSQL**, a aplicação demonstra a construção de um back-end seguro e testável, desde a modelagem do domínio até a execução em containers e a integração contínua.

![Java 17](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.16-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-JWT-6DB33F?style=flat-square&logo=springsecurity&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat-square&logo=docker&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=flat-square&logo=apachemaven&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit_5-Mockito-25A162?style=flat-square)
![GitHub Actions](https://img.shields.io/badge/CI-GitHub_Actions-2088FF?style=flat-square&logo=githubactions&logoColor=white)

[Visão geral](#visão-geral) · [Arquitetura](#arquitetura) · [Segurança](#segurança) · [Regras de negócio](#regras-de-negócio) · [Execução](#execução) · [API](#referência-da-api) · [Qualidade](#testes-e-qualidade)

## Visão geral

O sistema centraliza o gerenciamento de empresas, equipamentos, usuários e manutenções preventivas e corretivas, permitindo que diferentes perfis atuem no processo de acordo com suas responsabilidades.

- **Administrador:** gerencia usuários, credenciais e cadastros, com acesso administrativo ao sistema.
- **Gestor:** organiza as operações, atribui técnicos, acompanha custos e administra manutenções.
- **Técnico:** consulta e finaliza exclusivamente as manutenções atribuídas a ele.

### Destaques técnicos

| Área | Implementação |
| --- | --- |
| Segurança | Spring Security, JWT assinado, BCrypt, RBAC e autorização por recurso |
| Domínio | Herança JPA, regras de integridade e transições de estado |
| Persistência | Spring Data JPA, Hibernate, transações, `LAZY` e `@EntityGraph` |
| Contrato HTTP | DTOs com Java Records, Bean Validation, OpenAPI e erros padronizados |
| Qualidade | Testes unitários e de autorização com JUnit, Mockito e MockMvc; JaCoCo e SonarQube local |
| DevOps | Dockerfile multi-stage, Docker Compose, GitHub Actions e configuração por ambiente |

## Arquitetura

O projeto adota uma **arquitetura monolítica em camadas**, com separação explícita entre segurança, interface HTTP, regras de negócio e persistência.

```mermaid
flowchart TD
    C["Cliente HTTP<br/>Postman / Swagger / Front-end"] --> S["Spring Security<br/>JWT + RBAC"]
    S -->|Autorizado| A["REST Controllers<br/>DTOs + validação"]
    S -->|Bloqueado| E["SecurityErrorHandler<br/>401 / 403"]
    A --> B["Services<br/>Casos de uso + transações"]
    B --> D["Domínio<br/>Entidades + regras de negócio"]
    B --> R["Repositories<br/>Spring Data JPA"]
    R --> P[("PostgreSQL")]
    A -.-> H["GlobalExceptionHandler"]
    S -->|Identidade e credencial atuais| R
```

### Organização do código

```text
src/
├── main/
│   ├── java/com/joao/empresa/
│   │   ├── config/       # Security, JWT, bootstrap e OpenAPI
│   │   ├── security/     # Identidade, tokens e controle de acesso
│   │   ├── controller/   # Endpoints REST
│   │   ├── dto/          # Contratos de entrada e saída
│   │   ├── service/      # Casos de uso e transações
│   │   ├── model/        # Entidades e comportamento do domínio
│   │   ├── repository/   # Consultas e persistência
│   │   ├── exceptions/   # Exceções de negócio
│   │   └── handler/      # Tratamento global de erros
│   └── resources/
│       └── application.properties
└── test/java/com/joao/empresa/
    ├── builders/
    ├── service/
    └── security/
```

### Decisões de arquitetura

| Decisão | Motivação |
| --- | --- |
| DTOs separados das entidades | Evitar exposição direta do modelo JPA e das credenciais |
| Regras de negócio no domínio e nos services | Impedir estados inválidos e manter controllers focados no HTTP |
| `@Transactional` | Definir limites transacionais e utilizar o dirty checking do Hibernate |
| `FetchType.LAZY` + `@EntityGraph` | Carregar relacionamentos necessários de maneira explícita |
| `spring.jpa.open-in-view=false` | Evitar dependência de uma sessão de persistência aberta na camada web |
| Herança JPA `JOINED` | Compartilhar atributos de usuários e preservar especializações |
| Negação por padrão | Bloquear endpoints que não possuam uma regra explícita de autorização |
| `@Version` na manutenção | Detectar alterações concorrentes e evitar sobrescritas silenciosas |

### Modelo de domínio

```mermaid
erDiagram
    EMPRESA ||--o{ EQUIPAMENTO : possui
    EQUIPAMENTO ||--o{ MANUTENCAO : recebe
    TECNICO ||--o{ MANUTENCAO : executa
    USUARIO ||--o| ADMINISTRADOR : especializacao
    USUARIO ||--o| GESTOR : especializacao
    USUARIO ||--o| TECNICO : especializacao
```

## Segurança

A aplicação utiliza autenticação por **Bearer JWT**, sem sessão HTTP de autenticação, por meio dos recursos nativos do Spring Security OAuth2 Resource Server.

### Fluxo de autenticação e autorização

```mermaid
sequenceDiagram
    participant C as Cliente
    participant A as AuthController / AuthService
    participant S as Spring Security
    participant B as PostgreSQL
    C->>A: POST /api/auth/login (email e senha)
    A->>S: AuthenticationManager
    S->>B: Carrega usuário e hash da senha
    B-->>S: Credenciais cadastradas
    S->>S: Verifica senha com BCrypt
    S-->>A: Identidade autenticada
    A-->>C: JWT assinado (15 minutos)
    C->>S: Requisição + Authorization Bearer
    S->>S: Valida assinatura, emissor, audiência e validade
    S->>B: Consulta usuário, perfil e versão da credencial
    S->>S: Aplica regras de acesso
```

- Senhas armazenadas como hashes BCrypt, nunca em texto puro.
- JWT assinado com HS256, chave externa e expiração de 15 minutos.
- Identificação pelo ID do usuário, independente de alterações no e-mail.
- Verificação da existência do usuário e da versão da credencial a cada requisição autenticada.
- Tokens anteriores rejeitados após alteração da senha ou exclusão da conta.
- Inicialização administrativa por variáveis de ambiente, sem cadastro público de administradores.
- Respostas diferenciadas de autenticação (`401`) e autorização (`403`).

### RBAC — Role-Based Access Control

| Operação | Administrador | Gestor | Técnico |
| --- | :---: | :---: | :---: |
| Login, perfil e troca da própria senha | ✅ | ✅ | ✅ |
| Consultar usuários | ✅ | ✅ | — |
| Cadastrar, alterar e excluir usuários | ✅ | — | — |
| Definir senhas de usuários | ✅ | — | — |
| Consultar empresas | ✅ | ✅ | — |
| Criar, atualizar e excluir empresas | ✅ | — | — |
| Consultar, cadastrar e atualizar equipamentos | ✅ | ✅ | — |
| Excluir equipamentos | ✅ | — | — |
| Consultar todas as manutenções | ✅ | ✅ | — |
| Consultar manutenção por ID | ✅ | ✅ | Próprias |
| Consultar manutenções atribuídas a si | ✅ | ✅ | Próprias |
| Abrir, atualizar e cancelar manutenção | ✅ | ✅ | — |
| Finalizar manutenção | ✅ | ✅ | Próprias |
| Excluir manutenção encerrada | ✅ | — | — |

**Autorização por recurso (object-level authorization):** o papel de técnico, por si só, não concede acesso a qualquer manutenção. A camada de serviço verifica se o ID do usuário autenticado corresponde ao técnico responsável pelo registro, mitigando acessos indevidos mediante manipulação de IDs (BOLA).

A consulta às credenciais atuais no banco a cada requisição é uma escolha consciente: adiciona uma consulta, mas permite invalidar tokens sem depender exclusivamente de sua expiração.

## Regras de negócio

### Ciclo de vida da manutenção

```mermaid
stateDiagram-v2
    [*] --> ANDAMENTO: Abertura
    ANDAMENTO --> CONCLUIDA: Finalizar com custo
    ANDAMENTO --> CANCELADA: Cancelar
    CONCLUIDA --> [*]
    CANCELADA --> [*]
```

- Manutenções iniciam em `ANDAMENTO`, com custo zero e sem data de encerramento.
- Somente manutenções em andamento podem ser atualizadas, finalizadas ou canceladas.
- A finalização exige custo não negativo e registra a data de encerramento.
- A data final não pode anteceder a data inicial.
- A exclusão é restrita a manutenções encerradas e ao administrador.
- Cada manutenção precisa estar vinculada a um equipamento e a um técnico existentes.

### Integridade de cadastros

| Recurso | Restrições |
| --- | --- |
| Empresa | CNPJ único; status ativa/desativada; exclusão impedida se houver equipamentos vinculados |
| Equipamento | Patrimônio único; empresa obrigatória; exclusão impedida se houver manutenções vinculadas |
| Usuário | E-mail único; atualização por tipo concreto; técnico não pode ser excluído se possuir manutenções associadas |

## Execução

### Docker Compose

**Pré-requisitos:** Docker e Docker Compose; portas 8080 e 5433 livres; Git Bash ou terminal compatível com os comandos abaixo.

Na raiz do repositório, configure as credenciais do ambiente de desenvolvimento:

```bash
export JWT_SECRET="$(openssl rand -base64 32)"
export ADMIN_EMAIL="admin@manutencao.com"

read -rsp "Senha inicial do administrador: " ADMIN_PASSWORD
echo
export ADMIN_PASSWORD

export DOCS_PUBLIC=true
docker compose up -d --build
```

Use uma senha forte de pelo menos 12 caracteres (máximo de 72 bytes para BCrypt). A chave JWT e as senhas não devem ser versionadas. Mantenha a chave JWT estável entre reinicializações se desejar preservar os tokens emitidos.

O Compose provisiona o PostgreSQL, configura um volume persistente, aguarda o healthcheck e inicia a API em uma imagem multi-stage. Após o primeiro bootstrap, remova as credenciais iniciais do ambiente e recrie o container da aplicação sem elas:

```bash
unset ADMIN_EMAIL ADMIN_PASSWORD
docker compose up -d --force-recreate app
```

| Serviço | Endereço local |
| --- | --- |
| Swagger UI | [localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) |
| OpenAPI JSON | [localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs) |
| API | `http://localhost:8080/api` |
| PostgreSQL no host | `localhost:5433` |
| PostgreSQL na rede Docker | `db:5432` |

```bash
docker compose ps
docker compose logs -f app
docker compose down
```

> A documentação pública é habilitada com `DOCS_PUBLIC=true` para testes locais. Não exponha o Swagger nem as credenciais de desenvolvimento desnecessariamente em produção. O Compose original utiliza credenciais fixas do banco para uso local.

### Execução sem Docker

É possível executar a aplicação pela IDE ou pelo Maven, com Java 17, Maven e PostgreSQL previamente configurados.

```sql
CREATE DATABASE manutencao_db;
```

Configure as variáveis abaixo no ambiente da execução ou em **Run → Edit Configurations → Environment variables** no IntelliJ:

| Variável | Finalidade |
| --- | --- |
| `DB_URL` | URL JDBC (padrão: `jdbc:postgresql://localhost:5432/manutencao_db`) |
| `DB_USERNAME` | Usuário do PostgreSQL |
| `DB_PASSWORD` | Senha do PostgreSQL |
| `JWT_SECRET` | Chave aleatória de pelo menos 256 bits, em Base64 |
| `ADMIN_EMAIL` | E-mail do administrador durante a inicialização |
| `ADMIN_PASSWORD` | Senha inicial durante a inicialização |
| `DOCS_PUBLIC` | Libera a documentação para desenvolvimento quando `true` |

```bash
mvn spring-boot:run
```

Se apenas o banco estiver no Docker, use a porta 5433 na URL JDBC. Em bancos criados antes da inclusão do controle de concorrência, aplique a migração da coluna `versao` da tabela `manutencao` antes de iniciar a aplicação:

```sql
ALTER TABLE IF EXISTS manutencao
ADD COLUMN IF NOT EXISTS versao BIGINT NOT NULL DEFAULT 0;
```

## Referência da API

**Base URL:** `http://localhost:8080/api`

A documentação interativa no Swagger permite autenticar pelo botão **Authorize**, utilizando o token obtido no login.

### Autenticação

| Método | Endpoint | Acesso |
| --- | --- | --- |
| POST | `/auth/login` | Público |
| GET | `/auth/me` | Autenticado |
| PATCH | `/auth/senha` | Autenticado |
| PUT | `/auth/usuarios/{id}/senha` | Administrador |

### Empresas e equipamentos

| Método | Endpoint | Acesso |
| --- | --- | --- |
| GET | `/empresas`, `/empresas/{id}` | Admin, Gestor |
| POST | `/empresas` | Admin |
| PUT / DELETE | `/empresas/{id}` | Admin |
| GET | `/equipamentos`, `/equipamentos/{id}` | Admin, Gestor |
| POST | `/equipamentos` | Admin, Gestor |
| PUT | `/equipamentos/{id}` | Admin, Gestor |
| DELETE | `/equipamentos/{id}` | Admin |

### Usuários

| Método | Endpoint | Acesso |
| --- | --- | --- |
| GET | `/usuarios`, `/usuarios/{id}` | Admin, Gestor |
| POST | `/usuarios/administradores`, `/usuarios/gestores`, `/usuarios/tecnicos` | Admin |
| PUT | `/usuarios/administradores/{id}`, `/usuarios/gestores/{id}`, `/usuarios/tecnicos/{id}` | Admin |
| DELETE | `/usuarios/{id}` | Admin |

### Manutenções

| Método | Endpoint | Acesso |
| --- | --- | --- |
| GET | `/manutencoes` | Admin, Gestor |
| GET | `/manutencoes/ativas`, `/manutencoes/concluidas`, `/manutencoes/canceladas` | Admin, Gestor |
| GET | `/manutencoes/equipamento/{equipamentoId}` | Admin, Gestor |
| GET | `/manutencoes/tecnico/{tecnicoId}` | Admin, Gestor |
| GET | `/manutencoes/minhas` | Autenticado |
| GET | `/manutencoes/{id}` | Admin, Gestor, Técnico responsável |
| POST | `/manutencoes` | Admin, Gestor |
| PUT | `/manutencoes/{id}` | Admin, Gestor |
| PATCH | `/manutencoes/{id}/finalizar` | Admin, Gestor, Técnico responsável |
| PATCH | `/manutencoes/{id}/cancelar` | Admin, Gestor |
| DELETE | `/manutencoes/{id}` | Admin |

### Demonstração do fluxo

**1. Login: `POST /api/auth/login`**

```json
{
  "email": "admin@manutencao.com",
  "senha": "SUA_SENHA_INICIAL"
}
```

Resposta ilustrativa:

```json
{
  "accessToken": "eyJ...",
  "tokenType": "Bearer",
  "expiresIn": 900
}
```

Nas chamadas seguintes, envie o cabeçalho:

```http
Authorization: Bearer SEU_ACCESS_TOKEN
Content-Type: application/json
```

**2. Cadastrar empresa: `POST /api/empresas` (administrador)**

```json
{
  "nome": "Indústria Alfa",
  "cnpj": "12.345.678/0001-90",
  "endereco": "Rua das Indústrias, 100",
  "segmento": "Metalurgia",
  "status": "ATIVADA"
}
```

**3. Cadastrar técnico: `POST /api/usuarios/tecnicos` (administrador)**

```json
{
  "nome": "Carlos Silva",
  "email": "carlos@exemplo.com",
  "especialidade": "Elétrica"
}
```

**4. Definir credenciais do técnico: `PUT /api/auth/usuarios/{id}/senha` (administrador)**

```json
{
  "senha": "SUBSTITUA_POR_SENHA_FORTE"
}
```

**5. Cadastrar equipamento: `POST /api/equipamentos` (administrador ou gestor)**

```json
{
  "nome": "Torno CNC",
  "codigoPatrimonio": "PAT-001",
  "dataAquisicao": "2026-01-15",
  "empresaId": 1
}
```

**6. Abrir manutenção: `POST /api/manutencoes` (administrador ou gestor)**

```json
{
  "tipoManutencao": "PREVENTIVA",
  "descricao": "Inspeção e lubrificação do equipamento",
  "dataInicio": "2026-11-10",
  "equipamentoId": 1,
  "tecnicoId": 2
}
```

Utilize os IDs retornados pelos cadastros anteriores. Os IDs acima são ilustrativos.

**7. Executar manutenção (técnico)**

Realize o login com a conta do técnico e envie o token correspondente:

- `GET /api/manutencoes/minhas`: retorna as manutenções atribuídas ao usuário.
- `PATCH /api/manutencoes/{id}/finalizar`: encerra uma manutenção sob sua responsabilidade.

```json
{
  "custo": 350.00
}
```

Tentar finalizar uma manutenção atribuída a outro técnico retorna `403 Forbidden`.

### Contrato de erros HTTP

| Status | Significado |
| --- | --- |
| 200 / 201 / 204 | Consulta ou atualização, criação e operação sem corpo, respectivamente |
| 400 | Entrada ou argumento inválido |
| 401 | Falha de autenticação, token ausente ou inválido |
| 403 | Permissão insuficiente |
| 404 | Recurso não encontrado |
| 409 | Duplicidade, vínculo impeditivo, regra de estado ou concorrência |
| 500 | Erro interno |

As falhas de segurança e de negócio são representadas usando respostas JSON padronizadas.

```json
{
  "timestamp": "2026-11-10T10:00:00",
  "status": 403,
  "error": "Forbidden",
  "message": "Você não possui permissão para esta operação.",
  "path": "/api/manutencoes/25/finalizar"
}
```

## Testes e qualidade

A estratégia de testes combina **JUnit 5, Mockito e Spring Security Test**, verificando regras de negócio, restrições de integridade e o comportamento das rotas protegidas.

| Tipo de teste | Escopo |
| --- | --- |
| Testes unitários de services | Cadastros, consultas, duplicidades, vínculos, exclusões e transições de estado |
| Testes de autorização com MockMvc | Acesso por perfil, 401 para chamadas sem autenticação e 403 para acessos proibidos |
| Controle de acesso por recurso | Técnico responsável versus outro técnico |
| Conversão de JWT | Rejeição de usuários excluídos e tokens com versão de credencial desatualizada |

```bash
mvn clean verify
```

O JaCoCo gera o relatório de cobertura em `target/site/jacoco/index.html`. Os testes de rotas com JWT simulado complementam os testes unitários; não substituem testes de integração ponta a ponta com JWT real e PostgreSQL.

### Integração contínua

```mermaid
flowchart LR
    A[Push / Pull Request] --> B[GitHub Actions]
    B --> C[Java 17 + cache Maven]
    C --> D[mvn -B clean verify]
    D --> E[Build + testes]
```

O workflow de CI automatiza a compilação e a execução dos testes. O resultado de cada execução pode ser consultado na aba **Actions** e nos checks do Pull Request.

### Análise estática

O SonarQube complementa a suíte de testes com análise local de código. Com o servidor ativo e o token configurado em `SONAR_TOKEN`, execute:

```bash
export SONAR_HOST_URL=http://localhost:9000
mvn clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=maintenance-management-system
```

A análise SonarQube é local, sem integração automática ao CI.

## Evolução técnica

O desenvolvimento começou com Java, JDBC e MySQL para compreender persistência, SQL e transações manualmente. A migração para Spring Boot incorporou abstrações de persistência, arquitetura em camadas, APIs REST, automação e uma camada de segurança completa para os casos de uso atuais.

| Primeira versão | Versão atual |
| --- | --- |
| Aplicação de console | API REST documentada |
| JDBC e DAOs | JPA / Hibernate / Spring Data |
| MySQL | PostgreSQL |
| Transações manuais | Gerenciamento declarativo com `@Transactional` |
| Acesso sem autenticação | Spring Security, JWT e RBAC |
| Execução manual | Docker Compose e pipeline de CI |

### Próximas evoluções

- [ ] Deploy externo com HTTPS e gerenciamento de segredos.
- [ ] Interface web com Angular.
- [ ] Migrações de banco versionadas com Flyway.
- [ ] Testes de integração ponta a ponta com PostgreSQL e JWT real.
- [ ] Rate limiting de login, auditoria e recuperação segura de senha.
- [ ] Refresh tokens e revogação individual de sessões de acesso.
- [ ] Integração de cobertura e SonarQube ao CI.

O projeto tem finalidade de portfólio e aprendizado. A configuração atual de containers e `ddl-auto=update` é orientada ao desenvolvimento local. A autorização de gestores não implementa isolamento multi-tenant entre empresas; esse requisito dependeria de vínculos específicos no modelo de domínio. Logout no cliente não revoga individualmente tokens já emitidos.

## Autor

**João Emanuel Pereira do Nascimento**  
Graduando em Ciência da Computação — Universidade Federal de São João del-Rei (UFSJ)  
Desenvolvimento Back-End Java | APIs REST | Spring Boot | Engenharia de Software

Projeto desenvolvido para consolidar fundamentos de desenvolvimento back-end e demonstrar a evolução de uma aplicação Java para uma API segura, testável e conteinerizada.
