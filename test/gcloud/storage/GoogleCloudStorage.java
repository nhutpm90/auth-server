package gcloud.storage;

import com.google.cloud.storage.Bucket;
import com.google.cloud.storage.BucketInfo;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import com.google.cloud.storage.Acl;
import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageClass;
import com.google.cloud.storage.StorageOptions;

public class GoogleCloudStorage {

	public static String bucketName = "ilogic-storage";
	public static Storage storage = StorageOptions.getDefaultInstance().getService();
	public static void main(String[] args) throws Exception {
		// Instantiates a client
		
		
//
//		Bucket bucket = storage.create(BucketInfo.newBuilder("ilogic-storage")
//				// See here for possible values:http://g.co/cloud/storage/docs/storage-classes
//				.setStorageClass(StorageClass.COLDLINE)
//				// Possible values:
//				// http://g.co/cloud/storage/docs/bucket-locations#location-mr
//				.setLocation("asia").build());
//
//		// get bucket
//		bucket = storage.get(bucketName);

		// upload blob
//		BlobId blobId = BlobId.of(bucketName, "abc/my_blob_name");
//		BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
//				.setContentType("text/plain").build();
//		Blob blob = storage.create(blobInfo, new FileInputStream(new File("/home/ilogic/Product_3.0/rabbitmq.conf")));
//		System.out.println("Media link" + blob.getMediaLink());
//		
//		PrintStream writeTo = System.out;
//		for (Blob b : bucket.list().iterateAll()) {
//			System.out.println(b);
//
//			/*
//			 * byte[] content = blob.getContent(); writeTo.write(content);
//			 */
//			System.out.println("Blob id:" + blob.getBlobId() + "- blog generated id:" + blob.getGeneratedId());
//			//remove blob
//			b.delete();
//			
//		}
		

		// remove blog
	//	BucketInfo bucketInfo = BucketInfo.newBuilder(bucketName).build();
		//storage.delete(bucketInfo.getName());
		
		//create blog
		createBlob("test/rabbitmqtest.conf",new FileInputStream(new File("")));
		
		//get blob
		//getBlob("abc/123.txt");

	}
	
	public static void getBlob(String name ) throws IOException {
		BlobId blobId = BlobId.of(bucketName, name);
		Blob blob = storage.get(blobId);
		PrintStream writeTo = System.out;
		byte[] content = blob.getContent();
		writeTo.write(content);
		
	}
	public static void createBlob(String name, InputStream input) throws FileNotFoundException {
		BlobId blobId = BlobId.of(bucketName, name);
		List<Acl> acls = new ArrayList<>();
	    acls.add(Acl.of(Acl.User.ofAllUsers(), Acl.Role.READER));
		BlobInfo blobInfo = BlobInfo.newBuilder(blobId).setAcl(acls).build();
		
		Blob blob = storage.create(blobInfo, new FileInputStream(new File("/home/ilogic/Product_3.0/rabbitmq.conf")));
		System.out.println("assest key:"+blob.getMediaLink());
	}

}
