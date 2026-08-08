package com.qespe.customer_service.infrastructure.rest;

import com.qespe.customer_service.core.credit.domain.AccountReceivable;
import com.qespe.customer_service.core.credit.domain.ReceivablePayment;
import com.qespe.customer_service.core.credit.domain.ReceivableStatus;
import com.qespe.customer_service.core.credit.dto.AgingReportResponse;
import com.qespe.customer_service.core.credit.dto.CreditConfigRequest;
import com.qespe.customer_service.core.credit.dto.CreateReceivableRequest;
import com.qespe.customer_service.core.credit.dto.CustomerCreditSummary;
import com.qespe.customer_service.core.credit.dto.CustomerStatementResponse;
import com.qespe.customer_service.core.credit.dto.PaymentResponse;
import com.qespe.customer_service.core.credit.dto.ReceivablePaymentRow;
import com.qespe.customer_service.core.credit.dto.ReceivableResponse;
import com.qespe.customer_service.core.credit.dto.RecordPaymentRequest;
import com.qespe.customer_service.core.credit.port.in.AccountReceivableUseCase;
import com.qespe.customer_service.infrastructure.mapper.AccountReceivableRestMapper;
import com.qespe.customer_service.infrastructure.persistence.adapter.ReceivablePaymentFeedAdapter;
import com.qespe.customer_service.infrastructure.security.util.SecurityUtils;
import com.qespe.customer_service.shared.dto.PageResponse;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/customers")
public class AccountReceivableController {

    private final AccountReceivableUseCase useCase;
    private final AccountReceivableRestMapper mapper;
    private final SecurityUtils securityUtils;
    private final ReceivablePaymentFeedAdapter paymentFeed;

    /** Tope de seguridad del feed de abonos. Ver `listPayments`. */
    private static final int LIMITE_ABONOS = 500;

    public AccountReceivableController(
            AccountReceivableUseCase useCase,
            AccountReceivableRestMapper mapper,
            SecurityUtils securityUtils,
            ReceivablePaymentFeedAdapter paymentFeed
    ) {
        this.useCase = useCase;
        this.mapper = mapper;
        this.securityUtils = securityUtils;
        this.paymentFeed = paymentFeed;
    }

    public record ReceivablePaymentsResponse(
            List<ReceivablePaymentRow> content,
            int count,
            /** True si el rango tenia mas abonos que el tope. Se DICE, no se calla. */
            boolean truncated) {}

    /**
     * Los abonos de un RANGO, de todos los clientes.
     *
     * El estado de cuenta (`/{customerId}/statement`) responde "cuanto me debe
     * este"; esto responde "que entro hoy". Sin ello, el indice del mostrador
     * ensena las ventas del dia y se calla un dinero que si entro a la caja.
     */
    @GetMapping("/receivables/payments")
    public ReceivablePaymentsResponse listPayments(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        UUID companyId = securityUtils.getCurrentCompanyId();
        List<ReceivablePaymentRow> filas =
                paymentFeed.search(companyId, from, to, LIMITE_ABONOS + 1);

        boolean truncated = filas.size() > LIMITE_ABONOS;
        if (truncated) filas = filas.subList(0, LIMITE_ABONOS);

        return new ReceivablePaymentsResponse(filas, filas.size(), truncated);
    }

    @PostMapping("/receivables")
    @ResponseStatus(HttpStatus.CREATED)
    public ReceivableResponse createReceivable(@Valid @RequestBody CreateReceivableRequest request) {
        UUID actorId = securityUtils.getCurrentUserId();
        AccountReceivable created = useCase.createReceivable(request, actorId);
        return mapper.toResponse(created);
    }

    @GetMapping("/receivables")
    public PageResponse<ReceivableResponse> listReceivables(
            @RequestParam UUID companyId,
            @RequestParam(required = false) UUID customerId,
            @RequestParam(required = false) ReceivableStatus status,
            @RequestParam(required = false) Boolean overdue,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<ReceivableResponse> page = useCase.findReceivables(companyId, customerId, status, overdue, pageable)
                .map(mapper::toResponse);
        return PageResponse.from(page);
    }

    @GetMapping("/receivables/{id}")
    public ReceivableResponse getReceivable(@PathVariable UUID id) {
        return mapper.toResponse(useCase.getById(id));
    }

    @PostMapping("/receivables/{id}/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse recordPayment(
            @PathVariable UUID id,
            @Valid @RequestBody RecordPaymentRequest request
    ) {
        UUID actorId = securityUtils.getCurrentUserId();
        ReceivablePayment payment = useCase.recordPayment(id, request, actorId);
        return mapper.toPaymentResponse(payment);
    }

    @GetMapping("/{customerId}/statement")
    public CustomerStatementResponse getStatement(
            @PathVariable UUID customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return useCase.getCustomerStatement(customerId, from, to);
    }

    @GetMapping("/receivables/aging")
    public AgingReportResponse getAgingReport(@RequestParam UUID companyId) {
        return useCase.getAgingReport(companyId);
    }

    @GetMapping("/{customerId}/credit-summary")
    public CustomerCreditSummary getCreditSummary(@PathVariable UUID customerId) {
        return useCase.getCustomerCreditSummary(customerId);
    }

    @PutMapping("/{customerId}/credit-config")
    public void updateCreditConfig(
            @PathVariable UUID customerId,
            @Valid @RequestBody CreditConfigRequest request
    ) {
        UUID actorId = securityUtils.getCurrentUserId();
        useCase.updateCreditConfig(customerId, request, actorId);
    }

    @GetMapping("/{customerId}/credit-check")
    public CreditCheckResponse checkCredit(
            @PathVariable UUID customerId,
            @RequestParam BigDecimal amount
    ) {
        boolean available = useCase.checkCreditAvailable(customerId, amount);
        return new CreditCheckResponse(customerId, amount, available);
    }

    public record CreditCheckResponse(UUID customerId, BigDecimal requestedAmount, boolean available) {
    }
}
