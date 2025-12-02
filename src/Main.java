import java.io.*;
import java.util.*;

// ------------------- PERSON -------------------
abstract class Person {
    protected String name;
    protected int age;

    public Person(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public abstract void printInfo();
    public abstract String serialize();
}

// ------------------- STUDENT -------------------
class Student extends Person {
    private List<Integer> grades;
    private List<String> subjects;

    public Student(String name, int age, List<Integer> grades, List<String> subjects) {
        super(name, age);
        this.grades = grades;
        this.subjects = subjects;
    }

    @Override
    public void printInfo() {
        System.out.println("----- Student -----");
        System.out.println("Name: " + name + ", Age: " + age);
        System.out.println("Grades: " + grades);
        System.out.println("Subjects: " + subjects);
    }

    @Override
    public String serialize() {
        return "TYPE:STUDENT\n" +
                "NAME:" + name + "\n" +
                "AGE:" + age + "\n" +
                "GRADES:" + String.join(",", grades.stream().map(String::valueOf).toList()) + "\n" +
                "SUBJECTS:" + String.join(",", subjects) + "\n";
    }
}

// ------------------- TEACHER -------------------
class Teacher extends Person {
    private double salary;
    private List<String> subjects;

    public Teacher(String name, int age, double salary, List<String> subjects) {
        super(name, age);
        this.salary = salary;
        this.subjects = subjects;
    }

    @Override
    public void printInfo() {
        System.out.println("----- Teacher -----");
        System.out.println("Name: " + name + ", Age: " + age);
        System.out.println("Salary: " + salary);
        System.out.println("Subjects taught: " + subjects);
    }

    @Override
    public String serialize() {
        return "TYPE:TEACHER\n" +
                "NAME:" + name + "\n" +
                "AGE:" + age + "\n" +
                "SALARY:" + salary + "\n" +
                "SUBJECTS:" + String.join(",", subjects) + "\n";
    }
}

// ------------------- SAFE SERIALIZER -------------------
class PersonSerializer {

    public static void savePersons(List<Person> people, String filename) {
        try (PrintWriter out = new PrintWriter(new FileWriter(filename))) {
            for (Person p : people) {
                out.println("-----");
                out.print(p.serialize());
            }
            System.out.println("Saved to " + filename);
        } catch (IOException e) {
            System.out.println("Saving error: " + e.getMessage());
        }
    }

    public static List<Person> loadPersons(String filename) {
        List<Person> persons = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;

            while ((line = br.readLine()) != null) {
                if (!line.equals("-----")) continue;

                try {
                    String typeLine = br.readLine();
                    String nameLine = br.readLine();
                    String ageLine = br.readLine();

                    if (typeLine == null || nameLine == null || ageLine == null) {
                        System.out.println("Skipped: incomplete record.");
                        continue;
                    }

                    String type = safeSplit(typeLine);
                    String name = safeSplit(nameLine);
                    Integer age = safeParseInt(ageLine);

                    if (type == null || name == null || age == null) {
                        System.out.println("Skipped: invalid base fields.");
                        continue;
                    }

                    if (type.equals("STUDENT")) {
                        String gradesLine = br.readLine();
                        String subjectsLine = br.readLine();

                        if (gradesLine == null || subjectsLine == null) {
                            System.out.println("Skipped: incomplete student.");
                            continue;
                        }

                        // 🛑 Multi-line SUBJECTS detection
                        if (!subjectsLine.startsWith("SUBJECTS:")) {
                            System.out.println("Skipped: multi-line SUBJECTS not allowed.");
                            continue;
                        }

                        List<Integer> grades = safeParseIntList(gradesLine);
                        List<String> subjects = safeParseStringList(subjectsLine);

                        if (grades == null || subjects == null) {
                            System.out.println("Skipped: bad student data.");
                            continue;
                        }

                        persons.add(new Student(name, age, grades, subjects));
                    }

                    else if (type.equals("TEACHER")) {
                        String salaryLine = br.readLine();
                        String subjectsLine = br.readLine();

                        if (salaryLine == null || subjectsLine == null) {
                            System.out.println("Skipped: incomplete teacher.");
                            continue;
                        }

                        // 🛑 Multi-line SUBJECTS detection
                        if (!subjectsLine.startsWith("SUBJECTS:")) {
                            System.out.println("Skipped: multi-line SUBJECTS not allowed.");
                            continue;
                        }

                        Double salary = safeParseDouble(salaryLine);
                        List<String> subjects = safeParseStringList(subjectsLine);

                        if (salary == null || subjects == null) {
                            System.out.println("Skipped: bad teacher data.");
                            continue;
                        }

                        persons.add(new Teacher(name, age, salary, subjects));
                    }

                    else {
                        System.out.println("Skipped: unknown TYPE.");
                    }

                } catch (Exception e) {
                    System.out.println("Skipped: corrupted record.");
                }
            }

        } catch (IOException e) {
            System.out.println("Load error: " + e.getMessage());
        }

        return persons;
    }

    // ------------------- SAFE PARSE HELPERS -------------------
    private static String safeSplit(String line) {
        if (line == null || !line.contains(":")) return null;
        String[] parts = line.split(":", 2);
        return parts.length == 2 ? parts[1] : null;
    }

    private static Integer safeParseInt(String line) {
        try {
            String v = safeSplit(line);
            return v == null ? null : Integer.parseInt(v);
        } catch (Exception e) { return null; }
    }

    private static Double safeParseDouble(String line) {
        try {
            String v = safeSplit(line);
            return v == null ? null : Double.parseDouble(v);
        } catch (Exception e) { return null; }
    }

    private static List<Integer> safeParseIntList(String line) {
        try {
            String v = safeSplit(line);
            if (v == null) return null;
            List<Integer> nums = new ArrayList<>();
            for (String s : v.split(",")) nums.add(Integer.parseInt(s));
            return nums;
        } catch (Exception e) { return null; }
    }

    private static List<String> safeParseStringList(String line) {
        String v = safeSplit(line);
        return v == null ? null : Arrays.asList(v.split(","));
    }
}

// ------------------- MAIN 1: WRITE FILE -------------------
class MainWrite {
    public static void main(String[] args) {

        List<Person> people = new ArrayList<>();

        people.add(new Student("Nazar", 19,
                Arrays.asList(67, 67, 67),
                Arrays.asList("Math", "Programming", "Physics")));

        people.add(new Student("Nazar1", 20,
                Arrays.asList(77, 77, 77),
                Arrays.asList("History", "Art")));

        people.add(new Student("Dmytro", 18,
                Arrays.asList(88, 81, 95),
                Arrays.asList("Biology", "Chemistry")));

        people.add(new Teacher("DrAdams", 45,
                5000.00,
                Arrays.asList("Algorithms", "DataStructures")));

        people.add(new Teacher("MrsBrown", 50,
                6200.25,
                Arrays.asList("Math", "Statistics")));

        PersonSerializer.savePersons(people, "people.txt");
        System.out.println("People saved.");
    }
}

// ------------------- MAIN 2: READ FILE -------------------
class MainRead {
    public static void main(String[] args) {

        List<Person> loaded = PersonSerializer.loadPersons("people.txt");

        System.out.println("\n--- LOADED PEOPLE ---\n");
        for (Person p : loaded) {
            p.printInfo();
            System.out.println();
        }
    }
}
