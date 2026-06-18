package millionaire;

public class Question {
    private final String text;
    private final String[] answers;
    private final int rightAnswer;
    private final int level;

    public Question(String text, String answer1, String answer2,
                    String answer3, String answer4, int rightAnswer, int level) {
        this.text = text;
        this.answers = new String[]{answer1, answer2, answer3, answer4};
        this.rightAnswer = rightAnswer;
        this.level = level;
    }

    public String getText() {
        return text;
    }

    public String[] getAnswers() {
        return answers;
    }

    public int getRightAnswer() {
        return rightAnswer;
    }

    public int getLevel() {
        return level;
    }
}