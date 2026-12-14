package com.reclaim.service;

import com.reclaim.model.Admin;
import com.reclaim.model.Finder;
import com.reclaim.model.Student;
import com.reclaim.model.User;
import com.reclaim.repository.UserRepository;
import com.reclaim.util.IdGenerator;

public class AuthService {
    private UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean registerStudent(String name, String email, String phone, String password) {
        if (name == null || name.trim().isEmpty()) { System.out.println("Name cannot be empty."); return false; }
        if (email == null || !email.contains("@")) { System.out.println("Invalid email address."); return false; }
        if (password == null || password.trim().isEmpty()) { System.out.println("Password cannot be empty."); return false; }
        if (userRepository.findUserByEmail(email) != null) { System.out.println("Email is already registered."); return false; }

        int userId = IdGenerator.nextUserId();
        Student student = new Student(userId, name, email, phone, password);
        boolean added = userRepository.addUser(student);
        if (added) System.out.println("Student registered successfully! ID: " + student.getUserId() + ", Name: " + name);
        return added;
    }

    public boolean registerFinder(String name, String email, String phone, String password) {
        if (name == null || name.trim().isEmpty()) { System.out.println("Name cannot be empty."); return false; }
        if (email == null || !email.contains("@")) { System.out.println("Invalid email address."); return false; }
        if (password == null || password.trim().isEmpty()) { System.out.println("Password cannot be empty."); return false; }
        if (userRepository.findUserByEmail(email) != null) { System.out.println("Email is already registered."); return false; }

        int userId = IdGenerator.nextUserId();
        Finder finder = new Finder(userId, name, email, phone, password);
        boolean added = userRepository.addUser(finder);
        if (added) System.out.println("Finder registered successfully! ID: " + finder.getUserId() + ", Name: " + name);
        return added;
    }

    public User login(String email, String password) {
        if (email == null || password == null) { System.out.println("Email or password cannot be null."); return null; }
        User user = userRepository.findUserByEmail(email);
        if (user == null) { System.out.println("No account found with this email."); return null; }
        if (!user.getPassword().equals(password)) { System.out.println("Incorrect password."); return null; }
        System.out.println("Login successful! Welcome, " + user.getName() + " (" + user.getUserType() + ")");
        return user;
    }

    public boolean isEmailRegistered(String email) {
        return userRepository.findUserByEmail(email) != null;
    }

    public User findUserByEmail(String email) {
        return userRepository.findUserByEmail(email);
    }

    public void seedAdmin(UserRepository repo) {
        if (repo.findUserByEmail("admin@reclaim.com") == null) {
            Admin admin = new Admin(0, "Admin", "admin@reclaim.com", "0000000000", "admin123");
            repo.addUser(admin);
        }
    }
}
