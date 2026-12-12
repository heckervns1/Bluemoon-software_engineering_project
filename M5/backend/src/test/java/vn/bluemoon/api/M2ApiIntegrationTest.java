package vn.bluemoon.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.jayway.jsonpath.JsonPath;

import vn.bluemoon.api.auth.AppUser;
import vn.bluemoon.api.auth.AppUserRepository;

@SpringBootTest
@Transactional
class M2ApiIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mockMvc;
    private String testerUsername;
    private String accountantUsername;
    private Long staffUserId;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        this.testerUsername = "m2_tester_" + System.nanoTime();
        jdbcTemplate.update(
                "INSERT INTO app_users (username, password_hash, role, enabled) VALUES (?, ?, 'ADMIN', TRUE)",
                testerUsername,
                passwordEncoder.encode("TestPass123!")
        );
        this.staffUserId = jdbcTemplate.queryForObject(
                "SELECT id FROM app_users WHERE username = ?",
                Long.class,
                testerUsername
        );

        this.accountantUsername = "m2_accountant_" + System.nanoTime();
        jdbcTemplate.update(
                "INSERT INTO app_users (username, password_hash, role, enabled) VALUES (?, ?, 'ACCOUNTANT', TRUE)",
                accountantUsername,
                passwordEncoder.encode("TestPass123!")
        );
    }

    private RequestPostProcessor authUser() {
        AppUser principal = appUserRepository.findByUsername(testerUsername).orElseThrow();
        return user(principal);
    }

    private RequestPostProcessor accountantUser() {
        AppUser principal = appUserRepository.findByUsername(accountantUsername).orElseThrow();
        return user(principal);
    }

    private long extractId(MvcResult result) throws Exception {
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    @Test
    @DisplayName("SEC-01: Không đăng nhập -> trả 401 Unauthorized")
    void sec01_unauthenticatedRequestReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/apartments"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("SEC-02: Role ACCOUNTANT bị chặn sửa/xóa mềm/ghi căn hộ, cư dân, hộ, xe (403) nhưng được ghi chỉ số điện/nước theo FR-06")
    void sec02_accountantForbiddenOnAdminMutations() throws Exception {
        long aptId = createApartmentAndReturnId("SEC-101", new BigDecimal("70.00"));
        long personId = createPersonAndReturnId("Tran Van Accountant Target");
        long hhId = createHouseholdAndReturnId(aptId, "HH-SEC101", LocalDate.of(2026, 1, 1));
        long feeTypeId = insertFeeTypeAndReturnId("ELEC_SEC", "Dien SEC", "PER_USAGE");
        long periodId = insertBillingPeriodAndReturnId("Ky SEC 12/2026", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), "OPEN");

        String aptUpdateBody = """
                {
                  "code": "SEC-101",
                  "building": "Tower A",
                  "floor": 1,
                  "areaM2": 72.00,
                  "status": "ACTIVE"
                }
                """;
        mockMvc.perform(put("/api/v1/apartments/{id}", aptId)
                        .with(accountantUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(aptUpdateBody))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/v1/apartments/{id}/deactivate", aptId)
                        .with(accountantUser())
                        .with(csrf()))
                .andExpect(status().isForbidden());

        String personUpdateBody = """
                {
                  "displayName": "Ten Moi",
                  "status": "ACTIVE"
                }
                """;
        mockMvc.perform(put("/api/v1/persons/{id}", personId)
                        .with(accountantUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(personUpdateBody))
                .andExpect(status().isForbidden());

        String householdBody = """
                {
                  "apartmentId": %d,
                  "householdCode": "HH-SEC102",
                  "activeFrom": "2026-02-01",
                  "status": "INACTIVE"
                }
                """.formatted(aptId);
        mockMvc.perform(post("/api/v1/households")
                        .with(accountantUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(householdBody))
                .andExpect(status().isForbidden());

        String vehicleBody = """
                {
                  "householdId": %d,
                  "vehicleType": "CAR",
                  "plateNumber": "30A99999",
                  "status": "ACTIVE"
                }
                """.formatted(hhId);
        mockMvc.perform(post("/api/v1/vehicles")
                        .with(accountantUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehicleBody))
                .andExpect(status().isForbidden());

        String meterBody = """
                {
                  "apartmentId": %d,
                  "feeTypeId": %d,
                  "periodId": %d,
                  "previousValue": 10.000,
                  "currentValue": 20.000,
                  "readAt": "2026-12-07"
                }
                """.formatted(aptId, feeTypeId, periodId);
        MvcResult meterRes = mockMvc.perform(post("/api/v1/meter-readings")
                        .with(accountantUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(meterBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usage", is(10.0)))
                .andReturn();

        long meterId = extractId(meterRes);
        String meterUpdateBody = """
                {
                  "apartmentId": %d,
                  "feeTypeId": %d,
                  "periodId": %d,
                  "previousValue": 10.000,
                  "currentValue": 25.000,
                  "readAt": "2026-12-08"
                }
                """.formatted(aptId, feeTypeId, periodId);
        mockMvc.perform(put("/api/v1/meter-readings/{id}", meterId)
                        .with(accountantUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(meterUpdateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usage", is(15.0)));
    }

    @Test
    @DisplayName("SEC-03: Thiếu CSRF token ở request ghi -> trả 403 Forbidden")
    void sec03_missingCsrfReturns403() throws Exception {
        String createBody = """
                {
                  "code": "CSRF-101",
                  "building": "Tower A",
                  "floor": 1,
                  "areaM2": 60.00,
                  "status": "ACTIVE"
                }
                """;

        mockMvc.perform(post("/api/v1/apartments")
                        .with(authUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("API-01: Quản lý căn hộ (tạo, đọc, cập nhật, chặn diện tích <= 0 hoặc null, xóa mềm)")
    void api01_apartmentCrudAndConstraints() throws Exception {
        String createBody = """
                {
                  "code": "a-101",
                  "building": "Tower A",
                  "floor": 1,
                  "areaM2": 72.50,
                  "status": "ACTIVE"
                }
                """;

        MvcResult createRes = mockMvc.perform(post("/api/v1/apartments")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.code", is("A-101")))
                .andExpect(jsonPath("$.areaM2", is(72.5)))
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andReturn();

        long aptId = extractId(createRes);

        mockMvc.perform(get("/api/v1/apartments").with(authUser()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("A-101")));

        mockMvc.perform(get("/api/v1/apartments/{id}", aptId).with(authUser()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) aptId)));

        String invalidAreaBody = """
                {
                  "code": "A-102",
                  "building": "Tower A",
                  "floor": 1,
                  "areaM2": 0,
                  "status": "ACTIVE"
                }
                """;
        mockMvc.perform(post("/api/v1/apartments")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidAreaBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("VALIDATION_FAILED")));

        String nullAreaBody = """
                {
                  "code": "A-103",
                  "building": "Tower A",
                  "floor": 1,
                  "status": "ACTIVE"
                }
                """;
        mockMvc.perform(post("/api/v1/apartments")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nullAreaBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("VALIDATION_FAILED")));

        String updateBody = """
                {
                  "code": "A-101",
                  "building": "Tower A",
                  "floor": 1,
                  "areaM2": 75.00,
                  "status": "ACTIVE"
                }
                """;
        mockMvc.perform(put("/api/v1/apartments/{id}", aptId)
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.areaM2", is(75.0)));

        mockMvc.perform(patch("/api/v1/apartments/{id}/deactivate", aptId)
                        .with(authUser())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("INACTIVE")));
    }

    @Test
    @DisplayName("API-02: Hồ sơ người & Chủ sở hữu (chỉ 1 chủ sở hữu hiện hành / căn hộ tại 1 thời điểm)")
    void api02_personAndSingleCurrentOwnerRule() throws Exception {
        long aptId = createApartmentAndReturnId("B-201", new BigDecimal("80.00"));
        long person1 = createPersonAndReturnId("Nguyen Van A");
        long person2 = createPersonAndReturnId("Tran Thi B");

        String owner1Body = """
                {
                  "apartmentId": %d,
                  "personId": %d,
                  "activeFrom": "2026-01-01"
                }
                """.formatted(aptId, person1);

        mockMvc.perform(post("/api/v1/apartment-owners")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(owner1Body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.personId", is((int) person1)));

        String owner2ConflictBody = """
                {
                  "apartmentId": %d,
                  "personId": %d,
                  "activeFrom": "2026-03-01"
                }
                """.formatted(aptId, person2);

        mockMvc.perform(post("/api/v1/apartment-owners")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(owner2ConflictBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code", is("RESOURCE_CONFLICT")));

        mockMvc.perform(patch("/api/v1/apartment-owners/{apartmentId}/{personId}/end", aptId, person1)
                        .with(authUser())
                        .with(csrf())
                        .param("activeFrom", "2026-01-01")
                        .param("activeTo", "2026-02-28"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeTo", is("2026-02-28")));

        mockMvc.perform(post("/api/v1/apartment-owners")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(owner2ConflictBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.personId", is((int) person2)));
    }

    @Test
    @DisplayName("API-03: Hộ cư trú & Thành viên hộ (chỉ 1 hộ ACTIVE / căn hộ tại 1 thời điểm, cho phép nhiều INACTIVE)")
    void api03_householdSingleActiveAndResidents() throws Exception {
        long aptId = createApartmentAndReturnId("C-301", new BigDecimal("65.00"));
        long residentId = createPersonAndReturnId("Le Van C");

        String hh1Body = """
                {
                  "apartmentId": %d,
                  "householdCode": "HH-C301-1",
                  "activeFrom": "2026-01-01",
                  "status": "ACTIVE"
                }
                """.formatted(aptId);

        MvcResult hh1Res = mockMvc.perform(post("/api/v1/households")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(hh1Body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andReturn();

        long hh1Id = extractId(hh1Res);

        String hh2ActiveBody = """
                {
                  "apartmentId": %d,
                  "householdCode": "HH-C301-2",
                  "activeFrom": "2026-04-01",
                  "status": "ACTIVE"
                }
                """.formatted(aptId);

        mockMvc.perform(post("/api/v1/households")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(hh2ActiveBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code", is("RESOURCE_CONFLICT")));

        String hhInactiveBody = """
                {
                  "apartmentId": %d,
                  "householdCode": "HH-C301-OLD",
                  "activeFrom": "2025-01-01",
                  "activeTo": "2025-12-31",
                  "status": "INACTIVE"
                }
                """.formatted(aptId);

        mockMvc.perform(post("/api/v1/households")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(hhInactiveBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("INACTIVE")));

        String addResidentBody = """
                {
                  "householdId": %d,
                  "personId": %d,
                  "relationship": "HEAD",
                  "activeFrom": "2026-01-01"
                }
                """.formatted(hh1Id, residentId);

        mockMvc.perform(post("/api/v1/household-residents")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addResidentBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.relationship", is("HEAD")));

        mockMvc.perform(patch("/api/v1/household-residents/{householdId}/{personId}", hh1Id, residentId)
                        .with(authUser())
                        .with(csrf())
                        .param("activeFrom", "2026-01-01")
                        .param("activeTo", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeTo", is("2026-12-31")));
    }

    @Test
    @DisplayName("API-04: Phương tiện (chuẩn hóa biển số, giới hạn MOTORBIKE/CAR, lọc theo householdId + plate, duy nhất ACTIVE)")
    void api04_vehicleNormalizationFilterAndActiveUniqueness() throws Exception {
        long apt1 = createApartmentAndReturnId("D-401", new BigDecimal("90.00"));
        long apt2 = createApartmentAndReturnId("D-402", new BigDecimal("90.00"));
        long hh1 = createHouseholdAndReturnId(apt1, "HH-D401", LocalDate.of(2026, 1, 1));
        long hh2 = createHouseholdAndReturnId(apt2, "HH-D402", LocalDate.of(2026, 1, 1));

        String invalidTypeBody = """
                {
                  "householdId": %d,
                  "vehicleType": "BICYCLE",
                  "plateNumber": "29A-000.01",
                  "status": "ACTIVE"
                }
                """.formatted(hh1);
        mockMvc.perform(post("/api/v1/vehicles")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidTypeBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("INVALID_REQUEST")));

        String vehicle1Body = """
                {
                  "householdId": %d,
                  "vehicleType": "MOTORBIKE",
                  "plateNumber": "29a-123.45",
                  "status": "ACTIVE"
                }
                """.formatted(hh1);

        MvcResult v1Res = mockMvc.perform(post("/api/v1/vehicles")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehicle1Body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.plateNumber", is("29A12345")))
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andReturn();

        long v1Id = extractId(v1Res);

        String vehicle2OtherHouseholdBody = """
                {
                  "householdId": %d,
                  "vehicleType": "CAR",
                  "plateNumber": "30A-777.88",
                  "status": "ACTIVE"
                }
                """.formatted(hh2);
        mockMvc.perform(post("/api/v1/vehicles")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehicle2OtherHouseholdBody))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/vehicles")
                        .with(authUser())
                        .param("householdId", String.valueOf(hh1))
                        .param("plate", "30A77788"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/v1/vehicles")
                        .with(authUser())
                        .param("householdId", String.valueOf(hh1))
                        .param("plate", "12345"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].plateNumber", is("29A12345")));

        String vehicle2DuplicateBody = """
                {
                  "householdId": %d,
                  "vehicleType": "MOTORBIKE",
                  "plateNumber": "29A 123-45",
                  "status": "ACTIVE"
                }
                """.formatted(hh1);

        mockMvc.perform(post("/api/v1/vehicles")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehicle2DuplicateBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code", is("RESOURCE_CONFLICT")));

        mockMvc.perform(patch("/api/v1/vehicles/{id}/deactivate", v1Id)
                        .with(authUser())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("INACTIVE")));

        mockMvc.perform(post("/api/v1/vehicles")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehicle2DuplicateBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.plateNumber", is("29A12345")));
    }

    @Test
    @DisplayName("API-05: Chỉ số điện/nước (PER_USAGE, chặn kỳ CLOSED, chặn sửa khi đã sinh charge, chặn trùng & current < previous)")
    void api05_meterReadingRulesAndValidation() throws Exception {
        long aptId = createApartmentAndReturnId("E-501", new BigDecimal("85.00"));
        long hhId = createHouseholdAndReturnId(aptId, "HH-E501", LocalDate.of(2026, 1, 1));
        long feeTypeId = insertFeeTypeAndReturnId("ELECTRICITY_TEST", "Dien sinh hoat test", "PER_USAGE");
        long nonUsageFeeTypeId = insertFeeTypeAndReturnId("AREA_FEE_TEST", "Phi dien tich test", "PER_AREA");
        long periodId = insertBillingPeriodAndReturnId("Ky 12/2026", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), "OPEN");
        long closedPeriodId = insertBillingPeriodAndReturnId("Ky 11/2026", LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), "CLOSED");

        String nonPerUsageBody = """
                {
                  "apartmentId": %d,
                  "feeTypeId": %d,
                  "periodId": %d,
                  "previousValue": 10.000,
                  "currentValue": 20.000,
                  "readAt": "2026-12-07"
                }
                """.formatted(aptId, nonUsageFeeTypeId, periodId);
        mockMvc.perform(post("/api/v1/meter-readings")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nonPerUsageBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("INVALID_REQUEST")));

        String closedPeriodBody = """
                {
                  "apartmentId": %d,
                  "feeTypeId": %d,
                  "periodId": %d,
                  "previousValue": 10.000,
                  "currentValue": 20.000,
                  "readAt": "2026-11-25"
                }
                """.formatted(aptId, feeTypeId, closedPeriodId);
        mockMvc.perform(post("/api/v1/meter-readings")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(closedPeriodBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code", is("RESOURCE_CONFLICT")));

        String readingBody = """
                {
                  "apartmentId": %d,
                  "feeTypeId": %d,
                  "periodId": %d,
                  "previousValue": 100.000,
                  "currentValue": 150.500,
                  "readAt": "2026-12-07"
                }
                """.formatted(aptId, feeTypeId, periodId);

        MvcResult res = mockMvc.perform(post("/api/v1/meter-readings")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readingBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usage", is(50.5)))
                .andExpect(jsonPath("$.recordedBy", is(staffUserId.intValue())))
                .andReturn();

        long readingId = extractId(res);

        mockMvc.perform(post("/api/v1/meter-readings")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readingBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code", is("RESOURCE_CONFLICT")));

        String invalidReadingBody = """
                {
                  "apartmentId": %d,
                  "feeTypeId": %d,
                  "periodId": %d,
                  "previousValue": 150.000,
                  "currentValue": 120.000,
                  "readAt": "2026-12-07"
                }
                """.formatted(aptId, feeTypeId, periodId);

        mockMvc.perform(put("/api/v1/meter-readings/{id}", readingId)
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidReadingBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("INVALID_REQUEST")))
                .andExpect(jsonPath("$.detail", containsString("previous value")));

        jdbcTemplate.update(
                "INSERT INTO charges (household_id, fee_type_id, period_id, meter_reading_id, quantity, unit_rate_snapshot_vnd, amount_due_vnd, created_by) VALUES (?, ?, ?, ?, 50.500, 3000, 151500, ?)",
                hhId, feeTypeId, periodId, readingId, staffUserId
        );

        String updateAfterChargeBody = """
                {
                  "apartmentId": %d,
                  "feeTypeId": %d,
                  "periodId": %d,
                  "previousValue": 100.000,
                  "currentValue": 160.000,
                  "readAt": "2026-12-08"
                }
                """.formatted(aptId, feeTypeId, periodId);

        mockMvc.perform(put("/api/v1/meter-readings/{id}", readingId)
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateAfterChargeBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code", is("RESOURCE_CONFLICT")));
    }

    @Test
    @DisplayName("API-06: Trả 404 NOT_FOUND khi truy vấn hoặc cập nhật ID không tồn tại")
    void api06_notFoundResourcesReturn404() throws Exception {
        mockMvc.perform(get("/api/v1/apartments/{id}", 999999L).with(authUser()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("NOT_FOUND")));

        mockMvc.perform(get("/api/v1/persons/{id}", 999999L).with(authUser()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("NOT_FOUND")));

        mockMvc.perform(get("/api/v1/households/{id}", 999999L).with(authUser()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("NOT_FOUND")));

        mockMvc.perform(get("/api/v1/vehicles/{id}", 999999L).with(authUser()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("NOT_FOUND")));

        mockMvc.perform(get("/api/v1/meter-readings/{id}", 999999L).with(authUser()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("NOT_FOUND")));
    }

    @Test
    @DisplayName("API-07: Các case biên về ngày tháng, giá trị 0 hợp lệ và chỉ số âm")
    void api07_boundaryCasesDatesAndMeterValues() throws Exception {
        long aptId = createApartmentAndReturnId("F-601", new BigDecimal("78.00"));
        long personId = createPersonAndReturnId("Pham Thi Boundary");
        long feeTypeId = insertFeeTypeAndReturnId("WATER_TEST", "Nuoc sinh hoat test", "PER_USAGE");
        long periodId = insertBillingPeriodAndReturnId("Ky 01/2027", LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31), "OPEN");

        String invalidDateRangeHh = """
                {
                  "apartmentId": %d,
                  "householdCode": "HH-F601",
                  "activeFrom": "2026-06-01",
                  "activeTo": "2026-05-01",
                  "status": "INACTIVE"
                }
                """.formatted(aptId);
        mockMvc.perform(post("/api/v1/households")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidDateRangeHh))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("INVALID_REQUEST")));

        String invalidDateRangeOwner = """
                {
                  "apartmentId": %d,
                  "personId": %d,
                  "activeFrom": "2026-06-01",
                  "activeTo": "2026-05-01"
                }
                """.formatted(aptId, personId);
        mockMvc.perform(post("/api/v1/apartment-owners")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidDateRangeOwner))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("INVALID_REQUEST")));

        String zeroReadingBody = """
                {
                  "apartmentId": %d,
                  "feeTypeId": %d,
                  "periodId": %d,
                  "previousValue": 0.000,
                  "currentValue": 0.000,
                  "readAt": "2027-01-05"
                }
                """.formatted(aptId, feeTypeId, periodId);
        mockMvc.perform(post("/api/v1/meter-readings")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(zeroReadingBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usage", is(0.0)));

        long period2Id = insertBillingPeriodAndReturnId("Ky 02/2027", LocalDate.of(2027, 2, 1), LocalDate.of(2027, 2, 28), "OPEN");
        String negativeReadingBody = """
                {
                  "apartmentId": %d,
                  "feeTypeId": %d,
                  "periodId": %d,
                  "previousValue": -1.000,
                  "currentValue": 5.000,
                  "readAt": "2027-02-05"
                }
                """.formatted(aptId, feeTypeId, period2Id);
        mockMvc.perform(post("/api/v1/meter-readings")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(negativeReadingBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("VALIDATION_FAILED")));
    }

    private long createApartmentAndReturnId(String code, BigDecimal areaM2) throws Exception {
        String body = """
                {
                  "code": "%s",
                  "building": "Tower A",
                  "floor": 1,
                  "areaM2": %s,
                  "status": "ACTIVE"
                }
                """.formatted(code, areaM2);
        MvcResult res = mockMvc.perform(post("/api/v1/apartments")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return extractId(res);
    }

    private long createPersonAndReturnId(String displayName) throws Exception {
        String body = """
                {
                  "displayName": "%s",
                  "status": "ACTIVE"
                }
                """.formatted(displayName);
        MvcResult res = mockMvc.perform(post("/api/v1/persons")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return extractId(res);
    }

    private long createHouseholdAndReturnId(long apartmentId, String code, LocalDate activeFrom) throws Exception {
        String body = """
                {
                  "apartmentId": %d,
                  "householdCode": "%s",
                  "activeFrom": "%s",
                  "status": "ACTIVE"
                }
                """.formatted(apartmentId, code, activeFrom);
        MvcResult res = mockMvc.perform(post("/api/v1/households")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return extractId(res);
    }

    private long insertFeeTypeAndReturnId(String code, String name, String basis) {
        jdbcTemplate.update(
                "INSERT INTO fee_types (code, name, calculation_basis, mandatory) VALUES (?, ?, ?, TRUE)",
                code, name, basis
        );
        Long id = jdbcTemplate.queryForObject(
                "SELECT id FROM fee_types WHERE code = ?",
                Long.class,
                code
        );
        return id != null ? id : 0L;
    }

    private long insertBillingPeriodAndReturnId(String name, LocalDate startsOn, LocalDate endsOn, String status) {
        jdbcTemplate.update(
                "INSERT INTO billing_periods (name, fee_type_id, starts_on, ends_on, status, created_by) VALUES (?, (SELECT id FROM fee_types WHERE code = 'ELECTRICITY'), ?, ?, ?, ?)",
                name, java.sql.Date.valueOf(startsOn), java.sql.Date.valueOf(endsOn), status, staffUserId
        );
        Long id = jdbcTemplate.queryForObject(
                "SELECT id FROM billing_periods WHERE name = ?",
                Long.class,
                name
        );
        return id != null ? id : 0L;
    }
}