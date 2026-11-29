package com.nibm.mothercare.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        String password = "Mother@123";

        String hash = encoder.encode(password);

        System.out.println("Generated Hash: " + hash);
        System.out.println("Match: " +
                encoder.matches(password, hash));
    }
}