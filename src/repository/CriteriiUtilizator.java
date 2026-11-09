package repository;

import domain.User;
import java.util.function.Predicate;

public class CriteriiUtilizator {
    public static Predicate<User> cuNumeLung() {
        return u -> u.getLastName().length() > 5;
    }

    public static Predicate<User> cuPrenume(String prenume) {
        return u -> u.getFirstName().equalsIgnoreCase(prenume);
    }

    public static Predicate<User> incepeCu(String prefix) {
        return u -> u.getFirstName().startsWith(prefix) || u.getLastName().startsWith(prefix);
    }
}