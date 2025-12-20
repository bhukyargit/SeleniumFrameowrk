package org.fai.utils;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.fai.constants.FrameworkConstants;

public class GetTaxanomyDetails {


	public static List<Map<String,String>> getTaxDetails(){



		List<Map<String,String>> listTests = new ArrayList<>();

		try(FileInputStream inputStream = new FileInputStream(FrameworkConstants.getExcelFilePath());
				XSSFWorkbook workbook=new XSSFWorkbook(inputStream);) {

			//Creating a Sheet object using the sheet Name
			XSSFSheet sheet=workbook.getSheet(FrameworkConstants.getTaxonomyDetailsSheetName());

			Map<String, String>  mapTaxonomyDetails = null;

			int lastRowNum;
			int lastColunNum;

			lastRowNum = sheet.getLastRowNum();
			lastColunNum = sheet.getRow(0).getLastCellNum();
			for(int i=1;i<=lastRowNum;i++){
				mapTaxonomyDetails = new HashMap<>();
				for(int j=0;j<lastColunNum;j++) {
					String key = sheet.getRow(0).getCell(j).getStringCellValue();
					String value = sheet.getRow(i).getCell(j).getStringCellValue();
					//System.out.println(key+value);
					mapTaxonomyDetails.put(key, value);
				}
				listTests.add(mapTaxonomyDetails);
			}

		}catch(FileNotFoundException fe) {
			throw new RuntimeException("Excel file is not found");
		}catch(IOException ie) {
			throw new RuntimeException("Exception occured while reading the excel file");
		}catch(NullPointerException ie) {
			throw new RuntimeException("Exception occured because the return value of \"org.apache.poi.xssf.usermodel.XSSFRow.getCell(int)\" is null");
		}
		
		return listTests;	 
	}

	public static List<Map<String,String>> getCatandSubCatDetails(){



		List<Map<String,String>> listTests = new ArrayList<>();

		try(FileInputStream inputStream = new FileInputStream(FrameworkConstants.getExcelFilePath());
				XSSFWorkbook workbook=new XSSFWorkbook(inputStream);) {

			//Creating a Sheet object using the sheet Name
			XSSFSheet sheet=workbook.getSheet(FrameworkConstants.getTaxonomyDetailsSheetName());

			Map<String, String>  mapTaxonomyDetails = null;

			int lastRowNum;
			int lastColunNum;

			lastRowNum = sheet.getLastRowNum();
			lastColunNum = 2;

			for(int i=1;i<=lastRowNum;i++){
				mapTaxonomyDetails = new HashMap<>();
				for(int j=0;j<lastColunNum;j++) {
					String key = sheet.getRow(0).getCell(j).getStringCellValue();
					String value = sheet.getRow(i).getCell(j).getStringCellValue();
					mapTaxonomyDetails.put(key, value);

				}
				listTests.add(mapTaxonomyDetails);
			}

		}catch(FileNotFoundException fe) {
			throw new RuntimeException("Excel file is not found");
		}catch(IOException ie) {
			throw new RuntimeException("Exception occured while reading the excel file");
		}
		return listTests;	 
	}
	
	public static List<Map<String,String>> getFieldsExtractionDetails(){



		List<Map<String,String>> listTests = new ArrayList<>();

		try(FileInputStream inputStream = new FileInputStream(FrameworkConstants.getExcelFilePath());
				XSSFWorkbook workbook=new XSSFWorkbook(inputStream);) {

			//Creating a Sheet object using the sheet Name
			XSSFSheet sheet=workbook.getSheet(FrameworkConstants.getTaxonomyDetailsSheetName());

			Map<String, String>  mapTaxonomyDetails = null;

			int lastRowNum;
			int lastColunNum;

			lastRowNum = sheet.getLastRowNum();
			lastColunNum = 2;

			for(int i=1;i<=lastRowNum;i++){
				mapTaxonomyDetails = new HashMap<>();
				for(int j=0;j<lastColunNum;j++) {
					String key = sheet.getRow(0).getCell(j).getStringCellValue();
					String value = sheet.getRow(i).getCell(j).getStringCellValue();
					mapTaxonomyDetails.put(key, value);

				}
				listTests.add(mapTaxonomyDetails);
			}

		}catch(FileNotFoundException fe) {
			throw new RuntimeException("Excel file is not found");
		}catch(IOException ie) {
			throw new RuntimeException("Exception occured while reading the excel file");
		}
		return listTests;	 
	}
	
