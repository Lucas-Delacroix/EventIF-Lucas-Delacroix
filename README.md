# EventIF - Sistema de Gestão de Eventos Acadêmicos

Sistema web para divulgar eventos acadêmicos, receber inscrições em atividades, controlar presença e emitir certificados.

Trabalho final da disciplina **Tópicos em Java para a Web** - IFCE Campus Fortaleza.

- **Integrante:** Lucas Delacroix
- **Vídeo:** https://www.youtube.com/watch?v=pYOEaghF_YY

## Tecnologias

- Java 21 e Spring Boot 3.5
- Spring MVC + Thymeleaf (com Bootstrap 5 via CDN)
- Spring Data JPA / Hibernate
- Spring Security 6
- PostgreSQL 16
- Flyway (migrações do banco)
- Maven (com Maven Wrapper)
- OpenPDF (certificado em PDF)
- JUnit 5 e Mockito (testes)

## Pré-requisitos

**Com Docker (recomendado):**

- Docker 24+ com Docker Compose v2

**Sem Docker:**

- JDK 21
- PostgreSQL 14+ (testado com 16)

## Como executar

### Com Docker

```bash
docker compose up --build
```

A aplicação fica disponível em **http://localhost:8080**.

Para parar: `docker compose down` (os dados ficam no volume `dados-postgres`).
Para parar e apagar os dados: `docker compose down -v`.

### Sem Docker

1. Crie o banco e o usuário no PostgreSQL:

   ```sql
   CREATE USER eventif WITH PASSWORD 'eventif';
   CREATE DATABASE eventif OWNER eventif;
   ```

2. Na raiz do projeto, execute:

   ```bash
   ./mvnw spring-boot:run
   ```

   No Windows: `mvnw.cmd spring-boot:run`

3. Acesse **http://localhost:8080**.

As tabelas são criadas pelo Flyway a partir de `src/main/resources/db/migration` e os dados de exemplo são carregados na primeira subida.

## Variáveis de ambiente

| Variável      | Padrão                                     | Descrição               |
|---------------|--------------------------------------------|-------------------------|
| `DB_URL`      | `jdbc:postgresql://localhost:5432/eventif` | URL JDBC do PostgreSQL  |
| `DB_USERNAME` | `eventif`                                  | Usuário do banco        |
| `DB_PASSWORD` | `eventif`                                  | Senha do banco          |
| `TZ`          | fuso do sistema                            | Fuso horário da aplicação (no Docker: `America/Fortaleza`) |

No Docker essas variáveis já estão definidas no `docker-compose.yml`.

## Usuários de teste

Todos com a senha **`123456`**.

| Perfil        | Email                      | Observação                                   |
|---------------|----------------------------|----------------------------------------------|
| Administrador | `admin@eventif.com`        |                                              |
| Organizador   | `organizador@eventif.com`  | Dono dos dois eventos de exemplo             |
| Organizador   | `organizador2@eventif.com` | Sem eventos; usado para demonstrar o 403     |
| Participante  | `participante@eventif.com` | Tem presença no evento encerrado (certificado) |

Dados de exemplo carregados na subida:

- Categorias: *Semana de Curso* e *Congresso*
- *Semana da Computação* (PUBLICADO, daqui a 7 dias) com 3 atividades (a *Oficina de Git* tem só 1 vaga, para testar a lista de espera)
- *Congresso de Pesquisa e Inovação* (ENCERRADO, há 30 dias) com 2 atividades e presença do participante

## Rotas principais

| Rota                                   | Acesso        |
|----------------------------------------|---------------|
| `/`, `/eventos/{id}`                   | Público       |
| `/login`, `/cadastro`                  | Público       |
| `/inscricoes`, `/certificados/{id}`    | Participante  |
| `/organizador/eventos/**`              | Organizador   |
| `/organizador/atividades/{id}/inscritos` | Organizador |
| `/admin/categorias`, `/admin/usuarios` | Administrador |

## Estrutura do projeto

```
src/main/java/br/edu/ifce/eventif
├── config/       DataLoader: dados iniciais (perfis, usuários, categorias, eventos)
├── controller/   Controllers MVC (recebem a requisição e chamam os services)
├── dto/          CadastroForm (formulário de cadastro) e Certificado
├── model/        Entidades JPA e enums
├── repository/   Interfaces Spring Data JPA
├── security/     SecurityConfig e UsuarioDetailsService
└── service/      Regras de negócio e exceções (RegraNegocioException, RecursoNaoEncontradoException)

src/main/resources
├── application.properties
├── db/migration/ Migrações do Flyway (criação das tabelas)
└── templates/    Páginas Thymeleaf (fragments/layout.html com cabeçalho, menu e rodapé)
```

As regras de negócio ficam nos services. Quando uma regra é violada, o service lança
`RegraNegocioException` e o controller mostra a mensagem ao usuário. Quando um organizador
tenta acessar um evento de outro organizador, o service lança `AccessDeniedException` e o
Spring Security responde com **403**.

## Extras implementados

- **EX01** Lista de espera: quando as vagas acabam a inscrição entra na lista de espera; ao cancelar uma inscrição confirmada, a mais antiga da lista é promovida automaticamente.
- **EX02** Não é permitido se inscrever em atividades com horários sobrepostos.
- **EX03** Certificado em PDF (botão *Baixar PDF* na página do certificado).
- **EX04** Testes automatizados com JUnit e Mockito para as regras dos services (ver abaixo).

## Testes

Os testes ficam em `src/test/java` e não precisam do banco de dados:

```bash
./mvnw test
```

| Classe                | O que é testado                                                    |
|-----------------------|--------------------------------------------------------------------|
| `UsuarioServiceTest`  | Não permite cadastrar um email que já existe                       |
| `EventoServiceTest`   | Não permite data de fim antes da data de início                    |
| `InscricaoServiceTest`| Evento não publicado, inscrição duplicada, horário sobreposto, lista de espera e cancelamento após o início |
| `AtividadeServiceTest`| Ao abrir uma vaga, só o primeiro da lista de espera é promovido    |

## Observações

- A concessão ou retirada do perfil de organizador passa a valer no próximo login do usuário.
- O certificado pode ser impresso pela própria página (botão *Imprimir*).
