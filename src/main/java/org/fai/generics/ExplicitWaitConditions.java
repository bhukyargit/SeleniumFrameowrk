package org.fai.generics;

import java.time.Duration;
import java.util.List;

import org.fai.constants.FrameworkConstants;
import org.fai.driver.DriverManager;
import org.fai.enums.ExplicitWaitExpextecConditions;
import org.fai.exceptions.FrameworkException;
import org.fai.reports.ExtentLogger;
import org.fai.reports.FrameworkLogger;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class ExplicitWaitConditions{

	private ExplicitWaitConditions() {}

	public static WebElement performExplicitWait(By by, ExplicitWaitExpextecConditions exConditions) {
		FrameworkLogger.logTrace("Start of performExplicitWait method");
		WebElement element=null;
		try {

			if(exConditions == ExplicitWaitExpextecConditions.VISIBILE)		{
				FrameworkLogger.logTrace("inside if expected condition is VISIBILE method");
				element = new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(FrameworkConstants.getExplicitWaitTime())).until(ExpectedConditions.visibilityOfElementLocated(by));	

			}else if(exConditions == ExplicitWaitExpextecConditions.CLICKABLE) {
				FrameworkLogger.logTrace("inside if expected condition is CLICKABLE method");
				element = new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(FrameworkConstants.getExplicitWaitTime())).until(ExpectedConditions.elementToBeClickable(by));	

			}else if (exConditions == ExplicitWaitExpextecConditions.PRESENSCE) {
				FrameworkLogger.logTrace("inside if expected condition is PRESENSCE method");
				element = new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(FrameworkConstants.getExplicitWaitTime())).until(ExpectedConditions.presenceOfElementLocated(by));	
			}else if (exConditions == ExplicitWaitExpextecConditions.NONE) {
				FrameworkLogger.logTrace("inside if expected condition is NONE method");
				element = DriverManager.getDriver().findElement(by);
			}else if(exConditions == ExplicitWaitExpextecConditions.ENABLED) {
				boolean isEnabled=false;
				element = DriverManager.getDriver().findElement(by);
				while(!isEnabled) {
					if(element.isEnabled());
					isEnabled=true;
				}
			}
		}catch(TimeoutException te) {
			ExtentLogger.fail("performExplicitWait "+by,true);
			DriverManager.getDriver().navigate().refresh();
			verifyandAcceptAlert();
			try {
				Thread.sleep(3000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			throw new FrameworkException("Element is not available even after waiting for "+FrameworkConstants.getExplicitWaitTime());
		}
		return element;
	}
	public static boolean invisbileOfElement(By by, ExplicitWaitExpextecConditions exConditions) {
		boolean result = false;

		FrameworkLogger.logTrace("inside if expected condition is Invisiblity method");
		try {

			result = new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(FrameworkConstants.getExplicitWaitTimeForFileStatus())).until(ExpectedConditions.invisibilityOfElementLocated(by));	

		}catch(TimeoutException te) {
			ExtentLogger.fail("invisbileOfElement "+by,true);
			DriverManager.getDriver().navigate().refresh();
			verifyandAcceptAlert();
			waitforReload();
			throw new FrameworkException("Element is not invisible even after waiting for "+FrameworkConstants.getExplicitWaitTimeForFileStatus()+" refreshed the page");
		}
		return result;
	}
	public static void waitWithWebElemt(WebElement el) {
		try {
			new WebDriverWait(DriverManager.getDriver(),Duration.ofSeconds(FrameworkConstants.getExplicitWaitTime())).until(ExpectedConditions.visibilityOf(el));
		}catch(TimeoutException te) {
			ExtentLogger.fail("Element "+el+" is not invisible",true);
			DriverManager.getDriver().navigate().refresh();
			verifyandAcceptAlert();
			waitforReload();
			throw new FrameworkException("Element is not available even after waiting for "+FrameworkConstants.getExplicitWaitTime());
		}

	}
	public static void webElementWaitWrapper(WebElement el, ExplicitWaitExpextecConditions e) {
		if(e.equals(ExplicitWaitExpextecConditions.VISIBILE)) {
			new WebDriverWait(DriverManager.getDriver(),Duration.ofSeconds(FrameworkConstants.getExplicitWaitTime())).until(ExpectedConditions.visibilityOf(el));
		}else if(e.equals(ExplicitWaitExpextecConditions.CLICKABLE)) {
			new WebDriverWait(DriverManager.getDriver(),Duration.ofSeconds(FrameworkConstants.getExplicitWaitTime())).until(ExpectedConditions.elementToBeClickable(el));
		}else if(e.equals(ExplicitWaitExpextecConditions.INVISIBLE)) {
			new WebDriverWait(DriverManager.getDriver(),Duration.ofSeconds(FrameworkConstants.getExplicitWaitTime())).until(ExpectedConditions.invisibilityOf(el));
		}
	}
	public static void waitforInvisiblity(By by) {
		try {
			new WebDriverWait(DriverManager.getDriver(),Duration.ofSeconds(FrameworkConstants.getExplicitWaitTimeForFileStatus())).until(ExpectedConditions.invisibilityOfElementLocated(by));
		}catch(TimeoutException te) {
			ExtentLogger.fail("Element "+by+" is not invisible",true);
			DriverManager.getDriver().navigate().refresh();
			verifyandAcceptAlert();
			waitforReload();
			throw new FrameworkException("Element is not available even after waiting for "+FrameworkConstants.getExplicitWaitTimeForFileStatus()+" secs");
		}
	}
	public static boolean waitFortextToPresent(By by,String text) {
		boolean isStatusChagned = false;
		try {
			new WebDriverWait(DriverManager.getDriver(),Duration.ofSeconds(FrameworkConstants.getExplicitWaitTimeForFileStatus())).until(ExpectedConditions.textToBe(by, text));
			isStatusChagned =true;
		}catch(TimeoutException te) {
			ExtentLogger.fail("Wait for text "+text+ ""+by+" is Failed",true);
			
			//throw new FrameworkException("Text is not changed to "+text+" even after waiting for "+FrameworkConstants.getExplicitWaitTimeForFileStatus());
		}
		return isStatusChagned;
	}
	
	public static void verifyandDismissAlert() {
		try {
			new WebDriverWait(DriverManager.getDriver(),Duration.ofSeconds(1)).until(ExpectedConditions.alertIsPresent());
			DriverManager.getDriver().switchTo().alert().dismiss();;
		}catch(TimeoutException te) {
			
			FrameworkLogger.logTrace("Alert is not presnt");
		}
	}
	
	public static void verifyandAcceptAlert() {
		try {
			new WebDriverWait(DriverManager.getDriver(),Duration.ofSeconds(1)).until(ExpectedConditions.alertIsPresent());
			DriverManager.getDriver().switchTo().alert().accept();
			
		}catch(TimeoutException te) {
			
			FrameworkLogger.logTrace("Alert is not presnt");
		}
	}
	

	protected static boolean waitforReload() {
		
		By pageloader = By.xpath("//div[contains(@class,'jrAGJF')]");
		By afterPageloader = By.xpath("//div[contains(@class,'grUEVs')]");
		List<WebElement> loader = DriverManager.getDriver().findElements(pageloader);
		boolean isPageReloaded =false;
		try {
			if(loader.size()>0) {
				ExplicitWaitConditions.invisbileOfElement(pageloader, null);
				isPageReloaded=true;

			}
		}catch(TimeoutException te) {
			ExtentLogger.fail("Wait for page reload is failed with Timedout exception",true);
//			DriverManager.getDriver().navigate().refresh();
//			acceptReload();
		}catch(FrameworkException fe) {
			ExtentLogger.fail("Wait for page reload is failed with Framework exception",true);
//			DriverManager.getDriver().navigate().refresh();
//			acceptReload();
		}
		ExplicitWaitConditions.performExplicitWait(afterPageloader, ExplicitWaitExpextecConditions.PRESENSCE);
		return isPageReloaded;
	}
}

