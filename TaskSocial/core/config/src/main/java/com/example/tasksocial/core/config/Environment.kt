package com.example.tasksocial.core.config

enum class Environment(val displayName: String, val baseUrl: String) {
    DEVELOPMENT("Development", "https://dev-api.tasksocial.com"),
    STAGING("Staging", "https://staging-api.tasksocial.com"),
    PRODUCTION("Production", "https://api.tasksocial.com"),
    CUSTOM("Custom", "");
    
    companion object {
        fun fromString(value: String): Environment {
            return values().find { it.name.equals(value, ignoreCase = true) } ?: PRODUCTION
        }
    }
}
