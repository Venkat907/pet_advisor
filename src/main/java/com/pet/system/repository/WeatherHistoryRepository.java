package com.pet.system.repository;

import com.pet.system.model.WeatherHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WeatherHistoryRepository extends JpaRepository<WeatherHistory, Long> {
    List<WeatherHistory> findTop10ByOrderByTimestampDesc();
}
