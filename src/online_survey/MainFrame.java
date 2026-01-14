package online_survey;

import javax.swing.*;
import javax.swing.BoxLayout;
import java.awt.GridLayout;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
public class MainFrame extends JFrame {

    // ----------------- CREATE SURVEY TAB -----------------
    private JTextField txtSurveyName;
    private JTextArea txtQuestionText;
    private JComboBox<String> cmbQuestionType;
    private JTextField txtOptions;
    private DefaultListModel<String> questionListModel;
    private java.util.List<Question> currentQuestions;

    // ----------------- TAKE SURVEY TAB -----------------
    private JComboBox<String> cmbSurveySelect;
    private JPanel panelQuestions;
    private Survey loadedSurveyForTaking;
    private java.util.List<JComponent> answerComponents;

    // ----------------- VIEW RESPONSES TAB -----------------
    private JComboBox<String> cmbSurveySelectResponses;
    private JTextArea txtResponses;

    public MainFrame() {
        setTitle("Online Survey System (Swing + File I/O)");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Create Survey", createSurveyPanel());
        tabs.addTab("Take Survey", takeSurveyPanel());
        tabs.addTab("View Responses", viewResponsesPanel());

        add(tabs);

        refreshSurveyLists();
    }

    private JPanel createSurveyPanel() {
        JPanel panel = new JPanel(new BorderLayout(10,10));
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        currentQuestions = new ArrayList<>();
        questionListModel = new DefaultListModel<>();

        // TOP: Survey name
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Survey Name:"));
        txtSurveyName = new JTextField(25);
        top.add(txtSurveyName);
        panel.add(top, BorderLayout.NORTH);

        // CENTER: Question input and list
        JPanel center = new JPanel(new GridLayout(1,2,10,10));

        // LEFT: Question input
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        left.add(new JLabel("Question Text:"));
        txtQuestionText = new JTextArea(5,30);
        txtQuestionText.setLineWrap(true);
        txtQuestionText.setWrapStyleWord(true);
        left.add(new JScrollPane(txtQuestionText));

        left.add(Box.createVerticalStrut(10));
        left.add(new JLabel("Question Type:"));
        cmbQuestionType = new JComboBox<>(new String[]{"TEXT","MCQ"});
        left.add(cmbQuestionType);

        left.add(Box.createVerticalStrut(10));
        left.add(new JLabel("MCQ Options (comma separated):"));
        txtOptions = new JTextField(30);
        left.add(txtOptions);

        JButton btnAdd = new JButton("Add Question");
        btnAdd.addActionListener(e -> addQuestion());
        left.add(Box.createVerticalStrut(10));
        left.add(btnAdd);

        center.add(left);

        
        JPanel right = new JPanel(new BorderLayout());
        right.add(new JLabel("Questions Added:"), BorderLayout.NORTH);
        right.add(new JScrollPane(new JList<>(questionListModel)), BorderLayout.CENTER);

        center.add(right);

        panel.add(center, BorderLayout.CENTER);

        
        JButton btnSave = new JButton("Save Survey");
        btnSave.addActionListener(e -> saveSurvey());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(btnSave);

        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void addQuestion() {
        String qText = txtQuestionText.getText().trim();
        if (qText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter question text");
            return;
        }

        String typeStr = (String) cmbQuestionType.getSelectedItem();

        if (typeStr.equals("MCQ")) {
            String optStr = txtOptions.getText().trim();
            if (optStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter MCQ options");
                return;
            }

            List<String> opts = new ArrayList<>();
            for (String o : optStr.split(",")) {
                if (!o.trim().isEmpty()) opts.add(o.trim());
            }

            Question q = new Question(qText, QuestionType.MCQ, opts);
            currentQuestions.add(q);
            questionListModel.addElement("MCQ: " + qText + " " + opts);

        } else {
            Question q = new Question(qText, QuestionType.TEXT);
            currentQuestions.add(q);
            questionListModel.addElement("TEXT: " + qText);
        }

        txtQuestionText.setText("");
        txtOptions.setText("");
        cmbQuestionType.setSelectedIndex(0);
    }

    private void saveSurvey() {
        String name = txtSurveyName.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter survey name");
            return;
        }

        if (currentQuestions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add at least one question");
            return;
        }

        Survey s = new Survey(name);
        for (Question q : currentQuestions) s.addQuestion(q);

        try {
            SurveyStorage.saveSurvey(s);
            JOptionPane.showMessageDialog(this, "Survey saved!");

            txtSurveyName.setText("");
            currentQuestions.clear();
            questionListModel.clear();

            refreshSurveyLists();

        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

   
    private JPanel takeSurveyPanel() {
        JPanel panel = new JPanel(new BorderLayout(10,10));
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Select Survey:"));
        cmbSurveySelect = new JComboBox<>();
        top.add(cmbSurveySelect);

        JButton btnLoad = new JButton("Load");
        btnLoad.addActionListener(e -> loadSurveyForTaking());
        top.add(btnLoad);

        panel.add(top, BorderLayout.NORTH);

        panelQuestions = new JPanel();
        panelQuestions.setLayout(new BoxLayout(panelQuestions, BoxLayout.Y_AXIS));
        panel.add(new JScrollPane(panelQuestions), BorderLayout.CENTER);

        JButton btnSubmit = new JButton("Submit");
        btnSubmit.addActionListener(e -> submitResponses());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(btnSubmit);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void loadSurveyForTaking() {
        String name = (String) cmbSurveySelect.getSelectedItem();
        if (name == null) return;

        try {
            loadedSurveyForTaking = SurveyStorage.loadSurvey(name);

            panelQuestions.removeAll();
            answerComponents = new ArrayList<>();

            int index = 1;

            for (Question q : loadedSurveyForTaking.getQuestions()) {
                JPanel qp = new JPanel();
                qp.setLayout(new BoxLayout(qp, BoxLayout.Y_AXIS));
                qp.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));

                qp.add(new JLabel("Q" + index + ": " + q.getText()));

                if (q.getType() == QuestionType.TEXT) {
                    JTextField tf = new JTextField(30);
                    qp.add(tf);
                    answerComponents.add(tf);
                } else {
                    JPanel ops = new JPanel();
                    ops.setLayout(new BoxLayout(ops, BoxLayout.Y_AXIS));
                    ButtonGroup bg = new ButtonGroup();

                    for (String opt : q.getOptions()) {
                        JRadioButton rb = new JRadioButton(opt);
                        ops.add(rb);
                        bg.add(rb);
                    }

                    qp.add(ops);
                    answerComponents.add(ops);
                }

                panelQuestions.add(qp);
                panelQuestions.add(Box.createVerticalStrut(10));

                index++;
            }

            panelQuestions.revalidate();
            panelQuestions.repaint();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void submitResponses() {
        if (loadedSurveyForTaking == null) return;

        List<String> answers = new ArrayList<>();

        for (int i = 0; i < loadedSurveyForTaking.getQuestions().size(); i++) {
            Question q = loadedSurveyForTaking.getQuestions().get(i);
            JComponent comp = answerComponents.get(i);

            if (q.getType() == QuestionType.TEXT) {
                String ans = ((JTextField) comp).getText().trim();
                answers.add(ans);

            } else {
                JPanel ops = (JPanel) comp;
                String ans = "";
                for (Component c : ops.getComponents()) {
                    if (c instanceof JRadioButton && ((JRadioButton) c).isSelected()) {
                        ans = ((JRadioButton) c).getText();
                        break;
                    }
                }
                answers.add(ans);
            }
        }

        try {
            SurveyStorage.saveResponse(loadedSurveyForTaking, answers);
            JOptionPane.showMessageDialog(this, "Response saved!");

            panelQuestions.removeAll();
            panelQuestions.revalidate();
            panelQuestions.repaint();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private JPanel viewResponsesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10,10));
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Select Survey:"));
        cmbSurveySelectResponses = new JComboBox<>();
        top.add(cmbSurveySelectResponses);

        JButton btnLoad = new JButton("Load Responses");
        btnLoad.addActionListener(e -> loadResponses());
        top.add(btnLoad);

        panel.add(top, BorderLayout.NORTH);

        txtResponses = new JTextArea();
        txtResponses.setEditable(false);
        panel.add(new JScrollPane(txtResponses), BorderLayout.CENTER);

        return panel;
    }

    private void loadResponses() {

        String name = (String) cmbSurveySelectResponses.getSelectedItem();
        if (name == null) return;

        try {
            Survey survey = SurveyStorage.loadSurvey(name);
            List<String> lines = SurveyStorage.loadResponses(survey);

            if (lines.isEmpty()) {
                txtResponses.setText("No responses yet.");
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("Responses for survey: ").append(survey.getName()).append("\n\n");

            // First line = questions
            String header = lines.get(0);
            String[] questions = header.split("\\|");

            sb.append(header).append("\n\n");

            // Prepare count maps
            List<Map<String, Integer>> allCounts = new ArrayList<>();
            for (int i = 0; i < questions.length; i++)
                allCounts.add(new LinkedHashMap<>());

            // Count answers
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = lines.get(i).split("\\|");

                for (int q = 0; q < parts.length; q++) {
                    String ans = parts[q].trim();
                    if (ans.isEmpty()) continue;

                    Map<String, Integer> map = allCounts.get(q);
                    map.put(ans, map.getOrDefault(ans, 0) + 1);
                }
            }

            // Display grouped counts
            for (int q = 0; q < questions.length; q++) {
                sb.append("Q").append(q + 1).append(": ").append(questions[q]).append("\n");

                Map<String, Integer> map = allCounts.get(q);

                for (String key : map.keySet()) {
                    sb.append("   ").append(key)
                      .append(" (").append(map.get(key)).append(")")
                      .append("\n");
                }

                sb.append("\n");
            }

            txtResponses.setText(sb.toString());

        } catch (IOException ex) {
            ex.printStackTrace();
            txtResponses.setText("Error loading responses!");
        }
    }

   
    private void refreshSurveyLists() {
        List<String> names = SurveyStorage.getAllSurveyNames();

        cmbSurveySelect.removeAllItems();
        cmbSurveySelectResponses.removeAllItems();

        for (String name : names) {
            cmbSurveySelect.addItem(name);
            cmbSurveySelectResponses.addItem(name);
        }
    }
}