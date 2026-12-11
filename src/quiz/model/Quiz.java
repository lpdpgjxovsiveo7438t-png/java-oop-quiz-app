package quiz.model;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Represents an active timed quiz session and the player's answers.
 */
public class Quiz {
    private final List<Question> questions;
    private final Instant deadline;
    private final Map<String, Set<Integer>> answers = new HashMap<>();

    public Quiz(List<Question> questions, int minutes) {
        this.questions = List.copyOf(questions);
        this.deadline = Instant.now().plus(Duration.ofMinutes(minutes));
    }

    public boolean isExpired() {
        return Instant.now().isAfter(deadline);
    }

    public long secondsLeft() {
        return Math.max(0, Duration.between(Instant.now(), deadline).toSeconds());
    }

    public void answer(Question question, Set<Integer> selected) {
        if (!isExpired()) {
            answers.put(question.getId(), Set.copyOf(selected));
        }
    }

    public Set<Integer> answerFor(Question question) {
        return answers.getOrDefault(question.getId(), Set.of());
    }

    public List<Question> getQuestions() {
        return questions;
    }
}
