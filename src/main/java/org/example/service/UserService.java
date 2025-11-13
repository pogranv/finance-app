package org.example.service;

import org.example.model.User;
import org.example.repository.UserRepository;
import org.example.util.Validator;

import java.util.Optional;

/**
 * Сервис для управления пользователями и авторизацией.
 */
public class UserService {
    private final UserRepository userRepository;
    private User currentUser;

    /**
     * Создает новый сервис для управления пользователями.
     * 
     * @param userRepository репозиторий для хранения пользователей
     */
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Регистрирует нового пользователя.
     * 
     * @param username логин пользователя
     * @param password пароль пользователя
     * @return true, если регистрация успешна
     * @throws IllegalArgumentException если данные невалидны или пользователь уже существует
     */
    public boolean register(String username, String password) throws IllegalArgumentException {
        if (!Validator.isValidUsername(username)) {
            throw new IllegalArgumentException("Логин должен содержать от 3 до 20 символов (буквы, цифры, подчеркивания)");
        }

        if (!Validator.isValidPassword(password)) {
            throw new IllegalArgumentException("Пароль должен содержать не менее 3 символов");
        }

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Пользователь с таким логином уже существует");
        }

        User user = new User(username, password);
        userRepository.save(user);
        return true;
    }

    /**
     * Авторизует пользователя по логину и паролю.
     * 
     * @param username логин пользователя
     * @param password пароль пользователя
     * @return true, если авторизация успешна
     * @throws IllegalArgumentException если данные невалидны или пользователь не найден
     */
    public boolean login(String username, String password) throws IllegalArgumentException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Логин не может быть пустым");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Пароль не может быть пустым");
        }

        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("Пользователь с таким логином не найден");
        }

        User user = userOpt.get();
        if (!user.getPassword().equals(password)) {
            throw new IllegalArgumentException("Неверный пароль");
        }

        currentUser = user;
        return true;
    }

    /**
     * Выходит из текущей сессии.
     */
    public void logout() {
        currentUser = null;
    }

    /**
     * Возвращает текущего авторизованного пользователя.
     * 
     * @return Optional с текущим пользователем, если авторизован
     */
    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    /**
     * Возвращает текущего авторизованного пользователя или выбрасывает исключение.
     * 
     * @return текущий пользователь
     * @throws IllegalStateException если пользователь не авторизован
     */
    public User getCurrentUserOrThrow() throws IllegalStateException {
        if (currentUser == null) {
            throw new IllegalStateException("Пользователь не авторизован");
        }
        return currentUser;
    }

    /**
     * Проверяет, авторизован ли пользователь.
     * 
     * @return true, если пользователь авторизован
     */
    public boolean isAuthenticated() {
        return currentUser != null;
    }
}

