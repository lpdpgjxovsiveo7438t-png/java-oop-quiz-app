package quiz.model;

import quiz.repository.Storable;

import java.util.UUID;

/**
 * Stores a completed quiz attempt and supports sorting by percentage descending.
 */
public class QuizResult implements Storable, Comparable<QuizResult> {
    private final String id;
    private final String player;
    private final String category;
    private final double score;
    private final int max;

    public QuizResult(String id, String player, String category, double score, int max) {
        if (id == null || id.isBlank() || max <= 0 || score < 0 || score > max
                || player == null || player.isBlank()
                || category == null || category.isBlank()
                || player.contains(";") || category.contains(";")) {
            throw new IllegalArgumentException("Invalid result values");
        }
        this.id = id.strip();
        this.player = player.strip();
        this.category = category.strip();
        this.score = score;
        this.max = max;
    }

    public static QuizResult create(String player, String category, double score, int max) {
        String shortId = UUID.randomUUID().toString().substring(0, 8);
        return new QuizResult(shortId, player.strip(), category, score, max);
    }

    public static QuizResult fromCsv(String line) {
        String[] fields = line.split(";", -1);
        if (fields.length != 5) {
            throw new IllegalArgumentException("Expected 5 fields but found " + fields.length);
        }
        return new QuizResult(
                fields[0],
                fields[1],
                fields[2],
                Double.parseDouble(fields[3]),
                Integer.parseInt(fields[4])
        );
    }

    @Override
    public String getId() {
        return id;
    }

    public String getPlayer() {
        return player;
    }

    public String getCategory() {
        return category;
    }

    public double getScore() {
        return score;
    }

    public int getMax() {
        return max;
    }

    public double getPercent() {
        return score * 100.0 / max;
    }

    @Override
    public String toCsv() {
        return String.join(";", id, player, category, String.valueOf(score), String.valueOf(max));
    }

    @Override
    public int compareTo(QuizResult other) {
        return Double.compare(other.getPercent(), getPercent());
    }

    @Override
    public String toString() {
        return String.format("%-10s %-10s %.1f/%d (%.0f%%)", player, category, score, max, getPercent());
    }
}
