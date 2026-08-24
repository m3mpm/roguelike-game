package org.example.datalayer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.example.datalayer.dto.GameSessionDTO;
import org.example.datalayer.dto.PlayerStatsDTO;
import org.example.domain.model.GameSession;
import org.example.domain.model.PlayerStats;
import org.example.mapper.GameSessionMapper;
import org.example.mapper.PlayerStatsMapper;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Реализация репозитория для сохранения игровых данных в файловой системе.
 * Использует JSON формат для хранения игровых сессий и таблицы рекордов.
 *
 */
public class FileGameRepository implements GameRepository {

    private static final String SAVE_DIR = "saves";
    private static final String LEADERBOARD_FILE = "leaderboard.json";

    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private final String leaderboardFilePath;
    private final GameSessionMapper sessionMapper = new GameSessionMapper();
    private final PlayerStatsMapper statsMapper = new PlayerStatsMapper();

    public FileGameRepository() {
        this.leaderboardFilePath = LEADERBOARD_FILE;
    }

    @Override
    public void saveGame(GameSession session, String fileName) {
        GameSessionDTO dto = sessionMapper.toDTO(session);
        String json = gson.toJson(dto);

        try {
            Files.createDirectories(Path.of(SAVE_DIR));
            Files.writeString(Path.of(SAVE_DIR, fileName + ".json"), json);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    @Override
    public GameSession loadGame(String fileName) {
        try {
            String json = Files.readString(Path.of(SAVE_DIR, fileName + ".json"));
            GameSessionDTO dto = gson.fromJson(json, GameSessionDTO.class);
            return sessionMapper.toDomain(dto);
        } catch (IOException e) {
            System.err.println(e.getMessage());
            return null;
        }
    }

    @Override
    public void saveToLeaderboard(PlayerStats stats) {
        PlayerStatsDTO dto = statsMapper.toDTO(stats);
        saveToLeaderboard(dto);
    }

    @Override
    public List<PlayerStats> getLeaderboard() {
        try {
            List<PlayerStatsDTO> entries = loadLeaderboardEntries();

            List<PlayerStats> statsList = new ArrayList<>();
            for (PlayerStatsDTO dto : entries) {
                statsList.add(statsMapper.toDomain(dto));
            }

            return statsList;

        } catch (Exception e) {
            System.err.println("Ошибка при загрузке таблицы рекордов: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<String> getSaveFiles() throws IOException {
        Path savePath = Path.of(SAVE_DIR);
        if (!Files.exists(savePath)) {
            return List.of();
        }

        try (var files = Files.list(savePath)) {
            return files
                    .filter(f -> f.toString().endsWith(".json"))
                    .map(f -> f.getFileName().toString().replace(".json", ""))
                    .collect(Collectors.toList());
        }
    }

    public boolean deleteSave(String fileName) {
        try {
            Path filePath = Path.of(SAVE_DIR, fileName + ".json");
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            System.err.println("Ошибка при удалении сохранения: " + e.getMessage());
            return false;
        }
    }

    private void saveToLeaderboard(PlayerStatsDTO stats) {
        try {
            List<PlayerStatsDTO> entries = loadLeaderboardEntries();

            if (stats.getDate() == null) {
                stats.setDate(new Date());
            }

            entries.add(stats);

            entries.sort((a, b) -> {
                int treasureCompare = Integer.compare(b.getTreasuresCollected(), a.getTreasuresCollected());
                if (treasureCompare != 0) {
                    return treasureCompare;
                }
                return Integer.compare(b.getDepthReached(), a.getDepthReached());
            });

            if (entries.size() > 100) {
                entries = entries.subList(0, 100);
            }

            saveLeaderboardEntries(entries);

        } catch (Exception e) {
            System.err.println("Ошибка при сохранении в таблицу рекордов: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<PlayerStatsDTO> getFullLeaderboard() {
        return loadLeaderboardEntries();
    }

    private List<PlayerStatsDTO> loadLeaderboardEntries() {
        try {
            Path filePath = Path.of(leaderboardFilePath);
            if (!Files.exists(filePath)) {
                return new ArrayList<>();
            }

            String json = Files.readString(filePath);
            Type listType = new TypeToken<ArrayList<PlayerStatsDTO>>() {
            }.getType();
            List<PlayerStatsDTO> entries = gson.fromJson(json, listType);

            return entries != null ? entries : new ArrayList<>();

        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла таблицы рекордов: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private void saveLeaderboardEntries(List<PlayerStatsDTO> entries) throws IOException {
        String json = gson.toJson(entries);
        try (FileWriter writer = new FileWriter(leaderboardFilePath)) {
            writer.write(json);
        }
    }

    public void exportStats(PlayerStatsDTO stats, String fileName) throws IOException {
        String json = gson.toJson(stats);
        Files.writeString(Path.of(fileName + "_stats.json"), json);
    }

    public void clearLeaderboard() {
        try {
            saveLeaderboardEntries(new ArrayList<>());
        } catch (IOException e) {
            System.err.println("Ошибка при очистке таблицы рекордов: " + e.getMessage());
        }
    }
}