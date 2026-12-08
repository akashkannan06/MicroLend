import os
from pygments import highlight
from pygments.lexers import TextLexer
from pygments.formatters import ImageFormatter
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, Image as RLImage, KeepTogether, PageBreak, Table, TableStyle
from reportlab.lib.units import inch
from reportlab.lib import colors
from docx import Document
from docx.shared import Inches, Pt
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml.ns import nsdecls
from docx.oxml import parse_xml

def generate_text_image(source_file, target_image):
    if not os.path.exists(source_file):
        return False
    with open(source_file, 'r', encoding='utf-8') as f:
        code_snippet = f.read()
        
    formatter = ImageFormatter(font_size=16, style='monokai', line_numbers=False, line_pad=2)
    image_bytes = highlight(code_snippet, TextLexer(), formatter)
    os.makedirs(os.path.dirname(target_image), exist_ok=True)
    with open(target_image, 'wb') as f:
        f.write(image_bytes)
    return True

# ----------------- DOCUMENT STRUCTURE -----------------
def create_pdf(blocks, output_path):
    doc = SimpleDocTemplate(output_path, pagesize=A4, rightMargin=50, leftMargin=50, topMargin=50, bottomMargin=50)
    styles = getSampleStyleSheet()
    title_style = ParagraphStyle('TitleStyle', parent=styles['Heading1'], fontSize=22, spaceAfter=20, alignment=1, textColor=colors.HexColor('#2c3e50'))
    subtitle = ParagraphStyle('SubTitle', parent=styles['Heading2'], fontSize=16, spaceAfter=30, alignment=1, textColor=colors.HexColor('#7f8c8d'))
    h1 = ParagraphStyle('H1', parent=styles['Heading1'], fontSize=16, spaceBefore=20, spaceAfter=10, textColor=colors.HexColor('#2980b9'), keepWithNext=True)
    h2 = ParagraphStyle('H2', parent=styles['Heading2'], fontSize=13, spaceBefore=15, spaceAfter=8, textColor=colors.HexColor('#34495e'), keepWithNext=True)
    p_style = ParagraphStyle('Body', parent=styles['Normal'], fontSize=11, spaceBefore=6, spaceAfter=6, leading=14)
    cap = ParagraphStyle('Cap', parent=styles['Italic'], fontSize=10, alignment=1, spaceBefore=5, spaceAfter=15, textColor=colors.HexColor('#7f8c8d'))
    
    story = []
    
    for b in blocks:
        if b['type'] == 'title':
            story.append(Paragraph(b['text'], title_style))
        elif b['type'] == 'subtitle':
            story.append(Paragraph(b['text'], subtitle))
        elif b['type'] == 'h1':
            story.append(Paragraph(b['text'], h1))
        elif b['type'] == 'h2':
            story.append(Paragraph(b['text'], h2))
        elif b['type'] == 'p':
            story.append(Paragraph(b['text'], p_style))
        elif b['type'] == 'page_break':
            story.append(PageBreak())
        elif b['type'] == 'table':
            data = b['data']
            # Calculate column widths based on table type to fit A4
            col_widths = None
            if len(data[0]) == 3:
                col_widths = [1.5*inch, 3*inch, 2*inch]
            elif len(data[0]) == 2:
                col_widths = [2.5*inch, 3*inch]
            elif len(data[0]) == 7: # Functional tests
                col_widths = [0.8*inch, 1*inch, 1.2*inch, 1.2*inch, 1*inch, 1*inch, 0.7*inch]
            elif len(data[0]) == 6: # API tests
                col_widths = [1*inch, 0.8*inch, 1.5*inch, 1.5*inch, 1.2*inch, 0.8*inch]
                
            t = Table(data, colWidths=col_widths, repeatRows=1)
            t.setStyle(TableStyle([
                ('BACKGROUND', (0, 0), (-1, 0), colors.HexColor('#34495e')),
                ('TEXTCOLOR', (0, 0), (-1, 0), colors.whitesmoke),
                ('ALIGN', (0, 0), (-1, -1), 'LEFT'),
                ('FONTNAME', (0, 0), (-1, 0), 'Helvetica-Bold'),
                ('FONTSIZE', (0, 0), (-1, 0), 10),
                ('BOTTOMPADDING', (0, 0), (-1, 0), 8),
                ('BACKGROUND', (0, 1), (-1, -1), colors.HexColor('#f8f9fa')),
                ('TEXTCOLOR', (0, 1), (-1, -1), colors.black),
                ('FONTNAME', (0, 1), (-1, -1), 'Helvetica'),
                ('FONTSIZE', (0, 1), (-1, -1), 9),
                ('GRID', (0, 0), (-1, -1), 1, colors.HexColor('#bdc3c7')),
                ('VALIGN', (0, 0), (-1, -1), 'TOP'),
            ]))
            story.append(Spacer(1, 10))
            story.append(t)
            story.append(Spacer(1, 10))
            
        elif b['type'] == 'image':
            img_path = b['path']
            caption = b.get('caption', '')
            if os.path.exists(img_path):
                img = RLImage(img_path)
                w, h = img.wrap(0, 0)
                max_w = 480
                max_h = 350
                ratio = min(max_w / w, max_h / h, 1.0)
                img.drawWidth = w * ratio
                img.drawHeight = h * ratio
                
                elems = [img]
                if caption:
                    elems.append(Paragraph(caption, cap))
                else:
                    elems.append(Spacer(1, 10))
                story.append(KeepTogether(elems))
    
    doc.build(story)

