package org.fai.reports;

import org.fai.enums.PropertyEnums;
import org.fai.utils.ReadProperties;
import org.fai.utils.ScreenshotUtils;
import org.openqa.selenium.WebDriver;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.MarkupHelper;

public final class ExtentLogger {

	public static void pass(String logMessage) {
		
		FrameworkLogger.logTrace("inside pass method of ExtentLogger");
		ExtentTest extentTest;
		try {
		extentTest=ReportManager.getExtentTest();
		extentTest.pass(logMessage);
		}catch (NullPointerException ne) {
			FrameworkLogger.logInfo("");
		}
	}

	public static void fail(String logMessage) {
		FrameworkLogger.logTrace("inside fail method of ExtentLogger");
		ExtentTest extentTest;
		try {
		extentTest=ReportManager.getExtentTest();
		extentTest.fail(logMessage);
		}finally {
		//	extentTest=null;
		}
	}

	public static void skip(String logMessage) {
		FrameworkLogger.logTrace("inside skip method of ExtentLogger");
		
		ExtentTest extentTest;
		try {
		extentTest=ReportManager.getExtentTest();
		extentTest.skip(logMessage);
		}finally {
			//extentTest=null;
		}
	}
	
	public static void pass(String logMessage, boolean isScreenShotReruired)  {
		if(ReadProperties.get(PropertyEnums.PASSEDCASESSCREENSHOT).equals("yes")&& isScreenShotReruired) {
			ExtentTest extentTest;
		
			extentTest=ReportManager.getExtentTest();
			extentTest.pass(logMessage, MediaEntityBuilder.createScreenCaptureFromBase64String(ScreenshotUtils.getBase64Image()).build());
					
		}else {
			pass(logMessage);
		}
	}
	
	public static void fail(String logMessage,boolean isScreenShotReruired)  {
		if(ReadProperties.get(PropertyEnums.FAILEDCASESSCREENSHOT).equals("yes")&& isScreenShotReruired) {
			ExtentTest extentTest;
			extentTest=ReportManager.getExtentTest();
			extentTest.fail(logMessage, MediaEntityBuilder.createScreenCaptureFromBase64String(ScreenshotUtils.getBase64Image()).build());
		
		}else {
			fail(logMessage);
		}
	}
	
	public static void fail(String logMessage,boolean isScreenShotReruired,String driverType)  {
		if(ReadProperties.get(PropertyEnums.FAILEDCASESSCREENSHOT).equals("yes")&& isScreenShotReruired) {
			ExtentTest extentTest;
		
				extentTest=ReportManager.getExtentTest();
			
				extentTest.fail(logMessage, MediaEntityBuilder.createScreenCaptureFromBase64String(ScreenshotUtils.getBase64Image(driverType)).build());
			
		}else {
			fail(logMessage);
		}
	}
	
	public static void skip(WebDriver driver,String logMessage,boolean isScreenShotReruired) {
		if(ReadProperties.get(PropertyEnums.SKIPPEDCASESSCREENSHOT).equals("yes")&& isScreenShotReruired) {ExtentTest extentTest;
		
	
			extentTest=ReportManager.getExtentTest();
			
			extentTest.skip(logMessage, MediaEntityBuilder.createScreenCaptureFromBase64String(ScreenshotUtils.getBase64Image()).build());
		
		}else {
			skip(logMessage);
		}
	}
	
	public static void addLabel(String timestamp) {
		ExtentTest extentTest=ReportManager.getExtentTest();
		extentTest.info(MarkupHelper.createLabel(timestamp, ExtentColor.BLUE));
		
	}
	
}
