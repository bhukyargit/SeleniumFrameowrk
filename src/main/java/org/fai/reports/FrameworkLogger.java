package org.fai.reports;

import org.apache.log4j.BasicConfigurator;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import org.apache.log4j.xml.DOMConfigurator;

public final class FrameworkLogger {

		
	private static Logger log = LogManager.getLogger(new Object() { }.getClass().getEnclosingClass());
	
	public static void initiLogger() {
		BasicConfigurator.configure();
		String userDir = System.getProperty("user.dir");
		DOMConfigurator.configure(userDir+"/config/log4j.xml");
		
	}
	
	public static void logInfo(String message) {
		String fullClassName = Thread.currentThread().getStackTrace()[2].getClassName();
		String className = fullClassName.substring(fullClassName.lastIndexOf(".") + 1);
		String methodName = Thread.currentThread().getStackTrace()[2].getMethodName();
		int lineNumber = Thread.currentThread().getStackTrace()[2].getLineNumber();
		log.info(className + "." + methodName + "():" + lineNumber + " : " +message);
	}
	public static void logError(String message) {
		String fullClassName = Thread.currentThread().getStackTrace()[2].getClassName();
		String className = fullClassName.substring(fullClassName.lastIndexOf(".") + 1);
		String methodName = Thread.currentThread().getStackTrace()[2].getMethodName();
		int lineNumber = Thread.currentThread().getStackTrace()[2].getLineNumber();
		log.error(className + "." + methodName + "():" + lineNumber + " : " +message);
		
	}
	public static void logDebug(String message) {
		String fullClassName = Thread.currentThread().getStackTrace()[2].getClassName();
		String className = fullClassName.substring(fullClassName.lastIndexOf(".") + 1);
		String methodName = Thread.currentThread().getStackTrace()[2].getMethodName();
		int lineNumber = Thread.currentThread().getStackTrace()[2].getLineNumber();
		log.debug(className + "." + methodName + "():" + lineNumber + " : " +message);
	}
	public static void logFatal(String message) {
		String fullClassName = Thread.currentThread().getStackTrace()[2].getClassName();
		String className = fullClassName.substring(fullClassName.lastIndexOf(".") + 1);
		String methodName = Thread.currentThread().getStackTrace()[2].getMethodName();
		int lineNumber = Thread.currentThread().getStackTrace()[2].getLineNumber();
		log.fatal(className + "." + methodName + "():" + lineNumber + " : " +message);
	}
	public static void logWarn(String message) {
		String fullClassName = Thread.currentThread().getStackTrace()[2].getClassName();
		String className = fullClassName.substring(fullClassName.lastIndexOf(".") + 1);
		String methodName = Thread.currentThread().getStackTrace()[2].getMethodName();
		int lineNumber = Thread.currentThread().getStackTrace()[2].getLineNumber();
		log.warn(className + "." + methodName + "():" + lineNumber + " : " +message);
	}
	public static void logTrace(String message) {
		String fullClassName = Thread.currentThread().getStackTrace()[2].getClassName();
		String className = fullClassName.substring(fullClassName.lastIndexOf(".") + 1);
		String methodName = Thread.currentThread().getStackTrace()[2].getMethodName();
		int lineNumber = Thread.currentThread().getStackTrace()[2].getLineNumber();
		log.trace(className + "." + methodName + "():" + lineNumber + " : " +message);
	}

}
