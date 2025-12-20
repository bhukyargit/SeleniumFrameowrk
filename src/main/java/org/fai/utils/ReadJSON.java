package org.fai.utils;

import java.io.FileReader;
import java.io.IOException;
import org.fai.constants.FrameworkConstants;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

public class ReadJSON{
	
	
	private ReadJSON() {
		
	} 
	
	private static JSONParser jsonParser = new JSONParser();
	
	public static JSONObject getJsonData() throws IOException, ParseException {
		
		String filePath = FrameworkConstants.getJSONFilePath();
		FileReader fileReader = new FileReader(filePath);
		
		Object parsedFile = jsonParser.parse(fileReader);
		
		JSONObject testDataJson = (JSONObject)parsedFile;
		
		return testDataJson;
	}
}