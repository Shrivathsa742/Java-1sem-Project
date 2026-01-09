package result;

public class Student {

    private String semester;
    private String id;
    private String name;

    public Student(String semester, String id, String name) {
        this.semester = semester;
        this.id = id;
        this.name = name;
    }

    public String getSemester() { return semester; }
    public String getId() { return id; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}