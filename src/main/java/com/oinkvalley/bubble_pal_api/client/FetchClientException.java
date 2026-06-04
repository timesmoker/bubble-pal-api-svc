package com.oinkvalley.bubble_pal_api.client;

public class FetchClientException extends RuntimeException {

	public FetchClientException(String message) {
		super(message);
	}

	public FetchClientException(String message, Throwable cause) {
		super(message, cause);
	}
}
