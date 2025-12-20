package org.fai.utils;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.fai.constants.FrameworkConstants;
import org.fai.db.DbOperations;
import org.fai.enums.PropertyEnums;
import org.fai.exceptions.FrameworkException;
import org.fai.reports.ExtentLogger;
import org.fai.reports.FrameworkLogger;

import com.amazonaws.AmazonClientException;
import com.amazonaws.AmazonServiceException;
import com.amazonaws.SdkClientException;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.auth.BasicSessionCredentials;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.AmazonS3Exception;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.ListObjectsRequest;
import com.amazonaws.services.s3.model.ListObjectsV2Request;
import com.amazonaws.services.s3.model.ListObjectsV2Result;
import com.amazonaws.services.s3.model.ObjectListing;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.amazonaws.services.s3.transfer.TransferManager;
import com.amazonaws.services.s3.transfer.TransferManagerBuilder;
import com.amazonaws.services.s3.transfer.Upload;
import com.itextpdf.text.pdf.PdfReader;


public class S3Service {


	private static BasicAWSCredentials  credentials;


	public static List<Map<String, String>> getS3OutputFiles() //"135/Input_Files/"
	{
		List<Map<String,String>> fileNames = new ArrayList<>();
		try {

			//String prefix = qm.getCustomerId()+"/"+alertConfig.getInputFolder()+"/"+qm.getUserId()+"/";
			String bucketName=ReadProperties.get(PropertyEnums.BUCKETNAME);
			String customerID = ReadProperties.get(PropertyEnums.CLIENTID);
			String userID = ReadProperties.get(PropertyEnums.USERID);
			String outPutputFolder = ReadProperties.get(PropertyEnums.OUTPUTFOLDERNAME);
			String extractOutput = ReadProperties.get(PropertyEnums.OUTPUT);
			String prefix = customerID+"/"+outPutputFolder+"/"+extractOutput+"/";

			Regions regions = Regions.fromName(ReadProperties.get(PropertyEnums.REGION));

			credentials = new BasicAWSCredentials(EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.AWSACCESSKEY)), EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.AWSSECRETKEY)));
			final AmazonS3 s3 = AmazonS3ClientBuilder.standard().withCredentials(new AWSStaticCredentialsProvider(credentials)).withRegion(regions).build();

			ListObjectsV2Request req = new ListObjectsV2Request().withBucketName(bucketName).withPrefix(prefix).withDelimiter("/");
			ListObjectsV2Result result = s3.listObjectsV2(req);
			List<S3ObjectSummary> objects = result.getObjectSummaries();
			Map<String, String>  s3docdetails = null;
			for (S3ObjectSummary os : objects) {
				s3docdetails = new TreeMap<>();
				System.out.println("Key value is "+os.getKey());
				Date lastModifiedDate = os.getLastModified();
				System.out.println("Last Date Modified is "+lastModifiedDate);
				int lastModifiedday= 	lastModifiedDate.getDay();
				int lastModifiedmonth = lastModifiedDate.getMonth();
				int lastModifiedyear= lastModifiedDate.getYear();

				Date currentDate = new Date();

				int currentday= 	currentDate.getDay();
				int currentmonth = currentDate.getMonth();
				int currentyear= currentDate.getYear();


				if(lastModifiedday==currentday&&lastModifiedmonth==currentmonth&&lastModifiedyear==currentyear)
				{
					String key = os.getKey().toString();
					String[] keyDetails = key.split("/");
					if(keyDetails.length==4) {
						s3docdetails.put("filename", keyDetails[3]);
						s3docdetails.put("modifieddate",lastModifiedDate.toString());
						fileNames.add(s3docdetails);
					}

				}
			}


		} catch (Exception e) {
			e.printStackTrace();
			throw e;
		}
		return fileNames;
	}
	public static boolean uploadtoS3(String bucketName , String customerID,String userID,String filename,String inputFilePath) {

		boolean isUploaded =false;
		//String bucketName=ReadProperties.get(PropertyEnums.BUCKETNAME);
		//String customerID = ReadProperties.get(PropertyEnums.CLIENTID);
		String inputFolder = ReadProperties.get(PropertyEnums.INPUTFOLDERNAME);
		String prefix = customerID+"/"+inputFolder+"/"+userID+"/"+filename;
		String filePath = inputFilePath+filename;
		File f = new File(filePath);
		AmazonS3 s3 = connecttoAWS();
		TransferManager xfer_mgr = null;

		try {

			xfer_mgr = TransferManagerBuilder.standard().withS3Client(s3).build();
			Upload xfer = xfer_mgr.upload(bucketName, prefix, f);
			xfer.waitForCompletion();
			
			isUploaded=true;
			
		} catch (AmazonServiceException e) {
			// The call was transmitted successfully, but Amazon S3 couldn't process 
			// it, so it returned an error response.
			e.printStackTrace();
		} catch (SdkClientException e) {
			// Amazon S3 couldn't be contacted for a response, or the client
			// couldn't parse the response from Amazon S3.
			e.printStackTrace();
		} catch (AmazonClientException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}finally {
			xfer_mgr.shutdownNow();
		}
		
		return isUploaded;
	}
	
	
	
	public static boolean S3AutoIngestion(String bucketName , String customerID,String userID,String filename,String inputFilePath) {

		boolean isUploaded =false;
		//String bucketName=ReadProperties.get(PropertyEnums.BUCKETNAME);
		//String customerID = ReadProperties.get(PropertyEnums.CLIENTID);
		String inputFolder = ReadProperties.get(PropertyEnums.INPUTFOLDERNAME);
		String autoIngest = ReadProperties.get(PropertyEnums.SNS);
		String prefix = autoIngest+"/"+ customerID+"/"+inputFolder+"/"+userID+"/"+filename;
//		autoIngest/471/Input_Files/1141/
		
		//471/Input_Files_Processed/
		String filePath = inputFilePath+"//"+filename;
		File f = new File(filePath);
		AmazonS3 s3 = connecttoAWS();
		TransferManager xfer_mgr = null;

		try {

			xfer_mgr = TransferManagerBuilder.standard().withS3Client(s3).build();
			Upload xfer = xfer_mgr.upload(bucketName, prefix, f);
			xfer.waitForCompletion();

			isUploaded=true;
			
		} catch (AmazonServiceException e) {
			// The call was transmitted successfully, but Amazon S3 couldn't process 
			// it, so it returned an error response.
			e.printStackTrace();
		} catch (SdkClientException e) {
			// Amazon S3 couldn't be contacted for a response, or the client
			// couldn't parse the response from Amazon S3.
			e.printStackTrace();
		} catch (AmazonClientException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}finally {
			xfer_mgr.shutdownNow();
		}
		
		return isUploaded;
	}
	
	public static void deleteFromS3(String bucketName , String customerID,String userID,String filename,String inputFilePath) {
		
		String autoIngest = ReadProperties.get(PropertyEnums.SNS);
		String inputFolder = ReadProperties.get(PropertyEnums.INPUTPROCESSEDFOLDERNAME);
		String inputFP = ReadProperties.get(PropertyEnums.INPUTFOLDERNAME);
		String zipIngest = ReadProperties.get(PropertyEnums.ZIPSNS);
		String prefixIP = autoIngest+"/"+customerID+"/"+inputFP+"/"+userID+"/"+filename;
		String prefix = customerID+"/"+inputFolder+"/"+userID+"/"+filename;
		String prefix_Corrupted = customerID+"/"+"Corrupted"+"/"+userID+"/"+filename;
		//String processed_folder = customerID+"/"+inputFolder+"/"+userID+"/"+filename;
		String prefix_zipingest = zipIngest+"/"+customerID+"/"+inputFP+"/"+userID+"/"+filename;
		String filePath = inputFilePath+filename;
		File f = new File(filePath);
		AmazonS3 s3 = connecttoAWS();
		s3.deleteObject(bucketName, prefix);
		s3.deleteObject(bucketName, prefixIP);
		s3.deleteObject(bucketName,prefix_Corrupted);
		//s3.deleteObject(bucketName,processed_folder);
		s3.deleteObject(bucketName,prefix_zipingest);
	}

	
	public static void emailIngestionS3(String customerID,String userID,String filename) {

		String bucketName=ReadProperties.get(PropertyEnums.BUCKETNAME);
		//String customerID = ReadProperties.get(PropertyEnums.CLIENTID);
		String inputFolder = ReadProperties.get(PropertyEnums.INPUTFOLDERNAME);
		String prefix = customerID+"/"+inputFolder+"/"+userID+"/"+filename;
		//String filePath = "C:/ravi/Repo/QC-automation-execution/config/testFiles/AutoIngest1.pdf";
		String filePath = FrameworkConstants.getUploadFilePath()+"/"+filename;
		File f = new File(filePath);
		Regions regions = Regions.fromName(ReadProperties.get(PropertyEnums.REGION));
		credentials = new BasicAWSCredentials(EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.AWSACCESSKEY)), EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.AWSSECRETKEY)));
		final AmazonS3 s3 = AmazonS3ClientBuilder.standard().withCredentials(new AWSStaticCredentialsProvider(credentials)).withRegion(regions).build();
		try {

			PutObjectRequest request = new PutObjectRequest(bucketName, prefix, f);
			ObjectMetadata metadata = new ObjectMetadata();
			System.out.println("File to be uploaded at "+prefix);
			metadata.setContentType("message/rfc822");
			//metadata.addUserMetadata("title", "emailIngestion");
			request.setMetadata(metadata);
			s3.putObject(request);
		} catch (AmazonServiceException e) {
			// The call was transmitted successfully, but Amazon S3 couldn't process 
			// it, so it returned an error response.
			e.printStackTrace();
		} catch (SdkClientException e) {
			// Amazon S3 couldn't be contacted for a response, or the client
			// couldn't parse the response from Amazon S3.
			e.printStackTrace();
		}
	}

	public static StringBuilder checkDuplicatesAndUploadinS3(String customerID,String ingestedMethod) throws IOException {
		
		 /**
	     * This method is used to check for the duplicate files of both email ad pdf types. it verifies based on the ingestion method passed.
	     * Once the duplicate file is found , downloads the file to download folder of execution directory.
	     * Check the database tables email ingestion(in case of eml files) and case master(in case of pdf files). If the entry found then check if its of the same day 
	     * if the entry is not found in the db or the id the file is of different date then file will be renamed and uploaded to s3 in the same queue.
	     * once the file is uploaded , it will moved the file to manually handled folder and delete from the duplicate/duplicates folder.
	     * @author Ravichandra B
	     */
		
		StringBuilder sb = new StringBuilder();
		String filePath = System.getProperty("user.dir")+"/"+"download";
		String destKey=null;
		boolean isUploaded = false;
		boolean isMoved = false;
		boolean isDeleted = false;
		List<Map<String,String>> duplicateEmailDetails;
		List<Map<String,String>> caseMasterFileDetails;

		Map<Date, String> duplicateemlname = new HashMap<>();
		String bucketName = ReadProperties.get(PropertyEnums.BUCKETNAME);
		AmazonS3 s3 = connecttoAWS();
		String key = null;

		if(ingestedMethod.equals("email")) {
			key = customerID+"/"+"Duplicate";
			String[] pathDetails;
			try {
				duplicateemlname=downloadFromS3(s3, bucketName,key);
				for(Map.Entry<Date,String> m : duplicateemlname.entrySet()) {
					String dupFileKey = m.getValue();
					pathDetails = dupFileKey.split("/");
					String queueNo = pathDetails[2];
					String emlFileName=pathDetails[3];
					String fileName = null;
					String fileStatus;
					String emailTimeStamp;
					duplicateEmailDetails = DbOperations.getEMLFileDetails(emlFileName, Integer.valueOf(customerID));
					for(int i=0;i<duplicateEmailDetails.size();i++) {
						fileName = duplicateEmailDetails.get(i).get("file_name");
						fileStatus = duplicateEmailDetails.get(i).get("status");
						emailTimeStamp = duplicateEmailDetails.get(i).get("email_timestamp");
						sb.append("Email "+fileName+" received at "+emailTimeStamp+" is in "+fileStatus+"\r\n");
					}

					sb.append("The file "+fileName+" needs to renamed and upload again as there is no file exists in the database");
					sb.append("After upload, the file "+fileName+" will be moved to "+destKey+"and will be deleted from the duplicates folder"+"\r\n");
					String updatedFileName = renameFile(emlFileName);
					filePath=filePath+"\\"+updatedFileName;
					isUploaded=uploadtoS3(bucketName, customerID,queueNo,updatedFileName,filePath);
					if(isUploaded) {
						sb.append("Uploaded the file "+emlFileName+" by modifying the file name to "+ updatedFileName+"\r\n");
						destKey = customerID+"/"+"Manually_handled"+"/"+"Renamed_files"+"/"+emlFileName;
						isMoved = moveFilesinS3(bucketName, dupFileKey, destKey);
						if(isMoved) {
							sb.append("File is moved from duplicates to "+destKey+"\r\n");
							isDeleted = deleteFileinS3(bucketName, dupFileKey);
							if(isDeleted) {
								sb.append("File is deleted from duplicates folder"+"\r\n");

							}else {
								sb.append("Failed to delete file from "+"\r\n");
							}
						}else {
							sb.append("Failed to move file from "+"\r\n");
						}
					}else {
						sb.append("Failed to uploaded the file "+ updatedFileName+"\r\n");
					}
				}
			}finally {
				duplicateEmailDetails=null;
				pathDetails=null;
			}

		}

		else if(ingestedMethod.equals("others")) {
			key = customerID+"/"+"Duplicates";
			String[] pathDetails;
			try {
				duplicateemlname=downloadFromS3(s3, bucketName,key);

				for(Map.Entry<Date,String> m : duplicateemlname.entrySet()) {
					Date modifiedDate =m.getKey();
					SimpleDateFormat last_date_date = new SimpleDateFormat("yyyy-MM-dd");
					String s3ModifiedDate = last_date_date.format(modifiedDate);

					String dupFileKey = m.getValue();
					pathDetails = dupFileKey.split("/");
					String queueNo = pathDetails[2];
					String pdfFileName=pathDetails[3];
					String filePhysicalPath=filePath+"\\"+pdfFileName;
					int pdfPageCount = getPDFPageCount(filePhysicalPath);
					sb.append("File "+pdfFileName+" is Found at the "+pathDetails.toString()+ " number of pages "+pdfPageCount+" with the modified date "+s3ModifiedDate+"\r\n");
					caseMasterFileDetails = DbOperations.getDuplicateFileDetails(pdfFileName,queueNo); // also check the file path with the queue no in where condition
					if(caseMasterFileDetails.isEmpty()) {
						sb.append("No records found with the file name "+pdfFileName+"\r\n");
					}else {
						for(int j=0;j<caseMasterFileDetails.size();j++) { // check the number of pages of the file downloaded in DB, check the time stamp of the file and db before 
							String cmFileName = caseMasterFileDetails.get(j).get("file_name");
							String cmFileStatus = caseMasterFileDetails.get(j).get("status");
							String cmPagesInFile = caseMasterFileDetails.get(j).get("pages");
							String cmUploadedDate =  caseMasterFileDetails.get(j).get("uploaded_date");
							String cmPages = caseMasterFileDetails.get(j).get("pages");
							sb.append("File "+cmFileName+" status in case master is "+cmFileStatus+" with no of pages in file "+cmPagesInFile+" uploaded date "+cmUploadedDate+"\r\n");

							if(s3ModifiedDate.equals(cmUploadedDate)&&cmPages.equals(String.valueOf(pdfPageCount))) {
								destKey = customerID+"/"+"Manually_handled"+"/"+"Duplicate_files(Need_to_be_deleted)"+"/"+pdfFileName;
								sb.append("File "+cmFileName+" will be moved to "+destKey+" and deleted from the duplicates folder ");
								sb.append("As the file "+cmFileName+" with modified date"+cmUploadedDate+" is already in "+cmFileStatus+ " in the application");
								isMoved = moveFilesinS3(bucketName, dupFileKey, destKey);
								if(isMoved) {
									sb.append("File is moved from duplicates to "+"\r\n");
									isDeleted = deleteFileinS3(bucketName, dupFileKey);
									if(isDeleted) {
										sb.append("File is deleted from duplicates folder"+"\r\n");

									}else {
										sb.append("Failed to delete file from "+"\r\n");
									}
								}else {
									sb.append("Failed to move file from "+"\r\n");
								}

							}else {
								sb.append("The file "+cmFileName+" needs to renamed and upload again as there is no file exists in the database");
								sb.append("After upload, the file "+cmFileName+" will be moved to "+destKey+"and will be deleted from the duplicates folder"+"\r\n");
								String updatedFileName = renameFile(pdfFileName);
								filePath=filePath+"\\"+updatedFileName;
								isUploaded=uploadtoS3(bucketName, customerID,queueNo,updatedFileName,filePath);
								if(isUploaded) {
									sb.append("Uploaded the file "+pdfFileName+" by modifying the file name to "+ updatedFileName+"\r\n");
									destKey = customerID+"/"+"Manually_handled"+"/"+"Renamed_files"+"/"+pdfFileName;
									isMoved = moveFilesinS3(bucketName, dupFileKey, destKey);
									if(isMoved) {
										sb.append("File is moved from duplicates to "+destKey+"\r\n");
										isDeleted = deleteFileinS3(bucketName, dupFileKey);
										if(isDeleted) {
											sb.append("File is deleted from duplicates folder"+"\r\n");

										}else {
											sb.append("Failed to delete file from "+"\r\n");
										}
									}else {
										sb.append("Failed to move file from "+"\r\n");
									}
								}else {
									sb.append("Failed to uploaded the file "+ updatedFileName+"\r\n");
								}

							}

						}
					}


				}
			}finally {

				caseMasterFileDetails=null;
				pathDetails=null;
			}

		}
		return sb;
	}

	public static AmazonS3 connecttoAWS() {
		AmazonS3 s3 = null;
		Regions regions = Regions.fromName(ReadProperties.get(PropertyEnums.REGION));

		 try {
		 	credentials = new BasicAWSCredentials(EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.AWSACCESSKEY)), EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.AWSSECRETKEY)));
		 	s3 = AmazonS3ClientBuilder.standard().withCredentials(new AWSStaticCredentialsProvider(credentials)).withRegion(regions).build();
		 }catch(AmazonS3Exception ae) {
		 	throw new FrameworkException("Failed to connect AWS"+ae.toString());
		 }
