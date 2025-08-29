package org.payroc.Models;

public class User {

    private Long id;
    private String name;
    private String password;
    private Role role;

    public User(String name, String password, Role role){
        this.setName(name);
        this.setPassword(password);
        this.setRole(role);
    }
    public User(Long id, String name, String password, Role role){
        this.setId(id);
        this.setName(name);
        this.setPassword(password);
        this.setRole(role);
    }
    public void setId(Long id) { this.id = id;}

    public Long getId() {
        return id;
    }

    public void setName(String name){
        this.name = name;
    }
    public String getName(){
        return this.name;
    }
    public void setPassword(String password){
        this.password = password;
    }
    public String getPassword(){
        return this.password;
    }
    public Role getRole() {
        return this.role;
    }
    public void setRole(Role role){
        this.role = role;
    }
}
