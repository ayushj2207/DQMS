package model;

public record User(int id, String username, String passwordHash, Role role, String fullName) { }
