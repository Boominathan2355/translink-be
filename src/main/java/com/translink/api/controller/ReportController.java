package com.translink.api.controller;

import com.translink.api.dto.ApiResponse;
import com.translink.api.dto.ReportDtos.CategoryExpenseDto;
import com.translink.api.dto.ReportDtos.KpiDashboardDto;
import com.translink.api.security.UserPrincipal;
import com.translink.api.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/kpis")
    @PreAuthorize("hasAuthority('report:read') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<KpiDashboardDto>> getKpis(@AuthenticationPrincipal UserPrincipal principal) {
        KpiDashboardDto kpis = reportService.getKpis(principal.getTenantId());
        return ResponseEntity.ok(ApiResponse.ok(kpis));
    }

    @GetMapping("/expenses-by-category")
    @PreAuthorize("hasAuthority('report:read') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<List<CategoryExpenseDto>>> getExpensesByCategory(@AuthenticationPrincipal UserPrincipal principal) {
        List<CategoryExpenseDto> list = reportService.getExpensesByCategory(principal.getTenantId());
        return ResponseEntity.ok(ApiResponse.ok(list));
    }
}
