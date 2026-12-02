# Presença Escolar Digital — API (back-end)

API em **Java 17 + Spring Boot 3.5** que guarda tudo num **PostgreSQL**.
O front-end (`presenca-escolar-digital-ui`) conversa com ela por HTTP/JSON.

## Como rodar

1. Tenha o **Java 17** (ou mais novo) instalado. Não precisa instalar o Maven: o `mvnw` baixa sozinho.
2. Crie um banco PostgreSQL (ex.: grátis no [Neon](https://neon.tech) ou no Render) e copie a URL de conexão.
3. Na pasta do back, copie `.env.example` para `.env` e cole a URL:
   ```
   DATABASE_URL=postgresql://usuario:senha@host/banco?sslmode=require
   ```
   **É a única configuração.** As tabelas são criadas sozinhas na primeira execução.
4. Suba a API:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
5. A API fica em `http://localhost:8080`. Documentação interativa: `http://localhost:8080/swagger-ui.html`.

Na primeira vez num banco vazio, a API cria o gestor padrão **gestor@uapi.edu.br / gestor123**
(o mesmo que o front usava). Troque essa senha antes de usar de verdade (`PUT /api/auth/senha`).

### Testes automatizados

```powershell
.\mvnw.cmd test
```
Rodam num banco H2 em memória — não precisam de PostgreSQL.

### Publicar (Render, Railway...)

O `Dockerfile` já está pronto. No serviço, defina só a variável de ambiente `DATABASE_URL`.
A porta vem da variável `PORT` que essas plataformas injetam (local: 8080).

## Estrutura

```
src/main/java/br/com/jair/presenca_escolar/
├── config/       conexão com o banco (DATABASE_URL), CORS, BCrypt, gestor inicial
├── controller/   rotas HTTP (só recebem e devolvem; não têm regra)
├── service/      REGRAS DE NEGÓCIO
├── repository/   consultas ao banco (Spring Data JPA)
├── model/        entidades = tabelas
├── dto/          formato do JSON que entra e sai
├── seguranca/    login por token e controle de perfil (gestor/professor)
└── erro/         erros padronizados: { "erro": "mensagem" }
```

## Rotas

Todas, menos o login, exigem o cabeçalho `Authorization: Bearer <token>`.

| Método | Rota | Quem | O quê |
|---|---|---|---|
| POST | `/api/auth/login` | todos | `{perfil, email, senha}` → `{token, expiraEm, usuario}` |
| POST | `/api/auth/logout` | logado | encerra a sessão |
| GET | `/api/auth/eu` | logado | dados do usuário logado |
| PUT | `/api/auth/senha` | logado | `{senhaAtual, novaSenha}` — derruba todas as sessões |
| GET | `/api/painel` | gestor | totais + últimas 8 chamadas |
| GET/POST | `/api/professores` | gestor | listar / criar `{nome, email, senha, turmasIds}` |
| GET/PUT/DELETE | `/api/professores/{id}` | gestor | na edição, `senha` vazia = manter |
| GET/POST | `/api/alunos` | gestor | `{nome, matricula}` |
| GET/PUT/DELETE | `/api/alunos/{id}` | gestor | |
| GET/POST | `/api/turmas` | gestor | `{nome, alunosIds}` |
| GET/PUT/DELETE | `/api/turmas/{id}` | gestor | `alunosIds` = lista completa da turma |
| GET | `/api/presencas?professorId=&turmaId=` | gestor | chamadas (filtros opcionais) |
| GET | `/api/professor/painel` | professor | suas turmas com alunos, totais e últimas 5 chamadas |
| GET | `/api/professor/chamadas` | professor | todas as suas chamadas |
| POST | `/api/professor/chamadas` | professor | `{turmaId, materia, tipoAula, registros:[{alunoId, status}]}` |

Erros sempre voltam como `{ "erro": "mensagem legível" }` (validação traz também `campos`),
com status 400 (dados inválidos), 401 (sem login), 403 (perfil sem acesso), 404, 409 (duplicado/conflito) ou 429 (muitas tentativas de login).

## Regras de negócio

- **Login**: e-mail + senha + perfil. Senha guardada só como hash **BCrypt**. Erro genérico ("e-mail, senha ou perfil incorretos") para não revelar quais e-mails existem. 10 erros seguidos no mesmo e-mail bloqueiam por 15 min.
- **Sessão**: token aleatório válido por 12 h. No banco fica só o SHA-256 do token. Trocar a senha (pelo gestor ou pelo próprio usuário) ou excluir o professor derruba as sessões dele.
- **E-mail** único entre todos os usuários (sem diferenciar maiúsculas). **Matrícula** única. **Nome de turma** único (sem diferenciar maiúsculas).
- **Aluno** está em no máximo uma turma. Colocar o aluno numa turma tira ele da anterior.
- **Chamada**:
  - o professor só registra chamada de turma atribuída a ele;
  - a lista enviada precisa ser exatamente os alunos atuais da turma (se o gestor mudou a turma no meio do caminho, volta 409 e o front recarrega);
  - `tipoAula` ∈ Aula Normal, Reposição, Avaliação;
  - a **data é definida pelo servidor**, no fuso de Brasília (servidores na nuvem rodam em UTC — sem isso, chamadas feitas depois das 21h cairiam no dia seguinte).
- **Histórico preservado**: a chamada guarda uma cópia do nome do professor, da turma e de cada aluno. Excluir professor, turma ou aluno **não apaga chamadas**; elas continuam aparecendo com o nome da época.
- O professor só vê os próprios dados: o "quem sou eu" sempre vem do token, nunca de um id na URL.

## O que mudou em relação à versão anterior

- Saiu o exemplo `Tecnologia` (era só o modelo inicial do projeto) e entrou o domínio real: usuários, turmas, alunos, chamadas.
- `application.properties` pedia 3 variáveis (`SPRING_DATASOURCE_URL/USERNAME/PASSWORD`) e forçava o driver; agora é só `DATABASE_URL`, no formato que os provedores entregam.
- Spring Boot 3.2.3 → 3.5.7 (a 3.2 já está fora de suporte).
- H2 virou dependência só de teste; `application-prod.properties` removido (não era usado).
- O wrapper do Maven estava em `wrapper/` e não funcionava; foi para `.mvn/wrapper/`.
- `.env` adicionado ao `.gitignore` (contém a senha do banco).

## Próximos passos sugeridos

- Tela no front para o gestor trocar a própria senha (a rota já existe).
- Migrações versionadas (Flyway) quando o esquema estabilizar — hoje o Hibernate cria/atualiza as tabelas (`ddl-auto=update`), o que é prático no início mas não remove colunas nem renomeia.
- Relatórios de frequência por aluno (o modelo já guarda presença por aluno em `registros_presenca`).
