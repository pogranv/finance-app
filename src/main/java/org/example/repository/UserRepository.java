package org.example.repository;

import org.example.model.User;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Репозиторий для хранения пользователей.
 * Использует ConcurrentHashMap для потокобезопасного хранения данных в памяти.
 */
public class UserRepository {
    private final Map<String, User> users = new ConcurrentHashMap<>();

    /**
     * Сохраняет пользователя в репозитории.
     * 
     * @param user пользователь для сохранения
     */
    public void save(User user) {
        users.put(user.getUsername(), user);
    }

    /**
     * Находит пользователя по логину.
     * 
     * @param username логин пользователя
     * @return Optional с пользователем, если найден
     */
    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(users.get(username));
    }

    /**
     * Проверяет существование пользователя с указанным логином.
     * 
     * @param username логин для проверки
     * @return true, если пользователь существует
     */
    public boolean existsByUsername(String username) {
        return users.containsKey(username);
    }

    /**
     * Возвращает всех пользователей.
     * 
     * @return карта всех пользователей
     */
    public Map<String, User> findAll() {
        return new ConcurrentHashMap<>(users);
    }
}

