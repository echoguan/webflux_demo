package org.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

@Component
public class UserHandler {

    @Autowired
    private UserService userService;

    @Autowired
    private ScoreService scoreService;

    public Mono<ServerResponse> getAllUsers(ServerRequest request) {
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(userService.getAllUsers(), User.class);
    }

    public Mono<ServerResponse> getUserById(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        return userService.getUserById(id)
                .flatMap(user -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(user))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> createUser(ServerRequest request) {
        return request.bodyToMono(User.class)
                .flatMap(userService::createUser)
                .flatMap(user -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(user));
    }

    // Pagination demo
    public Mono<ServerResponse> listPaged(ServerRequest request) {
        int page = Integer.parseInt(request.queryParam("page").orElse("0"));
        int size = Integer.parseInt(request.queryParam("size").orElse("10"));
        return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
                .body(userService.listPaged(page, size), User.class);
    }

    // Import demo: buffer + concatMap
    public Mono<ServerResponse> importUsers(ServerRequest request) {
        Flux<User> body = request.bodyToFlux(User.class);
        return body.buffer(100)
                .concatMap(batch -> Flux.fromIterable(batch).concatMap(userService::createUser))
                .then(ServerResponse.accepted().build());
    }

    // Zip demo: combine user + score
    public Mono<ServerResponse> profile(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        Mono<User> user = userService.getUserById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("User not found")));
        Mono<Score> score = scoreService.fetchScore(id).onErrorReturn(new Score(id, 0));
        return Mono.zip(user, score, ProfileView::of)
                .flatMap(pv -> ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).bodyValue(pv))
                .onErrorResume(e -> ServerResponse.notFound().build());
    }

    // SSE
    public Mono<ServerResponse> events(ServerRequest request) {
        return ServerResponse.ok().contentType(MediaType.TEXT_EVENT_STREAM)
                .body(userService.streamEvents().map(e -> ServerSentEvent.builder(e).event("user-event").build()), ServerSentEvent.class);
    }

    // NDJSON
    public Mono<ServerResponse> logs(ServerRequest request) {
        return ServerResponse.ok().contentType(MediaType.APPLICATION_NDJSON)
                .body(userService.tailLogs(), LogEntry.class);
    }

    public Mono<ServerResponse> updateUser(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        return request.bodyToMono(User.class)
                .flatMap(user -> userService.updateUser(id, user))
                .flatMap(user -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(user))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> deleteUser(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        return userService.deleteUser(id)
                .then(ServerResponse.noContent().build())
                .onErrorResume(e -> ServerResponse.notFound().build());
    }
}