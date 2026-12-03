# 🛡️ Shield-Share

**Shield-Share** is a secure **SFTP file-transfer platform** built as a set of **Spring Boot microservices**.
Users manage SFTP transfer routes, admins oversee the platform, and a React dashboard shows transfer activity and stats.

> Team project: Team 4, Baton Systems.

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-Gateway%20%7C%20Eureka-6DB33F?style=flat-square&logo=spring&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=flat-square&logo=mysql&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-auth-000000?style=flat-square&logo=jsonwebtokens&logoColor=white)
![React](https://img.shields.io/badge/React-20232A?style=flat-square&logo=react&logoColor=61DAFB)

---

## ✨ Features

- 🔐 **JWT authentication** for users and admins
- 🔁 **SFTP route management:** create and manage file-transfer routes
- 👤 **User service** for registration and profiles
- 🛠️ **Admin service** for platform administration
- 📊 **Stats service** and a **React dashboard** for transfer activity
- 🧭 **API Gateway** as a single entry point, plus a **Eureka** discovery server

## 🏗️ Architecture

```
                    ┌──────────────────────┐
  React web app ──▶ │  API Gateway  :9090  │
  & dashboard       └──────────┬───────────┘
                               │
        ┌──────────────┬───────┴──────┬──────────────────┬──────────────┐
        ▼              ▼              ▼                  ▼              ▼
  Auth service   User service   Admin service   File-transfer svc   Stats service
     :8096          :8095          :8080          (SFTP routes)
        │              │              │                  │
        └──────────────┴──── MySQL ───┴──────────────────┘

                 Eureka discovery server :8761
```

| Service | Folder | Port | Responsibility |
|---|---|---|---|
| Eureka server | `eureka-server` | 8761 | Service registry |
| API gateway | `api-gateway` | 9090 | Single entry point, routing |
| Authentication | `authentication-service` | 8096 | Login, JWT issuing |
| User | `user-service` | 8095 | User accounts |
| Admin | `admin-service` | 8080 | Admin operations |
| File transfer | `filetransfer-service` | — | SFTP route CRUD and status |
| Stats | `stats-service` | — | Transfer statistics |
| Web app | `product-webapp` | — | React front-end and dashboard |

## 🧱 Tech stack

- **Back-end:** Java 17, Spring Boot, Spring Cloud Gateway, Netflix Eureka, Spring Data JPA, Lombok
- **Security:** JWT (jjwt)
- **Database:** MySQL
- **Front-end:** React (web app and dashboard)
- **Build:** Maven

## 🚀 Running locally

**Prerequisites:** Java 17+, Maven, MySQL, Node.js 18+.

1. **Start MySQL** and update the datasource settings in each service's `src/main/resources/application.properties`.
2. **Start the services in this order**, each from its folder:
   ```bash
   cd eureka-server && ./mvnw spring-boot:run
   cd api-gateway && ./mvnw spring-boot:run
   cd authentication-service && ./mvnw spring-boot:run
   cd user-service && ./mvnw spring-boot:run
   cd admin-service && ./mvnw spring-boot:run
   cd filetransfer-service && ./mvnw spring-boot:run
   cd stats-service && ./mvnw spring-boot:run
   ```
3. **Start the front-end:**
   ```bash
   cd product-webapp/dashboard-frontend
   npm install
   npm start
   ```
4. The API gateway is available at `http://localhost:9090` and the Eureka dashboard at `http://localhost:8761`.

---

Maintained by [Vimal K Thomas](https://github.com/vimal451)
