package com.ilogic.microservices.auth.repo;

import org.springframework.data.repository.Repository;
import com.ilogic.microservices.auth.model.order.MileInfo;

public interface MileInfoRepo extends Repository<MileInfo, Long> {
	MileInfo findOne(Long id);
	MileInfo save(MileInfo mileInfo);
}
