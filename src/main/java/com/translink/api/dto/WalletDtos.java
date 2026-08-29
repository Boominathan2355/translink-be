package com.translink.api.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class WalletDtos {

    public static class CreateWalletRequest {
        private String tripId;

        @NotNull(message = "Requested amount is required")
        private BigDecimal requestedAmount;

        private String currency;

        @jakarta.validation.constraints.NotBlank(message = "Reason is required")
        private String reason;

        public CreateWalletRequest() {}

        public String getTripId() { return tripId; }
        public void setTripId(String tripId) { this.tripId = tripId; }

        public BigDecimal getRequestedAmount() { return requestedAmount; }
        public void setRequestedAmount(BigDecimal requestedAmount) { this.requestedAmount = requestedAmount; }

        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }

    public static class ApproveWalletRequest {
        private BigDecimal approvedAmount;

        public ApproveWalletRequest() {}

        public BigDecimal getApprovedAmount() { return approvedAmount; }
        public void setApprovedAmount(BigDecimal approvedAmount) { this.approvedAmount = approvedAmount; }
    }

    public static class CloseWalletRequest {
        private String closureType;
        private BigDecimal usedAmount;
        private String financeNote;

        public CloseWalletRequest() {}

        public String getClosureType() { return closureType; }
        public void setClosureType(String closureType) { this.closureType = closureType; }

        public BigDecimal getUsedAmount() { return usedAmount; }
        public void setUsedAmount(BigDecimal usedAmount) { this.usedAmount = usedAmount; }

        public String getFinanceNote() { return financeNote; }
        public void setFinanceNote(String financeNote) { this.financeNote = financeNote; }
    }
}
