package com.example.gym.dao;

import com.example.gym.config.AppConfig;
import com.example.gym.entity.Trainee;
import com.example.gym.entity.User;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(AppConfig.class)
@TestPropertySource(properties = {
        "db.url=jdbc:h2:mem:gymtest;DB_CLOSE_DELAY=-1",
        "db.username=sa",
        "db.password=sa"
})
@Transactional
class TraineeDaoTest {

    @Autowired
    private TraineeDao dao;
    @Autowired
    private SessionFactory sessionFactory;

    private Trainee newTrainee(String username) {
        User user = new User();
        user.setFirstName("Dao");
        user.setLastName("Trainee");
        user.setUsername(username);
        user.setPassword("secret");
        user.setActive(true);

        Trainee trainee = new Trainee();
        trainee.setUser(user);
        trainee.setDateOfBirth(LocalDate.of(1995, 5, 10));
        trainee.setAddress("Main Street 1");
        return trainee;
    }

    private void flushAndClear() {
        sessionFactory.getCurrentSession().flush();
        sessionFactory.getCurrentSession().clear();
    }

    @Test
    void saveStoresTraineeTogetherWithUser() {
        Trainee saved = dao.save(newTrainee("dao.trainee.save"));

        assertNotNull(saved.getId());
        assertNotNull(saved.getUser().getId());
    }

    @Test
    void findByUsernameReturnsSavedTrainee() {
        dao.save(newTrainee("dao.trainee.find"));
        flushAndClear();

        Trainee found = dao.findByUsername("dao.trainee.find").orElseThrow();

        assertEquals("Main Street 1", found.getAddress());
        assertEquals(LocalDate.of(1995, 5, 10), found.getDateOfBirth());
        assertEquals("secret", found.getUser().getPassword());
    }

    @Test
    void findByUsernameReturnsEmptyForUnknownUser() {
        assertTrue(dao.findByUsername("dao.trainee.unknown").isEmpty());
    }

    @Test
    void existsByUsernameReflectsStoredTrainees() {
        dao.save(newTrainee("dao.trainee.exists"));

        assertTrue(dao.existsByUsername("dao.trainee.exists"));
        assertFalse(dao.existsByUsername("dao.trainee.missing"));
    }

    @Test
    void updateStoresChangedFields() {
        Trainee saved = dao.save(newTrainee("dao.trainee.update"));
        saved.setAddress("New Street 5");
        saved.getUser().setFirstName("Changed");

        dao.update(saved);
        flushAndClear();

        Trainee found = dao.findByUsername("dao.trainee.update").orElseThrow();
        assertEquals("New Street 5", found.getAddress());
        assertEquals("Changed", found.getUser().getFirstName());
    }

    @Test
    void deleteRemovesTraineeAndUser() {
        Trainee saved = dao.save(newTrainee("dao.trainee.delete"));

        dao.delete(saved);
        flushAndClear();

        assertTrue(dao.findByUsername("dao.trainee.delete").isEmpty());
        assertFalse(dao.existsByUsername("dao.trainee.delete"));
    }
}
