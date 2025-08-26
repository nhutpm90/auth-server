package com.ilogic.microservices.auth.asset.service;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.media.MediaHttpUploader;
import com.google.api.client.http.AbstractInputStreamContent;
import com.google.api.client.http.ByteArrayContent;
import com.google.api.client.http.FileContent;
import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpResponse;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.ParentReference;
import com.ilogic.microservices.Constant;
import com.ilogic.microservices.auth.model.asset.AssetType;
import com.ilogic.microservices.auth.util.AuthConstant;

public class GoogleDriveAssetStorage implements IAssetStorage{
	// The logger
	private static Logger logger = LoggerFactory.getLogger(GoogleDriveAssetStorage.class);
	
	
    /** Directory to store user credentials for this application. */
    private static final java.io.File DATA_STORE_DIR = new java.io.File(
        System.getProperty("user.home"), ".credentials/ilogic");

    /** Instance of the {@link FileDataStoreFactory}. */
    private FileDataStoreFactory DATA_STORE_FACTORY;
    
	/** Instance of the JSON factory. */
    private final JsonFactory JSON_FACTORY =
        JacksonFactory.getDefaultInstance();

    /** Instance of the HTTP transport. */
    private HttpTransport HTTP_TRANSPORT;
    
    /** Instance of the scopes.
    *
    * If modifying these scopes, delete your previously saved credentials
    * at ~/.credentials/ilogic
    */
   private final List<String> SCOPES =
       Arrays.asList(DriveScopes.DRIVE_METADATA_READONLY);
   
	private Drive drive;
	
	public GoogleDriveAssetStorage(){
		try {
			drive = getDriveService();
		} catch (IOException io) {
			logger.error("GOOGLE ASSET STORAGE - Failed to get Drive service", io);
		}
	}
	
	public Credential authorize() throws IOException {
		// Load client secrets.
		InputStream in = GoogleDriveAssetStorage.class
				.getResourceAsStream("/client_secret.json");
		GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(
				JSON_FACTORY, new InputStreamReader(in));

		// Build flow and trigger user authorization request.
		GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
				HTTP_TRANSPORT, JSON_FACTORY, clientSecrets, SCOPES)
				.setDataStoreFactory(DATA_STORE_FACTORY)
				.setAccessType("offline").build();
		Credential credential = new AuthorizationCodeInstalledApp(flow,
				new LocalServerReceiver()).authorize("user");
		logger.info("Credentials saved to {}", DATA_STORE_DIR.getAbsolutePath());
		return credential;
	}
	
	private Drive getDriveService() throws IOException {
        Credential credential = authorize();
        return new Drive.Builder(
                HTTP_TRANSPORT, JSON_FACTORY, credential)
                .setApplicationName(Constant.PRODUCT_NAME)
                .build();
    }

	@Override
	public String uploadFile(AssetType assetType, String fileName, byte[] fileStream) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public String uploadFile(AssetType assetType, String fileName, InputStream is) {
		// TODO Auto-generated method stub
				return null;
	}
	
	/**
	 * Key is file Id in Google Drive
	 */
	@Override
	public byte[] downloadBytes(String key) {
		File file = this.get(key);
		InputStream is = this.download(file);
		try {
			return IOUtils.toByteArray(is);
		} catch (IOException ex) {
			logger.error("GOOGLE ASSET STORAGE - Failed to convert input stream of file {} to byte array {}", key, ex);
		}
		return null;
	}
	
	public File uploadLocalFile(String parentId, String title, String description, String mimeType, 
			String filename) {
		try {
			java.io.File fileContent = new java.io.File(filename);
			FileContent mediaContent = new FileContent(mimeType, fileContent);
			return this.upload(parentId, title, description, mimeType, mediaContent);
		} catch (Exception ex) {
			logger.error("GOOGLE ASSET STORAGE - Failed to upload file {}", filename, ex);
			return null;
		}		
	}
	
	public File uploadFileStream(String parentId, String title, String description, String mimeType, 
			byte[] content) {
		ByteArrayContent mediaContent = new ByteArrayContent(mimeType, content);
		return this.upload(parentId, title, description, mimeType, mediaContent);
	}
	
	private File upload(String parentId, String title, String description, 
			String mimeType, AbstractInputStreamContent mediaContent) {
		if (drive == null) {
			return null;
		}
		// File's meta-data.
		File file = new File();
		file.setTitle(title);
		file.setDescription(description);
		file.setMimeType(mimeType);
		
		// Set the parent folder.
	    if (parentId != null && parentId.length() > 0) {
	    	file.setParents(
	          Arrays.asList(new ParentReference().setId(parentId)));
	    }
	    
		try {
			Drive.Files.Insert insert = drive.files().insert(file, mediaContent);
			MediaHttpUploader uploader = insert.getMediaHttpUploader();
			uploader.setDirectUploadEnabled(true);
	
			GoogleUploadProgressListener uploadProgressListener = new GoogleUploadProgressListener();
			uploader.setProgressListener(uploadProgressListener);
			file = insert.execute();
			logger.info("GOOGLE ASSET STORAGE - Uploaded file with id {} - title {} - MIME type {} - Download URL {}", 
					file.getId(), file.getTitle(), file.getMimeType(), file.getDownloadUrl());
		} catch (IOException io) {
			logger.error("GOOGLE ASSET STORAGE - Failed to upload file stream", io);
		}
	    return file;		
	}
	
	private File get(String fileId) {
		if (drive == null) {
			return null;
		}		
		try {
			File file = drive.files().get(fileId).execute();
			logger.info("GOOGLE ASSET STORAGE - Get file id {} - title {} - MIME type {} - Download URL {}",
					file.getId(), file.getTitle(), file.getMimeType(), file.getDownloadUrl());
			
			return file;
		} catch (IOException e) {
			logger.error("GOOGLE ASSET STORAGE - Failed to get file", e);
			return null;
		}
	}
	
	private InputStream download(File file) {
		if (drive == null) {
			return null;
		}
		
		if (file.getDownloadUrl() != null && file.getDownloadUrl().length() > 0) {
			try {
				HttpResponse resp = drive.getRequestFactory()
						.buildGetRequest(new GenericUrl(file.getDownloadUrl()))
						.execute();
				return resp.getContent();
			} catch (IOException e) {
				logger.error("GOOGLE ASSET STORAGE - Failed to download file", e);
				return null;
			}
		} 
		return null;
	}

	@Override
	public String downloadFile(String key,
			String outputFilePath) {
		File file = this.get(key);
		if (file == null) {
			return AuthConstant.ERR_ASSET_INVALID_KEY;
		}
		try {
			java.io.File newFile = new java.io.File(outputFilePath);
			OutputStream out = new FileOutputStream(newFile);	
	        Drive.Files.Get request = drive.files().get(file.getId());
	        request.executeMediaAndDownloadTo(out);
	        out.flush();
	        out.close();
	        return null;
		} catch (IOException io) {
			logger.error("Google Drive - Failed to download file {} to {}", key, outputFilePath, io);
			return AuthConstant.ERR_PATH_INVALID;
		}		
	}

	@Override
	public String getURLFile(String key) {
		File file = this.get(key);
		if (file == null) {
			return AuthConstant.ERR_ASSET_INVALID_KEY;
		}
		return file.getDownloadUrl();
	}

}
