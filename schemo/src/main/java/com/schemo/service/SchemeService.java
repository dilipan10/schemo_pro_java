package com.schemo.service;

import com.schemo.dto.SchemeRequest;
import com.schemo.entity.Scheme;

import java.util.List;

/** Scheme CRUD business logic (Module 5). */
public interface SchemeService {

    List<Scheme> findAll();

    List<Scheme> findByCategory(String category);

    Scheme findById(Long id);

    Scheme findByCode(String code);

    Scheme create(SchemeRequest request);

    Scheme update(Long id, SchemeRequest request);

    void delete(Long id);
}
