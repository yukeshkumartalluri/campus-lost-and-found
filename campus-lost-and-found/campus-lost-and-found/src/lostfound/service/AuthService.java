package lostfound.service;

import lostfound.db.DataStore;
import lostfound.exceptions.AuthenticationException;
import lostfound.exceptions.DatabaseException;
import lostfound.exceptions.DuplicateUserException;
import lostfound.exceptions.InvalidInputException;
import lostfound.model.Student;
import lostfound.model.User;
import lostfound.util.ActivityLogger;
import lostfound.util.PasswordUtil;
import lostfound.util.Validator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Handles login and student registration. */
public class AuthService {

    private final DataStore store;

    public AuthService(DataStore store) {
        this.store = store;
    }

    public User login(String email, String password)
            throws AuthenticationException, DatabaseException {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new AuthenticationException("Please enter your e-mail and password.");
        }
        User user = store.findUserByEmail(email.trim());
        if (user == null || !PasswordUtil.verify(password, user.getPasswordHash())) {
            ActivityLogger.get().log(email.trim(), "FAILED LOGIN");
            // same message for both cases so attackers cannot guess valid e-mails
            throw new AuthenticationException("Incorrect e-mail or password.");
        }
        ActivityLogger.get().log(user.getEmail(), "Logged in as " + user.getRole());
        return user;
    }

    public Student registerStudent(String name, String email, String phone,
                                   String rollNo, String password, String confirm)
            throws InvalidInputException, DatabaseException {
        String n = Validator.requireText("Full name", name, 3, 50);
        String e = Validator.requireEmail(email);
        String p = Validator.requirePhone(phone);
        String r = Validator.requireText("Roll number", rollNo, 4, 20).toUpperCase();
        Validator.requirePassword(password);
        if (!password.equals(confirm)) {
            throw new InvalidInputException("Confirm password", "does not match");
        }
        if (store.findUserByEmail(e) != null) {
            throw new DuplicateUserException(e);    // unchecked exception
        }
        Student s = new Student(IdGenerator.next("USR", store.findAllUsers()), n, e,
                PasswordUtil.hash(password), p, r);
        store.insertUser(s);
        ActivityLogger.get().log(e, "Registered new student account " + s.getId());
        return s;
    }

    public List<User> getAllUsers() throws DatabaseException {
        return store.findAllUsers();
    }

    /** id -> name lookup used by the tables. */
    public Map<String, String> getUserNames() throws DatabaseException {
        Map<String, String> map = new HashMap<>();
        for (User u : store.findAllUsers()) {
            map.put(u.getId(), u.getName());
        }
        return map;
    }
}
