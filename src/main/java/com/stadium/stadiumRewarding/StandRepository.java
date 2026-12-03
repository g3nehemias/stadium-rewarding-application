package com.stadium.stadiumRewarding;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StandRepository extends JpaRepository<Stand, Long> {

    Optional<Stand> findByStandName(String standName);
}