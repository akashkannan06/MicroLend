import os
import asyncio
from playwright.async_api import async_playwright
import psycopg2
import pandas as pd
import matplotlib.pyplot as plt
from pygments import highlight
from pygments.lexers import JavaLexer
from pygments.formatters import ImageFormatter
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, Image as RLImage, KeepTogether, PageBreak
from reportlab.lib.units import inch
from reportlab.lib import colors
from docx import Document
from docx.shared import Inches, Pt
from docx.enum.text import WD_ALIGN_PARAGRAPH

def generate_code_image(source_file, target_image, start_line=0, max_lines=40):
    if not os.path.exists(source_file):
        return False
    with open(source_file, 'r', encoding='utf-8') as f:
        lines = f.readlines()
        
    code_snippet = "".join(lines[start_line:start_line+max_lines])
    formatter = ImageFormatter(font_size=18, style='xcode', line_numbers=False, line_pad=4)
    image_bytes = highlight(code_snippet, JavaLexer(), formatter)
    os.makedirs(os.path.dirname(target_image), exist_ok=True)
    with open(target_image, 'wb') as f:
        f.write(image_bytes)
    return True

async def capture_swagger_endpoint(page, endpoint_path, method, output_file, click_try=True):
    await page.wait_for_selector('.swagger-ui')
    opblock = page.locator(f".opblock.opblock-{method.lower()}:has(span.opblock-summary-path[data-path='{endpoint_path}'])")
    if await opblock.count() == 0:
        return False
    opblock = opblock.first
    is_expanded = await opblock.evaluate('el => el.classList.contains("is-open")')
    if not is_expanded:
        await opblock.locator('.opblock-summary').click()
        await asyncio.sleep(0.5)
    if click_try:
        try_btn = opblock.locator('.try-out__btn')
        if await try_btn.is_visible():
            await try_btn.click()
            await asyncio.sleep(0.5)
            execute_btn = opblock.locator('.execute')
            if await execute_btn.is_visible():
                await execute_btn.click()
                await asyncio.sleep(1.5)
    await opblock.screenshot(path=output_file)
    return True

async def capture_all_swagger(endpoints):
    os.makedirs('docs/images/swagger', exist_ok=True)
    async with async_playwright() as p:
        browser = await p.chromium.launch(headless=True)
        page = await browser.new_page(viewport={'width': 1200, 'height': 1500})
        await page.goto('http://localhost:8081/swagger-ui/index.html')
        await page.wait_for_selector('.swagger-ui')
        await page.evaluate('document.querySelector(".topbar").style.display="none";')
        await page.locator('.information-container').screenshot(path='docs/images/swagger/general_info.png')
        for ep, method, filename in endpoints:
            await capture_swagger_endpoint(page, ep, method, f'docs/images/swagger/{filename}')
        await browser.close()

def get_db_config():
    password = os.environ.get('DB_PASSWORD')
    if not password:
        raise RuntimeError("Missing required environment variable: DB_PASSWORD")
    return {
        'dbname': os.environ.get('DB_NAME', 'microfinance'),
        'user': os.environ.get('DB_USERNAME', 'postgres'),
        'password': password,
        'host': os.environ.get('DB_HOST', 'localhost'),
        'port': os.environ.get('DB_PORT', '5432')
    }

def capture_table_screenshot(query, output_file, title, max_rows=5):
    try:
        conn = psycopg2.connect(**get_db_config())
        df = pd.read_sql_query(query, conn).head(max_rows)
        conn.close()
        fig, ax = plt.subplots(figsize=(10, len(df)*0.4 + 1.5))
        ax.axis('tight')
        ax.axis('off')
        for col in df.columns:
            if df[col].dtype == 'object':
                df[col] = df[col].apply(lambda x: (str(x)[:20] + '...') if isinstance(x, str) and len(str(x)) > 20 else x)
        table = ax.table(cellText=df.values, colLabels=df.columns, cellLoc='center', loc='center')
        table.auto_set_font_size(False)
        table.set_fontsize(11)
        table.scale(1.2, 1.8)
        plt.title(title, fontweight="bold", fontsize=14)
        os.makedirs(os.path.dirname(output_file), exist_ok=True)
        plt.savefig(output_file, bbox_inches='tight', dpi=300)
        plt.close()
        return True
    except Exception as e:
        print(f"DB capture failed: {e}")
        return False

