package controller;

import db.DatabaseManager;
import model.Account;
import model.DynamicArray;

public class AccountManager {
    private static final int MIN_PASSWORD_LENGTH = 4;

    private final DatabaseManager databaseManager;
    private final DynamicArray<Account> accounts;
    private Account currentAccount = null;

    public enum AuthResult {
        OK, INVALID_USERNAME, USERNAME_TAKEN, WEAK_PASSWORD, INVALID_DISPLAY_NAME, WRONG_CREDENTIALS
    }

    public AccountManager() {
        this(new DatabaseManager());
    }

    public AccountManager(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
        this.accounts = databaseManager.loadAllAccounts();
    }

    public AuthResult register(String username, String password, String displayName) {
        if (!isValidUsername(username)) {
            return AuthResult.INVALID_USERNAME;
        }
        if (findByUsername(username) != null) {
            return AuthResult.USERNAME_TAKEN;
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            return AuthResult.WEAK_PASSWORD;
        }
        if (displayName == null || displayName.trim().isEmpty()) {
            return AuthResult.INVALID_DISPLAY_NAME;
        }
        Account created = new Account(username, password, displayName.trim());
        accounts.add(created);
        databaseManager.insertAccount(created);
        return AuthResult.OK;
    }

    private boolean isValidUsername(String username) {
        if (username == null || username.isEmpty()) {
            return false;
        }
        for (int i = 0; i < username.length(); i++) {
            if (Character.isWhitespace(username.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public AuthResult login(String username, String password) {
        Account account = verifyAccount(username, password);
        if (account == null) {
            return AuthResult.WRONG_CREDENTIALS;
        }
        currentAccount = account;
        return AuthResult.OK;
    }

    public Account verifyAccount(String username, String password) {
        Account account = findByUsername(username);
        if (account == null || password == null || !account.getPassword().equals(password)) {
            return null;
        }
        return account;
    }

    public void logout() {
        currentAccount = null;
    }

    public Account findByUsername(String username) {
        if (username == null) {
            return null;
        }
        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).getUsername().equals(username)) {
                return accounts.get(i);
            }
        }
        return null;
    }

    public void recordGameStats(Account account, int scoreEarned, boolean won) {
        if (account == null) {
            return;
        }
        account.setGamesPlayed(account.getGamesPlayed() + 1);
        account.setTotalScore(account.getTotalScore() + scoreEarned);
        if (won) {
            account.setWins(account.getWins() + 1);
        }
        databaseManager.updateAccount(account);
    }

    public boolean isLoggedIn() { return currentAccount != null; }
    public Account getCurrentAccount() { return currentAccount; }
    public DynamicArray<Account> getAccounts() { return accounts; }
    public DatabaseManager getDatabaseManager() { return databaseManager; }
}
