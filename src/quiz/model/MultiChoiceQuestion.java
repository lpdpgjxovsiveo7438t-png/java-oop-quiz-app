package quiz.model;

import quiz.exception.InvalidQuestionException;

import java.util.List;
import java.util.Set;

/**
 * Question with two or more correct options supporting partial credit.
 */
public class MultiChoiceQuestion extends Question {
    public MultiChoiceQuestion(String id, String category, int points, String text,
                               List<String> options, Set<Integer> correct) {
        super(id, category, points, text, options, correct);
        if (correct.size() < 2) {
            throw new InvalidQuestionException("A multiple choice question needs 2 or more correct options");
        }
    }

    @Override
    public String getType() {
        return "MULTI";
    }

    @Override
    public boolean allowsMultiple() {
        return true;
    }

    @Override
    public double correctness(Set<Integer> selected) {
        long hits = selected.stream().filter(getCorrect()::contains).count();
        long wrong = selected.size() - hits;
        return Math.max(0, (double) (hits - wrong) / getCorrect().size());
    }

    @Override
    public String display() {
        return super.display() + "\n  (choose all that apply, e.g. 1,3)";
    }
}
