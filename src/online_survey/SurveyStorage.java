package online_survey;

import java.io.*;
import java.util.*;

public class SurveyStorage {

    private static final String SURVEY_DIR = "surveys";
    private static final String RESPONSE_DIR = "responses";

    static {
        File sDir = new File(SURVEY_DIR);
        if (!sDir.exists()) sDir.mkdirs();

        File rDir = new File(RESPONSE_DIR);
        if (!rDir.exists()) rDir.mkdirs();
    }

        private static String safeName(String name) {
        if (name == null) return "survey";
        return name.trim().replaceAll("\\s+", "_");
    }

    public static void saveSurvey(Survey survey) throws IOException {

        if (survey == null || survey.getName() == null || survey.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Survey name cannot be empty");
        }

        String fileName = safeName(survey.getName()) + ".txt";
        File file = new File(SURVEY_DIR, fileName);

        BufferedWriter bw = new BufferedWriter(new FileWriter(file));

        bw.write("SURVEY_NAME=" + survey.getName());
        bw.newLine();

        for (Question q : survey.getQuestions()) {
            StringBuilder line = new StringBuilder();

            line.append(q.getType().name());
            line.append("|");
            line.append(q.getText().replace("|", "/"));

            if (q.getType() == QuestionType.MCQ) {
                for (String opt : q.getOptions()) {
                    line.append("|");
                    line.append(opt.replace("|", "/"));
                }
            }

            bw.write(line.toString());
            bw.newLine();
        }

        bw.close();
    }

   
    public static Survey loadSurvey(String surveyName) throws IOException {

        if (surveyName == null) return null;

        String fileName = safeName(surveyName) + ".txt";
        File file = new File(SURVEY_DIR, fileName);

        if (!file.exists()) return null;

        BufferedReader br = new BufferedReader(new FileReader(file));

        String firstLine = br.readLine();
        if (firstLine == null || !firstLine.startsWith("SURVEY_NAME=")) {
            br.close();
            return null;
        }

        String actualName = firstLine.substring("SURVEY_NAME=".length());
        Survey survey = new Survey(actualName);

        String line;
        while ((line = br.readLine()) != null) {

            String[] parts = line.split("\\|");

            if (parts.length >= 2) {
                QuestionType type = QuestionType.valueOf(parts[0]);
                String qText = parts[1];

                if (type == QuestionType.MCQ) {
                    List<String> options = new ArrayList<>();
                    for (int i = 2; i < parts.length; i++) {
                        options.add(parts[i]);
                    }
                    survey.addQuestion(new Question(qText, type, options));
                } else {
                    survey.addQuestion(new Question(qText, type));
                }
            }
        }

        br.close();
        return survey;
    }

    public static List<String> getAllSurveyNames() {
        List<String> names = new ArrayList<>();

        File dir = new File(SURVEY_DIR);
        File[] files = dir.listFiles();

        if (files == null) return names;

        for (File f : files) {
            if (f.isFile() && f.getName().endsWith(".txt")) {
                String name = f.getName().substring(0, f.getName().length() - 4);
                names.add(name.replace("_", " "));
            }
        }

        return names;
    }

    public static void saveResponse(Survey survey, List<String> answers) throws IOException {

        if (survey == null || answers == null) return;

        String baseName = safeName(survey.getName());
        File file = new File(RESPONSE_DIR, "responses_" + baseName + ".txt");

        boolean newFile = !file.exists();

        BufferedWriter bw = new BufferedWriter(new FileWriter(file, true));

      
        if (newFile) {

            List<Question> qList = survey.getQuestions();
            StringBuilder header = new StringBuilder();

            for (int i = 0; i < qList.size(); i++) {
                if (i > 0) header.append("|");
                header.append(qList.get(i).getText().replace("|", "/"));
            }

            bw.write(header.toString());
            bw.newLine();
        }

     
        StringBuilder line = new StringBuilder();

        for (int i = 0; i < answers.size(); i++) {
            if (i > 0) line.append("|");
            line.append(answers.get(i).replace("|", "/"));
        }

        bw.write(line.toString());
        bw.newLine();

        bw.close();
    }

    public static List<String> loadResponses(Survey survey) throws IOException {

        List<String> lines = new ArrayList<>();

        if (survey == null) return lines;

        String baseName = safeName(survey.getName());
        File file = new File(RESPONSE_DIR, "responses_" + baseName + ".txt");

        if (!file.exists()) return lines;

        BufferedReader br = new BufferedReader(new FileReader(file));

        String line;
        while ((line = br.readLine()) != null) {
            lines.add(line);
        }

        br.close();
        return lines;
    }
}