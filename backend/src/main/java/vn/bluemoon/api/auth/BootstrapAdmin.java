package vn.bluemoon.api.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import vn.bluemoon.api.common.ApiConfigurationException;
import vn.bluemoon.api.common.UsernameAlreadyExistsException;

@Component
public class BootstrapAdmin implements ApplicationRunner {

	private static final Logger LOGGER = LoggerFactory.getLogger(BootstrapAdmin.class);

	private final AppUserRepository users;
	private final AppUserService appUserService;
	private final String username;
	private final String password;

	public BootstrapAdmin(
			AppUserRepository users,
			AppUserService appUserService,
			@Value("${bluemoon.bootstrap.admin-username:}") String username,
			@Value("${bluemoon.bootstrap.admin-password:}") String password) {
		this.users = users;
		this.appUserService = appUserService;
		this.username = username;
		this.password = password;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (username.isBlank() && password.isBlank()) {
			LOGGER.warn("No bootstrap admin configured; set BLUEMOON_ADMIN_USERNAME and BLUEMOON_ADMIN_PASSWORD before first use.");
			return;
		}
		if (username.isBlank() || password.isBlank()) {
			throw new ApiConfigurationException("Both bootstrap admin environment variables must be configured together.");
		}
		String normalizedUsername = AppUserService.normalizeUsername(username);
		AppUser existingUser = users.findByUsername(normalizedUsername).orElse(null);
		if (existingUser != null) {
			ensureAdminAccount(existingUser);
			LOGGER.info("Bootstrap ADMIN account already exists; keeping existing credentials.");
			return;
		}
		try {
			appUserService.createBootstrapAdmin(normalizedUsername, password);
			LOGGER.info("Created initial ADMIN account from environment configuration.");
		} catch (UsernameAlreadyExistsException exception) {
			AppUser concurrentlyCreatedUser = users.findByUsername(normalizedUsername)
					.orElseThrow(() -> new ApiConfigurationException(
							"Bootstrap admin account conflicted during creation but could not be found."));
			ensureAdminAccount(concurrentlyCreatedUser);
			LOGGER.info("Bootstrap ADMIN account was created concurrently; keeping existing credentials.");
		}
	}

	private void ensureAdminAccount(AppUser user) {
		if (user.getRole() != AppRole.ADMIN) {
			throw new ApiConfigurationException("Configured bootstrap username belongs to a non-admin account.");
		}
	}
}
