# 🛡️ Shield-Share

**Shield-Share** is a secure **SFTP file-transfer platform** built as a set of **Spring Boot microservices** with a React dashboard.
Create a route (source server → destination server), start it, and Shield-Share copies new files automatically and records every transfer.

[![CI](https://github.com/vimal451/Shield-Share/actions/workflows/ci.yml/badge.svg)](https://github.com/vimal451/Shield-Share/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-Gateway%20%7C%20Eureka-6DB33F?style=flat-square&logo=spring&logoColor=white)
![Apache Camel](https://img.shields.io/badge/Apache%20Camel-4.5-E97826?style=flat-square)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=flat-square&logo=mysql&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-auth-000000?style=flat-square&logo=jsonwebtokens&logoColor=white)
![React](https://img.shields.io/badge/React-20232A?style=flat-square&logo=react&logoColor=61DAFB)

> Team project (Team 4, Baton Systems), extended and hardened by [Vimal K Thomas](https://github.com/vimal451).

## 📸 Screenshots

| Landing | Dashboard (live routes) |
|---|---|
| ![Landing](docs/screenshots/01-landing.png) | ![Dashboard](docs/screenshots/03-dashboard.png) |
| **Add a route** | **Per-route transfer history** |
| ![Add route](docs/screenshots/04-add-route.png) | ![History](docs/screenshots/05-history.png) |

## ⚡ Try it in 2 minutes (no MySQL needed)

```bash
git clone https://github.com/vimal451/Shield-Share.git && cd Shield-Share
./scripts/demo.sh start          # builds and starts all backend services with in-memory databases
cd product-webapp/dashboard-frontend && npm install && npm start
```

Open http://localhost:3000, sign up, log in, and add a route. Stop the backend with `./scripts/demo.sh stop`.
To see a real transfer you need two SFTP accounts to point a route at (any SFTP server works, e.g. a local `sshd`).

## 🎯 What it does

1. **Register / log in** (passwords are BCrypt-hashed, sessions are JWTs).
2. **Create a route:** source host/port/user/folder → destination host/port/user/folder.
3. **Start / stop / restart** it from the dashboard. New or changed files in the source folder are copied to the destination exactly once.
4. **Review history:** every transferred file with its duration and timestamp.

## ✨ Features

- 🔐 **JWT authentication** for users and admins
- 🔁 **SFTP route management:** create and manage file-transfer routes
- 👤 **User service** for registration and profiles
- 🛠️ **Admin service** for platform administration
- 📊 **Stats service** and a **React dashboard** for transfer activity
- 🧭 **API Gateway** as a single entry point, plus a **Eureka** discovery server

## 🏗️ Architecture

```
  React app :3000 ──▶  API Gateway :9090  (CORS + JWT check)
                            │
   ┌────────────┬───────────┼──────────────┬──────────────────┐
   ▼            ▼           ▼              ▼                  
 user-service  admin-service  authentication-service  filetransfer-service
   :8095         :8082          :8096                  :8081
   │              │                                      │
   └──── MySQL ───┴──────────────────────────────────────┘
              Eureka discovery server :8761
```

| Service | Folder | Port | Responsibility | Gateway path |
|---|---|---|---|---|
| Eureka server | `eureka-server` | 8761 | Service registry | – |
| API gateway | `api-gateway` | 9090 | Routing, CORS, JWT enforcement | – |
| Common security | `common-security` | – | Shared JWT library | – |
| Authentication | `authentication-service` | 8096 | Token validation (`/api/auth/validate`) | `/api/auth/**` |
| User | `user-service` | 8095 | Register, login (issues JWT), profile | `/user-service/**` |
| Admin | `admin-service` | 8082 | Admin API (JWT-protected; some endpoints still 501) | `/admin/**` |
| File transfer | `filetransfer-service` | 8081 | SFTP route CRUD, start/stop, transfer stats | `/api/v1/**` |
| Web app | `product-webapp/dashboard-frontend` | 3000 | React UI (talks only to the gateway) | – |

Transfer statistics are served by `filetransfer-service` (`/api/v1/routecontroller/stats/{routeId}`); the empty `stats-service` stub was removed.

## 🧱 Tech stack

Java 17, Spring Boot 3.2, Spring Cloud (Gateway, Eureka), Spring Data JPA, Apache Camel (SFTP), jjwt 0.12, MySQL, React 18 + MUI, Maven.

## 🔐 Configuration (no secrets in git)

All secrets come from environment variables (see `.env.example`):

| Variable | Used by | Default (dev only) |
|---|---|---|
| `JWT_SECRET` (>= 32 chars, **same for every service**) | all services | a dev-only value – always override |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | user, admin, filetransfer | `localhost:3306`, `root`, empty |
| `EUREKA_URL` | all clients | `http://localhost:8761/eureka` |
| `CORS_ALLOWED_ORIGIN` | gateway | `http://localhost:3000` |
| `REACT_APP_API_URL` | frontend | `http://localhost:9090` |

## 🚀 Running locally

**Prerequisites:** Java 17+, Maven 3.9+, MySQL 8, Node.js 18+.

```bash
export DB_PASSWORD=your-mysql-password JWT_SECRET=$(openssl rand -hex 32)
mvn clean install                      # builds and tests every module (tests use in-memory H2)
# or, without MySQL:  ./scripts/demo.sh start
for s in eureka-server api-gateway authentication-service user-service admin-service filetransfer-service; do
  java -jar $s/target/$s-0.0.1-SNAPSHOT.jar &   # start eureka-server first and give it ~15s
done
cd product-webapp/dashboard-frontend && npm install && npm start
```

Open `http://localhost:3000`. The gateway is `http://localhost:9090`, Eureka `http://localhost:8761`.

## ⚠️ Known limitations

- SFTP route credentials (the remote host passwords you enter) are stored in the database in clear text; encrypt them before production use.
- Routes are rebuilt from the database after a restart but come back **stopped**; start them again from the dashboard.
- `admin-service` `/admin/history`, `/admin/user`, `/admin/{username}/mail` return 501 (not built yet).

---

Maintained by [Vimal K Thomas](https://github.com/vimal451)
