# 🏦 Bank Loan Management System

A production-grade **Spring Boot REST API** for managing bank loan applications in the **BFSI domain**. Features JWT-based authentication, complete loan lifecycle management, EMI calculation, role-based access control, and Swagger documentation.

---

## 🚀 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Security | Spring Security + JWT (JJWT) |
| ORM | Spring Data JPA + Hibernate |
| Database | H2 (dev) / Oracle SQL (prod) |
| Validation | Jakarta Bean Validation |
| Documentation | Swagger / SpringDoc OpenAPI 3 |
| Build Tool | Maven |
| Testing | JUnit 5 + Mockito |

---

## ✨ Features

- 🔐 **JWT Authentication** – Secure login with Bearer token, role-based access (ADMIN / USER)
- 📋 **Loan Lifecycle Management** – Full workflow: PENDING → UNDER_REVIEW → APPROVED → DISBURSED → CLOSED
- 💰 **EMI Calculator** – Automatic EMI calculation using standard banking formula
- 🏷️ **Loan Types** – HOME, PERSONAL, CAR, EDUCATION, BUSINESS loans
- 🔍 **Search & Filter** – Filter by status, type, or applicant name
- 📊 **Portfolio Summary** – Dashboard stats: total loans, amounts, counts by status
- ⚠️ **Global Exception Handling** – Consistent error responses across all endpoints
- ✅ **Input Validation** – Phone regex, amount range, email format, field constraints
- 📄 **Swagger UI** – Interactive API documentation at `/swagger-ui.html`

---

## 📁 Project Structure

```
bank-loan-management/
├── src/main/java/com/satya/loanmanagement/
│   ├── BankLoanManagementApplication.java
│   ├── controller/
│   │   ├── AuthController.java
│   │   └── LoanController.java
│   ├── service/
│   │   └── LoanService.java
│   ├── serviceImpl/
│   │   └── LoanServiceImpl.java
│   ├── repository/
│   │   ├── LoanRepository.java
│   │   └── UserRepository.java
│   ├── entity/
│   │   ├── Loan.java
│   │   └── User.java
│   ├── dto/
│   │   ├── LoanDto.java
│   │   ├── AuthDto.java
│   │   └── ApiResponse.java
│   ├── exception/
│   │   ├── LoanNotFoundException.java
│   │   └── GlobalExceptionHandler.java
│   ├── security/
│   │   ├── JwtUtil.java
│   │   └── JwtAuthFilter.java
│   └── config/
│       ├── SecurityConfig.java
│       ├── SwaggerConfig.java
│       └── DataSeeder.java
└── src/test/
    └── LoanServiceTest.java
```

---

## 🔗 API Endpoints

### Auth Endpoints
| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/api/auth/login` | Login and get JWT token | Public |
| POST | `/api/auth/register` | Register a new user | Public |

### Loan Endpoints
| Method | Endpoint | Description | Role |
|---|---|---|---|
| POST | `/api/loans` | Apply for a new loan | USER, ADMIN |
| GET | `/api/loans` | Get all loans | USER, ADMIN |
| GET | `/api/loans/{id}` | Get loan by ID | USER, ADMIN |
| GET | `/api/loans/number/{loanNumber}` | Get loan by loan number | USER, ADMIN |
| GET | `/api/loans/status/{status}` | Filter by status | USER, ADMIN |
| GET | `/api/loans/type/{loanType}` | Filter by loan type | USER, ADMIN |
| GET | `/api/loans/search?name=` | Search by applicant name | USER, ADMIN |
| GET | `/api/loans/summary` | Portfolio summary/dashboard | USER, ADMIN |
| PUT | `/api/loans/{id}` | Update loan (PENDING only) | ADMIN |
| PATCH | `/api/loans/{id}/status` | Update loan status | ADMIN |
| DELETE | `/api/loans/{id}` | Delete loan | ADMIN |

---

## ⚡ Quick Start

### Prerequisites
- Java 17+
- Maven 3.6+

### Run the Application

```bash
git clone https://github.com/Satya8318/bank-loan-management.git
cd bank-loan-management
mvn spring-boot:run
```

Application starts at: `http://localhost:8080`

---

## 🔐 Default Credentials

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `user` | `user123` | USER |

---

## 📖 How to Use (Step-by-Step)

**Step 1 – Login to get JWT token:**
```bash
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**Step 2 – Use token in all subsequent requests:**
```
Authorization: Bearer <your-token-here>
```

**Step 3 – Apply for a loan:**
```bash
POST http://localhost:8080/api/loans
Authorization: Bearer <token>
Content-Type: application/json

{
  "applicantName": "Rahul Sharma",
  "email": "rahul@example.com",
  "phone": "9876543210",
  "loanType": "HOME_LOAN",
  "principalAmount": 2500000,
  "interestRate": 8.5,
  "tenureMonths": 240
}
```

---

## 📊 Loan Status Workflow

```
PENDING → UNDER_REVIEW → APPROVED → DISBURSED → CLOSED
                     ↘ REJECTED
```

---

## 🗄️ Database Console

H2 in-memory console available at: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:loandb`
- Username: `sa`
- Password: *(empty)*

---

## 📚 API Documentation (Swagger)

Interactive Swagger UI: `http://localhost:8080/swagger-ui.html`

---

## 🧪 Running Tests

```bash
mvn test
```

---

## 👨‍💻 Author

**Satya Prakash Kushwaha**  
Java Backend Developer | 3+ Years | BFSI Domain  
📧 sp4889604@gmail.com  
🔗 [GitHub](https://github.com/Satya8318) | [LinkedIn](https://linkedin.com/in/your-profile)

---

## 📌 Related Projects

- [Payment Management REST API](https://github.com/Satya8318/payment-management-rest-api)
