package org.fai.utils;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import org.fai.exceptions.FrameworkException;

public class Helper {

	public static String[] splitInput(String input) {
		if(input.isEmpty()) {
			throw new FrameworkException("Input details are not provided");
		}
		String[] arrayInput = input.split(",");
		return arrayInput;
	}
public static String getTimestamp() {
		
		Date date = Calendar.getInstance().getTime();  
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");  
        String strDate = dateFormat.format(date);  
        
        return strDate;
	}
}
