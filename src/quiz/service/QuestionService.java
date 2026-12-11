package quiz.service;

import quiz.exception.DataFileException;
import quiz.model.Question;
import quiz.repository.FileRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Manages the question bank: CRUD operations, filtering, and search.
 */
public class QuestionService {
    private final FileRepository<Question> repository;

    public QuestionService(FileRepository<Question> repository) {
        this.repository = repository;
    }

    public void add(Question question) throws DataFileException {
        repository.add(question);
    }

    public boolean remove(String id) throws DataFileException {
        return repository.remove(id);
    }

    public List<Question> listAll() {
        return repository.findAll().stream()
                .sorted()
                .toList();
    }

    public List<Question> search(String keyword) {
        return repository.findAll().stream()
                .filter(q -> q.getText().toLowerCase().contains(keyword.toLowerCase()))
                .sorted(Comparator.comparingInt(Question::getPoints).reversed())
                .toList();
    }

    public List<Question> byCategory(String category) {
        return repository.findAll().stream()
                .filter(q -> category == null || q.getCategory().equalsIgnoreCase(category))
                .toList();
    }

    public Set<String> categories() {
        return repository.findAll().stream()
                .map(Question::getCategory)
                .collect(Collectors.toCollection(TreeSet::new));
    }

    public String nextId() {
        int max = repository.findAll().stream()
                .map(Question::getId)
                .filter(id -> id.matches("Q\\d+"))
                .mapToInt(id -> Integer.parseInt(id.substring(1)))
                .max()
                .orElse(0);
        return "Q" + (max + 1);
    }
}