	public static List<Map<String,String>> getDefaultWorkFlow(){



		List<Map<String,String>> listTests = new ArrayList<>();

		try(FileInputStream inputStream = new FileInputStream(FrameworkConstants.getExcelFilePath());
				XSSFWorkbook workbook=new XSSFWorkbook(inputStream);) {

			//Creating a Sheet object using the sheet Name
			XSSFSheet sheet=workbook.getSheet(FrameworkConstants.getDefaultWorkFlow());

			Map<String, String>  mapDWDetails = null;

			int lastRowNum;
			int lastColunNum;

			lastRowNum = sheet.getLastRowNum();
			lastColunNum = sheet.getRow(0).getLastCellNum();

			for(int i=1;i<=lastRowNum;i++){
				mapDWDetails = new HashMap<>();
				for(int j=0;j<lastColunNum;j++) {
					String key = sheet.getRow(0).getCell(j).getStringCellValue();
					String value = sheet.getRow(i).getCell(j).getStringCellValue();
					mapDWDetails.put(key, value);

				}
				listTests.add(mapDWDetails);
			}

		}catch(FileNotFoundException fe) {
			throw new RuntimeException("Excel file is not found");
		}catch(IOException ie) {
			throw new RuntimeException("Exception occured while reading the excel file");
		}
		return listTests;	 
	}
	
	public static List<Map<String,String>> getDownstreamApiConfig(){



		List<Map<String,String>> listTests = new ArrayList<>();

		try(FileInputStream inputStream = new FileInputStream(FrameworkConstants.getExcelFilePath());
				XSSFWorkbook workbook=new XSSFWorkbook(inputStream);) {

			//Creating a Sheet object using the sheet Name
			XSSFSheet sheet=workbook.getSheet(FrameworkConstants.getApiConfig());

			Map<String, String>  mapDWDetails = null;

			int lastRowNum;
			int lastColunNum;

			lastRowNum = sheet.getLastRowNum();
			lastColunNum = 3;

			for(int i=1;i<=lastRowNum;i++){
				mapDWDetails = new HashMap<>();
				for(int j=0;j<lastColunNum;j++) {
					String key = sheet.getRow(0).getCell(j).getStringCellValue();
					String value = sheet.getRow(i).getCell(j).getStringCellValue();
					mapDWDetails.put(key, value);

				}
				listTests.add(mapDWDetails);
			}

		}catch(FileNotFoundException fe) {
			throw new RuntimeException("Excel file is not found");
		}catch(IOException ie) {
			throw new RuntimeException("Exception occured while reading the excel file");
		}
		return listTests;	 
	}
	
	public static List<Map<String,String>> getQueueLevelTaxDetails(String queueName){

		List<Map<String,String>> listTaxDetails = new ArrayList<>();

		try(FileInputStream inputStream = new FileInputStream(FrameworkConstants.getExcelFilePath());
				XSSFWorkbook workbook=new XSSFWorkbook(inputStream);) {

			//Creating a Sheet object using the sheet Name
			XSSFSheet sheet=workbook.getSheet(FrameworkConstants.getTaxonomyDetailsSheetName()+"-"+queueName);

			Map<String, String>  mapTaxonomyDetails = null;

			int lastRowNum;
			int lastColunNum;

			lastRowNum = sheet.getLastRowNum();
			lastColunNum = sheet.getRow(0).getLastCellNum();
			for(int i=1;i<=lastRowNum;i++){
				mapTaxonomyDetails = new HashMap<>();
				for(int j=0;j<lastColunNum;j++) {
					String key = sheet.getRow(0).getCell(j).getStringCellValue();
					String value = sheet.getRow(i).getCell(j).getStringCellValue();
					mapTaxonomyDetails.put(key, value);
				}
				listTaxDetails.add(mapTaxonomyDetails);
			}

		}catch(FileNotFoundException fe) {
			throw new RuntimeException("Excel file is not found");
		}catch(IOException ie) {
			throw new RuntimeException("Exception occured while reading the excel file");
		}
		return listTaxDetails;	 
	}
	public static List<Map<String,String>> getAllFieldsInTaxonomy(){



		List<Map<String,String>> listTests = new ArrayList<>();

		try(FileInputStream inputStream = new FileInputStream(FrameworkConstants.getExcelFilePath());
				XSSFWorkbook workbook=new XSSFWorkbook(inputStream);) {

			//Creating a Sheet object using the sheet Name
			XSSFSheet sheet=workbook.getSheet(FrameworkConstants.getTaxonomyDetailsSheetName());

			Map<String, String>  mapTaxonomyDetails = null;

			int lastRowNum;
			int lastColunNum;

			lastRowNum = sheet.getLastRowNum();
			lastColunNum = 9;

			for(int i=1;i<=lastRowNum;i++){
				mapTaxonomyDetails = new HashMap<>();
				for(int j=0;j<lastColunNum;j++) {
					try {
					String key = sheet.getRow(0).getCell(j).getStringCellValue();
					//System.out.println("Key "+key);
					
					String value = sheet.getRow(i).getCell(j).getStringCellValue();
					//System.out.println("Value "+value);
					
					mapTaxonomyDetails.put(key, value);
					}catch(java.lang.NullPointerException ne) {
//						System.out.println("value of j "+j);
						ne.printStackTrace();
					}
				}
				listTests.add(mapTaxonomyDetails);
			}

		}catch(FileNotFoundException fe) {
			throw new RuntimeException("Excel file is not found");
		}catch(IOException ie) {
			throw new RuntimeException("Exception occured while reading the excel file");
		}
		return listTests;	 
	}
	
