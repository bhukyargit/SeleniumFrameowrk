package org.fai.driver;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Objects;

import org.fai.constants.FrameworkConstants;
import org.fai.reports.FrameworkLogger;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.CapabilityType;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import java.util.logging.Level;

/**
 * 
 * Driver class is responsible for invoking and closing the browsers.
 * 
 * <p>
 * It is also responsible for 
 * setting the driver variable to DriverManager which handles the thread safety for the 
 * webdriver instance.
 * 
 * 
 * 
 * 
 */

public final class Driver {

	
	static DesiredCapabilities capabilities;
	/**
	 * Private constructor to avoid external instantiation
	 */
	private Driver() {

	}
	
	/**
	 * Gets the browser value and initialize the browser based on that
	 * 
	 *
	 *browser Value will be passed from from base test. Values can be chrome and firefox
	 * 
	 */
	public static WebDriver initDriver(String browser,String mode) {
		FrameworkLogger.logTrace("Inside initDriver method");
		if(Objects.isNull(DriverManager.getDriver())) {
			FrameworkLogger.logTrace("Driver instance is null hence inside init driver");
			if(browser.equalsIgnoreCase("chrome")) {
				FrameworkLogger.logTrace("Inside if browser is chrome method");
				System.setProperty("webdriver.chrome.driver",FrameworkConstants.getChromrDriverPath());
				System.setProperty(ChromeDriverService.CHROME_DRIVER_SILENT_OUTPUT_PROPERTY, "true");
				ChromeOptions option=new ChromeOptions();
				
				HashMap<String, Object> plugin = new HashMap<String, Object>();
				plugin.put("enabled", false);
				plugin.put("name", "Chrome PDF Viewer");
				HashMap<String, Object> prefs = new HashMap<String, Object>();
				prefs.put("plugins.plugins_list", Arrays.asList(plugin));	
				option.setExperimentalOption("prefs", prefs);
				
				
				if(mode.equals("incognito")) {
					option.addArguments("--incognito");
					option.addArguments("--remote-allow-origins=*");
					
					capabilities = new DesiredCapabilities();
					capabilities.setCapability(ChromeOptions.CAPABILITY, option);
					capabilities.setCapability(CapabilityType.ACCEPT_INSECURE_CERTS, true);
					DriverManager.setDriver(new ChromeDriver(option));
				}
				if(mode.equals("headless")) {
					capabilities = new DesiredCapabilities();
					option.addArguments("--window-size=1920,1080");
					capabilities.setCapability(ChromeOptions.CAPABILITY, getChromeOptions());
					capabilities.setCapability(CapabilityType.ACCEPT_INSECURE_CERTS, true);
					DriverManager.setDriver(new ChromeDriver(getChromeOptions()));
				}if(mode.equals("none")) {
					option.setPageLoadStrategy(PageLoadStrategy.EAGER);
					//option.addArguments("disable-features=NetworkService");
					option.addArguments("--disable-gpu");
					option.addArguments("--no-sandbox");
					option.addArguments("--remote-allow-origins=*");
					option.addArguments("--disable-popup-blocking");
					option.addArguments("ignore-certificate-errors");
					option.addArguments("--disable-notifications");

					capabilities = new DesiredCapabilities();
					capabilities.setCapability("applicationCacheEnabled", false);
					capabilities.setCapability(CapabilityType.UNEXPECTED_ALERT_BEHAVIOUR, UnexpectedAlertBehaviour.IGNORE);
					capabilities.setCapability(CapabilityType.ACCEPT_INSECURE_CERTS, true);
					option.merge(capabilities);
					DriverManager.setDriver(new ChromeDriver(option));
				}
				
				
				DriverManager.getDriver().manage().window().maximize();
				FrameworkLogger.logTrace("End of if browser is chrome");
			}
			else if(browser.equalsIgnoreCase("firefox")) {
				FrameworkLogger.logTrace("Inside if browser is firefox method");
				System.setProperty("webdriver.gecko.driver",FrameworkConstants.getFirefoxDriver());
				FirefoxOptions options = new FirefoxOptions();
				DriverManager.setDriver(new FirefoxDriver());
				DriverManager.getDriver().manage().window().maximize();
				FrameworkLogger.logTrace("End of if browser is Firefox");
			}
			
			FrameworkLogger.logTrace("end of initDriver method");
			
		}
		return DriverManager.getDriver();
		
	}
	
