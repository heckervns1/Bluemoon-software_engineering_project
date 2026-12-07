package vn.bluemoon.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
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
    }

    private RequestPostProcessor authUser() {
        AppUser principal = appUserRepository.findByUsername(testerUsername).orElseThrow();
        return user(principal);
    }

    private long extractId(MvcResult result) throws Exception {
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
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
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("INVALID_REQUEST")));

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
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("INVALID_REQUEST")));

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
    @DisplayName("API-04: Phương tiện (chuẩn hóa biển số, duy nhất chỉ trong xe ACTIVE, xóa mềm cho phép đăng ký lại)")
    void api04_vehicleNormalizationAndActiveUniqueness() throws Exception {
        long aptId = createApartmentAndReturnId("D-401", new BigDecimal("90.00"));
        long hhId = createHouseholdAndReturnId(aptId, "HH-D401", LocalDate.of(2026, 1, 1));

        String vehicle1Body = """
				{
				  "householdId": %d,
				  "vehicleType": "MOTORBIKE",
				  "plateNumber": "29a-123.45",
				  "status": "ACTIVE"
				}
				""".formatted(hhId);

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

        String vehicle2DuplicateBody = """
				{
				  "householdId": %d,
				  "vehicleType": "MOTORBIKE",
				  "plateNumber": "29A 123-45",
				  "status": "ACTIVE"
				}
				""".formatted(hhId);

        mockMvc.perform(post("/api/v1/vehicles")
                        .with(authUser())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehicle2DuplicateBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("INVALID_REQUEST")));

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
    @DisplayName("API-05: Chỉ số điện/nước (tính usage, chặn current < previous, chặn trùng căn/loại/kỳ)")
    void api05_meterReadingUsageAndValidation() throws Exception {
        long aptId = createApartmentAndReturnId("E-501", new BigDecimal("85.00"));
        long feeTypeId = insertFeeTypeAndReturnId("ELECTRICITY_TEST", "Dien sinh hoat test", "PER_USAGE");
        long periodId = insertBillingPeriodAndReturnId("Ky 12/2026", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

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
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("INVALID_REQUEST")));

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

    private long insertBillingPeriodAndReturnId(String name, LocalDate startsOn, LocalDate endsOn) {
        jdbcTemplate.update(
                "INSERT INTO billing_periods (name, starts_on, ends_on, status, created_by) VALUES (?, ?, ?, 'OPEN', ?)",
                name, java.sql.Date.valueOf(startsOn), java.sql.Date.valueOf(endsOn), staffUserId
        );
        Long id = jdbcTemplate.queryForObject(
                "SELECT id FROM billing_periods WHERE name = ?",
                Long.class,
                name
        );
        return id != null ? id : 0L;
    }
}