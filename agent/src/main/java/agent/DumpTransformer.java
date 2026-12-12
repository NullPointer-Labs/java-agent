package agent;

import java.io.IOException;
import java.lang.instrument.ClassFileTransformer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.ProtectionDomain;

public class DumpTransformer implements ClassFileTransformer {

    private final String target;
    private final Path dumpDir;

    public DumpTransformer(String target, String dumpDir) {
        this.target = target;
        this.dumpDir = Path.of(dumpDir);
    }

    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined,
                            ProtectionDomain protectionDomain, byte[] classfileBuffer) {
        if (!className.equals(target)) {
            return null;
        }
        try {
            Path file = dumpDir.resolve(className + ".class");
            Files.createDirectories(file.getParent());
            Files.write(file, classfileBuffer);
            System.out.println("[agent] dumped " + className + " (" + classfileBuffer.length + " bytes)");
        } catch (IOException e) {
            System.out.println("[agent] dump failed: " + e.getMessage());
        }
        return null;
    }
}
