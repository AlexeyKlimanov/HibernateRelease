package AlexeyKlimanov.com.github.HibernateRelease;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import AlexeyKlimanov.com.github.HibernateRelease.dao.UserDao;
import AlexeyKlimanov.com.github.HibernateRelease.entity.User;

public class ConsoleAppTest {
    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalErr = System.err;
    private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();

    @BeforeEach
    void captureOutput(){
        System.setOut(new PrintStream(outContent, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(errContent, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreStreams(){
        System.setOut(originalOut);
        System.setErr(originalErr);
        System.setIn(originalIn);
    }

    @Test
    void menuCreatesUser(){
        UserDao dao = mock(UserDao.class);
        User saved = User.builder().name("Алекс").build();
        when(dao.save(any(User.class))).thenReturn(saved);

        String input = String.join("\n", "1", "Алекс", "", "23", "0");
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        new ConsoleApp(dao).run();

        String out = outContent.toString();

        verify(dao).save(argThat(u -> "Алекс".equals(u.getName()) && u.getAge() == 23));
        assertTrue(out.contains("Создан пользователь с id"));
    }

    @Test
    void invalidIdDoesNotCrashAndValidIdReachesDao() {
        UserDao dao = mock(UserDao.class);
        when(dao.findById(42L)).thenReturn(Optional.empty());

        String input = String.join("\n", "2", "abc", "42", "0");
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        new ConsoleApp(dao).run();

        verify(dao).findById(42L);
        assertTrue(errContent.toString().contains("Это не число"));
        assertTrue(outContent.toString().contains("Пользователь с id=42 не найден"));
    }
}