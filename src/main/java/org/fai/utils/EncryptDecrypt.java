package org.fai.utils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import org.fai.constants.FrameworkConstants;
import org.jasypt.util.text.BasicTextEncryptor;

public class EncryptDecrypt {
	
	public static void main(String args[]) {
//		
//		 FrameworkConstants.setConfigFilePath("configPERF.properties");
//		  FrameworkConstants.setExcelFilePath("testdataPERF.xlsx");
//		List<Map<String,String>> inputToEncrypt = ExcelUtils.getTestDetails("Encrypt");
//		StringBuilder sb = new StringBuilder();
//		for(int i=0;i<inputToEncrypt.size();i++) {
//			
//			for (String value : inputToEncrypt.get(i).values()) {
//				
//				if(!value.isEmpty()) {
//				String enryptValue= EncryptPassword(value);
//				sb.append("Actual value is "+value+" Encrypted value is "+enryptValue+"\r\n");
//				System.out.println("Actual value is "+value+" Encrypted value is "+enryptValue);
//				}
//				
//			}
//			sb.append("\r\n");
//		}
//		createFileStatus(sb);
		String dc= EncryptPassword("FAPI@91403");
		System.out.println(dc);

		String ev = decryptPassword("QMMBWH9jFGvwsABvw5aKsxu5k2vjmsvo");
		System.out.println(ev);

	}

	public static String EncryptPassword(String password)
	{   
	    BasicTextEncryptor aesEncryptor = new BasicTextEncryptor();
	    aesEncryptor.setPassword(FrameworkConstants.getSaltValue());
	    String myEncryptedPassword = aesEncryptor.encrypt(password);
	    return  myEncryptedPassword;      
	}
	public static String decryptPassword(String passwordFromConfigFile) {
		
		String[] mailids = passwordFromConfigFile.split(",");
		StringBuilder sb = new StringBuilder();
	
		String decryptedValue = null;
		for(String mail:mailids) {
		BasicTextEncryptor aesEncryptor = new BasicTextEncryptor();
	    aesEncryptor.setPassword(FrameworkConstants.getSaltValue());
	    decryptedValue = aesEncryptor.decrypt(mail);
	   // System.out.println(decryptedPassword);
	    if(mailids.length>1)
	    {
	    	sb.append(decryptedValue+",");
	    }else if(mailids.length==1) {
	    	sb.append(decryptedValue);
	    }
		}
		return sb.toString(); 
	}
	private static String createFileStatus(StringBuilder fileDetails) {
		
		File file=new File("Encrypted.txt");
		 
		  try(BufferedWriter writer = new BufferedWriter(new FileWriter(file));) {
		      writer.append(fileDetails);
		    
		    } catch (IOException e) {
		      
		      e.printStackTrace();
		    }
		  
		
		return file.toString();
	}
}