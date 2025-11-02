import java.util.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.Duration;

public class QuizApplication {

    private List<Question> questions;
    private int score;
    private int currentQuestionIndex;
    private Scanner scanner;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<String> userAnswers;

    public QuizApplication() {
        this.questions = new ArrayList<>();
        this.scanner = new Scanner(System.in);
        this.score = 0;
        this.currentQuestionIndex = 0;
        this.userAnswers = new ArrayList<>();
        loadQuestions();
    }

    public static void main(String[] args) {
        QuizApplication app = new QuizApplication();
        app.run();
    }

    private void loadQuestions() {
        if (!loadQuestionsFromFile()) {
            loadDefaultQuestions();
        }
    }

    private boolean loadQuestionsFromFile() {
        try {
            File file = new File("questions.txt");
            if (!file.exists()) {
                return false;
            }

            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            List<Question> loadedQuestions = new ArrayList<>();

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String questionText = line.trim();
                List<String> options = new ArrayList<>();

                for (int i = 0; i < 4; i++) {
                    String option = reader.readLine();
                    if (option == null) break;
                    options.add(option.trim());
                }

                String correctAnswer = reader.readLine();
                if (correctAnswer == null) break;

                loadedQuestions.add(new Question(questionText, options, correctAnswer.trim()));
            }

            reader.close();

            if (!loadedQuestions.isEmpty()) {
                questions = loadedQuestions;
                System.out.println("✓ Loaded " + questions.size() + " questions from questions.txt");
                return true;
            }

        } catch (IOException e) {
            System.out.println("⚠ Could not load questions from file. Using default questions.");
        }
        return false;
    }

    private void loadDefaultQuestions() {
        questions.add(new Question(
                "What is the capital of France?",
                Arrays.asList("A) London", "B) Berlin", "C) Paris", "D) Madrid"),
                "C"
        ));

        questions.add(new Question(
                "Which programming language is known for its use in web development?",
                Arrays.asList("A) Python", "B) JavaScript", "C) C++", "D) Java"),
                "B"
        ));

        questions.add(new Question(
                "What does CPU stand for?",
                Arrays.asList("A) Computer Processing Unit", "B) Central Processing Unit",
                        "C) Central Program Utility", "D) Computer Program Unit"),
                "B"
        ));

        questions.add(new Question(
                "Which of these is not a Python framework?",
                Arrays.asList("A) Django", "B) Flask", "C) Spring", "D) FastAPI"),
                "C"
        ));

        questions.add(new Question(
                "What year was Java created?",
                Arrays.asList("A) 1991", "B) 1995", "C) 1998", "D) 2000"),
                "B"
        ));

        questions.add(new Question(
                "Which data structure uses LIFO (Last-In-First-Out) principle?",
                Arrays.asList("A) Queue", "B) Stack", "C) Array", "D) Linked List"),
                "B"
        ));

        questions.add(new Question(
                "What is the default value of a boolean variable in Java?",
                Arrays.asList("A) true", "B) false", "C) null", "D) 0"),
                "B"
        ));

        System.out.println("✓ Loaded " + questions.size() + " default questions");
    }

    public void run() {
        displayWelcome();
        startTime = LocalDateTime.now();
        conductQuiz();
        endTime = LocalDateTime.now();
        displayResults();

        System.out.print("\nWould you like to save your results to a file? (Y/N): ");
        String saveChoice = scanner.nextLine().trim().toUpperCase();
        if (saveChoice.equals("Y") || saveChoice.equals("YES")) {
            saveResultsToFile();
        }

        System.out.println("\nThank you for playing!");
        scanner.close();
    }

    private void displayWelcome() {
        clearScreen();
        System.out.println("=".repeat(60));
        System.out.println("             WELCOME TO JAVA QUIZ APPLICATION");
        System.out.println("=".repeat(60));
        System.out.println("Total Questions: " + questions.size());
        System.out.println("Instructions:");
        System.out.println("• Enter A, B, C, or D to answer");
        System.out.println("• Type 'QUIT' to exit anytime");
        System.out.println("• Type 'SKIP' to skip a question");
        System.out.println("• Type 'PREV' to go to previous question");
        System.out.println("=".repeat(60));
        System.out.print("Press Enter to start the quiz...");
        scanner.nextLine();
    }

    private void conductQuiz() {
        currentQuestionIndex = 0;
        userAnswers.clear();

        for (int i = 0; i < questions.size(); i++) {
            userAnswers.add("");
        }

        while (currentQuestionIndex < questions.size()) {
            Question currentQuestion = questions.get(currentQuestionIndex);
            if (!displayQuestion(currentQuestion)) {
                break; // User chose to quit
            }
        }
    }

    private boolean displayQuestion(Question question) {
        clearScreen();
        System.out.println("Question " + (currentQuestionIndex + 1) + "/" + questions.size());
        System.out.println("-".repeat(50));
        System.out.println(question.getQuestion());
        System.out.println("-".repeat(50));

        for (String option : question.getOptions()) {
            System.out.println(option);
        }

        System.out.println("-".repeat(50));

        String currentAnswer = userAnswers.get(currentQuestionIndex);
        if (!currentAnswer.isEmpty()) {
            System.out.println("Your current answer: " + currentAnswer);
        }

        System.out.println("\nCommands: A/B/C/D, SKIP, PREV, QUIT");
        System.out.print("Your choice: ");
        String userInput = scanner.nextLine().trim().toUpperCase();

        switch (userInput) {
            case "QUIT":
                return false;

            case "SKIP":
                userAnswers.set(currentQuestionIndex, "SKIPPED");
                System.out.println("Question skipped!");
                waitForEnter();
                currentQuestionIndex++;
                break;

            case "PREV":
                if (currentQuestionIndex > 0) {
                    currentQuestionIndex--;
                } else {
                    System.out.println("This is the first question!");
                    waitForEnter();
                }
                break;

            default:
                if (isValidAnswer(userInput)) {
                    userAnswers.set(currentQuestionIndex, userInput);
                    if (userInput.equals(question.getCorrectAnswer())) {
                        System.out.println("✓ Correct!");
                    } else {
                        System.out.println("✗ Incorrect! The correct answer was: " + question.getCorrectAnswer());
                    }
                    waitForEnter();
                    currentQuestionIndex++;
                } else {
                    System.out.println("Invalid input! Please enter A, B, C, D, SKIP, PREV, or QUIT.");
                    waitForEnter();
                }
                break;
        }
        return true;
    }

    private boolean isValidAnswer(String answer) {
        return Set.of("A", "B", "C", "D").contains(answer);
    }

    private void calculateScore() {
        score = 0;
        for (int i = 0; i < questions.size(); i++) {
            String userAnswer = userAnswers.get(i);
            String correctAnswer = questions.get(i).getCorrectAnswer();

            if (userAnswer.equals(correctAnswer)) {
                score++;
            }
        }
    }

    private void displayResults() {
        calculateScore();
        clearScreen();
        System.out.println("=".repeat(60));
        System.out.println("                   QUIZ RESULTS");
        System.out.println("=".repeat(60));

        Duration duration = Duration.between(startTime, endTime);
        long minutes = duration.toMinutes();
        long seconds = duration.minusMinutes(minutes).getSeconds();

        System.out.println("Total Questions: " + questions.size());
        System.out.println("Answered: " + (questions.size() - countSkippedQuestions()));
        System.out.println("Skipped: " + countSkippedQuestions());
        System.out.println("Correct Answers: " + score);
        System.out.println("Your Score: " + score + "/" + questions.size());
        System.out.printf("Percentage: %.1f%%\n", (score * 100.0 / questions.size()));
        System.out.println("Time Taken: " + minutes + "m " + seconds + "s");
        System.out.println("=".repeat(60));

        System.out.println("\nDETAILED RESULTS:");
        System.out.println("-".repeat(60));
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            String userAnswer = userAnswers.get(i);
            String status;

            if (userAnswer.equals("SKIPPED")) {
                status = "SKIPPED";
            } else if (userAnswer.equals(q.getCorrectAnswer())) {
                status = "✓ CORRECT";
            } else {
                status = "✗ WRONG";
            }

            System.out.printf("Q%d: %s | Your: %s | Correct: %s | %s\n",
                    (i + 1),
                    q.getQuestion().substring(0, Math.min(25, q.getQuestion().length())),
                    userAnswer,
                    q.getCorrectAnswer(),
                    status);
        }
    }

    private int countSkippedQuestions() {
        int skipped = 0;
        for (String answer : userAnswers) {
            if (answer.equals("SKIPPED")) skipped++;
        }
        return skipped;
    }

    private void saveResultsToFile() {
        try {
            String fileName = "quiz_results_" +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";

            FileWriter writer = new FileWriter(fileName);
            writer.write("JAVA QUIZ APPLICATION - RESULTS\n");
            writer.write("=".repeat(50) + "\n");
            writer.write("Date: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "\n");
            writer.write("Total Questions: " + questions.size() + "\n");
            writer.write("Answered: " + (questions.size() - countSkippedQuestions()) + "\n");
            writer.write("Skipped: " + countSkippedQuestions() + "\n");
            writer.write("Correct Answers: " + score + "\n");
            writer.write("Score: " + score + "/" + questions.size() + "\n");
            writer.write("Percentage: " + String.format("%.1f", (score * 100.0 / questions.size())) + "%\n");

            Duration duration = Duration.between(startTime, endTime);
            writer.write("Time Taken: " + duration.toMinutes() + "m " +
                    duration.minusMinutes(duration.toMinutes()).getSeconds() + "s\n");

            writer.write("\nDETAILED BREAKDOWN:\n");
            writer.write("-".repeat(50) + "\n");
            for (int i = 0; i < questions.size(); i++) {
                Question q = questions.get(i);
                String userAnswer = userAnswers.get(i);

                writer.write("\nQ" + (i + 1) + ": " + q.getQuestion() + "\n");
                for (String option : q.getOptions()) {
                    writer.write("  " + option + "\n");
                }
                writer.write("  Your Answer: " + userAnswer + "\n");
                writer.write("  Correct Answer: " + q.getCorrectAnswer() + "\n");

                if (userAnswer.equals(q.getCorrectAnswer())) {
                    writer.write("  Status: CORRECT\n");
                } else if (userAnswer.equals("SKIPPED")) {
                    writer.write("  Status: SKIPPED\n");
                } else {
                    writer.write("  Status: WRONG\n");
                }
            }

            writer.close();
            System.out.println("✓ Results saved to: " + fileName);
        } catch (IOException e) {
            System.out.println("❌ Error saving results to file: " + e.getMessage());
        }
    }

    private void clearScreen() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            System.out.println("\n".repeat(50));
        }
    }

    private void waitForEnter() {
        System.out.print("Press Enter to continue...");
        scanner.nextLine();
    }
}
