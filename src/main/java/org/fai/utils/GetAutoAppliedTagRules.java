package org.fai.utils;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.fai.constants.FrameworkConstants;

public class GetAutoAppliedTagRules {
	
	public static List<Map<String,String>> getAutoAppliedTagRules(){

		List<Map<String,String>> listTags = new ArrayList<>();

		try(FileInputStream inputStream = new FileInputStream(FrameworkConstants.getExcelFilePath());
				XSSFWorkbook workbook=new XSSFWorkbook(inputStream);) {

			//Creating a Sheet object using the sheet Name
			XSSFSheet sheet=workbook.getSheet(FrameworkConstants.getAutoAppliedTagRulesDetailsSheetName());

			Map<String, String>  mapTagsDetails = null;

			int lastRowNum;
			int lastColunNum;

			lastRowNum = sheet.getLastRowNum();
			lastColunNum = sheet.getRow(0).getLastCellNum();
			
			if(!(lastRowNum==0)) {
				for(int i=1;i<=lastRowNum;i++){
					mapTagsDetails = new LinkedHashMap<>();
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
						mapTagsDetails.put(key, value);
	                	}
					listTags.add(mapTagsDetails);
				}
			}
		}catch(FileNotFoundException fe) {
			throw new RuntimeException("Excel file is not found");
		}catch(IOException ie) {
			throw new RuntimeException("Exception occured while reading the excel file");
		}
		return listTags;	 
	}
}
