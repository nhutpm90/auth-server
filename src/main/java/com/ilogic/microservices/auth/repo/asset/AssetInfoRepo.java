package com.ilogic.microservices.auth.repo.asset;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.asset.AssetInfo;

public interface AssetInfoRepo extends Repository<AssetInfo, Long> {
	AssetInfo findOne(Long id);
	AssetInfo save(AssetInfo assetInfo);
    
    @Query("SELECT t FROM AssetInfo t WHERE t.assetKey = :assetKey")
    AssetInfo findByKey(@Param("assetKey") String assetKey);
    
    @Query("SELECT t FROM AssetInfo t")
    List<AssetInfo> findAll(Pageable pageRequest);
}
