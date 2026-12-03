package use_case.music;

import entity.Battle;
import entity.Fighter;
import use_case.encounter.Encounter;
import java.util.Locale;

/** Selects music from the actual encounter, including when restoring a save. */
public final class BattleMusic {
    private final MusicPlayer player;

    public BattleMusic(MusicPlayer player) {
        this.player = player;
    }

    public void enter(Battle battle, int backgroundId) {
        if (battle.isEnded()) {
            player.stop();
            return;
        }
        if (backgroundId < 1 || backgroundId > Encounter.BACKGROUNDS) {
            throw new IllegalArgumentException("Unknown battle background: " + backgroundId);
        }
        String track = battle.getEnemies().stream().anyMatch(Fighter::isBoss)
                ? "boss" : String.format(Locale.ROOT, "%02d", backgroundId);
        player.play(track);
    }

    public void leave() {
        player.stop();
    }

    public void close() {
        player.close();
    }
}
