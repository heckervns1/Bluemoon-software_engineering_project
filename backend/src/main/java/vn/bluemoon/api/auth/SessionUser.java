package vn.bluemoon.api.auth;

public record SessionUser(Long id, String username, AppRole role) {

	public static SessionUser from(AppUser user) {
		return new SessionUser(user.getId(), user.getUsername(), user.getRole());
	}
}
