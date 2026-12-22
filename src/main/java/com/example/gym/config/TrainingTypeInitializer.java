package com.example.gym.config;

import com.example.gym.entity.TrainingType;
import org.hibernate.SessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TrainingTypeInitializer implements InitializingBean {
    private static final Logger log = LoggerFactory.getLogger(TrainingTypeInitializer.class);
    private static final List<String> TYPES = List.of("fitness", "yoga", "Zumba", "stretching", "resistance");

    private final SessionFactory sessionFactory;

    public TrainingTypeInitializer(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public void afterPropertiesSet() {
        sessionFactory.inTransaction(session -> {
            for (String name : TYPES) {
                boolean exists = !session
                        .createSelectionQuery("from TrainingType t where t.name = :name", TrainingType.class)
                        .setParameter("name", name)
                        .getResultList()
                        .isEmpty();
                if (!exists) {
                    TrainingType type = new TrainingType();
                    type.setName(name);
                    session.persist(type);
                    log.info("Added training type {}", name);
                }
            }
        });
    }
}
