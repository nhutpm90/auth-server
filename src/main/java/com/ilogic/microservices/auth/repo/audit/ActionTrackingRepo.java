package com.ilogic.microservices.auth.repo.audit;

import org.springframework.data.repository.Repository;
import com.ilogic.microservices.auth.model.audit.ActionTracking;

public interface ActionTrackingRepo extends Repository<ActionTracking, Long> {
	ActionTracking findOne(Long id);
	ActionTracking save(ActionTracking actionTracking);
}
