import java.util.*;
import java.text.DecimalFormat;

/**
 * Student Grade Management System
 * Implements Boundary Value Analysis test cases and supports white-box testing
 * 
 * Business Rules:
 * - Final Grade = (Assignment×0.4 + Exam×0.6) × (Attendance/100)
 * - Letter Grades: A≥90, B≥80, C≥70, D≥60, F<60
 * - Students with <75% attendance automatically receive Grade F
 */

// Custom exception classes for better error handling
class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}

class GradeCalculationResult {
    private boolean success;
    private String errorMessage;
    private double finalScore;
    private char letterGrade;
    private boolean attendanceOverride;
    
    // Constructor for successful calculation
    public GradeCalculationResult(double finalScore, char letterGrade, boolean attendanceOverride) {
        this.success = true;
        this.errorMessage = null;
        this.finalScore = finalScore;
        this.letterGrade = letterGrade;
        this.attendanceOverride = attendanceOverride;
    }
    
    // Constructor for error case
    public GradeCalculationResult(String errorMessage) {
        this.success = false;
        this.errorMessage = errorMessage;
        this.finalScore = 0.0;
        this.letterGrade = 'F';
        this.attendanceOverride = false;
    }
    
    // Getters
    public boolean isSuccess() { return success; }
    public String getErrorMessage() { return errorMessage; }
    public double getFinalScore() { return finalScore; }
    public char getLetterGrade() { return letterGrade; }
    public boolean hasAttendanceOverride() { return attendanceOverride; }
    
    @Override
    public String toString() {
        if (!success) {
            return "Error: " + errorMessage;
        }
        
        if (attendanceOverride) {
            return "Grade=F (Attendance <75%)";
        } else {
            DecimalFormat df = new DecimalFormat("#.###");
            return "Final=" + df.format(finalScore) + ", Grade=" + letterGrade;
        }
    }
}

public class GradeCalculator {
    // Input boundary constants
    private static final int MIN_ASSIGNMENT = 0;
    private static final int MAX_ASSIGNMENT = 100;
    private static final int MIN_EXAM = 0;
    private static final int MAX_EXAM = 100;
    private static final double MIN_ATTENDANCE = 0.0;
    private static final double MAX_ATTENDANCE = 100.0;
    private static final int MIN_CREDIT_HOURS = 1;
    private static final int MAX_CREDIT_HOURS = 6;
    private static final double ATTENDANCE_THRESHOLD = 75.0;
    
    // Weight constants
    private static final double ASSIGNMENT_WEIGHT = 0.4;
    private static final double EXAM_WEIGHT = 0.6;
    
    /**
     * Validates all input parameters
     * @param assignmentScore Assignment score (0-100)
     * @param examScore Exam score (0-100)
     * @param attendancePercentage Attendance percentage (0.0-100.0)
     * @param creditHours Credit hours (1-6)
     * @throws InvalidInputException if any input is invalid
     */
    public void validateInputs(int assignmentScore, int examScore, 
                              double attendancePercentage, int creditHours) 
                              throws InvalidInputException {
        
        // Validate Assignment Score
        if (assignmentScore < MIN_ASSIGNMENT) {
            throw new InvalidInputException("Assignment score must be ≥0");
        }
        if (assignmentScore > MAX_ASSIGNMENT) {
            throw new InvalidInputException("Assignment score must be ≤100");
        }
        
        // Validate Exam Score
        if (examScore < MIN_EXAM) {
            throw new InvalidInputException("Exam score must be ≥0");
        }
        if (examScore > MAX_EXAM) {
            throw new InvalidInputException("Exam score must be ≤100");
        }
        
        // Validate Attendance Percentage
        if (attendancePercentage < MIN_ATTENDANCE) {
            throw new InvalidInputException("Attendance must be ≥0%");
        }
        if (attendancePercentage > MAX_ATTENDANCE) {
            throw new InvalidInputException("Attendance must be ≤100%");
        }
        
        // Validate Credit Hours
        if (creditHours < MIN_CREDIT_HOURS) {
            throw new InvalidInputException("Credit hours must be ≥1");
        }
        if (creditHours > MAX_CREDIT_HOURS) {
            throw new InvalidInputException("Credit hours must be ≤6");
        }
    }
    
