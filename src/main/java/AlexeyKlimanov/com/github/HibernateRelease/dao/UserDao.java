package AlexeyKlimanov.com.github.HibernateRelease.dao;

import java.util.List;
import java.util.Optional;

import AlexeyKlimanov.com.github.HibernateRelease.entity.User;

public interface UserDao {
    User save(User user);
    Optional<User> findById(Long id);
    List<User> findByName(String name);
    List<User> findAll();
    User update(User user);
    void delete(User user);
}
