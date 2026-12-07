package data_access;

import rendering.BattleArt;
import entity.Battle;
import entity.Fighter;
import entity.HeroDefinition;
import entity.EnemyDefinition;
import use_case.encounter.Encounter;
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

import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.Path;

import java.util.HashMap;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Map;

/**
 * Loads characters, enemies, backgrounds, and animations
 * from the Superpowers RPG Battle System asset repository.
 */
public class GameDataAccessObject implements GameDataAccessInterface {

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

    private static final Path CACHE =
            Path.of("superpowers-cache");

    private static final Map<HeroDefinition, Integer> SKILL_EFFECTS = Map.of(
            HeroDefinition.WARRIOR, 2, HeroDefinition.WARRIOR_TWO, 2,
            HeroDefinition.PALADIN, 8, HeroDefinition.MAGE, 11,
            HeroDefinition.BOWMAN, 3, HeroDefinition.WIZARD, 1);

    private final Path cache;
    private final GitHubAssetClient client;

    public GameDataAccessObject() {
        this(CACHE, new GitHubAssetClient());
    }

    GameDataAccessObject(Path cache, GitHubAssetClient client) {
        this.cache = cache;
        this.client = client;
    }

    @Override
    public GameAssets load(GameState state) throws Exception {
        Battle restored = Battle.restore(state.battle);
        if (restored.getPlayers().size() > 5 || restored.getEnemies().size() > Encounter.ORDINARY_ENEMIES) {
            throw new IOException("The saved encounter has too many fighters.");
        }
        GameAssets game = load(new Encounter(restored, state.backgroundId));
        game.inventory.restore(state.inventory, state.itemsUsed);
        return game;
    }

    @Override
    public GameAssets load(Encounter encounter) throws Exception {
        GameAssets game = new GameAssets();
        game.battle = encounter.battle;
        game.backgroundId = encounter.backgroundId;
        game.background = image("backgrounds/" + game.backgroundId + ".png");

        Map<String, BattleArt.Art> byId = new HashMap<>();
        for (Fighter hero : game.battle.getPlayers()) {
            BattleArt.Art art = byId.get(hero.assetId);
            if (art == null) {
                art = loadHeroArt(hero.assetId);
                byId.put(hero.assetId, art);
            }
            game.art.put(hero, art);
        }
        byId.clear();
        for (Fighter enemy : game.battle.getEnemies()) {
            BattleArt.Art art = byId.get(enemy.assetId);
            if (art == null) {
                art = loadEnemyArt(enemy.assetId);
                byId.put(enemy.assetId, art);
            }
            game.art.put(enemy, art);
        }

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

    private BattleArt.Art loadHeroArt(String id) throws Exception {
        for (HeroDefinition hero : HeroDefinition.values()) {
            if (hero.id.equals(id)) {
                boolean mirror = hero != HeroDefinition.WARRIOR && hero != HeroDefinition.WARRIOR_TWO;
                BattleArt.Art art = loadArt("char/" + id + "/", mirror);
                art.skillEffect = gif("fx/" + SKILL_EFFECTS.get(hero) + ".gif");
                return art;
            }
        }
        throw new IOException("Unsupported hero asset: " + id);
    }

    private BattleArt.Art loadEnemyArt(String id) throws Exception {
        for (EnemyDefinition enemy : EnemyDefinition.values()) {
            if (enemy.id.equals(id)) {
                return loadArt("monster/" + id + "/", false);
            }
        }
        throw new IOException("Unsupported enemy asset: " + id);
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

    byte[] bytes(String relativePath)
            throws Exception {

        Path file = cache.resolve(relativePath);

        if (Files.isRegularFile(file)) {
            return Files.readAllBytes(file);
        }

        byte[] data = client.download(relativePath);

        validateImage(relativePath, data);

        try {
            Files.createDirectories(file.getParent());
            Path pending = Files.createTempFile(file.getParent(), "asset-", ".tmp");
            try {
                Files.write(pending, data);
                try {
                    Files.move(pending, file, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException exception) {
                    Files.move(pending, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(pending);
            }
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

    private static void validateImage(String path, byte[] data) throws IOException {
        // Some ImageIO readers accept a partial final frame or a missing end marker.
        boolean gif = path.endsWith(".gif");
        byte[] end = gif ? new byte[]{0x3b} : new byte[]{0, 0, 0, 0, 'I', 'E', 'N', 'D',
                (byte) 0xae, 0x42, 0x60, (byte) 0x82};
        if (data.length < end.length
                || !Arrays.equals(data, data.length - end.length, data.length, end, 0, end.length)) {
            throw new IOException("Incomplete image: " + path);
        }
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(data))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw new IOException("Invalid image: " + path);
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(input);
                int frames = reader.getNumImages(true);
                if (frames < 1 || !reader.getFormatName().equalsIgnoreCase(gif ? "gif" : "png")) {
                    throw new IOException("Unexpected image format: " + path);
                }
                for (int frame = 0; frame < frames; frame++) {
                    reader.read(frame);
                }
            } finally {
                reader.dispose();
            }
        }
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
