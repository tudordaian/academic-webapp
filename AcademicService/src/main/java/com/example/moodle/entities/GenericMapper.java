package com.example.moodle.entities;

import java.util.function.Function;

public class GenericMapper<D, E> {
    public D mapEntityToDto(E entity, Function<E, D> dtoConstructor) {
        return dtoConstructor.apply(entity);
    }
}
