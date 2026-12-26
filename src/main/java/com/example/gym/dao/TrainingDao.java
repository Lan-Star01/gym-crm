package com.example.gym.dao;

import com.example.gym.entity.Training;
import com.example.gym.entity.TrainingType;
import org.hibernate.SessionFactory;
import org.hibernate.query.SelectionQuery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class TrainingDao {
    private static final Logger log = LoggerFactory.getLogger(TrainingDao.class);
    private final SessionFactory sessionFactory;

    public TrainingDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Training save(Training training) {
        sessionFactory.getCurrentSession().persist(training);
        log.info("Saved training {}", training.getName());
        return training;
    }

    public Optional<TrainingType> findTrainingType(String name) {
        return sessionFactory.getCurrentSession()
                .createSelectionQuery("from TrainingType t where t.name = :name", TrainingType.class)
                .setParameter("name", name)
                .uniqueResultOptional();
    }

    public List<Training> findByTrainee(String traineeUsername, LocalDate fromDate, LocalDate toDate,
                                        String trainerName, String trainingTypeName) {
        StringBuilder hql = new StringBuilder(
                "select tr from Training tr "
                        + "join fetch tr.trainee te join fetch te.user teUser "
                        + "join fetch tr.trainer tn join fetch tn.user tnUser "
                        + "join fetch tr.trainingType tt "
                        + "where teUser.username = :username");
        if (fromDate != null) {
            hql.append(" and tr.date >= :fromDate");
        }
        if (toDate != null) {
            hql.append(" and tr.date <= :toDate");
        }
        if (trainerName != null) {
            hql.append(" and (lower(tnUser.firstName) = lower(:trainerName)"
                    + " or lower(tnUser.lastName) = lower(:trainerName))");
        }
        if (trainingTypeName != null) {
            hql.append(" and lower(tt.name) = lower(:typeName)");
        }
        hql.append(" order by tr.date");

        SelectionQuery<Training> query = sessionFactory.getCurrentSession()
                .createSelectionQuery(hql.toString(), Training.class)
                .setParameter("username", traineeUsername);
        if (fromDate != null) {
            query.setParameter("fromDate", fromDate);
        }
        if (toDate != null) {
            query.setParameter("toDate", toDate);
        }
        if (trainerName != null) {
            query.setParameter("trainerName", trainerName);
        }
        if (trainingTypeName != null) {
            query.setParameter("typeName", trainingTypeName);
        }
        return query.getResultList();
    }

    public List<Training> findByTrainer(String trainerUsername, LocalDate fromDate, LocalDate toDate,
                                        String traineeName) {
        StringBuilder hql = new StringBuilder(
                "select tr from Training tr "
                        + "join fetch tr.trainer tn join fetch tn.user tnUser "
                        + "join fetch tr.trainee te join fetch te.user teUser "
                        + "join fetch tr.trainingType tt "
                        + "where tnUser.username = :username");
        if (fromDate != null) {
            hql.append(" and tr.date >= :fromDate");
        }
        if (toDate != null) {
            hql.append(" and tr.date <= :toDate");
        }
        if (traineeName != null) {
            hql.append(" and (lower(teUser.firstName) = lower(:traineeName)"
                    + " or lower(teUser.lastName) = lower(:traineeName))");
        }
        hql.append(" order by tr.date");

        SelectionQuery<Training> query = sessionFactory.getCurrentSession()
                .createSelectionQuery(hql.toString(), Training.class)
                .setParameter("username", trainerUsername);
        if (fromDate != null) {
            query.setParameter("fromDate", fromDate);
        }
        if (toDate != null) {
            query.setParameter("toDate", toDate);
        }
        if (traineeName != null) {
            query.setParameter("traineeName", traineeName);
        }
        return query.getResultList();
    }

    public List<TrainingType> findAllTrainingTypes() {
        return sessionFactory.getCurrentSession()
                .createSelectionQuery("from TrainingType t order by t.id", TrainingType.class)
                .getResultList();
    }
}
