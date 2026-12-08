
# MicroLend
### Microfinance Rural Lending Management System

A full-stack digital lending management platform designed to streamline rural microfinance operations using **Java Spring Boot, React, and PostgreSQL**.

---

## 1. Project Overview

MicroLend is a comprehensive digital solution developed to simplify and manage rural microfinance operations. It bridges the gap between complex financial processes and day-to-day branch operations by providing an integrated platform for loan officers, branch managers, and administrators.

The system supports the complete lending lifecycle, including borrower onboarding, Joint Liability Group (JLG) management, loan applications, approvals, disbursements, repayments, collections, accounting, and reporting.

## 2. Problem Statement

Rural microfinance institutions often depend on manual and paper-based processes for managing borrowers, tracking loans, processing disbursements, and recording collections.

These traditional methods can result in:
- Inefficient loan processing and collection management.
- Increased chances of human error.
- Difficulty tracking overdue payments and loan recovery.
- Limited visibility into branch and staff performance.
- Challenges in financial reporting and operational monitoring.

MicroLend addresses these challenges through a centralized digital lending management system.

## 3. Project Objectives

- Digitize and streamline the rural lending lifecycle.
- Simplify borrower onboarding and loan processing.
- Improve collection efficiency and repayment tracking.
- Support Joint Liability Group (JLG) operations.
- Automate accounting, auditing, and financial reporting.
- Improve operational transparency across branches.
- Provide role-based access to different categories of users.

## 4. Key Features

- **Role-Based Access Control (RBAC):** Separate access permissions for administrators, branch managers, and loan officers.
- **Borrower Management:** Borrower registration, KYC information, and profile management.
- **JLG Management:** Creation and tracking of Joint Liability Groups.
- **Loan Lifecycle Management:** Loan applications, verification, approvals, and active loan tracking.
- **Disbursement Management:** Tracking of loan disbursement workflows.
- **Field Collections:** Collection tracking, repayment records, and cash reconciliation.
- **Delinquency & Recovery:** Monitoring overdue loans and recovery activities.
- **Accounting & General Ledger:** Double-entry accounting, journal entries, and financial statements.
- **Branch & Staff Management:** Branch hierarchy, staff performance, and operational monitoring.
- **Micro-Insurance:** Management of insurance-related records.
- **Reporting & Analytics:** Financial, operational, and regulatory reporting.

## 5. Main Modules

| Module | Description |
|---|---|
| Authentication | Secure login and role-based access |
| Borrower Management | Borrower onboarding and KYC |
| JLG Management | Joint Liability Group management |
| Loan Products & Applications | Loan configuration and application processing |
| Active Loans | Active loan portfolio tracking |
| Disbursements | Loan disbursement management |
| Collections & Recovery | EMI tracking, collections, and recovery |
| Delinquency Management | Overdue loan monitoring |
| Micro-Insurance | Insurance policy management |
| Accounting & General Ledger | Financial transactions and double-entry accounting |
| Branch & Staff Management | Branch operations and staff monitoring |
| Notifications | Notification and communication management |
| Regulatory Reporting | Financial and operational reports |

## 6. System Architecture

MicroLend follows a monolithic client-server architecture with a React frontend communicating with a Spring Boot REST API, which interacts with a PostgreSQL relational database.

```text
+-------------------+       +-----------------------+       +-------------------+
|                   |       |                       |       |                   |
|   React Client    | <---> |   Spring Boot API     | <---> |    PostgreSQL     |
|   (Vite, npm)     |       |   (REST, Java 17)     |       |    Database       |
|                   |       |                       |       |                   |
+-------------------+       +-----------------------+       +-------------------+
```

## 7. Technology Stack

### Frontend
- React
- Vite
- JavaScript
- HTML5
- CSS3
- Axios

### Backend
- Java 17
- Spring Boot 3.x
- Spring Data JPA
- Hibernate
- Spring Security
- JWT Authentication
- Maven

### Database
- PostgreSQL
- Flyway Database Migrations

### Documentation & Testing
- Swagger / OpenAPI
- JUnit
- Maven Testing

## 8. Security Features

- JWT-based stateless authentication.
- Role-Based Access Control (RBAC).
- Protected REST API endpoints.
- Configurable encryption for sensitive PAN information.
- Environment-based configuration for credentials and secret keys.

## 9. Database Design

The application uses PostgreSQL as its relational database.

Key database capabilities include:
- Structured relational data management.
- Entity relationships for borrowers, loans, branches, and transactions.
- Database version control using Flyway migrations.
- Support for financial transactions and accounting records.
- Data consistency through JPA and Hibernate.

## 10. Main Lending Workflow

