package cn.agri;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.*;
import java.util.Base64;
public class Passwords {
    public static String hash(String password) {
        byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt)+":"+derive(password,salt);
    }
    private static String derive(String password,byte[] salt) {
        try{return Base64.getEncoder().encodeToString(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(new PBEKeySpec(password.toCharArray(),salt,120000,256)).getEncoded());}
        catch(Exception e){throw new IllegalStateException(e);}
    }
    public static boolean matches(String password,String stored) {
        String[] p=stored.split(":");
        return MessageDigest.isEqual(derive(password,Base64.getDecoder().decode(p[0])).getBytes(java.nio.charset.StandardCharsets.UTF_8),p[1].getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
