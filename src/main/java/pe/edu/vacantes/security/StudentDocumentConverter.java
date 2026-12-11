package pe.edu.vacantes.security;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Arrays;
@Converter
public class StudentDocumentConverter implements AttributeConverter<String,String> {
    private static final byte[] KEY = loadKey();
    private static byte[] loadKey() {
        String configured=System.getProperty("APP_DATA_KEY",System.getenv("APP_DATA_KEY"));
        if(configured!=null && !configured.isBlank()) try { byte[] decoded=Base64.getDecoder().decode(configured); if(decoded.length==32)return decoded; } catch(IllegalArgumentException ignored) { }
        return Arrays.copyOf("vacantes-local-data-key-change-me".getBytes(StandardCharsets.UTF_8),32);
    }
    private static final SecureRandom RANDOM = new SecureRandom();
    public String convertToDatabaseColumn(String value) {
        if (value == null) return null;
        try { byte[] iv=new byte[12]; RANDOM.nextBytes(iv); Cipher c=Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.ENCRYPT_MODE,new SecretKeySpec(KEY,"AES"),new GCMParameterSpec(128,iv)); return Base64.getEncoder().encodeToString(iv)+":"+Base64.getEncoder().encodeToString(c.doFinal(value.getBytes(StandardCharsets.UTF_8))); }
        catch (Exception e) { throw new IllegalStateException("No se pudo proteger el documento.",e); }
    }
    public String convertToEntityAttribute(String value) {
        if (value == null || value.isBlank()) return value;
        try { String[] p=value.split(":",2); if(p.length!=2) return value; byte[] iv=Base64.getDecoder().decode(p[0]); Cipher c=Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.DECRYPT_MODE,new SecretKeySpec(KEY,"AES"),new GCMParameterSpec(128,iv)); return new String(c.doFinal(Base64.getDecoder().decode(p[1])),StandardCharsets.UTF_8); }
        catch (Exception e) { return "[documento protegido]"; }
    }
}
