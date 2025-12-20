package org.fai.utils;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageTypeSpecifier;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.util.Units;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.stream.ImageOutputStream;
import java.io.InputStream;
import org.apache.pdfbox.tools.PDFText2HTML;
import org.apache.pdfbox.rendering.ImageType;


public class CreateFilesForNewCustomer {
	
	public static void main(String args[]) throws IOException, InvalidFormatException, InterruptedException {
		
		createCopyofPDFFiles("OnePageFile");
		createCopyofPDFFiles("TwoPageFile");
		createCopyofPDFFiles("FivePageFile");
		createDiffFormatFiles("PNG","OnePageFile");
		createDiffFormatFiles("JPG","OnePageFile");
		createDiffFormatFiles("JPEG","OnePageFile");
		createDiffFormatFiles("TIF","OnePageFile");
		createDiffFormatFiles("TIFF","OnePageFile");
		Thread.sleep(5000);
		createDiffFormatFiles("DOCX","FAI TEST_JPG.jpg");
		createDiffFormatFiles("DOC","FAI TEST_JPG.jpg");
		createDiffFormatFiles("HTML","OnePageFile.pdf");
		System.out.println("Done creating test files.");
	}
	
	public static void createCopyofPDFFiles(String fileName) throws IOException {
		
		
		List<String> filesNamesToCreate = new ArrayList<String>();
		
		switch(fileName){
		case "OnePageFile" : filesNamesToCreate = Arrays.asList("FAI_TEST_PDF","dropDwnCat_Alphabeticalorder_ManageDoc","verifyAutoAppliedTagsInExtractionScreen","verifySingleAndBatchFileUploadNC1","verifySingleAndBatchFileUploadNC2","verifyDocumentTypeDropDown","verifyManageDocCatDrpDwnValuesNC","verifyExtractedFieldsDocCatDrpDwnValuesNC","verifyTagsDrpDwnValuesNC","verifyTagsInDownstream","verifyFileInDownstream","verifyDefaultWorkFlowNC","verifyTaskCreationNC","verifyDownstreamFiles");
							 break;
							 
		case "TwoPageFile" : filesNamesToCreate = Arrays.asList("verifyChangeOfCategoryInManageDocs","verifyCategorisandRecommendationsHeading","verifyDocClassificationInDB","verifyDocTypeRecommendations","verifyExtractionFields","verifyFileUpload","verifyFileUpload2","verifyLogoOnNotification");
						     break;
						   
		case "FivePageFile" : filesNamesToCreate = Arrays.asList("verifyVertexMemoryNC");
						      break;
		default             : System.out.println("File name is not given");
							  break;
		
		}
		
		System.out.println(filesNamesToCreate.size());
		
		String home = System.getProperty("user.home");
		File sourcefile = new File(home+"/Downloads/" + fileName + ".pdf"); 
		
		for(String file : filesNamesToCreate) {
			File destinationFile=new File(home+"/Downloads/" + file +".pdf");
			copyFile(sourcefile,destinationFile);
		}
		
	}
	
	public static void createDiffFormatFiles(String format, String fileName) throws IOException, InvalidFormatException {
		
		
		List<String> filesNamesToCreate = new ArrayList<String>();
		
		switch(format){
		case "PNG" : filesNamesToCreate = Arrays.asList("FAI TEST_PNG");
					 break;
		case "JPG" : filesNamesToCreate = Arrays.asList("FAI TEST_JPG");
		 			 break;
		case "JPEG" : filesNamesToCreate = Arrays.asList("FAI_TEST_JPEG");
					  break;
		case "TIF" : filesNamesToCreate = Arrays.asList("FAI_TEST_TIF");
					 break;
		case "TIFF" : filesNamesToCreate = Arrays.asList("FAI_TEST_TIFF");
					  break;
		case "DOCX" : filesNamesToCreate = Arrays.asList("FAI_TEST_docx","mergeFilesWithSameorWithoutMatterID1","mergeFilesWithSameorWithoutMatterID2");
		  			  break;
		case "DOC" : filesNamesToCreate = Arrays.asList("FAI_TEST_doc");
		  			  break;
		case "HTML" : filesNamesToCreate = Arrays.asList("verify_AnyFileAutoingestionHTML");
		  			  break;
		default     : System.out.println("Format, File name are not given");
					  break;
		}
		if(format.equals("TIF") || format.equals("TIFF")) {
			for(String file: filesNamesToCreate) {
				PDFToTiffImage(format,fileName,file+"."+format.toLowerCase());
			 }
		}
		if(format.equals("PNG") || format.equals("JPG") || format.equals("JPEG")) {
			for(String file: filesNamesToCreate) {
				 PDFToImage(format,fileName,file+"."+format.toLowerCase());
			 }
		}
		
		if(format.equals("DOCX") || format.equals("DOC")) {
			for(String file: filesNamesToCreate) {
				 PDFToWord(format,fileName,file+"."+format.toLowerCase());
			 }
		}
		
		if(format.equals("HTML")) {
			for(String file: filesNamesToCreate) {
				PDFToHTML(format,fileName,file+"."+format.toLowerCase());
			 }
		}	
	}
	
