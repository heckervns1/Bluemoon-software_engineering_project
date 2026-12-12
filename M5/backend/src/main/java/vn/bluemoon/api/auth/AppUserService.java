package vn.bluemoon.api.auth;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.bluemoon.api.common.UsernameAlreadyExistsException;

@Service
public class AppUserService {

	private static final int MIN_PASSWORD_LENGTH = 12;
	private static final int BCRYPT_MAX_PASSWORD_BYTES = 72;

	private final AppUserRepository users;
	private final PasswordEncoder passwordEncoder;

	public AppUserService(AppUserRepository users, PasswordEncoder passwordEncoder) {
		this.users = users;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional(readOnly = true)
	public List<AppUser> listUsers() {
		return users.findAllByOrderByUsernameAsc();
	}

	@Transactional
	public AppUser createAccountant(CreateAccountRequest request) {
		String username = normalizeUsername(request.username());
		if (users.existsByUsername(username)) {
			throw new UsernameAlreadyExistsException();
		}
		validatePasswordBytes(request.password());
		return saveAccount(new AppUser(username, passwordEncoder.encode(request.password()), AppRole.ACCOUNTANT));
	}

	public AppUser createBootstrapAdmin(String username, String password) {
		validatePasswordBytes(password);
		return saveAccount(new AppUser(normalizeUsername(username), passwordEncoder.encode(password), AppRole.ADMIN));
	}

	private AppUser saveAccount(AppUser user) {
		try {
			return users.saveAndFlush(user);
		} catch (DataIntegrityViolationException exception) {
			if (isUsernameUniqueConstraintViolation(exception)) {
				throw new UsernameAlreadyExistsException();
			}
			throw exception;
		}
	}

	private boolean isUsernameUniqueConstraintViolation(Throwable exception) {
		for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
			if (cause instanceof ConstraintViolationException constraintViolation) {
				String constraintName = constraintViolation.getConstraintName();
				if (constraintName != null && constraintName.toLowerCase(Locale.ROOT)
						.contains(AppUser.USERNAME_UNIQUE_CONSTRAINT.toLowerCase(Locale.ROOT))) {
					return true;
				}
			}
		}
		return false;
	}

	public static String normalizeUsername(String username) {
		return username.trim().toLowerCase(Locale.ROOT);
	}

	public static void validatePasswordBytes(String password) {
		if (password.length() < MIN_PASSWORD_LENGTH) {
			throw new IllegalArgumentException("Password must be at least 12 characters.");
		}
		if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_PASSWORD_BYTES) {
			throw new IllegalArgumentException("Password exceeds the supported length.");
		}
	}
}
