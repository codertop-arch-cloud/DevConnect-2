# DevConnect API (Lab 01 - Group A)

Spring Boot REST API for the **Developer** and **Project** modules, using PostgreSQL, Spring Data JPA, and separate request/response DTOs.

- **Group:** Group A (`ayushsharmasst/DevConnect-2`)
- **Stack:** Java 17, Spring Boot 4.1.2, Spring Data JPA, Hibernate, PostgreSQL

## Database & Local Setup

1. Make sure PostgreSQL is running locally and create the database and user:
   ```sql
   CREATE ROLE devconnect_a WITH LOGIN PASSWORD 'your_local_password';
   CREATE DATABASE devconnecta OWNER devconnect_a;
   GRANT ALL PRIVILEGES ON DATABASE devconnecta TO devconnect_a;
   ```

2. Configure credentials locally (do not commit credentials):
   - Option A: Copy `src/main/resources/application-local.properties.example` to `src/main/resources/application-local.properties` (already in `.gitignore`) and set your password.
   - Option B: Set environment variables:
     ```bash
     export DB_URL=jdbc:postgresql://localhost:5432/devconnecta
     export DB_USERNAME=devconnect_a
     export DB_PASSWORD=your_local_password
     ```

3. Build and run:
   ```bash
   ./mvnw test
   ./mvnw spring-boot:run
   ```
   On startup, `DataInitializer` inserts 8 default skills (`Java`, `Spring Boot`, `PostgreSQL`, `React`, `Python`, `Docker`, `TypeScript`, `Node.js`) if the `skills` table is empty.

## Endpoints

### Health & Skills
- `GET /health` -> `200 OK`
- `GET /api/v1/status` -> `200 OK`
- `GET /api/v1/skills` -> `200 OK` (list available skills)
- `POST /api/v1/skills` -> `201 Created` / `409 Conflict`

### Developers (`/api/v1/developers`)
- `GET /api/v1/developers` -> `200 OK` (list all developers)
- `GET /api/v1/developers/{id}` -> `200 OK` / `404 Not Found`
- `GET /api/v1/developers/search?skill={skill}&name={optional}` -> `200 OK` / `400 Bad Request`
- `POST /api/v1/developers` -> `201 Created` / `400 Bad Request` / `404 Not Found` / `409 Conflict`
- `PUT /api/v1/developers/{id}` -> `200 OK` / `400 Bad Request` / `404 Not Found` / `409 Conflict`
- `PATCH /api/v1/developers/{id}` -> `200 OK` / `400 Bad Request` / `404 Not Found` / `409 Conflict`

### Projects (`/api/v1/projects`)
- `GET /api/v1/projects` -> `200 OK` (list all projects)
- `GET /api/v1/projects/{id}` -> `200 OK` / `404 Not Found`
- `GET /api/v1/projects/search?skill={skill}` -> `200 OK` / `400 Bad Request`
- `GET /api/v1/projects/developers/{id}` -> `200 OK` / `404 Not Found` (projects owned by or joined by the developer)
- `POST /api/v1/projects` -> `201 Created` / `400 Bad Request` / `404 Not Found` / `409 Conflict`
- `PUT /api/v1/projects/{id}` -> `200 OK` / `400 Bad Request` / `404 Not Found` / `409 Conflict`
- `PATCH /api/v1/projects/{id}` -> `200 OK` / `400 Bad Request` / `404 Not Found` / `409 Conflict`

## DTO Contracts

### Developer
- **Create (`CreateDeveloperRequestDTO`):** `name`, `email`, `phoneNumber` (E.164 format e.g. `+919876543210`), `bio`, `githubUrl` (optional), `linkedInUrl` (optional), `yearsOfExperience`, `skillIds` (optional `List<Long>`). `id`, `createdAt`, `updatedAt` are set by the server.
- **Full Update (`UpdateDeveloperRequestDTO`, `PUT`):** Replaces all mutable profile fields and `skillIds`. Nullable URLs set to `null` or omitted are cleared; empty/null `skillIds` clears skills. `id` and `createdAt` stay unchanged.
- **Partial Update (`PatchDeveloperRequestDTO`, `PATCH`):**
  - Omitted JSON fields stay unchanged.
  - Explicit `null` on `githubUrl` or `linkedInUrl` clears the field to `null`.
  - Explicit `null` or `[]` on `skillIds` clears skills.
  - Explicit `null` on required fields (`name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`) returns `400 Bad Request`.
- **Response (`DeveloperResponseDTO`):** `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (list of skill names), `activeProjectCount`, `createdAt`, `updatedAt`.
- **Summary (`DeveloperSummaryDTO`):** `id`, `name`, `email` (used for `owner` inside `ProjectResponseDTO`).

### Project
- **Create (`CreateProjectRequestDTO`):** `projectTitle`, `description`, `ownerId`, `githubUrl` (optional), `techStackSkillIds` (optional `List<Long>`), `members` (optional list of `{ developerId, role }`, where `role` is `OWNER`, `ADMIN`, `MENTOR`, or `CONTRIBUTOR`). `projectId` and `createdAt` are set by the server.
- **Full Update (`UpdateProjectRequestDTO`, `PUT`):** Replaces `projectTitle`, `description`, `ownerId`, `githubUrl`, `techStackSkillIds`, and `members`. Preserves `projectId` and `createdAt`.
- **Partial Update (`PatchProjectRequestDTO`, `PATCH`):**
  - Omitted JSON fields stay unchanged.
  - Explicit `null` clears `githubUrl`, `techStackSkillIds`, or `members`.
  - Explicit `null` on required fields (`projectTitle`, `description`, `ownerId`) returns `400 Bad Request`.
- **Response (`ProjectResponseDTO`):** `id`, `projectTitle`, `description`, `githubUrl`, `owner` (`DeveloperSummaryDTO`), `techStack` (list of skill names), `members` (`ProjectMemberResponseDTO` list), `createdAt`.

## Verification Checklist

The Postman collection is available at [`postman/DevConnect-Lab01.postman_collection.json`](postman/DevConnect-Lab01.postman_collection.json).

Checks verified against local PostgreSQL (`devconnecta`):
- `./mvnw test` passes (`DevConnectApplicationTests`).
- Created developers (`201 Created`), tested duplicate email/phone conflict (`409 Conflict`), retrieved by ID (`200 OK`), listed all (`200 OK`), and checked unknown ID (`404 Not Found`).
- Tested Developer `PUT` (replaced fields, cleared nullable `linkedInUrl`, preserved `id` and `createdAt`) and `PATCH` (only sent fields updated; explicit `null` cleared `githubUrl` and rejected `null` on `name` with `400 Bad Request`).
- Searched developers with matching (`java`) and nonmatching (`Cobol`) skills.
- Created a project (`201 Created`) with `ownerId`, `techStackSkillIds`, and `members`; tested duplicate project title for the same owner (`409 Conflict`) and unknown `ownerId` (`404 Not Found`).
- Tested Project `GET` all, `GET` by ID, unknown ID (`404 Not Found`), `PUT` (replaced tech stack and updated member role), `PATCH` (untouched fields remained unchanged), skill search (`docker` vs `Fortran`), and `GET /api/v1/projects/developers/{id}` for both owner and member (`200 OK`) plus unknown developer (`404 Not Found`).
- Restarted the Spring Boot application and re-queried developers and projects to confirm all changes persisted in PostgreSQL.

## Incomplete Work
None. Both Developer and Project modules are complete.
