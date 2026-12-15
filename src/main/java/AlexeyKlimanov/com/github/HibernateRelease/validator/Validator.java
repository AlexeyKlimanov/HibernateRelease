package AlexeyKlimanov.com.github.HibernateRelease.validator;

public final class Validator {
    private Validator(){}
    
    public static boolean isNameValid(String name) {
        if (name == null || name.isBlank()) return false;
        if (name.length() > 50) return false;
        return name.matches("^[A-Za-zA-Яа-яЁё\\s'-]+$");
    }

    public static boolean isEmailValid(String email) {
        if (email == null || email.isBlank() || email.length() > 254) return false;
        String regex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(regex);
    }
    
    public static boolean isAgeValid(int age){
        return age > 0 && age <= 120;
    }
}
