package vn.bluemoon.api.resident.owner;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ApartmentOwnerRepository extends JpaRepository<ApartmentOwner, ApartmentOwnerId> {

    boolean existsByApartmentIdAndPersonIdAndActiveFrom(Long apartmentId, Long personId, LocalDate activeFrom);

    boolean existsByApartmentIdAndActiveToIsNull(Long apartmentId);

    List<ApartmentOwner> findAllByOrderByApartmentIdAscActiveFromDesc();

    List<ApartmentOwner> findByApartmentIdOrderByActiveFromDesc(Long apartmentId);

    List<ApartmentOwner> findByPersonIdOrderByActiveFromDesc(Long personId);
}