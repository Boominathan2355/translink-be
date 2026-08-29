package com.translink.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ExpenseDtos {

    public static class CreateExpenseRequest {
        private String tripId;
        private String vehicleId;
        private String walletRequestId;

        @NotBlank(message = "Category is required")
        private String category;

        @NotNull(message = "Amount is required")
        private BigDecimal amount;

        private String currency;
        private LocalDate expenseDate;
        private String description;

        public CreateExpenseRequest() {}

        public String getTripId() { return tripId; }
        public void setTripId(String tripId) { this.tripId = tripId; }

        public String getVehicleId() { return vehicleId; }
        public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }

        public String getWalletRequestId() { return walletRequestId; }
        public void setWalletRequestId(String walletRequestId) { this.walletRequestId = walletRequestId; }

        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }

        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }

        public LocalDate getExpenseDate() { return expenseDate; }
        public void setExpenseDate(LocalDate expenseDate) { this.expenseDate = expenseDate; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class UpdateExpenseRequest {
        private String category;
        private BigDecimal amount;
        private String currency;
        private LocalDate expenseDate;
        private String description;

        public UpdateExpenseRequest() {}

        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }

        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }

        public LocalDate getExpenseDate() { return expenseDate; }
        public void setExpenseDate(LocalDate expenseDate) { this.expenseDate = expenseDate; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }
}
