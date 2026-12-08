import os
import subprocess
import asyncio
import json

# This script will orchestrate everything.
def run_command(cmd, wait=True):
    print(f"Running: {cmd}")
    process = subprocess.Popen(cmd, shell=True)
    if wait:
        process.wait()

def ensure_dirs():
    os.makedirs('docs/images/code', exist_ok=True)
    os.makedirs('docs/images/swagger', exist_ok=True)
    os.makedirs('docs/images/db', exist_ok=True)

# Define the components to capture
COMPONENTS = {
    'Authentication & Security': {
        'controller': 'src/main/java/com/microfinance/lending/controller/AuthenticationController.java',
        'service': 'src/main/java/com/microfinance/lending/service/impl/AuthenticationServiceImpl.java',
        'swagger': ('/api/v1/auth/login', 'post', 'login.png'),
        'db': ('SELECT id, email, role, status FROM users', 'users.png')
    },
    'Borrower & Group Management': {
        'controller': 'src/main/java/com/microfinance/lending/controller/BorrowerController.java',
        'service': 'src/main/java/com/microfinance/lending/service/impl/BorrowerServiceImpl.java',
        'swagger': ('/api/v1/borrowers', 'get', 'borrowers_get.png'),
        'db': ('SELECT id, first_name, last_name, kyc_status FROM borrowers', 'borrowers.png')
    },
    'Loan Management': {
        'controller': 'src/main/java/com/microfinance/lending/controller/LoanController.java',
        'service': 'src/main/java/com/microfinance/lending/service/impl/LoanServiceImpl.java',
        'swagger': ('/api/v1/loans', 'get', 'loans_get.png'),
        'db': ('SELECT id, product_id, loan_amount, status FROM loans', 'loans.png')
    },
    'Accounting / General Ledger': {
        'controller': 'src/main/java/com/microfinance/lending/controller/accounting/JournalEntryController.java',
        'service': 'src/main/java/com/microfinance/lending/service/impl/AccountingServiceImpl.java',
        'swagger': ('/api/v1/accounting/journal-entries', 'get', 'accounting_journals.png'),
        'db': ('SELECT id, account_code, account_name, balance FROM accounts', 'accounts.png')
    }
}

def generate_code_images():
    from generate_code_images import generate_code_image
    
    for module, data in COMPONENTS.items():
        if os.path.exists(data['controller']):
            out_path = f"docs/images/code/{module.replace(' ', '_').replace('/', '_')}_controller.png"
            generate_code_image(data['controller'], out_path, 15, 45) # capture a portion
            
        if os.path.exists(data['service']):
            out_path = f"docs/images/code/{module.replace(' ', '_').replace('/', '_')}_service.png"
            generate_code_image(data['service'], out_path, 15, 45)

def generate_swagger_images():
    # Will run capture_swagger.py which needs to be updated with these endpoints
    pass
    
def main():
    ensure_dirs()
    print("Generating code images...")
    # generate_code_images() # Assuming python packages are installed
    
if __name__ == '__main__':
    main()
