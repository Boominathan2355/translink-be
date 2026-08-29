package com.translink.api.dto;

import java.math.BigDecimal;
import java.util.Map;

public class ReportDtos {

    public static class KpiDashboardDto {
        private VehicleKpis vehicles;
        private DriverKpis drivers;
        private Map<String, Long> tripsByStatus;
        private ExpenseKpis expenses;
        private WalletKpis wallet;
        private long pendingApprovals;

        public KpiDashboardDto() {}

        public VehicleKpis getVehicles() { return vehicles; }
        public void setVehicles(VehicleKpis vehicles) { this.vehicles = vehicles; }

        public DriverKpis getDrivers() { return drivers; }
        public void setDrivers(DriverKpis drivers) { this.drivers = drivers; }

        public Map<String, Long> getTripsByStatus() { return tripsByStatus; }
        public void setTripsByStatus(Map<String, Long> tripsByStatus) { this.tripsByStatus = tripsByStatus; }

        public ExpenseKpis getExpenses() { return expenses; }
        public void setExpenses(ExpenseKpis expenses) { this.expenses = expenses; }

        public WalletKpis getWallet() { return wallet; }
        public void setWallet(WalletKpis wallet) { this.wallet = wallet; }

        public long getPendingApprovals() { return pendingApprovals; }
        public void setPendingApprovals(long pendingApprovals) { this.pendingApprovals = pendingApprovals; }
    }

    public static class VehicleKpis {
        private long total;
        private long available;
        private long inTrip;
        private long underMaintenance;

        public VehicleKpis() {}

        public VehicleKpis(long total, long available, long inTrip, long underMaintenance) {
            this.total = total;
            this.available = available;
            this.inTrip = inTrip;
            this.underMaintenance = underMaintenance;
        }

        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }

        public long getAvailable() { return available; }
        public void setAvailable(long available) { this.available = available; }

        public long getInTrip() { return inTrip; }
        public void setInTrip(long inTrip) { this.inTrip = inTrip; }

        public long getUnderMaintenance() { return underMaintenance; }
        public void setUnderMaintenance(long underMaintenance) { this.underMaintenance = underMaintenance; }
    }

    public static class DriverKpis {
        private long total;
        private long available;
        private long onTrip;
        private long offDuty;

        public DriverKpis() {}

        public DriverKpis(long total, long available, long onTrip, long offDuty) {
            this.total = total;
            this.available = available;
            this.onTrip = onTrip;
            this.offDuty = offDuty;
        }

        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }

        public long getAvailable() { return available; }
        public void setAvailable(long available) { this.available = available; }

        public long getOnTrip() { return onTrip; }
        public void setOnTrip(long onTrip) { this.onTrip = onTrip; }

        public long getOffDuty() { return offDuty; }
        public void setOffDuty(long offDuty) { this.offDuty = offDuty; }
    }

    public static class ExpenseKpis {
        private BigDecimal totalAmount;
        private long totalCount;
        private long pendingCount;

        public ExpenseKpis() {}

        public ExpenseKpis(BigDecimal totalAmount, long totalCount, long pendingCount) {
            this.totalAmount = totalAmount;
            this.totalCount = totalCount;
            this.pendingCount = pendingCount;
        }

        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

        public long getTotalCount() { return totalCount; }
        public void setTotalCount(long totalCount) { this.totalCount = totalCount; }

        public long getPendingCount() { return pendingCount; }
        public void setPendingCount(long pendingCount) { this.pendingCount = pendingCount; }
    }

    public static class WalletKpis {
        private BigDecimal totalRequested;
        private BigDecimal totalApproved;
        private long pendingCount;

        public WalletKpis() {}

        public WalletKpis(BigDecimal totalRequested, BigDecimal totalApproved, long pendingCount) {
            this.totalRequested = totalRequested;
            this.totalApproved = totalApproved;
            this.pendingCount = pendingCount;
        }

        public BigDecimal getTotalRequested() { return totalRequested; }
        public void setTotalRequested(BigDecimal totalRequested) { this.totalRequested = totalRequested; }

        public BigDecimal getTotalApproved() { return totalApproved; }
        public void setTotalApproved(BigDecimal totalApproved) { this.totalApproved = totalApproved; }

        public long getPendingCount() { return pendingCount; }
        public void setPendingCount(long pendingCount) { this.pendingCount = pendingCount; }
    }

    public static class CategoryExpenseDto {
        private String category;
        private BigDecimal amount;

        public CategoryExpenseDto() {}

        public CategoryExpenseDto(String category, BigDecimal amount) {
            this.category = category;
            this.amount = amount;
        }

        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
    }
}
