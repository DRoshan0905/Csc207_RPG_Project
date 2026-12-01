package data_access;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.Strictness;
import entity.GameState;
import use_case.save_load.GameSaveRepository;

import java.io.IOException;
import java.io.Writer;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

/** One local save slot. JSON and filesystem details stay outside the use cases. */
public final class JsonGameSaveRepository implements GameSaveRepository {
    private final Path file;
    private final Gson gson = new GsonBuilder().setPrettyPrinting()
            .setStrictness(Strictness.STRICT).create();

    public JsonGameSaveRepository(Path file) {
        this.file = file.toAbsolutePath();
    }

    @Override
    public boolean exists() {
        return Files.isRegularFile(file);
    }

    @Override
    public void save(GameState state) throws IOException {
        state.validate();
        Files.createDirectories(file.getParent());
        Path temporary = Files.createTempFile(file.getParent(), ".save-", ".tmp");
        try {
            try (FileChannel channel = FileChannel.open(temporary, StandardOpenOption.WRITE);
                 Writer writer = Channels.newWriter(channel, StandardCharsets.UTF_8)) {
                gson.toJson(state, writer);
                writer.flush();
                channel.force(true);
            }
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
