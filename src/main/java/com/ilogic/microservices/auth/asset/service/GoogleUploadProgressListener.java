package com.ilogic.microservices.auth.asset.service;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.api.client.googleapis.media.MediaHttpUploader;
import com.google.api.client.googleapis.media.MediaHttpUploaderProgressListener;

public class GoogleUploadProgressListener implements MediaHttpUploaderProgressListener {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(GoogleUploadProgressListener.class);
	

	public void progressChanged(MediaHttpUploader uploader) throws IOException {
		switch (uploader.getUploadState()) {
			case NOT_STARTED:
				logger.info("Google Asset has NOT started!");
				break;
			case INITIATION_STARTED:
				logger.info("Google Asset Initiation has started!");
				break;
			case INITIATION_COMPLETE:
				logger.info("Google Asset Initiation has completed!");
				break;
			case MEDIA_IN_PROGRESS:
				logger.info("Google Asset Progress {}", uploader.getProgress());
				break;
			case MEDIA_COMPLETE:
				logger.info(" Google Asset Upload has completed!");
			}
	}
}