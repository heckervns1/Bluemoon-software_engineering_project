package vn.bluemoon.api.resident.household;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class HouseholdController {

    private final HouseholdService householdService;

    public HouseholdController(HouseholdService householdService) {
        this.householdService = householdService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ACCOUNTANT')")
    @GetMapping("/households")
    public ResponseEntity<List<HouseholdResponse>> getAll(
            @RequestParam(required = false) Long apartmentId) {
        return ResponseEntity.ok(householdService.findAll(apartmentId));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ACCOUNTANT')")
    @GetMapping("/households/{id}")
    public ResponseEntity<HouseholdResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(householdService.findById(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/households")
    public ResponseEntity<HouseholdResponse> create(@Valid @RequestBody HouseholdRequest request) {
        HouseholdResponse created = householdService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/households/" + created.id())).body(created);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/households/{id}")
    public ResponseEntity<HouseholdResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody HouseholdRequest request) {
        return ResponseEntity.ok(householdService.update(id, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/households/{id}/deactivate")
    public ResponseEntity<HouseholdResponse> deactivate(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate activeTo) {
        return ResponseEntity.ok(householdService.deactivate(id, activeTo));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ACCOUNTANT')")
    @GetMapping("/households/{householdId}/residents")
    public ResponseEntity<List<HouseholdResidentResponse>> getResidents(@PathVariable Long householdId) {
        return ResponseEntity.ok(householdService.getResidents(householdId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/household-residents")
    public ResponseEntity<HouseholdResidentResponse> addResident(
            @Valid @RequestBody HouseholdResidentRequest request) {
        HouseholdResidentResponse created = householdService.addResident(request);
        return ResponseEntity.created(URI.create("/api/v1/households/" + created.householdId() + "/residents"))
                .body(created);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/household-residents/{householdId}/{personId}")
    public ResponseEntity<HouseholdResidentResponse> updateResidentPeriod(
            @PathVariable Long householdId,
            @PathVariable Long personId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate activeFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate activeTo,
            @RequestParam(required = false) String relationship) {
        return ResponseEntity.ok(
                householdService.updateResidentPeriod(householdId, personId, activeFrom, activeTo, relationship));
    }
}