 package org.fai.constants;

import org.fai.enums.PropertyEnums;
import org.fai.reports.FrameworkLogger;
import org.fai.utils.ReadProperties;

/**
 * Framework Constants holds all the constant values used within the framework. If some value needs to be changed
 * or modified often, then it should be stored in the property files
 * 
 *  
 *
 */

public final class FrameworkConstants {

	/**
	 * Private constructor to avoid external instantiation
	 */
	private FrameworkConstants() {

	}

	private static String RESOURCESPATH = System.getProperty("user.dir")+"/config";
	private static String CHROMEDRIVERPATH = RESOURCESPATH+"/executables/chromedriver";
	private static String FIREFOXDRIVERPATH = RESOURCESPATH+"/executables/geckodriver.exe";
	private static String CONFIGFILEPATH;// =RESOURCESPATH+"/config/configPERF.properties";;// = RESOURCESPATH+"/config/config.properties";
	private static int EXPLIXITWAITTIME;
	private static int EXPLIXITWAITTIMEFORFILESTATUS;
	private static String EXTENTREPORTPATH = System.getProperty("user.dir")+"/extentReport";
	private static String EXTENTREPORTFILEPATH ="";
	private static String EXCELPATH  = RESOURCESPATH+"/excel/testdataPERF.xlsx";;// = RESOURCESPATH+"/excel/testdata.xlsx";
	private static String RUNMANAGERSHEET = "RUNMANAGER";
	private static String DEFAULTWORKFLOWSHEET = "Default Workflow";
	private static String APICONFIGSHEET = "Downstream Api Config";
	private static String TESTDATASHEET = "DATA";
	private static String DATEFORMATSHEET = "DateFormats";
	private static String TAXONOMYDATASHEET = "Taxonomy";
	private static String TESTRESULTPATH = RESOURCESPATH+"/testResults/";
	private static String TESTFILESPATH = System.getProperty("user.dir")+"/config/testFiles/";
	private static String DBKEYPATH = System.getProperty("user.dir")+"\\config\\dbkey\\";
	private static String SALTVALUE = "FAIAUTOMATION";
	private static String TESTDATAFILENAME;
	private static String GDRIVECREDSJSONPATH = System.getProperty("user.dir")+"/config/credentials/";
	private static String QUEUEMANAGEMENTDATASHEET = "Queue Management";
	private static String AUTOAPPLIEDTAGRULESDATASHEET = "Auto Applied Tag Rules";
	private static String TAGSMASTERDATASHEET = "Tags Master";
	private static String USERMANAGEMENTDATASHEET = "User Management";
	private static String AUTOTAGSBYCASETYPEDATASHEET = "Apply Tag by Case Type";
	private static String QRCODEFILESPATH = System.getProperty("user.dir")+"/config/qrcodes/";
	private static String TRANSFERDOCSDATASHEET = "Transfer Docs";
	
	public static int getExplicitWaitTime() {
		FrameworkLogger.logTrace("Inside getExplicitWaitTime Name");
		String expTime = ReadProperties.get(PropertyEnums.EXPWAITTIME);;
		EXPLIXITWAITTIME = Integer.parseInt(expTime);
		return EXPLIXITWAITTIME;
	}
	
	public static int getExplicitWaitTimeForFileStatus() {
		FrameworkLogger.logTrace("Inside getExplicitWaitTime Name");
		String expTime = ReadProperties.get(PropertyEnums.EXPWAITTIMEFORFILES);
		EXPLIXITWAITTIMEFORFILESTATUS = Integer.parseInt(expTime);
		return EXPLIXITWAITTIMEFORFILESTATUS;
	}

	public static String getConfigFilePath() {
		FrameworkLogger.logTrace("Inside getConfigFilePath Name");
		return CONFIGFILEPATH;
	}

	public static String getChromrDriverPath() {
		FrameworkLogger.logTrace("Inside getChromrDriverPath Name");
		if(ReadProperties.get(PropertyEnums.OS).equalsIgnoreCase("mac")) {
			return RESOURCESPATH+"/executables/chromedriver";
		}
		else {
			return RESOURCESPATH+"/executables/chromedriver.exe";
		}
	}

	public static String getFirefoxDriver() {
		FrameworkLogger.logTrace("Inside getFirefoxDriver Name");

		return FIREFOXDRIVERPATH;
	}

