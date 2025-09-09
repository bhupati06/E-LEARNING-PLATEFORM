package org.example.dao;

import org.example.entity.Course;
import org.example.entity.Enrollment;
import org.example.entity.User;
import org.example.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.Date;
import java.util.List;

public class EnrollmentDao {


    public boolean enrollStudent(User student, Course course) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            // re-load managed entities inside the same session (avoid detached references)
            User managedStudent = session.get(User.class, student.getId());
            Course managedCourse = session.get(Course.class, course.getId());

            if (managedStudent == null) throw new RuntimeException("Student not found: " + student.getId());
            if (managedCourse == null) throw new RuntimeException("Course not found: " + course.getId());

            // check if already enrolled
            Long cnt = session.createQuery(
                            "select count(e) from Enrollment e where e.student.id = :sid and e.course.id = :cid", Long.class)
                    .setParameter("sid", managedStudent.getId())
                    .setParameter("cid", managedCourse.getId())
                    .uniqueResult();

            if (cnt != null && cnt > 0) {
                tx.commit();
                return false;
            }

            Enrollment enrollment = new Enrollment();
            enrollment.setStudent(managedStudent);
            enrollment.setCourse(managedCourse);
            enrollment.setEnrollmentDate(new Date());


            session.save(enrollment);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }


    public boolean enrollByIds(int studentId, int courseId) {
        User u = new User(); u.setId(studentId);
        Course c = new Course(); c.setId(courseId);
        return enrollStudent(u, c);
    }

    public List<Course> getCoursesOfStudent(int studentId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select e.course from Enrollment e where e.student.id = :sid", Course.class)
                    .setParameter("sid", studentId)
                    .list();
        }
    }

    public List<User> getStudentsOfCourse(int courseId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select e.student from Enrollment e where e.course.id = :cid", User.class)
                    .setParameter("cid", courseId)
                    .list();
        }
    }

    public List<Enrollment> getAllEnrollments() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Enrollment", Enrollment.class).list();
        }
    }

    // handy: update progress by student+course
    public void updateProgress(int studentId, int courseId, double newProgress) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Enrollment e = session.createQuery(
                            "from Enrollment en where en.student.id = :s and en.course.id = :c", Enrollment.class)
                    .setParameter("s", studentId)
                    .setParameter("c", courseId)
                    .uniqueResult();
            if (e == null) throw new RuntimeException("Enrollment not found");
            session.update(e);
            tx.commit();
        } catch (Exception ex) {
            if (tx != null) tx.rollback();
            throw ex;
        }
    }
}
