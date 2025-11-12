package com.quizapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.quizapp.model.Result;

public interface ResultRepository extends JpaRepository<Result, Long> { }
