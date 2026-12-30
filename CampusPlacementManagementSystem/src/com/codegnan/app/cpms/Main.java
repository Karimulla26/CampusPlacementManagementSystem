
package com.codegnan.app.cpms;

import java.sql.*;
import java.util.*;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String url = "jdbc:mysql://localhost:3306/campus_placement";
        String username = "root";
        String password = "Syed@261";

        try (Connection con = DriverManager.getConnection(url, username, password)) {

            System.out.println("========================================");
            System.out.println(" CAMPUS PLACEMENT MANAGEMENT SYSTEM");
            System.out.println("========================================");

            boolean running = true;

            while (running) {

                System.out.println("\n========== MAIN MENU ==========");
                System.out.println("1. Register Student");
                System.out.println("2. Admin Menu");
                System.out.println("3. Student Menu");
                System.out.println("0. Exit");
                System.out.print("Enter choice: ");

                String choice = sc.nextLine();

                switch (choice) {

                    // =====================================
                    // 1. STUDENT REGISTRATION
                    // =====================================
                    case "1": {

                        String studentName;
                        String department;

                        System.out.print("Enter student name: ");
                        studentName = sc.nextLine().trim();

                        System.out.print("Enter department: ");
                        department = sc.nextLine().trim();

                        if (studentName.isEmpty() || department.isEmpty()) {
                            System.out.println("Name and department cannot be blank.");
                            break;
                        }

                        int[] marks = new int[6];
                        int total = 0;
                        boolean valid = true;

                        System.out.println("Enter six semester percentages:");

                        for (int i = 0; i < 6; i++) {

                            System.out.print("Semester " + (i + 1) + ": ");
                            String input = sc.nextLine();

                            try {
                                marks[i] = Integer.parseInt(input);

                                if (marks[i] < 0 || marks[i] > 100) {
                                    System.out.println("Marks must be between 0 and 100.");
                                    valid = false;
                                    break;
                                }

                                total += marks[i];

                            } catch (NumberFormatException e) {
                                System.out.println("Enter a valid integer.");
                                valid = false;
                                break;
                            }
                        }

                        if (!valid) {
                            System.out.println("Registration cancelled.");
                            break;
                        }

                        double average = total / 6.0;

                        System.out.print("Enter skills separated by commas: ");
                        String skillInput = sc.nextLine();

                        HashSet<String> skills = new HashSet<>();

                        String[] skillArray = skillInput.split(",");

                        for (String skill : skillArray) {
                            skill = skill.trim().toUpperCase(Locale.ROOT);

                            if (!skill.isEmpty()) {
                                skills.add(skill);
                            }
                        }

                        String studentSql =
                                "INSERT INTO students(student_name, department) VALUES (?, ?)";

                        String marksSql =
                                "INSERT INTO student_semester_marks(student_id, semester_no, percentage) VALUES (?, ?, ?)";

                        String skillsSql =
                                "INSERT INTO student_skills(student_id, skill_name) VALUES (?, ?)";

                        int studentId = 0;

                        try {

                            con.setAutoCommit(false);

                            try (PreparedStatement ps = con.prepareStatement(
                                    studentSql, Statement.RETURN_GENERATED_KEYS)) {

                                ps.setString(1, studentName);
                                ps.setString(2, department);
                                ps.executeUpdate();

                                try (ResultSet rs = ps.getGeneratedKeys()) {

                                    if (rs.next()) {
                                        studentId = rs.getInt(1);
                                    } else {
                                        throw new SQLException("Student ID not generated.");
                                    }
                                }
                            }

                            // Insert six semester marks
                            try (PreparedStatement ps = con.prepareStatement(marksSql)) {

                                for (int i = 0; i < 6; i++) {
                                    ps.setInt(1, studentId);
                                    ps.setInt(2, i + 1);
                                    ps.setInt(3, marks[i]);
                                    ps.addBatch();
                                }

                                ps.executeBatch();
                            }

                            // Insert unique skills
                            try (PreparedStatement ps = con.prepareStatement(skillsSql)) {

                                for (String skill : skills) {
                                    ps.setInt(1, studentId);
                                    ps.setString(2, skill);
                                    ps.addBatch();
                                }

                                if (!skills.isEmpty()) {
                                    ps.executeBatch();
                                }
                            }

                            con.commit();

                            System.out.println("\nStudent registered successfully!");
                            System.out.println("Student ID: " + studentId);
                            System.out.printf("Average Percentage: %.2f%%%n", average);

                        } catch (SQLException e) {

                            con.rollback();
                            System.out.println("Registration failed: " + e.getMessage());

                        } finally {
                            con.setAutoCommit(true);
                        }

                        break;
                    }

                    // =====================================
                    // 2. ADMIN MENU
                    // =====================================
                    case "2": {

                        boolean adminRunning = true;

                        while (adminRunning) {

                            System.out.println("\n========== ADMIN MENU ==========");
                            System.out.println("Admin ID: 0 | College Admin");
                            System.out.println("1. View All Students");
                            System.out.println("2. Add a Job");
                            System.out.println("3. View All Jobs");
                            System.out.println("4. View All Applications");
                            System.out.println("5. Update Application Status");
                            System.out.println("6. View Reports");
                            System.out.println("0. Back to Main Menu");
                            System.out.print("Enter choice: ");

                            String adminChoice = sc.nextLine();

                            switch (adminChoice) {

                                // VIEW ALL STUDENTS
                                case "1": {

                                    String sql = "SELECT student_id, student_name, department "
                                            + "FROM students ORDER BY student_id";

                                    try (PreparedStatement ps = con.prepareStatement(sql);
                                         ResultSet rs = ps.executeQuery()) {

                                        boolean found = false;

                                        while (rs.next()) {

                                            found = true;

                                            int id = rs.getInt("student_id");

                                            System.out.println("\n--------------------------------");
                                            System.out.println("Student ID: " + id);
                                            System.out.println("Name: " + rs.getString("student_name"));
                                            System.out.println("Department: " + rs.getString("department"));

                                            // Display semester marks
                                            String marksSql =
                                                    "SELECT semester_no, percentage FROM student_semester_marks "
                                                    + "WHERE student_id = ? ORDER BY semester_no";

                                            try (PreparedStatement ps2 = con.prepareStatement(marksSql)) {

                                                ps2.setInt(1, id);

                                                try (ResultSet rs2 = ps2.executeQuery()) {

                                                    System.out.print("Semester Marks: ");

                                                    int total = 0;
                                                    int count = 0;

                                                    while (rs2.next()) {
                                                        System.out.print(
                                                                rs2.getInt("semester_no") + ":"
                                                                + rs2.getInt("percentage") + "%  ");

                                                        total += rs2.getInt("percentage");
                                                        count++;
                                                    }

                                                    if (count == 6) {
                                                        System.out.printf("%nAverage: %.2f%%%n",
                                                                total / 6.0);
                                                    } else {
                                                        System.out.println();
                                                    }
                                                }
                                            }

                                            // Display skills
                                            String skillsSql =
                                                    "SELECT skill_name FROM student_skills WHERE student_id = ?";

                                            try (PreparedStatement ps3 = con.prepareStatement(skillsSql)) {

                                                ps3.setInt(1, id);

                                                try (ResultSet rs3 = ps3.executeQuery()) {

                                                    System.out.print("Skills: ");

                                                    boolean skillFound = false;

                                                    while (rs3.next()) {
                                                        skillFound = true;
                                                        System.out.print(rs3.getString("skill_name") + " ");
                                                    }

                                                    if (!skillFound) {
                                                        System.out.print("No skills added");
                                                    }

                                                    System.out.println();
                                                }
                                            }
                                        }

                                        if (!found) {
                                            System.out.println("No records found.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println("Error: " + e.getMessage());
                                    }

                                    break;
                                }

                                // ADD JOB
                                case "2": {

                                    System.out.print("Enter company name: ");
                                    String company = sc.nextLine().trim();

                                    System.out.print("Enter job title: ");
                                    String title = sc.nextLine().trim();

                                    if (company.isEmpty() || title.isEmpty()) {
                                        System.out.println("Company and title cannot be blank.");
                                        break;
                                    }

                                    System.out.print("Enter minimum percentage: ");
                                    String minInput = sc.nextLine();

                                    try {

                                        double minimum = Double.parseDouble(minInput);

                                        if (minimum < 0 || minimum > 100) {
                                            System.out.println("Percentage must be between 0 and 100.");
                                            break;
                                        }

                                        String sql =
                                                "INSERT INTO jobs(company_name, job_title, min_percentage) "
                                                + "VALUES (?, ?, ?)";

                                        try (PreparedStatement ps = con.prepareStatement(
                                                sql, Statement.RETURN_GENERATED_KEYS)) {

                                            ps.setString(1, company);
                                            ps.setString(2, title);
                                            ps.setDouble(3, minimum);

                                            ps.executeUpdate();

                                            try (ResultSet rs = ps.getGeneratedKeys()) {

                                                if (rs.next()) {
                                                    System.out.println("Job added successfully!");
                                                    System.out.println("Generated Job ID: " + rs.getInt(1));
                                                }
                                            }
                                        }

                                    } catch (NumberFormatException e) {
                                        System.out.println("Enter a valid percentage.");
                                    } catch (SQLException e) {
                                        System.out.println("Error: " + e.getMessage());
                                    }

                                    break;
                                }

                                // VIEW ALL JOBS
                                case "3": {

                                    String sql = "SELECT * FROM jobs ORDER BY job_id";

                                    try (PreparedStatement ps = con.prepareStatement(sql);
                                         ResultSet rs = ps.executeQuery()) {

                                        boolean found = false;

                                        while (rs.next()) {

                                            found = true;

                                            System.out.println("\nJob ID: " + rs.getInt("job_id"));
                                            System.out.println("Company: " + rs.getString("company_name"));
                                            System.out.println("Title: " + rs.getString("job_title"));
                                            System.out.printf("Minimum Percentage: %.2f%%%n",
                                                    rs.getDouble("min_percentage"));
                                        }

                                        if (!found) {
                                            System.out.println("No jobs found.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println("Error: " + e.getMessage());
                                    }

                                    break;
                                }

                                // VIEW ALL APPLICATIONS
                                case "4": {

                                    String sql =
                                            "SELECT a.application_id, a.student_id, s.student_name, "
                                            + "a.job_id, j.company_name, j.job_title, a.application_status "
                                            + "FROM job_applications a "
                                            + "JOIN students s ON a.student_id = s.student_id "
                                            + "JOIN jobs j ON a.job_id = j.job_id "
                                            + "ORDER BY a.application_id";

                                    try (PreparedStatement ps = con.prepareStatement(sql);
                                         ResultSet rs = ps.executeQuery()) {

                                        boolean found = false;

                                        while (rs.next()) {

                                            found = true;

                                            System.out.println("\nApplication ID: "
                                                    + rs.getInt("application_id"));

                                            System.out.println("Student ID: "
                                                    + rs.getInt("student_id"));

                                            System.out.println("Student Name: "
                                                    + rs.getString("student_name"));

                                            System.out.println("Job ID: "
                                                    + rs.getInt("job_id"));

                                            System.out.println("Company: "
                                                    + rs.getString("company_name"));

                                            System.out.println("Job Title: "
                                                    + rs.getString("job_title"));

                                            System.out.println("Status: "
                                                    + rs.getString("application_status"));
                                        }

                                        if (!found) {
                                            System.out.println("No applications found.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println("Error: " + e.getMessage());
                                    }

                                    break;
                                }

                                // UPDATE APPLICATION STATUS
                                case "5": {

                                    System.out.print("Enter application ID: ");
                                    String idInput = sc.nextLine();

                                    try {

                                        int applicationId = Integer.parseInt(idInput);

                                        System.out.println("1. SELECTED");
                                        System.out.println("2. REJECTED");
                                        System.out.print("Choose new status: ");

                                        String statusChoice = sc.nextLine();

                                        String status;

                                        if (statusChoice.equals("1")) {
                                            status = "SELECTED";
                                        } else if (statusChoice.equals("2")) {
                                            status = "REJECTED";
                                        } else {
                                            System.out.println("Invalid status choice.");
                                            break;
                                        }

                                        String sql =
                                                "UPDATE job_applications SET application_status = ? "
                                                + "WHERE application_id = ? AND application_status = 'PENDING'";

                                        try (PreparedStatement ps = con.prepareStatement(sql)) {

                                            ps.setString(1, status);
                                            ps.setInt(2, applicationId);

                                            int rows = ps.executeUpdate();

                                            if (rows == 1) {
                                                System.out.println("Application status updated successfully!");
                                            } else {
                                                System.out.println(
                                                        "Application not found or already decided.");
                                            }
                                        }

                                    } catch (NumberFormatException e) {
                                        System.out.println("Invalid application ID.");
                                    } catch (SQLException e) {
                                        System.out.println("Error: " + e.getMessage());
                                    }

                                    break;
                                }

                                // REPORTS
                                case "6": {

                                    String totalSql =
                                            "SELECT (SELECT COUNT(*) FROM students) AS total_students, "
                                            + "(SELECT COUNT(*) FROM jobs) AS total_jobs, "
                                            + "(SELECT COUNT(*) FROM job_applications) AS total_applications";

                                    try (PreparedStatement ps = con.prepareStatement(totalSql);
                                         ResultSet rs = ps.executeQuery()) {

                                        if (rs.next()) {

                                            System.out.println("\n========== REPORTS ==========");
                                            System.out.println("Total Students: "
                                                    + rs.getInt("total_students"));

                                            System.out.println("Total Jobs: "
                                                    + rs.getInt("total_jobs"));

                                            System.out.println("Total Applications: "
                                                    + rs.getInt("total_applications"));
                                        }

                                        int pending = 0;
                                        int selected = 0;
                                        int rejected = 0;

                                        String statusSql =
                                                "SELECT application_status, COUNT(*) AS application_count "
                                                + "FROM job_applications GROUP BY application_status";

                                        try (PreparedStatement ps2 = con.prepareStatement(statusSql);
                                             ResultSet rs2 = ps2.executeQuery()) {

                                            while (rs2.next()) {

                                                String status = rs2.getString("application_status");
                                                int count = rs2.getInt("application_count");

                                                if (status.equals("PENDING")) {
                                                    pending = count;
                                                } else if (status.equals("SELECTED")) {
                                                    selected = count;
                                                } else if (status.equals("REJECTED")) {
                                                    rejected = count;
                                                }
                                            }
                                        }

                                        System.out.println("Pending Applications: " + pending);
                                        System.out.println("Selected Applications: " + selected);
                                        System.out.println("Rejected Applications: " + rejected);

                                    } catch (SQLException e) {
                                        System.out.println("Error: " + e.getMessage());
                                    }

                                    break;
                                }

                                case "0":
                                    adminRunning = false;
                                    break;

                                default:
                                    System.out.println("Invalid admin choice.");
                            }
                        }

                        break;
                    }

                    // =====================================
                    // 3. STUDENT MENU
                    // =====================================
                    case "3": {

                        System.out.print("Enter your Student ID: ");
                        String idInput = sc.nextLine();

                        int studentId;

                        try {
                            studentId = Integer.parseInt(idInput);
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid student ID.");
                            break;
                        }

                        // Verify student exists
                        String checkSql = "SELECT student_name FROM students WHERE student_id = ?";

                        String studentName = null;

                        try (PreparedStatement ps = con.prepareStatement(checkSql)) {

                            ps.setInt(1, studentId);

                            try (ResultSet rs = ps.executeQuery()) {
                                if (rs.next()) {
                                    studentName = rs.getString("student_name");
                                }
                            }

                        } catch (SQLException e) {
                            System.out.println("Error: " + e.getMessage());
                            break;
                        }

                        if (studentName == null) {
                            System.out.println("Student not found.");
                            break;
                        }

                        System.out.println("Welcome, " + studentName + "!");

                        boolean studentRunning = true;

                        while (studentRunning) {

                            System.out.println("\n========== STUDENT MENU ==========");
                            System.out.println("1. View My Profile");
                            System.out.println("2. View Jobs");
                            System.out.println("3. Apply for a Job");
                            System.out.println("4. View My Applications");
                            System.out.println("0. Back to Main Menu");
                            System.out.print("Enter choice: ");

                            String studentChoice = sc.nextLine();

                            switch (studentChoice) {

                                // VIEW MY PROFILE
                                case "1": {

                                    String sql =
                                            "SELECT student_name, department FROM students WHERE student_id = ?";

                                    try (PreparedStatement ps = con.prepareStatement(sql)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            if (rs.next()) {

                                                System.out.println("\n========== MY PROFILE ==========");
                                                System.out.println("Student ID: " + studentId);
                                                System.out.println("Name: " + rs.getString("student_name"));
                                                System.out.println("Department: " + rs.getString("department"));
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println("Error: " + e.getMessage());
                                        break;
                                    }

                                    String marksSql =
                                            "SELECT semester_no, percentage FROM student_semester_marks "
                                            + "WHERE student_id = ? ORDER BY semester_no";

                                    try (PreparedStatement ps = con.prepareStatement(marksSql)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            int total = 0;
                                            int count = 0;

                                            System.out.println("\nSemester Marks:");

                                            while (rs.next()) {

                                                System.out.println("Semester "
                                                        + rs.getInt("semester_no") + ": "
                                                        + rs.getInt("percentage") + "%");

                                                total += rs.getInt("percentage");
                                                count++;
                                            }

                                            if (count == 6) {
                                                System.out.printf("Average: %.2f%%%n",
                                                        total / 6.0);
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println("Error: " + e.getMessage());
                                    }

                                    String skillsSql =
                                            "SELECT skill_name FROM student_skills WHERE student_id = ?";

                                    try (PreparedStatement ps = con.prepareStatement(skillsSql)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            System.out.print("Skills: ");

                                            boolean found = false;

                                            while (rs.next()) {
                                                found = true;
                                                System.out.print(rs.getString("skill_name") + " ");
                                            }

                                            if (!found) {
                                                System.out.print("No skills added.");
                                            }

                                            System.out.println();
                                        }

                                    } catch (SQLException e) {
                                        System.out.println("Error: " + e.getMessage());
                                    }

                                    break;
                                }

                                // VIEW JOBS
                                case "2": {

                                    String sql =
                                            "SELECT job_id, company_name, job_title, min_percentage "
                                            + "FROM jobs ORDER BY job_id";

                                    try (PreparedStatement ps = con.prepareStatement(sql);
                                         ResultSet rs = ps.executeQuery()) {

                                        boolean found = false;

                                        while (rs.next()) {

                                            found = true;

                                            System.out.println("\nJob ID: " + rs.getInt("job_id"));
                                            System.out.println("Company: " + rs.getString("company_name"));
                                            System.out.println("Title: " + rs.getString("job_title"));

                                            System.out.printf("Minimum Percentage: %.2f%%%n",
                                                    rs.getDouble("min_percentage"));
                                        }

                                        if (!found) {
                                            System.out.println("No jobs found.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println("Error: " + e.getMessage());
                                    }

                                    break;
                                }

                                // APPLY FOR A JOB
                                case "3": {

                                    System.out.print("Enter Job ID: ");
                                    String jobInput = sc.nextLine();

                                    try {

                                        int jobId = Integer.parseInt(jobInput);

                                        // Calculate student average
                                        String averageSql =
                                                "SELECT AVG(percentage) AS average_percentage "
                                                + "FROM student_semester_marks WHERE student_id = ?";

                                        double average;

                                        try (PreparedStatement ps = con.prepareStatement(averageSql)) {

                                            ps.setInt(1, studentId);

                                            try (ResultSet rs = ps.executeQuery()) {

                                                if (!rs.next() || rs.getObject("average_percentage") == null) {
                                                    System.out.println("Student marks not found.");
                                                    break;
                                                }

                                                average = rs.getDouble("average_percentage");
                                            }
                                        }

                                        // Check job and minimum percentage
                                        String jobSql =
                                                "SELECT min_percentage, job_title FROM jobs WHERE job_id = ?";

                                        double minimum;
                                        String jobTitle;

                                        try (PreparedStatement ps = con.prepareStatement(jobSql)) {

                                            ps.setInt(1, jobId);

                                            try (ResultSet rs = ps.executeQuery()) {

                                                if (!rs.next()) {
                                                    System.out.println("Job not found.");
                                                    break;
                                                }

                                                minimum = rs.getDouble("min_percentage");
                                                jobTitle = rs.getString("job_title");
                                            }
                                        }

                                        System.out.printf("Your Average: %.2f%%%n", average);
                                        System.out.printf("Required Average: %.2f%%%n", minimum);

                                        if (average < minimum) {
                                            System.out.println("Sorry! You are not eligible for this job.");
                                            break;
                                        }

                                        // Check duplicate application
                                        String duplicateSql =
                                                "SELECT application_id FROM job_applications "
                                                + "WHERE student_id = ? AND job_id = ?";

                                        try (PreparedStatement ps = con.prepareStatement(duplicateSql)) {

                                            ps.setInt(1, studentId);
                                            ps.setInt(2, jobId);

                                            try (ResultSet rs = ps.executeQuery()) {

                                                if (rs.next()) {
                                                    System.out.println("You have already applied for this job.");
                                                    break;
                                                }
                                            }
                                        }

                                        // Insert application
                                        String insertSql =
                                                "INSERT INTO job_applications "
                                                + "(student_id, job_id, application_status) "
                                                + "VALUES (?, ?, 'PENDING')";

                                        try (PreparedStatement ps = con.prepareStatement(
                                                insertSql, Statement.RETURN_GENERATED_KEYS)) {

                                            ps.setInt(1, studentId);
                                            ps.setInt(2, jobId);

                                            ps.executeUpdate();

                                            try (ResultSet rs = ps.getGeneratedKeys()) {

                                                if (rs.next()) {
                                                    System.out.println("Application submitted successfully!");
                                                    System.out.println("Application ID: " + rs.getInt(1));
                                                    System.out.println("Job: " + jobTitle);
                                                    System.out.println("Status: PENDING");
                                                }
                                            }
                                        }

                                    } catch (NumberFormatException e) {
                                        System.out.println("Enter a valid Job ID.");
                                    } catch (SQLException e) {
                                        System.out.println("Application failed: " + e.getMessage());
                                    }

                                    break;
                                }

                                // VIEW MY APPLICATIONS
                                case "4": {

                                    String sql =
                                            "SELECT a.application_id, j.job_title, j.company_name, "
                                            + "a.application_status "
                                            + "FROM job_applications a "
                                            + "JOIN jobs j ON a.job_id = j.job_id "
                                            + "WHERE a.student_id = ? "
                                            + "ORDER BY a.application_id";

                                    try (PreparedStatement ps = con.prepareStatement(sql)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            boolean found = false;

                                            while (rs.next()) {

                                                found = true;

                                                System.out.println("\nApplication ID: "
                                                        + rs.getInt("application_id"));

                                                System.out.println("Company: "
                                                        + rs.getString("company_name"));

                                                System.out.println("Job Title: "
                                                        + rs.getString("job_title"));

                                                System.out.println("Status: "
                                                        + rs.getString("application_status"));
                                            }

                                            if (!found) {
                                                System.out.println("No applications found.");
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println("Error: " + e.getMessage());
                                    }

                                    break;
                                }

                                case "0":
                                    studentRunning = false;
                                    break;

                                default:
                                    System.out.println("Invalid student choice.");
                            }
                        }

                        break;
                    }

                    case "0":
                        running = false;
                        System.out.println("Thank you for using Campus Placement Management System!");
                        break;

                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }

        } catch (SQLException e) {

            System.out.println("Database connection failed!");
            System.out.println("Error: " + e.getMessage());

        } finally {
            sc.close();
        }
    }
}

