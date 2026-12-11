package quiz.app;

import quiz.exception.DataFileException;
import quiz.model.Question;
import quiz.model.QuestionFactory;
import quiz.model.QuizResult;
import quiz.repository.FileRepository;
import quiz.service.QuestionService;
import quiz.service.QuizService;
import quiz.service.StatisticsService;
import quiz.ui.ConsoleUI;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

/**
 * Application entry point that initializes repositories, services, and console UI.
 */
public class Main {
    public static void main(String[] args) {
        Path dir = Path.of(args.length > 0 ? args[0] : "data");
        Path questionsFile = dir.resolve("questions.csv");
        FileRepository<Question> questionRepo = new FileRepository<>(questionsFile, QuestionFactory::fromCsv);
        FileRepository<QuizResult> resultRepo = new FileRepository<>(dir.resolve("results.csv"), QuizResult::fromCsv);

        try (Scanner scanner = new Scanner(System.in)) {
            if (Files.exists(questionsFile)) {
                questionRepo.load();
            } else {
                for (Question question : defaultQuestions()) {
                    questionRepo.add(question);
                }
            }
            resultRepo.load();

            questionRepo.getWarnings().forEach(w -> System.out.println("Warning (questions): " + w));
            resultRepo.getWarnings().forEach(w -> System.out.println("Warning (results): " + w));

            QuestionService questionService = new QuestionService(questionRepo);
            new ConsoleUI(
                    scanner,
                    questionService,
                    new QuizService(questionService, resultRepo),
                    new StatisticsService(resultRepo)
            ).run();
        } catch (DataFileException e) {
            System.out.println("Fatal: " + e.getMessage());
        } finally {
            System.out.println("Goodbye!");
        }
    }

    private static List<Question> defaultQuestions() {
        return List.of(
                QuestionFactory.create("SINGLE", "Q1", "Java OOP", 5,
                        "Which keyword is used to inherit from a class in Java?",
                        List.of("implements", "extends", "inherits", "super"), Set.of(2)),
                QuestionFactory.create("SINGLE", "Q2", "Java OOP", 5,
                        "What do we call the ability of one method call to behave differently depending on the object type?",
                        List.of("Encapsulation", "Polymorphism", "Overloading", "Compilation"), Set.of(2)),
                QuestionFactory.create("TRUEFALSE", "Q3", "Java OOP", 3,
                        "An abstract class can be instantiated with new.",
                        List.of("True", "False"), Set.of(2)),
                QuestionFactory.create("MULTI", "Q4", "Java OOP", 10,
                        "Which of these are OOP pillars?",
                        List.of("Encapsulation", "Compilation", "Inheritance", "Polymorphism"), Set.of(1, 3, 4)),
                QuestionFactory.create("SINGLE", "Q5", "Java OOP", 5,
                        "Which access modifier makes a field visible only inside its own class?",
                        List.of("public", "protected", "private", "default"), Set.of(3)),
                QuestionFactory.create("TRUEFALSE", "Q6", "Java OOP", 3,
                        "A class can implement several interfaces.",
                        List.of("True", "False"), Set.of(1)),
                QuestionFactory.create("MULTI", "Q7", "Java OOP", 10,
                        "Which of these are checked exceptions?",
                        List.of("IOException", "NullPointerException", "SQLException", "ArithmeticException"),
                        Set.of(1, 3)),
                QuestionFactory.create("SINGLE", "Q8", "Java OOP", 5,
                        "Which collection does not allow duplicate elements?",
                        List.of("List", "Set", "ArrayList", "Queue"), Set.of(2)),
                QuestionFactory.create("SINGLE", "Q9", "Security", 5,
                        "What does the CIA triad stand for?",
                        List.of("Confidentiality, Integrity, Availability", "Control, Identity, Access",
                                "Cipher, Integrity, Authentication", "Confidentiality, Identity, Authorization"),
                        Set.of(1)),
                QuestionFactory.create("TRUEFALSE", "Q10", "Security", 3,
                        "SHA-256 is a reversible encryption algorithm.",
                        List.of("True", "False"), Set.of(2)),
                QuestionFactory.create("MULTI", "Q11", "Security", 10,
                        "Which of these are signs of a phishing email?",
                        List.of("Urgent threatening tone", "Link to a mismatched domain",
                                "Message from a known colleague with correct signature",
                                "Unexpected request for a password"), Set.of(1, 2, 4)),
                QuestionFactory.create("SINGLE", "Q12", "Security", 5,
                        "Why is a salt added when hashing passwords?",
                        List.of("To make the hash shorter", "To defeat precomputed rainbow tables",
                                "To encrypt the hash", "To speed up login"), Set.of(2)),
                QuestionFactory.create("TRUEFALSE", "Q13", "Security", 3,
                        "Caesar cipher is considered secure for modern use.",
                        List.of("True", "False"), Set.of(2)),
                QuestionFactory.create("SINGLE", "Q14", "General", 5,
                        "Which Java interface is used to define natural ordering of objects?",
                        List.of("Comparator", "Comparable", "Iterable", "Cloneable"), Set.of(2)),
                QuestionFactory.create("MULTI", "Q15", "General", 10,
                        "Which Stream operations are intermediate?",
                        List.of("filter", "collect", "map", "forEach"), Set.of(1, 3))
        );
    }
}
