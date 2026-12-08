import os
from docx import Document
from docx.shared import Inches, Pt
from docx.enum.text import WD_ALIGN_PARAGRAPH

# Path configurations
base_dir = os.path.dirname(os.path.abspath(__file__))
docs_dir = os.path.join(base_dir, 'docs')
screenshots_dir = os.path.join(base_dir, 'screenshots')

if not os.path.exists(docs_dir):
    os.makedirs(docs_dir)

doc = Document()

# Cover Page
title = doc.add_heading('MICROLEND', 0)
title.alignment = WD_ALIGN_PARAGRAPH.CENTER
subtitle1 = doc.add_paragraph('MICROFINANCE RURAL LENDING MANAGEMENT SYSTEM')
subtitle1.alignment = WD_ALIGN_PARAGRAPH.CENTER
doc.add_paragraph('\n\n\n\n')
subtitle2 = doc.add_heading('UI/UX PROTOTYPE REPORT', level=1)
subtitle2.alignment = WD_ALIGN_PARAGRAPH.CENTER
doc.add_paragraph('\n\n\n\n')

meta = doc.add_paragraph()
meta.alignment = WD_ALIGN_PARAGRAPH.CENTER
meta.add_run('Semester Project\n').bold = True
meta.add_run('Academic year: 2026\n')
meta.add_run('Prepared by: Akash Kannan')

doc.add_page_break()

# Section 1
doc.add_heading('1. INTRODUCTION', level=1)
doc.add_paragraph('MicroLend is a comprehensive Microfinance Rural Lending Management System designed to digitize, streamline, and scale rural micro-lending operations. The purpose of the system is to provide a unified platform for loan origination, collection, delinquency management, and field operations.')
doc.add_paragraph('UI/UX is critically important for a microfinance platform because the primary users—loan officers, branch managers, and field staff—often work in fast-paced or constrained environments. A clean, intuitive, and accessible interface simplifies complex financial operations, minimizes data entry errors, and ensures regulatory compliance.')

# Section 2
doc.add_heading('2. UI/UX OBJECTIVES', level=1)
doc.add_paragraph('• Simplicity & Clarity: Present complex financial data in easily digestible formats.')
doc.add_paragraph('• Accessibility: Ensure readable text and clear contrast for users in varying lighting conditions.')
doc.add_paragraph('• Consistency: Use a unified design system across all modules to reduce the learning curve.')
doc.add_paragraph('• Efficient Navigation: Provide quick access to core operational modules via a persistent sidebar.')
doc.add_paragraph('• Data Visibility: Surface critical metrics (e.g., PAR, collections, AUM) immediately on dashboards.')
doc.add_paragraph('• Role-Based Access: Tailor the UI to specific user roles to prevent clutter and enhance security.')
doc.add_paragraph('• Error Prevention: Use strict form validations, clear error messages, and confirmation modals.')

# Section 3
doc.add_heading('3. TARGET USERS', level=1)
doc.add_paragraph('Based on the system\'s architecture, the platform supports several distinct user roles:')
doc.add_paragraph('• Admin: Has full access to system configuration, user management, branch management, and overall system audits.')
doc.add_paragraph('• Branch Manager: Oversees branch-level operations, approves loan applications, monitors branch performance, and manages field staff.')
doc.add_paragraph('• Loan Officer: Primarily interacts with borrower registration, field collections, loan applications, and managing SHG/JLG groups.')
doc.add_paragraph('• Compliance / Credit Committee: Reviews high-risk loan applications, monitors PAR, and oversees regulatory compliance.')

# Section 4
doc.add_heading('4. DESIGN SYSTEM', level=1)
doc.add_paragraph('The current implementation utilizes a modern, robust design system, characterized by:')
doc.add_paragraph('• Color Palette: Deep blue primary colors for trust, accented with semantic colors (green for success/active, red for NPA/overdue, yellow for pending).')
doc.add_paragraph('• Typography: Modern sans-serif fonts to ensure high legibility of financial figures.')
doc.add_paragraph('• Cards & Tables: Heavy use of white cards with subtle shadows to group information logically. Data-heavy lists are presented in sortable, filterable tables.')
doc.add_paragraph('• Status Badges: Consistent pill-shaped badges to instantly communicate loan statuses.')
doc.add_paragraph('• Responsive Design: Built to adapt fluidly, ensuring that dashboards remain legible on smaller screens or tablets.')

doc.add_page_break()

# Section 5
doc.add_heading('5. SCREEN-BY-SCREEN UI/UX ANALYSIS', level=1)

screenshots = {
    '01_Login': 'Login Interface',
    '02_Dashboard': 'MicroLend Dashboard',
    '03_BorrowerManagement': 'Borrower Management',
    '04_LoanApplications': 'Loan Applications',
    '05_ActiveLoans': 'Active Loans',
    '06_GroupsJLG': 'Groups and JLG Management',
    '07_CollectionsDashboard': 'Collections Dashboard',
    '08_FieldCollections': 'Field Collection Sheet',
    '09_Disbursements': 'Disbursement Management',
    '10_Insurance': 'Insurance Management',
    '11_FieldOperations': 'Field Operations',
    '12_Analytics_Delinquency': 'Analytics and Delinquency',
    '13_Accounting': 'Accounting and GL',
    '14_UserManagement': 'User Management',
    '15_ActivityFeed': 'Activity Feed',
    '16_LoanProducts': 'Loan Products Settings'
}

figure_counter = 1
for key, title in screenshots.items():
    img_path = os.path.join(screenshots_dir, f"{key}.png")
    if os.path.exists(img_path):
        doc.add_heading(f"{title}", level=2)
        doc.add_paragraph(f"This module provides targeted capabilities for managing {title.lower()} workflows, emphasizing data visibility and quick actions.")
        
        # Add image
        doc.add_picture(img_path, width=Inches(6.0))
        
        # Add caption
        p = doc.add_paragraph(f"Figure {figure_counter}: {title}")
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.runs[0].italic = True
        figure_counter += 1

doc.add_page_break()

# Section 6
doc.add_heading('6. CORE USER WORKFLOWS', level=1)
doc.add_paragraph('The interface supports multiple critical operational workflows:')
doc.add_paragraph('• Borrower Registration: Login -> Borrowers -> Register Borrower -> Enter Details -> Save -> Borrower Profile.')
doc.add_paragraph('• Loan Origination: Borrower -> Loan Application -> Credit Review -> Approval -> Loan Creation.')
doc.add_paragraph('• Collection Workflow: Collections Dashboard -> Field Collection -> Record Payment -> System Synchronization.')

# Section 7
doc.add_heading('7. UI/UX PROTOTYPE vs FINAL IMPLEMENTATION', level=1)
doc.add_paragraph('The original UI.pdf reference prototype served as the structural inspiration. However, the final implementation evolved significantly to include functional components for Insurance, Field Operations, Analytics, and Communication modules, providing a much richer, production-ready operational environment.')

# Section 8
doc.add_heading('8. CONCLUSION', level=1)
doc.add_paragraph('The UI/UX design of the MicroLend application successfully translates complex rural microfinance operations into a clear, manageable, and highly functional digital interface. By adhering to core usability principles, role-based access, and a strong design system, the frontend ensures that microfinance institutions can efficiently manage their portfolios while minimizing cognitive load on the staff.')

doc_path = os.path.join(docs_dir, 'MicroLend_UIUX_Prototype_Report.docx')
doc.save(doc_path)
print(f"DOCX generated successfully at {doc_path}")
