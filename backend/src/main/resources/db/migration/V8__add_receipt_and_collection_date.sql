ALTER TABLE repayment_transactions ADD COLUMN receipt_number VARCHAR(30);
ALTER TABLE repayment_transactions ADD COLUMN collection_date DATE;

-- Update existing records if any
UPDATE repayment_transactions 
SET receipt_number = 'REC-' || transaction_id, 
    collection_date = payment_date 
WHERE receipt_number IS NULL;

-- Set constraints
ALTER TABLE repayment_transactions ALTER COLUMN receipt_number SET NOT NULL;
ALTER TABLE repayment_transactions ALTER COLUMN collection_date SET NOT NULL;
ALTER TABLE repayment_transactions ADD CONSTRAINT uq_receipt_number UNIQUE (receipt_number);
