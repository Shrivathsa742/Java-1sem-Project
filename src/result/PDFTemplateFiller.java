package result;

import java.awt.Desktop;
import java.io.File;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;

public class PDFTemplateFiller {

    public static void fill(Result r, String semester) {

        try {
            // ---------- INPUT & OUTPUT ----------
            File templateFile = new File("result_template.pdf");
            File outputFile =
                    new File("Result_" + r.getStudent().getId() + ".pdf");

            // ---------- LOAD TEMPLATE ----------
            PDDocument document = PDDocument.load(templateFile);

            PDAcroForm form =
                    document.getDocumentCatalog().getAcroForm();

            if (form == null) {
                System.out.println("PDF template has no form fields");
                document.close();
                return;
            }

            // ✅ BEST PRACTICE (NO WARNINGS)
            form.setNeedAppearances(false);

            // ---------- STUDENT DETAILS ----------
            form.getField("student_id")
                    .setValue(r.getStudent().getId());

            form.getField("student_name")
                    .setValue(r.getStudent().getName());

            form.getField("semester")
                    .setValue(semester);

            // ---------- SUBJECTS BASED ON SEMESTER ----------
            String[] subs;

            switch (semester) {
                case "SEM1":
                    subs = new String[]{"Java","Maths","OS","DBMS"};
                    break;
                case "SEM2":
                    subs = new String[]{"DS","CN","OOP","SE"};
                    break;
                case "SEM3":
                    subs = new String[]{"WT","Cloud","AI","ML"};
                    break;
                case "SEM4":
                    subs = new String[]{"BigData","Cyber","Project","Elective"};
                    break;
                default:
                    subs = new String[]{"-","-","-","-"};
            }

            // ---------- SUBJECT NAMES ----------
            form.getField("sub1_name").setValue(subs[0]);
            form.getField("sub2_name").setValue(subs[1]);
            form.getField("sub3_name").setValue(subs[2]);
            form.getField("sub4_name").setValue(subs[3]);

            // ---------- MARKS ----------
            int[] m = r.getMarks();

            form.getField("sub1").setValue(String.valueOf(m[0]));
            form.getField("sub2").setValue(String.valueOf(m[1]));
            form.getField("sub3").setValue(String.valueOf(m[2]));
            form.getField("sub4").setValue(String.valueOf(m[3]));

            // ---------- SUMMARY ----------
            form.getField("total")
                    .setValue(String.valueOf(r.getTotal()));

            form.getField("percentage")
                    .setValue(String.valueOf(r.getPercentage()));

            form.getField("grade")
                    .setValue(r.getGrade());

            form.getField("result")
                    .setValue(r.getStatus());

            // ✅ REFRESH APPEARANCES EXPLICITLY
            form.refreshAppearances();

            // ---------- LOCK THE FORM ----------
            form.flatten();

            // ---------- SAVE & OPEN ----------
            document.save(outputFile);
            document.close();

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(outputFile);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
