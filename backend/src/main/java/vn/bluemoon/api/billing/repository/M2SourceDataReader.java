package vn.bluemoon.api.billing.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class M2SourceDataReader {

    private final JdbcTemplate jdbc;

    public M2SourceDataReader(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record ActiveHousehold(Long householdId, Long apartmentId, String apartmentCode, String householdCode, BigDecimal areaM2) {}
    public record MeterReadingRow(Long id, BigDecimal previousValue, BigDecimal currentValue) {}

    public List<ActiveHousehold> findActiveHouseholds() {
        return jdbc.query("""
            SELECT h.id AS household_id, a.id AS apartment_id, a.code AS apartment_code, h.household_code, a.area_m2
            FROM households h
            JOIN apartments a ON h.apartment_id = a.id
            WHERE h.status = 'ACTIVE' AND a.status = 'ACTIVE'
            ORDER BY a.code, h.id
        """, (rs, rowNum) -> new ActiveHousehold(
                rs.getLong("household_id"),
                rs.getLong("apartment_id"),
                rs.getString("apartment_code"),
                rs.getString("household_code"),
                rs.getBigDecimal("area_m2")
        ));
    }

    /**
     * BR-01: Phí vệ sinh năm:
     * - Người chuyển đi (active_to != null trong khoảng kỳ thu) được lập ngay.
     * - Người đang ở hoặc mới đến được xét tại đợt chạy từ ngày 28 trở đi (hoặc nếu ngày chốt >= ngày 28 của tháng chuyển đến).
     */
    public List<Long> findEligibleSanitationPersonIds(Long householdId, LocalDate periodStart, LocalDate periodEnd, LocalDate runDate) {
        return jdbc.query("""
            SELECT DISTINCT hr.person_id
            FROM household_residents hr
            JOIN persons p ON p.id = hr.person_id
            WHERE hr.household_id = ?
              AND p.status = 'ACTIVE'
              AND hr.active_from <= ?
              AND (hr.active_to IS NULL OR hr.active_to >= ?)
              AND (
                  hr.active_to IS NOT NULL
                  OR hr.active_from < ?
                  OR EXTRACT(DAY FROM CAST(? AS DATE)) >= 28
              )
        """, (rs, rowNum) -> rs.getLong("person_id"),
                householdId, periodEnd, periodStart, periodStart, runDate);
    }

    public Map<String, Long> countActiveVehiclesByType(Long householdId) {
        Map<String, Long> result = new java.util.HashMap<>();
        jdbc.query("""
            SELECT UPPER(vehicle_type) AS vtype, COUNT(*) AS cnt
            FROM vehicles
            WHERE household_id = ? AND status = 'ACTIVE'
            GROUP BY UPPER(vehicle_type)
        """, rs -> {
            result.put(rs.getString("vtype"), rs.getLong("cnt"));
        }, householdId);
        return result;
    }

    public Optional<MeterReadingRow> findMeterReading(Long apartmentId, Long feeTypeId, Long periodId) {
        List<MeterReadingRow> rows = jdbc.query("""
            SELECT id, previous_value, current_value
            FROM meter_readings
            WHERE apartment_id = ? AND fee_type_id = ? AND period_id = ?
        """, (rs, rowNum) -> new MeterReadingRow(
                rs.getLong("id"),
                rs.getBigDecimal("previous_value"),
                rs.getBigDecimal("current_value")
        ), apartmentId, feeTypeId, periodId);
        return rows.stream().findFirst();
    }
}