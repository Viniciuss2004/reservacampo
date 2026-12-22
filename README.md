# ⚽ Reserva Campo

[![CI - Build & Tests](https://github.com/Viniciuss2004/reservacampo/actions/workflows/ci.yml/badge.svg)](https://github.com/Viniciuss2004/reservacampo/actions/workflows/ci.yml)

Sistema web para reserva de quadras esportivas. Permite cadastrar usuários e quadras e fazer reservas, evitando que dois clientes ocupem a mesma quadra no mesmo horário.

**[Acessar o site de demonstração](https://reserva-campo.onrender.com)**

> Os dados são fictícios e voltam ao estado inicial a cada hora; não cadastre dados reais. A hospedagem é gratuita e pausa o site sem acessos, então a primeira abertura pode levar de 1 a 3 minutos.

![Tela inicial do Reserva Campo](docs/inicio.jpg)

## Funcionalidades

- Cadastro, edição e exclusão de usuários e quadras (futebol, futsal, basquete, vôlei e tênis)
- Criação, edição, cancelamento e exclusão de reservas
- Bloqueio de reservas com conflito de horário na mesma quadra
- Cálculo automático do valor com base na duração e no preço por hora
- Consulta de reservas por usuário ou por quadra
- Tratamento centralizado de erros da API

## Tecnologias

| Camada | Tecnologias |
| --- | --- |
| **Back-end** | Java 21, Spring Boot, Spring Data JPA, Bean Validation, Lombok, Maven |
| **Front-end** | React 19, TypeScript, Vite, React Router |
| **Banco de dados** | PostgreSQL (aplicação) e H2 (testes) |
| **Testes** | JUnit, Vitest, Testing Library e Cucumber |
| **CI e deploy** | GitHub Actions, Docker, Docker Compose, Render e Neon (PostgreSQL) |

## Como rodar com Docker

A forma mais simples: sobe o site e o PostgreSQL juntos.

1. Clone o repositório e entre na pasta:

   ```bash
   git clone https://github.com/Viniciuss2004/reservacampo.git
   cd reservacampo
   ```

2. Crie um arquivo `.env` na raiz do projeto:

   ```properties
   DB_PASSWORD=escolha-uma-senha
   DEMONSTRACAO=true
   ```

   Com `DEMONSTRACAO=true`, o site começa com dados fictícios. **O banco é apagado ao iniciar e a cada hora.** Remova a linha para manter o que você cadastrar.

3. Suba os containers e acesse `http://localhost:8080`:

   ```bash
   docker compose up --build
   ```

## Como rodar sem Docker

**Pré-requisitos:** Java 21, Node.js 22 ou superior e PostgreSQL.

1. Clone o repositório:

   ```bash
   git clone https://github.com/Viniciuss2004/reservacampo.git
   cd reservacampo
   ```

2. Crie um banco no PostgreSQL e defina as variáveis de ambiente:

   | Variável | Exemplo |
   | --- | --- |
   | `DB_URL_POSTGRES` | `jdbc:postgresql://localhost:5432/reservacampo` |
   | `DB_USER_POSTGRES` | `postgres` |
   | `DB_PASSWORD` | a senha do seu banco |

3. Inicie o back-end:

   ```bash
   ./mvnw spring-boot:run
   ```

4. No Windows, o front-end inicia junto com o back-end. Em outros sistemas, rode em outro terminal:

   ```bash
   cd src/main/frontend
   npm install
   npm run dev
   ```

5. Acesse `http://localhost:5173`.

## API

| Recurso | Endpoints |
| --- | --- |
| **Usuários** | `GET`, `POST` em `/api/usuarios` · `GET`, `PUT`, `DELETE` em `/api/usuarios/{id}` |
| **Quadras** | `GET`, `POST` em `/api/quadras` · `GET`, `PUT`, `DELETE` em `/api/quadras/{id}` |
| **Reservas** | `GET`, `POST` em `/api/reservas` · `GET`, `PUT`, `DELETE` em `/api/reservas/{id}` |
| **Cancelamento** | `PATCH /api/reservas/{id}/cancelar` |
| **Filtros** | `GET /api/reservas/usuario/{usuarioId}` · `GET /api/reservas/quadra/{quadraId}` |

## Testes

```bash
# back-end
./mvnw test -Dspring.profiles.active=test

# front-end
cd src/main/frontend
npm test
npx cucumber-js features/
```

## Autores

Projeto desenvolvido em equipe por [Vinicius Custódio](https://github.com/Viniciuss2004) e Ian Pires.

## Licença

Distribuído sob a licença MIT. Veja o arquivo [LICENSE](LICENSE).
