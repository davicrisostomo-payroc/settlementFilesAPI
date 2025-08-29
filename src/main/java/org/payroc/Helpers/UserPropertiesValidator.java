package org.payroc.Helpers;

import org.payroc.Models.Role;
import org.mindrot.jbcrypt.BCrypt;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UserPropertiesValidator {
    public static String getHashedPass(String password){
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    public static boolean isUsernameValid(String userName){
        String regex = "^[a-zA-Z0-9]{8,16}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(userName);
        return matcher.matches();
    }
    public static boolean isPasswordValid(String password){
        if (password == null) return false;
        String regex = "^(?=.*[A-Z])(?=.*[!@#$%^&*()_+=-]).{8,16}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(password);
        return matcher.matches();
    }
    public static boolean isRoleValid(String role){
        return Role.getRole(role) != null;
    }
    public static boolean validatePassword(String pass, String hashedPass){
        return BCrypt.checkpw(pass, hashedPass);
    }
    public static boolean canConvertToInteger(String idValue){
        try{
            Integer.parseInt(idValue);
        }catch(NumberFormatException e){
            return false;
        }
        return true;
    }
}
