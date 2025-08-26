package com.ilogic.microservices.auth.repo;

import org.springframework.data.repository.Repository;

import com.ilogic.microservices.auth.model.order.Parcel;

public interface ParcelRepo extends Repository<Parcel, Long> {
	Parcel findOne(Long id);
	Parcel save(Parcel parcel);
}
