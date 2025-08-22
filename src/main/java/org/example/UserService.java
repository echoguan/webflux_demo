package org.example;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Collection;
import java.time.Duration;
import java.time.Instant;

@Service
public class UserService {
    
    private final ConcurrentHashMap<Long, User> users = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public Flux<User> getAllUsers() {
        Collection<User> values = users.values();
        return Flux.fromIterable(values);
    }

    public Mono<User> getUserById(Long id) {
        User user = users.get(id);
        return user != null ? Mono.just(user) : Mono.empty();
    }

    public Mono<User> createUser(User user) {
        user.setId(idGenerator.incrementAndGet());
        users.put(user.getId(), user);
        return Mono.just(user);
    }

    public Mono<User> updateUser(Long id, User user) {
        if (!users.containsKey(id)) {
            return Mono.empty();
        }
        user.setId(id);
        users.put(id, user);
        return Mono.just(user);
    }

    public Mono<Void> deleteUser(Long id) {
        users.remove(id);
        return Mono.empty();
    }

    // ---- Additional examples for blog ----

    public Flux<User> listPaged(int page, int size) {
        return getAllUsers().skip((long) page * size).take(size);
    }

    public Flux<Event> streamEvents() {
        return Flux.interval(Duration.ofMillis(500))
                .map(i -> new Event("user-event", "tick-" + i, Instant.now()));
    }

    public Flux<LogEntry> tailLogs() {
        return Flux.interval(Duration.ofMillis(300))
                .map(i -> new LogEntry(Instant.now(), "log-" + i));
    }
}