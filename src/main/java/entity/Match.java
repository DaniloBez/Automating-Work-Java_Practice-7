package entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
@ToString
public class Match {
    private final long id;
    private final int user1Id;
    private final int user2Id;
    private int user1Score = 0;
    private int user2Score = 0;
    private Integer winnerId = null;
    private MatchStatus status = MatchStatus.IN_PROGRESS;
    private LocalDateTime startedAt = LocalDateTime.now();
    private LocalDateTime finishedAt;
}
