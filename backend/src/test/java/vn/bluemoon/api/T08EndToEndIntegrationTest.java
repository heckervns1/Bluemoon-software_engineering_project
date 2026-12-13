package vn.bluemoon.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;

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

import jakarta.servlet.http.Cookie;
import vn.bluemoon.api.auth.AppRole;
import vn.bluemoon.api.auth.AppUser;
import vn.bluemoon.api.auth.AppUserRepository;

@SpringBootTest
@AutoConfigureMockMvc
class T08EndToEndIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private AppUserRepository users;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JdbcTemplate jdbc;

    @BeforeEach
    void cleanBefore() {
        cleanAllTables();
        users.save(new AppUser("admin-t08", passwordEncoder.encode("admin-t08-safe-pass"), AppRole.ADMIN));
    }

    @AfterEach
    void cleanAfter() {
        cleanAllTables();
    }

    @Test
    void fullEndToEndDemoFlowAcrossM1M2M3M4M5() throws Exception {
        MockHttpSession adminSession = loginAs("admin-t08", "admin-t08-safe-pass");

        // 1. M1: ADMIN tạo tài khoản ACCOUNTANT
        mockMvc.perform(post("/api/v1/admin/users")
                        .session(adminSession).with(validCsrf())
                        .contentType("application/json")
                        .content("""
                                {"username":"ketoan-t08","password":"ketoan-t08-safe-pass"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("ACCOUNTANT"));

        // 2. M2 + M4: Tạo căn hộ (gồm trường extra active từ M4), nhân khẩu, chuyển chủ sở hữu và giữ lịch sử
        String aptRes = mockMvc.perform(post("/api/v1/apartments")
                        .session(adminSession).with(validCsrf())
                        .contentType("application/json")
                        .content("""
                                {"code":"A-101","building":"A","floor":1,"areaM2":80.0,"status":"ACTIVE","active":true}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long aptId = JsonPath.parse(aptRes).read("$.id", Long.class);

        String p1Res = mockMvc.perform(post("/api/v1/persons")
                        .session(adminSession).with(validCsrf())
                        .contentType("application/json")
                        .content("""
                                {"displayName":"Nguyen Van A","status":"ACTIVE"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long p1Id = JsonPath.parse(p1Res).read("$.id", Long.class);

        String p2Res = mockMvc.perform(post("/api/v1/persons")
                        .session(adminSession).with(validCsrf())
                        .contentType("application/json")
                        .content("""
                                {"displayName":"Tran Thi B","status":"ACTIVE"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long p2Id = JsonPath.parse(p2Res).read("$.id", Long.class);

        mockMvc.perform(post("/api/v1/apartment-owners")
                        .session(adminSession).with(validCsrf())
                        .contentType("application/json")
                        .content("{\"apartmentId\":" + aptId + ",\"personId\":" + p1Id + ",\"activeFrom\":\"2026-01-01\"}"))
                .andExpect(status().isCreated());

        // Endpoint danh sách chủ sở hữu tổng hợp cho bảng Căn hộ M4
        mockMvc.perform(get("/api/v1/apartment-owners").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].personId").value(p1Id));

        // Kết thúc sở hữu cũ + chuyển chủ mới, giữ đủ 2 bản ghi lịch sử
        mockMvc.perform(patch("/api/v1/apartment-owners/" + aptId + "/" + p1Id + "/end")
                        .session(adminSession).with(validCsrf())
                        .param("activeFrom", "2026-01-01")
                        .param("activeTo", "2026-06-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeTo").value("2026-06-30"));

        mockMvc.perform(post("/api/v1/apartment-owners")
                        .session(adminSession).with(validCsrf())
                        .contentType("application/json")
                        .content("{\"apartmentId\":" + aptId + ",\"personId\":" + p2Id + ",\"activeFrom\":\"2026-07-01\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/apartments/" + aptId + "/owners").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // 3. M2 + M4: Tạo hộ, thêm cư dân và đăng ký phương tiện
        String hhRes = mockMvc.perform(post("/api/v1/households")
                        .session(adminSession).with(validCsrf())
                        .contentType("application/json")
                        .content("{\"apartmentId\":" + aptId + ",\"householdCode\":\"HH-A101\",\"activeFrom\":\"2026-01-01\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long hhId = JsonPath.parse(hhRes).read("$.id", Long.class);

        mockMvc.perform(post("/api/v1/household-residents")
                        .session(adminSession).with(validCsrf())
                        .contentType("application/json")
                        .content("{\"householdId\":" + hhId + ",\"personId\":" + p2Id + ",\"relationship\":\"Chu ho\",\"activeFrom\":\"2026-01-01\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/vehicles")
                        .session(adminSession).with(validCsrf())
                        .contentType("application/json")
                        .content("{\"householdId\":" + hhId + ",\"vehicleType\":\"MOTORBIKE\",\"plateNumber\":\"29A1-123.45\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.plateNumber").value("29A112345"));

        // 4. Đăng nhập ACCOUNTANT: kiểm tra phân quyền M1/M2/M3/M4/M5
        MockHttpSession accountantSession = loginAs("ketoan-t08", "ketoan-t08-safe-pass");

        mockMvc.perform(get("/api/v1/admin/users").session(accountantSession))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/apartments")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("""
                                {"code":"B-999","building":"B","floor":9,"areaM2":50.0,"status":"ACTIVE"}
                                """))
                .andExpect(status().isForbidden());

        // 5. M3 + M5: Lấy fee-types, cấu hình đơn giá điện, tạo kỳ thu và nhập chỉ số (FR-06: ACCOUNTANT được nhập)
        String feeTypesRes = mockMvc.perform(get("/api/v1/fee-types").session(accountantSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(7)))
                .andReturn().getResponse().getContentAsString();
        Integer elecTypeInt = JsonPath.parse(feeTypesRes).read("$[?(@.code=='ELECTRICITY')].id", java.util.List.class).get(0) instanceof Number n ? n.intValue() : null;
        long elecTypeId = elecTypeInt.longValue();

        mockMvc.perform(get("/api/v1/fee-rates").session(accountantSession))
                .andExpect(status().isOk());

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
                                {"name":"Tien dien T12/2026 E2E","feeTypeCode":"ELECTRICITY","startsOn":"2026-12-01","endsOn":"2026-12-31"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long periodId = JsonPath.parse(periodRes).read("$.id", Long.class);

        mockMvc.perform(get("/api/v1/billing-periods").session(accountantSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Tien dien T12/2026 E2E"));

        String mrRes = mockMvc.perform(post("/api/v1/meter-readings")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("{\"apartmentId\":" + aptId + ",\"feeTypeId\":" + elecTypeId + ",\"periodId\":" + periodId + ",\"previousValue\":100,\"currentValue\":250,\"readAt\":\"2026-12-25\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usage").value(150))
                .andReturn().getResponse().getContentAsString();
        Long mrId = JsonPath.parse(mrRes).read("$.id", Long.class);

        // 6. ADMIN lập khoản phải thu (150 kWh * 3000 = 450.000 VND); lọc kết hợp periodId + householdId
        String genRes = mockMvc.perform(post("/api/v1/billing-periods/" + periodId + "/generate-charges")
                        .session(adminSession).with(validCsrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalAmountDueVnd").value(450000))
                .andReturn().getResponse().getContentAsString();
        Long chargeId = JsonPath.parse(genRes).read("$.charges[0].id", Long.class);

        mockMvc.perform(get("/api/v1/charges")
                        .param("periodId", String.valueOf(periodId))
                        .param("householdId", String.valueOf(hhId))
                        .session(accountantSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].amountDueVnd").value(450000));

        // 7. Thanh toán QR: chặn thiếu/sai phương thức, nhận đúng 100% và đối chiếu thống kê
        mockMvc.perform(post("/api/v1/payments")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("{\"chargeId\":" + chargeId + ",\"receivedAmountVnd\":400000,\"method\":\"STATIC_QR\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("EXACT_AMOUNT_REQUIRED"));

        mockMvc.perform(post("/api/v1/payments")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("{\"chargeId\":" + chargeId + ",\"receivedAmountVnd\":450000,\"method\":\"CASH\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PAYMENT_METHOD"));

        mockMvc.perform(post("/api/v1/payments")
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("{\"chargeId\":" + chargeId + ",\"receivedAmountVnd\":450000,\"method\":\"STATIC_QR\",\"reference\":\"T08-QR-001\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.receivedAmountVnd").value(450000));

        mockMvc.perform(get("/api/v1/billing-periods/" + periodId + "/summary").session(accountantSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAmountDueVnd").value(450000))
                .andExpect(jsonPath("$.totalCollectedVnd").value(450000))
                .andExpect(jsonPath("$.totalRemainingVnd").value(0))
                .andExpect(jsonPath("$.paidHouseholdsCount").value(1));

        // 8. ADMIN đóng kỳ -> chặn sửa chỉ số của kỳ đã đóng
        mockMvc.perform(post("/api/v1/billing-periods/" + periodId + "/close")
                        .session(adminSession).with(validCsrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));

        mockMvc.perform(put("/api/v1/meter-readings/" + mrId)
                        .session(accountantSession).with(validCsrf())
                        .contentType("application/json")
                        .content("{\"apartmentId\":" + aptId + ",\"feeTypeId\":" + elecTypeId + ",\"periodId\":" + periodId + ",\"previousValue\":100,\"currentValue\":260,\"readAt\":\"2026-12-26\"}"))
                .andExpect(status().isConflict());
    }

    private void cleanAllTables() {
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

    private MockHttpSession loginAs(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .with(validCsrf())
                        .param("username", username)
                        .param("password", password))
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
}
