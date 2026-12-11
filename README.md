# Quiz Application (Java OOP)

A console-based timed quiz and exam management system written in Java. Supports single-choice, multiple-choice, and true/false questions, configurable scoring strategies, CSV file persistence, and statistics reporting.

## Features

- **Timed quiz mode** with category filtering and question count selection
- **Three question types**: Single Choice (`SINGLE`), Multiple Choice (`MULTI`), and True/False (`TRUEFALSE`)
- **Two scoring strategies**:
  - *All or Nothing*: full points only if all correct options are chosen
  - *Partial Credit*: proportional points for multi-choice questions
- **Question bank management**: list, add, remove, and keyword search (sorted by points)
- **Statistics & leaderboard**: average percentage by category and top 5 results
- **CSV persistence**: loads and saves questions (`data/questions.csv`) and results (`data/results.csv`) using `java.nio.file.Path` and `Files`

## Architecture & OOP Design

The project is organized into 6 packages:

- `quiz.app` — `Main` entry point and default question initialization
- `quiz.model` — `Question` (abstract), `SingleChoiceQuestion`, `MultiChoiceQuestion`, `TrueFalseQuestion` (3-level hierarchy), `QuestionFactory`, `Quiz`, `QuizResult`
- `quiz.repository` — `Storable` interface and generic `FileRepository<T extends Storable>`
- `quiz.service` — `QuestionService`, `QuizService`, `StatisticsService`, `ScoringStrategy` interface with `AllOrNothingScoring` and `PartialCreditScoring`
- `quiz.exception` — `DataFileException` (checked) and `InvalidQuestionException` (unchecked)
- `quiz.ui` — `ConsoleUI` menu and input validation

### Design Patterns Used

- **Strategy**: `ScoringStrategy` allows switching scoring rules at runtime (`AllOrNothingScoring`, `PartialCreditScoring`)
- **Factory**: `QuestionFactory` constructs concrete `Question` subclasses from parameters or CSV lines
- **Repository**: `FileRepository<T extends Storable>` abstracts CSV file loading/saving for any `Storable` entity

## Requirements

- **JDK 17** or newer

## How to Build and Run

### Windows (PowerShell)

```powershell
javac -d out (Get-ChildItem -Path src -Filter *.java -Recurse).FullName
java -cp out quiz.app.Main
```

### Linux / macOS

```bash
javac -d out $(find src -name "*.java")
java -cp out quiz.app.Main
```

Optional: pass a custom data directory as the first argument (`java -cp out quiz.app.Main custom_data`).

## UML Class Diagram

See ![docs/uml-class-diagram.png](docs/uml-class-diagram.png) (source in [docs/uml-class-diagram.puml](docs/uml-class-diagram.puml)).

## Screenshots

![Main menu](docs/screenshots/menu.png)

![Quiz session](docs/screenshots/quiz.png)

![Statistics](docs/screenshots/stats.png)
