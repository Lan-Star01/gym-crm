package com.example.gym.dao;

import com.example.gym.model.Training;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class TrainingDaoTest {
    private TrainingDao dao;

    @BeforeEach
    void setUp() {
        dao = new TrainingDao(new HashMap<>());
    }

    @Test
    void createAssignsIdOneWhenStorageIsEmpty() {
        assertEquals(1L, dao.create(new Training()).getId());
    }

    @Test
    void createAssignsNextId() {
        dao.create(new Training());
        assertEquals(2L, dao.create(new Training()).getId());
    }

    @Test
    void findByIdReturnsSavedTraining() {
        Training saved = dao.create(new Training());
        assertTrue(dao.findById(saved.getId()).isPresent());
    }

    @Test
    void findByIdReturnsEmptyWhenMissing() {
        assertTrue(dao.findById(99L).isEmpty());
    }

    @Test
    void findAllReturnsAllTrainings() {
        dao.create(new Training());
        dao.create(new Training());
        assertEquals(2, dao.findAll().size());
    }
}
