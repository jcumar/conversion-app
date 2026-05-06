package com.exchange.repository;

import com.exchange.entity.ConversionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConversionRecordRepository extends JpaRepository<ConversionRecord, Long> {
    List<ConversionRecord> findTop10ByOrderByTimestampDesc();
}
