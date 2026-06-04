package com.oinkvalley.bubble_pal_api.client;

public class EngineClientException extends RuntimeException {

	public EngineClientException(String message) {
		super(message);
	}

	public EngineClientException(String message, Throwable cause) {
		super(message, cause);
	}
}
