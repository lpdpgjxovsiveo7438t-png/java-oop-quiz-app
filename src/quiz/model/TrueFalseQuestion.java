package quiz.model;

import java.util.List;
import java.util.Set;

/**
 * Specialized single-choice question with fixed True/False options.
 */
public class TrueFalseQuestion extends SingleChoiceQuestion {
    public TrueFalseQuestion(String id, String category, int points, String text, boolean answer) {
        super(id, category, points, text, List.of("True", "False"), Set.of(answer ? 1 : 2));
    }

    @Override
    public String getType() {
        return "TRUEFALSE";
    }
}
