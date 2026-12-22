package com.example.gym.dao;

import com.example.gym.config.AppConfig;
import com.example.gym.entity.Trainee;
import com.example.gym.entity.Trainer;
import com.example.gym.entity.User;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(AppConfig.class)
@TestPropertySource(properties = {
        "db.url=jdbc:h2:mem:gymtest;DB_CLOSE_DELAY=-1",
        "db.username=sa",
        "db.password=sa"
})
@Transactional
class TrainerDaoTest {

    @Autowired
    private TrainerDao dao;
    @Autowired
    private TraineeDao traineeDao;
    @Autowired
    private TrainingDao trainingDao;
    @Autowired
    private SessionFactory sessionFactory;

    private Trainer newTrainer(String username, boolean active) {
        User user = new User();
        user.setFirstName("Dao");
        user.setLastName("Trainer");
        user.setUsername(username);
        user.setPassword("secret");
        user.setActive(active);

        Trainer trainer = new Trainer();
        trainer.setUser(user);
        trainer.setSpecialization(trainingDao.findTrainingType("yoga").orElseThrow());
        return trainer;
    }

    private void flushAndClear() {
        sessionFactory.getCurrentSession().flush();
        sessionFactory.getCurrentSession().clear();
    }

    private List<String> usernames(List<Trainer> trainers) {
        return trainers.stream().map(trainer -> trainer.getUser().getUsername()).toList();
    }

    @Test
    void saveStoresTrainerWithSpecialization() {
        Trainer saved = dao.save(newTrainer("dao.trainer.save", true));

        assertNotNull(saved.getId());
        assertEquals("yoga", saved.getSpecialization().getName());
    }

    @Test
    void findByUsernameLoadsUserAndSpecialization() {
        dao.save(newTrainer("dao.trainer.find", true));
        flushAndClear();

        Trainer found = dao.findByUsername("dao.trainer.find").orElseThrow();

        assertEquals("secret", found.getUser().getPassword());
        assertEquals("yoga", found.getSpecialization().getName());
    }

    @Test
    void findByUsernameReturnsEmptyForUnknownUser() {
        assertTrue(dao.findByUsername("dao.trainer.unknown").isEmpty());
    }

    @Test
    void existsByUsernameReflectsStoredTrainers() {
        dao.save(newTrainer("dao.trainer.exists", true));

        assertTrue(dao.existsByUsername("dao.trainer.exists"));
        assertFalse(dao.existsByUsername("dao.trainer.missing"));
    }

    @Test
    void updateStoresChangedFields() {
        Trainer saved = dao.save(newTrainer("dao.trainer.update", true));
        saved.getUser().setFirstName("Changed");

        dao.update(saved);
        flushAndClear();

        assertEquals("Changed", dao.findByUsername("dao.trainer.update").orElseThrow().getUser().getFirstName());
    }

    @Test
    void findAllByUsernamesReturnsOnlyRequestedTrainers() {
        dao.save(newTrainer("dao.trainer.one", true));
        dao.save(newTrainer("dao.trainer.two", true));
        dao.save(newTrainer("dao.trainer.three", true));
        flushAndClear();

        List<Trainer> found = dao.findAllByUsernames(Set.of("dao.trainer.one", "dao.trainer.two"));

        assertEquals(2, found.size());
        assertTrue(usernames(found).containsAll(List.of("dao.trainer.one", "dao.trainer.two")));
    }

    @Test
    void findActiveNotAssignedToTraineeSkipsAssignedAndInactiveTrainers() {
        Trainer assigned = dao.save(newTrainer("dao.trainer.assigned", true));
        dao.save(newTrainer("dao.trainer.free", true));
        dao.save(newTrainer("dao.trainer.inactive", false));

        User user = new User();
        user.setFirstName("Dao");
        user.setLastName("Trainee");
        user.setUsername("dao.trainee.unassigned");
        user.setPassword("secret");
        user.setActive(true);
        Trainee trainee = new Trainee();
        trainee.setUser(user);
        trainee.getTrainers().add(assigned);
        traineeDao.save(trainee);
        flushAndClear();

        List<String> result = usernames(dao.findActiveNotAssignedToTrainee("dao.trainee.unassigned"));

        assertTrue(result.contains("dao.trainer.free"));
        assertFalse(result.contains("dao.trainer.assigned"));
        assertFalse(result.contains("dao.trainer.inactive"));
    }
}
