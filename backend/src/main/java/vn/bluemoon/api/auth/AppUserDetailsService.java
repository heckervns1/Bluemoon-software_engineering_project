package vn.bluemoon.api.auth;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppUserDetailsService implements UserDetailsService {

	private final AppUserRepository users;

	public AppUserDetailsService(AppUserRepository users) {
		this.users = users;
	}

	@Override
	@Transactional(readOnly = true)
	public AppUser loadUserByUsername(String username) throws UsernameNotFoundException {
		return users.findByUsername(AppUserService.normalizeUsername(username))
				.orElseThrow(() -> new UsernameNotFoundException("Account not found."));
	}
}
