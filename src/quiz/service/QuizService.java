package quiz.service;

import quiz.exception.DataFileException;
import quiz.model.Question;
import quiz.model.Quiz;
import quiz.model.QuizResult;
import quiz.repository.FileRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Handles quiz creation, scoring, and saving finished attempts.
 */
public class QuizService {
    private final QuestionService questions;
    private final FileRepository<QuizResult> results;

    public QuizService(QuestionService questions, FileRepository<QuizResult> results) {
        this.questions = questions;
        this.results = results;
    }

    public Quiz createQuiz(String category, int count, int minutes) {
        List<Question> pool = new ArrayList<>(questions.byCategory(category));
        if (pool.isEmpty()) {
            return null;
        }
        Collections.shuffle(pool);
        return new Quiz(pool.stream().limit(count).toList(), minutes);
    }

    public double score(Quiz quiz, ScoringStrategy strategy) {
        return quiz.getQuestions().stream()
                .mapToDouble(q -> strategy.score(q, quiz.answerFor(q)))
                .sum();
    }

    public QuizResult finish(Quiz quiz, String player, String category, ScoringStrategy strategy)
            throws DataFileException {
        int max = quiz.getQuestions().stream().mapToInt(Question::getPoints).sum();
        QuizResult result = QuizResult.create(
                player,
                category == null ? "ALL" : category,
                Math.round(score(quiz, strategy) * 10) / 10.0,
                max
        );
        results.add(result);
        return result;
    }
}
