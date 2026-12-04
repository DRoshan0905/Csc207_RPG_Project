# Rendering the battle soundtrack

From the repository root, run `java tools/RenderSoundtrack.java` with JDK 11 or later. The tool writes all 25 loops to `target/rendered-soundtrack/`. Supply a directory argument to change the destination.

The game plays the original bundled recordings in `src/main/resources/music/`. The renderer uses the same scores, instruments, timing and loop lengths. Fresh renders use Java's seeded noise generator for percussion, so their sample bytes can differ from the originals.