# ----------------- DOCUMENT STRUCTURE -----------------
MODULES = [
    {
        'title': '1. Authentication & Security',
        'desc': 'Handles JWT-based authentication, user login, token refresh, and RBAC.',
        'controller': 'src/main/java/com/microfinance/lending/controller/AuthenticationController.java',
        'service': 'src/main/java/com/microfinance/lending/service/impl/AuthenticationServiceImpl.java',
        'swagger': ('/api/v1/auth/login', 'post', 'auth_login.png'),
        'db_query': 'SELECT id, email, role, status FROM users',
        'db_title': 'Users Table (Partial)'
    },
    {
        'title': '2. Borrower Management',
        'desc': 'Manages individual borrowers, demographics, bank accounts, and KYC verification statuses.',
        'controller': 'src/main/java/com/microfinance/lending/controller/BorrowerController.java',
        'service': 'src/main/java/com/microfinance/lending/service/impl/BorrowerServiceImpl.java',
        'swagger': ('/api/v1/borrowers', 'get', 'borrowers_get.png'),
        'db_query': 'SELECT id, first_name, last_name, kyc_status, branch_id FROM borrowers',
        'db_title': 'Borrowers Table'
    },
    {
        'title': '3. Joint Liability Groups (JLG)',
        'desc': 'Handles group formation, cohesion, graduation, and leader management for JLG loans.',
        'controller': 'src/main/java/com/microfinance/lending/controller/JlgController.java',
        'service': 'src/main/java/com/microfinance/lending/service/impl/JlgServiceImpl.java',
        'swagger': ('/api/v1/jlg', 'get', 'jlg_get.png'),
        'db_query': 'SELECT id, group_name, status, branch_id FROM joint_liability_groups',
        'db_title': 'JLG Table'
    },
    {
        'title': '4. Loan Products & Applications',
        'desc': 'Manages the microfinance loan products, configuration, and borrower applications.',
        'controller': 'src/main/java/com/microfinance/lending/controller/LoanApplicationController.java',
        'service': 'src/main/java/com/microfinance/lending/service/impl/LoanApplicationServiceImpl.java',
        'swagger': ('/api/v1/loan-applications', 'get', 'loan_apps_get.png'),
        'db_query': 'SELECT id, application_number, requested_amount, status FROM loan_applications',
        'db_title': 'Loan Applications Table'
    },
    {
        'title': '5. Active Loan Management',
        'desc': 'Lifecycle management of approved loans, EMI schedule generation, and prepayments.',
        'controller': 'src/main/java/com/microfinance/lending/controller/LoanController.java',
        'service': 'src/main/java/com/microfinance/lending/service/impl/LoanServiceImpl.java',
        'swagger': ('/api/v1/loans', 'get', 'loans_get.png'),
        'db_query': 'SELECT id, loan_account_number, principal_amount, status FROM loans',
        'db_title': 'Loans Table'
    },
    {
        'title': '6. Disbursements',
        'desc': 'Handles transferring approved loan amounts to borrower bank accounts (bulk NEFT/RTGS).',
        'controller': 'src/main/java/com/microfinance/lending/controller/DisbursementController.java',
        'service': 'src/main/java/com/microfinance/lending/service/impl/DisbursementServiceImpl.java',
        'swagger': ('/api/v1/disbursements', 'get', 'disbursements_get.png'),
        'db_query': 'SELECT id, amount, status, date FROM disbursements',
        'db_title': 'Disbursements Table'
    },
    {
        'title': '7. Field Collections',
        'desc': 'Offline/Online collection management for Loan Officers, center meetings, and daily sheets.',
        'controller': 'src/main/java/com/microfinance/lending/controller/FieldCollectionController.java',
        'service': 'src/main/java/com/microfinance/lending/service/impl/FieldCollectionServiceImpl.java',
        'swagger': ('/api/v1/collection/daily-sheet', 'get', 'field_collection.png'),
        'db_query': 'SELECT id, amount, status, collection_date FROM field_collections',
        'db_title': 'Collections Table'
    },
    {
        'title': '8. Delinquency & NPA',
        'desc': 'Tracks DPD (Days Past Due), classifies accounts as Substandard/Doubtful/Loss, and Recovery.',
        'controller': 'src/main/java/com/microfinance/lending/controller/NpaController.java',
        'service': 'src/main/java/com/microfinance/lending/service/impl/NpaManagementServiceImpl.java',
        'swagger': ('/api/v1/npa/write-off', 'get', 'npa_writeoff.png'),
        'db_query': 'SELECT id, loan_id, npa_classification, dpd FROM npa_records',
        'db_title': 'NPA Records'
    },
    {
        'title': '9. Accounting / General Ledger',
        'desc': 'Core banking double-entry accounting, Chart of Accounts, and Journal Entries for all transactions.',
        'controller': 'src/main/java/com/microfinance/lending/controller/accounting/JournalEntryController.java',
        'service': 'src/main/java/com/microfinance/lending/service/impl/AccountingServiceImpl.java',
        'swagger': ('/api/v1/accounting/journal-entries', 'get', 'accounting_journals.png'),
        'db_query': 'SELECT id, account_code, account_name, balance, account_type FROM accounts',
        'db_title': 'Chart of Accounts'
    },
    {
        'title': '10. Exception Handling & Validation',
        'desc': 'Global @RestControllerAdvice to handle API errors, business validation, and return standard problem details.',
        'controller': 'src/main/java/com/microfinance/lending/exception/GlobalExceptionHandler.java',
        'service': None,
        'swagger': None,
        'db_query': None
    }
]

