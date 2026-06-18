package millionaire;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameFrame extends JFrame {
    private final Database database = new Database();
    private final Random random = new Random();

    private JLabel lblQuestion;

    private JButton btnAnswer1;
    private JButton btnAnswer2;
    private JButton btnAnswer3;
    private JButton btnAnswer4;

    private JButton btnFiftyFifty;
    private JButton btnAudience;
    private JButton btnCallFriend;
    private JButton btnMistake;
    private JButton btnChangeQuestion;
    private JButton btnTakeMoney;
    private JButton btnTop10;

    private JList<String> lstLevels;

    private Question currentQuestion;

    private int currentLevel = 0;
    private int hintsUsed = 0;

    private boolean mistakeHelpActive = false;
    private boolean mistakeAlreadyUsedOnQuestion = false;

    private String playerName = "Игрок";

    private int safeMoney = 0;
    private int safeLevel = 0;

    private final String[] friends = {
            "Алексей",
            "Мария",
            "Иван",
            "Елена",
            "Сергей"
    };

    private final int[] money = {
            500,
            1000,
            2000,
            3000,
            5000,
            10000,
            15000,
            25000,
            50000,
            100000,
            200000,
            400000,
            800000,
            1500000,
            3000000
    };

    public GameFrame() {
        setTitle("Кто хочет стать миллионером?");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        initComponents();
        startGame();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new GridLayout(7, 1, 5, 5));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        btnFiftyFifty = new JButton("50/50");
        btnAudience = new JButton("Помощь зала");
        btnCallFriend = new JButton("Звонок другу");
        btnMistake = new JButton("Право на ошибку");
        btnChangeQuestion = new JButton("Замена вопроса");
        btnTakeMoney = new JButton("Забрать деньги");
        btnTop10 = new JButton("TOP 10");

        leftPanel.add(btnFiftyFifty);
        leftPanel.add(btnAudience);
        leftPanel.add(btnCallFriend);
        leftPanel.add(btnMistake);
        leftPanel.add(btnChangeQuestion);
        leftPanel.add(btnTakeMoney);
        leftPanel.add(btnTop10);

        add(leftPanel, BorderLayout.WEST);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BorderLayout(10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel logoLabel = createLogoLabel();
        centerPanel.add(logoLabel, BorderLayout.CENTER);

        lblQuestion = new JLabel("Текст вопроса", SwingConstants.CENTER);
        lblQuestion.setFont(new Font("Arial", Font.BOLD, 20));
        lblQuestion.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        centerPanel.add(lblQuestion, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        JPanel answerPanel = new JPanel();
        answerPanel.setLayout(new GridLayout(2, 2, 10, 10));
        answerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        btnAnswer1 = new JButton();
        btnAnswer2 = new JButton();
        btnAnswer3 = new JButton();
        btnAnswer4 = new JButton();

        btnAnswer1.setActionCommand("1");
        btnAnswer2.setActionCommand("2");
        btnAnswer3.setActionCommand("3");
        btnAnswer4.setActionCommand("4");

        Font answerFont = new Font("Arial", Font.PLAIN, 16);

        btnAnswer1.setFont(answerFont);
        btnAnswer2.setFont(answerFont);
        btnAnswer3.setFont(answerFont);
        btnAnswer4.setFont(answerFont);

        answerPanel.add(btnAnswer1);
        answerPanel.add(btnAnswer2);
        answerPanel.add(btnAnswer3);
        answerPanel.add(btnAnswer4);

        add(answerPanel, BorderLayout.SOUTH);

        String[] levels = {
                "3 000 000",
                "1 500 000",
                "800 000",
                "400 000",
                "200 000",
                "100 000",
                "50 000",
                "25 000",
                "15 000",
                "10 000",
                "5 000",
                "3 000",
                "2 000",
                "1 000",
                "500"
        };

        lstLevels = new JList<>(levels);
        lstLevels.setFont(new Font("Arial", Font.BOLD, 16));
        lstLevels.setEnabled(false);
        lstLevels.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(new JScrollPane(lstLevels), BorderLayout.EAST);

        btnAnswer1.addActionListener(e -> checkAnswer(e.getActionCommand()));
        btnAnswer2.addActionListener(e -> checkAnswer(e.getActionCommand()));
        btnAnswer3.addActionListener(e -> checkAnswer(e.getActionCommand()));
        btnAnswer4.addActionListener(e -> checkAnswer(e.getActionCommand()));

        btnFiftyFifty.addActionListener(e -> useFiftyFifty());
        btnAudience.addActionListener(e -> useAudienceHelp());
        btnCallFriend.addActionListener(e -> useCallFriend());
        btnMistake.addActionListener(e -> useMistakeHelp());
        btnChangeQuestion.addActionListener(e -> useChangeQuestion());
        btnTakeMoney.addActionListener(e -> takeMoney());
        btnTop10.addActionListener(e -> showTop10());
    }

    private JLabel createLogoLabel() {
        JLabel label = new JLabel("Кто хочет стать миллионером?", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 32));

        URL imageUrl = getClass().getResource("/logo.jpg");

        if (imageUrl != null) {
            ImageIcon icon = new ImageIcon(imageUrl);
            Image image = icon.getImage().getScaledInstance(650, 360, Image.SCALE_SMOOTH);
            label.setIcon(new ImageIcon(image));
            label.setText("");
        }

        return label;
    }

    private void startGame() {
        askPlayerName();
        askSafeMoney();

        currentLevel = 0;
        hintsUsed = 0;

        mistakeHelpActive = false;
        mistakeAlreadyUsedOnQuestion = false;

        btnFiftyFifty.setEnabled(true);
        btnAudience.setEnabled(true);
        btnCallFriend.setEnabled(true);
        btnMistake.setEnabled(true);
        btnChangeQuestion.setEnabled(true);
        btnTakeMoney.setEnabled(true);

        nextStep();
    }

    private void askPlayerName() {
        String name = JOptionPane.showInputDialog(this, "Введите имя игрока:");

        if (name != null && !name.trim().isEmpty()) {
            playerName = name.trim();
        } else {
            playerName = "Игрок";
        }
    }

    private void askSafeMoney() {
        String[] options = {
                "500",
                "1 000",
                "2 000",
                "3 000",
                "5 000",
                "10 000",
                "15 000",
                "25 000",
                "50 000",
                "100 000",
                "200 000",
                "400 000",
                "800 000",
                "1 500 000",
                "3 000 000"
        };

        String selected = (String) JOptionPane.showInputDialog(
                this,
                "Выберите несгораемую сумму:",
                "Несгораемая сумма",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[4]
        );

        if (selected == null) {
            selected = "5 000";
        }

        safeMoney = Integer.parseInt(selected.replace(" ", ""));

        safeLevel = 0;

        for (int i = 0; i < money.length; i++) {
            if (money[i] == safeMoney) {
                safeLevel = i + 1;
                break;
            }
        }
    }

    private void nextStep() {
        currentLevel++;

        if (currentLevel > 15) {
            JOptionPane.showMessageDialog(this, "Поздравляем! Вы выиграли 3 000 000!");
            database.saveScore(playerName, 3000000, 15);
            showTop10();
            startGame();
            return;
        }

        currentQuestion = database.getRandomQuestion(currentLevel);

        if (currentQuestion == null) {
            disableAnswerButtons();
            JOptionPane.showMessageDialog(this,
                    "Вопрос для уровня " + currentLevel + " не найден.\nПроверьте таблицу questions.");
            return;
        }

        mistakeHelpActive = false;
        mistakeAlreadyUsedOnQuestion = false;

        enableAnswerButtons();
        showQuestion(currentQuestion);

        int selectedIndex = lstLevels.getModel().getSize() - currentLevel;
        lstLevels.setSelectedIndex(selectedIndex);
    }

    private void showQuestion(Question question) {
        lblQuestion.setText("<html><div style='text-align:center; width:600px;'>"
                + escapeHtml(question.getText())
                + "</div></html>");

        String[] answers = question.getAnswers();

        btnAnswer1.setText("1. " + answers[0]);
        btnAnswer2.setText("2. " + answers[1]);
        btnAnswer3.setText("3. " + answers[2]);
        btnAnswer4.setText("4. " + answers[3]);
    }

    private void checkAnswer(String answerCommand) {
        int selectedAnswer = Integer.parseInt(answerCommand);

        if (selectedAnswer == currentQuestion.getRightAnswer()) {
            JOptionPane.showMessageDialog(this, "Правильно!");
            nextStep();
            return;
        }

        if (mistakeHelpActive && !mistakeAlreadyUsedOnQuestion) {
            mistakeAlreadyUsedOnQuestion = true;
            mistakeHelpActive = false;

            disableButtonByAnswerNumber(selectedAnswer);

            JOptionPane.showMessageDialog(this,
                    "Ответ неверный, но у вас есть право на ошибку.\nПопробуйте ответить ещё раз.");
            return;
        }

        int prize = getPrizeAfterWrongAnswer();

        JOptionPane.showMessageDialog(this,
                "Неверный ответ!\nВаш выигрыш: " + formatMoney(prize));

        database.saveScore(playerName, prize, currentLevel - 1);
        showTop10();
        startGame();
    }

    private int getPrizeAfterWrongAnswer() {
        if (currentLevel > safeLevel) {
            return safeMoney;
        }

        return 0;
    }

    private int getCurrentPrize() {
        if (currentLevel <= 1) {
            return 0;
        }

        return money[currentLevel - 2];
    }

    private void takeMoney() {
        int prize = getCurrentPrize();

        int result = JOptionPane.showConfirmDialog(
                this,
                "Вы хотите забрать " + formatMoney(prize) + "?",
                "Забрать деньги",
                JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION) {
            database.saveScore(playerName, prize, currentLevel - 1);
            showTop10();
            startGame();
        }
    }

    private boolean canUseHint() {
        if (hintsUsed >= 4) {
            JOptionPane.showMessageDialog(this,
                    "Вы уже использовали 4 подсказки.\nПо правилам можно использовать только 4 из 5.");
            return false;
        }

        return true;
    }

    private void useFiftyFifty() {
        if (!canUseHint()) {
            return;
        }

        JButton[] buttons = getAnswerButtons();

        int disabledCount = 0;

        while (disabledCount < 2) {
            int index = random.nextInt(4);
            JButton button = buttons[index];

            int answerNumber = Integer.parseInt(button.getActionCommand());

            if (answerNumber != currentQuestion.getRightAnswer() && button.isEnabled()) {
                button.setEnabled(false);
                disabledCount++;
            }
        }

        hintsUsed++;
        btnFiftyFifty.setEnabled(false);
    }

    private void useAudienceHelp() {
        if (!canUseHint()) {
            return;
        }

        int rightAnswer = currentQuestion.getRightAnswer();
        int[] percents = new int[4];

        List<Integer> enabledAnswers = getEnabledAnswerNumbers();

        if (enabledAnswers.size() == 1) {
            percents[enabledAnswers.get(0) - 1] = 100;
        } else {
            int rightPercent;

            if (enabledAnswers.contains(rightAnswer)) {
                rightPercent = 45 + random.nextInt(31);
                percents[rightAnswer - 1] = rightPercent;
            } else {
                rightPercent = 0;
            }

            int remaining = 100 - rightPercent;

            List<Integer> wrongEnabledAnswers = new ArrayList<>();

            for (int answerNumber : enabledAnswers) {
                if (answerNumber != rightAnswer) {
                    wrongEnabledAnswers.add(answerNumber);
                }
            }

            for (int i = 0; i < wrongEnabledAnswers.size(); i++) {
                int answerNumber = wrongEnabledAnswers.get(i);

                int value;

                if (i == wrongEnabledAnswers.size() - 1) {
                    value = remaining;
                } else {
                    value = random.nextInt(remaining + 1);
                }

                percents[answerNumber - 1] = value;
                remaining -= value;
            }
        }

        String message = """
                Помощь зала:
                
                1 вариант: %d%%
                2 вариант: %d%%
                3 вариант: %d%%
                4 вариант: %d%%
                """.formatted(percents[0], percents[1], percents[2], percents[3]);

        JOptionPane.showMessageDialog(this, message);

        hintsUsed++;
        btnAudience.setEnabled(false);
    }

    private void useCallFriend() {
        if (!canUseHint()) {
            return;
        }

        String friend = (String) JOptionPane.showInputDialog(
                this,
                "Кому позвонить?",
                "Звонок другу",
                JOptionPane.QUESTION_MESSAGE,
                null,
                friends,
                friends[0]
        );

        if (friend == null) {
            friend = friends[0];
        }

        List<Integer> enabledAnswers = getEnabledAnswerNumbers();

        int friendAnswer;

        if (enabledAnswers.contains(currentQuestion.getRightAnswer()) && random.nextInt(100) < 75) {
            friendAnswer = currentQuestion.getRightAnswer();
        } else {
            friendAnswer = enabledAnswers.get(random.nextInt(enabledAnswers.size()));
        }

        JOptionPane.showMessageDialog(this,
                friend + " думает, что правильный ответ: " + friendAnswer);

        hintsUsed++;
        btnCallFriend.setEnabled(false);
    }

    private void useMistakeHelp() {
        if (!canUseHint()) {
            return;
        }

        mistakeHelpActive = true;
        mistakeAlreadyUsedOnQuestion = false;

        JOptionPane.showMessageDialog(this,
                "Подсказка активирована.\nНа этот вопрос можно дать второй ответ после ошибки.");

        hintsUsed++;
        btnMistake.setEnabled(false);
    }

    private void useChangeQuestion() {
        if (!canUseHint()) {
            return;
        }

        Question newQuestion = database.getRandomQuestionExcept(
                currentLevel,
                currentQuestion.getText()
        );

        if (newQuestion == null) {
            JOptionPane.showMessageDialog(this, "Не удалось заменить вопрос.");
            return;
        }

        currentQuestion = newQuestion;

        mistakeHelpActive = false;
        mistakeAlreadyUsedOnQuestion = false;

        enableAnswerButtons();
        showQuestion(currentQuestion);

        hintsUsed++;
        btnChangeQuestion.setEnabled(false);
    }

    private void enableAnswerButtons() {
        JButton[] buttons = getAnswerButtons();

        for (JButton button : buttons) {
            button.setEnabled(true);
        }
    }

    private void disableAnswerButtons() {
        JButton[] buttons = getAnswerButtons();

        for (JButton button : buttons) {
            button.setEnabled(false);
        }
    }

    private void disableButtonByAnswerNumber(int answerNumber) {
        JButton[] buttons = getAnswerButtons();

        for (JButton button : buttons) {
            if (Integer.parseInt(button.getActionCommand()) == answerNumber) {
                button.setEnabled(false);
                return;
            }
        }
    }

    private JButton[] getAnswerButtons() {
        return new JButton[]{
                btnAnswer1,
                btnAnswer2,
                btnAnswer3,
                btnAnswer4
        };
    }

    private List<Integer> getEnabledAnswerNumbers() {
        List<Integer> result = new ArrayList<>();

        JButton[] buttons = getAnswerButtons();

        for (JButton button : buttons) {
            if (button.isEnabled()) {
                result.add(Integer.parseInt(button.getActionCommand()));
            }
        }

        return result;
    }

    private void showTop10() {
        List<String> top = database.getTop10();

        if (top.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Таблица рекордов пока пустая.");
            return;
        }

        String message = String.join("\n", top);

        JOptionPane.showMessageDialog(this,
                message,
                "TOP 10 игроков",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private String formatMoney(int value) {
        return String.format("%,d руб.", value).replace(',', ' ');
    }

    private String escapeHtml(String text) {
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}