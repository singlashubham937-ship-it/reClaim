package com.reclaim.service;

import com.reclaim.model.User;
import com.reclaim.repository.UserRepository;
import java.util.ArrayList;

public class UserService {
    private UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getUserById(int userId) {
        User user = userRepository.getUserById(userId);
        if (user == null) System.out.println("No user found with ID: " + userId);
        return user;
    }

    public User getUserByEmail(String email) { return userRepository.findUserByEmail(email); }
    public ArrayList<User> getAllUsers() { return userRepository.getAllUsers(); }

    public boolean removeUser(int userId) {
        boolean removed = userRepository.removeUser(userId);
        if (removed) System.out.println("User with ID " + userId + " removed successfully.");
        else System.out.println("User with ID " + userId + " not found.");
        return removed;
    }
}
