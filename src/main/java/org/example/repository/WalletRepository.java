package org.example.repository;

import org.example.model.Wallet;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Репозиторий для хранения кошельков пользователей.
 * Использует ConcurrentHashMap для потокобезопасного хранения данных в памяти.
 */
public class WalletRepository {
    private final Map<String, Wallet> wallets = new ConcurrentHashMap<>();

    /**
     * Сохраняет кошелек в репозитории.
     * 
     * @param wallet кошелек для сохранения
     */
    public void save(Wallet wallet) {
        wallets.put(wallet.getUsername(), wallet);
    }

    /**
     * Находит кошелек по имени пользователя.
     * 
     * @param username имя пользователя
     * @return Optional с кошельком, если найден
     */
    public Optional<Wallet> findByUsername(String username) {
        return Optional.ofNullable(wallets.get(username));
    }

    /**
     * Создает новый кошелек для пользователя, если его еще нет.
     * 
     * @param username имя пользователя
     * @return кошелек пользователя
     */
    public Wallet getOrCreate(String username) {
        return wallets.computeIfAbsent(username, Wallet::new);
    }

    /**
     * Проверяет существование кошелька для пользователя.
     * 
     * @param username имя пользователя
     * @return true, если кошелек существует
     */
    public boolean existsByUsername(String username) {
        return wallets.containsKey(username);
    }

    /**
     * Возвращает все кошельки.
     * 
     * @return карта всех кошельков
     */
    public Map<String, Wallet> findAll() {
        return new ConcurrentHashMap<>(wallets);
    }
}

