package result;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public class PDFStudentReader {

    public static List<Student> loadFromPDF(File pdfFile) {

        List<Student> students = new ArrayList<>();

        try (PDDocument document = PDDocument.load(pdfFile)) {

            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);

            String[] lines = text.split("\\r?\\n");

            String currentSemester = null;

            for (String line : lines) {

                line = line.trim();

                // Skip empty lines
                if (line.isEmpty()) continue;

                // Detect semester header (SEM1, SEM2, ...)
                if (line.matches("SEM\\d+")) {
                    currentSemester = line;
                    continue;
                }

                // Student line: USN,NAME
                if (currentSemester != null && line.contains(",")) {

                    String[] parts = line.split(",", 2);

                    if (parts.length == 2) {
                        String usn = parts[0].trim();
                        String name = parts[1].trim();

                        students.add(new Student(
                                currentSemester,
                                usn,
                                name
                        ));
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return students;
    }
}
