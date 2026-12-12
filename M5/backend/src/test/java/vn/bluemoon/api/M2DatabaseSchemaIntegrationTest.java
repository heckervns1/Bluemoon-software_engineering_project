package vn.bluemoon.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class M2DatabaseSchemaIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Long testUserId;

    @BeforeEach
    void setUp() {
        String username = "db_tester_" + System.nanoTime();
        jdbcTemplate.update(
                "INSERT INTO app_users (username, password_hash, role, enabled) VALUES (?, ?, 'ADMIN', TRUE)",
                username,
                passwordEncoder.encode("DbTestPass123!")
        );
        this.testUserId = jdbcTemplate.queryForObject(
                "SELECT id FROM app_users WHERE username = ?",
                Long.class,
                username
        );
    }

    @Test
    @DisplayName("DB-01: Đủ 14 bảng cốt lõi và 6 index chuẩn đã được tạo sau Flyway migration")
    void db01_all14TablesAndIndexesExist() {
        List<String> tables = List.of(
                "APARTMENTS", "PERSONS", "APARTMENT_OWNERS", "HOUSEHOLDS",
                "HOUSEHOLD_RESIDENTS", "VEHICLES", "FEE_TYPES", "FEE_RATES",
                "BILLING_PERIODS", "METER_READINGS", "CHARGES", "CHARGE_RESIDENTS",
                "PAYMENTS", "PAYMENT_ALLOCATIONS"
        );

        for (String table : tables) {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE UPPER(TABLE_SCHEMA) = 'PUBLIC' AND UPPER(TABLE_NAME) = ?",
                    Integer.class,
                    table
            );
            assertEquals(1, count, "Thiếu bảng trong schema PUBLIC: " + table);
        }

        List<String> indexes = List.of(
                "IDX_HOUSEHOLDS_APARTMENT_STATUS_DATES",
                "IDX_HOUSEHOLD_RESIDENTS_PERSON_DATES_HOUSEHOLD",
                "IDX_APARTMENT_OWNERS_PERSON_APARTMENT",
                "IDX_CHARGES_PERIOD_HOUSEHOLD_FEE_TYPE",
                "IDX_PAYMENT_ALLOCATIONS_CHARGE_PAYMENT",
                "IDX_METER_READINGS_APARTMENT_FEE_TYPE_PERIOD"
        );

        for (String indexName : indexes) {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM INFORMATION_SCHEMA.INDEXES WHERE UPPER(TABLE_SCHEMA) = 'PUBLIC' AND UPPER(INDEX_NAME) = ?",
                    Integer.class,
                    indexName
            );
            assertTrue(count != null && count >= 1, "Thiếu index: " + indexName);
        }
    }

    @Test
    @DisplayName("DB-02: Kiểm tra CHECK & UNIQUE constraints trên apartments, persons, households, vehicles")
    void db02_checkAndUniqueConstraintsOnCoreTables() {
        // area_m2 <= 0 bị chặn bởi chk_apartments_area_m2
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "INSERT INTO apartments (code, building, floor, area_m2, status) VALUES ('A-ERR', 'T1', 1, 0.00, 'ACTIVE')"
        ));

        // status không hợp lệ bị chặn bởi chk_apartments_status
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "INSERT INTO apartments (code, building, floor, area_m2, status) VALUES ('A-ERR2', 'T1', 1, 50.00, 'DELETED')"
        ));

        // Tạo căn hộ hợp lệ và kiểm tra uk_apartments_code
        jdbcTemplate.update(
                "INSERT INTO apartments (code, building, floor, area_m2, status) VALUES ('A-101', 'T1', 1, 70.00, 'ACTIVE')"
        );
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "INSERT INTO apartments (code, building, floor, area_m2, status) VALUES ('A-101', 'T1', 1, 75.00, 'ACTIVE')"
        ));

        Long aptId = jdbcTemplate.queryForObject(
                "SELECT id FROM apartments WHERE code = 'A-101'",
                Long.class
        );

        // active_to < active_from bị chặn bởi chk_households_dates
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "INSERT INTO households (apartment_id, household_code, active_from, active_to, status) VALUES (?, 'HH-ERR', '2026-05-01', '2026-04-01', 'ACTIVE')",
                aptId
        ));
    }

    @Test
    @DisplayName("DB-03: Kiểm tra CHECK & UNIQUE constraints trên meter_readings, charges, charge_residents, payments")
    void db03_checkAndUniqueConstraintsOnBillingTables() {
        Long aptId = insertApartmentAndGetId("B-202", "80.00");
        Long personId = insertPersonAndGetId("Pham Van D", "ACTIVE");
        Long hhId = insertHouseholdAndGetId(aptId, "HH-B202", LocalDate.of(2026, 1, 1), "ACTIVE");
        Long feeTypeId = insertFeeTypeAndGetId("WATER_STD", "Nuoc sinh hoat", "PER_USAGE", true);
        Long periodId = insertBillingPeriodAndGetId("Ky 01/2026", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31), "OPEN");

        // current_value < previous_value bị chặn bởi chk_meter_readings_curr
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "INSERT INTO meter_readings (apartment_id, fee_type_id, period_id, previous_value, current_value, read_at, recorded_by) VALUES (?, ?, ?, 50.000, 40.000, ?, ?)",
                aptId, feeTypeId, periodId, Date.valueOf(LocalDate.of(2026, 1, 20)), testUserId
        ));

        // Ghi meter_reading hợp lệ và chặn trùng (apartment_id, fee_type_id, period_id)
        jdbcTemplate.update(
                "INSERT INTO meter_readings (apartment_id, fee_type_id, period_id, previous_value, current_value, read_at, recorded_by) VALUES (?, ?, ?, 40.000, 55.500, ?, ?)",
                aptId, feeTypeId, periodId, Date.valueOf(LocalDate.of(2026, 1, 20)), testUserId
        );
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "INSERT INTO meter_readings (apartment_id, fee_type_id, period_id, previous_value, current_value, read_at, recorded_by) VALUES (?, ?, ?, 55.500, 60.000, ?, ?)",
                aptId, feeTypeId, periodId, Date.valueOf(LocalDate.of(2026, 1, 25)), testUserId
        ));

        Long readingId = jdbcTemplate.queryForObject(
                "SELECT id FROM meter_readings WHERE apartment_id = ? AND fee_type_id = ? AND period_id = ?",
                Long.class,
                aptId, feeTypeId, periodId
        );

        // Tạo charge hợp lệ và kiểm tra uk_charges_household_fee_period
        jdbcTemplate.update(
                "INSERT INTO charges (household_id, fee_type_id, period_id, meter_reading_id, quantity, unit_rate_snapshot_vnd, amount_due_vnd, created_at, created_by) VALUES (?, ?, ?, ?, 15.500, 10000, 155000, ?, ?)",
                hhId, feeTypeId, periodId, readingId, Date.valueOf(LocalDate.of(2026, 1, 21)), testUserId
        );
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "INSERT INTO charges (household_id, fee_type_id, period_id, meter_reading_id, quantity, unit_rate_snapshot_vnd, amount_due_vnd, created_at, created_by) VALUES (?, ?, ?, ?, 10.000, 10000, 100000, ?, ?)",
                hhId, feeTypeId, periodId, readingId, Date.valueOf(LocalDate.of(2026, 1, 22)), testUserId
        ));

        Long chargeId = jdbcTemplate.queryForObject(
                "SELECT id FROM charges WHERE household_id = ? AND fee_type_id = ? AND period_id = ?",
                Long.class,
                hhId, feeTypeId, periodId
        );

        // billing_year < 2000 bị chặn bởi chk_charge_residents_year
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "INSERT INTO charge_residents (person_id, fee_type_id, billing_year, charge_id, amount_due_vnd) VALUES (?, ?, 1999, ?, 50000)",
                personId, feeTypeId, chargeId
        ));

        // method != 'STATIC_QR' bị chặn bởi chk_payments_method; received_amount_vnd <= 0 bị chặn bởi chk_payments_amount
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "INSERT INTO payments (household_id, received_amount_vnd, received_at, method, reference, recorded_by) VALUES (?, 155000, ?, 'CASH', 'REF-1', ?)",
                hhId, Timestamp.from(Instant.now()), testUserId
        ));
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "INSERT INTO payments (household_id, received_amount_vnd, received_at, method, reference, recorded_by) VALUES (?, 0, ?, 'STATIC_QR', 'REF-2', ?)",
                hhId, Timestamp.from(Instant.now()), testUserId
        ));
    }

    @Test
    @DisplayName("DB-04: Khóa ngoại ON DELETE RESTRICT chặn xóa cứng bản ghi đang được tham chiếu")
    void db04_foreignKeyRestrictPreventsHardDelete() {
        Long aptId = insertApartmentAndGetId("C-303", "65.00");
        Long hhId = insertHouseholdAndGetId(aptId, "HH-C303", LocalDate.of(2026, 2, 1), "ACTIVE");

        // Căn hộ đang có hộ cư trú tham chiếu -> không thể DELETE trực tiếp
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "DELETE FROM apartments WHERE id = ?",
                aptId
        ));

        // Hộ cư trú đang có payment tham chiếu -> không thể DELETE trực tiếp
        jdbcTemplate.update(
                "INSERT INTO payments (household_id, received_amount_vnd, received_at, method, reference, recorded_by) VALUES (?, 200000, ?, 'STATIC_QR', 'REF-RESTRICT', ?)",
                hhId, Timestamp.from(Instant.now()), testUserId
        );
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "DELETE FROM households WHERE id = ?",
                hhId
        ));
    }

    private Long insertApartmentAndGetId(String code, String areaM2) {
        jdbcTemplate.update(
                "INSERT INTO apartments (code, building, floor, area_m2, status) VALUES (?, 'Tower B', 2, ?, 'ACTIVE')",
                code, new BigDecimal(areaM2)
        );
        return jdbcTemplate.queryForObject("SELECT id FROM apartments WHERE code = ?", Long.class, code);
    }

    private Long insertPersonAndGetId(String displayName, String status) {
        jdbcTemplate.update(
                "INSERT INTO persons (display_name, status) VALUES (?, ?)",
                displayName, status
        );
        return jdbcTemplate.queryForObject(
                "SELECT id FROM persons WHERE display_name = ? ORDER BY id DESC LIMIT 1",
                Long.class,
                displayName
        );
    }

    private Long insertHouseholdAndGetId(Long apartmentId, String code, LocalDate activeFrom, String status) {
        jdbcTemplate.update(
                "INSERT INTO households (apartment_id, household_code, active_from, status) VALUES (?, ?, ?, ?)",
                apartmentId, code, Date.valueOf(activeFrom), status
        );
        return jdbcTemplate.queryForObject(
                "SELECT id FROM households WHERE household_code = ?",
                Long.class,
                code
        );
    }

    private Long insertFeeTypeAndGetId(String code, String name, String basis, boolean mandatory) {
        jdbcTemplate.update(
                "INSERT INTO fee_types (code, name, calculation_basis, mandatory) VALUES (?, ?, ?, ?)",
                code, name, basis, mandatory
        );
        return jdbcTemplate.queryForObject(
                "SELECT id FROM fee_types WHERE code = ?",
                Long.class,
                code
        );
    }

    private Long insertBillingPeriodAndGetId(String name, LocalDate startsOn, LocalDate endsOn, String status) {
        jdbcTemplate.update(
                "INSERT INTO billing_periods (name, fee_type_id, starts_on, ends_on, status, created_by) VALUES (?, (SELECT id FROM fee_types WHERE code = 'WATER'), ?, ?, ?, ?)",
                name, Date.valueOf(startsOn), Date.valueOf(endsOn), status, testUserId
        );
        return jdbcTemplate.queryForObject(
                "SELECT id FROM billing_periods WHERE name = ?",
                Long.class,
                name
        );
    }
}