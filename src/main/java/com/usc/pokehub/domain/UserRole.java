package com.usc.pokehub.domain;

public enum UserRole {

    USER;

    public String asAuthority() {
        return "ROLE_" + name();
    }
}
