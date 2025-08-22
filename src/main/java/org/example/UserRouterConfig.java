package org.example;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;

@Configuration
public class UserRouterConfig {

    @Bean
    public RouterFunction<ServerResponse> userRoutes(UserHandler userHandler) {
        return RouterFunctions
                .route(GET("/api/users"), userHandler::getAllUsers)
                .andRoute(GET("/api/users/{id}"), userHandler::getUserById)
                .andRoute(POST("/api/users"), userHandler::createUser)
                .andRoute(PUT("/api/users/{id}"), userHandler::updateUser)
                .andRoute(DELETE("/api/users/{id}"), userHandler::deleteUser)
                // demos
                .andRoute(GET("/api/users/page"), userHandler::listPaged)
                .andRoute(POST("/api/users/import"), userHandler::importUsers)
                .andRoute(GET("/api/users/profiles/{id}"), userHandler::profile)
                .andRoute(GET("/api/users/events"), userHandler::events)
                .andRoute(GET("/api/users/logs"), userHandler::logs);
    }
}