package model;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class EpisodeRepository {
    private List<Episode> episodes = new ArrayList<>();
    private static final String FILE_NAME = "episodes.txt";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public List<Episode> getEpisodes() {
        return episodes;
    }

    public Episode createEpisode(String type, String title, int durationMinutes) {
        String id = UUID.randomUUID().toString();
        Episode episode;
        if ("Regular".equals(type)) {
            episode = new RegularEpisode(id, title, durationMinutes);
        } else if ("Bonus".equals(type)) {
            episode = new BonusEpisode(id, title, durationMinutes);
        } else {
            throw new IllegalArgumentException("Invalid episode type: " + type);
        }
        episodes.add(episode);
        return episode;
    }

    public void scheduleEpisode(Episode episode, LocalDateTime dateTime) throws ScheduleConflictException {
        for (Episode e : episodes) {
            if (e != episode && e.getScheduledDateTime() != null && e.getScheduledDateTime().equals(dateTime)) {
                throw new ScheduleConflictException("Schedule conflict: Another episode is already scheduled at " + dateTime);
            }
        }
        episode.schedule(dateTime);
    }

    public void saveToFile() throws EpisodePersistenceException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Episode episode : episodes) {
                String scheduled = episode.getScheduledDateTime() != null ? episode.getScheduledDateTime().format(FORMATTER) : "null";
                String line = episode.getTypeLabel() + "|" + episode.getId() + "|" + episode.getTitle() + "|" + episode.getDurationMinutes() + "|" + episode.getStatus() + "|" + scheduled;
                writer.println(line);
            }
        } catch (IOException e) {
            throw new EpisodePersistenceException("Error saving episodes to file", e);
        }
    }

    public void loadFromFile() throws EpisodePersistenceException {
        episodes.clear();
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return; // No file, start empty
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length != 6) {
                    throw new EpisodePersistenceException("Invalid line format: " + line);
                }
                String type = parts[0];
                String id = parts[1];
                String title = parts[2];
                int duration = Integer.parseInt(parts[3]);
                EpisodeStatus status = EpisodeStatus.valueOf(parts[4]);
                LocalDateTime scheduled = "null".equals(parts[5]) ? null : LocalDateTime.parse(parts[5], FORMATTER);

                Episode episode;
                if ("Regular".equals(type)) {
                    episode = new RegularEpisode(id, title, duration);
                } else if ("Bonus".equals(type)) {
                    episode = new BonusEpisode(id, title, duration);
                } else {
                    throw new EpisodePersistenceException("Unknown episode type: " + type);
                }
                episode.setStatus(status);
                episode.setScheduledDateTime(scheduled);
                episodes.add(episode);
            }
        } catch (IOException | IllegalArgumentException e) {
            throw new EpisodePersistenceException("Error loading episodes from file", e);
        }
    }
}