    /**
     * Calculates weighted final score
     * Formula: (Assignment×0.4 + Exam×0.6) × (Attendance/100)
     */
    public double calculateWeightedScore(int assignmentScore, int examScore, 
                                        double attendancePercentage) {
        double weightedAcademic = (assignmentScore * ASSIGNMENT_WEIGHT) + 
                                 (examScore * EXAM_WEIGHT);
        double attendanceMultiplier = attendancePercentage / 100.0;
        return weightedAcademic * attendanceMultiplier;
    }
    
    /**
     * Converts numerical score to letter grade
     * Applies attendance business rule override
     */
    public char getLetterGrade(double finalScore, double attendancePercentage) {
        // Business Rule: Students with <75% attendance get F regardless of score
        if (attendancePercentage < ATTENDANCE_THRESHOLD) {
            return 'F';
        }
        
        // Standard letter grade assignment
        if (finalScore >= 90) return 'A';
        else if (finalScore >= 80) return 'B';
        else if (finalScore >= 70) return 'C';
        else if (finalScore >= 60) return 'D';
        else return 'F';
    }
    
    /**
     * Main method to calculate student grade
     * Returns GradeCalculationResult with complete information
     */
    public GradeCalculationResult calculateGrade(int assignmentScore, int examScore,
                                               double attendancePercentage, int creditHours) {
        try {
            // Input validation
            validateInputs(assignmentScore, examScore, attendancePercentage, creditHours);
            
            // Calculate final score
            double finalScore = calculateWeightedScore(assignmentScore, examScore, attendancePercentage);
            
            // Determine letter grade
            char letterGrade = getLetterGrade(finalScore, attendancePercentage);
            
            // Check if attendance override was applied
            boolean attendanceOverride = attendancePercentage < ATTENDANCE_THRESHOLD;
            
            return new GradeCalculationResult(finalScore, letterGrade, attendanceOverride);
            
        } catch (InvalidInputException e) {
            return new GradeCalculationResult(e.getMessage());
        }
    }
    
    /**
     * Utility method for formatted grade summary
     */
    public String getGradeSummary(int assignmentScore, int examScore,
                                 double attendancePercentage, int creditHours) {
        GradeCalculationResult result = calculateGrade(assignmentScore, examScore,
                                                     attendancePercentage, creditHours);
        return result.toString();
    }
}

/**
 * Individual student record management
 */
class StudentRecord {
    private String studentId;
    private String name;
    private Map<String, CourseGrade> courseGrades;
    private GradeCalculator calculator;
    
    public StudentRecord(String studentId, String name) {
        this.studentId = studentId;
        this.name = name;
        this.courseGrades = new HashMap<>();
        this.calculator = new GradeCalculator();
    }
    
    /**
     * Add grade for a specific course
     */
    public GradeCalculationResult addCourseGrade(String courseCode, int assignmentScore,
                                               int examScore, double attendancePercentage,
                                               int creditHours) {
        GradeCalculationResult result = calculator.calculateGrade(assignmentScore, examScore,
                                                                attendancePercentage, creditHours);
        
        CourseGrade courseGrade = new CourseGrade(assignmentScore, examScore,
                                                attendancePercentage, creditHours, result);
        courseGrades.put(courseCode, courseGrade);
        
        return result;
    }
    
    /**
     * Calculate overall GPA across all courses
     */
    public double calculateGPA() {
        if (courseGrades.isEmpty()) {
            return 0.0;
        }
        
        double totalGradePoints = 0.0;
        int totalCreditHours = 0;
        
        Map<Character, Double> gradePoints = new HashMap<>();
        gradePoints.put('A', 4.0);
        gradePoints.put('B', 3.0);
        gradePoints.put('C', 2.0);
        gradePoints.put('D', 1.0);
        gradePoints.put('F', 0.0);
        
        for (CourseGrade courseGrade : courseGrades.values()) {
            if (courseGrade.getResult().isSuccess()) {
                char letterGrade = courseGrade.getResult().getLetterGrade();
                int creditHours = courseGrade.getCreditHours();
                
                totalGradePoints += gradePoints.get(letterGrade) * creditHours;
                totalCreditHours += creditHours;
            }
        }
        
        if (totalCreditHours == 0) {
            return 0.0;
        }
        
        return Math.round((totalGradePoints / totalCreditHours) * 100.0) / 100.0;
    }
    
