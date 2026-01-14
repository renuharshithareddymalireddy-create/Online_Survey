# OnlineSurvey

This is a simple Java Swing application to create and take surveys and save survey results to files.

Description
- Project: OnlineSurvey
- Language: Java (Eclipse project configured for Java SE 21)
- UI: Swing-based GUI
- Storage: Responses are saved as text files in the `responses/` folder

Requirements
- JDK 21 (project .classpath/.settings target JavaSE-21)
- Maven/Gradle are not used in this repo — it's a plain Java/Eclipse project
- Eclipse (optional) or any Java IDE that supports Java 21

Quick start

1) Import into Eclipse (recommended)
- Import  Existing Projects into Workspace  select repository root (this is an Eclipse project).
- Run the application by launching the `Main` class in package `online_survey` (Run as Java Application).

2) Run from command line
- Compile (from repo root):
  - Create `bin` if it does not exist:
    - mkdir -p bin
  - Compile sources:
    - On Unix/macOS:
      - find src -name "*.java" > sources.txt
      - javac -d bin @sources.txt
    - Or a single-line (bash):
      - javac -d bin $(find src -name "*.java")
  - Run the application:
    - java -cp bin online_survey.Main
  - Note: The repository already contains compiled classfiles under `bin/online_survey` (if you want to run those directly, make sure your Java runtime is compatible with the compiled class target).

Repository layout
- `.classpath`, `.project`, `.settings/`  Eclipse project configuration
- `src/`  Java source files (package `online_survey`)
- `bin/`  compiled class files (compiled output)
  - `bin/online_survey/` contains compiled classes: `Main.class`, `MainFrame.class`, `Question.class`, `QuestionType.class`, `Survey.class`, `SurveyStorage.class`, etc.
- `responses/`  output files where survey responses are stored (example files present)
  - Example files: `responses_JAVA_FEEDBACK.txt`, `responses_JAVA-FEEDBACK.txt`, `responses_COLOR.txt`, `responses_Cartoon.txt`
- `surveys/`  (empty directory) reserved for survey definitions or exported surveys

How it works (high level)
- The GUI launches from the `Main` class.
- UI screens are implemented using Swing (MainFrame, likely other UI classes).
- `Question`, `QuestionType`, `Survey`, and `SurveyStorage` classes implement survey model and persistence logic.
- Submitting survey responses writes text files to `responses/` (file-naming convention appears to be `responses_<surveyname>.txt`).

Notes & suggestions
- Add a LICENSE file (e.g., MIT) if you want to open-source the project.
- Consider adding a build script (Maven/Gradle) so builds are repeatable across environments.
- Add a small binary-free release (or remove compiled classes from the repo)  currently `bin/` contains compiled class files which are typically excluded from source repos (add `.gitignore` and commit sources only).
- Add documentation for how to define new surveys (if survey definitions are externalized, document format and sample).

Contributing
- If you'd like help committing this README to the repository, or creating a `.gitignore` and adding a simple build script, tell me how you'd like me to proceed (commit to `main` or create a new branch), and I will prepare the commit for you.

Contact
- If anything in the README needs to be adjusted to better reflect the code (for example, exact package/class names or run entrypoint), I can open the source files and update the README accordingly.
