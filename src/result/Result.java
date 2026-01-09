package result;

public class Result {

    private Student student;
    private int[] marks;
    private int total;
    private double percentage;
    private String grade;
    private String status;

    public Result(Student student, int[] marks,
                  int total, double percentage,
                  String grade, String status) {
        this.student = student;
        this.marks = marks;
        this.total = total;
        this.percentage = percentage;
        this.grade = grade;
        this.status = status;
    }

    public Student getStudent() { return student; }
    public int[] getMarks() { return marks; }
    public int getTotal() { return total; }
    public double getPercentage() { return percentage; }
    public String getGrade() { return grade; }
    public String getStatus() { return status; }
}
