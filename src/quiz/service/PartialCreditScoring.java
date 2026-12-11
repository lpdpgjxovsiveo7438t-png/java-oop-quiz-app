package quiz.service;

import quiz.model.Question;

import java.util.Set;

/**
 * Awards points proportionally to the question's correctness ratio.
 */
public class PartialCreditScoring implements ScoringStrategy {
    @Override
    public double score(Question question, Set<Integer> selected) {
        return question.correctness(selected) * question.getPoints();
    }

    @Override
    public String getName() {
        return "partial credit";
    }
}
