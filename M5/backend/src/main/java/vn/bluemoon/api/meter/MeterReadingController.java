package vn.bluemoon.api.meter;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/meter-readings")
public class MeterReadingController {

    private final MeterReadingService meterReadingService;

    public MeterReadingController(MeterReadingService meterReadingService) {
        this.meterReadingService = meterReadingService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ACCOUNTANT')")
    @GetMapping
    public ResponseEntity<List<MeterReadingResponse>> getAll(
            @RequestParam(required = false) Long periodId,
            @RequestParam(required = false) Long apartmentId) {
        return ResponseEntity.ok(meterReadingService.findAll(periodId, apartmentId));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ACCOUNTANT')")
    @GetMapping("/{id}")
    public ResponseEntity<MeterReadingResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(meterReadingService.findById(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ACCOUNTANT')")
    @PostMapping
    public ResponseEntity<MeterReadingResponse> create(@Valid @RequestBody MeterReadingRequest request) {
        MeterReadingResponse created = meterReadingService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/meter-readings/" + created.id())).body(created);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ACCOUNTANT')")
    @PutMapping("/{id}")
    public ResponseEntity<MeterReadingResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody MeterReadingRequest request) {
        return ResponseEntity.ok(meterReadingService.update(id, request));
    }
}