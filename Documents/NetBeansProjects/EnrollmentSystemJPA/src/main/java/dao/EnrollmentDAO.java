package dao;

import jakarta.persistence.EntityManager;
import java.util.List;
import models.Enrollment;
import config.JPAUtil;

public class EnrollmentDAO {

    // 1. جلب وعرض كل السجلات
    public List<Enrollment> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT e FROM Enrollment e", Enrollment.class).getResultList();
        } finally {
            em.close();
        }
    }

    // 2. إضافة سجل جديد مع منع التكرار
    public boolean insertOne(Enrollment e) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            // فحص منع تكرار نفس الطالب في نفس المساق
            List<Enrollment> exists = em.createQuery(
                    "SELECT e FROM Enrollment e WHERE e.studentId = :sid AND e.courseId = :cid", Enrollment.class)
                    .setParameter("sid", e.getStudentId())
                    .setParameter("cid", e.getCourseId())
                    .getResultList();

            if (!exists.isEmpty()) {
                return false; // السجل موجود مسبقاً، ارفض الإضافة
            }

            em.getTransaction().begin();
            em.persist(e);
            em.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            return false;
        } finally {
            em.close();
        }
    }

    // 3. تعديل تاريخ التسجيل
    public boolean updateOne(Enrollment e) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(e);
            em.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            return false;
        } finally {
            em.close();
        }
    }

    // 4. حذف السجل
    public boolean deleteOne(Enrollment e) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Enrollment toDelete = em.find(Enrollment.class, e.getEnrollmentId());
            if (toDelete != null) {
                em.remove(toDelete);
            }
            em.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            return false;
        } finally {
            em.close();
        }
    }
}