	/**
	 * 
	 *
	 * If Override reports value in the 
	 * property file is no,then the time stamp will be appended
	 */
	private static String createReportPath(){
		FrameworkLogger.logTrace("Inside createReportPath Name");
		if(ReadProperties.get(PropertyEnums.OVERRIDEREPORTS).equalsIgnoreCase("no")) {
			return EXTENTREPORTPATH+"/"+System.currentTimeMillis()+"index.html";
		}
		else {
			return EXTENTREPORTPATH+"/index.html";
		}

	}

	public static String getextentReportFilePath() {
		FrameworkLogger.logTrace("Inside getextentReportFilePath Name");
		if(EXTENTREPORTFILEPATH.isEmpty()) {
			EXTENTREPORTFILEPATH = createReportPath();
		}

		return EXTENTREPORTFILEPATH;


	}
	/**
	 * Extent Report path where the index.html file will be generated.
	 */
	public static String getExcelFilePath(){
		FrameworkLogger.logTrace("Inside getExcelFilePath Name");
		return EXCELPATH;
	}
	public static String getRunmanagerSheetName() {
		FrameworkLogger.logTrace("Inside getRunManagersheet Name");
		return RUNMANAGERSHEET;
	}
	public static String getTestDataSheetName() {
		FrameworkLogger.logTrace("Inside getTestDataSheetName Name");
		return TESTDATASHEET;
	}
	public static String getDefaultWorkFlow() {
		FrameworkLogger.logTrace("Inside Default Workflow Name");
		return DEFAULTWORKFLOWSHEET;
	}
	public static String getApiConfig() {
		FrameworkLogger.logTrace("Inside Api Config  Name");
		return APICONFIGSHEET;
	}
	public static String getTestResultPath() {

		return TESTRESULTPATH;
	}
	public static String getUploadFilePath() {

		return TESTFILESPATH;
	}
	public static String getDBKeyPath() {
		return DBKEYPATH;
	}
	public static String getDateFormatsSheetName() {

		return DATEFORMATSHEET;
	}

	public static String getTaxonomyDetailsSheetName() {

		return TAXONOMYDATASHEET;
	}
	public static String getSaltValue() {
		return SALTVALUE;
	}
	
	public static void setConfigFilePath(String FileName) {
		if(FileName.isEmpty())
			FileName = RESOURCESPATH+"/config/configPERF.properties";
		CONFIGFILEPATH = RESOURCESPATH+"/config/"+FileName;
	}
	
	public static void setExcelFilePath(String FileName) {
	
			if(FileName.isEmpty())
				FileName = RESOURCESPATH+"/excel/testdataPERF.xlsx";
		EXCELPATH = RESOURCESPATH+"/excel/"+FileName;
		TESTDATAFILENAME = FileName;
	}
	public static String getTestDataFileName() {
		return TESTDATAFILENAME;
	}
	
	public static String getGdriveCredsJSONPath() {
		return GDRIVECREDSJSONPATH;
	}

	public static String getQueueManagementDetailsSheetName() {
		return QUEUEMANAGEMENTDATASHEET;
	}
	public static void setJSONFilePath(String FileName) {
		if(FileName.isEmpty())
			FileName = RESOURCESPATH+"/config/ReadJson/ReadJson.json";
		CONFIGFILEPATH = RESOURCESPATH+"/config/ReadJson/"+FileName;
	}
	public static String getJSONFilePath() {
		return CONFIGFILEPATH;
	}
	public static String getAutoAppliedTagRulesDetailsSheetName() {
		return AUTOAPPLIEDTAGRULESDATASHEET;
	}
	public static String getTagsMasterDetailsSheetName() {
		return TAGSMASTERDATASHEET;
	}
	public static String getUserManagementDetailsSheetName() {
		return USERMANAGEMENTDATASHEET;
	}
	public static String getextentReportPath() {
		FrameworkLogger.logTrace("Inside getextentReportPath Name");
		return EXTENTREPORTPATH;
	}
	public static String getQRCodeFilePath() {

		return QRCODEFILESPATH;
	}
	public static String getAutoTagsByCaseType() {
		return AUTOTAGSBYCASETYPEDATASHEET;
	}
	public static String getTransferDocsDetailsSheetName() {
		return TRANSFERDOCSDATASHEET;
	}
}
