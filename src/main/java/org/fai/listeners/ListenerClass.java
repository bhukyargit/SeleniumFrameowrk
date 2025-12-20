package org.fai.listeners;

import java.util.Arrays;

import org.fai.annotations.FrameworkAnnotation;
import org.fai.constants.FrameworkConstants;
import org.fai.reports.ExtentLogger;
import org.fai.reports.FrameworkLogger;
import org.fai.reports.GenerateReport;
import org.fai.utils.ExcelUtils;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;
/**
 * Implements  and  to leverage the abstract methods
 * Mostly used to help in extent report generation
 * 
 * Please make sure to add the listener details in the testng.xml file
 * 
 * 
 */
public class ListenerClass implements ITestListener , ISuiteListener{
	
	/**
	 * Initialise the reports with the file name
	 * 
	 */
	public void onStart(ISuite suite) {
			FrameworkLogger.logTrace("inside onStart method of ListenerClass");
			GenerateReport.intiReports();
		
	}
	
	/**
	 * Terminate the reports
	 * org.fai.reports.ExtentReport
	 */
	
	@Override
	public void onFinish(ISuite suite) {
			FrameworkLogger.logTrace("inside onFinish method of ListenerClass");
			GenerateReport.flushReportsandSendMail();
			
			
	}
	
	
	@Override
	public void onTestStart(ITestResult result) {
		FrameworkLogger.logTrace("inside onTestStart method of ListenerClass");
		GenerateReport.createTest(result.getMethod().getMethodName());
		
		result.getMethod().getConstructorOrMethod().getMethod().getAnnotation(FrameworkAnnotation.class)
		.author();
		GenerateReport.addAuthors(result.getMethod().getConstructorOrMethod().getMethod().getAnnotation(FrameworkAnnotation.class)
				.author());
		GenerateReport.addCategories(result.getMethod().getConstructorOrMethod().getMethod().getAnnotation(FrameworkAnnotation.class)
				.category());
	}
	
	@Override
	public void onTestSuccess(ITestResult result) {
		FrameworkLogger.logTrace("inside onTestSuccess method of ListenerClass");
			ExtentLogger.pass(result.getMethod().getMethodName()+ " is passed",true);
			ExcelUtils.updateTestStatus(result.getMethod().getMethodName(), "Pass");
			ExcelUtils.updateTestStatus(FrameworkConstants.getTestDataSheetName(), result.getMethod().getMethodName());
		
		
	}
	
	@Override
	public void onTestFailure(ITestResult result) {
		FrameworkLogger.logTrace("inside onTestFailure method of ListenerClass");
		//GenerateReport.createTest(result.getMethod().getMethodName());
		ExtentLogger.fail(result.getMethod().getMethodName()+ " is failed",true);
		ExcelUtils.updateTestStatus(result.getMethod().getMethodName(), "Fail");
		ExtentLogger.fail(result.getThrowable().toString());
		ExtentLogger.fail(Arrays.toString(result.getThrowable().getStackTrace()));
	}
	
	@Override
	public void onTestSkipped(ITestResult result) {
		FrameworkLogger.logTrace("inside onTestSkipped method of ListenerClass");
		ExtentLogger.skip(result.getMethod().getMethodName()+ " is skipped");
	}
	
	
	
		
}
