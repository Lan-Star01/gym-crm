package com.example.gym.dao;

import com.example.gym.entity.Trainee;
import com.example.gym.entity.Trainer;
import com.example.gym.entity.Training;
import com.example.gym.entity.User;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
        "db.url=jdbc:h2:mem:gymtest;DB_CLOSE_DELAY=-1",
        "db.username=sa",
        "db.password=sa"
})
@Transactional
class TrainingDaoTest {

    @Autowired
    private TrainingDao dao;
    @Autowired
    private TraineeDao traineeDao;
    @Autowired
    private TrainerDao trainerDao;
    @Autowired
    private SessionFactory sessionFactory;

    private Trainee trainee;
    private Trainer trainer;

    @BeforeEach
    void setUp() {
        trainee = traineeDao.save(newTrainee("dao.training.trainee", "Student"));
        trainer = trainerDao.save(newTrainer("dao.training.trainer", "Coachy"));
    }

    private Trainee newTrainee(String username, String lastName) {
        User user = new User();
        user.setFirstName("Dao");
        user.setLastName(lastName);
        user.setUsername(username);
        user.setPassword("secret");
        user.setActive(true);
        Trainee created = new Trainee();
        created.setUser(user);
        return created;
    }

    private Trainer newTrainer(String username, String lastName) {
        User user = new User();
        user.setFirstName("Dao");
        user.setLastName(lastName);
        user.setUsername(username);
        user.setPassword("secret");
        user.setActive(true);
        Trainer created = new Trainer();
        created.setUser(user);
        created.setSpecialization(dao.findTrainingType("yoga").orElseThrow());
        return created;
    }

    private Training saveTraining(Trainee forTrainee, Trainer withTrainer, String name,
                                  LocalDate date, String typeName) {
        Training training = new Training();
        training.setTrainee(forTrainee);
        training.setTrainer(withTrainer);
        training.setName(name);
        training.setDate(date);
        training.setTrainingType(dao.findTrainingType(typeName).orElseThrow());
        training.setDuration(60);
        return dao.save(training);
    }

    private void flushAndClear() {
        sessionFactory.getCurrentSession().flush();
        sessionFactory.getCurrentSession().clear();
    }

    @Test
    void saveStoresTraining() {
        Training saved = saveTraining(trainee, trainer, "Morning Yoga", LocalDate.of(2026, 12, 1), "yoga");

        assertNotNull(saved.getId());
    }

    @Test
    void findTrainingTypeReturnsKnownTypes() {
        assertEquals("yoga", dao.findTrainingType("yoga").orElseThrow().getName());
        assertEquals("Zumba", dao.findTrainingType("Zumba").orElseThrow().getName());
    }

    @Test
    void findTrainingTypeReturnsEmptyForUnknownType() {
        assertTrue(dao.findTrainingType("boxing").isEmpty());
    }

    @Test
    void findByTraineeWithoutCriteriaReturnsOnlyTheirTrainingsOrderedByDate() {
        Trainee other = traineeDao.save(newTrainee("dao.training.other", "Other"));
        saveTraining(trainee, trainer, "Later", LocalDate.of(2026, 12, 10), "yoga");
        saveTraining(trainee, trainer, "Earlier", LocalDate.of(2026, 12, 1), "yoga");
        saveTraining(other, trainer, "Foreign", LocalDate.of(2026, 12, 5), "yoga");
        flushAndClear();

        List<Training> result = dao.findByTrainee("dao.training.trainee", null, null, null, null);

        assertEquals(2, result.size());
        assertEquals("Earlier", result.get(0).getName());
        assertEquals("Later", result.get(1).getName());
    }

    @Test
    void findByTraineeFiltersByPeriod() {
        saveTraining(trainee, trainer, "Early", LocalDate.of(2026, 12, 1), "yoga");
        saveTraining(trainee, trainer, "Late", LocalDate.of(2026, 12, 20), "yoga");
        flushAndClear();

        LocalDate middle = LocalDate.of(2026, 12, 10);

        assertEquals(1, dao.findByTrainee("dao.training.trainee", middle, null, null, null).size());
        assertEquals(1, dao.findByTrainee("dao.training.trainee", null, middle, null, null).size());
        assertEquals(2, dao.findByTrainee("dao.training.trainee",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 20), null, null).size());
    }

    @Test
    void findByTraineeFiltersByTrainerNameIgnoringCase() {
        saveTraining(trainee, trainer, "Yoga", LocalDate.of(2026, 12, 1), "yoga");
        flushAndClear();

        assertEquals(1, dao.findByTrainee("dao.training.trainee", null, null, "coachy", null).size());
        assertEquals(0, dao.findByTrainee("dao.training.trainee", null, null, "Nobody", null).size());
    }

    @Test
    void findByTraineeFiltersByTrainingType() {
        saveTraining(trainee, trainer, "Yoga", LocalDate.of(2026, 12, 1), "yoga");
        saveTraining(trainee, trainer, "Fitness", LocalDate.of(2026, 12, 2), "fitness");
        flushAndClear();

        List<Training> result = dao.findByTrainee("dao.training.trainee", null, null, null, "fitness");

        assertEquals(1, result.size());
        assertEquals("Fitness", result.get(0).getName());
    }

    @Test
    void findByTrainerWithoutCriteriaReturnsOnlyTheirTrainings() {
        Trainer other = trainerDao.save(newTrainer("dao.training.otherTrainer", "Other"));
        saveTraining(trainee, trainer, "Mine", LocalDate.of(2026, 12, 1), "yoga");
        saveTraining(trainee, other, "Foreign", LocalDate.of(2026, 12, 2), "yoga");
        flushAndClear();

        List<Training> result = dao.findByTrainer("dao.training.trainer", null, null, null);

        assertEquals(1, result.size());
        assertEquals("Mine", result.get(0).getName());
    }

    @Test
    void findByTrainerFiltersByPeriod() {
        saveTraining(trainee, trainer, "Early", LocalDate.of(2026, 12, 1), "yoga");
        saveTraining(trainee, trainer, "Late", LocalDate.of(2026, 12, 20), "yoga");
        flushAndClear();

        LocalDate middle = LocalDate.of(2026, 12, 10);

        assertEquals(1, dao.findByTrainer("dao.training.trainer", middle, null, null).size());
        assertEquals(1, dao.findByTrainer("dao.training.trainer", null, middle, null).size());
    }

    @Test
    void findByTrainerFiltersByTraineeNameIgnoringCase() {
        saveTraining(trainee, trainer, "Yoga", LocalDate.of(2026, 12, 1), "yoga");
        flushAndClear();

        assertEquals(1, dao.findByTrainer("dao.training.trainer", null, null, "STUDENT").size());
        assertEquals(0, dao.findByTrainer("dao.training.trainer", null, null, "Nobody").size());
    }

    @Test
    void findAllTrainingTypesReturnsTheFiveConstantTypes() {
        assertEquals(5, dao.findAllTrainingTypes().size());
    }
}
