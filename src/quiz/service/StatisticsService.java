package quiz.service;

import quiz.model.QuizResult;
import quiz.repository.FileRepository;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Aggregates quiz results into category averages and top leaderboards.
 */
public class StatisticsService {
    private final FileRepository<QuizResult> results;

    public StatisticsService(FileRepository<QuizResult> results) {
        this.results = results;
    }

    public Map<String, Double> averageByCategory() {
        return results.findAll().stream()
                .collect(Collectors.groupingBy(
                        QuizResult::getCategory,
                        TreeMap::new,
                        Collectors.averagingDouble(QuizResult::getPercent)
                ));
    }

    public List<QuizResult> leaderboard(int n) {
        return results.findAll().stream()
                .sorted()
                .limit(n)
                .toList();
    }
}
