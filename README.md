# Portfolio API

Headless CMS backend for [bhawnasingh3010.github.io](https://bhawnasingh3010.github.io). The static site on GitHub
Pages renders its content from this API, and a JWT-secured admin panel edits that content without touching the site's
code or redeploying it.

**Stack:** Java 21, Spring Boot 4.2, Spring Web MVC, Spring Data JPA / Hibernate, Flyway, PostgreSQL (H2 locally),
Spring Security with OAuth2 Resource Server (stateless JWT, HS256), Spring Cache, Bean Validation, Docker.

## Architecture

```
GitHub Pages (index.html) ──GET /api/v1/portfolio──▶  PortfolioController ─▶ PortfolioQueryService (@Cacheable)
                                                                                 │
Admin panel (/admin/) ──POST /api/v1/auth/login──▶ AuthController ─▶ JWT          ▼
             └──Bearer JWT──▶ /api/v1/admin/** ─▶ CrudController<D> ─▶ CrudService<E,D> (@CacheEvict) ─▶ JPA ─▶ PostgreSQL
```

- **One read call per page view.** `GET /api/v1/portfolio` returns the whole read model (profile, stats, experience,
  projects, skills, achievements, education, resume metadata). It's cached in memory and has an ETag, so repeat visits
  get `304 Not Modified`.
- **Cache eviction on write.** Every admin write evicts the cache (`@CacheEvict`), so edits show up on the next request.
- **Generic CRUD.** `CrudService<E, D>` and `CrudController<D>` give every content type list/create/update/delete.
  Each entity maps its own DTO (`ContentEntity#apply` / `#toDto`), and a new content type is an entity, a repository and
  two three-line subclasses.
- **No N+1.** Ordered lists (bullets, tags, skills) are `@ElementCollection` + `@OrderColumn` with `@BatchSize`, so a
  page of entities loads its child rows in one query.
- **Schema by Flyway.** Hibernate runs with `ddl-auto: validate`, and the same migrations run on PostgreSQL and on H2
  in PostgreSQL mode.
- **Fallback.** If the API is asleep or down, the site keeps the content already in its HTML.

## Security

- Admin login returns a short-lived **stateless JWT** (2 h, HS256, issuer-checked). There are no sessions or cookies,
  so CSRF protection isn't needed.
- `/api/v1/admin/**` requires `SCOPE_admin`. Everything not explicitly allowed is denied (`denyAll`).
- **Brute-force protection:** 5 failed logins per IP lock that IP out for 15 minutes (`429` + `Retry-After`).
  Username and password are always both checked, so timing doesn't reveal valid usernames.
- **Fail-fast secrets:** outside the `dev` profile the app refuses to start without `ADMIN_PASSWORD` (12+ characters)
  and `JWT_SECRET` (32+ bytes). Only the BCrypt hash of the password is kept in memory.
- CORS allows only `GET` on the two public endpoints, from the configured origins. A Content-Security-Policy and other
  security headers are set on every response.
- Resume uploads are checked by their PDF magic bytes and capped at 5 MB, and the stored file name is sanitised.

## Run locally

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

The dev profile uses in-memory H2 seeded from `src/main/resources/seed/`, and logs a generated admin password once.
Open http://localhost:8080/admin/ (username `admin`). To point the site at it, set `API_BASE` in the portfolio's
`index.html` to `http://localhost:8080` and serve the site from port 5500 or 8000 (both are in the dev CORS list).

```bash
mvn test     # 10 tests: full-stack MockMvc integration tests + unit tests
```

## API

| Method | Path | Auth | Purpose |
|---|---|---|---|
| GET | `/api/v1/portfolio` | public | Whole portfolio read model (cached, ETag) |
| GET | `/api/v1/resume` | public | Current resume PDF |
| POST | `/api/v1/auth/login` | public | `{username, password}` → `{accessToken, tokenType, expiresIn}` |
| GET, PUT | `/api/v1/admin/profile` | admin | Profile (single row) |
| GET, POST, PUT `/{id}`, DELETE `/{id}` | `/api/v1/admin/{stats,experience,projects,skill-groups,achievements,education}` | admin | Content CRUD |
| POST | `/api/v1/admin/resume` | admin | Upload a new resume (multipart field `file`) |
| GET | `/actuator/health` | public | Health / readiness probe |

Errors use RFC 9457 problem-detail JSON. Validation errors add an `errors` map of field → message.

## Deploy

Any Docker host with PostgreSQL works. For example, Render (web service from this repo's `Dockerfile`) with a Neon or
Render PostgreSQL database. Set these environment variables on the host, never in the code:

| Variable | Example |
|---|---|
| `DB_URL` | `jdbc:postgresql://<host>:5432/<db>?sslmode=require` |
| `DB_USERNAME`, `DB_PASSWORD` | from your database provider |
| `ADMIN_USERNAME` | `admin` |
| `ADMIN_PASSWORD` | a long random password (12+ characters) |
| `JWT_SECRET` | a random string of 32+ characters |
| `CORS_ALLOWED_ORIGINS` | `https://bhawnasingh3010.github.io` |

On first start Flyway creates the schema and the seed loader fills it from `seed/`. After that the database is the
source of truth. Then set `API_BASE` in the site's `index.html` to the deployed URL.
