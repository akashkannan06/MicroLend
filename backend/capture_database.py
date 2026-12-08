import psycopg2
import pandas as pd
import matplotlib.pyplot as plt
import os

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

def capture_table_screenshot(query, output_file, max_rows=5, title="Database Table"):
    try:
        conn = psycopg2.connect(**get_db_config())
        df = pd.read_sql_query(query, conn)
        conn.close()
        
        # Limit rows
        df = df.head(max_rows)
        
        # Plotting the table
        fig, ax = plt.subplots(figsize=(10, len(df)*0.5 + 1.5)) # adjust size based on rows
        ax.axis('tight')
        ax.axis('off')
        
        # Truncate long strings for better display
        for col in df.columns:
            if df[col].dtype == 'object':
                df[col] = df[col].apply(lambda x: (str(x)[:25] + '...') if isinstance(x, str) and len(str(x)) > 25 else x)
        
        table = ax.table(cellText=df.values, colLabels=df.columns, cellLoc='center', loc='center')
        table.auto_set_font_size(False)
        table.set_fontsize(10)
        table.scale(1.2, 1.5)
        
        # Add title
        plt.title(title, fontweight="bold")
        
        os.makedirs(os.path.dirname(output_file), exist_ok=True)
        plt.savefig(output_file, bbox_inches='tight', dpi=300)
        plt.close()
        print(f"Saved {output_file}")
    except Exception as e:
        print(f"Failed to capture {output_file}: {e}")

if __name__ == '__main__':
    os.makedirs('docs/images/db', exist_ok=True)
    
    queries = [
        ("SELECT id, email, role, branch_id FROM users", "docs/images/db/users.png", "Users Table"),
        ("SELECT id, first_name, last_name, status, branch_id FROM borrowers", "docs/images/db/borrowers.png", "Borrowers Table"),
        ("SELECT id, product_name, interest_rate, min_amount, max_amount FROM loan_products", "docs/images/db/loan_products.png", "Loan Products"),
        ("SELECT id, loan_amount, status, borrower_id FROM loans", "docs/images/db/loans.png", "Loans Table"),
        ("SELECT id, account_code, account_name, account_type FROM accounts", "docs/images/db/accounts.png", "Chart of Accounts"),
        ("SELECT id, amount, status, date FROM disbursements", "docs/images/db/disbursements.png", "Disbursements"),
    ]
    
    for q, file, title in queries:
        capture_table_screenshot(q, file, title=title)