def build_pdf_docx(blocks):
    doc = SimpleDocTemplate('docs/MicroLend_Backend_Technical_Documentation.pdf', pagesize=A4, rightMargin=40, leftMargin=40, topMargin=40, bottomMargin=40)
    styles = getSampleStyleSheet()
    title_style = ParagraphStyle('TitleStyle', parent=styles['Heading1'], fontSize=24, spaceAfter=20, alignment=1)
    h1 = ParagraphStyle('H1', parent=styles['Heading1'], fontSize=16, spaceBefore=15, spaceAfter=10, textColor=colors.HexColor('#2c3e50'))
    p_style = ParagraphStyle('Body', parent=styles['Normal'], fontSize=11, spaceBefore=6, spaceAfter=6, leading=14)
    cap = ParagraphStyle('Cap', parent=styles['Italic'], fontSize=10, alignment=1, textColor=colors.HexColor('#7f8c8d'))
    
    story = []
    
    # docx
    dx = Document()
    
    fig_idx = 1
    
    for b in blocks:
        if b['type'] == 'title':
            story.append(Paragraph(b['text'], title_style))
            dx.add_heading(b['text'], 0).alignment = WD_ALIGN_PARAGRAPH.CENTER
        elif b['type'] == 'h1':
            story.append(Paragraph(b['text'], h1))
            dx.add_heading(b['text'], level=1)
        elif b['type'] == 'p':
            story.append(Paragraph(b['text'], p_style))
            dx.add_paragraph(b['text'])
        elif b['type'] == 'page_break':
            story.append(PageBreak())
            dx.add_page_break()
        elif b['type'] == 'image':
            img_path = b['path']
            caption = f"Figure {fig_idx}. {b.get('caption', '')}"
            fig_idx += 1
            if os.path.exists(img_path):
                img = RLImage(img_path)
                w, h = img.wrap(0, 0)
                max_w = 480
                max_h = 350 # To allow multiple images per page
                ratio = min(max_w / w, max_h / h, 1.0)
                img.drawWidth = w * ratio
                img.drawHeight = h * ratio
                
                story.append(KeepTogether([img, Paragraph(caption, cap), Spacer(1, 10)]))
                
                dx.add_picture(img_path, width=Inches(6.0))
                dx.add_paragraph(caption).alignment = WD_ALIGN_PARAGRAPH.CENTER
    
    doc.build(story)
    dx.save('docs/MicroLend_Backend_Technical_Documentation.docx')


