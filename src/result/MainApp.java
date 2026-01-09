package result;

import javafx.application.Application;
import javafx.stage.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.collections.*;
import javafx.geometry.Insets;

import java.io.File;
import java.util.*;

public class MainApp extends Application {

    /* ---------- UI ---------- */
    private ComboBox<String> semBox;
    private ListView<Student> studentList;

    private TextField[] markFields = new TextField[4];
    private Label[] subjectLabels = new Label[4];

    private TextField idField, nameField;
    private Label totalLbl, percentLbl, gradeLbl, resultLbl;

    private Button evalBtn;

    /* ---------- DATA ---------- */
    private List<Student> allStudents = new ArrayList<>();
    private ObservableList<Student> semStudents =
            FXCollections.observableArrayList();
    private ObservableList<Result> results =
            FXCollections.observableArrayList();

    private Student selectedStudent;

    private final String[][] subjects = {
            {"Java","Maths","OS","DBMS"},
            {"DS","CN","OOP","SE"},
            {"WT","Cloud","AI","ML"},
            {"BigData","Cyber","Project","Elective"}
    };

    @Override
    public void start(Stage stage) {

        Label title = new Label("MCA RESULT PROCESSING SYSTEM");
        title.getStyleClass().add("title-label");

        /* ---------- SEMESTER ---------- */
        semBox = new ComboBox<>();
        semBox.getItems().addAll("SEM1","SEM2","SEM3","SEM4");
        semBox.setPromptText("Select Semester");
        semBox.setDisable(true);

        Button importBtn = new Button("Import Student PDF");
        Button resetBtn  = new Button("Reset All");

        /* ---------- STUDENT LIST ---------- */
        studentList = new ListView<>(semStudents);

        /* ---------- MANUAL ADD ---------- */
        idField = new TextField();
        idField.setPromptText("Student ID");

        nameField = new TextField();
        nameField.setPromptText("Student Name");

        Button addBtn = new Button("Add Student");

        HBox addBox = new HBox(10, idField, nameField, addBtn);

        /* ---------- MARK ENTRY ---------- */
        GridPane markGrid = new GridPane();
        markGrid.setHgap(10);
        markGrid.setVgap(10);

        for (int i = 0; i < 4; i++) {
            subjectLabels[i] = new Label();
            markFields[i] = new TextField();
            markFields[i].setPromptText("0 - 100");
            markFields[i].setDisable(true);

            markGrid.add(subjectLabels[i], 0, i);
            markGrid.add(markFields[i], 1, i);
        }

        /* ---------- RESULT DISPLAY ---------- */
        totalLbl = new Label("Total: -");
        percentLbl = new Label("Percentage: -");
        gradeLbl = new Label("Grade: -");
        resultLbl = new Label("Result: -");

        evalBtn = new Button("Evaluate");
        evalBtn.setDisable(true);

        Button printOneBtn = new Button("Print Individual");
        Button printAllBtn = new Button("Print All Together");

        /* ---------- EVENTS ---------- */

        // IMPORT PDF
        importBtn.setOnAction(_ -> {
            FileChooser fc = new FileChooser();
            fc.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("PDF Files", "*.pdf")
            );

            File file = fc.showOpenDialog(stage);
            if (file == null) return;

            allStudents.clear();
            allStudents.addAll(PDFStudentReader.loadFromPDF(file));

            semStudents.clear();
            results.clear();

            semBox.setDisable(false);
            semBox.getSelectionModel().clearSelection();

            alert("PDF imported. Select semester.");
        });

        // SEMESTER CHANGE
        semBox.setOnAction(_ -> {

            selectedStudent = null;
            semStudents.clear();
            results.clear();
            studentList.getSelectionModel().clearSelection();

            clearMarks();
            clearResultLabels();
            disableMarks();

            loadSubjects(semBox.getValue());

            for (Student s : allStudents) {
                if (s.getSemester().equalsIgnoreCase(semBox.getValue())) {
                    semStudents.add(s);
                }
            }

            if (semStudents.isEmpty()) {
                alert("No students found for " + semBox.getValue());
            }
        });

        // STUDENT SELECT
        studentList.getSelectionModel()
                .selectedItemProperty()
                .addListener((_, _, s) -> {

                    selectedStudent = s;
                    clearMarks();
                    clearResultLabels();

                    boolean enable = (s != null);
                    for (TextField tf : markFields) {
                        tf.setDisable(!enable);
                    }
                    evalBtn.setDisable(!enable);
                });

