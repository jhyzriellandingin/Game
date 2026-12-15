package controller;

import java.io.File;
import java.io.IOException;
import model.Account;
import util.FileHelper;
import util.Json;

/**
 * One JSON file per account in the accounts folder. Passwords are stored as plain text.
 */
public class AccountStore {
    // Set to true by the headless playtest tool so test characters are never written to disk.
    public static boolean disabled = false;

    private static File fileFor(String username) {
        return new File(FileHelper.accountsDir(), username.toLowerCase() + ".json");
    }

    public static boolean validName(String username) {
        return username != null && username.matches("[A-Za-z0-9_-]{3,20}");
    }

    public static boolean exists(String username) {
        return validName(username) && fileFor(username).exists();
    }

    public static Account load(String username) {
        try {
            return Account.fromMap(Json.parseObject(FileHelper.read(fileFor(username))));
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    public static boolean save(Account account) {
        if (disabled) {
            return true;
        }
        try {
            FileHelper.write(fileFor(account.getUsername()), Json.stringify(account.toMap()));
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static Account authenticate(String username, String password) {
        Account account;

        if (!exists(username)) {
            return null;
        }
        account = load(username);
        if (account != null && account.getPassword().equals(password)) {
            return account;
        }
        return null;
    }

    public static Account create(String username, String password) {
        Account account = new Account(username, password);

        save(account);
        return account;
    }
}