1. **Borrower Registration:** A borrower is registered with the required personal and KYC information.
2. **JLG Formation:** Eligible borrowers can be organized into Joint Liability Groups.
3. **Loan Application:** A borrower or group applies for a suitable loan product.
4. **Loan Approval:** The application is reviewed and processed by authorized staff.
5. **Disbursement:** Approved loans are processed through the configured disbursement workflow.
6. **Repayment & Collections:** EMI payments and field collections are recorded and tracked.
7. **Reconciliation:** Collection records and financial transactions are reconciled.
8. **Reporting:** Loan performance, overdue accounts, and financial information are available for monitoring.

## 11. Project Structure

```text
microfinance-lending-system/
│
├── backend/             # Spring Boot REST API
│
├── frontend/            # React + Vite application
│
├── scripts/             # Utility Python scripts
│
├── docs/                # Project documentation and reports
│
├── .env.example         # Environment variable template
│
├── .gitignore
│
└── README.md
```

## 12. Prerequisites

Make sure the following software is installed:

- Java 17 or later
- Node.js and npm
- PostgreSQL 13 or later
- Git

The project includes a Maven wrapper, so a separate Maven installation is not required.

## 13. Environment Configuration

Before running the backend, configure the required environment variables.

Refer to `.env.example` for the configuration format.

Important variables include:

```env
DB_PASSWORD=your_database_password
JWT_SECRET=your_jwt_secret
PAN_ENCRYPTION_KEY=your_encryption_key
```

Set these variables in your local environment or IDE run configuration.

**Important:** Do not commit actual passwords, encryption keys, or secret credentials to GitHub.

Make sure PostgreSQL is running and the required database is configured.

## 14. Backend Setup

Open a terminal and navigate to the backend directory:

```bash
cd backend
```

Run the application using the Maven wrapper:

**Windows:**
```powershell
.\mvnw spring-boot:run
```

**Linux / macOS:**
```bash
./mvnw spring-boot:run
```

The backend API runs at:

`http://localhost:8081`

## 15. Frontend Setup

Open another terminal and navigate to the frontend directory:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

The frontend application runs at:

`http://localhost:5173`

## 16. API Documentation

MicroLend provides API documentation through Swagger / OpenAPI.

Once the backend is running, access Swagger UI at:

`http://localhost:8081/swagger-ui.html`

## 17. Testing

The backend includes a JUnit test suite to validate application functionality and business logic.

**Latest recorded backend test results:**

| Test Metric | Result |
|---|---:|
| Tests Executed | 107 |
| Tests Passed | 107 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build Status | BUILD SUCCESS |

The frontend production build was also verified successfully using:

```bash
npm run build
```

## 18. Application Screenshots

The following screenshots showcase the application's user interface and key modules.

### Login & Dashboard

| Login | Dashboard |
|---|---|
| ![Login](docs/screenshots/01_Login.png) | ![Dashboard](docs/screenshots/02_Dashboard.png) |

### Borrower & Loan Management

| Borrower Management | Loan Applications |
|---|---|
| ![Borrowers](docs/screenshots/03_BorrowerManagement.png) | ![Applications](docs/screenshots/04_LoanApplications.png) |

### Active Loans & Accounting

| Active Loans | Accounting |
|---|---|
| ![Active Loans](docs/screenshots/05_ActiveLoans.png) | ![Accounting](docs/screenshots/13_Accounting.png) |

## 19. Project Documentation

Detailed project documentation is available in the `docs/` directory.

- **Software Requirements Specification (SRS):** `docs/SRS_15_Microfinance_Rural_Lending_Management_System.pdf`
- **Implementation Plan:** `docs/implementation_plan.md`
- **System Walkthrough:** `docs/walkthrough.md`
- **Final Lab Report:** `docs/MicroLend_Final_Lab_Report.docx`
- **Final Project Presentation:** `docs/MicroLend_Final_Project_Presentation.pdf`

Refer to the repository's `docs/` directory for additional technical documentation, database design, testing reports, and UI/UX documentation.

## 20. Future Enhancements

- Integration with live payment gateways.
- Automated SMS and email notification services.
- Advanced delinquency prediction and risk analysis.
- Improved mobile support for field collection operations.
- Enhanced analytics and reporting capabilities.
- Integration with external financial verification services.

## 21. Project Information

**Project Title:** Microfinance Rural Lending Management System  
**Project Name:** MicroLend  
**Project Type:** Academic Full-Stack Application Development Project  
**Version:** 1.0

### Developed By

**Akash Kannan**  
B.Tech – Information Technology  
Sri Krishna College of Engineering and Technology  
Coimbatore, Tamil Nadu, India

---

<p align="center">
  <strong>MicroLend – Simplifying Rural Lending Through Technology</strong>
</p>
