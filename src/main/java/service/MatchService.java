package service;

import java.time.LocalDateTime;
import java.util.List;
import entity.Match;
import entity.MatchStatus;
import entity.User;
import repository.MatchRepository;
import repository.UserRepository;

public class MatchService {
    private final MatchRepository matchRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public MatchService(MatchRepository matchRepository, UserRepository userRepository, NotificationService notificationService) {
        this.matchRepository = matchRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public Match finishMatch(long matchId, int user1Score, int user2Score) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found"));

        if (match.getStatus() != MatchStatus.IN_PROGRESS)
            throw new IllegalStateException("Match is already finished");

        match.setUser1Score(user1Score);
        match.setUser2Score(user2Score);
        match.setFinishedAt(LocalDateTime.now());
        match.setStatus(MatchStatus.COMPLETED);

        User user1 = userRepository.findById(match.getUser1Id())
                .orElseThrow(() -> new IllegalArgumentException("User 1 not found"));
        User user2 = userRepository.findById(match.getUser2Id())
                .orElseThrow(() -> new IllegalArgumentException("User 2 not found"));

        if (user1Score == user2Score) {
            match.setWinnerId(null);

            user1.setMatchCount(user1.getMatchCount() + 1);
            user2.setMatchCount(user2.getMatchCount() + 1);

            userRepository.save(user1);
            userRepository.save(user2);
            matchRepository.save(match);

            notificationService.sendMatchResult(user1.getId(), match.getId(), "Draw!");
            notificationService.sendMatchResult(user2.getId(), match.getId(), "Draw!");
        }
        else {
            int winnerId;
            User winner;
            User loser;

            if (user1Score > user2Score) {
                winnerId = user1.getId();
                winner = user1;
                loser = user2;
            } else {
                winnerId = user2.getId();
                winner = user2;
                loser = user1;
            }

            match.setWinnerId(winnerId);

            if (winner.getEloRating() < 1000)
                winner.setEloRating(winner.getEloRating() + 30);
            else
                winner.setEloRating(winner.getEloRating() + 15);

            loser.setEloRating(Math.max(0, loser.getEloRating() - 15));

            winner.setMatchCount(winner.getMatchCount() + 1);
            loser.setMatchCount(loser.getMatchCount() + 1);

            userRepository.save(winner);
            userRepository.save(loser);
            matchRepository.save(match);

            notificationService.sendMatchResult(winner.getId(), matchId, "You won!");
            notificationService.sendMatchResult(loser.getId(), matchId, "You lost!");
        }

        return match;
    }

    public List<Match> getUserMatches(int userId) {
        return matchRepository.findByUserId(userId);
    }
}