        // ADD STUDENT
        addBtn.setOnAction(_ -> {

            if (semBox.getValue() == null) {
                alert("Select semester first");
                return;
            }

            if (idField.getText().isEmpty() ||
                nameField.getText().isEmpty()) {
                alert("Enter ID and Name");
                return;
            }

            Student s = new Student(
                    semBox.getValue(),
                    idField.getText(),
                    nameField.getText()
            );

            allStudents.add(s);
            semStudents.add(s);

            idField.clear();
            nameField.clear();

            alert("Student added");
        });

        // EVALUATE
        evalBtn.setOnAction(_ -> evaluate());

        // PRINT
        printOneBtn.setOnAction(_ -> printIndividual());
        printAllBtn.setOnAction(_ ->
                PDFResultWriter.printAllResults(
                        results, semBox.getValue())
        );

        // RESET (CONFIRM)
        resetBtn.setOnAction(_ -> {

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirm Reset");
            confirm.setHeaderText("Reset All Data");
            confirm.setContentText(
                    "This will clear all students and results.\nContinue?"
            );

            Optional<ButtonType> res = confirm.showAndWait();
            if (res.isEmpty() || res.get() != ButtonType.OK) return;

            allStudents.clear();
            semStudents.clear();
            results.clear();

            selectedStudent = null;
            studentList.getSelectionModel().clearSelection();

            clearMarks();
            clearResultLabels();
            disableMarks();

            idField.clear();
            nameField.clear();

            semBox.getSelectionModel().clearSelection();
            semBox.setDisable(true);

            alert("System reset. Import new PDF.");
        });

        /* ---------- LAYOUT ---------- */
        VBox root = new VBox(16,
                title,
                new HBox(10, importBtn),
                semBox,
                new Label("Students"),
                studentList,
                new Label("Add Student"),
                addBox,
                new Label("Enter Marks"),
                markGrid,
                totalLbl, percentLbl, gradeLbl, resultLbl,
                new HBox(10, evalBtn, printOneBtn, printAllBtn,resetBtn)
        );

        root.setPadding(new Insets(18));

        Scene scene = new Scene(root, 900, 750);
        scene.getStylesheets().add(
                getClass().getResource("style.css").toExternalForm()
        );

        stage.setScene(scene);
        stage.setTitle("MCA Result Processing System");
        stage.show();
    }

    /* ---------- LOGIC ---------- */

    private void evaluate() {

        if (selectedStudent == null) return;

        int total = 0;
        boolean pass = true;
        int[] m = new int[4];

        try {
            for (int i = 0; i < 4; i++) {
                m[i] = Integer.parseInt(markFields[i].getText());
                if (m[i] < 0 || m[i] > 100) throw new Exception();
                total += m[i];
                if (m[i] < 35) pass = false;
            }
        } catch (Exception e) {
            alert("Enter valid marks (0–100)");
            return;
        }

        double percent = total / 4.0;
        String grade =
                percent >= 75 ? "A" :
                percent >= 60 ? "B" :
                percent >= 50 ? "C" : "Fail";

        String status = pass ? "PASS" : "FAIL";

        results.removeIf(r ->
                r.getStudent().getId()
                        .equals(selectedStudent.getId())
        );

        results.add(new Result(
                selectedStudent, m,
                total, percent, grade, status
        ));

        totalLbl.setText("Total: " + total);
        percentLbl.setText("Percentage: " + percent);
        gradeLbl.setText("Grade: " + grade);
        resultLbl.setText("Result: " + status);
    }

    private void printIndividual() {
        for (Result r : results) {
            if (r.getStudent().equals(selectedStudent)) {
                PDFTemplateFiller.fill(
                        r, semBox.getValue()
                );
                alert("Individual PDF created");
                return;
            }
        }
        alert("Evaluate student first");
    }

    /* ---------- HELPERS ---------- */

    private void loadSubjects(String sem) {

        if (sem == null || sem.isBlank()) {
            return;   // 🚑 stop if reset / not selected
        }

        int idx = switch (sem) {
            case "SEM1" -> 0;
            case "SEM2" -> 1;
            case "SEM3" -> 2;
            case "SEM4" -> 3;
            default -> -1;
        };

        if (idx < 0) return;

        for (int i = 0; i < 4; i++) {
            subjectLabels[i].setText(subjects[idx][i]);
        }
    }


    private void clearMarks() {
        for (TextField tf : markFields) tf.clear();
    }

    private void disableMarks() {
        for (TextField tf : markFields) tf.setDisable(true);
        evalBtn.setDisable(true);
    }

    private void clearResultLabels() {
        totalLbl.setText("Total: -");
        percentLbl.setText("Percentage: -");
        gradeLbl.setText("Grade: -");
        resultLbl.setText("Result: -");
    }

    private void alert(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
