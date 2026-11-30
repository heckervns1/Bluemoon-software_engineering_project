package vn.bluemoon.api.common;

public class UsernameAlreadyExistsException extends RuntimeException {

	public UsernameAlreadyExistsException() {
		super("Username already exists.");
	}
}
