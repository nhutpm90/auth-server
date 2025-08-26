package com.ilogic.microservices.auth.asset.service;

import java.io.InputStream;

import com.ilogic.microservices.auth.model.asset.AssetType;

public interface IAssetStorage {
	String uploadFile(AssetType assetType, String fileName, byte[] fileStream);
	String uploadFile(AssetType assetType, String fileName, InputStream is);
	byte[] downloadBytes(String key);
	String downloadFile(String key, String outputFilePath);
	String getURLFile(String key);
}
