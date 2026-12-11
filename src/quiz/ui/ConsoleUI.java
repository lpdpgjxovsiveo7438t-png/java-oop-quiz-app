package quiz.ui;

import quiz.exception.DataFileException;
import quiz.model.Question;
import quiz.model.QuestionFactory;
import quiz.model.Quiz;
import quiz.model.QuizResult;
import quiz.service.AllOrNothingScoring;
import quiz.service.PartialCreditScoring;
import quiz.service.QuestionService;
import quiz.service.QuizService;
import quiz.service.ScoringStrategy;
import quiz.service.StatisticsService;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;

/**
 * Interactive console interface for running quizzes and managing questions.
 */
public class ConsoleUI {
    private final Scanner in;
    private final QuestionService questionService;
    private final QuizService quizService;
    private final StatisticsService statistics;

    public ConsoleUI(Scanner in, QuestionService questionService, QuizService quizService,
                     StatisticsService statistics) {
        this.in = in;
        this.questionService = questionService;
        this.quizService = quizService;
        this.statistics = statistics;
    }

    public void run() {
        try {
            int choice = -1;
            while (choice != 0) {
                System.out.println("\n1) Start quiz  2) List questions  3) Add question  4) Remove question"
                        + "  5) Search  6) Statistics  0) Exit");
                choice = readInt("Choose: ", 0, 6);
                try {
                    switch (choice) {
                        case 1 -> startQuiz();
                        case 2 -> questionService.listAll().forEach(System.out::println);
                        case 3 -> addQuestion();
                        case 4 -> removeQuestion();
                        case 5 -> search();
                        case 6 -> showStatistics();
                        default -> {
                        }
                    }
                } catch (DataFileException | IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed.");
        }
    }

    private void startQuiz() throws DataFileException {
        String player = readText("Your name: ");
        System.out.println("Categories: " + questionService.categories());
        String category = readText("Category (Enter = all): ");
        category = category.isEmpty() ? null : category;
        int count = readInt("Number of questions (1-50): ", 1, 50);
        int minutes = readInt("Time limit in minutes (1-60): ", 1, 60);
        ScoringStrategy strategy = readInt("Scoring: 1) all or nothing  2) partial credit: ", 1, 2) == 1
                ? new AllOrNothingScoring() : new PartialCreditScoring();

        Quiz quiz = quizService.createQuiz(category, count, minutes);
        if (quiz == null) {
            System.out.println("No questions found for this category.");
            return;
        }
        int number = 0;
        for (Question question : quiz.getQuestions()) {
            if (quiz.isExpired()) {
                System.out.println("\n*** Time is up! ***");
                break;
            }
            System.out.printf("%n#%d of %d (%d pt, %d s left)%n%s%n", ++number, quiz.getQuestions().size(),
                    question.getPoints(), quiz.secondsLeft(), question.display());
            quiz.answer(question, readAnswer(question));
        }

        QuizResult result = quizService.finish(quiz,
                player.isEmpty() ? "anonymous" : player.replace(';', ' '),
                category, strategy);
        System.out.println("\nResult (" + strategy.getName() + "): " + result);
        for (Question question : quiz.getQuestions()) {
            if (!question.isCorrect(quiz.answerFor(question))) {
                System.out.println(" wrong: " + question.getText() + " -> your answer " + quiz.answerFor(question));
            }
        }
    }

    private Set<Integer> readAnswer(Question question) {
        while (true) {
            String line = readText("Your answer: ");
            Set<Integer> selected = new TreeSet<>();
            try {
                for (String part : line.split("[,\\s]+")) {
                    if (!part.isEmpty()) {
                        selected.add(Integer.parseInt(part));
                    }
                }
                if (selected.stream().anyMatch(n -> n < 1 || n > question.getOptionCount())) {
                    System.out.println("Choose numbers from 1 to " + question.getOptionCount());
                } else if (selected.size() > 1 && !question.allowsMultiple()) {
                    System.out.println("Only one answer is allowed here");
                } else {
                    return selected;
                }
            } catch (NumberFormatException e) {
                System.out.println("Enter numbers only, e.g. 2 or 1,3");
            }
        }
    }

    private void addQuestion() throws DataFileException {
        int typeNumber = readInt("Type: 1) single  2) multiple  3) true/false: ", 1, 3);
        String type = new String[]{"SINGLE", "MULTI", "TRUEFALSE"}[typeNumber - 1];
        String category = readText("Category: ");
        String text = readText("Question: ");
        int points = readInt("Points (1-100): ", 1, 100);

        List<String> options = new ArrayList<>();
        Set<Integer> correct = new TreeSet<>();
        if (typeNumber == 3) {
            correct.add(readInt("Correct: 1) True  2) False: ", 1, 2));
        } else {
            String option;
            while (!(option = readText("Option " + (options.size() + 1) + " (Enter = finish): ")).isEmpty()) {
                options.add(option);
            }
            try {
                for (String number : readText("Correct option numbers, e.g. 2 or 1,3: ").split("[,\\s]+")) {
                    correct.add(Integer.parseInt(number));
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Correct options must be numbers");
            }
        }
        Question question = QuestionFactory.create(type, questionService.nextId(), category, points, text,
                options, correct);
        questionService.add(question);
        System.out.println("Added " + question.getId());
    }

    private void removeQuestion() throws DataFileException {
        String id = readText("Id to remove (e.g. Q3): ");
        System.out.println(questionService.remove(id) ? "Removed." : "No question with id " + id);
    }

    private void search() {
        List<Question> found = questionService.search(readText("Keyword: "));
        System.out.println(found.size() + " found");
        found.forEach(System.out::println);
    }

    private void showStatistics() {
        List<QuizResult> top = statistics.leaderboard(5);
        if (top.isEmpty()) {
            System.out.println("No results yet.");
            return;
        }
        System.out.println("Average by category:");
        statistics.averageByCategory().forEach((name, avg) -> System.out.printf("  %-12s %.1f%%%n", name, avg));
        System.out.println("Top 5:");
        top.forEach(r -> System.out.println("  " + r));
    }

    private String readText(String prompt) {
        System.out.print(prompt);
        return in.nextLine().strip();
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(readText(prompt));
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Enter a number from " + min + " to " + max);
            } catch (NumberFormatException e) {
                System.out.println("That is not a number");
            }
        }
    }
}
