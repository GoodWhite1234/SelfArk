package selfark;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.*;
import android.security.keystore.*;
import java.security.KeyStore;
import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.util.*;
import java.util.function.Consumer;
import javax.crypto.*;

final class Vault extends SQLiteOpenHelper {
    private static final String ALIAS="selfark.local.1";
    Vault(Context c) { super(c,"vault.db",null,1); }
    @Override public void onConfigure(SQLiteDatabase db) {
        try(Cursor c=db.rawQuery("PRAGMA secure_delete=ON",null)) {
            if(!c.moveToFirst() || c.getInt(0)!=1) throw new IllegalStateException();
        }
    }
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE vault(part INTEGER PRIMARY KEY, payload BLOB NOT NULL)");
    }
    public void onUpgrade(SQLiteDatabase db,int from,int to) { throw new IllegalStateException(); }
    private SecretKey key(boolean create) throws Exception {
        KeyStore store=KeyStore.getInstance("AndroidKeyStore");
        store.load(null);
        if (store.containsAlias(ALIAS)) return (SecretKey)store.getKey(ALIAS,null);
        if (!create) throw new IllegalStateException();
        KeyGenerator generator=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(ALIAS,
            KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
            .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
        return generator.generateKey();
    }
    private Ark load(SQLiteDatabase db) throws Exception {
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        try(Cursor c=db.rawQuery("SELECT part,payload FROM vault ORDER BY part",null)) {
            int part=0;
            while(c.moveToNext()) {
                if(c.getInt(0)!=part++) throw new IllegalStateException();
                bytes.write(c.getBlob(1));
            }
            if(part==0) return new Ark();
        }
        return Ark.reopen(Seal.decrypt(key(false),bytes.toByteArray()),Instant::now);
    }
    synchronized Ark run(Consumer<Ark> mutation) throws Exception {
        SQLiteDatabase db=getWritableDatabase();
        db.beginTransaction();
        try {
            Ark a=load(db);
            if(mutation!=null) {
                mutation.accept(a);
                String snapshot=a.checkedSnapshot();
                byte[] encrypted=Seal.encrypt(key(true),snapshot);
                db.execSQL("DELETE FROM vault");
                int size=128*1024;
                for(int i=0;i<encrypted.length;i+=size)
                    db.execSQL("INSERT INTO vault VALUES(?,?)",new Object[]{i/size,
                        Arrays.copyOfRange(encrypted,i,Math.min(i+size,encrypted.length))});
            }
            db.setTransactionSuccessful();
            return a;
        } finally { db.endTransaction(); }
    }
}
