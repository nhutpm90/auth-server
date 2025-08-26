package com.ilogic.microservices.auth.asset.service;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ilogic.microservices.auth.model.asset.AssetType;
import com.ilogic.microservices.auth.util.AuthConstant;

public class LocalAssetStorage implements IAssetStorage{
	// The logger
	private static Logger logger = LoggerFactory.getLogger(LocalAssetStorage.class);
	
	private final String ASSET_PATH = "./asset";

	@Override
	public String uploadFile(AssetType assetType, String fileName, byte[] fileStream) {
		if ((fileName != null) && (fileStream != null)) {
			try {
				String assetPath = this.getAssetPath(assetType, fileName);
				FileOutputStream fos = new FileOutputStream(assetPath);
				//logger.info("fileStream '{}'", fileStream);
				fos.write(fileStream);
				fos.close();
				return assetPath;
			} catch (IOException io) {
				logger.error("LOCAL ASSET STORAGE - Failed to upload file", io);
				return null;
			} 
		}
		
		return null;
	}
	
	@Override
	public String uploadFile(AssetType assetType, String fileName, InputStream is) {
		if ((fileName != null) && (is != null)) {
			try {
				String assetPath = this.getAssetPath(assetType, fileName);
				logger.info("LOCAL ASSET STORAGE - Asset file path {}", assetPath);
				FileOutputStream fos = new FileOutputStream(assetPath);
				this.pipe(is, fos);
				return assetPath;
			} catch (IOException io) {
				logger.error("LOCAL ASSET STORAGE - Failed to upload file", io);
				return null;
			} 
		}
		
		return null;
	}
	
	private String getAssetPath(AssetType assetType, String fileName){
		if(assetType == null) {
			return fileName;
		}
		
		String dirName = ASSET_PATH + "/" + assetType.name();
	    File directory = new File(dirName);
	    if (!directory.exists()){
	        directory.mkdir();
	    }
	    
	    String assetPath = dirName + "/" + fileName;
	    if (!fileName.contains(".")) {
	    	assetPath += "." + AuthConstant.IMG_TYPE;
	    } 
		return assetPath;
	}
	
	private void pipe(InputStream is, OutputStream os) throws IOException {
		int n;
		byte[] buffer = new byte[1024];
		while ((n = is.read(buffer)) > -1) {
			os.write(buffer, 0, n); // Don't allow any extra bytes to creep in,
									// final write
		}
		os.close();
	}

	/**
	 * Key is asset path in Resources/static folder
	 */
	@Override
	public byte[] downloadBytes(String key) {
		byte[] bytesArray = null;
		if (key != null) {			
			try {
				File file = new File(key);				
				//Initial array with file length
				FileInputStream fis = new FileInputStream(file);
				bytesArray = IOUtils.toByteArray(fis);
				//logger.info("Download asset stream '{}'", bytesArray);
			} catch (IOException io) {
				logger.error("LOCAL ASSET STORAGE - Failed to download file", io);
				return null;
			} 
		}
		return bytesArray;		
	}

	@Override
	public String downloadFile(String key,
			String outputFilePath) {	
		try {
			File file = new File(key);	
			InputStream is = new FileInputStream(file);
			BufferedInputStream bis = new BufferedInputStream(is);

			File newFile = new File(outputFilePath);
			OutputStream os = new FileOutputStream(newFile);
			BufferedOutputStream bos = new BufferedOutputStream(os);
			byte[] buffer = new byte[1024];
			int readCount;
			while ((readCount = bis.read(buffer)) > 0) {
				bos.write(buffer, 0, readCount);
			}
			bos.flush();
			bis.close();
			bos.close();
			return null;
		} catch (Exception ex) {
			logger.error("LOCAL ASSET STORAGE - Failed to download file {} to {}", 
					key, outputFilePath, ex);
			return AuthConstant.ERR_PATH_INVALID;
		} 		
	}

	@Override
	public String getURLFile(String key) {
		File file = new File(key);				
		return file.getAbsolutePath(); 
	}

}
