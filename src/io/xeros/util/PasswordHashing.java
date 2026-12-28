package io.xeros.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordHashing {

    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    public static boolean check(String entered, String actual) {
        return BCrypt.checkpw(entered, actual);
    }

    public static boolean isHash(String password) {
        return password != null
                && password.length() == 60
                && password.charAt(0) == '$'
                && password.charAt(1) == '2'
                && (password.charAt(2) == 'a' || password.charAt(2) == 'b' || password.charAt(2) == 'y')
                && password.charAt(3) == '$'
                && Character.isDigit(password.charAt(4))
                && Character.isDigit(password.charAt(5))
                && password.charAt(6) == '$';
    }
}
