package vn.bluemoon.api.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import vn.bluemoon.api.common.ApiConfigurationException;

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
		if (!users.existsByUsername(normalizedUsername)) {
			appUserService.createBootstrapAdmin(normalizedUsername, password);
			LOGGER.info("Created initial ADMIN account from environment configuration.");
		}
	}
}
