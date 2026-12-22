package com.example.gym.dao;

import com.example.gym.entity.Trainer;
import org.hibernate.SessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public class TrainerDao {
    private static final Logger log = LoggerFactory.getLogger(TrainerDao.class);
    private final SessionFactory sessionFactory;

    public TrainerDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Trainer save(Trainer trainer) {
        sessionFactory.getCurrentSession().persist(trainer);
        log.info("Saved trainer {}", trainer.getUser().getUsername());
        return trainer;
    }

    public Trainer update(Trainer trainer) {
        Trainer merged = sessionFactory.getCurrentSession().merge(trainer);
        log.info("Updated trainer {}", merged.getUser().getUsername());
        return merged;
    }

    public Optional<Trainer> findByUsername(String username) {
        return sessionFactory.getCurrentSession()
                .createSelectionQuery(
                        "select t from Trainer t join fetch t.user u join fetch t.specialization "
                                + "where u.username = :username",
                        Trainer.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }

    public boolean existsByUsername(String username) {
        Long count = sessionFactory.getCurrentSession()
                .createSelectionQuery("select count(t) from Trainer t where t.user.username = :username", Long.class)
                .setParameter("username", username)
                .getSingleResult();
        return count > 0;
    }

    public List<Trainer> findAllByUsernames(Collection<String> usernames) {
        return sessionFactory.getCurrentSession()
                .createSelectionQuery(
                        "select t from Trainer t join fetch t.user u join fetch t.specialization "
                                + "where u.username in :usernames",
                        Trainer.class)
                .setParameter("usernames", usernames)
                .getResultList();
    }

    public List<Trainer> findActiveNotAssignedToTrainee(String traineeUsername) {
        return sessionFactory.getCurrentSession()
                .createSelectionQuery(
                        "select t from Trainer t join fetch t.user u join fetch t.specialization "
                                + "where u.active = true and t.id not in ("
                                + "select tr.id from Trainee te join te.trainers tr "
                                + "where te.user.username = :username)",
                        Trainer.class)
                .setParameter("username", traineeUsername)
                .getResultList();
    }
}
