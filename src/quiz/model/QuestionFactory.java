package quiz.model;

import quiz.exception.InvalidQuestionException;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Factory for creating Question instances directly or from CSV rows.
 */
public final class QuestionFactory {
    private QuestionFactory() {
    }

    public static Question create(String type, String id, String category, int points, String text,
                                  List<String> options, Set<Integer> correct) {
        return switch (type) {
            case "SINGLE" -> new SingleChoiceQuestion(id, category, points, text, options, correct);
            case "MULTI" -> new MultiChoiceQuestion(id, category, points, text, options, correct);
            case "TRUEFALSE" -> new TrueFalseQuestion(id, category, points, text, correct.contains(1));
            default -> throw new InvalidQuestionException("Unknown question type: " + type);
        };
    }

    public static Question fromCsv(String line) {
        String[] fields = line.split(";", -1);
        if (fields.length != 7) {
            throw new InvalidQuestionException("Expected 7 fields but found " + fields.length);
        }
        try {
            Set<Integer> correct = new TreeSet<>();
            for (String number : fields[6].split(",")) {
                correct.add(Integer.parseInt(number.trim()));
            }
            return create(
                    fields[0],
                    fields[1],
                    fields[2],
                    Integer.parseInt(fields[3].trim()),
                    fields[4],
                    List.of(fields[5].split("\\|")),
                    correct
            );
        } catch (NumberFormatException e) {
            throw new InvalidQuestionException("Points and correct options must be numbers");
        }
    }
}
