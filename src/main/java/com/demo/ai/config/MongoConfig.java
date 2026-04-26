package com.demo.ai.config;

import com.mongodb.client.MongoClient;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

/**
 * MongoDB configuration – enables auditing and sets the base package.
 */
@Configuration
@EnableMongoRepositories(basePackages = "com.demo.ai.repository")
public class MongoConfig {
    // Properties are read from application.properties.
    // Extend AbstractMongoClientConfiguration only if custom client configuration is needed.
}
