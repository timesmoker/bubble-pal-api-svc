package com.oinkvalley.bubble_pal_api.dto.fetch;

import com.fasterxml.jackson.annotation.JsonProperty;

public record FetchResponse(
		String url, @JsonProperty("finalUrl") String finalUrl, String title, String text) {}
