package quiz.service;

import quiz.model.Question;

import java.util.Set;

/**
 * Strategy interface for calculating points awarded for a question.
 */
public interface ScoringStrategy {
    double score(Question question, Set<Integer> selected);

    String getName();
}
