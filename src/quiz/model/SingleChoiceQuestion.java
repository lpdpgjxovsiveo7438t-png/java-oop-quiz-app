package quiz.model;

import quiz.exception.InvalidQuestionException;

import java.util.List;
import java.util.Set;

/**
 * Question with multiple options and exactly one correct answer.
 */
public class SingleChoiceQuestion extends Question {
    public SingleChoiceQuestion(String id, String category, int points, String text,
                                List<String> options, Set<Integer> correct) {
        super(id, category, points, text, options, correct);
        if (correct.size() != 1) {
            throw new InvalidQuestionException("A single choice question has exactly 1 correct option");
        }
    }

    @Override
    public String getType() {
        return "SINGLE";
    }

    @Override
    public double correctness(Set<Integer> selected) {
        return selected.equals(getCorrect()) ? 1.0 : 0.0;
    }
}
