package org.fai.gdriveutils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.fai.reports.ExtentLogger;

import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;
import com.itextpdf.text.pdf.codec.Base64.OutputStream;

import io.opentelemetry.exporter.logging.SystemOutLogRecordExporter;

public class FindFilesByNameInGdrive {

	// com.google.api.services.drive.model.File
	private static final List<File> getGoogleFilesByName(String fileNameLike) throws IOException {

		Drive driveService = GoogleDriveUtils.getDriveService();

		String pageToken = null;
		List<File> list = new ArrayList<File>();

		String query = " name contains '" + fileNameLike + "' " //
				+ " and mimeType != 'application/vnd.google-apps.folder' ";

		do {
			FileList result = driveService.files().list().setQ(query).setSpaces("drive") //
					// Fields will be assigned values: id, name, createdTime, mimeType
					.setFields("nextPageToken, files(id, name, createdTime, mimeType,parents)")//
					.setPageToken(pageToken).execute();
			for (File file : result.getFiles()) {
				list.add(file);
			}
			pageToken = result.getNextPageToken();
		} while (pageToken != null);
		//
		return list;
	}

	public static boolean searchFileInGdrive(String fileName) throws IOException {
		
		boolean isFileFound= false;
		List<File> rootGoogleFolders = getGoogleFilesByName(fileName);
		for (File folder : rootGoogleFolders) {
			String lastModifiedDTTime = folder.getCreatedTime().toString();
			
			DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd"); 
			LocalDateTime now = LocalDateTime.now();
			String currentDate = dtf.format(now);
			if(lastModifiedDTTime.contains(currentDate)) {
				ExtentLogger.pass("File found with the name "+fileName);
				//System.out.println(dtf.format(now)); 
				//System.out.println("Mime Type: " + folder.getMimeType() + " --- Name: " + folder.getName() + "Last Modified "+lastModifiedDTTime);
				isFileFound=true;
			}
		}
		return isFileFound;
		
	}
	
	public static boolean searchFileAndCatInGdrive(String fileName,String catName) throws IOException {
		
		boolean isFileFound= false;
		List<File> rootGoogleFolders = getGoogleFilesByName(fileName);
		List<String> parentFolderIDs = new ArrayList<String>();
		List<String> parentFolderNames = new ArrayList<String>();
		for (File folder : rootGoogleFolders) {
			parentFolderIDs.add(folder.getParents().get(0));
		}
		parentFolderNames = GetFolderNameByID.GetGdriveFolderNameByID(parentFolderIDs.toString());
		if(parentFolderNames.contains(catName)) {
			ExtentLogger.pass("File is present in the "+catName+" folder");
			for (File folder : rootGoogleFolders) {
				String lastModifiedDTTime = folder.getCreatedTime().toString();
				DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd"); 
				LocalDateTime now = LocalDateTime.now();
				String currentDate = dtf.format(now);
				if(lastModifiedDTTime.contains(currentDate)) {
					//ExtentLogger.pass("File found with the name "+fileName);
					isFileFound=true;
				}
			}
		}
		return isFileFound;
		
	}
	
	public static boolean searchFileAndAttorneyInGdrive(String fileName, String catName,String attorneyFolderId) throws IOException {
		
		boolean isFileFound= false;
		List<File> rootGoogleFolders = GetSubFolders.getGoogleSubFolders(attorneyFolderId);
		for (File folder : rootGoogleFolders) {
			String folderName = folder.getName();
			String folderId = folder.getId();
			List<File> fileInFolders = GetFileNamesInFolders.GetFileNamesInGoogleFolders(folderId, folderName);
			for(File f : fileInFolders) {
				String lastModifiedDTTime = f.getCreatedTime().toString();
				DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd"); 
				LocalDateTime now = LocalDateTime.now();
				String currentDate = dtf.format(now);
				if(lastModifiedDTTime.contains(currentDate) && f.getName().contains(fileName) && folderName.equals(catName)) {
					ExtentLogger.pass("File found with the name "+fileName+ " in " + folderName + " folder");
					isFileFound=true;
					return isFileFound;
				}
			}
		}
		return isFileFound;		
	}
	
	public static String downloadFile(String fileName) throws IOException {
		Drive driveService = GoogleDriveUtils.getDriveService();
		boolean isFileFound = searchFileInGdrive(fileName);
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		String realFileId = null; 
		if(isFileFound) {
			List<File> rootGoogleFolders = getGoogleFilesByName(fileName);
			for (File folder : rootGoogleFolders) {
				String lastModifiedDTTime = folder.getCreatedTime().toString();
				DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd"); 
				LocalDateTime now = LocalDateTime.now();
				String currentDate = dtf.format(now);
				if(lastModifiedDTTime.contains(currentDate)) {
					ExtentLogger.pass("File found with the name "+fileName);
					realFileId = folder.getId();
					System.out.println(realFileId); 
				}
			}
		    try { 
			      driveService.files().get(realFileId)
			          .executeMediaAndDownloadTo(outputStream);
			
			      return outputStream.toString();
			    } catch (GoogleJsonResponseException e) {
			    	e.printStackTrace();
			    }
		}
		else {
			ExtentLogger.fail("File not found in Gdrive");
		}
		return outputStream.toString();
  }
	
//	public static void main(String[] args) throws IOException {
//		searchFileInGdrive("Doe-John-2019.12.18-QME Panel-FAI Test");
//		
//	}

}