
package com.minigit;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class ObjectStore {

    // Store normal files as blobs
    public static String store(Path repositoryDir, byte[] content)
            throws IOException, NoSuchAlgorithmException {

        return store(repositoryDir, "blob", content);
    }

    // Store any object type
    public static String store(Path repositoryDir, String type, byte[] content)
            throws IOException, NoSuchAlgorithmException {

        MessageDigest digest = MessageDigest.getInstance("SHA-1");

        String header = type + " " + content.length + "\0";

        digest.update(header.getBytes(StandardCharsets.UTF_8));
        digest.update(content);

        String hash = HexFormat.of().formatHex(digest.digest());

        Path objectPath = repositoryDir
                .resolve("objects")
                .resolve(hash);

        if (!Files.exists(objectPath)) {
            Files.write(objectPath, content);
        }

        return hash;
    }
}
