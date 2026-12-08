import os
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, Image, KeepTogether, PageBreak
from reportlab.lib.units import inch
from reportlab.lib import colors

from docx import Document
from docx.shared import Inches, Pt
from docx.enum.text import WD_ALIGN_PARAGRAPH

def create_pdf(output_path, content_blocks):
    doc = SimpleDocTemplate(output_path, pagesize=A4,
                            rightMargin=50, leftMargin=50,
                            topMargin=50, bottomMargin=50)
    styles = getSampleStyleSheet()
    
    # Custom styles
    title_style = ParagraphStyle(
        'TitleStyle',
        parent=styles['Heading1'],
        fontSize=24,
        spaceAfter=30,
        alignment=1, # Center
        textColor=colors.HexColor('#2c3e50')
    )
    
    heading1_style = ParagraphStyle(
        'Heading1Style',
        parent=styles['Heading1'],
        fontSize=18,
        spaceBefore=20,
        spaceAfter=15,
        textColor=colors.HexColor('#2980b9'),
        keepWithNext=True
    )
    
    heading2_style = ParagraphStyle(
        'Heading2Style',
        parent=styles['Heading2'],
        fontSize=14,
        spaceBefore=15,
        spaceAfter=10,
        textColor=colors.HexColor('#34495e'),
        keepWithNext=True
    )
    
    body_style = ParagraphStyle(
        'BodyStyle',
        parent=styles['Normal'],
        fontSize=11,
        spaceBefore=6,
        spaceAfter=6,
        leading=14
    )
    
    caption_style = ParagraphStyle(
        'CaptionStyle',
        parent=styles['Italic'],
        fontSize=10,
        spaceBefore=5,
        spaceAfter=15,
        alignment=1, # Center
        textColor=colors.HexColor('#7f8c8d')
    )
    
    story = []
    
    for block in content_blocks:
        b_type = block.get('type')
        if b_type == 'title':
            story.append(Paragraph(block['text'], title_style))
        elif b_type == 'h1':
            story.append(Paragraph(block['text'], heading1_style))
        elif b_type == 'h2':
            story.append(Paragraph(block['text'], heading2_style))
        elif b_type == 'p':
            story.append(Paragraph(block['text'], body_style))
        elif b_type == 'page_break':
            story.append(PageBreak())
        elif b_type == 'image':
            img_path = block['path']
            caption = block.get('caption', '')
            if os.path.exists(img_path):
                img = Image(img_path)
                # Max width ~490 points, max height ~650 points
                max_width = 490
                max_height = 600
                
                # Get actual image size
                img_w, img_h = img.wrap(0, 0)
                
                # Scale if necessary
                ratio = min(max_width / float(img_w), max_height / float(img_h), 1.0)
                
                # We don't want to shrink it too much, but we have to fit the page width at least
                width = img_w * ratio
                height = img_h * ratio
                
                img.drawWidth = width
                img.drawHeight = height
                
                # Keep image and caption together
                elements = [img]
                if caption:
                    elements.append(Paragraph(caption, caption_style))
                else:
                    elements.append(Spacer(1, 0.2*inch))
                
                story.append(KeepTogether(elements))
            else:
                story.append(Paragraph(f"[Image not found: {img_path}]", body_style))
                
    doc.build(story)
    print(f"Generated {output_path}")

def create_docx(output_path, content_blocks):
    doc = Document()
    
    # Set default font
    style = doc.styles['Normal']
    font = style.font
    font.name = 'Calibri'
    font.size = Pt(11)
    
    for block in content_blocks:
        b_type = block.get('type')
        if b_type == 'title':
            p = doc.add_heading(block['text'], 0)
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        elif b_type == 'h1':
            doc.add_heading(block['text'], level=1)
        elif b_type == 'h2':
            doc.add_heading(block['text'], level=2)
        elif b_type == 'p':
            doc.add_paragraph(block['text'])
        elif b_type == 'page_break':
            doc.add_page_break()
        elif b_type == 'image':
            img_path = block['path']
            caption = block.get('caption', '')
            if os.path.exists(img_path):
                # add image
                doc.add_picture(img_path, width=Inches(6.0)) # approx max width
                # add caption
                if caption:
                    p = doc.add_paragraph(caption)
                    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
                    p.style = doc.styles['Caption']
            else:
                doc.add_paragraph(f"[Image not found: {img_path}]")
                
    doc.save(output_path)
    print(f"Generated {output_path}")

def generate_full_docs():
    blocks = []
    
    # 1. TITLE PAGE
    blocks.append({'type': 'title', 'text': 'MicroLend - Microfinance Rural Lending Management System'})
    blocks.append({'type': 'title', 'text': 'Backend Technical Documentation'})
    blocks.append({'type': 'page_break'})
    
    # 2. OVERVIEW
    blocks.append({'type': 'h1', 'text': '1. Backend Overview'})
    blocks.append({'type': 'p', 'text': 'MicroLend is a comprehensive microfinance management system backend built with Spring Boot. It provides RESTful APIs for managing borrowers, joint liability groups (JLGs), loan applications, disbursements, and field collections.'})
    
    # 3. TECHNOLOGY STACK
    blocks.append({'type': 'h1', 'text': '2. Technology Stack'})
    blocks.append({'type': 'p', 'text': '- Framework: Spring Boot 3.x\n- Language: Java 17+\n- Database: PostgreSQL\n- Security: Spring Security, JWT\n- Documentation: OpenAPI / Swagger UI\n- Build Tool: Maven'})
    
    # Add an example image for testing layout
    # blocks.append({'type': 'image', 'path': 'docs/images/swagger/general_info.png', 'caption': 'Figure 1: Swagger UI Documentation'})
    
    # Add more sections based on the actual modules we capture...
    # (In the final script, I will construct `blocks` by importing definitions from a separate list or generating them dynamically)
    
    return blocks

if __name__ == '__main__':
    os.makedirs('docs', exist_ok=True)
    blocks = generate_full_docs()
    create_pdf('docs/MicroLend_Backend_Technical_Documentation.pdf', blocks)
    create_docx('docs/MicroLend_Backend_Technical_Documentation.docx', blocks)