	public static WebDriver initDriverPerf(String browser,String mode) {
		FrameworkLogger.logTrace("Inside initDriver method");
		
			FrameworkLogger.logTrace("Driver instance is null hence inside init driver");
			if(browser.equalsIgnoreCase("chrome")) {
				FrameworkLogger.logTrace("Inside if browser is chrome method");
				System.setProperty("webdriver.chrome.driver",FrameworkConstants.getChromrDriverPath());
				System.setProperty(ChromeDriverService.CHROME_DRIVER_SILENT_OUTPUT_PROPERTY, "true");
				ChromeOptions option=new ChromeOptions();
				
				if(mode.equals("incognito")) {
					option.addArguments("--incognito");
					option.addArguments("--remote-allow-origins=*");
					capabilities = new DesiredCapabilities();
					capabilities.setCapability(ChromeOptions.CAPABILITY, option);
					capabilities.setCapability(CapabilityType.ACCEPT_INSECURE_CERTS, true);
					LoggingPreferences logPrefs = new LoggingPreferences();
	                logPrefs.enable(LogType.PERFORMANCE, Level.ALL);
	                option.setCapability("goog:loggingPrefs", logPrefs);
					DriverManager.setDriver(new ChromeDriver(option));
				}
				if(mode.equals("headless")) {
					capabilities = new DesiredCapabilities();
					
					capabilities.setCapability(ChromeOptions.CAPABILITY, getChromeOptions());
					capabilities.setCapability(CapabilityType.ACCEPT_INSECURE_CERTS, true);
					DriverManager.setDriver(new ChromeDriver(getChromeOptions()));
				}if(mode.equals("none")) {
					option.setPageLoadStrategy(PageLoadStrategy.EAGER);
					//option.addArguments("disable-features=NetworkService");
					option.addArguments("--disable-gpu");
					option.addArguments("--no-sandbox");
					option.addArguments("--remote-allow-origins=*");
					option.addArguments("ignore-certificate-errors");
					option.addArguments("user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
					capabilities = new DesiredCapabilities();
					capabilities.setCapability("applicationCacheEnabled", false);
					capabilities.setCapability(CapabilityType.ACCEPT_INSECURE_CERTS, true);
					LoggingPreferences logPrefs = new LoggingPreferences();
	                logPrefs.enable(LogType.PERFORMANCE, Level.ALL);
	                option.setCapability("goog:loggingPrefs", logPrefs);
					option.merge(capabilities);
					DriverManager.setDriver(new ChromeDriver(option));
				}
				
				
				DriverManager.getDriver().manage().window().maximize();
				FrameworkLogger.logTrace("End of if browser is chrome");
				
			}
			FrameworkLogger.logTrace("end of initDriver method");
			
		
		return DriverManager.getDriver();
		
	}
	
	/**
	 * Terminates the browser instance.
	 * Sets the thread local to default value, i.e null.
	 *
	 */

	public static void quitDriver() {
		FrameworkLogger.logInfo("Start quitDriver method");
		if(Objects.nonNull(DriverManager.getDriver())){
			FrameworkLogger.logInfo("inside quitDriver method");
			DriverManager.getDriver().quit();
			DriverManager.unload();
			FrameworkLogger.logInfo("end of quitDriver method");
		}


	}
	/**
     * Method getChromeOptions.
     *
     * @return the chrome options.
     */
    public static ChromeOptions getChromeOptions() {
        final ChromeOptions chromeOptions = new ChromeOptions();
        chromeOptions.addArguments("disable-infobars");
        chromeOptions.setExperimentalOption("excludeSwitches", Collections.singletonList("enable-automation"));
        chromeOptions.setExperimentalOption("useAutomationExtension", false);
        chromeOptions.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
        chromeOptions.addArguments("--disable-gpu");
        chromeOptions.addArguments("--disable-extensions");
        chromeOptions.addArguments("--no-sandbox");
        chromeOptions.addArguments("--disable-dev-shm-usage");
        chromeOptions.addArguments("--headless");
        chromeOptions.addArguments("--window-size=1920,1080");
        chromeOptions.addArguments("--remote-allow-origins=*");
        final HashMap<String, Object> prefs = new HashMap<String, Object>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        chromeOptions.setExperimentalOption("prefs", prefs);

        return chromeOptions;
    }

}
