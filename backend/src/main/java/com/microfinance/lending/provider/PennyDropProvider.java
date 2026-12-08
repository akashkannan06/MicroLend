package com.microfinance.lending.provider;

public interface PennyDropProvider {
    PennyDropResult verifyAccount(String accountNumber, String ifsc);
    
    public static class PennyDropResult {
        private boolean verified;
        private String accountHolderName;
        private String referenceNumber;
        
        public PennyDropResult(boolean verified, String accountHolderName, String referenceNumber) {
            this.verified = verified;
            this.accountHolderName = accountHolderName;
            this.referenceNumber = referenceNumber;
        }
        
        public boolean isVerified() { return verified; }
        public String getAccountHolderName() { return accountHolderName; }
        public String getReferenceNumber() { return referenceNumber; }
    }
}
