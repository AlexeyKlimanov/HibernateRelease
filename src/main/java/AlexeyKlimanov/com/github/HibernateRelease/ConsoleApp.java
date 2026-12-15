package AlexeyKlimanov.com.github.HibernateRelease;

import java.util.Scanner;
import java.util.function.Predicate;

import AlexeyKlimanov.com.github.HibernateRelease.dao.UserDao;
import AlexeyKlimanov.com.github.HibernateRelease.entity.User;
import AlexeyKlimanov.com.github.HibernateRelease.exception.DataAccessException;
import AlexeyKlimanov.com.github.HibernateRelease.validator.Validator;

public class ConsoleApp{
    private final UserDao userDao;

    public ConsoleApp(UserDao userDao){
        this.userDao = userDao;
    }

    public void run(){
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while(running){
            printMenu();
            String choice = scanner.nextLine().trim();
            try{
                switch(choice){
                    case "1" -> create(scanner);
                    case "2" -> findById(scanner);
                    case "3" -> findByName(scanner);
                    case "4" -> listAll();
                    case "5" -> update(scanner);
                    case "6" -> delete(scanner);
                    case "0" -> running = false;
                    default -> System.out.println("Неизвестная команда: " + choice);
                }
            }catch(DataAccessException e){
                System.err.println("Ошибка базы данных: " + e.getMessage());
            }
        }
        System.out.println("Выход. Пока!");
    }

    private void printMenu(){
        System.out.println("""

                ===== Меню =====
                1 - создать пользователя
                2 - найти по id
                3 - найти по имени
                4 - показать всех
                5 - обновить
                6 - удалить
                0 - выход
                Выбор:""");
    }

    private void create(Scanner scanner){
        String name = readNonEmpty(scanner, "Имя: ");
        System.out.print("Почта: ");
        String email = scanner.nextLine().trim();
        Integer age = readAgeValue(scanner, "Возраст (можно пропустить — Enter): ");

        User saved = userDao.save(
            User.builder()
                .name(name)
                .email(email.isEmpty() ? null : email)
                .age(age)
                .build()
        );
        System.out.println("Создан пользователь с id: " + saved.getId());
    }

    private void findById(Scanner scanner){
        Long id = readId(scanner);
        userDao.findById(id).ifPresentOrElse(
            ConsoleApp::userOut,
            () -> System.out.println("Пользователь с id=" + id + " не найден!")
        );
    }

    private void findByName(Scanner scanner){
        String name = readNonEmpty(scanner, "Введите имя: ");
        var users = userDao.findByName(name);
        if(users.isEmpty()){
            System.out.println("В базе данных не найдено таких имен!");
        } else{
            users.forEach(ConsoleApp::userOut);
        }
    }

    private void listAll(){
        var users = userDao.findAll();
        if(users.isEmpty()){
            System.out.println("В базе данных пусто!");
        } else{
            users.forEach(ConsoleApp::userOut);
        }
    }

    private void update(Scanner scanner){
        Long id = readId(scanner);
        userDao.findById(id).ifPresentOrElse(user -> {
            System.out.println("Оставьте поле пустым, чтобы не менять значение.");
            String newName = readValidatedInput(
                scanner, "Новое имя", user.getName(), Validator::isNameValid,
                "Имя не может быть пустым, длиннее 50 символов или содержать недопустимые символы."
            );
            if (!newName.equals(user.getName())) user.setName(newName);

            String newEmail = readValidatedInput(
                scanner, "Новая почта", user.getEmail(), Validator::isEmailValid,
                "Некорректный формат почты."
            );
            if (!newEmail.equals(user.getEmail())) user.setEmail(newEmail);

            Integer age = readAgeValue(scanner, "Новый возраст [" + user.getAge() + "]: ");
            if(age != null){
                user.setAge(age);
            }

            userDao.update(user);
            System.out.println("Обновлено:");
            userOut(user);
        }, () -> System.out.println("Пользователь с id=" + id + " не найден!"));
    }

    private void delete(Scanner scanner){
        Long id = readId(scanner);
        userDao.findById(id).ifPresentOrElse(user -> {
            userDao.delete(user);
            System.out.println("Удален пользователь с id = " + id);
        }, () -> System.out.println("Пользователь с id = " + id + " не найден!"));
    }

    private Long readId(Scanner scanner){
        while(true){
            System.out.println("Введите id:");
            String line = scanner.nextLine().trim();
            try{
                return Long.parseLong(line);
            }catch(NumberFormatException e){
                System.err.println("Это не число, попробуйте снова");
            }
        }
    }

    private String readValidatedInput(Scanner scanner, String prompt, String currentValue, Predicate<String> validator, String errorMessage) {
        while(true){
            System.out.print(prompt + " [" + currentValue + "]: ");
            String input = scanner.nextLine().trim();
            if(input.isEmpty()) return currentValue;

            if(validator.test(input)){
                return input;
            }
            System.out.println("Ошибка: " + errorMessage);
            System.out.println("Попробуйте ещё раз.");
        }
    }

    private Integer readAgeValue(Scanner scanner, String message) {
        while(true){
            System.out.print(message);
            String ageLine = scanner.nextLine().trim();

            if(ageLine.isEmpty()){
                return null;
            }
            
            try{
                int age = Integer.parseInt(ageLine);
                if(Validator.isAgeValid(age)){
                    return age;
                }
                System.out.println("Возраст вне диапазона [1, 120], оставлено старое значение");
            } catch(NumberFormatException e){
                System.out.println("Возраст не распознан, оставлено старое значение");
            }
        }
    }


    private String readNonEmpty(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Значение не может быть пустым");
        }
    }

    private static void userOut(User user) {
        System.out.println("Пользователь:" +
                "\n  id: " + user.getId() +
                "\n  имя: " + user.getName() +
                "\n  почта: " + user.getEmail() +
                "\n  возраст: " + user.getAge() +
                "\n  дата создания: " + user.getCreatedAt());
    }
}
