package org.fai.generics;

import java.util.List;

import org.fai.driver.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public class FindElementsWithWait {

	public static List<WebElement> waitAndFindElements(By by, int waitDuration) {
		
		List<WebElement> elements = null;
		try {
		for(int i =1;i<=waitDuration;i++) {
			
			elements = DriverManager.getDriver().findElements(by);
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
	
	
}
