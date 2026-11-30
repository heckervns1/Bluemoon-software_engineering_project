package vn.bluemoon.api.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.util.StringUtils;

import java.util.function.Supplier;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import vn.bluemoon.api.auth.AppUser;
import vn.bluemoon.api.auth.SessionUser;
import vn.bluemoon.api.common.ApiProblemWriter;
import org.springframework.security.web.csrf.CsrfToken;

@Configuration
@EnableMethodSecurity
public class SecurityConfiguration {

	private final org.springframework.security.web.AuthenticationEntryPoint authenticationEntryPoint;
	private final ApiProblemWriter problemWriter;
	private final boolean secureCookies;
	private final tools.jackson.databind.ObjectMapper objectMapper;

	public SecurityConfiguration(
			ApiProblemWriter problemWriter,
			tools.jackson.databind.ObjectMapper objectMapper,
			@Value("${server.servlet.session.cookie.secure:false}") boolean secureCookies) {
		this.problemWriter = problemWriter;
		this.objectMapper = objectMapper;
		this.secureCookies = secureCookies;
		this.authenticationEntryPoint = (request, response, exception) -> problemWriter.write(
				request,
				response,
				HttpStatus.UNAUTHORIZED,
				"Authentication required",
				"Sign in to access this resource.",
				"UNAUTHENTICATED");
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder(12);
	}

	@Bean
	CsrfTokenRepository csrfTokenRepository() {
		CookieCsrfTokenRepository repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
		repository.setCookiePath("/");
		repository.setCookieCustomizer(cookie -> cookie.sameSite("Lax").secure(secureCookies));
		return repository;
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, CsrfTokenRepository csrfTokenRepository) throws Exception {
		http
				.csrf(csrf -> csrf
						.csrfTokenRepository(csrfTokenRepository)
						.csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler()))
				.requestCache(cache -> cache.disable())
				.formLogin(form -> form
						.loginProcessingUrl("/api/v1/auth/login")
						.usernameParameter("username")
						.passwordParameter("password")
						.successHandler(loginSuccessHandler())
						.failureHandler(loginFailureHandler()))
				.httpBasic(basic -> basic.disable())
				.exceptionHandling(exceptions -> exceptions
						.authenticationEntryPoint(authenticationEntryPoint)
						.accessDeniedHandler(accessDeniedHandler()))
				.authorizeHttpRequests(authorize -> authorize
						.requestMatchers("/api/v1/auth/csrf", "/api/v1/auth/login", "/login").permitAll()
						.requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
						.requestMatchers("/api/v1/**").authenticated()
						.anyRequest().denyAll())
				.logout(logout -> logout
						.logoutUrl("/api/v1/auth/logout")
						.invalidateHttpSession(true)
						.clearAuthentication(true)
						.deleteCookies("JSESSIONID")
						.logoutSuccessHandler((request, response, authentication) ->
								response.setStatus(HttpStatus.NO_CONTENT.value())));
		return http.build();
	}

	private AuthenticationSuccessHandler loginSuccessHandler() {
		return (request, response, authentication) -> {
			response.setStatus(HttpStatus.OK.value());
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			objectMapper.writeValue(
					response.getOutputStream(),
					SessionUser.from((AppUser) authentication.getPrincipal()));
		};
	}

	private AuthenticationFailureHandler loginFailureHandler() {
		return (request, response, exception) -> problemWriter.write(
				request,
				response,
				HttpStatus.UNAUTHORIZED,
				"Authentication failed",
				"Username or password is incorrect.",
				"INVALID_CREDENTIALS");
	}

	private AccessDeniedHandler accessDeniedHandler() {
		return (request, response, exception) -> {
			boolean csrfFailure = exception instanceof CsrfException;
			problemWriter.write(
					request,
					response,
					HttpStatus.FORBIDDEN,
					csrfFailure ? "CSRF validation failed" : "Forbidden",
					csrfFailure ? "A valid CSRF token is required." : "You do not have permission to access this resource.",
					csrfFailure ? "CSRF_INVALID" : "FORBIDDEN");
		};
	}

	private static final class SpaCsrfTokenRequestHandler implements CsrfTokenRequestHandler {

		private final CsrfTokenRequestHandler plain = new CsrfTokenRequestAttributeHandler();
		private final CsrfTokenRequestHandler xor = new XorCsrfTokenRequestAttributeHandler();

		@Override
		public void handle(
				HttpServletRequest request,
				HttpServletResponse response,
				Supplier<CsrfToken> csrfToken) {
			this.xor.handle(request, response, csrfToken);
			csrfToken.get();
		}

		@Override
		public String resolveCsrfTokenValue(HttpServletRequest request, CsrfToken csrfToken) {
			String headerValue = request.getHeader(csrfToken.getHeaderName());
			return StringUtils.hasText(headerValue)
					? this.plain.resolveCsrfTokenValue(request, csrfToken)
					: this.xor.resolveCsrfTokenValue(request, csrfToken);
		}
	}
}
