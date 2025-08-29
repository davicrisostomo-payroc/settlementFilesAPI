package org.payroc.Models;

public enum Role {
    ADMIN("ADMIN"),
    USER("USER");

    private final String userRole;

    private Role(String userRole){
        this.userRole = userRole;
    }
    public static Role getRole(String role){
        if ("admin".equalsIgnoreCase(role)) return ADMIN;
        if ("user".equalsIgnoreCase(role)) return USER;
        else return null;
    }
    @Override
    public String toString(){
        return this.userRole;
    }
}
