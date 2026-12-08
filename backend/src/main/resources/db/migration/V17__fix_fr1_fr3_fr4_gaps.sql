-- FR1: Add household details to borrower
ALTER TABLE borrowers 
ADD COLUMN household_members INTEGER DEFAULT 0,
ADD COLUMN household_annual_expenses DECIMAL(12,2) DEFAULT 0.00;



-- FR4: Add document language preference to loan_applications
ALTER TABLE loan_applications 
ADD COLUMN document_language VARCHAR(20) DEFAULT 'ENGLISH';
