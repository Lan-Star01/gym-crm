package com.example.gym.dao;

import com.example.gym.entity.Trainee;
import org.hibernate.SessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class TraineeDao {
    private static final Logger log = LoggerFactory.getLogger(TraineeDao.class);
    private final SessionFactory sessionFactory;

    public TraineeDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Trainee save(Trainee trainee) {
        sessionFactory.getCurrentSession().persist(trainee);
        log.info("Saved trainee {}", trainee.getUser().getUsername());
        return trainee;
    }

    public Trainee update(Trainee trainee) {
        Trainee merged = sessionFactory.getCurrentSession().merge(trainee);
        log.info("Updated trainee {}", merged.getUser().getUsername());
        return merged;
    }

    public void delete(Trainee trainee) {
        sessionFactory.getCurrentSession().remove(trainee);
        log.info("Deleted trainee {}", trainee.getUser().getUsername());
    }

    public Optional<Trainee> findByUsername(String username) {
        return sessionFactory.getCurrentSession()
                .createSelectionQuery(
                        "select t from Trainee t join fetch t.user u where u.username = :username",
                        Trainee.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }

    public boolean existsByUsername(String username) {
        Long count = sessionFactory.getCurrentSession()
                .createSelectionQuery("select count(t) from Trainee t where t.user.username = :username", Long.class)
                .setParameter("username", username)
                .getSingleResult();
        return count > 0;
    }
}
