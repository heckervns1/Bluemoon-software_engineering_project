package vn.bluemoon.api.auth;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

	@GetMapping("/csrf")
	public CsrfInfo csrf(CsrfToken token) {
		return new CsrfInfo(token.getHeaderName(), "XSRF-TOKEN");
	}

	@GetMapping("/me")
	public SessionUser me(@AuthenticationPrincipal AppUser user) {
		return SessionUser.from(user);
	}
}
