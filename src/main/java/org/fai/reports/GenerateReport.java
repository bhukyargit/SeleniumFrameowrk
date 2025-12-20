package org.fai.reports;

import java.io.File;
import java.util.Arrays;
import java.util.Objects;

import org.fai.constants.FrameworkConstants;
import org.fai.enums.CategoryType;
import org.fai.enums.PropertyEnums;
import org.fai.utils.ReadProperties;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.aventstack.extentreports.reporter.configuration.ViewName;

public final class GenerateReport {

	private static  ExtentReports extReport;


	private GenerateReport() {

	}

	public static void intiReports(){
		String isDelete = ReadProperties.get(PropertyEnums.DELETEREPORT);
		String deleteCount = ReadProperties.get(PropertyEnums.DELETEREPORTCOUNT);
		if(isDelete.equalsIgnoreCase("yes")) {
		//To delete extent report HTML files in extentReportPath 
        File downloadFolder = new File(FrameworkConstants.getextentReportPath());

        File[] files = downloadFolder.listFiles();
        int fileCount = files.length;
        int filesToDelete =Integer.parseInt(deleteCount) ;
        if(fileCount>30) {
        	 Arrays.sort(files, (f1, f2) -> Long.compare(f1.lastModified(), f2.lastModified()));
        	 for (int i = 0; i < filesToDelete; i++) {
		            if (files[i].isFile()) {
//		            	FrameworkLogger.logTrace("Deleted file "+files[i]);
		                files[i].delete();
		            }
	        }
        }
		}
        
		FrameworkLogger.logTrace("inside intiReports method of GenerateReport");
		if(Objects.isNull(extReport)) {
			extReport = new ExtentReports();
			ExtentSparkReporter sparkReporter = new ExtentSparkReporter(FrameworkConstants.getextentReportFilePath());
			
			extReport.attachReporter(sparkReporter);
			sparkReporter.config().setTheme(Theme.STANDARD);
			sparkReporter.config().setReportName(ReadProperties.get(PropertyEnums.EXTENTREPORTTITILE));
			sparkReporter.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss.SSS");
			sparkReporter.config().setTimelineEnabled(true);
			
			sparkReporter.viewConfigurer().viewOrder().as(new ViewName[] {ViewName.DASHBOARD,
																		  ViewName.TEST,
																		  ViewName.EXCEPTION, 
																		  ViewName.LOG}).apply();
			sparkReporter.config().setReportName(ReadProperties.get(PropertyEnums.EXTENTREPORTNAME));
			FrameworkLogger.logTrace("end of intiReports method of GenerateReport");
		}
		
	}
	public static void flushReportsandSendMail() {
		FrameworkLogger.logInfo("inside flushReports method of GenerateReport");
		if(Objects.nonNull(extReport)) {
			extReport.flush();
		}
			try {
			ReportManager.unload();
			//Desktop.getDesktop().browse(new File(FrameworkConstants.getextentReportFilePath()).toURI());
			//SendMail.sendEmail();
			}finally {
				extReport=null;
			}
			FrameworkLogger.logInfo("end of flushReports method of GenerateReport");
	}

	public static void createTest(String testCaseName) {
		FrameworkLogger.logTrace("inside createTest method of GenerateReport");
			ExtentTest test = extReport.createTest(testCaseName);
			ExtentTest node = test.createNode("Test Steps");
			//node.info(MarkupHelper.createLabel(new java.util.Date().toString(), ExtentColor.BLUE));
			ReportManager.setExtentTest(node);
			
	}
	
	/**
	 * Logs the authors details in the authors view in the extent report.
	 * Gives an clear idea of Authors Vs Percentage success metrics
	 * @author Ravichandra B
	 * 
	 * @param authors Authors who created a particular test case
	 */
	public static void addAuthors(String[] authors) {
		for(String temp:authors) {
			ReportManager.getExtentTest().assignAuthor(temp);
		}
	}
	
	/**
	 * Adds the category a particular test case belongs to.
	 * Gives an clear idea of Group Vs Percentage success metrics.
	 * @author Ravichandra B
	 * 
	 * @param categories category a particular test case belongs to.
	 */
	public static void addCategories(CategoryType[] categories) {
		for(CategoryType temp:categories) {
			ReportManager.getExtentTest().assignCategory(temp.toString());
		}
	}

	
	
}
