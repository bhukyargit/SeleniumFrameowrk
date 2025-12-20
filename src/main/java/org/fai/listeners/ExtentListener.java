package org.fai.listeners;

import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.internal.IResultListener;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;


/**
 * Created by andrey.smirnov on 14.06.2016.
 */
public class ExtentListener implements IResultListener {

	 ExtentSparkReporter spark = new ExtentSparkReporter("C:\\Ravi\\Repo\\Execution\\QC-automation-execution\\extentReport\\ExtentSpark.html");
	 ExtentReports extent = new ExtentReports();
	 ExtentTest test;


    @Override
    public void onTestStart(ITestResult result) {
    	extent.attachReporter(spark);
    	test= extent.createTest("TestName");
    	
    }

    @Override
    public void onTestSuccess(ITestResult result) {
    	
   	 
    	test.pass("Test Passed");
   	 
   	 extent.flush();
    }
    @Override
    public void onTestFailure(ITestResult result) {
    	test.fail("Test failed");
      	 
      	 extent.flush();
    }
    
    @Override
    public void onFinish(ITestContext context) {
    	extent.removeTest(test);
    }

   // Other interface methods
}