    // Getters
    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public Map<String, CourseGrade> getCourseGrades() { return courseGrades; }
}

/**
 * Course grade data structure
 */
class CourseGrade {
    private int assignmentScore;
    private int examScore;
    private double attendancePercentage;
    private int creditHours;
    private GradeCalculationResult result;
    
    public CourseGrade(int assignmentScore, int examScore, double attendancePercentage,
                      int creditHours, GradeCalculationResult result) {
        this.assignmentScore = assignmentScore;
        this.examScore = examScore;
        this.attendancePercentage = attendancePercentage;
        this.creditHours = creditHours;
        this.result = result;
    }
    
    // Getters
    public int getAssignmentScore() { return assignmentScore; }
    public int getExamScore() { return examScore; }
    public double getAttendancePercentage() { return attendancePercentage; }
    public int getCreditHours() { return creditHours; }
    public GradeCalculationResult getResult() { return result; }
}

/**
 * Complete system for managing multiple students and courses
 */
class GradeManagementSystem {
    private Map<String, StudentRecord> students;
    private Map<String, Course> courses;
    private GradeCalculator calculator;
    
    public GradeManagementSystem() {
        this.students = new HashMap<>();
        this.courses = new HashMap<>();
        this.calculator = new GradeCalculator();
    }
    
    /**
     * Add new student to the system
     */
    public boolean addStudent(String studentId, String name) {
        if (students.containsKey(studentId)) {
            System.out.println("Error: Student ID already exists");
            return false;
        }
        
        students.put(studentId, new StudentRecord(studentId, name));
        System.out.println("Student added successfully: " + name);
        return true;
    }
    
    /**
     * Add new course to the system
     */
    public boolean addCourse(String courseCode, String courseName, int creditHours) {
        if (courses.containsKey(courseCode)) {
            System.out.println("Error: Course code already exists");
            return false;
        }
        
        courses.put(courseCode, new Course(courseCode, courseName, creditHours));
        System.out.println("Course added successfully: " + courseName);
        return true;
    }
    
    /**
     * Record grade for a student in a specific course
     */
    public GradeCalculationResult recordGrade(String studentId, String courseCode,
                                            int assignmentScore, int examScore,
                                            double attendancePercentage) {
        if (!students.containsKey(studentId)) {
            return new GradeCalculationResult("Student not found");
        }
        
        if (!courses.containsKey(courseCode)) {
            return new GradeCalculationResult("Course not found");
        }
        
        Course course = courses.get(courseCode);
        StudentRecord student = students.get(studentId);
        
        return student.addCourseGrade(courseCode, assignmentScore, examScore,
                                    attendancePercentage, course.getCreditHours());
    }
    
    /**
     * Get student's complete transcript
     */
    public void printStudentTranscript(String studentId) {
        if (!students.containsKey(studentId)) {
            System.out.println("Error: Student not found");
            return;
        }
        
        StudentRecord student = students.get(studentId);
        System.out.println("\n=== TRANSCRIPT ===");
        System.out.println("Student: " + student.getName() + " (ID: " + student.getStudentId() + ")");
        System.out.println("Courses:");
        
        for (Map.Entry<String, CourseGrade> entry : student.getCourseGrades().entrySet()) {
            String courseCode = entry.getKey();
            CourseGrade grade = entry.getValue();
            Course course = courses.get(courseCode);
            
            System.out.printf("  %s - %s: %s%n", 
                courseCode, 
                course != null ? course.getCourseName() : "Unknown Course",
                grade.getResult().toString());
        }
        
        System.out.printf("Overall GPA: %.2f%n", student.calculateGPA());
    }
    
    // Getters
    public Map<String, StudentRecord> getStudents() { return students; }
    public Map<String, Course> getCourses() { return courses; }
}

