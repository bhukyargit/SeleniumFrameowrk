package org.fai.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;


public class PasswordExpiryUpdate {
	private static String TESTDATASHEET = "DATA";
	private static By userName = By.id("username");
	private static By password = By.id("password");
	private static By loginBtn = By.xpath("//input[@type='button' and @value ='Sign In']");
	private static By refreshBtn = By.xpath("//button[text()='Refresh']");
	private static By chngepwdmsg = By.xpath("//span[text()='You need to change your password to activate your account.']");
	private static By newpwdInput = By.xpath("//input[@id='password-new']");
	private static By cnfrmnewpwdInput = By.xpath("//input[@id='password-confirm']");
	private static By submitBtn = By.xpath("//input[@type='submit']");
	private static By btnContinue = By.xpath("//input[@type='button' and @value ='Continue']");
	private static By dashBoard_link = By.linkText("Dashboard");
	
	public static List<Map<String,String>> getUsersList(){

		List<Map<String,String>> listUsers = new ArrayList<>();

		try(FileInputStream inputStream = new FileInputStream(new File(System.getProperty("user.dir")).getParent() + "/QC-automation-execution/config/excel/RegressionUsersList.xlsx");
				XSSFWorkbook workbook=new XSSFWorkbook(inputStream);) {

			//Creating a Sheet object using the sheet Name
			XSSFSheet sheet=workbook.getSheet(TESTDATASHEET);

			Map<String, String>  mapUsersDetails = null;

			int lastRowNum;
			int lastColunNum;

			lastRowNum = sheet.getLastRowNum();
			lastColunNum = sheet.getRow(0).getLastCellNum();
			
			if(!(lastRowNum==0)) {
				for(int i=1;i<=lastRowNum;i++){
					mapUsersDetails = new LinkedHashMap<>();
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
						mapUsersDetails.put(key, value);
	                	}
					listUsers.add(mapUsersDetails);
				}
			}
		}catch(FileNotFoundException fe) {
			throw new RuntimeException("Excel file is not found");
		}catch(IOException ie) {
			throw new RuntimeException("Exception occured while reading the excel file");
		}
		return listUsers;	 
	}
	
	public static List<WebElement> waitAndFindElements(By by, int waitDuration,WebDriver driver) {
		
		List<WebElement> elements = null;
		try {
			for(int i =1;i<=waitDuration;i++) {
				
				elements = driver.findElements(by);
				if(elements.size()>0) {
					break;
				}
				Thread.sleep(1000);
				
			}
		}catch(InterruptedException ie) {
			ie.printStackTrace();
		}
		return elements;
	}
	
	public static void main(String args[]) {
		try {
			List<Map<String,String>> listUsers = getUsersList();
			
			List<String> completedUserList = new ArrayList<>();
			List<String> pendingUserList = new ArrayList<>();
			List<String> errorUserList = new ArrayList<>();
			
			for(Map<String,String> userList : listUsers) {
				
				String customer = userList.get("Customer");
				String email = userList.get("Email");
				String passWord = userList.get("Password");
				System.out.println(customer);
				System.out.println(email);
				System.out.println(passWord);
				
				System.setProperty("webdriver.chrome.driver",new File(System.getProperty("user.dir")).getParent() + "/QC-automation-execution/config/executables/chromedriver");
				
		    	ChromeDriver driver = new ChromeDriver();
		    	
		    	driver.get("https://extract-stage-frontend.foundationai.com/");
		    	driver.manage().window().maximize();
				
				List<WebElement> lis = waitAndFindElements(userName,100,driver);
				Wait<WebDriver> wait = new WebDriverWait(driver, Duration.ofSeconds(10));
				if(lis.size()>0) {
					driver.findElement(userName).click();
					driver.findElement(userName).clear();
					driver.findElement(userName).sendKeys(email);
					Thread.sleep(2000);
					driver.findElement(btnContinue).click();
					Thread.sleep(2000);
					driver.findElement(password).click();
					driver.findElement(password).clear();
					driver.findElement(password).sendKeys(passWord);
					driver.findElement(loginBtn).click();
					Thread.sleep(2000);
					
					
					List<WebElement> list = waitAndFindElements(dashBoard_link,10,driver); 
					if(list.size()>0) {
						System.out.println("No need for updating password");
						completedUserList.add(email);
					}else {
						System.out.println("Updating password for "+email);
						try {
							pendingUserList.add(email);
							wait.until(ExpectedConditions.visibilityOfElementLocated(chngepwdmsg));
							WebElement newpwdEle = driver.findElement(newpwdInput);
							newpwdEle.sendKeys(passWord);
							WebElement cnfrmNewpwdEle = driver.findElement(cnfrmnewpwdInput);
							cnfrmNewpwdEle.sendKeys(passWord);
							driver.findElement(submitBtn).click();
							
							
					        wait.until(ExpectedConditions.visibilityOfElementLocated(refreshBtn));
					        
					        Thread.sleep(5000);
					        
							System.out.println("Successfull update pwd for "+ email);
							
						}catch(Exception e) {
							errorUserList.add(email);
							e.printStackTrace();
						}
					}
				}
				driver.quit();	
			}
			
			System.out.println(completedUserList);
			System.out.println(pendingUserList);
			System.out.println(errorUserList);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
}

