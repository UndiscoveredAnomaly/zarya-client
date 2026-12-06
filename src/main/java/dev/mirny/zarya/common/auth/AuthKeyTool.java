package dev.mirny.zarya.common.auth;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Path;

public final class AuthKeyTool {
    private AuthKeyTool() {
    }

    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("usage: AuthKeyTool <private key file> <public key file> [--force]");
            System.exit(2);
        }
        boolean force = args.length > 2 && args[2].equals("--force");
        try {
            AuthKeyFiles.write(Path.of(args[0]), Path.of(args[1]), AuthKeys.generateSigningKeys(), force);
        } catch (FileAlreadyExistsException e) {
            System.err.println("refusing to replace the existing private key " + e.getFile() + " (pass --force)");
            System.exit(1);
        } catch (IOException e) {
            System.err.println("could not write the key files: " + e.getMessage());
            System.exit(1);
        }
        System.out.println("private key: " + args[0]);
        System.out.println("public key:  " + args[1]);
    }
}