/**
 * Course information class
 */
class Course {
    private String courseCode;
    private String courseName;
    private int creditHours;
    
    public Course(String courseCode, String courseName, int creditHours) {
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.creditHours = creditHours;
    }
    
    // Getters
    public String getCourseCode() { return courseCode; }
    public String getCourseName() { return courseName; }
    public int getCreditHours() { return creditHours; }
}

/**
 * BVA Test Runner - Executes all test cases from the assignment
 */
class BVATestRunner {
    private GradeCalculator calculator;
    
    public BVATestRunner() {
        this.calculator = new GradeCalculator();
    }
    
    /**
     * Execute all Normal BVA test cases
     */
    public void runNormalBVATests() {
        System.out.println("=== NORMAL BVA TEST CASES ===");
        
        Object[][] normalCases = {
            {"N01", 0, 50, 75.0, 3},
            {"N02", 1, 50, 75.0, 3},
            {"N03", 99, 50, 75.0, 3},
            {"N04", 100, 50, 75.0, 3},
            {"N05", 50, 0, 75.0, 3},
            {"N06", 50, 1, 75.0, 3},
            {"N07", 50, 99, 75.0, 3},
            {"N08", 50, 100, 75.0, 3},
            {"N09", 80, 90, 0.0, 3},
            {"N10", 80, 90, 0.1, 3},
            {"N11", 80, 90, 74.9, 3},
            {"N12", 80, 90, 75.0, 3},
            {"N13", 80, 90, 99.9, 3},
            {"N14", 80, 90, 100.0, 3},
            {"N15", 50, 50, 75.0, 1},
            {"N16", 50, 50, 75.0, 6}
        };
        
        for (Object[] testCase : normalCases) {
            String tcId = (String) testCase[0];
            int a = (Integer) testCase[1];
            int b = (Integer) testCase[2];
            double c = (Double) testCase[3];
            int d = (Integer) testCase[4];
            
            String result = calculator.getGradeSummary(a, b, c, d);
            System.out.printf("%s: A=%d, B=%d, C=%.1f, D=%d → %s%n", tcId, a, b, c, d, result);
        }
    }
    
    /**
     * Execute all Robust BVA test cases
     */
    public void runRobustBVATests() {
        System.out.println("\n=== ROBUST BVA TEST CASES ===");
        
        Object[][] robustCases = {
            {"R01", -1, 50, 75.0, 3},
            {"R02", 101, 50, 75.0, 3},
            {"R03", 50, -1, 75.0, 3},
            {"R04", 50, 101, 75.0, 3},
            {"R05", 50, 50, -0.1, 3},
            {"R06", 50, 50, 100.1, 3},
            {"R07", 50, 50, 75.0, 0},
            {"R08", 50, 50, 75.0, 7}
        };
        
        for (Object[] testCase : robustCases) {
            String tcId = (String) testCase[0];
            int a = (Integer) testCase[1];
            int b = (Integer) testCase[2];
            double c = (Double) testCase[3];
            int d = (Integer) testCase[4];
            
            String result = calculator.getGradeSummary(a, b, c, d);
            System.out.printf("%s: A=%d, B=%d, C=%.1f, D=%d → %s%n", tcId, a, b, c, d, result);
        }
    }
    
    /**
     * Execute all Worst Case BVA test cases
     */
    public void runWorstCaseBVATests() {
        System.out.println("\n=== WORST CASE BVA TEST CASES ===");
        
        Object[][] worstCases = {
            {"W01", 0, 0, 0.0, 1},
            {"W02", 0, 0, 100.0, 1},
            {"W03", 0, 0, 0.0, 6},
            {"W04", 0, 0, 100.0, 6},
            {"W05", 0, 100, 0.0, 1},
            {"W06", 0, 100, 100.0, 1},
            {"W07", 0, 100, 0.0, 6},
            {"W08", 0, 100, 100.0, 6},
            {"W09", 100, 0, 0.0, 1},
            {"W10", 100, 0, 100.0, 1},
            {"W11", 100, 0, 0.0, 6},
            {"W12", 100, 0, 100.0, 6},
            {"W13", 100, 100, 0.0, 1},
            {"W14", 100, 100, 100.0, 1},
            {"W15", 100, 100, 0.0, 6},
            {"W16", 100, 100, 100.0, 6}
        };
        
        for (Object[] testCase : worstCases) {
            String tcId = (String) testCase[0];
            int a = (Integer) testCase[1];
            int b = (Integer) testCase[2];
            double c = (Double) testCase[3];
            int d = (Integer) testCase[4];
            
            String result = calculator.getGradeSummary(a, b, c, d);
            System.out.printf("%s: A=%d, B=%d, C=%.1f, D=%d → %s%n", tcId, a, b, c, d, result);
        }
    }
    
