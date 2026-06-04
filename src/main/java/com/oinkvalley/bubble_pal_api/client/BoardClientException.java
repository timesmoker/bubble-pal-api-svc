package com.oinkvalley.bubble_pal_api.client;

public class BoardClientException extends RuntimeException {

	public BoardClientException(String message) {
		super(message);
	}

	public BoardClientException(String message, Throwable cause) {
		super(message, cause);
	}
}
