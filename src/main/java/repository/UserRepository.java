package repository;

import java.util.Optional;
import entity.User;

public interface UserRepository {
    Optional<User> findById(int id);
    void save(User user);
}
