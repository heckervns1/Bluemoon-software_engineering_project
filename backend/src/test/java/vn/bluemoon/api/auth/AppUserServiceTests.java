package vn.bluemoon.api.auth;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.sql.SQLException;

import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import vn.bluemoon.api.common.UsernameAlreadyExistsException;

@ExtendWith(MockitoExtension.class)
class AppUserServiceTests {

	@Mock
	private AppUserRepository users;

	@Mock
	private PasswordEncoder passwordEncoder;

	@InjectMocks
	private AppUserService appUserService;

	@Test
	void duplicateUsernameConstraintBecomesConflictEvenAfterPrecheck() {
		when(users.existsByUsername("duplicate-user")).thenReturn(false);
		when(passwordEncoder.encode("safe-password-123")).thenReturn("encoded-password");
		when(users.saveAndFlush(any(AppUser.class))).thenThrow(uniqueUsernameViolation());

		assertThrows(UsernameAlreadyExistsException.class,
				() -> appUserService.createAccountant(
						new CreateAccountRequest("duplicate-user", "safe-password-123")));
	}

	@Test
	void unrelatedIntegrityViolationIsNotMisreportedAsDuplicateUsername() {
		when(users.existsByUsername("valid-user")).thenReturn(false);
		when(passwordEncoder.encode("safe-password-123")).thenReturn("encoded-password");
		DataIntegrityViolationException databaseFailure = new DataIntegrityViolationException(
				"insert failed",
				new ConstraintViolationException(
						"constraint failed",
						new SQLException("constraint failed"),
						"other_constraint"));
		when(users.saveAndFlush(any(AppUser.class))).thenThrow(databaseFailure);

		assertSame(databaseFailure, assertThrows(DataIntegrityViolationException.class,
				() -> appUserService.createAccountant(
						new CreateAccountRequest("valid-user", "safe-password-123"))));
	}

	private DataIntegrityViolationException uniqueUsernameViolation() {
		return new DataIntegrityViolationException(
				"duplicate username",
				new ConstraintViolationException(
						"duplicate username",
						new SQLException("duplicate username"),
						"public." + AppUser.USERNAME_UNIQUE_CONSTRAINT
								+ " INDEX public." + AppUser.USERNAME_UNIQUE_CONSTRAINT + "_INDEX_6"));
	}
}
