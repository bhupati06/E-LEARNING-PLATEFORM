package org.example;

import org.example.dao.CourseDao;
import org.example.dao.EnrollmentDao;
import org.example.dao.UserDao;
import org.example.entity.Course;
import org.example.entity.Lesson;
import org.example.entity.User;
import org.example.util.HibernateUtil;

import java.util.List;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        UserDao userDAO = new UserDao();
        CourseDao courseDAO = new CourseDao();
        EnrollmentDao enrollmentDAO = new EnrollmentDao();
        Scanner sc = new Scanner(System.in);
        System.out.println("--**-- WELCOME TO E-LEARNING PLATFORM --**--");
        // --- LOGIN ---
        User loggedInUser = null;
        while (loggedInUser == null) {
            System.out.println("\n--- Login ---");
            System.out.print("Email: ");
            String email = sc.nextLine();
            System.out.print("Password: ");
            String pwd = sc.nextLine();

            loggedInUser = userDAO.login(email, pwd);
            if (loggedInUser == null) {
                System.out.println(" Invalid email or password, try again!");
            } else {
                System.out.println(" Welcome " + loggedInUser.getName() +
                        " (" + loggedInUser.getRole() + ")");
            }
        }

        // --- ROLE BASED MENU ---
        int ch = -1;
        while (ch != 0) {
            if (loggedInUser.getRole() == User.Role.ADMIN) {
                System.out.println("\n--- Admin Menu ---");
                System.out.println("1. Add Student");
                System.out.println("2. Add Course");
                System.out.println("3. Add Lesson to a Course");
                System.out.println("4. List all Students");
                System.out.println("5. List all Courses");
                System.out.println("0. Logout");
            } else if (loggedInUser.getRole() == User.Role.STUDENT) {
                System.out.println("\n--- Student Menu ---");
                System.out.println("1. Enroll in a Course");
                System.out.println("2. View My Courses");
                System.out.println("3. View Lessons of a Course");
                System.out.println("0. Logout");
            }

            System.out.print("Choice: ");
            ch = Integer.parseInt(sc.nextLine());

            if (loggedInUser.getRole() == User.Role.ADMIN) {
                switch (ch) {
                    case 1: // Add Student
                        System.out.print("Name: "); String name = sc.nextLine();
                        System.out.print("Email: "); String email = sc.nextLine();
                        System.out.print("Password: "); String pass = sc.nextLine();
                        User stu = new User(name, email, pass, User.Role.STUDENT);
                        userDAO.save(stu);
                        System.out.println(" Student Saved: " + stu);
                        break;
                    case 2: // Add Course
                        System.out.print("Title: "); String title = sc.nextLine();
                        System.out.print("Description: "); String desc = sc.nextLine();
                        System.out.print("Price: "); double price = Double.parseDouble(sc.nextLine());
                        Course c = new Course(title, desc, price);
                        courseDAO.save(c);
                        System.out.println(" Course Saved: " + c);
                        break;
                    case 3: // Add Lesson
                        System.out.print("Course ID: ");
                        int courseId = Integer.parseInt(sc.nextLine());
                        Course course = courseDAO.getById(courseId);
                        if (course == null) {
                            System.out.println(" Course not found!");
                            break;
                        }
                        System.out.print("Lesson Title: ");
                        String lTitle = sc.nextLine();
                        System.out.print("Lesson Content: ");
                        String lContent = sc.nextLine();
                        Lesson lesson = new Lesson(lTitle, lContent);
                        course.addLesson(lesson);
                        courseDAO.update(course);
                        System.out.println(" Lesson added to course!");
                        break;
                    case 4: // List Students
                        List<User> users = userDAO.getAll();
                        users.stream()
                                .filter(u -> u.getRole() == User.Role.STUDENT)
                                .forEach(System.out::println);
                        break;
                    case 5: // List Courses
                        List<Course> courses = courseDAO.getAll();
                        courses.forEach(System.out::println);
                        break;
                    case 0:
                        System.out.println(" Logged out");
                        HibernateUtil.shutdown();
                        break;
                    default:
                        System.out.println(" Invalid choice");
                }
            } else { // STUDENT
                switch (ch) {
                    case 1: // Enroll
                        System.out.print("Course ID: ");
                        int cid = Integer.parseInt(sc.nextLine());
                        Course co = courseDAO.getById(cid);
                        if (co == null) {
                            System.out.println("Course not found!");
                            break;
                        }
                        enrollmentDAO.enrollStudent(loggedInUser, co);
                        System.out.println(" Enrolled in course: " + co.getTitle());
                        break;
                    case 2: // View my courses
                        List<Course> myCourses = enrollmentDAO.getCoursesOfStudent(loggedInUser.getId());
                        if (myCourses.isEmpty()) System.out.println("⚠ No courses found!");
                        else myCourses.forEach(System.out::println);
                        break;
                    case 3: // View lessons of course
                        System.out.print("Course ID: ");
                        int cid2 = Integer.parseInt(sc.nextLine());
                        Course course2 = courseDAO.getById(cid2);
                        if (course2 == null) {
                            System.out.println(" Course not found!");
                            break;
                        }
                        if (course2.getLessons().isEmpty()) {
                            System.out.println(" No lessons found!");
                        } else {
                            course2.getLessons().forEach(System.out::println);
                        }
                        break;
                    case 0:
                        System.out.println(" Logged out");
                        HibernateUtil.shutdown();
                        break;
                    default:
                        System.out.println(" Invalid choice");
                }
            }
        }
        sc.close();
    }
}
