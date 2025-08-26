package com.ilogic.microservices.auth.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.order.Parcel;
import com.ilogic.microservices.auth.model.wrapper.ParcelWrapper;
import com.ilogic.microservices.auth.repo.ParcelRepo;

@Service
public class ParcelService {
	@Autowired
	private ParcelRepo parcelRepo;
	
	public Parcel setRealSizeAndWeight(ParcelWrapper pw) {
		Parcel ret = parcelRepo.findOne(pw.getId());
		ret.setdRealSize(pw.getdRealSize());
		ret.setrRealSize(pw.getrRealSize());
		ret.setcRealSize(pw.getcRealSize());
		ret.setRealWeight(pw.getRealWeight());
		return parcelRepo.save(ret);
	}
}