    /**
     * Run all BVA test cases
     */
    public void runAllBVATests() {
        runNormalBVATests();
        runRobustBVATests();
        runWorstCaseBVATests();
        
        System.out.println("\n=== TEST SUMMARY ===");
        System.out.println("Normal BVA: 16 test cases");
        System.out.println("Robust BVA: 8 test cases");
        System.out.println("Worst Case BVA: 16 test cases");
        System.out.println("Total: 40 test cases executed");
    }
}

/**
 * Main application class with CLI interface
 */
class GradeManagementApp {
    private GradeManagementSystem system;
    private Scanner scanner;
    
    public GradeManagementApp() {
        this.system = new GradeManagementSystem();
        this.scanner = new Scanner(System.in);
    }
    
    /**
     * Display main menu
     */
    public void displayMenu() {
        System.out.println("\n=== STUDENT GRADE MANAGEMENT SYSTEM ===");
        System.out.println("1. Add Student");
        System.out.println("2. Add Course");
        System.out.println("3. Record Grade");
        System.out.println("4. View Student Transcript");
        System.out.println("5. Calculate Single Grade");
        System.out.println("6. Run BVA Test Cases");
        System.out.println("7. Run Error Handling Demo");
        System.out.println("8. Exit");
        System.out.print("Choose an option (1-8): ");
    }
    
