package org.example.service;

import org.example.model.*;
import org.example.repository.WalletRepository;
import org.example.util.FileManager;

import java.util.Optional;

/**
 * Сервис для управления кошельками пользователей.
 */
public class WalletService {
    private final WalletRepository walletRepository;
    private final FileManager fileManager;

    /**
     * Создает новый сервис для управления кошельками.
     * 
     * @param walletRepository репозиторий для хранения кошельков
     * @param fileManager менеджер для работы с файлами
     */
    public WalletService(WalletRepository walletRepository, FileManager fileManager) {
        this.walletRepository = walletRepository;
        this.fileManager = fileManager;
    }

    /**
     * Получает или создает кошелек для пользователя.
     * При создании пытается загрузить данные из файла.
     * 
     * @param username имя пользователя
     * @return кошелек пользователя
     */
    public Wallet getOrCreateWallet(String username) {
        Wallet wallet = walletRepository.getOrCreate(username);
        
        // Пытаемся загрузить данные из файла, если кошелек только что создан
        if (wallet.getTransactions().isEmpty() && wallet.getCategories().isEmpty()) {
            Optional<Wallet> loadedWalletOpt = fileManager.loadWallet(username);
            if (loadedWalletOpt.isPresent()) {
                Wallet loadedWallet = loadedWalletOpt.get();
                // Копируем данные из загруженного кошелька
                for (Transaction t : loadedWallet.getTransactions()) {
                    wallet.addTransaction(t);
                }
                for (Category c : loadedWallet.getCategories()) {
                    wallet.addCategory(c);
                }
                for (Budget b : loadedWallet.getBudgets()) {
                    wallet.addOrUpdateBudget(b);
                }
            }
        }
        
        return wallet;
    }

    /**
     * Сохраняет кошелек пользователя в файл.
     * 
     * @param username имя пользователя
     */
    public void saveWallet(String username) {
        Optional<Wallet> walletOpt = walletRepository.findByUsername(username);
        if (walletOpt.isPresent()) {
            fileManager.saveWallet(walletOpt.get());
        }
    }

    /**
     * Получает кошелек пользователя.
     * 
     * @param username имя пользователя
     * @return Optional с кошельком, если найден
     */
    public Optional<Wallet> getWallet(String username) {
        return walletRepository.findByUsername(username);
    }
}

