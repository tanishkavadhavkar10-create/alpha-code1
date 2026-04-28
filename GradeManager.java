import java.io.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GradeManager {
    private List<Student> students;

    public GradeManager() {
        students = new ArrayList<>();
    }

    public void addStudent(Student student) {
        students.add(student);
    }

    public void removeStudent(int index) {
        if (index >= 0 && index < students.size()) {
            students.remove(index);
        }
    }

    public void clearAll() {
        students.clear();
    }

    public List<Student> getStudents() {
        return students;
    }

    public double getAverageGrade() {
        if (students.isEmpty()) return 0.0;
        double sum = 0;
        for (Student s : students) {
            sum += s.getGrade();
        }
        return sum / students.size();
    }

    public double getHighestGrade() {
        if (students.isEmpty()) return 0.0;
        double max = Double.MIN_VALUE;
        for (Student s : students) {
            if (s.getGrade() > max) {
                max = s.getGrade();
            }
        }
        return max;
    }

    public double getLowestGrade() {
        if (students.isEmpty()) return 0.0;
        double min = Double.MAX_VALUE;
        for (Student s : students) {
            if (s.getGrade() < min) {
                min = s.getGrade();
            }
        }
        return min;
    }

    public void sortByName() {
        students.sort(Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER));
    }

    public void sortByGrade() {
        students.sort((s1, s2) -> Double.compare(s2.getGrade(), s1.getGrade())); // Descending
    }

    public void saveToFile(String filename) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (Student s : students) {
                writer.write(s.getName() + "," + s.getGrade());
                writer.newLine();
            }
        }
    }

    public void loadFromFile(String filename) throws IOException {
        students.clear();
        File file = new File(filename);
        if (!file.exists()) return;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    students.add(new Student(parts[0], Double.parseDouble(parts[1])));
                }
            }
        }
    }
}
