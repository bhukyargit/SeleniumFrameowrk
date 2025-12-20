package org.fai.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import org.fai.constants.FrameworkConstants;
import org.fai.reports.ExtentLogger;

import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.parser.PdfTextExtractor;

public class ZipUtil {

	
	public static boolean unzipFile(String fileName,String expString) {
		String[] fileNames = expString.replaceAll("\\[|\\]", "").split(",");
		ZipInputStream zis = null;
		ZipEntry zipEntry;
	String fileNameFromZip;
		boolean isFileContains = false;
		String zipPath = System.getProperty("user.home")+ "\\Downloads";
		String zipFilePath = zipPath +"\\"+fileName;
		boolean isExists = false;
		while(!isExists) {
			File f = new File(zipFilePath);
			if(f.exists() && !f.isDirectory()) { 
				isExists=true;
			}
		}
		if(isExists) {
		try {
        zis = new ZipInputStream(new FileInputStream(zipFilePath));
        zipEntry = zis.getNextEntry();
        
        while (zipEntry != null) {
        	fileNameFromZip=zipEntry.getName();
        	for(int i =0 ;i<fileNames.length;i++) {
        	if(fileNameFromZip.contains(fileNames[i]))
        		isFileContains = true;
        		
          zipEntry = zis.getNextEntry();
        }
        }
        
		}catch(IOException io) {
			
		}finally {
			try {
				zis.closeEntry();
				zis.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
	        
		}
		}else {
			ExtentLogger.fail("File is not found");
		}
        return isFileContains;
	}
	
	public static boolean verifyUnzip(String fileName) {
		ZipInputStream zis = null;
		ZipEntry zipEntry;
		String fileNameFromZip;
		boolean isUnarchived = false;
		String zipPath = System.getProperty("user.home")+ "\\Downloads";
		String zipFilePath = zipPath +"\\"+fileName;
		try {
        zis = new ZipInputStream(new FileInputStream(zipFilePath));
        zipEntry = zis.getNextEntry();
        
        while (zipEntry != null) {
        	fileNameFromZip=zipEntry.getName();
        	isUnarchived = true;
        		
          zipEntry = zis.getNextEntry();
        }
        
        
		}catch(IOException io) {
			
		}finally {
			try {
				zis.closeEntry();
				zis.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
	        
		}
        return isUnarchived;
	}
	
	public static boolean verifyDownloadedzipFile(String fileName) {
		ZipInputStream zis = null;
		ZipEntry zipEntry;
		String fileNameFromZip;
		boolean isFileContains = false;
		String zipPath = System.getProperty("user.home")+ "\\Downloads";
		String zipFilePath = zipPath +"\\"+fileName;
		try {
        zis = new ZipInputStream(new FileInputStream(zipFilePath));
        zipEntry = zis.getNextEntry();
        int count;
        while (zipEntry != null) {
        	isFileContains = true;
        	zipEntry = zis.getNextEntry();
        }
        
		}catch(IOException io) {
			isFileContains = false;
		}finally {
			try {
				zis.closeEntry();
				zis.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
	        
		}
        return isFileContains;
	}
	
	public static boolean verifyDownloadedPDFFile(String fileName) {
		boolean isFileContains = false;
		String pdfFilePath = System.getProperty("user.home")+ "\\Downloads";
		 File dir = new File(pdfFilePath);
		  File[] dirContents = dir.listFiles();

		  for (int i = 0; i < dirContents.length; i++) {
			  System.out.println(dirContents[i].getName());
		      if (dirContents[i].getName().equals(fileName)) {
		          dirContents[i].delete();
		    	  isFileContains = true;
		      }
		  }
	 return isFileContains;
	}
	
	public static boolean verifyDownloadedPDFLastPage(String fileName,String content) throws IOException {
		boolean is_email_body_as_last_page = false;
		String pdfFilePath = System.getProperty("user.home")+ "\\Downloads";
		String pdfFile = System.getProperty("user.home")+ "\\Downloads\\fileName.pdf";
		 File dir = new File(pdfFilePath);
		  File[] dirContents = dir.listFiles();

		  for (int i = 0; i < dirContents.length; i++) {
			  System.out.println(dirContents[i].getName());
		      if (dirContents[i].getName().equals(fileName)) {
		          dirContents[i].delete();
		    	  
		    	  	PdfReader reader = new PdfReader(pdfFile);

		    	  	int pages = reader.getNumberOfPages();
		    	    StringBuilder text = new StringBuilder();
		    	    String lastPageText = text.append(PdfTextExtractor.getTextFromPage(reader, pages)).toString();
		    	    reader.close();
		    	    
		          if(lastPageText.contains(content))
		        	  is_email_body_as_last_page = true;
		      }
		  }
	 return is_email_body_as_last_page;
	}
	
	public static boolean verifyDownloadedPDFFirstPage(String fileName,String content) throws IOException {
		boolean is_email_body_as_last_page = false;
		String pdfFilePath = System.getProperty("user.home")+ "\\Downloads";
		String pdfFile = System.getProperty("user.home")+ "\\Downloads\\fileName.pdf";
		 File dir = new File(pdfFilePath);
		  File[] dirContents = dir.listFiles();

		  for (int i = 0; i < dirContents.length; i++) {
			  System.out.println(dirContents[i].getName());
		      if (dirContents[i].getName().equals(fileName)) {
		          dirContents[i].delete();
		    	  
		    	  	PdfReader reader = new PdfReader(pdfFile);

		    	  	int pages = reader.getNumberOfPages();
		    	    StringBuilder text = new StringBuilder();
		    	    String lastPageText = text.append(PdfTextExtractor.getTextFromPage(reader, 1)).toString();
		    	    reader.close();
		    	    
		          if(lastPageText.contains(content))
		        	  is_email_body_as_last_page = true;
		      }
		  }
	 return is_email_body_as_last_page;
	}
	
	public static boolean createZipFile(String fileName, String zipFileName) {
		boolean isZipCreated = false;
		String pdfFilePath = FrameworkConstants.getUploadFilePath()+fileName;
		String zipFilePath = FrameworkConstants.getUploadFilePath()+zipFileName;
		try (
			FileOutputStream fos = new FileOutputStream(zipFilePath);
			ZipOutputStream zos = new ZipOutputStream(fos);
			FileInputStream fis = new FileInputStream(pdfFilePath)
			){
				ZipEntry zipEntry = new ZipEntry(fileName);
				zos.putNextEntry(zipEntry);
				
				byte[] buffer = new byte[1024];
				int length;
				
				while((length = fis.read(buffer)) >= 0) {
					zos.write(buffer,0,length);
				}
				zos.closeEntry();
				isZipCreated=true;
			}
		catch (IOException ie) {
			ie.printStackTrace();
		}
		return isZipCreated;
	}
}