	public static List<Map<String,String>> get(){



		List<Map<String,String>> listTests = new ArrayList<>();

		try(FileInputStream inputStream = new FileInputStream(FrameworkConstants.getExcelFilePath());
				XSSFWorkbook workbook=new XSSFWorkbook(inputStream);) {

			//Creating a Sheet object using the sheet Name
			XSSFSheet sheet=workbook.getSheet(FrameworkConstants.getDefaultWorkFlow());

			Map<String, String>  mapDWDetails = null;

			int lastRowNum;
			int lastColunNum;

			lastRowNum = sheet.getLastRowNum();
			lastColunNum = 5;

			for(int i=1;i<=lastRowNum;i++){
				mapDWDetails = new HashMap<>();
				for(int j=0;j<lastColunNum;j++) {
					String key = sheet.getRow(0).getCell(j).getStringCellValue();
					String value = sheet.getRow(i).getCell(j).getStringCellValue();
					mapDWDetails.put(key, value);

				}
				listTests.add(mapDWDetails);
			}

		}catch(FileNotFoundException fe) {
			throw new RuntimeException("Excel file is not found");
		}catch(IOException ie) {
			throw new RuntimeException("Exception occured while reading the excel file");
		}
		return listTests;	 
	}
	
	public static List<Map<String,String>> getAutoTagsByCaseType(){



		List<Map<String,String>> listTests = new ArrayList<>();

		try(FileInputStream inputStream = new FileInputStream(FrameworkConstants.getExcelFilePath());
				XSSFWorkbook workbook=new XSSFWorkbook(inputStream);) {

			//Creating a Sheet object using the sheet Name
			XSSFSheet sheet=workbook.getSheet(FrameworkConstants.getAutoTagsByCaseType());

			Map<String, String>  mapTaxonomyDetails = null;

			int lastRowNum;
			int lastColunNum;

			lastRowNum = sheet.getLastRowNum();
			lastColunNum = 9;

			for(int i=1;i<=lastRowNum;i++){
				mapTaxonomyDetails = new HashMap<>();
				for(int j=0;j<lastColunNum;j++) {
					try {
					String key = sheet.getRow(0).getCell(j).getStringCellValue();
//					System.out.println("Key "+key);
					
					String value = sheet.getRow(i).getCell(j).getStringCellValue();
//					System.out.println("Value "+value);
					
					mapTaxonomyDetails.put(key, value);
					}catch(java.lang.NullPointerException ne) {
//						System.out.println("value of j "+j);
						ne.printStackTrace();
					}
				}
				listTests.add(mapTaxonomyDetails);
			}

		}catch(FileNotFoundException fe) {
			throw new RuntimeException("Excel file is not found");
		}catch(IOException ie) {
			throw new RuntimeException("Exception occured while reading the excel file");
		}
		return listTests;	 
	}
}