package com.oinkvalley.bubble_pal_api.service;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

@Service
public class HealthService {

	private final MongoTemplate mongoTemplate;

	public HealthService(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	public String status() {
		mongoTemplate.getDb().runCommand(new org.bson.Document("ping", 1));
		return "ok";
	}
}
