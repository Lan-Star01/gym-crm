package com.example.gym.dao;

import com.example.gym.model.Trainee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class TraineeDaoTest {
    private TraineeDao dao;

    @BeforeEach
    void setUp() {
        dao = new TraineeDao(new HashMap<>());
    }

    @Test
    void createAssignsIdOneWhenStorageIsEmpty() {
        Trainee saved = dao.create(new Trainee());
        assertEquals(1L, saved.getUserId());
    }

    @Test
    void createAssignsNextId() {
        dao.create(new Trainee());
        Trainee second = dao.create(new Trainee());
        assertEquals(2L, second.getUserId());
    }

    @Test
    void findByIdReturnsSavedTrainee() {
        Trainee saved = dao.create(new Trainee());
        assertTrue(dao.findById(saved.getUserId()).isPresent());
    }

    @Test
    void findByIdReturnsEmptyWhenMissing() {
        assertTrue(dao.findById(99L).isEmpty());
    }

    @Test
    void updateThrowsWhenTraineeDoesNotExist() {
        Trainee trainee = new Trainee();
        trainee.setUserId(99L);
        assertThrows(NoSuchElementException.class, () -> dao.update(trainee));
    }

    @Test
    void deleteRemovesTrainee() {
        Trainee saved = dao.create(new Trainee());
        dao.delete(saved.getUserId());
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    void deleteDoesNothingWhenTraineeIsMissing() {
        dao.delete(99L);
        assertTrue(dao.findAll().isEmpty());
    }
}
