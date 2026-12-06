package vn.bluemoon.api.auth;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@Validated
@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

	private final AppUserService appUserService;

	public AdminUserController(AppUserService appUserService) {
		this.appUserService = appUserService;
	}

	@GetMapping
	public List<SessionUser> listUsers() {
		return appUserService.listUsers().stream().map(SessionUser::from).toList();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public SessionUser createAccountant(@Valid @RequestBody CreateAccountRequest request) {
		return SessionUser.from(appUserService.createAccountant(request));
	}
}
