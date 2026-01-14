package online_survey;

import java.util.ArrayList;
import java.util.List;

public class Question {
    private String text;
    private QuestionType type;
    private List<String> options;

    public Question(String text, QuestionType type) {
        this.text = text;
        this.type = type;
        this.options = new ArrayList<String>();
    }

    public Question(String text, QuestionType type, List<String> options) {
        this.text = text;
        this.type = type;
        this.options = options != null ? options : new ArrayList<String>();
    }

    public String getText() {
        return text;
    }

    public QuestionType getType() {
        return type;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setType(QuestionType type) {
        this.type = type;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    @Override
    public String toString() {
        if (type == QuestionType.MCQ && options != null && !options.isEmpty()) {
            return "MCQ: " + text + " [ " + options + " ]";
        } else {
            return "TEXT: " + text;
        }
    }
}
