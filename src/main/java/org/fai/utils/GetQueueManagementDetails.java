package org.fai.utils;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.fai.constants.FrameworkConstants;

public class GetQueueManagementDetails {

	public static List<Map<String,String>> getQueueManagementDetails(){

		List<Map<String,String>> listQueues = new ArrayList<>();

		try(FileInputStream inputStream = new FileInputStream(FrameworkConstants.getExcelFilePath());
				XSSFWorkbook workbook=new XSSFWorkbook(inputStream);) {

			//Creating a Sheet object using the sheet Name
			XSSFSheet sheet=workbook.getSheet(FrameworkConstants.getQueueManagementDetailsSheetName());

			Map<String, String>  mapQueueDetails = null;

			int lastRowNum;
			int lastColunNum;

			lastRowNum = sheet.getLastRowNum();
			lastColunNum = sheet.getRow(0).getLastCellNum();
			
			for(int i=1;i<=lastRowNum;i++){
				mapQueueDetails = new LinkedHashMap<>();
				for(int j=0;j<lastColunNum;j++) {
					String key = sheet.getRow(0).getCell(j).getStringCellValue();
					String value = "no";
					CellType dtype = sheet.getRow(i).getCell(j).getCellType();
					switch(dtype)
                    {
                    case STRING:
                    	value = sheet.getRow(i).getCell(j).getStringCellValue();
                        break;
                          
                    case NUMERIC:
                    	value = String.valueOf(sheet.getRow(i).getCell(j).getNumericCellValue()); 
                        break;
                        
                    case BOOLEAN:
	                	value = String.valueOf(sheet.getRow(i).getCell(j).getBooleanCellValue()); 
	                    break;
                    }
					mapQueueDetails.put(key, value);
                	}
				listQueues.add(mapQueueDetails);
			}
		}catch(FileNotFoundException fe) {
			throw new RuntimeException("Excel file is not found");
		}catch(IOException ie) {
			throw new RuntimeException("Exception occured while reading the excel file");
		}
		return listQueues;	 
	}
}
