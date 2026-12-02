package AlexeyKlimanov.com.github.HibernateRelease.dao;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import AlexeyKlimanov.com.github.HibernateRelease.entity.User;
import AlexeyKlimanov.com.github.HibernateRelease.util.HibernateExecutor;

public class UserDaoRelease implements UserDao{
    private static final Logger LOG = LoggerFactory.getLogger(UserDaoRelease.class);
    private final HibernateExecutor executor;

    public UserDaoRelease(HibernateExecutor executor){
        this.executor = executor;
    }

    @Override
    public User save(User user){
        LOG.debug("Начинаем сохранение пользователя: id={}, name={}", user.getId(), user.getName());
        return executor.inTransaction("сохранение пользователя", session -> {
            session.persist(user);
            return user;
        });
    }

    @Override
    public Optional<User> findById(Long id){
        LOG.debug("Поиск пользователя по id={}", id);
        return executor.inSession("поиск пользователя по id", session ->
            Optional.ofNullable(session.find(User.class, id)));
    }

    @Override
    public List<User> findByName(String name){
        LOG.debug("Поиск пользователей по имени: {}", name);
        return executor.inSession("поиск пользователя по имени", session ->
            session.createQuery("select u from User u where name = :name", User.class)
                    .setParameter("name", name)
                    .getResultList()
        );
    }

    @Override
    public List<User> findAll(){
        LOG.debug("Поиск всех пользователей");
        return executor.inSession("поиски всех пользователей", session ->
            session.createQuery("select u from User u order by u.id", User.class)
                    .getResultList()
        );
    }

    @Override
    public User update(User user){
        LOG.debug("Обновление пользователя: {}", user.getId());
        return executor.inTransaction("обновление пользователя", session -> {
            session.merge(user);
            return user;
        });
    }

    @Override
    public void delete(User user){
        LOG.debug("Удаление пользователя: id={}", user.getId());
        executor.inTransaction("удаление пользователя", session -> {
            session.remove(user);
            return null;
        });
    }
}
