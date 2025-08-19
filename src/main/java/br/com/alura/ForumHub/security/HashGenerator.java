package br.com.alura.ForumHub.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class HashGenerator {
    public static void main(String[] args) {
        var encoder = new BCryptPasswordEncoder();
        var raw = "156723"; // defina sua senha aqui
        var hash = encoder.encode(raw);
        System.out.println(hash);
    }
}