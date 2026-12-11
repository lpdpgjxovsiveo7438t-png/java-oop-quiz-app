package quiz.service;

import quiz.model.Question;

import java.util.Set;

/**
 * Awards full points only if the answer is completely correct.
 */
public class AllOrNothingScoring implements ScoringStrategy {
    @Override
    public double score(Question question, Set<Integer> selected) {
        return question.isCorrect(selected) ? question.getPoints() : 0;
    }

    @Override
    public String getName() {
        return "all or nothing";
    }
}
