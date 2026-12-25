# BuildKart verification record

This record describes the checks actually possible in the workspace used to assemble this project. It is deliberately separate from the feature list: source files and run configurations being present do not mean the application has passed a full runtime test.

## Environment detected

| Tool | Detected version / status |
|---|---|
| Java | OpenJDK 21.0.12.1 |
| Node.js | v22.16.0 |
| npm | 10.9.2 |
| TypeScript CLI | 5.8.3 (global) |
| Maven | Not installed |
| Docker / Docker Compose | Not installed |
| PostgreSQL client | Not installed |

## Checks performed

| Check | Result | Notes |
|---|---|---|
| Maven project descriptor parse | Passed | `backend/pom.xml` parsed as XML. |
| Frontend package manifest parse | Passed | `frontend/package.json` parsed as JSON. |
| Postman collection and environment parse | Passed | Both JSON files parsed successfully. |
| Docker Compose and Spring YAML parse | Passed | Compose and Spring configuration YAML parsed successfully. |
| Frontend plain JavaScript config syntax | Passed | Tailwind and PostCSS configuration syntax checks completed. |
| TypeScript / TSX syntax transpilation | Passed | 23 `.ts` / `.tsx` source files (excluding the declaration file) transpiled with the globally installed TypeScript 5.8.3. This is syntax validation, not a full type check. |
| TypeScript compile | Not completed | Dependencies/type declarations were not installed; missing React, Vite, Axios and related modules prevent a meaningful type check. |
| Backend unit tests | Not run | Maven was absent. The Maven bootstrap attempted to download Maven 3.9.9, but DNS/network access to the archive host failed. |
| Frontend unit tests / production build | Not run | `npm install` could not complete because the npm registry was unreachable. |
| Docker image build / Compose startup | Not run | Docker is not installed in the workspace. |
| Live PostgreSQL migration / API smoke test | Not run | PostgreSQL tooling/server was not available. |

## Run these checks on a machine with network access

From the project root:

```bash
cd backend
./mvnw test
./mvnw clean package
cd ../frontend
npm install
npm test
npm run build
cd ..
docker compose up --build
```

On Windows PowerShell, use `cd backend; .\mvnw.cmd test; .\mvnw.cmd clean package`, then run `npm install`, `npm test`, `npm run build` in `frontend`, followed by `docker compose up --build` from the project root.

**Status:** the project source, configuration, tests and documentation have been generated, but the complete application has not been proven to start end-to-end in the build workspace. Run the commands above before treating it as a verified deployment or portfolio demo.
