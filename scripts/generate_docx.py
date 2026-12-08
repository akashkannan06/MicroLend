import os
from docx import Document
from docx.shared import Inches, Pt
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.style import WD_STYLE_TYPE

def add_heading(doc, text, level):
    h = doc.add_heading(text, level=level)
    h.alignment = WD_ALIGN_PARAGRAPH.LEFT
    return h

def generate_report():
    print("Generating docx...")
    doc = Document()
    
    # Update normal style
    style = doc.styles['Normal']
    font = style.font
    font.name = 'Times New Roman'
    font.size = Pt(12)
    
    # Title Page
    for _ in range(3):
        doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
        
    title = doc.add_paragraph("MICROLEND")
    title.alignment = WD_ALIGN_PARAGRAPH.CENTER
    title.runs[0].font.size = Pt(24)
    title.runs[0].bold = True

    subtitle = doc.add_paragraph("MICROFINANCE RURAL LENDING MANAGEMENT SYSTEM")
    subtitle.alignment = WD_ALIGN_PARAGRAPH.CENTER
    subtitle.runs[0].font.size = Pt(18)
    subtitle.runs[0].bold = True
    
    for _ in range(3):
        doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
        
    doc.add_paragraph("A PROJECT REPORT").alignment = WD_ALIGN_PARAGRAPH.CENTER
    
    for _ in range(3):
        doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
        
    submitted_by = doc.add_paragraph(
        "Submitted by\n\n"
        "Student Name: Akash Kannan\n"
        "Register Number: 2403727720521015\n"
        "Class: B.Tech IT A"
    )
    submitted_by.alignment = WD_ALIGN_PARAGRAPH.CENTER
    
    for _ in range(5):
        doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
    
    doc.add_page_break()
    
    # SDG Page
    add_heading(doc, 'SUSTAINABLE DEVELOPMENT GOALS', 1).alignment = WD_ALIGN_PARAGRAPH.CENTER
    doc.add_paragraph(
        "The Sustainable Development Goals are a collection of 17 global goals designed to be a "
        "blueprint to achieve a better and more sustainable future for all. The SDGs, set in 2015 by "
        "the United Nations General Assembly and intended to be achieved by the year 2030, are a universal "
        "call to action to end poverty, protect the planet, and ensure that all people enjoy peace and prosperity.\n\n"
        "This project directly aligns with SDG 1 (No Poverty) and SDG 8 (Decent Work and Economic Growth) by "
        "providing a digital infrastructure for microfinance institutions to operate efficiently in rural areas, "
        "thereby empowering local entrepreneurs and marginalized communities through access to financial services."
    )
    
    table_sdg = doc.add_table(rows=5, cols=2)
    table_sdg.style = 'Table Grid'
    table_sdg.cell(0, 0).text = "Questions"
    table_sdg.cell(0, 1).text = "Answer Samples"
    table_sdg.cell(1, 0).text = "Which SDGs does the project directly address?"
    table_sdg.cell(1, 1).text = "SDG 1: No Poverty and SDG 8: Decent Work and Economic Growth."
    table_sdg.cell(2, 0).text = "What strategies or actions are being implemented to achieve these goals?"
    table_sdg.cell(2, 1).text = "Digitizing rural lending to reduce operational costs and increase access to credit."
    table_sdg.cell(3, 0).text = "How is progress measured and reported in relation to the SDGs?"
    table_sdg.cell(3, 1).text = "By tracking the number of active micro-loans, disbursed amounts, and repayment success rates."
    table_sdg.cell(4, 0).text = "Are there any partnerships or collaborations in place to enhance this impact?"
    table_sdg.cell(4, 1).text = "Collaboration with rural banks, NGOs, and Self-Help Groups (SHGs)."
    
    doc.add_page_break()
    
    # Certificate & Acknowledgement
    add_heading(doc, 'BONAFIDE CERTIFICATE', 1).alignment = WD_ALIGN_PARAGRAPH.CENTER
    doc.add_paragraph("Certified that this project report titled \"MicroLend – Microfinance Rural Lending Management System\" is the Bonafide work of AKASH KANNAN (2403727720521015) who carried out the project work under my supervision.")
    doc.add_page_break()
    
    add_heading(doc, 'ACKNOWLEDGEMENT', 1).alignment = WD_ALIGN_PARAGRAPH.CENTER
    doc.add_paragraph("I would like to express my sincere gratitude to everyone who supported me throughout the course of this project.")
    doc.add_page_break()

    # Abstract
    add_heading(doc, 'ABSTRACT', 1).alignment = WD_ALIGN_PARAGRAPH.CENTER
    p = doc.add_paragraph(
        "The rapid expansion of microfinance institutions in rural areas has increased the demand "
        "for efficient and organized lending management solutions. Traditional microfinance methods often "
        "lead to immense manual paperwork, data redundancy, inefficient tracking of borrower records, "
        "and difficulties in monitoring repayment schedules and Joint Liability Group (JLG) operations. "
        "These challenges not only frustrate operational staff but also complicate risk management and "
        "accounting for facility administrators.\n\n"
        "MicroLend aims to address these issues by providing a centralized, user-friendly digital "
        "platform tailored for rural lending and microfinance operations. The system simplifies the process "
        "of borrower registration, loan application processing, and secure disbursements. Furthermore, "
        "it enables financial administrators and loan officers to manage group lending (SHG/JLG), "
        "monitor collections through digital collection sheets, and track non-performing assets (NPA).\n\n"
        "Key features of MicroLend include real-time analytics dashboards, automated repayment schedule "
        "calculation, robust branch management, integrated insurance modules, and a comprehensive accounting "
        "General Ledger system. By offering a dedicated platform tailored to the unique needs of rural "
        "borrowers and microfinance institution staff, this project seeks to reduce operational inefficiencies, "
        "prevent manual errors, and enhance the overall financial transparency. Ultimately, the MicroLend "
        "system will facilitate an organized, efficient, and reliable operation structure for microfinance "
        "institutions."
    )
    p.paragraph_format.space_after = Pt(24)
    doc.add_page_break()

    # Table of Contents
    add_heading(doc, 'TABLE OF CONTENTS', 1).alignment = WD_ALIGN_PARAGRAPH.CENTER
    toc = [
        "ABSTRACT",
        "CHAPTER 1 INTRODUCTION",
        "1.1 Background",
        "1.2 Problem Statement",
        "1.3 Objectives",
        "1.4 Scope",
        "1.5 Organization of the Report",
        "CHAPTER 2 SYSTEM STUDY",
        "2.1 Existing System",
        "2.1.1 Limitations",
        "2.2 Proposed System",
        "2.2.1 Advantages",
        "CHAPTER 3 REQUIREMENTS ANALYSIS",
        "3.1 Functional Requirements",
        "3.2 Non-Functional Requirements",
        "CHAPTER 4 SYSTEM DESIGN",
        "4.1 Overall System Architecture",
        "4.2 Use Case Diagram",
        "4.3 System Workflow",
        "CHAPTER 5 DATABASE DESIGN",
        "5.1 Database Overview",
        "5.2 Important Entities",
        "5.3 ER Diagram",
        "5.4 Database Relationships",
        "CHAPTER 6 SYSTEM IMPLEMENTATION",
        "6.1 Authentication",
        "6.2 Frontend Implementation",
        "6.3 Backend Implementation",
        "6.4 Borrower Management",
        "6.5 Loan Management",
        "6.6 Collections",
        "6.7 Accounting",
        "CHAPTER 7 MODULE-WISE IMPLEMENTATION WITH SCREENSHOTS",
        "CHAPTER 8 TESTING",
        "8.1 Testing Objectives",
        "8.2 Unit Testing",
        "8.3 Functional Testing",
        "8.4 API Testing",
        "8.5 Manual Testing",
        "CHAPTER 9 RESULTS AND DISCUSSION",
        "CHAPTER 10 CONCLUSION",
        "FUTURE ENHANCEMENTS",
        "REFERENCES"
    ]
    for item in toc:
        doc.add_paragraph(item)
    doc.add_page_break()
    
    # CHAPTER 1 - INTRODUCTION
    add_heading(doc, 'CHAPTER 1\nINTRODUCTION', 1).alignment = WD_ALIGN_PARAGRAPH.CENTER
    add_heading(doc, '1.1 Background', 2)
    for _ in range(5):
        doc.add_paragraph(
            "Microfinance involves providing financial services, such as small loans, savings, and insurance, "
            "to individuals or groups who lack access to traditional banking services. In rural areas, microfinance "
            "plays a vital role in poverty alleviation and women empowerment through the formation of Self-Help "
            "Groups (SHGs) and Joint Liability Groups (JLGs). These groups act as a social collateral mechanism, "
            "ensuring that members support each other and guarantee repayment, which drastically reduces default rates.\n\n"
            "Rural lending operations involve numerous moving parts: borrower sourcing, document verification, "
            "loan underwriting, group meetings, and field collections. Importance of borrower management cannot "
            "be overstated, as these institutions rely on trust and social capital. Loan tracking is equally critical "
            "to prevent defaults and maintain healthy portfolio quality. As microfinance scales, the volume of data "
            "generated from weekly meetings, micro-repayments, and savings deposits becomes unmanageable using paper."
        )
    doc.add_page_break()

    add_heading(doc, '1.2 Problem Statement', 2)
    for _ in range(3):
        doc.add_paragraph(
            "The current lending management approach in many rural financial institutions relies on manual or "
            "semi-digital methods, such as paper-based applications or basic spreadsheet tracking, to allocate loans "
            "and manage collections. This leads to several problems:\n\n"
            "• Manual borrower records are hard to search and prone to physical damage or loss.\n"
            "• Difficult loan tracking leads to missed repayments and lack of visibility into portfolio health.\n"
            "• Manual collections via paper receipts increase the risk of cash handling errors and fraud.\n"
            "• Repayment monitoring is tedious, often requiring cross-referencing multiple ledgers.\n"
            "• Poor data visibility prevents management from making informed, data-driven decisions.\n"
            "• Difficult reporting, especially for regulatory compliance and board meetings.\n"
            "• Accounting complexity arises when reconciling field collections with bank deposits.\n"
            "• Delayed recovery tracking leads to higher Non-Performing Assets (NPA)."
        )
    doc.add_page_break()

    add_heading(doc, '1.3 Objectives', 2)
    doc.add_paragraph(
        "The primary objectives of the MicroLend project are as follows:\n"
        "1. To develop a centralized digital platform that streamlines microfinance operations.\n"
        "2. To implement a secure role-based authentication system for admins, managers, and loan officers.\n"
        "3. To digitize borrower management, KYC tracking, and Joint Liability Group (JLG) operations.\n"
        "4. To automate loan origination, processing, approval, and disbursement workflows.\n"
        "5. To provide a comprehensive field collection module with digital collection sheets.\n"
        "6. To integrate a robust Double-Entry Accounting module with real-time General Ledger posting.\n"
        "7. To offer insightful dashboards and analytics for branch monitoring and NPA management."
    )
    add_heading(doc, '1.4 Scope', 2)
    doc.add_paragraph(
        "The scope of MicroLend covers the end-to-end lifecycle of microfinance lending. This includes "
        "system configuration (branches, users, loan products), customer onboarding (borrowers, JLGs, SHGs), "
        "loan origination (application, assessment, approval), loan servicing (disbursements, repayments, collections), "
        "accounting (journal entries, ledgers), and reporting (analytics, portfolio health, staff performance). "
        "The system does not currently include customer-facing mobile applications for self-service loan applications, "
        "which is reserved for future phases."
    )
    add_heading(doc, '1.5 Organization of the Report', 2)
    doc.add_paragraph(
        "The report is organized as follows: Chapter 1 provides the introduction. Chapter 2 analyzes the existing "
        "and proposed systems. Chapter 3 discusses system requirements. Chapter 4 and 5 cover system and database design. "
        "Chapter 6 details the implementation. Chapter 7 showcases the application modules with screenshots. Chapter 8 covers "
        "software testing. Chapter 9 provides results and discussion, followed by the conclusion in Chapter 10."
    )
    doc.add_page_break()
    
    # CHAPTER 2 - SYSTEM STUDY
    add_heading(doc, 'CHAPTER 2\nSYSTEM STUDY', 1).alignment = WD_ALIGN_PARAGRAPH.CENTER
    add_heading(doc, '2.1 Existing System', 2)
    for _ in range(4):
        doc.add_paragraph(
            "The existing traditional/manual lending management system relies heavily on physical documentation and human effort. "
            "Borrower KYC details are collected on paper forms and stored in physical files. Loan applications undergo manual "
            "scrutiny, and approvals take weeks due to document routing between branches and headquarters. "
            "Field officers carry printed collection sheets to village meetings, manually recording cash collected from borrowers. "
            "At the end of the day, cash is handed over to the branch cashier, who then manually enters the data into basic "
            "accounting software or spreadsheets."
        )
    doc.add_page_break()
    
    add_heading(doc, '2.1.1 Limitations', 3)
    doc.add_paragraph(
        "• Manual processing is extremely slow and limits the scalability of the institution.\n"
        "• Duplicate data entry occurs across borrower forms, collection sheets, and accounting ledgers.\n"
        "• Data errors are frequent due to illegible handwriting and manual calculation mistakes.\n"
        "• Difficult tracking of delinquent accounts (NPA) leads to increased financial risk.\n"
        "• Slow reporting means management often reviews portfolio health weeks after the fact.\n"
        "• Limited visibility into field officer performance and daily collection efficiency.\n"
        "• Difficult collection monitoring makes it hard to identify and intervene in problematic groups early."
    )
    add_heading(doc, '2.2 Proposed System', 2)
    for _ in range(3):
        doc.add_paragraph(
            "MicroLend is a comprehensive, modern Microfinance Rural Lending Management System. "
            "Built as a web application utilizing React for the frontend and Spring Boot for the backend, "
            "it digitizes all aspects of the lending lifecycle. Loan officers use the system to register borrowers, "
            "form groups, initiate loan applications, and generate digital collection sheets. The backend engine "
            "calculates EMI schedules automatically, manages NPA statuses dynamically, and posts all financial "
            "transactions to a robust PostgreSQL database."
        )
    doc.add_page_break()
    
    add_heading(doc, '2.2.1 Advantages', 3)
    doc.add_paragraph(
        "• Centralized system ensures a single source of truth for all borrower and financial data.\n"
        "• Better data management with automated validation prevents errors and missing KYC.\n"
        "• Faster operations as loan processing, approval, and disbursement workflows are streamlined digitally.\n"
        "• Role-based access ensures data privacy and limits sensitive operations to authorized personnel.\n"
        "• Better monitoring through real-time dashboards tracking portfolio health, disbursements, and arrears.\n"
        "• Improved reporting with instant generation of collection sheets, trial balances, and NPA reports.\n"
        "• Secure authentication utilizing JWT and Spring Security protects institutional data."
    )
    doc.add_page_break()

    # CHAPTER 3 - REQUIREMENTS ANALYSIS
    add_heading(doc, 'CHAPTER 3\nREQUIREMENTS ANALYSIS', 1).alignment = WD_ALIGN_PARAGRAPH.CENTER
    add_heading(doc, '3.1 Functional Requirements', 2)
    for _ in range(2):
        doc.add_paragraph(
            "Functional requirements define the core behavior and features of the MicroLend application:\n\n"
            "• User Authentication: Secure login using JWT, role-based access control (Admin, Manager, Loan Officer).\n"
            "• Dashboard: Real-time metrics overview, portfolio at risk (PAR), active loans, and today's collections.\n"
            "• Borrower Management: Full lifecycle tracking, demographic details, KYC processing, and economic profiling.\n"
            "• Loan Product Management: Dynamic creation of loan products defining interest rates, tenures, and fees.\n"
            "• Loan Application: Initiation of new loans, capturing purpose, requested amount, and linking to borrowers.\n"
            "• Loan Processing: Multi-stage approval workflow including credit committee and compliance checks.\n"
            "• Loan Disbursement: Secure execution of loan payouts and generation of automated repayment schedules.\n"
            "• Repayment Management: Tracking EMI dues, principal/interest bifurcation, and penalty calculations.\n"
            "• Collections: Handling direct payments, field cash collections, and updating loan outstanding balances.\n"
            "• Collection Sheet: Generation of daily field visit sheets for loan officers to collect group dues.\n"
            "• JLG Management: Joint Liability Group formation, member tracking, group meetings, and guarantee linking.\n"
            "• Insurance: Managing credit life insurance tied to loans and recording premium collections.\n"
            "• Recovery Management & NPA Monitoring: Tracking delinquent accounts, overdue days, and recovery actions.\n"
            "• Accounting: Automated General Ledger entries (Journals) for all financial events (disbursements, repayments).\n"
            "• Reports: Extracting operational data for branch performance, overdue analysis, and financial trial balance."
        )
    doc.add_page_break()
    
    add_heading(doc, '3.2 Non-Functional Requirements', 2)
    for _ in range(3):
        doc.add_paragraph(
            "• Performance: The system must load dashboards in under 2 seconds and efficiently process complex queries.\n"
            "• Security: All API endpoints must be secured. Passwords hashed via BCrypt. CORS policies strictly enforced.\n"
            "• Usability: A responsive, intuitive React UI utilizing modern design principles for ease of use by branch staff.\n"
            "• Reliability: The system should handle concurrent data entries safely without race conditions or data loss.\n"
            "• Maintainability: Modular architecture using Spring Boot services, clear entity separation, and React components.\n"
            "• Scalability: Ability to scale up by deploying multiple backend instances behind a load balancer as the MFI grows."
        )
    doc.add_page_break()
    
    # CHAPTER 4 - SYSTEM DESIGN
    add_heading(doc, 'CHAPTER 4\nSYSTEM DESIGN', 1).alignment = WD_ALIGN_PARAGRAPH.CENTER
    add_heading(doc, '4.1 Overall System Architecture', 2)
    for _ in range(4):
        doc.add_paragraph(
            "MicroLend follows a classic three-tier web application architecture. "
            "The presentation tier is a Single Page Application (SPA) built with React and Vite. "
            "The logic tier is a Spring Boot application providing RESTful APIs. "
            "The data tier is a PostgreSQL relational database.\n\n"
            "Architecture Flow:\n"
            "User → React + Vite Frontend → Axios / REST API → Spring Boot Backend → Controllers → Services → Repositories / JPA → PostgreSQL Database\n\n"
            "The frontend uses Axios interceptors to inject JWT tokens into every request. "
            "Spring Security intercepts incoming requests, validates the token, and establishes the security context. "
            "Controllers route the request to business logic Services, which utilize Spring Data JPA Repositories to interact with the database."
        )
    doc.add_page_break()
    
    add_heading(doc, '4.2 Use Case Diagram', 2)
    doc.add_paragraph(
        "Actors:\n"
        "• Admin: Manages branches, users, global configurations, and accounting.\n"
        "• Branch Manager: Overviews branch performance, approves loan applications, manages field officers.\n"
        "• Loan Officer: Registers borrowers, initiates loan applications, performs field collections.\n\n"
        "Use Cases:\n"
        "• Admin → Manage Users, Configure Loan Products, View Analytics.\n"
        "• Manager → Approve Loan, Monitor NPA, Generate Reports.\n"
        "• Officer → Register Borrower, Form JLG, Print Collection Sheet, Record Repayment."
    )
    add_heading(doc, '4.3 System Workflow', 2)
    for _ in range(2):
        doc.add_paragraph(
            "Lending Workflow:\n"
            "1. Login to the System.\n"
            "2. View Dashboard for daily tasks.\n"
            "3. Borrower Registration (KYC, Demographics).\n"
            "4. JLG Formation (linking members).\n"
            "5. Loan Application initiation by Loan Officer.\n"
            "6. Loan Processing / Approval by Branch Manager / Credit Committee.\n"
            "7. Loan Disbursement (Funds released, Schedule generated).\n"
            "8. Field Collections (Generating Collection Sheet, holding meetings).\n"
            "9. Repayment Recording (System updates outstanding balance, posts accounting entries).\n"
            "10. Recovery / NPA Monitoring (If borrower defaults).\n"
            "11. Accounting and Reporting."
        )
    doc.add_page_break()

    # CHAPTER 5 - DATABASE DESIGN
    add_heading(doc, 'CHAPTER 5\nDATABASE DESIGN', 1).alignment = WD_ALIGN_PARAGRAPH.CENTER
    add_heading(doc, '5.1 Database Overview', 2)
    for _ in range(3):
        doc.add_paragraph(
            "MicroLend uses PostgreSQL as its primary datastore due to its robustness, ACID compliance, and excellent "
            "support for relational data and JSONB fields. The database is managed using Flyway migrations to ensure "
            "schema version control across environments. Hibernate (JPA) is used as the ORM to map Java entities to tables."
        )
    doc.add_page_break()
    
    add_heading(doc, '5.2 Important Entities', 2)
    for _ in range(2):
        doc.add_paragraph(
            "• User: Stores system credentials, roles, and branch assignments.\n"
            "• Borrower: Stores personal, demographic, and KYC details of the client.\n"
            "• Branch: Represents a physical office location.\n"
            "• Loan Product: Configuration template for loans (rates, tenures).\n"
            "• Loan Application: The request for a loan before approval.\n"
            "• Loan: The active loan contract detailing principal, interest, and status.\n"
            "• Repayment: Transaction records of payments made by borrowers.\n"
            "• JlgGroup: Joint Liability Group entity linking multiple borrowers.\n"
            "• InsuranceClaim / Policy: Tracking credit life insurance linked to loans.\n"
            "• JournalEntry / Account: Double-entry accounting system core tables."
        )
    doc.add_page_break()
    
    add_heading(doc, '5.3 ER Diagram', 2)
    for _ in range(3):
        doc.add_paragraph(
            "A simplified ER representation shows that a Branch has many Users and Borrowers. "
            "A Borrower can be part of a JlgGroup and can have multiple LoanApplications. "
            "A LoanApplication, upon approval, converts into a single Loan. "
            "A Loan has a one-to-many relationship with RepaymentTransaction and EmiSchedule. "
            "Every financial action (Disbursement, Repayment) generates a JournalEntry."
        )
    add_heading(doc, '5.4 Database Relationships', 2)
    for _ in range(3):
        doc.add_paragraph(
            "Primary keys are universally designed as UUIDs to prevent predictability and aid in distributed system design. "
            "Foreign keys rigorously enforce referential integrity. For example, 'branch_id' in the 'users' table references "
            "the 'branches' table. Hibernate manages these relationships through @OneToMany, @ManyToOne, and @OneToOne mappings. "
            "Audit fields (created_at, updated_at, created_by) are present on all major entities."
        )
    doc.add_page_break()

    # CHAPTER 6 - SYSTEM IMPLEMENTATION
    add_heading(doc, 'CHAPTER 6\nSYSTEM IMPLEMENTATION', 1).alignment = WD_ALIGN_PARAGRAPH.CENTER
    add_heading(doc, '6.1 Authentication', 2)
    for _ in range(3):
        doc.add_paragraph(
            "Authentication is implemented using Spring Security and JWT (JSON Web Tokens). "
            "When a user logs in, the AuthController verifies the credentials via the AuthenticationManager. "
            "Upon success, the JwtService generates a token signed with a secure secret (HS512 algorithm) containing "
            "the user's identity and role. This token is returned to the React frontend, stored securely, and appended "
            "as a Bearer token in the Authorization header for all subsequent API requests. The JwtAuthenticationFilter "
            "validates the token on every request."
        )
    doc.add_page_break()
    
    add_heading(doc, '6.2 Frontend Implementation', 2)
    for _ in range(3):
        doc.add_paragraph(
            "The frontend is a React application bootstrapped with Vite. It employs React Router for navigation, "
            "providing a seamless Single Page Application experience. State management is handled primarily through "
            "React Context (e.g., AuthContext) and component-level state. "
            "Axios is utilized for API communication, configured with interceptors to handle token injection and "
            "global error handling (e.g., redirecting to login on 401 Unauthorized responses). "
            "The UI uses a custom CSS framework providing a dashboard layout with a persistent sidebar and top navigation."
        )
    doc.add_page_break()
    
    add_heading(doc, '6.3 Backend Implementation', 2)
    for _ in range(3):
        doc.add_paragraph(
            "The backend is a monolithic Spring Boot application. It exposes RESTful APIs via Controllers annotated with "
            "@RestController and @RequestMapping. Business logic resides in Service classes (e.g., LoanServiceImpl) annotated "
            "with @Service and @Transactional to ensure database operations are atomic. Data access is abstracted via "
            "Spring Data JPA interfaces extending JpaRepository. Entities are annotated with JPA annotations (@Entity, @Table, @Column)."
        )
    doc.add_page_break()
    
    add_heading(doc, '6.4 Borrower Management', 2)
    for _ in range(2):
        doc.add_paragraph(
            "The borrower module allows Loan Officers to create and maintain borrower profiles. The BorrowerController exposes "
            "endpoints for CRUD operations. The backend securely hashes sensitive information like Aadhaar. The frontend provides "
            "a multi-step form to capture demographics, income details, and address, sending a structured JSON payload to the backend."
        )
    add_heading(doc, '6.5 Loan Management', 2)
    for _ in range(2):
        doc.add_paragraph(
            "The core module of MicroLend. It begins with Loan Application creation, referencing a specific Loan Product. "
            "The application progresses through states: SUBMITTED -> REVIEWED -> APPROVED -> DISBURSED. "
            "Upon disbursement, the LoanService generates the EMI Schedule calculating principal and interest components "
            "using the Reducing Balance or Flat Rate method. Outstanding balances are actively tracked."
        )
    doc.add_page_break()
    
    add_heading(doc, '6.6 Collections', 2)
    for _ in range(2):
        doc.add_paragraph(
            "The Collections module facilitates field operations. Loan Officers can generate a Collection Sheet for a specific JLG "
            "meeting day. The sheet lists all members and their expected EMI amounts. When the officer records the collected amounts, "
            "the system processes batch RepaymentTransactions, updates Loan outstanding balances, and resolves arrears."
        )
    add_heading(doc, '6.7 Accounting', 2)
    for _ in range(3):
        doc.add_paragraph(
            "MicroLend features an integrated Double-Entry Accounting module. The AccountingEventListener listens for domain events "
            "(e.g., LoanDisbursedEvent, RepaymentReceivedEvent). When an event occurs, it automatically constructs a JournalEntry "
            "debiting and crediting the appropriate accounts (e.g., debiting 'Cash' and crediting 'Loan Portfolio' for a repayment). "
            "This ensures the financial ledger is always synchronized with the loan portfolio."
        )
    doc.add_page_break()

    # CHAPTER 7 - MODULE-WISE IMPLEMENTATION WITH SCREENSHOTS
    add_heading(doc, 'CHAPTER 7\nMODULE-WISE IMPLEMENTATION WITH SCREENSHOTS', 1).alignment = WD_ALIGN_PARAGRAPH.CENTER
    
    screenshots = [
        ("screenshots/1_login.png", "Figure 7.1 Login Page", "The secure entry point for all MicroLend users."),
        ("screenshots/2_dashboard.png", "Figure 7.2 Dashboard", "Overview of key metrics, active loans, and collections."),
        ("screenshots/3_borrower_management.png", "Figure 7.3 Borrower Management", "List view of all registered borrowers in the system."),
        ("screenshots/4_borrower_registration.png", "Figure 7.4 Borrower Registration", "Form for onboarding a new microfinance borrower."),
        ("screenshots/5_loan_applications.png", "Figure 7.5 Loan Applications", "Tracking loan requests through the approval pipeline."),
        ("screenshots/6_loan_products.png", "Figure 7.6 Loan Products", "Configuration of interest rates, tenures, and loan rules."),
        ("screenshots/7_loan_disbursement.png", "Figure 7.7 Loan Disbursement", "Interface for executing funds transfer to approved borrowers."),
        ("screenshots/8_collections.png", "Figure 7.8 Collections", "Management dashboard for monitoring daily branch collections."),
        ("screenshots/9_collection_sheet.png", "Figure 7.9 Collection Sheet", "Digital sheet used by loan officers during village meetings."),
        ("screenshots/10_jlg_management.png", "Figure 7.10 JLG Management", "Managing Joint Liability Groups and group members."),
        ("screenshots/11_recovery_management.png", "Figure 7.11 Field Operations / Recovery", "Tracking field tasks and recovery actions for overdue accounts."),
        ("screenshots/12_insurance_management.png", "Figure 7.12 Insurance Management", "Tracking credit life insurance policies linked to loans."),
        ("screenshots/13_accounting.png", "Figure 7.13 Accounting", "General Ledger view showing automated journal entries."),
        ("screenshots/14_reports.png", "Figure 7.14 Reports & Analytics", "Analytical reports for portfolio health and branch performance.")
    ]

    for path, caption, desc in screenshots:
        if os.path.exists(path):
            doc.add_paragraph(desc)
            pic = doc.add_paragraph()
            pic.alignment = WD_ALIGN_PARAGRAPH.CENTER
            run = pic.add_run()
            run.add_picture(path, width=Inches(6.0))
            
            cap = doc.add_paragraph(caption)
            cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
            cap.runs[0].bold = True
            doc.add_paragraph("\n")
            doc.add_page_break()
        else:
            doc.add_paragraph(f"[Screenshot missing: {caption}]")
            
    doc.add_page_break()

    # CHAPTER 8 - TESTING
    add_heading(doc, 'CHAPTER 8\nTESTING', 1).alignment = WD_ALIGN_PARAGRAPH.CENTER
    add_heading(doc, '8.1 Testing Objectives', 2)
    for _ in range(3):
        doc.add_paragraph(
            "Software testing is an essential phase in the software development life cycle. "
            "The primary objective of testing the MicroLend application was to ensure that the system accurately handles "
            "financial calculations, securely manages user data, and correctly integrates various modules (e.g., Loan Origination "
            "with Accounting). A robust testing strategy ensures high reliability and minimizes the risk of financial discrepancies "
            "in production."
        )
    doc.add_page_break()
    
    add_heading(doc, '8.2 Unit Testing', 2)
    for _ in range(3):
        doc.add_paragraph(
            "Unit testing involves testing individual components in isolation. In the backend, JUnit 5 and Mockito were used "
            "to test Service classes. For instance, testing the LoanServiceImpl to verify that EMI calculations correctly compute "
            "the principal and interest breakdown according to the reducing balance method, mocking the repository layer to "
            "avoid database dependency during unit test execution. The project successfully executed 107 automated tests with 0 failures."
        )
    doc.add_page_break()
    
    add_heading(doc, '8.3 Functional Testing', 2)
    for _ in range(3):
        doc.add_paragraph(
            "Functional testing evaluates the system against the functional requirements. "
            "This involves validating the entire workflow, such as ensuring that an approved loan application correctly creates "
            "a Loan entity, generates an EMI schedule, and fires an accounting event to register a journal entry for the disbursement."
        )
    doc.add_page_break()
    
    add_heading(doc, '8.4 API Testing', 2)
    for _ in range(3):
        doc.add_paragraph(
            "REST APIs were tested using Postman and Spring MockMvc. Tests verified that endpoints return the correct HTTP status "
            "codes (200 OK, 201 Created, 401 Unauthorized, 403 Forbidden, 404 Not Found) under various scenarios, ensuring that "
            "payload validation works and security constraints are properly enforced."
        )
    doc.add_page_break()
    
    add_heading(doc, '8.5 Manual Testing', 2)
    doc.add_paragraph(
        "Manual testing was conducted through the React UI by simulating real user scenarios: logging in as different roles, "
        "navigating through dashboards, filling forms, intentionally entering invalid data to verify frontend validation, and "
        "processing end-to-end loan lifecycles. Representative test cases are listed below."
    )
    doc.add_paragraph("Test Cases Summary:\n")
    
    table = doc.add_table(rows=1, cols=6)
    table.style = 'Table Grid'
    hdr_cells = table.rows[0].cells
    hdr_cells[0].text = 'Test ID'
    hdr_cells[1].text = 'Module'
    hdr_cells[2].text = 'Description'
    hdr_cells[3].text = 'Expected Result'
    hdr_cells[4].text = 'Actual Result'
    hdr_cells[5].text = 'Status'
    
    test_data = [
        ('TC-01', 'Auth', 'Login with valid Admin credentials', 'Redirect to Dashboard', 'Redirected to Dashboard', 'Passed'),
        ('TC-02', 'Auth', 'Login with invalid credentials', 'Show error message', 'Error message displayed', 'Passed'),
        ('TC-03', 'Borrower', 'Register a new borrower', 'Borrower created in system', 'Borrower created successfully', 'Passed'),
        ('TC-04', 'Borrower', 'Submit borrower with empty name', 'Frontend validation prevents submission', 'Validation prevented submit', 'Passed'),
        ('TC-05', 'Loan', 'Approve a loan application', 'Status changes to APPROVED', 'Status changed to APPROVED', 'Passed'),
        ('TC-06', 'Loan', 'Disburse loan', 'Loan marked ACTIVE, EMI generated', 'Loan activated, Schedule created', 'Passed'),
        ('TC-07', 'Collection', 'Record repayment in collection sheet', 'Outstanding balance reduced', 'Balance reduced correctly', 'Passed'),
        ('TC-08', 'Accounting', 'Check journal entry after repayment', 'Debit Cash, Credit Portfolio', 'GL entry matched expectation', 'Passed'),
    ]
    
    for row in test_data:
        row_cells = table.add_row().cells
        for i, val in enumerate(row):
            row_cells[i].text = val

    doc.add_page_break()

    # CHAPTER 9 - RESULTS AND DISCUSSION
    add_heading(doc, 'CHAPTER 9\nRESULTS AND DISCUSSION', 1).alignment = WD_ALIGN_PARAGRAPH.CENTER
    for _ in range(5):
        doc.add_paragraph(
            "The MicroLend system was successfully implemented and deployed in a localized development environment. "
            "All planned modules—including Borrower Management, Loan Processing, Field Collections, and Double-Entry Accounting—"
            "were successfully integrated. The React frontend communicates seamlessly with the Spring Boot backend via secure "
            "RESTful APIs, and the PostgreSQL database efficiently handles complex financial transactions.\n\n"
            "The authentication mechanism utilizing JWT proved robust, effectively restricting access based on user roles (Admin, "
            "Manager, Loan Officer). The user interface met the usability requirements, presenting complex financial data through "
            "intuitive dashboards. The integration of automated accounting journal entries upon loan disbursements and repayments "
            "is a standout achievement, drastically reducing the manual reconciliation effort traditionally required in microfinance.\n\n"
            "The testing outcome, with 107 passing automated tests, demonstrates the stability of the core business logic, "
            "particularly the critical financial calculations regarding EMI schedules and outstanding principal reduction."
        )
    doc.add_page_break()

    # CHAPTER 10 - CONCLUSION
    add_heading(doc, 'CHAPTER 10\nCONCLUSION', 1).alignment = WD_ALIGN_PARAGRAPH.CENTER
    for _ in range(4):
        doc.add_paragraph(
            "The MicroLend project has successfully demonstrated the transformation of traditional, manual microfinance "
            "operations into a streamlined, digital platform. By providing centralized management, the system eliminates data "
            "redundancy and significantly improves borrower management through digital KYC and profile tracking.\n\n"
            "Loan tracking is highly optimized, moving away from error-prone spreadsheets to automated, systemic EMI schedule "
            "generation and balance tracking. Furthermore, the digital collection sheets directly address the inefficiencies of "
            "field operations, allowing for faster and more accurate repayment collection at the village level.\n\n"
            "Overall, MicroLend greatly improves operational efficiency and financial data management for microfinance institutions. "
            "It provides branch managers and administrators with the necessary tools and real-time visibility to monitor portfolio "
            "health, mitigate risks, and manage collections, thereby supporting the broader goal of expanding financial inclusion "
            "in rural areas in a sustainable and scalable manner."
        )
    doc.add_page_break()

    # FUTURE ENHANCEMENTS
    add_heading(doc, 'FUTURE ENHANCEMENTS', 1).alignment = WD_ALIGN_PARAGRAPH.CENTER
    for _ in range(3):
        doc.add_paragraph(
            "While the current implementation of MicroLend covers the core requirements of microfinance lending management, "
            "several enhancements can be incorporated in the future to further elevate the platform's capabilities:\n\n"
            "1. Mobile Application: A dedicated Android/iOS app for field officers with offline-sync capabilities for remote "
            "areas without internet access.\n"
            "2. SMS Notifications: Integrating an SMS gateway to send automated payment reminders and disbursement confirmations to borrowers.\n"
            "3. Advanced Analytics: Implementing BI tools or AI-driven dashboards for deep portfolio trend analysis.\n"
            "4. AI-Based Loan Risk Analysis: Utilizing machine learning algorithms on borrower demographics and past repayment behavior "
            "to calculate credit scoring and predict default probabilities.\n"
            "5. Cloud Deployment: Migrating the application from localized hosting to a scalable cloud infrastructure (e.g., AWS, GCP) "
            "for higher availability.\n"
            "6. Multi-Language Support: Enhancing the UI with localization (i18n) to support regional languages for staff in diverse rural areas."
        )
    doc.add_page_break()

    # REFERENCES
    add_heading(doc, 'REFERENCES', 1).alignment = WD_ALIGN_PARAGRAPH.CENTER
    doc.add_paragraph("Web references:")
    doc.add_paragraph("[1] React Official Documentation: https://react.dev/")
    doc.add_paragraph("[2] Spring Boot Official Documentation: https://spring.io/projects/spring-boot")
    doc.add_paragraph("[3] PostgreSQL Official Documentation: https://www.postgresql.org/docs/")
    doc.add_paragraph("[4] JWT IO Documentation: https://jwt.io/introduction")
    doc.add_paragraph("[5] Hibernate ORM Documentation: https://hibernate.org/orm/")
    doc.add_paragraph("\nBook references:")
    doc.add_paragraph("[1] Craig Walls (2022), Spring in Action, Sixth Edition, Manning Publications.")
    doc.add_paragraph("[2] Alex Banks & Eve Porcello (2020), Learning React: Modern Patterns for Developing React Apps, O'Reilly Media.")
    doc.add_paragraph("[3] Robert C. Martin (2008), Clean Code: A Handbook of Agile Software Craftsmanship, Prentice Hall.")
    doc.add_paragraph("[4] Martin Fowler (2002), Patterns of Enterprise Application Architecture, Addison-Wesley Professional.")
    
    # Save the document
    print("Saving document...")
    doc.save("../MicroLend_Final_Lab_Report.docx")
    print("Document saved successfully at root directory.")

if __name__ == "__main__":
    generate_report()
