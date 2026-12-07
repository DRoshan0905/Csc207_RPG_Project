package data_access;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/** Tests GitHub metadata lookups, download checks, the offline cache and rate limits. */
class GitHubAssetClientTest {
    private static final String FIRST = "rpg-battle-system/fx/5.gif";
    private static final String SECOND = "rpg-battle-system/fx/6.gif";

    @TempDir Path cache;
    private HttpServer server;
    private URI origin;
    private GameDataAccessObject dao;
    private byte[] data;
    private volatile String json;
    private volatile String requestPath;
    private volatile String userAgent;
    private volatile String accept;
    private int status = 200;
    private String retryHeader = "90";
    private final AtomicInteger listings = new AtomicInteger();
    private final AtomicInteger downloads = new AtomicInteger();

    @BeforeEach
    void setUp() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        origin = URI.create("http://127.0.0.1:" + server.getAddress().getPort());
        server.createContext("/contents/", exchange -> {
            listings.incrementAndGet();
            requestPath = exchange.getRequestURI().toASCIIString();
            userAgent = exchange.getRequestHeaders().getFirst("User-Agent");
            accept = exchange.getRequestHeaders().getFirst("Accept");
            exchange.getResponseHeaders().set("Retry-After", retryHeader);
            respond(exchange, status, json.getBytes(StandardCharsets.UTF_8));
        });
        server.createContext("/raw/", exchange -> {
            downloads.incrementAndGet();
            respond(exchange, 200, data);
        });
        server.start();
        data = image("gif");
        json = listing(FIRST, SECOND);
        dao = newDao();
    }

    private GameDataAccessObject newDao() {
        return new GameDataAccessObject(cache, new GitHubAssetClient(origin.resolve("/contents/"),
                origin.resolve("/raw/")));
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    @Test
    void sharesDirectoryMetadataAndReopensOriginalDiskCacheOffline() throws Exception {
        assertArrayEquals(data, dao.bytes("fx/5.gif"));
        assertArrayEquals(data, dao.bytes("fx/6.gif"));
        assertEquals("/contents/rpg-battle-system/fx?ref=master", requestPath);
        assertEquals("CSC207-RPG", userAgent);
        assertEquals("application/vnd.github+json", accept);
        assertEquals(1, listings.get());
        assertEquals(2, downloads.get());
        server.stop(0);
        assertArrayEquals(data, newDao().bytes("fx/5.gif"));
        assertArrayEquals(data, Files.readAllBytes(cache.resolve("fx/6.gif")));
    }

    @Test
    void resolvesMedievalPackAndEncodesEachDirectorySegment() throws Exception {
        String path = "medieval-fantasy/items/food-&-potion/test + box/potion.png";
        data = image("png");
        json = listing(path);
        assertArrayEquals(data, dao.bytes(path));
        assertEquals("/contents/medieval-fantasy/items/food-%26-potion/test%20%2B%20box?ref=master", requestPath);
        assertArrayEquals(data, Files.readAllBytes(cache.resolve(path)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "null", "[", "[]", "[{\"type\":\"file\",\"path\":\"rpg-battle-system/fx/5.gif\"}]"})
    void rejectsInvalidOrMissingMetadata(String body) {
        json = body;
        failsWithoutCache();
        assertEquals(0, downloads.get());
    }

    @ParameterizedTest
    @ValueSource(strings = {"https://example.com/wrong", "/raw/wrong", "broken url"})
    void rejectsUnexpectedDownloadUrls(String url) throws Exception {
        JsonObject file = entry(FIRST);
        file.addProperty("download_url", url);
        json = "[" + file + "]";
        failsWithoutCache();
        assertEquals(0, downloads.get());
    }

    @ParameterizedTest
    @ValueSource(ints = {403, 429})
    void rateLimitSuppressesFurtherApiRequests(int code) {
        status = code;
        assertTrue(failsWithoutCache().getMessage().contains("retry after"));
        failsWithoutCache();
        assertEquals(1, listings.get());
    }

    @Test
    void malformedRateLimitHeaderStillAppliesCooldown() {
        status = 429;
        retryHeader = "later";
        failsWithoutCache();
        failsWithoutCache();
        assertEquals(1, listings.get());
    }

    @Test
    void reportsMissingDirectory() {
        status = 404;
        assertTrue(failsWithoutCache().getMessage().contains("404"));
    }

    @Test
    void rejectsIncompleteDownloadAndRetriesSuccessfully() throws Exception {
        byte[] complete = data;
        data = new byte[]{complete[0]};
        failsWithoutCache();
        data = complete;
        assertArrayEquals(complete, dao.bytes("fx/5.gif"));
    }

    @Test
    void rejectsWrongBlobEvenWhenByteCountMatches() {
        data[0] ^= 1;
        failsWithoutCache();
    }

    @Test
    void rejectsNonImageEvenWithMatchingMetadata() throws Exception {
        data = "not a GIF;".getBytes(StandardCharsets.UTF_8);
        json = listing(FIRST);
        failsWithoutCache();
    }

    @Test
    void rejectsTruncatedUpstreamImageEvenWithMatchingMetadata() throws Exception {
        data = java.util.Arrays.copyOf(data, data.length - 1);
        json = listing(FIRST);
        failsWithoutCache();
    }

    @Test
    void unavailableServerLeavesCacheUntouched() {
        server.stop(0);
        failsWithoutCache();
    }

    private IOException failsWithoutCache() {
        IOException error = assertThrows(IOException.class, () -> dao.bytes("fx/5.gif"));
        assertFalse(Files.exists(cache.resolve("fx/5.gif")));
        return error;
    }

    private static void respond(HttpExchange exchange, int code, byte[] body) throws IOException {
        try {
            exchange.sendResponseHeaders(code, body.length);
            exchange.getResponseBody().write(body);
        } finally {
            exchange.close();
        }
    }

    private static byte[] image(String format) throws IOException {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB), format, stream);
        return stream.toByteArray();
    }

    private String listing(String... paths) throws Exception {
        JsonArray entries = new JsonArray();
        for (String path : paths) {
            entries.add(entry(path));
        }
        return entries.toString();
    }

    private JsonObject entry(String path) throws Exception {
        JsonObject file = new JsonObject();
        file.addProperty("type", "file");
        file.addProperty("path", path);
        file.addProperty("download_url", origin + new URI(null, null, "/raw/" + path, null).toASCIIString());
        file.addProperty("size", data.length);
        MessageDigest hash = MessageDigest.getInstance("SHA-1");
        hash.update(("blob " + data.length + "\0").getBytes(StandardCharsets.US_ASCII));
        file.addProperty("sha", String.format("%040x", new java.math.BigInteger(1, hash.digest(data))));
        return file;
    }
}
