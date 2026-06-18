package service;

public interface NotificationService {
    void sendMatchResult(int userId, long matchId, String message);
}
