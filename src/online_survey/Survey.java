package online_survey;

import java.util.ArrayList;
import java.util.List;

public class Survey {
    private String name;
    private List<Question> questions;

    public Survey(String name) {
        this.name = name;
        this.questions = new ArrayList<Question>();
    }

    public String getName() {
        return name;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public void addQuestion(Question q) {
        if (q != null) {
            questions.add(q);
        }
    }
}
