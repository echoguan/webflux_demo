package org.example;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfileView {
    private Long id;
    private String name;
    private String email;
    private int score;

    public static ProfileView of(User user, Score score) {
        int v = score != null ? score.getValue() : 0;
        return new ProfileView(user.getId(), user.getName(), user.getEmail(), v);
    }
}

