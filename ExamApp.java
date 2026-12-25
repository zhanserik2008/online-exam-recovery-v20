import javax.swing.*;
import java.awt.*;

public class ExamApp extends JFrame {
    private final JTextField nameField = new JTextField(18);
    private final JTextField scoreField = new JTextField(18);
    private final JLabel resultLabel = new JLabel(" ", SwingConstants.CENTER);
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();
    private final ExamService examService = new ExamService();

    public ExamApp() {
        ExamResult sample = new ExamResult(); // Өту шегін тікелей оқу үшін

        setTitle("Онлайн емтихан — нәтижелерді өңдеу (20-нұсқа)");
        setSize(460, 440);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        // Жоғарғы тақырып
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 0, 15));
        JLabel title = new JLabel("Онлайн емтихан нәтижесін тексеру", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        JLabel thresholdInfo = new JLabel(
                "Өту шегі (ExamResult.passThreshold): " + sample.passThreshold + "%",
                SwingConstants.CENTER
        );
        thresholdInfo.setFont(new Font("Arial", Font.PLAIN, 12));
        topPanel.add(title);
        topPanel.add(thresholdInfo);
        add(topPanel, BorderLayout.NORTH);

        // Ортаңғы бөлік: енгізу формасы мен нәтиже
        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(5, 20, 5, 20));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Студент деректері"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Студент аты:"), gbc);
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Ұпай (0-100):"), gbc);
        gbc.gridx = 1;
        formPanel.add(scoreField, gbc);

        JButton checkBtn = new JButton("Нәтижені жариялау");
        checkBtn.setBackground(new Color(37, 99, 235));
        checkBtn.setForeground(Color.WHITE);
        checkBtn.setFocusPainted(false);
        checkBtn.addActionListener(e -> checkResult());

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(checkBtn, gbc);

        resultLabel.setFont(new Font("Arial", Font.BOLD, 13));
        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(resultLabel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // Төменгі бөлік: жарияланған нәтижелер тарихы
        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 15, 20),
                BorderFactory.createTitledBorder("Жарияланған нәтижелер")
        ));
        JList<String> historyList = new JList<>(historyModel);
        historyPanel.add(new JScrollPane(historyList), BorderLayout.CENTER);
        historyPanel.setPreferredSize(new Dimension(420, 145));
        add(historyPanel, BorderLayout.SOUTH);
    }

    private void checkResult() {
        String name = nameField.getText().trim();
        String scoreText = scoreField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Студенттің аты-жөнін енгізіңіз!", "Ескерту", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double score;
        try {
            score = Double.parseDouble(scoreText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ұпай саны дұрыс сан болуы керек!", "Қате", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (score < 0 || score > 100) {
            JOptionPane.showMessageDialog(this, "Ұпай 0 мен 100 аралығында болуы тиіс!", "Қате", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Тікелей ExamResult пен ExamService кластарын қолдану
        ExamResult result = new ExamResult();
        result.studentName = name;
        result.score = score;
        examService.publishResult(result);

        if (result.isPassed()) {
            resultLabel.setText("✔ " + name + ": Емтиханнан ӨТТІ (" + score + " балл)");
            resultLabel.setForeground(new Color(21, 128, 61));
            historyModel.addElement("✔ " + name + " — " + score + " балл (Өтті)");
        } else {
            resultLabel.setText("✖ " + name + ": Емтиханнан ӨТПЕДІ (" + score + " балл)");
            resultLabel.setForeground(new Color(185, 28, 28));
            historyModel.addElement("✖ " + name + " — " + score + " балл (Өтпеді)");
        }

        nameField.setText("");
        scoreField.setText("");
        nameField.requestFocus();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ExamApp().setVisible(true));
    }
}
