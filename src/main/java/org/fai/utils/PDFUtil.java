package org.fai.utils;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

public class PDFUtil {
	public static boolean createPDFFile(String fileName, String testFilePath, String textToAddinPdf) {
		boolean isPdfCreated = false;   
		Document doc = new Document();  
		try  
		{   
			PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(testFilePath+fileName+".pdf"));  
			System.out.println("PDF created.");  
			doc.open();   
			doc.add(new Paragraph(textToAddinPdf));    
			doc.close();   
			writer.close();  
		}   
		catch (DocumentException e)  
		{  
			e.printStackTrace();  
		}   
		catch (FileNotFoundException e)  
		{  
			e.printStackTrace();  
		}   
		return isPdfCreated;
	}
}
