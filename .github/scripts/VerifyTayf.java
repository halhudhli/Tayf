import com.android.apksig.ApkVerifier;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
public class VerifyTayf {
  public static void main(String[] args) throws Exception {
    ApkVerifier.Result result = new ApkVerifier.Builder(new File(args[0])).build().verify();
    if (!result.isVerified()) throw new IllegalStateException("APK cryptographic verification failed: " + result.getErrors());
    String expected = Files.readString(Path.of(args[1])).trim();
    if (result.getSignerCertificates().size() != 1) throw new IllegalStateException("Expected one signing certificate");
    String actual = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(result.getSignerCertificates().get(0).getEncoded()));
    System.out.println("Actual public certificate SHA-256: " + actual);
    if (!actual.equals(expected)) throw new IllegalStateException("APK signing certificate does not match permanent Tayf key");
    System.out.println("PASS: APK cryptographic signature and permanent certificate identity verified.");
  }
}
