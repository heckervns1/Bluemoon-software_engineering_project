package vn.bluemoon.api.resident.owner;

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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class ApartmentOwnerController {

    private final ApartmentOwnerService apartmentOwnerService;

    public ApartmentOwnerController(ApartmentOwnerService apartmentOwnerService) {
        this.apartmentOwnerService = apartmentOwnerService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ACCOUNTANT')")
    @GetMapping("/apartment-owners")
    public ResponseEntity<List<ApartmentOwnerResponse>> getAll() {
        return ResponseEntity.ok(apartmentOwnerService.findAll());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ACCOUNTANT')")
    @GetMapping("/apartments/{apartmentId}/owners")
    public ResponseEntity<List<ApartmentOwnerResponse>> getByApartment(@PathVariable Long apartmentId) {
        return ResponseEntity.ok(apartmentOwnerService.findByApartmentId(apartmentId));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ACCOUNTANT')")
    @GetMapping("/persons/{personId}/owned-apartments")
    public ResponseEntity<List<ApartmentOwnerResponse>> getByPerson(@PathVariable Long personId) {
        return ResponseEntity.ok(apartmentOwnerService.findByPersonId(personId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/apartment-owners")
    public ResponseEntity<ApartmentOwnerResponse> add(@Valid @RequestBody ApartmentOwnerRequest request) {
        ApartmentOwnerResponse created = apartmentOwnerService.add(request);
        return ResponseEntity.created(URI.create("/api/v1/apartments/" + created.apartmentId() + "/owners"))
                .body(created);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/apartment-owners/{apartmentId}/{personId}/end")
    public ResponseEntity<ApartmentOwnerResponse> endOwnership(
            @PathVariable Long apartmentId,
            @PathVariable Long personId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate activeFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate activeTo) {
        return ResponseEntity.ok(apartmentOwnerService.endOwnership(apartmentId, personId, activeFrom, activeTo));
    }
}