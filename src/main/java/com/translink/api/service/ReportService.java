package com.translink.api.service;

import com.translink.api.dto.ReportDtos.*;
import com.translink.api.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final TripRepository tripRepository;
    private final ExpenseRepository expenseRepository;
    private final WalletRequestRepository walletRepository;
    private final ApprovalWorkflowRepository workflowRepository;

    public ReportService(VehicleRepository vehicleRepository,
                         DriverRepository driverRepository,
                         TripRepository tripRepository,
                         ExpenseRepository expenseRepository,
                         WalletRequestRepository walletRepository,
                         ApprovalWorkflowRepository workflowRepository) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.tripRepository = tripRepository;
        this.expenseRepository = expenseRepository;
        this.walletRepository = walletRepository;
        this.workflowRepository = workflowRepository;
    }

    public KpiDashboardDto getKpis(String tenantId) {
        KpiDashboardDto dto = new KpiDashboardDto();

        // Vehicles
        long totalVehicles = vehicleRepository.countByTenantIdAndIsDeletedFalse(tenantId);
        long availVehicles = vehicleRepository.countByTenantIdAndStatusAndIsDeletedFalse(tenantId, "AVAILABLE");
        long inTripVehicles = vehicleRepository.countByTenantIdAndStatusAndIsDeletedFalse(tenantId, "IN_TRIP");
        long maintVehicles = vehicleRepository.countByTenantIdAndStatusAndIsDeletedFalse(tenantId, "UNDER_MAINTENANCE");
        dto.setVehicles(new VehicleKpis(totalVehicles, availVehicles, inTripVehicles, maintVehicles));

        // Drivers
        long totalDrivers = driverRepository.countByTenantIdAndIsDeletedFalse(tenantId);
        long availDrivers = driverRepository.countByTenantIdAndStatusAndIsDeletedFalse(tenantId, "AVAILABLE");
        long onTripDrivers = driverRepository.countByTenantIdAndStatusAndIsDeletedFalse(tenantId, "ON_TRIP");
        long offDutyDrivers = driverRepository.countByTenantIdAndStatusAndIsDeletedFalse(tenantId, "OFF");
        dto.setDrivers(new DriverKpis(totalDrivers, availDrivers, onTripDrivers, offDutyDrivers));

        // Trips by status
        Map<String, Long> tripsMap = new HashMap<>();
        tripsMap.put("DRAFT", tripRepository.countByTenantIdAndStatus(tenantId, "DRAFT"));
        tripsMap.put("SUBMITTED", tripRepository.countByTenantIdAndStatus(tenantId, "SUBMITTED"));
        tripsMap.put("APPROVED", tripRepository.countByTenantIdAndStatus(tenantId, "APPROVED"));
        tripsMap.put("ASSIGNED", tripRepository.countByTenantIdAndStatus(tenantId, "ASSIGNED"));
        tripsMap.put("IN_PROGRESS", tripRepository.countByTenantIdAndStatus(tenantId, "IN_PROGRESS"));
        tripsMap.put("COMPLETED", tripRepository.countByTenantIdAndStatus(tenantId, "COMPLETED"));
        tripsMap.put("CLOSED", tripRepository.countByTenantIdAndStatus(tenantId, "CLOSED"));
        tripsMap.put("CANCELLED", tripRepository.countByTenantIdAndStatus(tenantId, "CANCELLED"));
        dto.setTripsByStatus(tripsMap);

        // Expenses
        BigDecimal totalExpenses = expenseRepository.sumTotalExpenses(tenantId);
        long countExpenses = expenseRepository.countByTenantId(tenantId);
        long pendingExpenses = expenseRepository.countByTenantIdAndStatus(tenantId, "SUBMITTED");
        dto.setExpenses(new ExpenseKpis(totalExpenses, countExpenses, pendingExpenses));

        // Wallet
        BigDecimal totalReq = walletRepository.sumTotalRequested(tenantId);
        BigDecimal totalApp = walletRepository.sumTotalApproved(tenantId);
        long pendingWallet = walletRepository.countByTenantIdAndStatus(tenantId, "SUBMITTED");
        dto.setWallet(new WalletKpis(totalReq, totalApp, pendingWallet));

        // Approvals
        long pendingApprovals = workflowRepository.countByTenantIdAndStatus(tenantId, "IN_PROGRESS");
        dto.setPendingApprovals(pendingApprovals);

        return dto;
    }

    public List<CategoryExpenseDto> getExpensesByCategory(String tenantId) {
        List<Object[]> rows = expenseRepository.sumExpensesByCategory(tenantId);
        List<CategoryExpenseDto> result = new ArrayList<>();
        for (Object[] r : rows) {
            String cat = (String) r[0];
            BigDecimal amount = (BigDecimal) r[1];
            result.add(new CategoryExpenseDto(cat, amount));
        }
        return result;
    }
}
