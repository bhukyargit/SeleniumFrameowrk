package org.fai.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.concurrent.TimeoutException;

import org.fai.constants.FrameworkConstants;
import org.fai.enums.PropertyEnums;
import org.fai.exceptions.PropertyFileUsageException;
import org.fai.reports.FrameworkLogger;


/**
 * Read the property file and store it in a HashMap for faster processing.
 * 
 * 
 * 
 */
public class ReadProperties {

	/**
	 * Private constructor to avoid external instantiation
	 */
	private ReadProperties() {

	} 

	private static Properties prop = new Properties();
	private static Map<String , String> CONFIGMAP = new HashMap<>();
	static {
		FrameworkLogger.logTrace("inside static block of ReadProperties");
		String filePath = FrameworkConstants.getConfigFilePath();
		if(filePath==null) {
			FrameworkConstants.setConfigFilePath("configEDG.properties");
			FrameworkConstants.setExcelFilePath("testdataEDG.xlsx");
			FrameworkConstants.setJSONFilePath("ReadJson.json");
			filePath = FrameworkConstants.getConfigFilePath();
		}
		FrameworkLogger.logTrace("Properties file path is "+filePath);
		try(FileInputStream fis = new FileInputStream(filePath)) {
			
			prop.load(fis);

			
			for(Map.Entry<Object,Object> entry: prop.entrySet()) {

				CONFIGMAP.put(String.valueOf(entry.getKey()), String.valueOf(entry.getValue()).trim());

			}

		}
		catch(IOException ie) {
			ie.printStackTrace();
			System.exit(0);
		}
		
	}

	
	/**
	 * Receives the ,converts to lowercase , return the corresponding value
	 * for the key from the HashMap
	 * 
	 * @param key To be fetched from property file
	 * @return corresponding value for the requested key if found else {@link PropertyFileUsageException}
	 */
	public static String get(PropertyEnums key) {
//		try {
			FrameworkLogger.logTrace("inside get of ReadProperties");
			if(Objects.isNull(key) || Objects.isNull(CONFIGMAP.get(key.name().toLowerCase()))) {
				throw new PropertyFileUsageException("Property with the name "+key+" is not found. Please check config.properties" );
			}
//		}catch(TimeoutException te) {
//			te.printStackTrace();
//		}catch(PropertyFileUsageException pf) {
//			pf.printStackTrace();
//		}
		return CONFIGMAP.get(key.name().toLowerCase());
	}
	
	public static Map<String, String> getSpecificPropertyNames(String key)  {
		Map<String , String> map = new HashMap<>();
		Enumeration<?> propertyNames = prop.propertyNames();

        while (propertyNames.hasMoreElements()) {
            String propertyName = (String) propertyNames.nextElement();

            if (propertyName.startsWith(key)) {
                String tagValue = prop.getProperty(propertyName);
                System.out.println(propertyName + " = " + tagValue);
                map.put(propertyName, tagValue);
            }
        }
		return map;
	}
}
