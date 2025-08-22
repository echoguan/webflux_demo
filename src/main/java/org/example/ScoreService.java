package org.example;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.concurrent.ThreadLocalRandom;

@Service
public class ScoreService {

    public Mono<Score> fetchScore(Long userId) {
        int v = ThreadLocalRandom.current().nextInt(0, 100);
        return Mono.just(new Score(userId, v));
    }
}

