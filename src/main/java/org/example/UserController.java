package org.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private ScoreService scoreService;

    @GetMapping
    public Flux<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // --- Demo: pagination with Flux operators ---
    @GetMapping("/page")
    public Flux<User> listPaged(@RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "10") int size) {
        return userService.listPaged(page, size);
    }

    // --- Demo: import users via Flux body with buffer/concatMap ---
    @PostMapping(value = "/import", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<Void>> importUsers(@RequestBody Flux<User> body) {
        return body
                .buffer(100)
                .concatMap(batch -> Flux.fromIterable(batch).concatMap(userService::createUser))
                .then(Mono.just(ResponseEntity.accepted().build()));
    }

    // --- Demo: zip composition of two async sources ---
    @GetMapping("/profiles/{id}")
    public Mono<ResponseEntity<ProfileView>> profile(@PathVariable Long id) {
        Mono<User> user = userService.getUserById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("User not found")));
        Mono<Score> score = scoreService.fetchScore(id)
                .onErrorReturn(new Score(id, 0));
        return Mono.zip(user, score, ProfileView::of)
                .map(ResponseEntity::ok)
                .onErrorReturn(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    // --- Demo: SSE stream ---
    @GetMapping(value = "/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<Event>> events() {
        return userService.streamEvents()
                .map(e -> ServerSentEvent.builder(e).event("user-event").build())
                .onBackpressureLatest();
    }

    // --- Demo: NDJSON stream ---
    @GetMapping(value = "/logs", produces = MediaType.APPLICATION_NDJSON_VALUE)
    public Flux<LogEntry> logs() {
        return userService.tailLogs();
    }


    @GetMapping("/{id}")
    public Mono<ResponseEntity<User>> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Mono<User> createUser(@RequestBody User user) {
        return userService.createUser(user);
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<User>> updateUser(@PathVariable Long id, @RequestBody User user) {
        return userService.updateUser(id, user)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteUser(@PathVariable Long id) {
        return userService.deleteUser(id)
                .then(Mono.just(ResponseEntity.noContent().<Void>build()))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}