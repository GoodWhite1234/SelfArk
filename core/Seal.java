package selfark;

import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import java.security.*;
import java.util.Arrays;
import static java.nio.charset.StandardCharsets.UTF_8;

final class Seal {
    private static final byte[] HEADER="SelfArk SQLite 1".getBytes(UTF_8);
    static byte[] encrypt(SecretKey key,String json) throws GeneralSecurityException {
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE,key);
        c.updateAAD(HEADER);
        byte[] iv=c.getIV(), data=c.doFinal(json.getBytes(UTF_8));
        if (iv.length!=12) throw new GeneralSecurityException();
        byte[] result=Arrays.copyOf(iv,12+data.length);
        System.arraycopy(data,0,result,12,data.length);
        return result;
    }
    static String decrypt(SecretKey key,byte[] data) throws GeneralSecurityException {
        if (data.length<28) throw new GeneralSecurityException();
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE,key,new GCMParameterSpec(128,data,0,12));
        c.updateAAD(HEADER);
        return new String(c.doFinal(data,12,data.length-12),UTF_8);
    }
}
