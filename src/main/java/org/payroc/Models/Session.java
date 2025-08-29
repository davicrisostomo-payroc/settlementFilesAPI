package org.payroc.Models;

//import org.payroc.Models.User;

import java.util.Date;
import java.util.UUID;

public class Session {
    private final String sessionId;
    private Date expirationTime;
    private final User user;

    private Session(User user) {
        this.sessionId = UUID.randomUUID().toString();
        this.expirationTime = new Date(new Date().getTime() + 21600000);
        this.user = user;
    }
    public String getSessionId(){
        return this.sessionId;
    }
    public User getUser(){
        return this.user;
    }
    public boolean hasSessionExpired() {
        return new Date().after(this.expirationTime);
    }
    public void extendExpirationTime() {
        this.expirationTime = new Date(new Date().getTime() + 21600000);
    }
    @Override
    public String toString(){
        return "{" +
                "\"sessionId\": \"" + this.sessionId +
                "\", \"user\": \"" + this.user.getName() +
                "\", \"accessLevel\": \"" + this.user.getRole() +
                "\"}";
    }
    public static Session create(User user){
        return new Session(user);
    }
}
