package com.ilogic.microservices.auth.model.asset;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class AssetInfo {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@JsonIgnore
	private Long id;
	
	@Column(unique = true)
	private String assetKey;
	
	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private AssetType assetType;
	
	private Long linkedId;
	public AssetInfo(){		
	}
	
	public AssetInfo(AssetType assetType, Long linkedId){
		this.setAssetType(assetType);
		this.setLinkedId(linkedId);
	}

	public String getAssetKey() {
		return assetKey;
	}

	public void setAssetKey(String assetKey) {
		this.assetKey = assetKey;
	}

	public AssetType getAssetType() {
		return assetType;
	}

	public void setAssetType(AssetType assetType) {
		this.assetType = assetType;
	}

	public Long getFileName() {
		return linkedId;
	}

	public void setLinkedId(Long linkedId) {
		this.linkedId = linkedId;
	}
	
}
