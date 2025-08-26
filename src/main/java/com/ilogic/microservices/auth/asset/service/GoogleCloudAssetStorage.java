package com.ilogic.microservices.auth.asset.service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import javax.annotation.Nonnull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.cloud.ReadChannel;
import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageException;
import com.google.cloud.storage.StorageOptions;
import com.ilogic.microservices.auth.model.asset.AssetType;
import com.ilogic.microservices.auth.util.AuthConstant;

public class GoogleCloudAssetStorage implements IAssetStorage {

	private static Logger logger = LoggerFactory.getLogger(GoogleCloudAssetStorage.class);

	private Storage storage = StorageOptions.getDefaultInstance().getService();
	private static final String BUCKET_NAME = System.getenv("BUCKET_NAME");

	@Override
	public String uploadFile(@Nonnull AssetType assetType, String fileName, byte[] fileStream) {
		try {
			String blobName = assetType + "/" + fileName;
			BlobId blobId = BlobId.of(BUCKET_NAME, assetType + "/" + fileName);
			BlobInfo blobInfo = BlobInfo.newBuilder(blobId).build();
			storage.create(blobInfo, fileStream);
			return blobName;
		} catch (StorageException ex) {
			logger.error(ex.getMessage(), ex);
			return null;
		}

	}

	@SuppressWarnings("deprecation")
	@Override
	public String uploadFile(AssetType assetType, String fileName, InputStream is) {
		try {
			String blobName = assetType + "/" + fileName;
			BlobId blobId = BlobId.of(BUCKET_NAME, assetType + "/" + fileName);
			BlobInfo blobInfo = BlobInfo.newBuilder(blobId).build();
			storage.create(blobInfo, is);
			return blobName;
		} catch (StorageException ex) {
			logger.error(ex.getMessage(), ex);
			return null;
		}
	}

	@Override
	public byte[] downloadBytes(String key) {
		try {
			BlobId blobId = BlobId.of(BUCKET_NAME, key);
			Blob blob = storage.get(blobId);
			if (blob == null) {
				logger.info("There's no blob with name:" + key);
				return null;
			}
			return blob.getContent();
		} catch (StorageException ex) {
			logger.error(ex.getMessage(), ex);
			return null;
		}
	}	
	
	@Override
	public String downloadFile(String key, String outputFilePath) {
		try {
			BlobId blobId = BlobId.of(BUCKET_NAME, key);
			Blob blob = storage.get(blobId);
			if (blob == null) {
				logger.info("There's no blob with name:" + key);
				return AuthConstant.ERR_ASSET_INVALID_KEY;
			}
			ReadChannel readChannel = blob.reader();
			File newFile = new File(outputFilePath);
			FileOutputStream fos = new FileOutputStream(newFile);
			fos.getChannel().transferFrom(readChannel, 0, Long.MAX_VALUE);
			fos.flush();
			fos.close();
			return null;
		} catch (Exception ex) {
			logger.error("Failed to download file {} to {}", key, outputFilePath, ex);
			return AuthConstant.ERR_PATH_INVALID;
		}
	}

	@Override
	public String getURLFile(String key) {
		try {
			BlobId blobId = BlobId.of(BUCKET_NAME, key);
			Blob blob = storage.get(blobId);
			if (blob == null) {
				logger.info("There's no blob with name:" + key);
				return null;
			}
			return blob.getMediaLink();
		} catch (StorageException ex) {
			logger.error(ex.getMessage(), ex);
			return null;
		}
	}	
}
