package quiz.model;

import quiz.exception.InvalidQuestionException;
import quiz.repository.Storable;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Base abstract class for all quiz question types.
 */
public abstract class Question implements Storable, Comparable<Question> {
    private final String id;
    private final String category;
    private final String text;
    private final int points;
    private final List<String> options;
    private final Set<Integer> correct;

    protected Question(String id, String category, int points, String text,
                       List<String> options, Set<Integer> correct) {
        if (id == null || id.isBlank() || category == null || category.isBlank()
                || text == null || text.isBlank()) {
            throw new InvalidQuestionException("Id, category and text must not be empty");
        }
        if (points < 1 || points > 100) {
            throw new InvalidQuestionException("Points must be from 1 to 100");
        }
        if (options == null || options.size() < 2) {
            throw new InvalidQuestionException("At least 2 options are needed");
        }
        if (correct == null || correct.isEmpty()
                || correct.stream().anyMatch(n -> n < 1 || n > options.size())) {
            throw new InvalidQuestionException("Correct option numbers must be from 1 to " + options.size());
        }
        String all = id + category + text + String.join("", options);
        if (all.contains(";") || all.contains("|")) {
            throw new InvalidQuestionException("The characters ; and | are not allowed");
        }
        this.id = id.strip();
        this.category = category.strip();
        this.text = text.strip();
        this.points = points;
        this.options = List.copyOf(options);
        this.correct = new TreeSet<>(correct);
    }

    public abstract String getType();

    public abstract double correctness(Set<Integer> selected);

    public boolean allowsMultiple() {
        return false;
    }

    public boolean isCorrect(Set<Integer> selected) {
        return correctness(selected) == 1.0;
    }

    public String display() {
        StringBuilder sb = new StringBuilder(text);
        for (int i = 0; i < options.size(); i++) {
            sb.append("\n  ").append(i + 1).append(") ").append(options.get(i));
        }
        return sb.toString();
    }

    @Override
    public String toCsv() {
        String numbers = String.join(",", correct.stream().map(String::valueOf).toList());
        return String.join(";", getType(), id, category, String.valueOf(points), text,
                String.join("|", options), numbers);
    }

    @Override
    public String getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public String getText() {
        return text;
    }

    public int getPoints() {
        return points;
    }

    public int getOptionCount() {
        return options.size();
    }

    protected Set<Integer> getCorrect() {
        return Collections.unmodifiableSet(correct);
    }

    @Override
    public int compareTo(Question other) {
        int byCategory = category.compareTo(other.category);
        return byCategory != 0 ? byCategory : id.compareTo(other.id);
    }

    @Override
    public String toString() {
        return "[" + id + "] " + category + " | " + getType() + " | " + points + " pt | " + text;
    }
}
