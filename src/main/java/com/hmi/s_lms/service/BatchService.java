package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import com.hmi.s_lms.entity.Batch;

public interface BatchService {
	
	Batch createBatch(Batch batch, String orgSlug);

    List<Batch> getAllBatches(String orgSlug);

    Optional<Batch> getBatchById(Long id);

    Batch updateBatch(Batch batch, Long id);

    void deleteBatch(Long id);

	Optional<Batch> getBatchByJoinCode(String joincode);


}
