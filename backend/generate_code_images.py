import os
from pygments import highlight
from pygments.lexers import JavaLexer
from pygments.formatters import ImageFormatter

def generate_code_image(source_file, target_image, start_line=0, end_line=None, highlight_lines=None):
    with open(source_file, 'r', encoding='utf-8') as f:
        lines = f.readlines()
        
    if end_line is None:
        end_line = len(lines)
        
    code_snippet = "".join(lines[start_line:end_line])
    
    # We use a white background for documentation to save ink, or a dark theme if preferred. 'tango' or 'xcode' is good for print.
    formatter = ImageFormatter(font_size=18, style='xcode', line_numbers=False, line_pad=4)
    
    image_bytes = highlight(code_snippet, JavaLexer(), formatter)
    
    # Ensure directory exists
    os.makedirs(os.path.dirname(target_image), exist_ok=True)
    
    with open(target_image, 'wb') as f:
        f.write(image_bytes)

# Test
if __name__ == '__main__':
    # Test file
    os.makedirs('docs/images/code', exist_ok=True)
    generate_code_image(
        'src/main/java/com/microfinance/lending/controller/AuthenticationController.java', 
        'docs/images/code/auth_controller.png', 
        15, 40
    )
    print("Done")
