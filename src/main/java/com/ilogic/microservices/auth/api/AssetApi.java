package com.ilogic.microservices.auth.api;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.asset.service.AssetService;
import com.ilogic.microservices.auth.model.app.AppInfo;
import com.ilogic.microservices.auth.model.asset.AssetType;
import com.ilogic.microservices.auth.repo.app.AppInfoRepo;
import com.ilogic.microservices.auth.util.AuthConstant;

@RestController
@RequestMapping("/asset")
public class AssetApi {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(AssetApi.class);
	
	@Autowired
	private AssetService assetService;
	
	@Autowired
	private AppInfoRepo appInfoRepo;
	
//	@CrossOrigin(origins = "*")
	//@PreAuthorize("isFullyAuthenticated()")
	@PostMapping(value = "/files", headers = {"content-type=multipart/*"})
	public @ResponseBody ResponseWrapper upload(
			@RequestParam(defaultValue = "DRIVER_PIN") AssetType assetType,
			@RequestParam(value = "file", required = true) MultipartFile file){
		ResponseWrapper resp = new ResponseWrapper(true);
		String contentType = file.getContentType();
		logger.info("Uploading file - content type {}", contentType);
		try {
			String ret = assetService.uploadFile(assetType, file.getOriginalFilename(), 
					file.getInputStream());
			if (ret == null) {
				resp.setError(AuthConstant.ERR_ASSET_UPLOAD);
			} else {
				resp.setData(ret);
			}
		} catch (Exception ex) {
			logger.error("Failed to upload file {}", file.getOriginalFilename(), ex);
			resp.setError(AuthConstant.ERR_ASSET_UPLOAD);
		}
		return resp;
	}

