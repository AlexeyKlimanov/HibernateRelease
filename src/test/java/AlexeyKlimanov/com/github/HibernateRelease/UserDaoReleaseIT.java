package AlexeyKlimanov.com.github.HibernateRelease;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import AlexeyKlimanov.com.github.HibernateRelease.dao.UserDao;
import AlexeyKlimanov.com.github.HibernateRelease.dao.UserDaoRelease;
import AlexeyKlimanov.com.github.HibernateRelease.entity.User;
import AlexeyKlimanov.com.github.HibernateRelease.util.HibernateExecutor;

@Testcontainers
public class UserDaoReleaseIT {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:19");

    private static SessionFactory factory;
    private static UserDao dao;

    @BeforeAll
    static void setUp() {
        Configuration cfg = new Configuration().configure("hibernate-test.cfg.xml");
        cfg.setProperty("hibernate.connection.url", postgres.getJdbcUrl());
        cfg.setProperty("hibernate.connection.username", postgres.getUsername());
        cfg.setProperty("hibernate.connection.password", postgres.getPassword());

        factory = cfg.buildSessionFactory();
        dao = new UserDaoRelease(new HibernateExecutor(factory));
    }

    @AfterAll
    static void tearDown() {
        if (factory != null) factory.close();
    }

    @BeforeEach
    void cleanTable() {
        new HibernateExecutor(factory).inTransaction("удаление пользователя",
                session -> session.createMutationQuery("delete from User").executeUpdate());
    }

    @Test
    void saveGeneratesIdAndFindByIdReturnsUser() {
        User saved = dao.save(User.builder()
                .name("Алекс").email("alex@test.ru").age(23).build());

        assertNotNull(saved.getId());

        Optional<User> found = dao.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("Алекс", found.get().getName());
        assertEquals(23, found.get().getAge());
    }

    @Test
    void updatePersistsChanges() {
        User user = dao.save(User.builder().name("Алекс").age(23).build());
        user.setName("Даня");
        dao.update(user);

        Optional<User> found = dao.findById(user.getId());
        assertTrue(found.isPresent());
        assertEquals("Даня", found.get().getName());
    }

    @Test
    void deleteRemovesUser() {
        User user = dao.save(User.builder().name("Алекс").build());
        dao.delete(user);

        assertTrue(dao.findById(user.getId()).isEmpty());
    }

    @Test
    void findByNameReturnsOnlyMatching() {
        dao.save(User.builder().name("Алекс").email("a@t.ru").build());
        dao.save(User.builder().name("Мария").email("m@t.ru").build());

        List<User> result = dao.findByName("Алекс");
        assertEquals(1, result.size());
        assertTrue(result.stream().allMatch(u -> "Алекс".equals(u.getName())));
    }

    @Test
    void findByIdUnknownReturnsEmpty() {
        assertTrue(dao.findById(999_999L).isEmpty());
    }
}
