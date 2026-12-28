package shop.user;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.ParseException;

/** The token signing key: generated on first start, kept on a volume, never committed. */
final class SigningKey {

  private SigningKey() {}

  static RSAKey loadOrCreate(Path file) throws IOException, JOSEException, ParseException {
    if (Files.notExists(file)) {
      var directory = file.toAbsolutePath().getParent();
      Files.createDirectories(directory);
      var draft = Files.createTempFile(directory, "jwt", ".tmp");
      Files.writeString(draft, new RSAKeyGenerator(2048).generate().toJSONString());
      try {
        // Fails if another copy got there first, in which case its key is used.
        Files.createLink(file, draft);
      } catch (FileAlreadyExistsException ignored) {
        // Use the existing key.
      } finally {
        Files.delete(draft);
      }
    }
    return RSAKey.parse(Files.readString(file));
  }
}
