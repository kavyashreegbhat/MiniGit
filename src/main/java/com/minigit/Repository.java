
package com.minigit;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;



public class Repository {
private static final String DELETED = "__MINIGIT_DELETED__";

private static String getParentHash(Path repo, String commitHash)
        throws IOException {

    if (commitHash.isEmpty()) return "";

    String content = Files.readString(
            repo.resolve("objects").resolve(commitHash));

    for (String line : content.split("\n")) {
        if (line.startsWith("parent ")) {
            return line.substring(7).trim();
        }
    }
    return "";
}
private static String findMergeBase(
        Path repo, String currentHash, String targetHash)
        throws IOException {

    Set<String> ancestors = new HashSet<>();

    String hash = currentHash;

    while (!hash.isEmpty()) {
        ancestors.add(hash);
        hash = getParentHash(repo, hash);
    }

    hash = targetHash;

    while (!hash.isEmpty()) {
        if (ancestors.contains(hash)) {
            return hash;
        }
        hash = getParentHash(repo, hash);
    }

    return "";
}

// public static void merge(String branchName) {
//     try {
//         Path root = Path.of("").toAbsolutePath().normalize();
//         Path repo = root.resolve(".minigit");

//         if (!branchName.matches("[a-zA-Z0-9_-]+")) {
//             System.out.println("Invalid branch name!");
//             return;
//         }

//         String head = Files.readString(repo.resolve("HEAD")).trim();
//         Path currentBranch = repo.resolve(head.substring(5));
//         Path targetBranch = repo.resolve("refs/heads").resolve(branchName);

//         if (!Files.exists(targetBranch)) {
//             System.out.println("Branch not found!");
//             return;
//         }

//         String currentHash = Files.readString(currentBranch).trim();
//         String targetHash = Files.readString(targetBranch).trim();

//         if (currentHash.equals(targetHash)) {
//             System.out.println("Already up to date.");
//             return;
//         }

//         Properties index = new Properties();
//         try (InputStream in = Files.newInputStream(repo.resolve("index"))) {
//             index.load(in);
//         }

//         if (!index.isEmpty()) {
//             System.out.println("Commit or discard staged changes first!");
//             return;
//         }

//         TreeMap<String, String> current =
//                 loadSnapshot(repo, currentHash);

//         TreeMap<String, String> target =
//                 loadSnapshot(repo, targetHash);

//         // Ensure current working tree is clean.
//         for (var entry : current.entrySet()) {
//             Path file = root.resolve(entry.getKey()).normalize();

//             if (!file.startsWith(root) || file.startsWith(repo)
//                     || !Files.isRegularFile(file)
//                     || !calculateBlobHash(Files.readAllBytes(file))
//                             .equals(entry.getValue())) {
//                 System.out.println("Uncommitted changes detected!");
//                 return;
//             }
//         }

//         // Check whether target branch descends from current branch.
//         String ancestor = targetHash;
//         boolean fastForward = false;

//         while (!ancestor.isEmpty()) {
//             if (ancestor.equals(currentHash)) {
//                 fastForward = true;
//                 break;
//             }
//             ancestor = getParentHash(repo, ancestor);
//         }

//         if (!fastForward) {
//             String check = currentHash;

//             while (!check.isEmpty()) {
//                 if (check.equals(targetHash)) {
//                     System.out.println("Already up to date.");
//                     return;
//                 }
//                 check = getParentHash(repo, check);
//             }

//             System.out.println(
//                     "Branches have diverged. Merge not supported yet.");
//             return;
//         }

//         // Protect untracked files.
//         for (String fileName : target.keySet()) {
//             Path file = root.resolve(fileName).normalize();

//             if (!file.startsWith(root) || file.startsWith(repo)) {
//                 System.out.println("Invalid target path!");
//                 return;
//             }

//             if (!current.containsKey(fileName) && Files.exists(file)) {
//                 System.out.println(
//                         "Untracked file would be overwritten: " + fileName);
//                 return;
//             }
//         }

//         // Update working directory.
//         for (String fileName : current.keySet()) {
//             if (!target.containsKey(fileName)) {
//                 Files.deleteIfExists(root.resolve(fileName).normalize());
//             }
//         }

//         for (var entry : target.entrySet()) {
//             byte[] data = Files.readAllBytes(
//                     repo.resolve("objects").resolve(entry.getValue()));

//             Path file = root.resolve(entry.getKey()).normalize();
//             Files.createDirectories(file.getParent());
//             Files.write(file, data);
//         }

//         // Move current branch pointer forward.
//         Files.writeString(currentBranch, targetHash);

//         System.out.println("Fast-forward merge successful!");
//         System.out.println("Merged branch: " + branchName);

//     } catch (IOException | NoSuchAlgorithmException e) {
//         System.out.println("Merge error: " + e.getMessage());
//     }
// }

public static void merge(String branchName) {
    try {
        Path root = Path.of("").toAbsolutePath().normalize();
        Path repo = root.resolve(".minigit");

        if (!branchName.matches("[a-zA-Z0-9_-]+")) {
            System.out.println("Invalid branch name!");
            return;
        }

        String head = Files.readString(repo.resolve("HEAD")).trim();
        Path currentBranch = repo.resolve(head.substring(5));
        Path targetBranch = repo.resolve("refs/heads").resolve(branchName);

        if (!Files.isRegularFile(targetBranch)) {
            System.out.println("Branch not found!");
            return;
        }

        String currentHash = Files.readString(currentBranch).trim();
        String targetHash = Files.readString(targetBranch).trim();

        if (currentHash.equals(targetHash)) {
            System.out.println("Already up to date.");
            return;
        }

        Properties index = new Properties();
        try (InputStream in = Files.newInputStream(repo.resolve("index"))) {
            index.load(in);
        }

        if (!index.isEmpty()) {
            System.out.println("Commit or discard staged changes first!");
            return;
        }

        TreeMap<String, String> current =
                loadSnapshot(repo, currentHash);

        TreeMap<String, String> target =
                loadSnapshot(repo, targetHash);

        // Check current working tree.
        for (var entry : current.entrySet()) {
            Path file = root.resolve(entry.getKey()).normalize();

            if (!file.startsWith(root) || file.startsWith(repo)
                    || !Files.isRegularFile(file)
                    || !calculateBlobHash(Files.readAllBytes(file))
                            .equals(entry.getValue())) {
                System.out.println("Uncommitted changes detected!");
                return;
            }
        }

        // Check fast-forward possibility.
        String ancestor = targetHash;

        while (!ancestor.isEmpty()) {
            if (ancestor.equals(currentHash)) {
                for (String name : target.keySet()) {
                    Path file = root.resolve(name).normalize();

                    if (!file.startsWith(root) || file.startsWith(repo)) {
                        System.out.println("Invalid target path!");
                        return;
                    }

                    if (!current.containsKey(name) && Files.exists(file)) {
                        System.out.println(
                                "Untracked file would be overwritten: " + name);
                        return;
                    }
                }

                for (String name : current.keySet()) {
                    if (!target.containsKey(name)) {
                        Files.deleteIfExists(root.resolve(name).normalize());
                    }
                }

                for (var entry : target.entrySet()) {
                    Path file = root.resolve(entry.getKey()).normalize();
                    byte[] data = Files.readAllBytes(
                            repo.resolve("objects").resolve(entry.getValue()));

                    Files.createDirectories(file.getParent());
                    Files.write(file, data);
                }

                Files.writeString(currentBranch, targetHash);

                System.out.println("Fast-forward merge successful!");
                System.out.println("Merged branch: " + branchName);
                return;
            }

            ancestor = getParentHash(repo, ancestor);
        }

        // Check whether current branch is already ahead.
        ancestor = currentHash;

        while (!ancestor.isEmpty()) {
            if (ancestor.equals(targetHash)) {
                System.out.println("Already up to date.");
                return;
            }

            ancestor = getParentHash(repo, ancestor);
        }

        // Find common ancestor.
        String baseHash = findMergeBase(
                repo, currentHash, targetHash);

        if (baseHash.isEmpty()) {
            System.out.println("No common ancestor found!");
            return;
        }

        TreeMap<String, String> base =
                loadSnapshot(repo, baseHash);

        // Three-way merge.
        TreeMap<String, String> merged = new TreeMap<>();
        Set<String> allFiles = new HashSet<>();

        allFiles.addAll(base.keySet());
        allFiles.addAll(current.keySet());
        allFiles.addAll(target.keySet());

        List<String> conflicts = new java.util.ArrayList<>();

        for (String name : allFiles) {
            String baseVersion = base.get(name);
            String currentVersion = current.get(name);
            String targetVersion = target.get(name);

            String result;

            if (java.util.Objects.equals(
                    currentVersion, targetVersion)) {
                result = currentVersion;
            } else if (java.util.Objects.equals(
                    currentVersion, baseVersion)) {
                result = targetVersion;
            } else if (java.util.Objects.equals(
                    targetVersion, baseVersion)) {
                result = currentVersion;
            } else {
                conflicts.add(name);
                continue;
            }

            if (result != null) {
                merged.put(name, result);
            }
        }

        // Stop if conflicts exist.
        if (!conflicts.isEmpty()) {
            System.out.println("Merge conflicts detected:");

            for (String file : conflicts) {
                System.out.println("  " + file);
            }

            System.out.println("Merge aborted. No files were changed.");
            return;
        }

        // Protect untracked files.
        for (String name : merged.keySet()) {
            Path file = root.resolve(name).normalize();

            if (!file.startsWith(root) || file.startsWith(repo)) {
                System.out.println("Invalid target path!");
                return;
            }

            if (!current.containsKey(name) && Files.exists(file)) {
                System.out.println(
                        "Untracked file would be overwritten: " + name);
                return;
            }
        }

        // Create merge commit with two parents.
        StringBuilder content = new StringBuilder();

        content.append("message Merge branch '")
                .append(branchName).append("'\n");

        content.append("timestamp ").append(Instant.now()).append("\n");
        content.append("parent ").append(currentHash).append("\n");
        content.append("merge-parent ").append(targetHash).append("\n");

        for (var entry : merged.entrySet()) {
            content.append("file ")
                    .append(entry.getKey())
                    .append(" ")
                    .append(entry.getValue())
                    .append("\n");
        }

        String mergeHash = ObjectStore.store(
                repo,
                "commit",
                content.toString().getBytes(StandardCharsets.UTF_8));

        // Update working directory.
        for (String name : current.keySet()) {
            if (!merged.containsKey(name)) {
                Files.deleteIfExists(root.resolve(name).normalize());
            }
        }

        for (var entry : merged.entrySet()) {
            Path file = root.resolve(entry.getKey()).normalize();

            byte[] data = Files.readAllBytes(
                    repo.resolve("objects").resolve(entry.getValue()));

            Files.createDirectories(file.getParent());
            Files.write(file, data);
        }

        Files.writeString(currentBranch, mergeHash);

        System.out.println("Three-way merge successful!");
        System.out.println("Merge commit: " + mergeHash);

    } catch (IOException | NoSuchAlgorithmException e) {
        System.out.println("Merge error: " + e.getMessage());
    }
}

public static void branch(String name) {
    try {
        Path repo = Path.of(".minigit");
        Path heads = repo.resolve("refs/heads");

        if (name == null) {
            String current = Files.readString(repo.resolve("HEAD"))
                    .trim().substring("ref: refs/heads/".length());

            try (var branches = Files.list(heads)) {
                branches.filter(Files::isRegularFile).forEach(p ->
                    System.out.println(
                        (p.getFileName().toString().equals(current)
                            ? "* " : "  ") + p.getFileName()));
            }
            return;
        }

        if (!name.matches("[a-zA-Z0-9_-]+")) {
            System.out.println("Invalid branch name!");
            return;
        }

        Path target = heads.resolve(name);
        if (Files.exists(target)) {
            System.out.println("Branch already exists!");
            return;
        }

        String head = Files.readString(repo.resolve("HEAD")).trim();
        Path current = repo.resolve(head.substring(5));

        if (!Files.exists(current)) {
            System.out.println("Commit first!");
            return;
        }

        Files.writeString(target, Files.readString(current));
        System.out.println("Created branch: " + name);

    } catch (IOException e) {
        System.out.println("Branch error: " + e.getMessage());
    }
}

private static TreeMap<String, String> loadSnapshot(
        Path repo, String commitHash) throws IOException {

    TreeMap<String, String> snapshot = new TreeMap<>();

    if (commitHash.isEmpty()) return snapshot;

    String content = Files.readString(
            repo.resolve("objects").resolve(commitHash));

    for (String line : content.split("\n")) {
        if (line.startsWith("file ")) {
            String entry = line.substring(5);
            int separator = entry.lastIndexOf(' ');

            if (separator != -1) {
                snapshot.put(
                        entry.substring(0, separator),
                        entry.substring(separator + 1));
            }
        }
    }
    return snapshot;
}

private static String calculateBlobHash(byte[] data)
        throws NoSuchAlgorithmException {

    MessageDigest digest = MessageDigest.getInstance("SHA-1");
    String header = "blob " + data.length + "\0";

    digest.update(header.getBytes(StandardCharsets.UTF_8));
    digest.update(data);

    return java.util.HexFormat.of().formatHex(digest.digest());
}

public static void checkout(String name) {
    try {
        Path root = Path.of("").toAbsolutePath().normalize();
        Path repo = root.resolve(".minigit");

        if (!name.matches("[a-zA-Z0-9_-]+")) {
            System.out.println("Invalid branch name!");
            return;
        }

        String head = Files.readString(repo.resolve("HEAD")).trim();
        Path currentBranch = repo.resolve(head.substring(5));
        Path targetBranch = repo.resolve("refs/heads").resolve(name);

        if (!Files.exists(targetBranch)) {
            System.out.println("Branch not found!");
            return;
        }

        String currentHash = Files.exists(currentBranch)
                ? Files.readString(currentBranch).trim() : "";

        String targetHash = Files.readString(targetBranch).trim();

        if (currentHash.equals(targetHash)) {
            Files.writeString(repo.resolve("HEAD"),
                    "ref: refs/heads/" + name);
            System.out.println("Switched to branch: " + name);
            return;
        }

        Properties index = new Properties();
        try (InputStream in = Files.newInputStream(repo.resolve("index"))) {
            index.load(in);
        }

        if (!index.isEmpty()) {
            System.out.println("Commit or discard staged changes first!");
            return;
        }

        TreeMap<String, String> current =
                loadSnapshot(repo, currentHash);

        TreeMap<String, String> target =
                loadSnapshot(repo, targetHash);

        // Protect modified or deleted tracked files.
        for (var entry : current.entrySet()) {
            Path file = root.resolve(entry.getKey()).normalize();

            if (!file.startsWith(root) || file.startsWith(repo)) {
                System.out.println("Invalid tracked path!");
                return;
            }

            if (!Files.isRegularFile(file) ||
                    !calculateBlobHash(Files.readAllBytes(file))
                            .equals(entry.getValue())) {
                System.out.println("Uncommitted changes detected!");
                return;
            }
        }

        // Protect untracked files from being overwritten.
        for (String fileName : target.keySet()) {
            Path file = root.resolve(fileName).normalize();

            if (!file.startsWith(root) || file.startsWith(repo)) {
                System.out.println("Invalid target path!");
                return;
            }

            if (!current.containsKey(fileName) && Files.exists(file)) {
                System.out.println("Untracked file would be overwritten: "
                        + fileName);
                return;
            }
        }

        // Remove files that don't exist in the target branch.
        for (String fileName : current.keySet()) {
            if (!target.containsKey(fileName)) {
                Files.deleteIfExists(root.resolve(fileName).normalize());
            }
        }

        // Restore target branch files.
        for (var entry : target.entrySet()) {
            byte[] data = Files.readAllBytes(
                    repo.resolve("objects").resolve(entry.getValue()));

            Path file = root.resolve(entry.getKey()).normalize();
            Files.createDirectories(file.getParent());
            Files.write(file, data);
        }

        Files.writeString(repo.resolve("HEAD"),
                "ref: refs/heads/" + name);

        System.out.println("Switched to branch: " + name);

    } catch (IOException | NoSuchAlgorithmException e) {
        System.out.println("Checkout error: " + e.getMessage());
    }
}

// public static void checkout(String name) {
//     try {
//         Path repo = Path.of(".minigit");
//         Path target = repo.resolve("refs/heads").resolve(name);

//         if (!name.matches("[a-zA-Z0-9_-]+") ||
//                 !Files.isRegularFile(target)) {
//             System.out.println("Branch not found!");
//             return;
//         }

//         String head = Files.readString(repo.resolve("HEAD")).trim();
//         Path current = repo.resolve(head.substring(5));

//         if (Files.exists(current) &&
//                 !Files.readString(current).trim()
//                     .equals(Files.readString(target).trim())) {
//             System.out.println("Different snapshots. Checkout not supported yet.");
//             return;
//         }

//         Files.writeString(repo.resolve("HEAD"),
//                 "ref: refs/heads/" + name);

//         System.out.println("Switched to branch: " + name);

//     } catch (IOException e) {
//         System.out.println("Checkout error: " + e.getMessage());
//     }
// }
public static void diff(String fileName) {
    try {
        Path root = Path.of("").toAbsolutePath().normalize();
        Path repo = root.resolve(".minigit");
        Path file = root.resolve(fileName).normalize();

        if (!file.startsWith(root) || file.startsWith(repo)) {
            System.out.println("Invalid file path!");
            return;
        }

        String name = root.relativize(file).toString()
                .replace('\\', '/');

        Properties index = new Properties();
        try (InputStream in = Files.newInputStream(repo.resolve("index"))) {
            index.load(in);
        }

        String hash = index.getProperty(name);

        if (hash == null) {
            String head = Files.readString(repo.resolve("HEAD")).trim();
            Path branch = repo.resolve(head.substring(5));

            if (Files.exists(branch)) {
                String commit = Files.readString(branch).trim();

                if (!commit.isEmpty()) {
                    String content = Files.readString(
                            repo.resolve("objects").resolve(commit));

                    for (String line : content.split("\n")) {
                        if (line.startsWith("file ")) {
                            String entry = line.substring(5);
                            int sep = entry.lastIndexOf(' ');

                            if (sep != -1 &&
                                entry.substring(0, sep).equals(name)) {
                                hash = entry.substring(sep + 1);
                                break;
                            }
                        }
                    }
                }
            }
        }

        String oldText = (hash == null || DELETED.equals(hash))
                ? "" : Files.readString(repo.resolve("objects").resolve(hash));

        String newText = Files.exists(file)
                ? Files.readString(file) : "";

        if (oldText.equals(newText)) {
            System.out.println("No changes.");
            return;
        }

        System.out.println("--- " + name);
        System.out.println("+++ " + name);

        for (String line : oldText.split("\n")) {
            if (!line.isEmpty()) System.out.println("- " + line);
        }

        for (String line : newText.split("\n")) {
            if (!line.isEmpty()) System.out.println("+ " + line);
        }

    } catch (IOException e) {
        System.out.println("Diff error: " + e.getMessage());
    }
}

public static void restore(String fileName) {
    try {
        Path root = Path.of("").toAbsolutePath().normalize();
        Path repo = root.resolve(".minigit");

        String head = Files.readString(repo.resolve("HEAD")).trim();
        Path branch = repo.resolve(head.substring(5));
        String commitHash = Files.readString(branch).trim();

        while (!commitHash.isEmpty()) {
            Path commitPath = repo.resolve("objects").resolve(commitHash);
            String content = Files.readString(commitPath);

            for (String line : content.split("\n")) {
                if (!line.startsWith("file ")) continue;

                String entry = line.substring(5);
                int separator = entry.lastIndexOf(' ');
                if (separator == -1) continue;

                String name = entry.substring(0, separator);
                String hash = entry.substring(separator + 1);

                if (name.equals(fileName)) {
                    Path file = root.resolve(name).normalize();

                    if (!file.startsWith(root) || file.startsWith(repo)) {
                        System.out.println("Invalid file path!");
                        return;
                    }

                    byte[] data = Files.readAllBytes(
                            repo.resolve("objects").resolve(hash));

                    Files.createDirectories(file.getParent());
                    Files.write(file, data);

                    System.out.println("Restored: " + name);
                    return;
                }
            }

            commitHash = "";
            for (String line : content.split("\n")) {
                if (line.startsWith("parent ")) {
                    commitHash = line.substring(7).trim();
                    break;
                }
            }
        }

        System.out.println("File not found in commit history!");

    } catch (IOException e) {
        System.out.println("Restore error: " + e.getMessage());
    }
}