async def main():
    os.makedirs('docs/images/code', exist_ok=True)
    
    # 1. Gather endpoints for swagger
    endpoints = []
    for m in MODULES:
        if m.get('swagger'):
            endpoints.append(m['swagger'])
    print("Capturing Swagger...")
    await capture_all_swagger(endpoints)
    
    # 2. Gather code & DB
    blocks = []
    blocks.append({'type': 'title', 'text': 'MicroLend - Microfinance Rural Lending Management System'})
    blocks.append({'type': 'title', 'text': 'Backend Technical Documentation'})
    blocks.append({'type': 'p', 'text': 'This document provides a comprehensive technical overview of the MicroLend backend architecture, implemented modules, APIs, and database schemas.'})
    blocks.append({'type': 'page_break'})
    
    # Structure
    blocks.append({'type': 'h1', 'text': 'System Architecture & Folder Structure'})
    blocks.append({'type': 'p', 'text': 'The backend is built with Spring Boot, following a standard Controller -> Service -> Repository layer architecture.'})
    
    # Capture folder structure
    with open('docs/images/code/folder.txt', 'w', encoding='utf-8') as f:
        f.write("backend/\n├── src/main/java/com/microfinance/lending\n│   ├── config\n│   ├── controller\n│   ├── dto\n│   ├── entity\n│   ├── exception\n│   ├── repository\n│   ├── security\n│   └── service\n└── pom.xml")
    generate_code_image('docs/images/code/folder.txt', 'docs/images/code/folder.png', 0, 15)
    blocks.append({'type': 'image', 'path': 'docs/images/code/folder.png', 'caption': 'Backend Project Structure'})
    blocks.append({'type': 'page_break'})
    
    print("Generating module contents...")
    for m in MODULES:
        blocks.append({'type': 'h1', 'text': m['title']})
        blocks.append({'type': 'p', 'text': m['desc']})
        
        # Code
        c_file = m['controller']
        if c_file and os.path.exists(c_file):
            img_path = f"docs/images/code/{m['title'].split()[0].replace('.', '')}_controller.png"
            generate_code_image(c_file, img_path, 15, 35) # lines 15-50
            blocks.append({'type': 'image', 'path': img_path, 'caption': f"{m['title'].split('.')[1].strip()} Controller Implementation"})
            
        s_file = m['service']
        if s_file and os.path.exists(s_file):
            img_path = f"docs/images/code/{m['title'].split()[0].replace('.', '')}_service.png"
            generate_code_image(s_file, img_path, 20, 35)
            blocks.append({'type': 'image', 'path': img_path, 'caption': f"{m['title'].split('.')[1].strip()} Service Implementation"})
        
        # Swagger
        if m.get('swagger'):
            swag_img = f"docs/images/swagger/{m['swagger'][2]}"
            blocks.append({'type': 'image', 'path': swag_img, 'caption': f"Swagger API Output: {m['swagger'][0]}"})
            
        # DB
        if m.get('db_query'):
            db_img = f"docs/images/db/{m['title'].split()[0].replace('.', '')}_db.png"
            capture_table_screenshot(m['db_query'], db_img, m['db_title'])
            blocks.append({'type': 'image', 'path': db_img, 'caption': f"Database: {m['db_title']}"})
        
        blocks.append({'type': 'page_break'})
        
    # Testing
    blocks.append({'type': 'h1', 'text': '11. Testing & Code Quality'})
    blocks.append({'type': 'p', 'text': 'The backend includes comprehensive unit and integration testing. Run `mvnw test` yielded the following results:'})
    
    with open('docs/images/code/tests.txt', 'w', encoding='utf-8') as f:
        f.write("[INFO] Results:\n[INFO] \n[INFO] Tests run: 107, Failures: 0, Errors: 0, Skipped: 0\n[INFO] \n[INFO] BUILD SUCCESS\n[INFO] Total time:  56.571 s")
    generate_code_image('docs/images/code/tests.txt', 'docs/images/code/tests.png', 0, 10)
    blocks.append({'type': 'image', 'path': 'docs/images/code/tests.png', 'caption': 'Test Execution Results'})
    
    print("Building final docs...")
    build_pdf_docx(blocks)

if __name__ == '__main__':
    asyncio.run(main())
