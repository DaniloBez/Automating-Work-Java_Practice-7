package repository;

import java.util.List;
import java.util.Optional;
import entity.Match;

public interface MatchRepository {
    Optional<Match> findById(long id);
    void save(Match match);
    List<Match> findByUserId(int userId);
}
