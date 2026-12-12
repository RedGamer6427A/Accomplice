package dev.redgamer6427a.accomplice.service;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import dev.redgamer6427a.accomplice.feature.impl.RoundInfoReaderFeature;
import dev.redgamer6427a.accomplice.model.DeathCause;
import dev.redgamer6427a.accomplice.model.GameData;
import dev.redgamer6427a.accomplice.model.Team;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.client.Minecraft;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

@Slf4j
public class GameRecordsService {

    private final ReentrantLock lock = new ReentrantLock();
    private final Gson gson = new Gson(); // compact output, no pretty printing: one object = one line
    @Getter
    private final Map<Integer, GameData> games = new LinkedHashMap<>();

    private Path folder() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("accomplice");
    }

    private Path file() {
        return folder().resolve("games.jsonl");
    }

    /**
     * Loads data from persistent storage. Malformed lines are skipped.
     * If any were found, the file is rewritten clean so later appends are not glued onto a truncated line.
     */
    public void load() {
        lock.lock();

        try {
            Path file = file();

            if (!Files.exists(file)) {
                return;
            }

            Map<Integer, GameData> loaded = new LinkedHashMap<>();
            boolean corrupt = false;

            try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank()) continue;

                    try {
                        GameData game = gson.fromJson(line, GameData.class);
                        if (game == null) {
                            corrupt = true;
                            continue;
                        }
                        loaded.put(game.id(), game);
                    } catch (JsonSyntaxException e) {
                        corrupt = true;
                        log.warn("Skipping malformed line in {}", file.getFileName());
                    }
                }
            }

            games.clear();
            games.putAll(loaded);

            if (corrupt) {
                writeAllLocked();
            }
            fixData();
        } catch (IOException e) {
            log.error("Failed to load game records", e);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Replaces the file with every game currently loaded.
     * Skipped if the map is empty, so that a failed load can never wipe existing data.
     */
    public void saveAll() {
        lock.lock();

        try {
            if (games.isEmpty()) return;
            writeAllLocked();
        } catch (IOException e) {
            log.error("Failed to save game records", e);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Saves a game by appending one line, ignoring the id if it is already stored.
     * @param game the game to store.
     */
    public void saveGame(GameData game) {
        if (game == null) return;

        lock.lock();

        try {
            if (games.containsKey(game.id())) return;

            Files.createDirectories(folder());

            try (BufferedWriter writer = Files.newBufferedWriter(
                    file(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND
            )) {
                writer.write(gson.toJson(game));
                writer.newLine();
            }

            games.put(game.id(), game);
        } catch (IOException e) {
            log.error("Failed to save game record {}", game.id(), e);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Writes all games to a temp file, then atomically moves it over the actual file.
     */
    public void writeAllLocked() throws IOException {
        Files.createDirectories(folder());

        Path file = file();
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");

        try (BufferedWriter writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
            for (GameData game : games.values()) {
                writer.write(gson.toJson(game));
                writer.newLine();
            }
        }

        try {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (java.nio.file.AtomicMoveNotSupportedException e) {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * Replaces all unknown deaths if possible.
     * It only writes to the file if it actually finds something it can fix.
     * Only call this with clean data!
     */
    private void fixData() {
        try {
            int changedSomething = 0;
            for (Map.Entry<Integer, GameData> entry : games.entrySet()) {
                for (GameData.GameDataPlayer player : new ArrayList<>(entry.getValue().players())) {
                    if (player.deathCause() == DeathCause.UNKNOWN && player.killer() != null) {
                        RoundInfoReaderFeature.KillCauseResult killCauseResult =
                                RoundInfoReaderFeature.getKillCauseResult(
                                player.killer());
                        if (killCauseResult.deathCause() != DeathCause.UNKNOWN) {
                            entry.getValue().players().remove(player);
                            entry.getValue()
                                 .players()
                                 .add(new GameData.GameDataPlayer(
                                         player.name(), player.role(),
                                         killCauseResult.deathCause(),
                                         killCauseResult.killer(), player.bodyStatus()
                                 ));
                            changedSomething++;
                        }
                    }
                }
            }

            if (changedSomething > 0) {

                if (changedSomething == 1) log.info("Fixed 1 player's data.");
                else log.info("Fixed {} players' data.", changedSomething);
                saveAll();
            }


            changedSomething = 0;
            for (Map.Entry<Integer, GameData> entry : new ArrayList<>(games.entrySet())) {
                Team winningTeam = entry.getValue().winningTeam();
                if (winningTeam == null) {
                    games.remove(entry.getKey());

                    for (GameData.GameDataPlayer player : entry.getValue().players()) {
                        if (player.bodyStatus().isDead() || player.role() == null) continue;
                        winningTeam = player.role().getTeam();
                        if (winningTeam == Team.FIENDS) break;
                    }


                    if (winningTeam == null) continue;

                    games.put(
                            entry.getKey(), new GameData(
                                    entry.getValue().id(), entry.getValue().time(), entry.getValue().players(),
                                    entry.getValue().startedAt(), entry.getValue().endedAt(),
                                    winningTeam
                            )
                    );
                    changedSomething++;
                }
            }

            if (changedSomething > 0) {

                if (changedSomething == 1) log.info("Fixed 1 round's data.");
                else log.info("Fixed {} rounds' data.", changedSomething);
                saveAll();
            }

        } catch (Exception e) {
            log.error("Failed to fix data", e);
        }

    }

}