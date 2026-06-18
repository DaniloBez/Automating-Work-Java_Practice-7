package entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
@ToString
public class User {
    private final int id;
    private final String username;
    private final String passwordHash;
    private UserRole role = UserRole.PLAYER;
    private int matchCount = 0;
    private int eloRating = 1000;
    private boolean isBanned = false;
    private LocalDateTime createdAt = LocalDateTime.now();
}
