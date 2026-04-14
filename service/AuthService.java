package com.inventory.service;

import com.inventory.data.DataStore;
import com.inventory.model.User;

public class AuthService {
    private static AuthService instance;
    private User currentUser;

    private AuthService() {}

    public static AuthService getInstance() {
        if (instance == null) instance = new AuthService();
        return instance;
    }

    public boolean login(String username, String password) {
        if (DataStore.getInstance().validateLogin(username, password)) {
            currentUser = DataStore.getInstance().findUser(username);
            return true;
        }
        return false;
    }

    public void logout() { currentUser = null; }

    public User getCurrentUser() { return currentUser; }

    public boolean isAdmin() { return currentUser != null && currentUser.isAdmin(); }

    public boolean verifyAdminPassword(String password) {
        User admin = DataStore.getInstance().getUsers().stream()
                .filter(User::isAdmin).findFirst().orElse(null);
        if (admin == null) return false;
        return admin.getPasswordHash().equals(DataStore.hashPassword(password));
    }
}
