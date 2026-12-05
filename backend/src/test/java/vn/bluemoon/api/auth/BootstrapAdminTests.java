package vn.bluemoon.api.auth;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;

import vn.bluemoon.api.common.ApiConfigurationException;
import vn.bluemoon.api.common.UsernameAlreadyExistsException;

class BootstrapAdminTests {

	private final AppUserRepository users = mock(AppUserRepository.class);
	private final AppUserService appUserService = mock(AppUserService.class);
	private final ApplicationArguments arguments = mock(ApplicationArguments.class);

	@Test
	void concurrentBootstrapCreationKeepsTheAdminCreatedByOtherInstance() {
		when(users.findByUsername("admin")).thenReturn(Optional.empty())
				.thenReturn(Optional.of(new AppUser("admin", "encoded-password", AppRole.ADMIN)));
		org.mockito.Mockito.doThrow(new UsernameAlreadyExistsException())
				.when(appUserService).createBootstrapAdmin("admin", "bootstrap-password-123");

		assertDoesNotThrow(() -> bootstrapAdmin().run(arguments));
		verify(appUserService).createBootstrapAdmin("admin", "bootstrap-password-123");
	}

	@Test
	void configuredUsernameAlreadyOwnedByNonAdminFailsStartup() {
		when(users.findByUsername("admin"))
				.thenReturn(Optional.of(new AppUser("admin", "encoded-password", AppRole.ACCOUNTANT)));

		assertThrows(ApiConfigurationException.class, () -> bootstrapAdmin().run(arguments));
		verify(appUserService, never()).createBootstrapAdmin("admin", "bootstrap-password-123");
	}

	private BootstrapAdmin bootstrapAdmin() {
		return new BootstrapAdmin(users, appUserService, "admin", "bootstrap-password-123");
	}
}