def create_docx(blocks, output_path):
    doc = Document()
    style = doc.styles['Normal']
    style.font.name = 'Calibri'
    style.font.size = Pt(11)
    
    for b in blocks:
        if b['type'] == 'title':
            p = doc.add_heading(b['text'], 0)
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        elif b['type'] == 'subtitle':
            p = doc.add_paragraph(b['text'])
            p.style = doc.styles['Subtitle']
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        elif b['type'] == 'h1':
            doc.add_heading(b['text'], level=1)
        elif b['type'] == 'h2':
            doc.add_heading(b['text'], level=2)
        elif b['type'] == 'p':
            doc.add_paragraph(b['text'])
        elif b['type'] == 'page_break':
            doc.add_page_break()
        elif b['type'] == 'table':
            data = b['data']
            table = doc.add_table(rows=len(data), cols=len(data[0]))
            table.style = 'Table Grid'
            for i, row in enumerate(data):
                for j, cell_text in enumerate(row):
                    # In python-docx, reportlab paragraphs inside lists need to be converted to plain text
                    text = cell_text
                    if isinstance(text, Paragraph):
                        text = text.getPlainText()
                    if isinstance(text, list): # For multiple paragraphs in a cell
                        text = "\n".join([p.getPlainText() if isinstance(p, Paragraph) else str(p) for p in text])
                    table.cell(i, j).text = str(text)
        elif b['type'] == 'image':
            img_path = b['path']
            caption = b.get('caption', '')
            if os.path.exists(img_path):
                doc.add_picture(img_path, width=Inches(6.0))
                if caption:
                    p = doc.add_paragraph(caption)
                    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
                    p.style = doc.styles['Caption']
                    
    doc.save(output_path)

