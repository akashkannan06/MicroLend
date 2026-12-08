import os
import fitz  # PyMuPDF

def pdf_to_images(pdf_path, output_dir):
    os.makedirs(output_dir, exist_ok=True)
    doc = fitz.open(pdf_path)
    
    print(f"Total pages: {len(doc)}")
    for i, page in enumerate(doc):
        pix = page.get_pixmap(dpi=150)
        output_file = os.path.join(output_dir, f"page_{i+1:02d}.png")
        pix.save(output_file)
        print(f"Saved {output_file}")
    
    print("Visual QA preparation complete.")

if __name__ == '__main__':
    pdf_to_images('docs/MicroLend_Backend_Technical_Documentation.pdf', 'docs/images/qa')
