package com.oinkvalley.bubble_pal_api.dto.engine;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record PipelineMeta(
		@JsonProperty("stagesUsed") List<String> stagesUsed,
		@JsonProperty("modelsUsed") List<String> modelsUsed,
		@JsonProperty("skipReasons") List<String> skipReasons,
		List<String> trace) {
}