	@PostMapping(value = "/locker/files", headers = {"content-type=multipart/*"})
	public @ResponseBody ResponseWrapper uploadLockerImage(
			@RequestParam(defaultValue = "LOCKER") AssetType assetType,
			@RequestParam(value = "file", required = true) MultipartFile file){
		ResponseWrapper resp = new ResponseWrapper(true);
		String contentType = file.getContentType();
		logger.info("Uploading Locker file - content type {}", contentType);
		try {
			String ret = assetService.uploadFile(assetType, file.getOriginalFilename(), 
					file.getInputStream());
			if (ret == null) {
				resp.setError(AuthConstant.ERR_ASSET_UPLOAD);
			} else {
				resp.setData(ret);
			}
		} catch (IOException io) {
			logger.error("Failed to upload file {}", file.getOriginalFilename(), io);
			resp.setError(AuthConstant.ERR_ASSET_UPLOAD);
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping(value = "/images")
	public @ResponseBody ResponseWrapper uploadImage(
			@RequestParam(defaultValue = "DRIVER_PIN") AssetType assetType,
			@RequestParam String fileName,
			@RequestParam byte[] fileStream) {
		ResponseWrapper resp = new ResponseWrapper(true);
		if (fileStream != null) {
			String ret = assetService.uploadFile(assetType, fileName, fileStream);
			if (ret == null) {
				resp.setError(AuthConstant.ERR_ASSET_UPLOAD);
			} else {
				resp.setData(ret);
			}
		} else {
			resp.setError(AuthConstant.ERR_ASSET_INVALID_STREAM);
		}
		return resp;
	}

    /**
     * iOS Customer & Hub APP is using assetKey as URL
     * Special REST API
     *   Cannot wrap within ResponseWrapper due to we must set MediaType of response
     *   Otherwise, service returns error 406
     * @param assetKey
     * @return
     */
	//@PreAuthorize("isFullyAuthenticated()")
	@GetMapping(value = "/images", produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE, MediaType.IMAGE_GIF_VALUE})
	public @ResponseBody byte[] downloadImage(@RequestParam String assetKey) {
		logger.info("downloadImage - assetKey '{}'", assetKey);
		if (!StringUtils.isEmpty(assetKey)) {
			byte[] ret = assetService.downloadBytes(assetKey);
			if (ret != null){
				return ret;
			} 
		}
		return null;
	}
	
	//@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/files")
	public @ResponseBody ResponseWrapper downloadFile(@RequestParam String assetKey,
			@RequestParam String outputFilePath) {
		logger.info("downloadImage - assetKey '{}' - file path '{}'", assetKey, outputFilePath);
		ResponseWrapper resp = new ResponseWrapper(true);
		if (StringUtils.isEmpty(assetKey)) {
			resp.setError(AuthConstant.ERR_ASSET_INVALID_KEY);
		}
		String err = assetService.downloadFile(assetKey, outputFilePath);
		if (err != null) {
			resp.setError(err);
		}
		return resp;
	}
	
	@GetMapping(value = "/files/marketing", produces = MediaType.TEXT_HTML_VALUE)
	public @ResponseBody byte[] downloadFileMarketing(@RequestParam String assetKey) {
		logger.info("download Marketing html - assetKey '{}'", assetKey);
		if (!StringUtils.isEmpty(assetKey)) {
			byte[] ret = assetService.downloadBytes(assetKey);
			if (ret != null){
				return ret;
			} 
		}
		return null;
	}
	
	@GetMapping("/url")
	public @ResponseBody ResponseWrapper getURLFile(@RequestParam String assetKey) {
		logger.info("getURLFile - assetKey '{}'", assetKey);
		ResponseWrapper resp = new ResponseWrapper(true);
		if (StringUtils.isEmpty(assetKey)) {
			resp.setError(AuthConstant.ERR_ASSET_INVALID_KEY);
		}
		String url = assetService.getURLFile(assetKey);
		if (url != null) {
			resp.setData(url);
		}
		return resp;
	}
	
	@PostMapping(value = "/files/marketing", headers = {"content-type=multipart/*"})
	public @ResponseBody ResponseWrapper uploadMarketing(
			@RequestParam(value = "file", required = true) MultipartFile file){
		ResponseWrapper resp = new ResponseWrapper(true);
		String contentType = file.getContentType();
		logger.info("Uploading marketing file - content type {}", contentType);
		try {
			String ret = assetService.uploadFile(AssetType.MARKETING, file.getOriginalFilename(), 
					file.getInputStream());
			if (ret == null) {
				resp.setError(AuthConstant.ERR_ASSET_UPLOAD);
			} else {
				resp.setData(ret);
			}
		} catch (Exception ex) {
			logger.error("Failed to upload marketing file {}", file.getOriginalFilename(), ex);
			resp.setError(AuthConstant.ERR_ASSET_UPLOAD);
		}
		return resp;
	}
	
	@PostMapping(value = "/files/app-resources", headers = {"content-type=multipart/*"})
	public @ResponseBody ResponseWrapper uploadAppResource(
			@RequestParam(value = "file", required = true) MultipartFile file,
			@RequestParam String appName,
			@RequestParam AssetType assetType) {
		ResponseWrapper resp = new ResponseWrapper(true);
		String contentType = file.getContentType();
		logger.info("uploadAppResource - appName {} - assetType {} - contentType {}", 
				appName, assetType, contentType);
		try {
			String ret = null;
			String filePath = null;
			if(appName != null && !appName.isEmpty()) {
				AppInfo appInfo = this.appInfoRepo.findByAppName(appName);
				if(appInfo != null) {
					String resourcePath = null;
					if(assetType == AssetType.LOCKER_RESOURCE) {
						resourcePath = appInfo.getResourcePath();
					} else if(assetType == AssetType.LOCKER_APP) {
						resourcePath = appInfo.getAppPath();
					}
					logger.info("uploadAppResource - resourcePath {}", resourcePath);
					if(resourcePath != null) {
						String fileName = file.getOriginalFilename();
						filePath = resourcePath + "/" + fileName;
						ret = assetService.uploadFile(null, filePath, file.getInputStream());
					}
				}
			}
			if (ret == null) {
				resp.setError(AuthConstant.ERR_ASSET_UPLOAD);
			} else {
				resp.setData(ret);
			}
		} catch (Exception ex) {
			logger.error("Failed to upload app resource file {}", file.getOriginalFilename(), ex);
			resp.setError(AuthConstant.ERR_ASSET_UPLOAD);
		}
		return resp;
	}
}