    /**
     * Handle user menu selection
     */
    public void handleMenuChoice(int choice) {
        switch (choice) {
            case 1:
                addStudentInteractive();
                break;
            case 2:
                addCourseInteractive();
                break;
            case 3:
                recordGradeInteractive();
                break;
            case 4:
                viewTranscriptInteractive();
                break;
            case 5:
                calculateSingleGrade();
                break;
            case 6:
                runBVATests();
                break;
            case 7:
                demonstrateErrorHandling();
                break;
            case 8:
                System.out.println("Goodbye!");
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }
    
    private void addStudentInteractive() {
        System.out.print("Enter Student ID: ");
        String studentId = scanner.nextLine();
        System.out.print("Enter Student Name: ");
        String name = scanner.nextLine();
        
        system.addStudent(studentId, name);
    }
    
    private void addCourseInteractive() {
        System.out.print("Enter Course Code: ");
        String courseCode = scanner.nextLine();
        System.out.print("Enter Course Name: ");
        String courseName = scanner.nextLine();
        System.out.print("Enter Credit Hours (1-6): ");
        int creditHours = scanner.nextInt();
        scanner.nextLine(); // consume newline
        
        system.addCourse(courseCode, courseName, creditHours);
    }
    
    private void recordGradeInteractive() {
        System.out.print("Enter Student ID: ");
        String studentId = scanner.nextLine();
        System.out.print("Enter Course Code: ");
        String courseCode = scanner.nextLine();
        System.out.print("Enter Assignment Score (0-100): ");
        int assignment = scanner.nextInt();
        System.out.print("Enter Exam Score (0-100): ");
        int exam = scanner.nextInt();
        System.out.print("Enter Attendance Percentage (0.0-100.0): ");
        double attendance = scanner.nextDouble();
        scanner.nextLine(); // consume newline
        
        GradeCalculationResult result = system.recordGrade(studentId, courseCode,
                                                          assignment, exam, attendance);
        System.out.println("Result: " + result.toString());
    }
    
    private void viewTranscriptInteractive() {
        System.out.print("Enter Student ID: ");
        String studentId = scanner.nextLine();
        system.printStudentTranscript(studentId);
    }
    
    private void calculateSingleGrade() {
        System.out.println("\n=== SINGLE GRADE CALCULATION ===");
        System.out.print("Enter Assignment Score (0-100): ");
        int assignment = scanner.nextInt();
        System.out.print("Enter Exam Score (0-100): ");
        int exam = scanner.nextInt();
        System.out.print("Enter Attendance Percentage (0.0-100.0): ");
        double attendance = scanner.nextDouble();
        System.out.print("Enter Credit Hours (1-6): ");
        int creditHours = scanner.nextInt();
        scanner.nextLine(); // consume newline
        
        GradeCalculator calc = new GradeCalculator();
        String result = calc.getGradeSummary(assignment, exam, attendance, creditHours);
        System.out.println("Result: " + result);
    }
    
    private void runBVATests() {
        BVATestRunner testRunner = new BVATestRunner();
        testRunner.runAllBVATests();
    }
    
    private void demonstrateErrorHandling() {
        System.out.println("\n=== ERROR HANDLING DEMONSTRATION ===");
        GradeCalculator calc = new GradeCalculator();
        
        Object[][] errorCases = {
            {"Negative assignment", -10, 80, 85.0, 3},
            {"Assignment over 100", 110, 80, 85.0, 3},
            {"Negative exam", 80, -5, 85.0, 3},
            {"Exam over 100", 80, 105, 85.0, 3},
            {"Negative attendance", 80, 85, -10.0, 3},
            {"Attendance over 100", 80, 85, 110.0, 3},
            {"Zero credit hours", 80, 85, 90.0, 0},
            {"Too many credit hours", 80, 85, 90.0, 8}
        };
        
        for (Object[] errorCase : errorCases) {
            String description = (String) errorCase[0];
            int a = (Integer) errorCase[1];
            int b = (Integer) errorCase[2];
            double c = (Double) errorCase[3];
            int d = (Integer) errorCase[4];
            
            String result = calc.getGradeSummary(a, b, c, d);
            System.out.printf("%s: %s%n", description, result);
        }
    }
    
    /**
     * Main application loop
     */
    public void run() {
        System.out.println("Welcome to Student Grade Management System!");
        
        // Add some sample data
        initializeSampleData();
        
        int choice = 0;
        while (choice != 8) {
            displayMenu();
            try {
                choice = scanner.nextInt();
                scanner.nextLine(); // consume newline
                handleMenuChoice(choice);
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine(); // clear invalid input
            }
        }
        
        scanner.close();
    }
    
    /**
     * Initialize with sample data for demonstration
     */
    private void initializeSampleData() {
        // Add sample courses
        system.addCourse("MATH101", "Calculus I", 4);
        system.addCourse("CS201", "Data Structures", 3);
        system.addCourse("ENG100", "English Composition", 3);
        
        // Add sample students
        system.addStudent("S001", "Alice Johnson");
        system.addStudent("S002", "Bob Smith");
        system.addStudent("S003", "Carol Davis");
        
        // Add sample grades
        system.recordGrade("S001", "MATH101", 95, 88, 92.0);
        system.recordGrade("S001", "CS201", 87, 91, 85.5);
        system.recordGrade("S002", "MATH101", 78, 85, 70.0);
        system.recordGrade("S003", "CS201", 100, 100, 100.0);
        
        System.out.println("Sample data initialized successfully!");
    }
}

/**
 * Main class to run the application
 */
public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--test-bva")) {
            // Run BVA tests directly
            BVATestRunner testRunner = new BVATestRunner();
            testRunner.runAllBVATests();
        } else if (args.length > 0 && args[0].equals("--single-test")) {
            // Single calculation example
            GradeCalculator calc = new GradeCalculator();
            
            // Example from your BVA cases
            System.out.println("=== SINGLE TEST EXAMPLE ===");
            String result = calc.getGradeSummary(80, 90, 75.0, 3);
            System.out.println("Input: A=80, B=90, C=75.0, D=3");
            System.out.println("Output: " + result);
        } else {
            // Run full interactive application
            GradeManagementApp app = new GradeManagementApp();
            app.run();
        }
    }
}
