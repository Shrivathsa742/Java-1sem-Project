package result;

import java.awt.Desktop;
import java.io.File;
import java.util.List;

import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

public class PDFResultWriter {

    public static void printAllResults(
            List<Result> results, String semester) {

        try {
            File file = new File("All_Results_" + semester + ".pdf");
            if (file.exists()) file.delete();

            PDDocument doc = new PDDocument();
            PDPage page = new PDPage();
            doc.addPage(page);

            PDPageContentStream cs =
                    new PDPageContentStream(doc, page);

            /* ---------- TITLE ---------- */
            String title = "MCA " + semester + " RESULT SHEET";
            float titleWidth =
                    PDType1Font.TIMES_BOLD.getStringWidth(title) / 1000 * 18;

            float pageWidth = page.getMediaBox().getWidth();
            float centerX = (pageWidth - titleWidth) / 2;

            cs.beginText();
            cs.setFont(PDType1Font.TIMES_BOLD, 18);
            cs.newLineAtOffset(centerX, 750);
            cs.showText(title);
            cs.endText();


            /* ---------- TABLE SETTINGS ---------- */
            float startX = 40;
            float startY = 700;
            float rowHeight = 25;

            float colId = 100;
            float colName = 200;
            float colTotal = 60;
            float colGrade = 60;
            float colResult = 80;

            float tableWidth =
                    colId + colName + colTotal + colGrade + colResult;

            /* ---------- HEADER ROW ---------- */
            drawRow(cs, startX, startY, tableWidth, rowHeight);

            cs.setFont(PDType1Font.TIMES_BOLD, 11);
            writeText(cs, "STUDENT ID", startX + 5, startY - 17);
            writeText(cs, "STUDENT NAME", startX + colId + 5, startY - 17);
            writeText(cs, "TOTAL", startX + colId + colName + 10, startY - 17);
            writeText(cs, "GRADE",
                    startX + colId + colName + colTotal + 10,
                    startY - 17);
            writeText(cs, "RESULT",
                    startX + colId + colName + colTotal + colGrade + 10,
                    startY - 17);

            startY -= rowHeight;

            /* ---------- DATA ROWS ---------- */
            cs.setFont(PDType1Font.TIMES_ROMAN, 11);

            for (Result r : results) {

                drawRow(cs, startX, startY, tableWidth, rowHeight);

                writeText(cs,
                        r.getStudent().getId(),
                        startX + 5,
                        startY - 17);

                writeText(cs,
                        r.getStudent().getName(),
                        startX + colId + 5,
                        startY - 17);

                writeText(cs,
                        String.valueOf(r.getTotal()),
                        startX + colId + colName + 15,
                        startY - 17);

                writeText(cs,
                        r.getGrade(),
                        startX + colId + colName + colTotal + 15,
                        startY - 17);

                if (r.getStatus().equalsIgnoreCase("FAIL")) {
                    cs.setFont(PDType1Font.TIMES_BOLD, 11);
                }

                writeText(cs,
                        r.getStatus(),
                        startX + colId + colName + colTotal + colGrade + 15,
                        startY - 17);

                cs.setFont(PDType1Font.TIMES_ROMAN, 11);
                startY -= rowHeight;
            }

            cs.close();
            doc.save(file);
            doc.close();

            Desktop.getDesktop().open(file);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* ---------- HELPER METHODS ---------- */

    private static void drawRow(
            PDPageContentStream cs,
            float x,
            float y,
            float width,
            float height) throws Exception {

        // Top line
        cs.moveTo(x, y);
        cs.lineTo(x + width, y);
        cs.stroke();

        // Bottom line
        cs.moveTo(x, y - height);
        cs.lineTo(x + width, y - height);
        cs.stroke();
    }

    private static void writeText(
            PDPageContentStream cs,
            String text,
            float x,
            float y) throws Exception {

        cs.beginText();
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
    }
}
