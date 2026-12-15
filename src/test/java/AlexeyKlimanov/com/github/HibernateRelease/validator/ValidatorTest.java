package AlexeyKlimanov.com.github.HibernateRelease.validator;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

public class ValidatorTest {
    @ParameterizedTest(name = "[{index}] имя \"{0}\" - валидно")
    @ValueSource(strings = {
        "Max",
        "Ванилопа-фон-кекс",
        "Shaquille O'Neal",
        "Ёлкин"
    })
    void nameIsValid(String name){
        assertTrue(Validator.isNameValid(name));
    }

    @ParameterizedTest(name = "[{index}] имя \"{0}\" - не валидно")
    @ValueSource(strings = {
        "Petr123",
        "<script>",
        "    ",
        "Vasa!",
        "SoLongNamewhichMoreThenFiftyCharsSoIsFailThisAndPoint"
    })
    void nameIsInvalid(String name){
        assertFalse(Validator.isNameValid(name));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void nameNullOrEmptyIsInvalid(String name){
        assertFalse(Validator.isNameValid(name));
    }

    @ParameterizedTest(name = "[{index}] email \"{0}\" — валиден")
    @ValueSource(strings = {
            "Alex@test.ru",
            "Alex.Klimanov@mail.example.com",
            "user+tag@domain.io",
            "a_b@sub.domain.org"
    })
    void emailIsValid(String email){
        assertTrue(Validator.isEmailValid(email));
    }

    @ParameterizedTest(name = "[{index}] email \"{0}\" — невалиден")
    @ValueSource(strings = {
            "user@",
            "@domain.com",
            "user@domain",
            "user@@domain.com",
            "user domain.com",
            "user@domain.c",
            "   "
    })
    void emailIsInvalid(String email){
        assertFalse(Validator.isEmailValid(email));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void emailNullOrEmptyIsInvalid(String email){
        assertFalse(Validator.isEmailValid(email));
    }

    @ParameterizedTest(name = "[{index}] возраст {0} — валиден")
    @ValueSource(ints = {1, 5, 30, 120})
    void ageIsValid(int age){
        assertTrue(Validator.isAgeValid(age));
    }

    @ParameterizedTest(name = "[{index}] возраст {0} — невалиден")
    @ValueSource(ints = {0, -1, 121, 1000})
    void ageIsInvalid(int age){
        assertFalse(Validator.isAgeValid(age));
    }
}
