package com.example.gym.dao;

import com.example.gym.model.Trainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class TrainerDaoTest {
    private TrainerDao dao;

    @BeforeEach
    void setUp() {
        dao = new TrainerDao(new HashMap<>());
    }

    @Test
    void createAssignsIdOneWhenStorageIsEmpty() {
        assertEquals(1L, dao.create(new Trainer()).getUserId());
    }

    @Test
    void createAssignsNextId() {
        dao.create(new Trainer());
        assertEquals(2L, dao.create(new Trainer()).getUserId());
    }

    @Test
    void findByIdReturnsSavedTrainer() {
        Trainer saved = dao.create(new Trainer());
        assertTrue(dao.findById(saved.getUserId()).isPresent());
    }

    @Test
    void findByIdReturnsEmptyWhenMissing() {
        assertTrue(dao.findById(99L).isEmpty());
    }

    @Test
    void findAllReturnsAllTrainers() {
        dao.create(new Trainer());
        dao.create(new Trainer());
        assertEquals(2, dao.findAll().size());
    }

    @Test
    void updateReplacesExistingTrainer() {
        Trainer saved = dao.create(new Trainer());
        saved.setFirstName("Mike");
        dao.update(saved);
        assertEquals("Mike", dao.findById(saved.getUserId()).orElseThrow().getFirstName());
    }

    @Test
    void updateThrowsWhenTrainerDoesNotExist() {
        Trainer trainer = new Trainer();
        trainer.setUserId(99L);
        assertThrows(NoSuchElementException.class, () -> dao.update(trainer));
    }
}