//		try {
//         BasicSessionCredentials awsCreds = new BasicSessionCredentials(ReadProperties.get(PropertyEnums.AWSACCESSKEY),
//               ReadProperties.get(PropertyEnums.AWSSECRETKEY), 
//             ReadProperties.get(PropertyEnums.AWSSESSIONKEY));
//        s3 = AmazonS3ClientBuilder.standard()
//                              .withCredentials(new AWSStaticCredentialsProvider(awsCreds)).withRegion(regions)
//                             .build();
//       }catch(AmazonS3Exception ae) {
//        throw new FrameworkException("Failed to connect AWS"+ae.toString());
//       }
        return s3;
    }

	public static Map<Date, String> downloadFromS3(AmazonS3 s3,String bucketName,String bukcetKey) {

		Map<Date,String> duplicateemlname = new HashMap<Date, String>();
		@SuppressWarnings("deprecation")
		TransferManager xfer_mgr = new TransferManager(s3);
		File file = null;
		try
		{
			ObjectListing objectListing = s3.listObjects(new ListObjectsRequest()
					.withBucketName(bucketName)
					.withPrefix(bukcetKey));

			Iterator<S3ObjectSummary> localIterator = objectListing.getObjectSummaries().iterator(); 

			while (localIterator.hasNext()) 
			{
				S3ObjectSummary objectSummary = (S3ObjectSummary)localIterator.next();

				System.out.println(objectSummary.getKey());
				Date modifiedDate = objectSummary.getLastModified();
				String key=objectSummary.getKey();
				String[] keys = key.split("/");
				S3Object object = s3.getObject(new GetObjectRequest(bucketName, objectSummary.getKey()));
				InputStream reader = new BufferedInputStream(object.getObjectContent());
				String downloadFileName = keys[3];
				file = new File(System.getProperty("user.dir")+"\\"+"download"+"\\"+downloadFileName);
				OutputStream writer = new BufferedOutputStream(new FileOutputStream(file));
				int read = -1;
				while ((read = reader.read()) != -1) {
					writer.write(read);
				}
				writer.flush();
				writer.close();
				reader.close();
				duplicateemlname.put(modifiedDate, key);
			}
		}
		catch (AmazonServiceException e) {
			System.err.println(e.getMessage());
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		finally
		{
			xfer_mgr.shutdownNow();
		}	
		return duplicateemlname;
	}

	public static File s3Downalod(String bucket,String key,String fileName ) {
		
		File file = null;
		AmazonS3 s3 = connecttoAWS();
		try {
		S3Object object = s3.getObject(new GetObjectRequest(bucket, key));
		InputStream reader = new BufferedInputStream(object.getObjectContent());
		file = new File(System.getProperty("user.dir")+"\\"+"download"+"\\"+fileName);
		OutputStream writer = new BufferedOutputStream(new FileOutputStream(file));
		int read = -1;
		while ((read = reader.read()) != -1) {
			writer.write(read);
		}
		writer.flush();
		writer.close();
		reader.close();
		
	}catch (AmazonServiceException e) {
		System.err.println(e.getMessage());
	} catch (IOException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	}
		return file;
		
	}
	
	
	public static String renameFile(String filename) {
		String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
		String renamedFile;
		String fileNamePrefix;
		String fileNameSuffix;
		String renemaedFilePath;
		String fielPath = System.getProperty("user.dir")+"\\"+"download"+"\\"+filename;
		if(filename.contains(".pdf")) {
			fileNamePrefix = filename.substring(0, filename.lastIndexOf("."));
			fileNameSuffix = filename.substring(filename.lastIndexOf(".")+1, filename.length());
			renamedFile=fileNamePrefix+"_"+timeStamp+"."+fileNameSuffix;
			renemaedFilePath = System.getProperty("user.dir")+"\\"+"download"+"\\"+renamedFile;
		}else {
			renamedFile=filename+"_"+timeStamp;
			renemaedFilePath = System.getProperty("user.dir")+"\\"+"download"+"\\"+renamedFile;
		}
		File file = new File(fielPath);
		File rename = new File(renemaedFilePath);
		file.renameTo(rename);
		return renamedFile;


	}

	public static boolean moveFilesinS3(String bucketName,String sourceKey,String destinationKey) {

		AmazonS3 s3=connecttoAWS();

		boolean isMoved = false;
		try{

			s3.copyObject(bucketName, sourceKey, bucketName, destinationKey);
			isMoved=true;
		}catch(AmazonServiceException ae) {
			ae.printStackTrace();
			FrameworkLogger.logInfo("Failed to move the file");
		}
		return isMoved;
	}
	
	
	public static boolean deleteFileinS3(String bucketName,String sourceKey) {

		boolean isDeleted = false;
		AmazonS3 s3=connecttoAWS();
		try{
			s3.deleteObject(bucketName, sourceKey);
			isDeleted=true;
		}catch(AmazonServiceException ae) {
			ae.printStackTrace();
			FrameworkLogger.logInfo("Failed to delete the file");
		}


		return isDeleted;
	}

	public static int getPDFPageCount(String filePath) {

		PdfReader document;
		int noPages = 0;
		try {
			document = new PdfReader(new FileInputStream(new File(filePath)));
			noPages = document.getNumberOfPages(); 
		} catch (IOException e) {

			e.printStackTrace();
		}   



		return noPages;
	}
	public static List<Map<String, String>> checkFilePresenceinCorruptedFolder(String bucketName, String customerID, String userID,String fielName, String filePath) {
		List<Map<String,String>> fileNames = new ArrayList<>();
		String corruptedFolder = ReadProperties.get(PropertyEnums.CORRUPTEDFOLDER);
		String prefix = customerID+"/"+corruptedFolder+"/"+userID+"/";

		AmazonS3 s3 = connecttoAWS();
		ListObjectsV2Request req = new ListObjectsV2Request().withBucketName(bucketName).withPrefix(prefix);
		ListObjectsV2Result result = s3.listObjectsV2(req);
		
		List<S3ObjectSummary> objects = result.getObjectSummaries();
		Map<String, String>  s3docdetails = null;
		for (S3ObjectSummary os : objects) {
			s3docdetails = new TreeMap<>();
			Date lastModifiedDate = os.getLastModified();
			System.out.println("Last Date Modified is "+lastModifiedDate);
			int lastModifiedday= 	lastModifiedDate.getDay();
			int lastModifiedmonth = lastModifiedDate.getMonth();
			int lastModifiedyear= lastModifiedDate.getYear();

			Date currentDate = new Date();

			int currentday= 	currentDate.getDay();
			int currentmonth = currentDate.getMonth();
			int currentyear= currentDate.getYear();


			if(lastModifiedday==currentday&&lastModifiedmonth==currentmonth&&lastModifiedyear==currentyear)
			{
				String key = os.getKey().toString();
				String[] keyDetails = key.split("/");
				if(keyDetails.length==4) {
					s3docdetails.put("filename", keyDetails[3]);
					s3docdetails.put("modifieddate",lastModifiedDate.toString());
					fileNames.add(s3docdetails);
				}
			}
		}
		return fileNames;
}
	
	public static boolean s3EMLIngestion(String bucketName , String customerID,String userID,String filename,String inputFilePath) {

		boolean isUploaded =false;
		String inputFolder = ReadProperties.get(PropertyEnums.INPUTFOLDERNAME);
		String emlIngest = ReadProperties.get(PropertyEnums.EMLSNS);
		String prefix = emlIngest+"/"+ customerID+"/"+inputFolder+"/"+userID+"/"+filename;
		
		String filePath = inputFilePath+"//"+filename;
		File f = new File(filePath);
		AmazonS3 s3 = connecttoAWS();
		TransferManager xfer_mgr = null;

		try {

			xfer_mgr = TransferManagerBuilder.standard().withS3Client(s3).build();
			Upload xfer = xfer_mgr.upload(bucketName, prefix, f);
			xfer.waitForCompletion();

			isUploaded=true;
			
		} catch (AmazonServiceException e) {
			// The call was transmitted successfully, but Amazon S3 couldn't process 
			// it, so it returned an error response.
			e.printStackTrace();
		} catch (SdkClientException e) {
			// Amazon S3 couldn't be contacted for a response, or the client
			// couldn't parse the response from Amazon S3.
			e.printStackTrace();
		} catch (AmazonClientException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}finally {
			xfer_mgr.shutdownNow();
		}
		
		return isUploaded;
	}
	
	public static void deleteFromS3emlIngestion(String bucketName , String customerID,String userID,String filename,String inputFilePathString , String inputFolder) {

		
		
		String emlIngest = ReadProperties.get(PropertyEnums.EMLSNS);
		String prefix = emlIngest+"/"+ customerID+"/"+inputFolder+"/"+userID+"/"+filename;
		String filePath = inputFilePathString+"//"+filename;
		File f = new File(filePath);
		AmazonS3 s3 = connecttoAWS();
		s3.deleteObject(bucketName, prefix);
		
	}
	
	public static List<Map<String, String>> getInputFoldersunderInputFiles(String bucketName, String customerID) {
		List<Map<String,String>> folders = new ArrayList<>();
		String inputFolder = ReadProperties.get(PropertyEnums.INPUTFOLDERNAME);
		String prefix = "autoIngest/"+customerID+"/"+inputFolder+"/";
		
		AmazonS3 s3 = connecttoAWS();
		ListObjectsV2Request req = new ListObjectsV2Request().withBucketName(bucketName).withPrefix(prefix);
		ListObjectsV2Result result = s3.listObjectsV2(req);
		
		List<S3ObjectSummary> objects = result.getObjectSummaries();
		Map<String, String>  s3docdetails = null;
		for (S3ObjectSummary os : objects) {
			s3docdetails = new TreeMap<>();

				String key = os.getKey().toString();
				String[] keyDetails = key.split("/");
				if(keyDetails.length==4) {
					s3docdetails.put("folderName", keyDetails[3]);
					folders.add(s3docdetails);
			}
		}
		return folders;
	}
	
	
	public static boolean S3FileMoveToDestinationFolder(String bucketName , String customerID,String userID,String filename,String inputFilePath, String destFilePath) {

		boolean isFileMoved = false;
		AmazonS3 s3 = S3Service.connecttoAWS();
		ObjectListing listing;
		String inputFileNamePath = inputFilePath +filename;
		String destFileNamePath = destFilePath + "/" +filename;
		listing = s3.listObjects(bucketName, destFileNamePath);
		if (listing.getObjectSummaries().isEmpty()) {
				ExtentLogger.fail("The file " + filename + " did not move to Processced folder " + destFilePath);
				isFileMoved = false;
			} else {
				FrameworkLogger.logInfo("The file " + filename + " Moved to the Input file Processed Folder " + destFilePath);
				ExtentLogger.pass("The file " + filename + " Moved to the Input file Processed Folder " + destFilePath);
				isFileMoved = true;
			}
		
		return isFileMoved;
	}
	public static boolean uploadtoS3withoutPrefix(String bucketName , String customerID,String userID,String filename,String inputFilePath) {

		boolean isUploaded =false;
		String inputFolder = ReadProperties.get(PropertyEnums.INPUTFOLDERNAME);
		String prefix = customerID+"/"+inputFolder+"/"+userID+"/"+filename;
		String filePath = inputFilePath+"//"+filename;
		File f = new File(filePath);
		AmazonS3 s3 = connecttoAWS();
		TransferManager xfer_mgr = null;

		try {

			xfer_mgr = TransferManagerBuilder.standard().withS3Client(s3).build();
			Upload xfer = xfer_mgr.upload(bucketName, prefix, f);
			xfer.waitForCompletion();
			
			isUploaded=true;
			
		} catch (AmazonServiceException e) {
			// The call was transmitted successfully, but Amazon S3 couldn't process 
			// it, so it returned an error response.
			e.printStackTrace();
		} catch (SdkClientException e) {
			// Amazon S3 couldn't be contacted for a response, or the client
			// couldn't parse the response from Amazon S3.
			e.printStackTrace();
		} catch (AmazonClientException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}finally {
			xfer_mgr.shutdownNow();
		}
		
		return isUploaded;
	}
	public static boolean isFilePresent(String bucketName , String outputFilePath, String fileName) {
		boolean isFilePresent = false;
		AmazonS3 s3 = connecttoAWS();
		try {
			ListObjectsV2Request req = new ListObjectsV2Request().withBucketName(bucketName).withPrefix(outputFilePath);
			ListObjectsV2Result result = s3.listObjectsV2(req);
			List<S3ObjectSummary> objects = result.getObjectSummaries();
			for (S3ObjectSummary os : objects) {
				if(os.getKey().contains(fileName)) {
					System.out.println("Key value is "+os.getKey());
					isFilePresent = true;
				}	
			}
		}catch (AmazonServiceException e) {
			// The call was transmitted successfully, but Amazon S3 couldn't process 
			// it, so it returned an error response.
			e.printStackTrace();
		} catch (SdkClientException e) {
			// Amazon S3 couldn't be contacted for a response, or the client
			// couldn't parse the response from Amazon S3.
			e.printStackTrace();
		} catch (AmazonClientException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
		return isFilePresent;
	}
	
	public static List<Map<String, String>> getS3OutputFiles(String customerID,String caseID) //"135/Input_Files/"
	{
		List<Map<String,String>> fileNames = new ArrayList<>();

//			String prefix = qm.getCustomerId()+"/"+alertConfig.getInputFolder()+"/"+qm.getUserId()+"/";
		String bucketName=ReadProperties.get(PropertyEnums.BUCKETNAME);
		String userID = ReadProperties.get(PropertyEnums.USERID);
		String outPutputFolder = ReadProperties.get(PropertyEnums.OUTPUTFOLDERNAME);
		String extractOutput = ReadProperties.get(PropertyEnums.OUTPUT);
		String prefix = customerID+"/"+outPutputFolder+"/"+extractOutput+"/";


		AmazonS3 s3 = connecttoAWS();
		ListObjectsV2Request req = new ListObjectsV2Request().withBucketName(bucketName).withPrefix(prefix);
		ListObjectsV2Result result = s3.listObjectsV2(req);
		
		List<S3ObjectSummary> objects = result.getObjectSummaries();
		Map<String, String>  s3docdetails = null;
		for (S3ObjectSummary os : objects) {
			s3docdetails = new TreeMap<>();
			Date lastModifiedDate = os.getLastModified();
			System.out.println("Last Date Modified is "+lastModifiedDate);
			int lastModifiedday= 	lastModifiedDate.getDay();
			int lastModifiedmonth = lastModifiedDate.getMonth();
			int lastModifiedyear= lastModifiedDate.getYear();

			Date currentDate = new Date();

			int currentday= 	currentDate.getDay();
			int currentmonth = currentDate.getMonth();
			int currentyear= currentDate.getYear();


			if(lastModifiedday==currentday&&lastModifiedmonth==currentmonth&&lastModifiedyear==currentyear)
			{
				String key = os.getKey().toString();
				String[] keyDetails = key.split("/");
				if(keyDetails.length==5) {
					s3docdetails.put("filename", keyDetails[3]);
					s3docdetails.put("modifieddate",lastModifiedDate.toString());
					fileNames.add(s3docdetails);
				}
			}
		}
		return fileNames;
	}
	
	public static boolean s3ZIPIngestion(String bucketName , String customerID,String userID,String filename,String inputFilePath) {

		boolean isUploaded =false;
		String inputFolder = ReadProperties.get(PropertyEnums.INPUTFOLDERNAME);
		String zipIngest = ReadProperties.get(PropertyEnums.ZIPSNS);
		String prefix = zipIngest+"/"+ customerID+"/"+inputFolder+"/"+userID+"/"+filename;
		
		String filePath = inputFilePath+"//"+filename;
		File f = new File(filePath);
		AmazonS3 s3 = connecttoAWS();
		TransferManager xfer_mgr = null;

		try {

			xfer_mgr = TransferManagerBuilder.standard().withS3Client(s3).build();
			Upload xfer = xfer_mgr.upload(bucketName, prefix, f);
			xfer.waitForCompletion();
			isUploaded=true;
			
		} catch (AmazonServiceException e) {
			// The call was transmitted successfully, but Amazon S3 couldn't process 
			// it, so it returned an error response.
			e.printStackTrace();
		} catch (SdkClientException e) {
			// Amazon S3 couldn't be contacted for a response, or the client
			// couldn't parse the response from Amazon S3.
			e.printStackTrace();
		} catch (AmazonClientException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}finally {
			xfer_mgr.shutdownNow();
		}
		
		return isUploaded;
	}
}


