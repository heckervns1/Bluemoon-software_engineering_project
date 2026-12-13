package vn.bluemoon.api.billing.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.bluemoon.api.auth.AppUser;
import vn.bluemoon.api.billing.domain.FeeType;
import vn.bluemoon.api.billing.dto.BillingDtos.*;
import vn.bluemoon.api.billing.service.FeeBillingService;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class BillingController {

    private final FeeBillingService billingService;

    public BillingController(FeeBillingService billingService) {
        this.billingService = billingService;
    }

    @GetMapping("/fee-types")
    public List<FeeType> getFeeTypes() {
        return billingService.listFeeTypes();
    }

    @GetMapping("/fee-rates")
    public List<FeeRateResponse> listFeeRates() {
        return billingService.listFeeRates();
    }

    @PostMapping("/fee-rates")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'ACCOUNTANT')")
    public FeeRateResponse createFeeRate(@Valid @RequestBody CreateFeeRateRequest request) {
        return billingService.createFeeRate(request);
    }

    @PostMapping("/billing-periods")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'ACCOUNTANT')")
    public BillingPeriodResponse createBillingPeriod(
            @Valid @RequestBody CreateBillingPeriodRequest request,
            @AuthenticationPrincipal AppUser currentUser) {
        return billingService.createBillingPeriod(request, currentUser.getId());
    }

    @GetMapping("/billing-periods")
    public List<BillingPeriodResponse> listBillingPeriods() {
        return billingService.listBillingPeriods();
    }

    // Chỉ quản trị viên được đóng kỳ thu
    @PostMapping("/billing-periods/{periodId}/close")
    @PreAuthorize("hasRole('ADMIN')")
    public BillingPeriodResponse closeBillingPeriod(@PathVariable Long periodId) {
        return billingService.closeBillingPeriod(periodId);
    }

    @PostMapping("/billing-periods/{periodId}/generate-charges")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public GenerateChargesResponse generateCharges(
            @PathVariable Long periodId,
            @RequestBody(required = false) GenerateChargesRequest request,
            @AuthenticationPrincipal AppUser currentUser) {
        return billingService.generateChargesForPeriod(periodId, request, currentUser.getId());
    }

    @GetMapping("/charges")
    public List<ChargeItemResponse> listCharges(
            @RequestParam(required = false) Long periodId,
            @RequestParam(required = false) Long householdId) {
        return billingService.listCharges(periodId, householdId);
    }

    @PostMapping("/payments")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'ACCOUNTANT')")
    public PaymentResponse recordPayment(
            @Valid @RequestBody RecordPaymentRequest request,
            @AuthenticationPrincipal AppUser currentUser) {
        return billingService.recordPayment(request, currentUser.getId());
    }

    @GetMapping("/billing-periods/{periodId}/summary")
    public PeriodSummaryResponse getPeriodSummary(@PathVariable Long periodId) {
        return billingService.getPeriodSummary(periodId);
    }
}