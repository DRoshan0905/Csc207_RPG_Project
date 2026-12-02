package data_access;

import rendering.BattleArt;
import entity.Battle;
import entity.Fighter;
import entity.ItemKind;
import use_case.save_load.GameState;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.w3c.dom.Node;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.nio.file.Files;
import java.nio.file.Path;

import java.time.Duration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Loads characters, enemies, backgrounds, and animations
 * from the Superpowers RPG Battle System asset repository.
 */
public class GameDataAccessObject implements GameDataAccessInterface {

    private static final String PACKS =
            "https://raw.githubusercontent.com/"
                    + "sparklinlabs/superpowers-asset-packs/"
                    + "master/";

    private static final String ROOT = PACKS + "rpg-battle-system/";

    /** Button name to icon path, for actions without an effect animation. */
    static final Map<String, String> ACTION_ICONS = Map.of(
            "Items", "medieval-fantasy/items/food-&-potion/potion.png#0");

    /**
     * Run uses a frame of the dash effect as its icon, the same way combat
     * buttons use the first frame of their effect.
     */
    static final String RUN_ICON_EFFECT = "fx/14.gif";

    /** The effect shown on an item's target, by what the item does. */
    static final Map<ItemKind, String> ITEM_EFFECTS = Map.of(
            ItemKind.HEALING, "fx/7.gif",
            ItemKind.REVIVE, "fx/12.gif",
            ItemKind.BUFF, "fx/4.gif",
            ItemKind.WEAKEN, "fx/13.gif",
            ItemKind.STATUS_EFFECT, "fx/3.gif");
    static final int RUN_ICON_FRAME = 1;

    // Paths starting with this come from another pack.
    private static final String ITEM_PACK = "medieval-fantasy/";

    private static final Path CACHE =
            Path.of("superpowers-cache");

    // 0 = random background.
    private static final int BACKGROUND = 0;

    private static final String[] HERO_FOLDERS = {
            "warrior",
            "paladin",
            "mage",
            "bowman",
            "Wizard"
    };

    private static final String[] HERO_NAMES = {
            "Warrior",
            "Paladin",
            "Mage",
            "Bowman",
            "Wizard"
    };

    // HP, attack, defense, speed.
    private static final int[][] HERO_STATS = {
            {160, 34, 24, 75},
            {180, 29, 32, 55},
            {125, 40, 18, 70},
            {135, 33, 20, 90},
            {130, 38, 19, 65}
    };

    private static final String[] ENEMY_FOLDERS = {
            "slime",
            "bat",
            "mushroom"
    };

    private static final String[] ENEMY_NAMES = {
            "Slime",
            "Bat",
            "Mushroom"
    };

    private static final int[][] ENEMY_STATS = {
            {145, 27, 21, 50},
            {120, 30, 18, 82},
            {160, 29, 24, 60}
    };

    private final HttpClient client =
            HttpClient.newBuilder()
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .connectTimeout(Duration.ofSeconds(20))
                    .build();

    @Override
    public GameAssets load() throws Exception {
        int background = BACKGROUND == 0
                ? ThreadLocalRandom.current().nextInt(1, 25)
                : BACKGROUND;
        return load(background);
    }

    @Override
    public GameAssets load(GameState state) throws Exception {
        Battle restored = Battle.restore(state.battle);
        if (restored.players.size() > HERO_FOLDERS.length || restored.enemies.size() > ENEMY_FOLDERS.length) {
            throw new IOException("The saved encounter has too many fighters.");
        }
        GameAssets game = load(state.backgroundId);
        restoreArt(game, game.battle.players, restored.players);
        restoreArt(game, game.battle.enemies, restored.enemies);
        game.inventory.restore(state.inventory, state.itemsUsed);
        game.battle = restored;
        return game;
    }

    private void restoreArt(GameAssets game, List<Fighter> templates, List<Fighter> fighters) throws IOException {
        Map<String, BattleArt.Art> byAssetId = new HashMap<>();
        for (Fighter fighter : templates) {
            byAssetId.put(fighter.assetId, game.art.remove(fighter));
        }
        for (Fighter fighter : fighters) {
            BattleArt.Art art = byAssetId.get(fighter.assetId);
            if (art == null) {
                throw new IOException("Unsupported fighter asset: " + fighter.assetId);
            }
            game.art.put(fighter, art);
        }
    }

