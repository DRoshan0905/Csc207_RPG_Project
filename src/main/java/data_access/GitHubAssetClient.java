package data_access;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;
import com.google.gson.annotations.SerializedName;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/** Resolves Superpowers files through GitHub Contents and verifies their downloaded bytes. */
final class GitHubAssetClient {
    private static final String REPOSITORY = "sparklinlabs/superpowers-asset-packs";
    private static final Duration TIMEOUT = Duration.ofSeconds(45);
    private final Gson gson = new GsonBuilder().setStrictness(Strictness.STRICT).create();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();
    private final URI contents;
    private final URI raw;
    private final Map<String, Listing> directories = new HashMap<>();
    private Instant retryAfter = Instant.MIN;

    GitHubAssetClient() {
        this(URI.create("https://api.github.com/repos/" + REPOSITORY + "/contents/"),
                URI.create("https://raw.githubusercontent.com/" + REPOSITORY + "/master/"));
    }

    GitHubAssetClient(URI contents, URI raw) {
        this.contents = contents;
        this.raw = raw;
    }

    synchronized byte[] download(String relativePath) throws IOException, InterruptedException {
        String path = relativePath.startsWith("medieval-fantasy/") ? relativePath : "rpg-battle-system/" + relativePath;
        String folder = path.substring(0, path.lastIndexOf('/'));
        Listing listing = directories.get(folder);
        if (listing == null || !Instant.now().isBefore(listing.expires)) {
            listing = list(folder);
            directories.put(folder, listing);
        }
        Entry entry = listing.files.get(path);
        if (entry == null) {
            throw new IOException("Asset missing from GitHub directory: " + path);
        }
        URI url = downloadUrl(entry, path);
        HttpResponse<byte[]> response = get(url, false);
        if (response.statusCode() != 200) {
            directories.remove(folder);
            throw new IOException("Asset download failed (HTTP " + response.statusCode() + "): " + path);
        }
        byte[] bytes = response.body();
        if (entry.size != bytes.length || !blobHash(bytes).equals(entry.sha)) {
            directories.remove(folder);
            throw new IOException("Asset does not match GitHub metadata: " + path);
        }
        return bytes;
    }

    private Listing list(String folder) throws IOException, InterruptedException {
        if (Instant.now().isBefore(retryAfter)) {
            throw new IOException("GitHub API rate limit; retry after " + retryAfter);
        }
        String encoded = Arrays.stream(folder.split("/")).map(part ->
                URLEncoder.encode(part, StandardCharsets.UTF_8).replace("+", "%20")).collect(Collectors.joining("/"));
        URI uri = contents.resolve(encoded + "?ref=master");
        System.out.println("Loading asset metadata: " + uri);
        HttpResponse<byte[]> response = get(uri, true);
        int status = response.statusCode();
        if (status == 429 || status == 403) {
            // GitHub provides epoch seconds for the primary limit and seconds of delay for secondary limits.
            retryAfter = Instant.now().plusSeconds(60);
            try {
                long delay = response.headers().firstValueAsLong("Retry-After").orElse(0);
                long reset = response.headers().firstValueAsLong("X-RateLimit-Reset").orElse(0);
                Instant deadline = Instant.ofEpochSecond(Math.max(Math.addExact(Instant.now().getEpochSecond(), delay),
                        reset));
                if (deadline.isAfter(Instant.now())) {
                    retryAfter = deadline;
                }
            } catch (NumberFormatException | ArithmeticException | java.time.DateTimeException ignored) {
                // Keep the fallback cooldown for an unrecognized or out-of-range header.
            }
            throw new IOException("GitHub API denied the request (HTTP " + status + "); retry after " + retryAfter);
        }
        if (status != 200) {
            throw new IOException("Could not list " + folder + " (HTTP " + status + ")");
        }
        try {
            Entry[] entries = gson.fromJson(new String(response.body(), StandardCharsets.UTF_8), Entry[].class);
            if (entries == null) {
                throw new IOException("Empty GitHub metadata for " + folder);
            }
            Listing result = new Listing();
            for (Entry entry : entries) {
                if (entry != null && "file".equals(entry.type)) {
                    result.files.put(entry.path, entry);
                }
            }
            return result;
        } catch (JsonParseException exception) {
            throw new IOException("Invalid GitHub metadata for " + folder, exception);
        }
    }

    private URI downloadUrl(Entry entry, String path) throws IOException {
        if (entry.downloadUrl != null) {
            try {
                URI uri = URI.create(entry.downloadUrl);
                if (raw.getScheme().equals(uri.getScheme()) && raw.getAuthority().equals(uri.getAuthority())
                        && (raw.getPath() + path).equals(uri.getPath()) && uri.getFragment() == null) {
                    return uri;
                }
            } catch (IllegalArgumentException exception) {
                throw new IOException("Malformed download URL for " + path, exception);
            }
        }
        throw new IOException("Invalid GitHub download URL for " + path);
    }

    private HttpResponse<byte[]> get(URI uri, boolean metadata) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(TIMEOUT)
                .header("User-Agent", "CSC207-RPG")
                .header("Accept", metadata ? "application/vnd.github+json" : "application/octet-stream")
                .GET().build();
        return http.send(request, HttpResponse.BodyHandlers.ofByteArray());
    }

    private static String blobHash(byte[] bytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            digest.update(("blob " + bytes.length + "\0").getBytes(StandardCharsets.US_ASCII));
            StringBuilder result = new StringBuilder();
            for (byte value : digest.digest(bytes)) {
                result.append(String.format("%02x", value));
            }
            return result.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static final class Listing {
        private final Instant expires = Instant.now().plus(Duration.ofMinutes(5));
        private final Map<String, Entry> files = new HashMap<>();
    }

    private static final class Entry {
        private String type;
        private String path;
        private String sha;
        private long size;
        @SerializedName("download_url")
        private String downloadUrl;
    }
}