    public static void init() {

        try {
            Path miniGitDir = Path.of(".minigit");

            if (Files.exists(miniGitDir)) {
                System.out.println("MiniGit repository already exists!");
                return;
            }

            Files.createDirectories(miniGitDir.resolve("objects"));
            Files.createDirectories(
                    miniGitDir.resolve("refs").resolve("heads")
            );

            Files.writeString(
                    miniGitDir.resolve("HEAD"),
                    "ref: refs/heads/main"
            );

            Files.createFile(miniGitDir.resolve("index"));

            System.out.println("Initialized empty MiniGit repository!");

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void add(String fileName) {

        try {
            Path root = Path.of("").toAbsolutePath().normalize();
            Path repositoryDir = root.resolve(".minigit");

            if (!Files.isDirectory(repositoryDir)) {
                System.out.println("Not a MiniGit repository!");
                return;
            }

            Path file = root.resolve(fileName).normalize();

            // Prevent paths outside the working directory
            if (!file.startsWith(root) ||
                    file.startsWith(repositoryDir)) {
                System.out.println("Invalid file path!");
                return;
            }

            if (!Files.isRegularFile(file)) {
                System.out.println("File not found: " + fileName);
                return;
            }

            // Read file contents
            byte[] content = Files.readAllBytes(file);

            // Store file and calculate its hash
            String hash = ObjectStore.store(repositoryDir, content);

            // Get relative file path
            String relativePath = root.relativize(file)
                    .toString()
                    .replace('\\', '/');

            // Load existing staging index
            Path indexPath = repositoryDir.resolve("index");
            Properties index = new Properties();

            try (InputStream input = Files.newInputStream(indexPath)) {
                index.load(input);
            }

            // Add file and hash to staging index
            index.setProperty(relativePath, hash);

            try (OutputStream output = Files.newOutputStream(indexPath)) {
                index.store(output, "MiniGit staging index");
            }

            System.out.println("Added '" + relativePath + "' to staging area.");
            System.out.println("Object hash: " + hash);

        } catch (IOException | NoSuchAlgorithmException e) {
            System.out.println("Error adding file: " + e.getMessage());
        }
    }
public static void remove(String fileName) {
    try {
        Path root = Path.of("").toAbsolutePath().normalize();
        Path repositoryDir = root.resolve(".minigit");

        if (!Files.isDirectory(repositoryDir)) {
            System.out.println("Not a MiniGit repository!");
            return;
        }

        Path file = root.resolve(fileName).normalize();

        if (!file.startsWith(root) || file.startsWith(repositoryDir)) {
            System.out.println("Invalid file path!");
            return;
        }

        String relativePath = root.relativize(file)
                .toString()
                .replace('\\', '/');

        Path indexPath = repositoryDir.resolve("index");
        Properties index = new Properties();

        try (InputStream input = Files.newInputStream(indexPath)) {
            index.load(input);
        }
boolean tracked = index.containsKey(relativePath);

String head = Files.readString(
        repositoryDir.resolve("HEAD")).trim();

String reference = head.substring("ref: ".length());
Path branchPath = repositoryDir.resolve(reference);

if (Files.exists(branchPath)) {
    String commitHash = Files.readString(branchPath).trim();

    String content = Files.readString(
            repositoryDir.resolve("objects").resolve(commitHash));

    for (String line : content.split("\n")) {
        if (line.startsWith("file ")) {
            String entry = line.substring(5);
            int separator = entry.lastIndexOf(' ');

            if (separator != -1 &&
                    entry.substring(0, separator).equals(relativePath)) {
                tracked = true;
                break;
            }
        }
    }
}
        if (!tracked) {
            System.out.println("File is not staged or tracked.");
            return;
        }

        index.setProperty(relativePath, DELETED);

        try (OutputStream output = Files.newOutputStream(indexPath)) {
            index.store(output, "MiniGit staging index");
        }

        if (Files.exists(file)) {
            Files.delete(file);
        }

        System.out.println("Staged deletion: " + relativePath);

    } catch (IOException e) {
        System.out.println("Error removing file: " + e.getMessage());
    }
}

public static void commit(String message) {

    try {
        Path root = Path.of("").toAbsolutePath().normalize();
        Path repositoryDir = root.resolve(".minigit");

        if (!Files.isDirectory(repositoryDir)) {
            System.out.println("Not a MiniGit repository!");
            return;
        }

        // Read staged files
        Path indexPath = repositoryDir.resolve("index");
        Properties index = new Properties();

        try (InputStream input = Files.newInputStream(indexPath)) {
            index.load(input);
        }

        if (index.isEmpty()) {
            System.out.println("Nothing to commit!");
            return;
        }

        // Read current branch
        String head = Files.readString(
                repositoryDir.resolve("HEAD")
        ).trim();

        String reference = head.substring("ref: ".length());
        Path branchPath = repositoryDir.resolve(reference);

        String parent = "";

        if (Files.exists(branchPath)) {
            parent = Files.readString(branchPath).trim();
        }

TreeMap<String, String> snapshot = new TreeMap<>();

if (!parent.isEmpty()) {
    String previousContent = Files.readString(
            repositoryDir.resolve("objects").resolve(parent));

    for (String line : previousContent.split("\n")) {
        if (line.startsWith("file ")) {
            String entry = line.substring(5);
            int separator = entry.lastIndexOf(' ');

            if (separator != -1) {
                snapshot.put(
                        entry.substring(0, separator),
                        entry.substring(separator + 1));
            }
        }
    }
}
        // Build commit content
        StringBuilder content = new StringBuilder();

        content.append("message ").append(message).append("\n");
        content.append("timestamp ").append(Instant.now()).append("\n");
        content.append("parent ").append(parent).append("\n");

        TreeMap<String, String> stagedFiles = new TreeMap<>();

        // Update snapshot with newly staged files
        // Apply staged changes to the snapshot
for (String file : index.stringPropertyNames()) {
    String stagedValue = index.getProperty(file);

    if (DELETED.equals(stagedValue)) {
        snapshot.remove(file);
    } else {
        snapshot.put(file, stagedValue);
    }
}

        // Avoid creating a new commit when staging did not change the tree.
        TreeMap<String, String> committedSnapshot = new TreeMap<>();
        if (!parent.isEmpty()) {
            String currentCommitContent = Files.readString(
                    repositoryDir.resolve("objects").resolve(parent));
            for (String line : currentCommitContent.split("\n")) {
                if (line.startsWith("file ")) {
                    String fileEntry = line.substring(5);
                    int separator = fileEntry.lastIndexOf(' ');
                    if (separator != -1) {
                        committedSnapshot.put(fileEntry.substring(0, separator),
                                fileEntry.substring(separator + 1));
                    }
                }
            }
        }
        if (snapshot.equals(committedSnapshot)) {
            System.out.println("Nothing to commit!");
            return;
        }

        // Add all tracked files to the commit
for (var entry : snapshot.entrySet()) {
    content.append("file ")
            .append(entry.getKey())
            .append(" ")
            .append(entry.getValue())
            .append("\n");
}

        // Store commit object
        String commitHash = ObjectStore.store(
                repositoryDir,
                "commit",
                content.toString().getBytes(
                        java.nio.charset.StandardCharsets.UTF_8
                )
        );

        // Update branch pointer
        Files.createDirectories(branchPath.getParent());
        Files.writeString(branchPath, commitHash);

        // Clear staging index
        try (OutputStream output = Files.newOutputStream(indexPath)) {
            new Properties().store(output, "MiniGit staging index");
        }

        System.out.println("Committed successfully!");
        System.out.println("Commit ID: " + commitHash);
        System.out.println("Message: " + message);

    } catch (IOException | NoSuchAlgorithmException e) {
        System.out.println("Error creating commit: " + e.getMessage());
    }
}

public static void log() {

    try {
        Path repositoryDir = Path.of(".minigit");

        if (!Files.isDirectory(repositoryDir)) {
            System.out.println("Not a MiniGit repository!");
            return;
        }

        // Find the current branch
        String head = Files.readString(
                repositoryDir.resolve("HEAD")
        ).trim();

        String reference = head.substring("ref: ".length());

        Path branchPath = repositoryDir.resolve(reference);

        if (!Files.exists(branchPath)) {
            System.out.println("No commits yet.");
            return;
        }

        // Get the latest commit ID
        String commitHash = Files.readString(branchPath).trim();

        // Follow parent commits
        while (!commitHash.isEmpty()) {

            Path objectPath = repositoryDir
                    .resolve("objects")
                    .resolve(commitHash);

            String commitContent = Files.readString(objectPath);

            System.out.println("Commit: " + commitHash);

            String parent = "";

            for (String line : commitContent.split("\n")) {

                if (line.startsWith("message ")) {
                    System.out.println("Message: " + line.substring(8));
                }

                if (line.startsWith("timestamp ")) {
                    System.out.println("Date: " + line.substring(10));
                }

                if (line.startsWith("parent ")) {
                    parent = line.substring(7).trim();
                }
            }

            System.out.println("--------------------------------");

            commitHash = parent;
        }

    } catch (IOException e) {
        System.out.println("Error reading commit history: " + e.getMessage());
    }
}


public static void status() {

    try {
        Path root = Path.of("").toAbsolutePath().normalize();
        Path repositoryDir = root.resolve(".minigit");

        if (!Files.isDirectory(repositoryDir)) {
            System.out.println("Not a MiniGit repository!");
            return;
        }

        // 1. Read staged files
        Properties index = new Properties();

        try (InputStream input = Files.newInputStream(
                repositoryDir.resolve("index"))) {
            index.load(input);
        }

        // 2. Find the latest commit
        String head = Files.readString(
                repositoryDir.resolve("HEAD")).trim();

        String reference = head.substring("ref: ".length());
        Path branchPath = repositoryDir.resolve(reference);

        // Store tracked files and their latest committed hashes
        TreeMap<String, String> trackedFiles = new TreeMap<>();
        if (Files.exists(branchPath)) {
    String commitHash = Files.readString(branchPath).trim();

    if (!commitHash.isEmpty()) {
        String content = Files.readString(
                repositoryDir.resolve("objects").resolve(commitHash));

        for (String line : content.split("\n")) {
            if (line.startsWith("file ")) {
                String entry = line.substring(5);
                int separator = entry.lastIndexOf(' ');

                if (separator != -1) {
                    trackedFiles.put(
                            entry.substring(0, separator),
                            entry.substring(separator + 1));
                }
            }
        }
    }
}
        // Compare the working tree with the staged version when present,
        // otherwise with the committed version.
        TreeMap<String, String> deletedFiles = new TreeMap<>();
        TreeMap<String, String> modifiedFiles = new TreeMap<>();
        TreeMap<String, String> effectiveFiles = new TreeMap<>(trackedFiles);
        TreeMap<String, String> stagedChanges = new TreeMap<>();
       for (String fileName : index.stringPropertyNames()) {
    String stagedHash = index.getProperty(fileName);

    if (DELETED.equals(stagedHash)) {
        effectiveFiles.remove(fileName);

        if (trackedFiles.containsKey(fileName)) {
            stagedChanges.put(fileName, "DELETED");
        }
    } else {
        effectiveFiles.put(fileName, stagedHash);

        if (!stagedHash.equals(trackedFiles.get(fileName))) {
            stagedChanges.put(fileName, stagedHash);
        }
    }
}
        for (var entry : effectiveFiles.entrySet()) {
            String fileName = entry.getKey();
            Path file = root.resolve(fileName).normalize();
            if (!file.startsWith(root) || file.startsWith(repositoryDir)) {
                continue;
            }
            if (!Files.isRegularFile(file)) {
                deletedFiles.put(fileName, "");
                continue;
            }
            byte[] content = Files.readAllBytes(file);
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            String header = "blob " + content.length + "\0";
            digest.update(header.getBytes(StandardCharsets.UTF_8));
            digest.update(content);
            String currentHash = java.util.HexFormat.of().formatHex(digest.digest());
            if (!currentHash.equals(entry.getValue())) {
                modifiedFiles.put(fileName, currentHash);
            }
        }

        // 4. Detect untracked files
        TreeMap<String, String> untrackedFiles = new TreeMap<>();

        List<String> ignoredDirectories =
                List.of(".minigit", "target", ".idea", ".mvn", ".git");

        try (var paths = Files.walk(root)) {

            paths.filter(Files::isRegularFile).forEach(file -> {

                String relativePath = root.relativize(file)
                        .toString()
                        .replace('\\', '/');

                boolean ignored = ignoredDirectories.stream()
                        .anyMatch(dir ->
                                relativePath.equals(dir)
                                || relativePath.startsWith(dir + "/"));

                if (!ignored
                        && !trackedFiles.containsKey(relativePath)
                        && !index.containsKey(relativePath)) {

                    untrackedFiles.put(relativePath, "");
                }
            });
        }

        // 5. Display status 
        System.out.println("MiniGit Status");
        System.out.println("--------------------------");

        System.out.println("Staged files:");

        if (stagedChanges.isEmpty()) {
            System.out.println("  None");
        } else {
            for (var entry : stagedChanges.entrySet()) {
    if ("DELETED".equals(entry.getValue())) {
        System.out.println("  deleted: " + entry.getKey());
    } else {
        System.out.println("  modified/added: " + entry.getKey());
    }
}
        }

        System.out.println("\nModified files:");

        if (modifiedFiles.isEmpty()) {
            System.out.println("  None");
        } else {
            for (String file : modifiedFiles.keySet()) {
                System.out.println("  " + file);
            }
        }
     System.out.println("\nDeleted files:");

if (deletedFiles.isEmpty()) {
    System.out.println("  None");
} else {
    for (String file : deletedFiles.keySet()) {
        System.out.println("  " + file);
    }
}
        System.out.println("\nUntracked files:");

        if (untrackedFiles.isEmpty()) {
            System.out.println("  None");
        } else {
            for (String file : untrackedFiles.keySet()) {
                System.out.println("  " + file);
            }
        }

    } catch (IOException | java.security.NoSuchAlgorithmException e) {
        System.out.println("Error checking status: " + e.getMessage());
    }
}

}