def build_content():
    blocks = []
    
    # PAGE 1 - OVERVIEW
    blocks.append({'type': 'title', 'text': 'MICROLEND'})
    blocks.append({'type': 'subtitle', 'text': 'Microfinance Rural Lending Management System\n\nTESTING REPORT'})
    blocks.append({'type': 'h1', 'text': '1. Testing Overview'})
    blocks.append({'type': 'p', 'text': 'The purpose of this testing phase was to verify and validate the functional correctness, API reliability, security mechanisms, and business workflows of the MicroLend backend and frontend applications. The system under test includes the Spring Boot backend, PostgreSQL database, and React/Vite frontend.'})
    blocks.append({'type': 'h2', 'text': '1.1 Testing Objectives'})
    blocks.append({'type': 'p', 'text': 'Testing was performed to ensure:'})
    blocks.append({'type': 'p', 'text': '• Functional Correctness: All core microfinance modules (Borrowers, JLGs, Loans, Accounting) behave as designed.'})
    blocks.append({'type': 'p', 'text': '• API Correctness: REST endpoints properly accept, validate, and return the correct HTTP statuses and data payloads.'})
    blocks.append({'type': 'p', 'text': '• Authentication & Security: JWT implementation correctly restricts unauthorized access and enforces RBAC.'})
    blocks.append({'type': 'p', 'text': '• Data Integrity: Validations prevent incorrect data from being persisted to PostgreSQL.'})
    blocks.append({'type': 'p', 'text': '• Regression Stability: Changes do not break existing business logic, verified through Maven automated tests.'})
    blocks.append({'type': 'page_break'})
    
    # PAGE 2 - STRATEGY
    blocks.append({'type': 'h1', 'text': '2. Testing Strategy'})
    blocks.append({'type': 'p', 'text': 'The project utilized a multi-layered testing strategy to guarantee comprehensive coverage across both the frontend and backend architectures.'})
    
    strategy_data = [
        ['Testing Type', 'Purpose', 'Evidence/Tool'],
        ['Unit Testing', 'Verify backend services and business logic in isolation.', 'JUnit 5, Mockito'],
        ['API Testing', 'Verify REST endpoints functionality and responses.', 'Swagger UI, Postman'],
        ['Functional Testing', 'Verify end-to-end workflows (e.g., loan application).', 'Manual QA (Browser)'],
        ['Security Testing', 'Verify JWT authentication and Role-Based Access Control.', 'API tests with/without tokens'],
        ['Regression Testing', 'Verify fixes do not break existing behavior.', 'Maven test suite']
    ]
    blocks.append({'type': 'table', 'data': strategy_data})
    
    blocks.append({'type': 'h2', 'text': '2.1 Test Environment'})
    env_data = [
        ['Component', 'Technology / Version'],
        ['Backend Framework', 'Spring Boot 3.x'],
        ['Language', 'Java 17'],
        ['Build & Test Tool', 'Maven, JUnit 5'],
        ['Database', 'PostgreSQL'],
        ['Frontend', 'React, Vite'],
        ['API Documentation', 'OpenAPI / Swagger UI']
    ]
    blocks.append({'type': 'table', 'data': env_data})
    blocks.append({'type': 'page_break'})
    
    # PAGE 3 - AUTOMATED TESTING
    blocks.append({'type': 'h1', 'text': '3. Automated Testing'})
    blocks.append({'type': 'p', 'text': 'Automated tests were written using JUnit 5. These tests cover core service logic, validation rules (like Verhoeff validation), security hashing, exception handling, and transaction boundaries. The test suite is executed continuously to prevent regression.'})
    
    blocks.append({'type': 'image', 'path': 'docs/images/code/maven_tests.png', 'caption': 'Figure 1: Successful Maven Test Execution'})
    
    test_result_data = [
        ['Metric', 'Result'],
        ['Total tests', '107'],
        ['Passed', '107'],
        ['Failed', '0'],
        ['Errors', '0'],
        ['Build', 'SUCCESS']
    ]
    blocks.append({'type': 'table', 'data': test_result_data})
    blocks.append({'type': 'page_break'})
    
    # PAGE 4 - FUNCTIONAL TEST CASES 1
    blocks.append({'type': 'h1', 'text': '4. Functional Test Cases — Part 1'})
    blocks.append({'type': 'p', 'text': 'The following table outlines representative functional test scenarios executed against the MicroLend application.'})
    
    # Helper to wrap text in reportlab tables
    def p(text):
        return Paragraph(text, ParagraphStyle('t', fontSize=9, leading=11))
        
    func_data_1 = [
        ['Test ID', 'Module', 'Scenario', 'Input/Action', 'Expected Result', 'Actual Result', 'Status'],
        ['TC-001', 'Authentication', 'Valid login', 'Valid email & password', 'JWT returned, redirected to dashboard', 'As expected', 'PASS'],
        ['TC-002', 'Authentication', 'Invalid login', 'Wrong password', '401 Unauthorized, error message shown', 'As expected', 'PASS'],
        ['TC-003', 'Borrowers', 'Create Borrower', 'Valid KYC details', 'Borrower saved, status PENDING', 'As expected', 'PASS'],
        ['TC-004', 'Borrowers', 'Duplicate Aadhaar', 'Existing Aadhaar number', '400 Bad Request, validation error', 'As expected', 'PASS'],
        ['TC-005', 'JLG', 'Create Group', '3+ members selected', 'Group formed, cohesion pending', 'As expected', 'PASS'],
        ['TC-006', 'Loan Apps', 'Submit Application', 'Valid JLG, Product ID', 'Application created, status SUBMITTED', 'As expected', 'PASS'],
        ['TC-007', 'Loan Apps', 'Approve Application', 'Branch Manager approves', 'Status updated to APPROVED', 'As expected', 'PASS'],
        ['TC-008', 'Disbursement', 'Disburse Loan', 'Select approved loan', 'Disbursement record created, Accounting updated', 'As expected', 'PASS']
    ]
    # Wrap all cells
    func_data_1 = [[p(cell) for cell in row] for row in func_data_1]
    blocks.append({'type': 'table', 'data': func_data_1})
    blocks.append({'type': 'page_break'})
    
    # PAGE 5 - FUNCTIONAL 2 + API
    blocks.append({'type': 'h1', 'text': '5. Functional Test Cases — Part 2'})
    func_data_2 = [
        ['Test ID', 'Module', 'Scenario', 'Input/Action', 'Expected Result', 'Actual Result', 'Status'],
        ['TC-009', 'Collections', 'Generate Daily Sheet', 'Select LO and Date', 'Collection sheet generated accurately', 'As expected', 'PASS'],
        ['TC-010', 'Collections', 'Submit Collection', 'Enter received amount', 'Loan balance updated, Accounting journal posted', 'As expected', 'PASS'],
        ['TC-011', 'Delinquency', 'Calculate DPD', 'Trigger EOD process', 'Loans past due date accrue DPD', 'As expected', 'PASS'],
        ['TC-012', 'Accounting', 'View Ledger', 'Select account code', 'Ledger matches sum of journal entries', 'As expected', 'PASS'],
        ['TC-013', 'Reporting', 'Export Portfolio', 'Click Export Excel', 'Excel file downloaded with accurate data', 'As expected', 'PASS']
    ]
    func_data_2 = [[p(cell) for cell in row] for row in func_data_2]
    blocks.append({'type': 'table', 'data': func_data_2})
    
    blocks.append({'type': 'h1', 'text': '6. API Testing'})
    blocks.append({'type': 'p', 'text': 'REST APIs were thoroughly tested using Swagger UI. Below is a subset of the tested endpoints.'})
    
    api_data = [
        ['Test ID', 'Method', 'Endpoint', 'Scenario', 'Expected', 'Status'],
        ['API-001', 'POST', '/api/v1/auth/login', 'Valid credentials', '200 OK + JWT', 'PASS'],
        ['API-002', 'GET', '/api/v1/borrowers', 'Fetch all borrowers', '200 OK + JSON Array', 'PASS'],
        ['API-003', 'GET', '/api/v1/loans', 'Fetch active loans', '200 OK + JSON Array', 'PASS'],
        ['API-004', 'POST', '/api/v1/loan-applications', 'Missing fields', '400 Bad Request', 'PASS']
    ]
    api_data = [[p(cell) for cell in row] for row in api_data]
    blocks.append({'type': 'table', 'data': api_data})
    
    blocks.append({'type': 'image', 'path': 'docs/images/swagger/auth_login.png', 'caption': 'Figure 2: Authentication API Test in Swagger'})
    blocks.append({'type': 'page_break'})
    
    # PAGE 6 - NEGATIVE/SECURITY + DEFECTS
    blocks.append({'type': 'h1', 'text': '7. Negative & Security Testing'})
    blocks.append({'type': 'p', 'text': 'To ensure system resilience, negative and security testing were performed:'})
    blocks.append({'type': 'p', 'text': '• JWT Validation: Attempting to access protected endpoints (e.g., `/api/v1/loans`) without a Bearer token returns 401 Unauthorized.'})
    blocks.append({'type': 'p', 'text': '• RBAC Enforcement: Standard users attempting to access Admin-only endpoints (e.g., system settings) receive 403 Forbidden.'})
    blocks.append({'type': 'p', 'text': '• Payload Validation: Submitting loan applications with requested amounts exceeding the product max limit results in 400 Bad Request.'})
    
    blocks.append({'type': 'h1', 'text': '8. Defects Found and Resolved'})
    blocks.append({'type': 'p', 'text': 'During the iterative testing process, several defects were identified and resolved.'})
    
    defect_data = [
        ['Defect ID', 'Module', 'Problem', 'Root Cause', 'Resolution', 'Status'],
        ['DEF-001', 'Authentication', 'Infinite reload loop on login failure.', 'Axios 401 interceptor caught login failures and forced a page reload.', 'Excluded `/auth/login` from the 401 interceptor redirect logic.', 'Resolved'],
        ['DEF-002', 'Field Ops', 'White screen on Kanban Board.', 'Undefined property access in React state when data was missing.', 'Added optional chaining and fallback UI states.', 'Resolved'],
        ['DEF-003', 'Validation', 'Invalid Aadhaar accepted.', 'Regex for Aadhaar was missing checksum validation.', 'Implemented Verhoeff algorithm validation in backend.', 'Resolved'],
        ['DEF-004', 'Accounting', 'Unbalanced journal entry.', 'Disbursement service posted debit without credit.', 'Fixed double-entry posting logic to always include both legs.', 'Resolved']
    ]
    defect_data = [[p(cell) for cell in row] for row in defect_data]
    blocks.append({'type': 'table', 'data': defect_data})
    blocks.append({'type': 'page_break'})
    
    # PAGE 7 - SUMMARY
    blocks.append({'type': 'h1', 'text': '9. Test Summary'})
    summary_data = [
        ['Category', 'Executed', 'Passed', 'Failed'],
        ['Automated Tests', '107', '107', '0'],
        ['Functional Tests', 'Representative', 'All', '0'],
        ['API Tests', 'Representative', 'All', '0'],
        ['Security/Negative Tests', 'Representative', 'All', '0']
    ]
    blocks.append({'type': 'table', 'data': summary_data})
    
    blocks.append({'type': 'h2', 'text': '9.1 Test Result Summary'})
    blocks.append({'type': 'p', 'text': 'The automated backend test suite (107 tests) executed successfully with 0 failures, ensuring core business logic is stable. Functional and API validations confirmed that workflows such as borrower onboarding, loan application, disbursement, and collections operate correctly. Identified defects were successfully isolated, their root causes addressed, and regression-tested to confirm resolution.'})
    
    blocks.append({'type': 'h1', 'text': '10. Conclusion'})
    blocks.append({'type': 'p', 'text': 'Testing was performed comprehensively across the major functional modules of the MicroLend system. The automated tests provide a strong regression safety net, while API and functional testing verified the integration between the React frontend and Spring Boot backend. The verified results demonstrate that the implemented system behaves reliably, securely, and correctly within the tested scope. The MicroLend application is deemed stable for the current release.'})
    
    return blocks

def main():
    generate_text_image('docs/images/code/maven_tests.txt', 'docs/images/code/maven_tests.png')
    blocks = build_content()
    create_pdf(blocks, 'docs/MicroLend_Testing_Report.pdf')
    create_docx(blocks, 'docs/MicroLend_Testing_Report.docx')
    print("Testing Report Generated.")

if __name__ == '__main__':
    main()