    private GameAssets load(int background) throws Exception {
        GameAssets game = new GameAssets();

        if (background < 1 || background > 24) {
            throw new IllegalArgumentException(
                    "BACKGROUND must be 0 or between 1 and 24."
            );
        }

        game.backgroundId = background;
        game.background = image(
                "backgrounds/" + background + ".png"
        );

        List<Fighter> heroes = new ArrayList<>();
        List<Fighter> enemies = new ArrayList<>();

        for (int i = 0; i < HERO_FOLDERS.length; i++) {

            Fighter fighter = createFighter(
                    HERO_NAMES[i],
                    true,
                    HERO_STATS[i],
                    HERO_FOLDERS[i]
            );

            BattleArt.Art art = loadArt(
                    "char/" + HERO_FOLDERS[i] + "/",
                    i != 0
            );

            art.mirror = false;

            heroes.add(fighter);
            game.art.put(fighter, art);

            int[] skillEffects = {2, 8, 11, 3, 1};
            //Order: Warrior, Paladin, Mage, Bowman, Wizard.
            art.skillEffect = gif("fx/" + skillEffects[i] + ".gif");
        }

        for (int i = 0; i < ENEMY_FOLDERS.length; i++) {

            Fighter fighter = createFighter(
                    ENEMY_NAMES[i],
                    false,
                    ENEMY_STATS[i],
                    ENEMY_FOLDERS[i]
            );

            BattleArt.Art art = loadArt(
                    "monster/" + ENEMY_FOLDERS[i] + "/",
                    false
            );

            art.mirror = false;

            enemies.add(fighter);
            game.art.put(fighter, art);
        }

        game.battle = new Battle(heroes, enemies);

        ItemCatalog catalog = new ItemCatalog();

        game.inventory = catalog.getInventory();
        game.dropTables = new DropTableCatalog(catalog);

        catalog.getIconPaths().forEach((name, path) -> {
            // A missing icon should not prevent playing.
            try {
                game.icons.put(name, icon(path));
            } catch (Exception exception) {
                System.err.println(
                        "No icon for " + name
                                + ": " + exception.getMessage()
                );
            }
        });

        ACTION_ICONS.forEach((action, path) -> {
            // A missing icon should not prevent playing.
            try {
                game.actionIcons.put(action, icon(path));
            } catch (Exception exception) {
                System.err.println(
                        "No icon for " + action
                                + ": " + exception.getMessage()
                );
            }
        });

        try {
            game.actionIcons.put("Run", gif(RUN_ICON_EFFECT).frames[RUN_ICON_FRAME]);
        } catch (Exception exception) {
            System.err.println("No icon for Run: " + exception.getMessage());
        }

        ITEM_EFFECTS.forEach((kind, path) -> {
            // A missing effect should not prevent playing.
            try {
                game.itemEffects.put(kind.name(), gif(path));
            } catch (Exception exception) {
                System.err.println("No effect for " + kind + ": " + exception.getMessage());
            }
        });

        game.heroAttackEffect = gif("fx/5.gif");
        game.enemyAttackEffect = gif("fx/6.gif");
        game.defendEffect = gif("fx/12.gif");
        return game;
    }

    // "sheet.png#2" means the third square of a horizontal sheet.
    private BufferedImage icon(String path) throws Exception {
        String[] parts = path.split("#");
        BufferedImage source = image(parts[0]);

        if (parts.length == 1) {
            return source;
        }

        int size = source.getHeight();

        return source.getSubimage(
                Integer.parseInt(parts[1]) * size, 0, size, size
        );
    }

    private Fighter createFighter(
            String name,
            boolean player,
            int[] stats,
            String assetId) {

        return new Fighter(
                name,
                player,
                stats[0],
                stats[1],
                stats[2],
                stats[3],
                false,
                assetId
        );
    }

    private BattleArt.Art loadArt(
            String folder,
            boolean hasSkillAnimation)
            throws Exception {

        BattleArt.Art art = new BattleArt.Art();

        art.idle = gif(folder + "idle.gif");
        art.attack = gif(folder + "attack.gif");
        art.skill = hasSkillAnimation
                ? gif(folder + "attack2.gif")
                : art.attack;

        // Movement currently reuses the idle animation.
        art.move = art.idle;

        // Defeated characters are faded by the view.
        art.dead = null;

        BufferedImage first = art.idle.frames[0];
        Rectangle bounds = BattleArt.bounds(first);

        art.portrait = copy(
                first.getSubimage(
                        bounds.x,
                        bounds.y,
                        bounds.width,
                        bounds.height
                )
        );

        return art;
    }

