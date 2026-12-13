package vn.bluemoon.api.billing;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import vn.bluemoon.api.auth.AppRole;
import vn.bluemoon.api.auth.AppUser;
import vn.bluemoon.api.auth.AppUserRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class M3BillingAndPaymentTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private AppUserRepository users;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JdbcTemplate jdbc;

    private MockHttpSession accountantSession;
    private Long household1Id;
    private Long household2Id;
    private Long apartment1Id;
    private Long personAId;
    private Long personBId;
    private Long personNewComerId;

    @BeforeEach
    void setUp() throws Exception {
        jdbc.execute("DELETE FROM payment_allocations");
        jdbc.execute("DELETE FROM payments");
        jdbc.execute("DELETE FROM charge_residents");
        jdbc.execute("DELETE FROM charges");
        jdbc.execute("DELETE FROM meter_readings");
        jdbc.execute("DELETE FROM billing_periods");
        jdbc.execute("DELETE FROM vehicles");
        jdbc.execute("DELETE FROM household_residents");
        jdbc.execute("DELETE FROM apartment_owners");
        jdbc.execute("DELETE FROM persons");
        jdbc.execute("DELETE FROM households");
        jdbc.execute("DELETE FROM apartments");
        users.deleteAll();

        users.save(new AppUser("ketoan-m3", passwordEncoder.encode("safe-password-123"), AppRole.ADMIN));
        accountantSession = loginAs("ketoan-m3");

        // Căn hộ 1: 80.5 m2 (80.5 * 10.000 = 805.000đ dịch vụ; 80.5 * 7.000 = 563.500đ quản lý)
        jdbc.update("INSERT INTO apartments (code, building, floor, area_m2, status) VALUES ('A-101', 'A', 1, 80.50, 'ACTIVE')");
        apartment1Id = jdbc.queryForObject("SELECT id FROM apartments WHERE code = 'A-101'", Long.class);

        jdbc.update("INSERT INTO households (apartment_id, household_code, active_from, status) VALUES (?, 'HH-101', DATE '2026-01-01', 'ACTIVE')", apartment1Id);
        household1Id = jdbc.queryForObject("SELECT id FROM households WHERE household_code = 'HH-101'", Long.class);

        // Căn hộ 2: dùng để test chuyển hộ không thu trùng phí vệ sinh
        jdbc.update("INSERT INTO apartments (code, building, floor, area_m2, status) VALUES ('A-102', 'A', 1, 60.00, 'ACTIVE')");
        Long apt2Id = jdbc.queryForObject("SELECT id FROM apartments WHERE code = 'A-102'", Long.class);
        jdbc.update("INSERT INTO households (apartment_id, household_code, active_from, status) VALUES (?, 'HH-102', DATE '2026-01-01', 'ACTIVE')", apt2Id);
        household2Id = jdbc.queryForObject("SELECT id FROM households WHERE household_code = 'HH-102'", Long.class);

        // Nhân khẩu: Person A ở từ đầu năm; Person B chuyển đi 10/12; Person C mới đến 15/12
        jdbc.update("INSERT INTO persons (display_name, status) VALUES ('Cu dan A', 'ACTIVE')");
        personAId = jdbc.queryForObject("SELECT id FROM persons WHERE display_name = 'Cu dan A'", Long.class);

        jdbc.update("INSERT INTO persons (display_name, status) VALUES ('Cu dan B chuyen di', 'ACTIVE')");
        personBId = jdbc.queryForObject("SELECT id FROM persons WHERE display_name = 'Cu dan B chuyen di'", Long.class);

        jdbc.update("INSERT INTO persons (display_name, status) VALUES ('Cu dan C moi den', 'ACTIVE')");
        personNewComerId = jdbc.queryForObject("SELECT id FROM persons WHERE display_name = 'Cu dan C moi den'", Long.class);

        jdbc.update("INSERT INTO household_residents (household_id, person_id, relationship, active_from, active_to) VALUES (?, ?, 'CHU_HO', DATE '2026-01-01', NULL)", household1Id, personAId);
        jdbc.update("INSERT INTO household_residents (household_id, person_id, relationship, active_from, active_to) VALUES (?, ?, 'THANH_VIEN', DATE '2026-01-01', DATE '2026-12-10')", household1Id, personBId);
        jdbc.update("INSERT INTO household_residents (household_id, person_id, relationship, active_from, active_to) VALUES (?, ?, 'THANH_VIEN', DATE '2026-12-15', NULL)", household1Id, personNewComerId);
    }

    @Test
    void fee01_and_pay03_sanitationAnnualRuleDay28MoveOutAndNoDuplicatePerYear() throws Exception {
        // Tạo kỳ thu vệ sinh năm 2026
        String periodRes = mockMvc.perform(post("/api/v1/billing-periods")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("""
                                {"name":"Phi ve sinh 2026","feeTypeCode":"SANITATION","startsOn":"2026-12-01","endsOn":"2026-12-31"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long periodId = com.jayway.jsonpath.JsonPath.parse(periodRes).read("$.id", Long.class);

        // Chạy ngày 20/12 (trước ngày 28): Person A (đang ở) + Person B (chuyển đi bị tính ngay) = 2 người * 72.000 = 144.000đ. Người mới đến C chưa tính.
        mockMvc.perform(post("/api/v1/billing-periods/" + periodId + "/generate-charges")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("""
                                {"runDate":"2026-12-20"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.charges[0].quantity").value(2))
                .andExpect(jsonPath("$.charges[0].amountDueVnd").value(144000));

        // Đợt chạy ngày 28/12 (PAY-03): Person A chuyển sang hộ HH-102, nhưng đã thu 2026 nên KHÔNG bị thu trùng! Chỉ tính cho người mới đến C = 1 * 72.000 = 72.000đ.
        jdbc.update("INSERT INTO household_residents (household_id, person_id, relationship, active_from, active_to) VALUES (?, ?, 'THANH_VIEN', DATE '2026-12-22', NULL)", household2Id, personAId);

        String period2Res = mockMvc.perform(post("/api/v1/billing-periods")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("""
                                {"name":"Phi ve sinh dot ngay 28/12","feeTypeCode":"SANITATION","startsOn":"2026-12-01","endsOn":"2026-12-31"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long period2Id = com.jayway.jsonpath.JsonPath.parse(period2Res).read("$.id", Long.class);

        mockMvc.perform(post("/api/v1/billing-periods/" + period2Id + "/generate-charges")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("""
                                {"runDate":"2026-12-28"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.createdCount").value(1))
                .andExpect(jsonPath("$.charges[0].householdId").value(household1Id))
                .andExpect(jsonPath("$.charges[0].quantity").value(1))
                .andExpect(jsonPath("$.charges[0].amountDueVnd").value(72000));
    }

    @Test
    void fee02_areaFeesAndSnapshotImmutability() throws Exception {
        // Dịch vụ: 80.5 m2 * 10.000 = 805.000đ
        String periodRes = mockMvc.perform(post("/api/v1/billing-periods")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("""
                                {"name":"Phi dich vu T12/2026","feeTypeCode":"SERVICE","startsOn":"2026-12-01","endsOn":"2026-12-31"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long periodId = com.jayway.jsonpath.JsonPath.parse(periodRes).read("$.id", Long.class);

        mockMvc.perform(post("/api/v1/billing-periods/" + periodId + "/generate-charges")
                        .session(accountantSession).with(validCsrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.charges[0].amountDueVnd").value(805000))
                .andExpect(jsonPath("$.charges[0].unitRateSnapshotVnd").value(10000));

        // AC-04: Đổi đơn giá dịch vụ lên 15.000đ/m2 sau khi lập -> khoản cũ vẫn giữ nguyên 805.000đ
        mockMvc.perform(post("/api/v1/fee-rates")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("""
                                {"feeTypeCode":"SERVICE","unit":"VND/m2/tháng","amountVnd":15000,"effectiveFrom":"2026-12-15"}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/charges?periodId=" + periodId).session(accountantSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].amountDueVnd").value(805000))
                .andExpect(jsonPath("$[0].unitRateSnapshotVnd").value(10000));
    }

    @Test
    void fee03_vehicleFeesByType() throws Exception {
        // 2 xe máy (140.000đ) + 1 ô tô (1.200.000đ) = 1.340.000đ
        jdbc.update("INSERT INTO vehicles (household_id, vehicle_type, plate_number, status) VALUES (?, 'MOTORBIKE', '29A1-11111', 'ACTIVE')", household1Id);
        jdbc.update("INSERT INTO vehicles (household_id, vehicle_type, plate_number, status) VALUES (?, 'MOTORBIKE', '29A1-22222', 'ACTIVE')", household1Id);
        jdbc.update("INSERT INTO vehicles (household_id, vehicle_type, plate_number, status) VALUES (?, 'CAR', '30G-99999', 'ACTIVE')", household1Id);

        String periodRes = mockMvc.perform(post("/api/v1/billing-periods")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("""
                                {"name":"Phi gui xe T12/2026","feeTypeCode":"PARKING","startsOn":"2026-12-01","endsOn":"2026-12-31"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long periodId = com.jayway.jsonpath.JsonPath.parse(periodRes).read("$.id", Long.class);

        mockMvc.perform(post("/api/v1/billing-periods/" + periodId + "/generate-charges")
                        .session(accountantSession).with(validCsrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.charges[0].quantity").value(3))
                .andExpect(jsonPath("$.charges[0].amountDueVnd").value(1340000));
    }

    @Test
    void fee04_utilityUsageWithConfiguredRate() throws Exception {
        Long elecTypeId = jdbc.queryForObject("SELECT id FROM fee_types WHERE code = 'ELECTRICITY'", Long.class);
        Long recorderId = jdbc.queryForObject("SELECT id FROM app_users WHERE username = 'ketoan-m3'", Long.class);

        // Cấu hình đơn giá điện kỳ 12/2026: 3.000 VND/kWh
        mockMvc.perform(post("/api/v1/fee-rates")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("""
                                {"feeTypeCode":"ELECTRICITY","unit":"VND/kWh","amountVnd":3000,"effectiveFrom":"2026-12-01"}
                                """))
                .andExpect(status().isCreated());

        String periodRes = mockMvc.perform(post("/api/v1/billing-periods")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("""
                                {"name":"Tien dien T12/2026","feeTypeCode":"ELECTRICITY","startsOn":"2026-12-01","endsOn":"2026-12-31"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long periodId = com.jayway.jsonpath.JsonPath.parse(periodRes).read("$.id", Long.class);

        // Chỉ số cũ: 1000, chỉ số mới: 1150 -> 150 kWh * 3.000 = 450.000đ
        jdbc.update("""
                INSERT INTO meter_readings (apartment_id, fee_type_id, period_id, previous_value, current_value, read_at, recorded_by)
                VALUES (?, ?, ?, 1000, 1150, DATE '2026-12-25', ?)
                """, apartment1Id, elecTypeId, periodId, recorderId);

        mockMvc.perform(post("/api/v1/billing-periods/" + periodId + "/generate-charges")
                        .session(accountantSession).with(validCsrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.charges[0].quantity").value(150))
                .andExpect(jsonPath("$.charges[0].amountDueVnd").value(450000));
    }

    @Test
    void fee05_voluntaryContributionPerHousehold() throws Exception {
        String periodRes = mockMvc.perform(post("/api/v1/billing-periods")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("""
                                {"name":"Quy ung ho Tet 2027","feeTypeCode":"CONTRIBUTION","startsOn":"2026-12-01","endsOn":"2026-12-31"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long periodId = com.jayway.jsonpath.JsonPath.parse(periodRes).read("$.id", Long.class);

        mockMvc.perform(post("/api/v1/billing-periods/" + periodId + "/generate-charges")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("{\"voluntaryAmountsByHousehold\":{\"" + household1Id + "\":500000}}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.createdCount").value(1))
                .andExpect(jsonPath("$.charges[0].amountDueVnd").value(500000));
    }

    @Test
    void pay01_and_pay02_exactQrPaymentAcceptedWhilePartialOverpayAndWrongMethodRejected() throws Exception {
        // Tạo khoản phí quản lý cho HH-101: 80.5 * 7.000 = 563.500đ
        String periodRes = mockMvc.perform(post("/api/v1/billing-periods")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("""
                                {"name":"Phi quan ly T12/2026","feeTypeCode":"MANAGEMENT","startsOn":"2026-12-01","endsOn":"2026-12-31"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long periodId = com.jayway.jsonpath.JsonPath.parse(periodRes).read("$.id", Long.class);

        String genRes = mockMvc.perform(post("/api/v1/billing-periods/" + periodId + "/generate-charges")
                        .session(accountantSession).with(validCsrf()))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long chargeId = com.jayway.jsonpath.JsonPath.parse(genRes).read("$.charges[0].id", Long.class);

        // PAY-02a: Từ chối trả thiếu / một phần (500.000 != 563.500)
        mockMvc.perform(post("/api/v1/payments")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("{\"chargeId\":" + chargeId + ",\"receivedAmountVnd\":500000,\"method\":\"STATIC_QR\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("EXACT_AMOUNT_REQUIRED"));

        // PAY-02b: Từ chối trả thừa (600.000 != 563.500)
        mockMvc.perform(post("/api/v1/payments")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("{\"chargeId\":" + chargeId + ",\"receivedAmountVnd\":600000,\"method\":\"STATIC_QR\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("EXACT_AMOUNT_REQUIRED"));

        // PAY-02c: Từ chối phương thức khác QR duy nhất (CASH)
        mockMvc.perform(post("/api/v1/payments")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("{\"chargeId\":" + chargeId + ",\"receivedAmountVnd\":563500,\"method\":\"CASH\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PAYMENT_METHOD"));

        // PAY-01: Chấp nhận đúng chính xác số dư 563.500đ qua STATIC_QR
        mockMvc.perform(post("/api/v1/payments")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("{\"chargeId\":" + chargeId + ",\"receivedAmountVnd\":563500,\"method\":\"STATIC_QR\",\"reference\":\"FT263409981\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.receivedAmountVnd").value(563500))
                .andExpect(jsonPath("$.method").value("STATIC_QR"));

        // Kiểm tra thống kê kỳ thu sau thanh toán
        mockMvc.perform(get("/api/v1/billing-periods/" + periodId + "/summary").session(accountantSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCollectedVnd").value(563500))
                .andExpect(jsonPath("$.totalRemainingVnd").value(420000))
                .andExpect(jsonPath("$.paidHouseholdsCount").value(1));
    }

    @Test
    void m5_onlyAdminGeneratesChargesAndClosedPeriodRejectsGeneration() throws Exception {
        users.save(new AppUser("ketoan-thuong", passwordEncoder.encode("safe-password-123"), AppRole.ACCOUNTANT));
        MockHttpSession plainAccountant = loginAs("ketoan-thuong");

        String periodRes = mockMvc.perform(post("/api/v1/billing-periods")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("""
                                {"name":"Phi dich vu dong ky","feeTypeCode":"SERVICE","startsOn":"2026-12-01","endsOn":"2026-12-31"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long periodId = com.jayway.jsonpath.JsonPath.parse(periodRes).read("$.id", Long.class);

        // Kế toán không được lập khoản phải thu và không được đóng kỳ
        mockMvc.perform(post("/api/v1/billing-periods/" + periodId + "/generate-charges")
                        .session(plainAccountant).with(validCsrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/billing-periods/" + periodId + "/close")
                        .session(plainAccountant).with(validCsrf()))
                .andExpect(status().isForbidden());

        // ADMIN đóng kỳ; đóng lần hai bị từ chối; kỳ đã đóng không lập thêm khoản phải thu
        mockMvc.perform(post("/api/v1/billing-periods/" + periodId + "/close")
                        .session(accountantSession).with(validCsrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
        mockMvc.perform(post("/api/v1/billing-periods/" + periodId + "/close")
                        .session(accountantSession).with(validCsrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("PERIOD_ALREADY_CLOSED"));
        mockMvc.perform(post("/api/v1/billing-periods/" + periodId + "/generate-charges")
                        .session(accountantSession).with(validCsrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("PERIOD_CLOSED"));
    }

    private MockHttpSession loginAs(String username) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .with(validCsrf())
                        .param("username", username)
                        .param("password", "safe-password-123"))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private RequestPostProcessor validCsrf() throws Exception {
        Cookie issuedCookie = mockMvc.perform(get("/api/v1/auth/csrf"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getCookie("XSRF-TOKEN");
        String token = issuedCookie.getValue();
        return request -> {
            request.setCookies(new Cookie("XSRF-TOKEN", token));
            request.addHeader("X-XSRF-TOKEN", token);
            return request;
        };
    }

    @AfterEach 
    void tearDown() {
        jdbc.execute("DELETE FROM payment_allocations");
        jdbc.execute("DELETE FROM payments");
        jdbc.execute("DELETE FROM charge_residents");
        jdbc.execute("DELETE FROM charges");
        jdbc.execute("DELETE FROM meter_readings");
        jdbc.execute("DELETE FROM billing_periods");
        jdbc.execute("DELETE FROM vehicles");
        jdbc.execute("DELETE FROM household_residents");
        jdbc.execute("DELETE FROM apartment_owners");
        jdbc.execute("DELETE FROM persons");
        jdbc.execute("DELETE FROM households");
        jdbc.execute("DELETE FROM apartments");
        users.deleteAll();
        }
}