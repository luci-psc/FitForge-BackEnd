package com.fitforge.persistence.impl;

import com.fitforge.exceptions.NotFoundException;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
@RequiredArgsConstructor
class EntityLookup {

    private final EntityManager entityManager;

    <T> T require(Class<T> type, Long id, String name) {
        T found = id == null ? null : entityManager.find(type, id);
        if (found == null) {
            throw new NotFoundException(name, id);
        }
        return found;
    }

    <T> T existingOrNew(Class<T> type, Long id, String name, Supplier<T> factory) {
        return id == null ? factory.get() : require(type, id, name);
    }
}