    private byte[] bytes(String relativePath)
            throws Exception {

        Path file = CACHE.resolve(relativePath);

        if (Files.isRegularFile(file)) {
            return Files.readAllBytes(file);
        }

        HttpRequest request =
                HttpRequest.newBuilder(
                                URI.create(
                                        (relativePath.startsWith(ITEM_PACK)
                                                ? PACKS : ROOT)
                                                + relativePath))
                        .timeout(Duration.ofSeconds(45))
                        .header("User-Agent", "CSC207-RPG")
                        .GET()
                        .build();

        HttpResponse<byte[]> response =
                client.send(
                        request,
                        HttpResponse.BodyHandlers.ofByteArray()
                );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Could not download "
                            + relativePath
                            + " (HTTP "
                            + response.statusCode()
                            + ")"
            );
        }

        byte[] data = response.body();

        try (ByteArrayInputStream input =
                     new ByteArrayInputStream(data)) {

            if (ImageIO.read(input) == null) {
                throw new IOException(
                        "Invalid image: " + relativePath
                );
            }
        }

        Files.createDirectories(file.getParent());

        try {
            Files.write(file, data);
        } catch (IOException exception) {
            System.err.println(
                    "Could not cache "
                            + relativePath
                            + ": "
                            + exception.getMessage()
            );
        }

        return data;
    }

    private BufferedImage image(String relativePath)
            throws Exception {

        BufferedImage result =
                ImageIO.read(
                        new ByteArrayInputStream(
                                bytes(relativePath)
                        )
                );

        if (result == null) {
            throw new IOException(
                    "Invalid image: " + relativePath
            );
        }

        return result;
    }

    /**
     * Reads and composes GIF frames while preserving frame timings.
     */
    private BattleArt.Clip gif(String relativePath)
            throws Exception {

        try (ImageInputStream input =
                     ImageIO.createImageInputStream(
                             new ByteArrayInputStream(
                                     bytes(relativePath)
                             ))) {

            if (input == null) {
                throw new IOException(
                        "Cannot read GIF: " + relativePath
                );
            }

            ImageReader reader =
                    ImageIO.getImageReadersByFormatName("gif")
                            .next();

            try {
                reader.setInput(input);

                Node streamMetadata =
                        reader.getStreamMetadata()
                                .getAsTree(
                                        "javax_imageio_gif_stream_1.0"
                                );

                Node screen =
                        child(
                                streamMetadata,
                                "LogicalScreenDescriptor"
                        );

                int width =
                        value(
                                screen,
                                "logicalScreenWidth",
                                1
                        );

                int height =
                        value(
                                screen,
                                "logicalScreenHeight",
                                1
                        );

                BufferedImage canvas =
                        new BufferedImage(
                                width,
                                height,
                                BufferedImage.TYPE_INT_ARGB
                        );

                int count = reader.getNumImages(true);

                if (count == 0) {
                    throw new IOException(
                            "Empty GIF: " + relativePath
                    );
                }

                BufferedImage[] frames =
                        new BufferedImage[count];

                int[] delays =
                        new int[count];

                for (int i = 0; i < count; i++) {

                    Node metadata =
                            reader.getImageMetadata(i)
                                    .getAsTree(
                                            "javax_imageio_gif_image_1.0"
                                    );

                    Node descriptor =
                            child(
                                    metadata,
                                    "ImageDescriptor"
                            );

                    Node control =
                            child(
                                    metadata,
                                    "GraphicControlExtension"
                            );

                    int x =
                            value(
                                    descriptor,
                                    "imageLeftPosition",
                                    0
                            );

                    int y =
                            value(
                                    descriptor,
                                    "imageTopPosition",
                                    0
                            );

                    int frameWidth =
                            value(
                                    descriptor,
                                    "imageWidth",
                                    width
                            );

                    int frameHeight =
                            value(
                                    descriptor,
                                    "imageHeight",
                                    height
                            );

                    BufferedImage previous =
                            copy(canvas);

                    Graphics2D graphics =
                            canvas.createGraphics();

                    graphics.drawImage(
                            reader.read(i),
                            x,
                            y,
                            null
                    );

                    graphics.dispose();

                    BufferedImage frame =
                            copy(canvas);

                    removeBackground(frame);

                    frames[i] = frame;

                    delays[i] =
                            Math.max(
                                    20,
                                    value(
                                            control,
                                            "delayTime",
                                            10
                                    ) * 10
                            );

                    String disposal =
                            attribute(
                                    control,
                                    "disposalMethod",
                                    "none"
                            );

                    if ("restoreToBackgroundColor"
                            .equals(disposal)) {

                        graphics =
                                canvas.createGraphics();

                        graphics.setComposite(
                                AlphaComposite.Clear
                        );

                        graphics.fillRect(
                                x,
                                y,
                                frameWidth,
                                frameHeight
                        );

                        graphics.dispose();

                    } else if ("restoreToPrevious"
                            .equals(disposal)) {

                        canvas = previous;
                    }
                }

                Rectangle body =
                        BattleArt.bounds(frames[0]);

                return new BattleArt.Clip(
                        frames,
                        delays,
                        body.getCenterX(),
                        body.getMaxY()
                );

            } finally {
                reader.dispose();
            }
        }
    }

    private static void removeBackground(
            BufferedImage image) {

        int width = image.getWidth();
        int height = image.getHeight();

        int colour = image.getRGB(0, 0);

        if ((colour >>> 24) == 0) {
            return;
        }

        if (image.getRGB(width - 1, 0) != colour
                || image.getRGB(0, height - 1) != colour
                || image.getRGB(
                width - 1,
                height - 1
        ) != colour) {

            return;
        }

        int[] queue =
                new int[width * height];

        int head = 0;
        int tail = 0;

        for (int x = 0; x < width; x++) {

            tail = enqueue(
                    image,
                    x,
                    0,
                    colour,
                    queue,
                    tail
            );

            tail = enqueue(
                    image,
                    x,
                    height - 1,
                    colour,
                    queue,
                    tail
            );
        }

        for (int y = 0; y < height; y++) {

            tail = enqueue(
                    image,
                    0,
                    y,
                    colour,
                    queue,
                    tail
            );

            tail = enqueue(
                    image,
                    width - 1,
                    y,
                    colour,
                    queue,
                    tail
            );
        }

        while (head < tail) {

            int index = queue[head++];

            int x = index % width;
            int y = index / width;

            if (x > 0) {
                tail = enqueue(
                        image,
                        x - 1,
                        y,
                        colour,
                        queue,
                        tail
                );
            }

            if (x + 1 < width) {
                tail = enqueue(
                        image,
                        x + 1,
                        y,
                        colour,
                        queue,
                        tail
                );
            }

            if (y > 0) {
                tail = enqueue(
                        image,
                        x,
                        y - 1,
                        colour,
                        queue,
                        tail
                );
            }

            if (y + 1 < height) {
                tail = enqueue(
                        image,
                        x,
                        y + 1,
                        colour,
                        queue,
                        tail
                );
            }
        }
    }

    private static int enqueue(
            BufferedImage image,
            int x,
            int y,
            int colour,
            int[] queue,
            int tail) {

        if (image.getRGB(x, y) == colour) {

            image.setRGB(x, y, 0);

            queue[tail++] =
                    y * image.getWidth() + x;
        }

        return tail;
    }

    private static BufferedImage copy(
            BufferedImage source) {

        BufferedImage result =
                new BufferedImage(
                        source.getWidth(),
                        source.getHeight(),
                        BufferedImage.TYPE_INT_ARGB
                );

        Graphics2D graphics =
                result.createGraphics();

        graphics.drawImage(
                source,
                0,
                0,
                null
        );

        graphics.dispose();

        return result;
    }

    private static Node child(
            Node parent,
            String name) {

        if (parent == null) {
            return null;
        }

        for (Node node = parent.getFirstChild();
             node != null;
             node = node.getNextSibling()) {

            if (name.equals(node.getNodeName())) {
                return node;
            }
        }

        return null;
    }

    private static String attribute(
            Node node,
            String name,
            String fallback) {

        if (node == null
                || node.getAttributes() == null) {

            return fallback;
        }

        Node result =
                node.getAttributes()
                        .getNamedItem(name);

        return result == null
                ? fallback
                : result.getNodeValue();
    }

    private static int value(
            Node node,
            String name,
            int fallback) {

        return Integer.parseInt(
                attribute(
                        node,
                        name,
                        Integer.toString(fallback)
                )
        );
    }
}
