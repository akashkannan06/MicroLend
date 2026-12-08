import os
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.style import WD_STYLE_TYPE
from docx.oxml import OxmlElement
from docx.oxml.ns import qn

def add_page_borders(doc):
    # Iterate through all sections to apply borders
    for section in doc.sections:
        sectPr = section._sectPr
        # Remove existing pgBorders if any
        existing_borders = sectPr.xpath('./w:pgBorders')
        if existing_borders:
            for border in existing_borders:
                sectPr.remove(border)
                
        pgBorders = OxmlElement('w:pgBorders')
        pgBorders.set(qn('w:offsetFrom'), 'text')
        
        for border_name in ['top', 'left', 'bottom', 'right']:
            border = OxmlElement(f'w:{border_name}')
            border.set(qn('w:val'), 'single')
            border.set(qn('w:sz'), '12')  # 1.5 pt
            border.set(qn('w:space'), '24')
            border.set(qn('w:color'), '000000')
            pgBorders.append(border)
            
        sectPr.append(pgBorders)

def add_header_text(doc):
    # Simulates the college header logo/text
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    
    r1 = p.add_run("SRI KRISHNA COLLEGE OF ENGINEERING AND TECHNOLOGY\n")
    r1.font.bold = True
    r1.font.size = Pt(14)
    r1.font.color.rgb = RGBColor(192, 0, 0) # Dark red
    
    r2 = p.add_run("An Autonomous Institution | Approved by AICTE | Affiliated to Anna University | Accredited by NAAC with A++ Grade\n")
    r2.font.size = Pt(8)
    
    r3 = p.add_run("Kuniamuthur, Coimbatore - 641008\n")
    r3.font.size = Pt(8)
    
    r4 = p.add_run("Phone: (0422)-2678001 (7 Lines) | Email: info@skcet.ac.in | Website: www.skcet.ac.in")
    r4.font.size = Pt(8)