	public static void copyFile(File sourceFile, File destFile) throws IOException {
	     if(!destFile.exists()) {
	      destFile.createNewFile();
	     }

	     FileChannel source = null;
	     FileChannel destination = null;
	     try {
	      RandomAccessFile randomAccessFile = new RandomAccessFile(sourceFile,"rw");
	      source = randomAccessFile.getChannel();
	      RandomAccessFile randomAccessFile2 = new RandomAccessFile(destFile,"rw");
	      destination = randomAccessFile2.getChannel();
	      
	      System.out.println(randomAccessFile);
	      System.out.println(randomAccessFile2);

	      long position = 0;
	      long count    = source.size();

	      source.transferTo(position, count, destination);
	     }catch(Exception e) {
	    	 e.printStackTrace();
	     }
	     finally {
	      if(source != null) {
	       source.close();
	      }
	      if(destination != null) {
	       destination.close();
	      }
	    }
	 }
	
	public static void PDFToImage(String format, String fileName, String fileNameToCreate) {
		
		System.setProperty("org.apache.commons.logging.Log", "org.apache.commons.logging.impl.NoOpLog");
		String home = System.getProperty("user.home");
		File sourcefile = new File(home+"/Downloads/" + fileName + ".pdf"); 
		
		try(PDDocument document = PDDocument.load(sourcefile)){
			PDFRenderer pdfRenderer = new PDFRenderer(document);
			for(int pg=0; pg < document.getNumberOfPages(); pg++) {
				BufferedImage image = pdfRenderer.renderImageWithDPI(pg, 300);
				ImageIO.write(image, format, new File(home+"/Downloads/"+fileNameToCreate));
			}
		}catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	
	public static void PDFToWord(String format, String fileName, String fileNameToCreate) throws InvalidFormatException, IOException {
		
		System.setProperty("org.apache.commons.logging.Log", "org.apache.commons.logging.impl.NoOpLog");
		String home = System.getProperty("user.home");
		File sourcefile = new File(home+"/Downloads/" + fileName);
		File destFile = new File(home+"/Downloads/" + fileNameToCreate);
		
		try {
			XWPFDocument document = new XWPFDocument(); 
			  
	        XWPFParagraph paragraph  = document.createParagraph(); 
	        XWPFRun run = paragraph.createRun(); 
	  
	        FileOutputStream fout = new FileOutputStream(destFile); 
	        FileInputStream imageData = new FileInputStream(sourcefile); 
	  
	        int imageType = XWPFDocument.PICTURE_TYPE_JPEG; 
	        String imageFileName = sourcefile.getName(); 
	  
	        int width = 450; 
	        int height = 400; 
	  
	        run.addPicture(imageData, imageType, imageFileName, 
	                       Units.toEMU(width), 
	                       Units.toEMU(height)); 
	        document.write(fout); 
	        fout.close(); 
	        document.close();
		}catch(Exception e) {
			e.printStackTrace();
		} 
	}
	
	public static void PDFToHTML(String format, String fileName, String fileNameToCreate) throws InvalidFormatException, IOException {
		
		System.setProperty("org.apache.commons.logging.Log", "org.apache.commons.logging.impl.NoOpLog");
		String home = System.getProperty("user.home");
		String sourcefile = home+"/Downloads/" + fileName;
		String destFile = home+"/Downloads/" + fileNameToCreate;
		
//		try (FileWriter writer = new FileWriter(destFile)){
//
//			writer.write("<html><body>");
//			writer.write("<img src='"+sourcefile+"' alt='Image'>");
//			writer.write("</body></html>");
//			
//		}catch(IOException e) {
//			e.printStackTrace();
//		}
		
	    try (FileWriter writer = new FileWriter(destFile)){
	        InputStream is = new FileInputStream(sourcefile);
	        PDDocument pdd = PDDocument.load(is); 
	        PDFText2HTML converter = new PDFText2HTML();
	        String html = converter.getText(pdd); 
	        writer.write(html);
	        pdd.close();
	        is.close();
	    } catch (IOException ioe) {
	        ioe.printStackTrace();
	    }
	}
	
	public static void PDFToTiffImage(String format, String fileName, String fileNameToCreate) {
		
		System.setProperty("org.apache.commons.logging.Log", "org.apache.commons.logging.impl.NoOpLog");
		String home = System.getProperty("user.home");
		File sourcefile = new File(home+"/Downloads/" + fileName + ".pdf"); 
		String destFile = home+"/Downloads/" + fileNameToCreate;
		try {
		PDDocument document = PDDocument.load(sourcefile);
        // save page caputres to file.
        File file = new File(destFile);
        ImageOutputStream ios = ImageIO.createImageOutputStream(file);
        ImageWriter writer = ImageIO.getImageWritersByFormatName("tiff").next();
        writer.setOutput(ios);
        PDFRenderer pdfRenderer = new PDFRenderer(document);
        ImageType imageType = ImageType.RGB;//This can we Gray,ARGB,Binary
        int pageCount = document.getNumberOfPages();

        BufferedImage[] images = new BufferedImage[pageCount];
        writer.setOutput(ios);
        ImageWriteParam params = writer.getDefaultWriteParam();
        params.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);

        // Compression: None, PackBits, ZLib, Deflate, LZW, JPEG and CCITT
        // variants allowed
        params.setCompressionType("LZW");
        writer.prepareWriteSequence(null);
        // System.out.println(document.getNumberOfPages());

        for (int page = 0; page < document.getNumberOfPages(); page++) {
            BufferedImage image = pdfRenderer.renderImageWithDPI(page,
                    Integer.parseInt("300"));
            images[page] = image;
            IIOMetadata metadata = writer.getDefaultImageMetadata(new ImageTypeSpecifier(image), params);
            writer.writeToSequence(new IIOImage(image, null, metadata), params);

        }
        // clean up resources
        ios.flush();
        ios.close();
        writer.dispose();
    } catch (Exception ex) {
        ex.printStackTrace();
    }
	}
}
