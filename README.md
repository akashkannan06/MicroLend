# MicroLend
<<<<<<< HEAD
## Microfinance Rural Lending Management System

### 1. Project Overview
MicroLend is a comprehensive digital solution designed for rural microfinance operations. It bridges the gap between intricate backend financial logic and user-friendly daily operations, providing tools for loan officers, branch managers, and administrative staff to manage loans, borrowers, Joint Liability Groups (JLGs), and collections efficiently.

### 2. Problem Statement
Rural microfinance institutions often rely on manual, paper-based processes for tracking loans, managing collections, and handling disbursements. This leads to inefficiencies, higher delinquency rates, lack of real-time insights, and difficulty in regulatory reporting and branch management.

### 3. Objectives
- Digitize and streamline the entire rural lending lifecycle.
- Improve collection efficiency and track staff performance.
- Support Joint Liability Groups (JLG) which are core to microfinance.
- Automate accounting, auditing, and regulatory reporting.
- Enhance operational transparency across the branch hierarchy.

### 4. Key Features
- **Role-Based Access Control (RBAC):** Distinct interfaces for Loan Officers, Branch Managers, and Admins.
- **JLG Management:** Support for Joint Liability Group creation and tracking.
- **End-to-End Loan Lifecycle:** Application, Approval, Disbursement, and Repayment.
- **Field Collections:** Digital collection sheets and cash reconciliation.
- **Branch & Staff Management:** Hierarchy support, officer targets, and incentive calculation.
- **Disbursements & NACH:** Support for NEFT/RTGS, UPI, and Cash disbursement workflows.

### 5. Main Modules
- **Borrower Management:** KYC, onboarding, and tracking.
- **Loan Products & Applications:** Configurable products and application processing.
- **Active Loans & Disbursements:** Tracking active portfolio and funding.
- **Collections & Recovery:** Field collection sheets and delinquency tracking.
- **Micro-Insurance:** Management of associated policies.
- **Accounting & Analytics:** General ledger, journal entries, and regulatory reporting.

### 6. System Architecture
The application follows a monolithic client-server architecture.

```text
+-------------------+       +-----------------------+       +-------------------+
|   React Client    |       |   Spring Boot API     |       |    PostgreSQL     |
|   (Vite, npm)     | <---> |   (REST, Java 17)     | <---> |    Database       |
+-------------------+       +-----------------------+       +-------------------+
```

### 7. Technology Stack
- **Frontend:** React, Vite, JavaScript, CSS.
- **Backend:** Java, Spring Boot, Spring Data JPA, Spring Security.
- **Database:** PostgreSQL, Flyway for migrations.
- **Documentation/Testing:** Swagger (OpenAPI), JUnit.

### 8. Security
- **Authentication:** JWT (JSON Web Tokens) based stateless authentication.
- **Encryption:** Configurable PAN/sensitive data encryption at rest.
- **RBAC:** Strictly enforced role-based API access.

### 9. Database
- Relational schema managed via Flyway.
- Support for complex hierarchies (branches) and financial transactions.

### 10. Main Lending Workflow
1. **Application:** Borrower (individual or JLG) applies for a loan product.
2. **Approval:** Application is reviewed and approved by management.
3. **Disbursement:** Penny-drop verification, followed by NEFT/UPI/Cash processing. Loan becomes `ACTIVE`.
4. **Collection:** Regular EMI tracking via NACH, UPI links, or field cash collections.
5. **Reconciliation:** End-of-day teller cash reconciliation and automated accounting entries.

### 11. Project Structure
```text
microfinance-lending-system/
├── backend/            # Spring Boot Application
├── frontend/           # React + Vite Application
├── scripts/            # Utility Python Scripts
├── docs/               # Project Documentation & Screenshots
└── .env.example        # Environment variable template
```

### 12. Prerequisites
- **Java 17+**
- **Maven** (Wrapper included)
- **Node.js** (v16+)
- **PostgreSQL** (v13+)

### 13. Environment Configuration
1. Copy `.env.example` to `.env` or set them up in your IDE.
2. Configure your local environment variables (e.g., `DB_PASSWORD`). Do **not** commit `.env` to version control.

### 14. Backend Setup
```bash
cd backend
# Ensure PostgreSQL is running and a database named 'microfinance' exists.
./mvnw clean install -DskipTests
```

### 15. Frontend Setup
```bash
cd frontend
npm install
```

### 16. Running the Application
**Backend:**
```bash
cd backend
./mvnw spring-boot:run
```
**Frontend:**
```bash
cd frontend
npm run dev
```

### 17. API Documentation / Swagger
Once the backend is running, the Swagger UI is available at:
`http://localhost:8081/swagger-ui.html`

### 18. Testing
The backend includes a comprehensive JUnit test suite ensuring business logic integrity across all modules.
- **Result:** 107 tests executed, 107 passed, 0 failures, 0 errors, BUILD SUCCESS.

### 19. Screenshots

| Login | Dashboard |
|-------|-----------|
| ![Login](docs/screenshots/01_Login.png) | ![Dashboard](docs/screenshots/02_Dashboard.png) |

| Borrower Management | Loan Applications |
|---------------------|-------------------|
| ![Borrowers](docs/screenshots/03_BorrowerManagement.png) | ![Applications](docs/screenshots/04_LoanApplications.png) |

| Active Loans | Accounting |
|--------------|------------|
| ![Active Loans](docs/screenshots/05_ActiveLoans.png) | ![Accounting](docs/screenshots/13_Accounting.png) |

### 20. Project Documentation
Detailed documentation is available in the `docs/` folder:
- [Software Requirements Specification (SRS)](docs/SRS_15_Microfinance_Rural_Lending_Management_System.pdf)
- [Implementation Plan (FR12)](docs/implementation_plan.md)
- [System Walkthrough (FR11)](docs/walkthrough.md)
- [Final Lab Report](docs/MicroLend_Final_Lab_Report.docx)
- [Final Presentation](docs/MicroLend_Final_Project_Presentation.pdf)

### 21. Future Enhancements
- True integration with Payment Gateways (currently mocked).
- SMS/Email notification provider integrations.
- Advanced AI-based delinquency prediction models.

### 22. Author / Project Information
**Microfinance Rural Lending Management System**
Semester Project Submission - Version 1.0
=======
A Full-Stack Microfinance and Rural Lending Management System built with Spring Boot, React, and PostgreSQL.
>>>>>>> d815624cc461814cd4b4066ab00b52cc50bf5eaf