def generate_pages():
    doc = Document()
    
    # Set default font
    style = doc.styles['Normal']
    font = style.font
    font.name = 'Times New Roman'
    font.size = Pt(12)
    
    # PAGE 1: COVER PAGE
    add_header_text(doc)
    
    for _ in range(3):
        doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
        
    title = doc.add_paragraph("MICROLEND – MICROFINANCE RURAL LENDING MANAGEMENT SYSTEM")
    title.alignment = WD_ALIGN_PARAGRAPH.CENTER
    title.runs[0].font.size = Pt(18)
    title.runs[0].bold = True

    for _ in range(2):
        doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
        
    p2 = doc.add_paragraph("A PROJECT REPORT")
    p2.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p2.runs[0].bold = True
    p2.runs[0].font.size = Pt(14)
    
    for _ in range(2):
        doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
        
    p3 = doc.add_paragraph("Submitted by")
    p3.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p3.runs[0].font.italic = True
    p3.runs[0].bold = True

    for _ in range(2):
        doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER

    p4 = doc.add_paragraph("AKASH KANNAN (2403727720521015)")
    p4.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p4.runs[0].bold = True
    p4.runs[0].font.size = Pt(14)

    for _ in range(2):
        doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER

    p5 = doc.add_paragraph("In partial fulfilment for the award of the degree")
    p5.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p5.runs[0].font.italic = True
    p5.runs[0].bold = True
    
    doc.add_paragraph("of").alignment = WD_ALIGN_PARAGRAPH.CENTER
    
    p6 = doc.add_paragraph("BACHELOR OF TECHNOLOGY")
    p6.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p6.runs[0].bold = True
    p6.runs[0].font.size = Pt(14)
    
    p7 = doc.add_paragraph("IN")
    p7.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p7.runs[0].bold = True
    
    p8 = doc.add_paragraph("INFORMATION TECHNOLOGY")
    p8.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p8.runs[0].bold = True
    p8.runs[0].font.size = Pt(14)
    
    for _ in range(3):
        doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
        
    p9 = doc.add_paragraph("SRI KRISHNA COLLEGE OF ENGINEERING AND TECHNOLOGY")
    p9.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p9.runs[0].bold = True
    p9.runs[0].font.size = Pt(14)
    
    p10 = doc.add_paragraph("An Autonomous Institution | Approved by AICTE | Affiliated to Anna University | Accredited by NAAC with A++ Grade")
    p10.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p10.runs[0].bold = True
    p10.runs[0].font.size = Pt(10)
    
    p11 = doc.add_paragraph("KUNIAMUTHUR, COIMBATORE – 641008")
    p11.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p11.runs[0].bold = True
    p11.runs[0].font.size = Pt(10)
    
    for _ in range(2):
        doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
        
    doc.add_paragraph("September 2026").alignment = WD_ALIGN_PARAGRAPH.CENTER

    doc.add_page_break()

    # PAGE 2: SDG
    add_header_text(doc)
    doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
    
    h_sdg = doc.add_paragraph("SUSTAINABLE DEVELOPMENT GOALS")
    h_sdg.alignment = WD_ALIGN_PARAGRAPH.CENTER
    h_sdg.runs[0].bold = True
    h_sdg.runs[0].font.size = Pt(14)
    
    sdg_desc = doc.add_paragraph(
        "The Sustainable Development Goals are a collection of 17 global goals designed to be a blueprint to achieve "
        "a better and more sustainable future for all. The SDGs, set in 2015 by the United Nations General Assembly and "
        "intended to be achieved by the year 2030, are a universal call to action.\n\n"
        "The MicroLend project directly contributes to SDG 1 (No Poverty) by providing access to microfinance services, "
        "SDG 8 (Decent Work and Economic Growth) by empowering rural entrepreneurs, and SDG 10 (Reduced Inequalities) "
        "by improving financial inclusion for underserved rural communities."
    )
    sdg_desc.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    
    doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
    
    table = doc.add_table(rows=6, cols=2)
    table.style = 'Table Grid'
    hdr_cells = table.rows[0].cells
    hdr_cells[0].text = "Questions"
    hdr_cells[1].text = "Answer"
    hdr_cells[0].paragraphs[0].alignment = WD_ALIGN_PARAGRAPH.CENTER
    hdr_cells[1].paragraphs[0].alignment = WD_ALIGN_PARAGRAPH.CENTER
    
    qna = [
        ("Which SDGs does the project directly address?", "SDG 1: No Poverty, SDG 8: Decent Work and Economic Growth, and SDG 10: Reduced Inequalities."),
        ("How does MicroLend support financial inclusion?", "By providing a centralized digital platform to manage small loans and joint liability groups for rural populations without access to traditional banking."),
        ("What strategies are implemented to support these goals?", "Digitizing loan applications, standardizing KYC, and automating collection sheets to reduce operational costs and expand reach."),
        ("How can progress be measured?", "Tracking the total number of rural borrowers registered, total loan disbursements, and successful repayment rates through the analytics dashboard."),
        ("How does the system contribute to rural economic development?", "By injecting capital efficiently into rural economies, allowing small businesses to grow and creating decent work opportunities.")
    ]
    
    for i, (q, a) in enumerate(qna):
        row = table.rows[i+1].cells
        row[0].text = q
        row[1].text = a
        
    doc.add_page_break()

    # PAGE 3: BONAFIDE CERTIFICATE
    add_header_text(doc)
    doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
    
    h_bon = doc.add_paragraph("BONAFIDE CERTIFICATE")
    h_bon.alignment = WD_ALIGN_PARAGRAPH.CENTER
    h_bon.runs[0].bold = True
    h_bon.runs[0].font.size = Pt(14)
    
    doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
    
    bon_desc = doc.add_paragraph(
        "Certified that this project report titled \"MicroLend – Microfinance Rural Lending Management System\" is the "
        "Bonafide work of AKASH KANNAN (2403727720521015) who carried out the project work under the prescribed academic "
        "requirements and supervision."
    )
    bon_desc.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    
    for _ in range(4):
        doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
        
    # Signatures Table for alignment
    sig_table = doc.add_table(rows=2, cols=2)
    sig_table.autofit = True
    
    # Left cell - HOD
    left_cell = sig_table.cell(0, 0)
    p_hod_sig = left_cell.add_paragraph("SIGNATURE")
    p_hod_sig.runs[0].bold = True
    p_hod_name = left_cell.add_paragraph("[HEAD OF DEPARTMENT NAME]")
    p_hod_name.runs[0].bold = True
    p_hod_title = left_cell.add_paragraph("HEAD OF THE DEPARTMENT\n\nProfessor\nDepartment of Information Technology\nSri Krishna College of Engineering and Technology\nKuniamuthur, Coimbatore – 641008.")
    
    # Right cell - Supervisor
    right_cell = sig_table.cell(0, 1)
    p_sup_sig = right_cell.add_paragraph("SIGNATURE")
    p_sup_sig.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    p_sup_sig.runs[0].bold = True
    p_sup_name = right_cell.add_paragraph("[PROJECT SUPERVISOR NAME]")
    p_sup_name.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    p_sup_name.runs[0].bold = True
    p_sup_title = right_cell.add_paragraph("SUPERVISOR\n\nProfessor\nDepartment of Information Technology\nSri Krishna College of Engineering and Technology\nKuniamuthur, Coimbatore – 641008.")
    p_sup_title.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    
    for _ in range(4):
        doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
        
    doc.add_paragraph("Submitted for the Project viva-voce examination held on __________________").alignment = WD_ALIGN_PARAGRAPH.LEFT
    
    for _ in range(3):
        doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
        
    examiner_table = doc.add_table(rows=1, cols=2)
    examiner_table.cell(0, 0).text = "INTERNAL EXAMINER"
    examiner_table.cell(0, 1).text = "EXTERNAL EXAMINER"
    examiner_table.cell(0, 1).paragraphs[0].alignment = WD_ALIGN_PARAGRAPH.RIGHT
    
    doc.add_page_break()

    # PAGE 4: ACKNOWLEDGEMENT
    h_ack = doc.add_paragraph("ACKNOWLEDGEMENT")
    h_ack.alignment = WD_ALIGN_PARAGRAPH.CENTER
    h_ack.runs[0].bold = True
    h_ack.runs[0].font.size = Pt(14)
    
    doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
    
    ack1 = doc.add_paragraph(
        "At this juncture, I take the opportunity to convey my sincere thanks and gratitude to the management of "
        "the college for providing all the facilities required for this project."
    )
    ack1.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    
    doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
    
    ack2 = doc.add_paragraph(
        "I wish to convey my gratitude to our college principal, Dr. K. Porkumaran for forwarding us to do our project "
        "and offering adequate duration to complete our project."
    )
    ack2.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    
    doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
    
    ack3 = doc.add_paragraph(
        "I would like to express my grateful thanks to [HEAD OF DEPARTMENT NAME], Head of the Department, "
        "Department of Information Technology for their encouragement and valuable guidance to this project."
    )
    ack3.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    
    doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
    
    ack4 = doc.add_paragraph(
        "I extend my gratitude to my beloved guide [PROJECT SUPERVISOR NAME], Assistant Professor, "
        "Department of Information Technology for their constant support and immense help at all stages of the project."
    )
    ack4.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    
    doc.add_paragraph().alignment = WD_ALIGN_PARAGRAPH.CENTER
    
    ack5 = doc.add_paragraph(
        "Finally, I thank all the faculty members of the Information Technology Department, my parents, and friends "
        "for their continuous encouragement and moral support."
    )
    ack5.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY

    add_page_borders(doc)
    
    print("Saving document...")
    doc.save("../MicroLend_Preliminary_Pages.docx")
    print("Document saved successfully at root directory.")

if __name__ == "__main__":
    generate_pages()
