package com.ilogic.microservices.auth.asset.service;

import java.awt.Color;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.asset.AssetInfo;
import com.ilogic.microservices.auth.model.asset.AssetType;
import com.ilogic.microservices.auth.repo.asset.AssetInfoRepo;
import com.ilogic.microservices.auth.util.AuthConstant;

@RefreshScope
@Service
public class AssetService {
	private static Logger logger = LoggerFactory.getLogger(AssetService.class);
	
	@Value("${asset.storage}")
	private String assetStorage;

	@Value("${asset.maxsize.mb}")
	private int assetMaxSizeMb;

	@Autowired
	private AssetInfoRepo assetInfoRepo;

	public AssetInfo createAsset(Long orderId, ByteArrayOutputStream os, AssetType assetType) {
		AssetInfo assetItem = new AssetInfo(assetType, orderId);

		// Save to file system
		final InputStream is = new ByteArrayInputStream(os.toByteArray());
		String assetKey = uploadFile(assetType, orderId.toString(), is);
		// Save to DB
		assetItem.setAssetKey(assetKey);
		assetItem = assetInfoRepo.save(assetItem);

		return assetItem;
	}

	public String uploadFile(AssetType assetType, String fileName, byte[] fileStream) {
		IAssetStorage storage = getAssetStorage();
		//fileStream = this.scaleImage(fileStream, fileName, 500, 500);
		return storage.uploadFile(assetType, fileName, fileStream);
	}

	public String uploadFile(AssetType assetType, String fileName, InputStream is) {
		IAssetStorage storage = getAssetStorage();
		return storage.uploadFile(assetType, fileName, is);
	}

	public byte[] downloadBytes(String assetKey) {
		IAssetStorage storage = getAssetStorage();		
		return storage.downloadBytes(assetKey);
	}
	
	public String getURLFile(String assetKey) {
		IAssetStorage storage = getAssetStorage();		
		return storage.getURLFile(assetKey);
	}
	
	public String downloadFile(String assetKey, String outputFilePath) {
		IAssetStorage storage = getAssetStorage();		
		return storage.downloadFile(assetKey, outputFilePath);
	}

	protected IAssetStorage getAssetStorage() {
		// Google Cloud Storage
		if (AuthConstant.GOOGLE_DRIVE_STORAGE.equalsIgnoreCase(assetStorage)) {
			return new GoogleDriveAssetStorage();
		} else if (AuthConstant.GOOGLE_CLOUD_STORAGE.equalsIgnoreCase(assetStorage)) {
			return new GoogleCloudAssetStorage();
		} else {
			return new LocalAssetStorage();
		}

	}
	
	private byte[] scaleImage(byte[] fileData, String fileName, int width, int height) {
        String formatName = "";
        if (StringUtils.isEmpty(fileName)) { // Cannot determine format
        	return fileData;
        }        
        int idx = fileName.indexOf(".");
        if ((idx < 0) || (idx >= (fileName.length() - 1))){ // Cannot determine format
        	return fileData;
        }
        formatName = fileName.substring(idx + 1);
        logger.info("Format of image '{}' is '{}'", fileName, formatName);
        
        ByteArrayInputStream in = new ByteArrayInputStream(fileData);
        try {
            BufferedImage img = ImageIO.read(in);
            if ((img.getWidth() <= width) && (img.getHeight() <= height)) { // No need to resize
            	return fileData;
            }
            
            int nWidth = width;
            if (img.getWidth() > width) {
            	nWidth = width * height / img.getHeight();               
            }
            int nHeight = height;
            if (img.getHeight() > height) {
            	nHeight = height * width / img.getWidth();
            }
            //logger.info("Current width {} - new width {}", img.getWidth(), nWidth);
            //logger.info("Current height {} - new height {}", img.getHeight(), nHeight);
            Image scaledImage = img.getScaledInstance(nWidth, nHeight, Image.SCALE_SMOOTH);
            BufferedImage imageBuff = new BufferedImage(nWidth, nHeight, BufferedImage.TYPE_INT_RGB);
            imageBuff.getGraphics().drawImage(scaledImage, 0, 0, new Color(0,0,0), null);

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();           
            ImageIO.write(imageBuff, formatName, buffer);

            return buffer.toByteArray();
        } catch (IOException e) {
            logger.error("Failed to resize image {}", fileName, e);
        }
        return fileData;
    }
}
