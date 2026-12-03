package com.stadium.stadiumRewarding;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservedSeatRepository extends JpaRepository<ReservedSeat, Long> {
	
	List<ReservedSeat> findByStand_StandName(String standName);

}
