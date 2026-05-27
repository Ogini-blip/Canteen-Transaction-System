package canteen;

public class Student {
    private String studentID, name, course;

    public Student(String studentID, String name, String course) {
        this.studentID = studentID;
        this.name = name;
        this.course = course;
    }

    public String getStudentID() { return studentID; }
    public String getName()      { return name; }
    public String getCourse()    { return course; }
}