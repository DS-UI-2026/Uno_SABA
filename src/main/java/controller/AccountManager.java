package controller;

import model.Account;
import model.DynamicArray;

public class AccountManager {
    private static final int MIN_PASSWORD_LENGTH = 4;

    private final DynamicArray<Account> accounts = new DynamicArray<>();
    private Account currentAccount = null;

    public enum AuthResult {
        OK, INVALID_USERNAME, USERNAME_TAKEN, WEAK_PASSWORD, INVALID_DISPLAY_NAME, WRONG_CREDENTIALS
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
        accounts.add(new Account(username, password, displayName.trim()));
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
        Account account = findByUsername(username);
        if (account == null || !account.getPassword().equals(password)) {
            return AuthResult.WRONG_CREDENTIALS;
        }
        currentAccount = account;
        return AuthResult.OK;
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

    public boolean isLoggedIn() { return currentAccount != null; }
    public Account getCurrentAccount() { return currentAccount; }
    public DynamicArray<Account> getAccounts() { return accounts; }
}