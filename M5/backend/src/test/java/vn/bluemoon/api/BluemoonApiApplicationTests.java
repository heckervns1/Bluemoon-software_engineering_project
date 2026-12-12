package vn.bluemoon.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Locale;

import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import jakarta.servlet.http.Cookie;
import vn.bluemoon.api.auth.AppRole;
import vn.bluemoon.api.auth.AppUser;
import vn.bluemoon.api.auth.AppUserRepository;
import vn.bluemoon.api.auth.AppUserService;

@SpringBootTest
@AutoConfigureMockMvc
class BluemoonApiApplicationTests {

	private static final String ADMIN_USERNAME = "admin-test";
	private static final String ACCOUNTANT_USERNAME = "accountant-test";
	private static final String TEST_PASSWORD = "safe-test-password-123";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AppUserRepository users;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@BeforeEach
	void setUpUsers() {
		users.deleteAll();
		users.save(new AppUser(ADMIN_USERNAME, passwordEncoder.encode(TEST_PASSWORD), AppRole.ADMIN));
		users.save(new AppUser(ACCOUNTANT_USERNAME, passwordEncoder.encode(TEST_PASSWORD), AppRole.ACCOUNTANT));
	}

	@Test
	void unauthenticatedApiReturnsProblemDetails() throws Exception {
		mockMvc.perform(get("/api/v1/auth/me"))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith("application/problem+json"))
				.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
				.andExpect(jsonPath("$.status").value(401));
	}

	@Test
	void csrfEndpointIssuesReadableCookieForSpa() throws Exception {
		mockMvc.perform(get("/api/v1/auth/csrf"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.headerName").value("X-XSRF-TOKEN"))
				.andExpect(cookie().exists("XSRF-TOKEN"));
	}

	@Test
	void loginCreatesSessionAndReturnsOnlySafeUserFields() throws Exception {
		MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
						.with(validCsrf())
						.param("username", ADMIN_USERNAME)
						.param("password", TEST_PASSWORD))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value(ADMIN_USERNAME))
				.andExpect(jsonPath("$.role").value("ADMIN"))
				.andExpect(jsonPath("$.password").doesNotExist())
				.andExpect(jsonPath("$.passwordHash").doesNotExist())
				.andReturn();

		MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
		mockMvc.perform(get("/api/v1/auth/me").session(session))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value(ADMIN_USERNAME))
				.andExpect(jsonPath("$.role").value("ADMIN"));
	}

	@Test
	void invalidCredentialsUseGenericUnauthorizedResponse() throws Exception {
		mockMvc.perform(post("/api/v1/auth/login")
						.with(validCsrf())
						.param("username", ACCOUNTANT_USERNAME)
						.param("password", "wrong-password"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"))
				.andExpect(jsonPath("$.detail").value("Username or password is incorrect."));
	}

	@Test
	void accountantCannotReadAdminAccounts() throws Exception {
		MockHttpSession session = loginAs(ACCOUNTANT_USERNAME);
		mockMvc.perform(get("/api/v1/admin/users").session(session))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("FORBIDDEN"));
	}

	@Test
	void adminCanCreateAccountantWithoutReturningPassword() throws Exception {
		MockHttpSession session = loginAs(ADMIN_USERNAME);
		mockMvc.perform(post("/api/v1/admin/users")
						.session(session)
						.with(validCsrf())
						.contentType("application/json")
						.content("""
								{"username":"new-accountant","password":"another-safe-password-456"}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.username").value("new-accountant"))
				.andExpect(jsonPath("$.role").value("ACCOUNTANT"))
				.andExpect(jsonPath("$.password").doesNotExist())
				.andExpect(jsonPath("$.passwordHash").doesNotExist());

		mockMvc.perform(get("/api/v1/admin/users").session(session))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(3)))
				.andExpect(content().string(not(containsString(TEST_PASSWORD))));

		mockMvc.perform(post("/api/v1/admin/users")
						.session(session)
						.with(validCsrf())
						.contentType("application/json")
						.content("""
								{"username":"new-accountant","password":"another-safe-password-456"}
								"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("RESOURCE_CONFLICT"));
	}

	@Test
	void csrfProtectsAccountCreationAndLogoutInvalidatesSession() throws Exception {
		MockHttpSession session = loginAs(ADMIN_USERNAME);
		mockMvc.perform(post("/api/v1/admin/users")
						.session(session)
						.contentType("application/json")
						.content("""
								{"username":"blocked-account","password":"another-safe-password-789"}
								"""))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("CSRF_INVALID"));

		mockMvc.perform(post("/api/v1/auth/logout").session(session).with(validCsrf()))
				.andExpect(status().isNoContent());
		mockMvc.perform(get("/api/v1/auth/me").session(session))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void invalidAccountInputUsesProblemDetailsAndDoesNotEchoPassword() throws Exception {
		MockHttpSession session = loginAs(ADMIN_USERNAME);
		mockMvc.perform(post("/api/v1/admin/users")
						.session(session)
						.with(validCsrf())
						.contentType("application/json")
						.content("""
								{"username":"x","password":"short"}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
				.andExpect(jsonPath("$.fieldErrors.username").exists())
				.andExpect(jsonPath("$.fieldErrors.password").exists())
				.andExpect(jsonPath("$.fieldErrors.password").value(containsString("size")));
	}

	@Test
	void passwordPolicyRejectsShortAndBcryptOversizedPasswords() {
		assertThrows(IllegalArgumentException.class, () -> AppUserService.validatePasswordBytes("short-pass"));
		assertDoesNotThrow(() -> AppUserService.validatePasswordBytes("safe-password-123"));
		assertThrows(IllegalArgumentException.class,
				() -> AppUserService.validatePasswordBytes("a".repeat(73)));
		assertThrows(IllegalArgumentException.class,
				() -> AppUserService.validatePasswordBytes("mật".repeat(25)));
	}

	@Test
	void usernameUniqueConstraintUsesTheNameHandledByTheService() {
		users.saveAndFlush(new AppUser("duplicate-check", "encoded-password", AppRole.ADMIN));

		DataIntegrityViolationException exception = assertThrows(
				DataIntegrityViolationException.class,
				() -> users.saveAndFlush(new AppUser("duplicate-check", "encoded-password", AppRole.ADMIN)));
		ConstraintViolationException constraintViolation = findConstraintViolation(exception);

		assertNotNull(constraintViolation, "The database exception should expose its violated constraint.");
		assertTrue(constraintViolation.getConstraintName()
						.toLowerCase(Locale.ROOT)
						.contains(AppUser.USERNAME_UNIQUE_CONSTRAINT),
				"The database exception should identify the username constraint.");
	}

	private MockHttpSession loginAs(String username) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
						.with(validCsrf())
						.param("username", username)
						.param("password", TEST_PASSWORD))
				.andExpect(status().isOk())
				.andReturn();
		return (MockHttpSession) result.getRequest().getSession(false);
	}

	private ConstraintViolationException findConstraintViolation(Throwable exception) {
		for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
			if (cause instanceof ConstraintViolationException constraintViolation) {
				return constraintViolation;
			}
		}
		return null;
	}

	private RequestPostProcessor validCsrf() throws Exception {
		Cookie issuedCookie = mockMvc.perform(get("/api/v1/auth/csrf"))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getCookie("XSRF-TOKEN");
		assertNotNull(issuedCookie, "CSRF endpoint should issue a readable cookie");
		String token = issuedCookie.getValue();
		return request -> {
			request.setCookies(new Cookie("XSRF-TOKEN", token));
			request.addHeader("X-XSRF-TOKEN", token);
			return request;
		};
	}
}
