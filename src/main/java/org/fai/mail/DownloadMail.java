package org.fai.mail;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;
import javax.mail.Flags;
import javax.mail.Folder;
import javax.mail.FolderClosedException;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Store;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.search.FlagTerm;
import org.fai.constants.FrameworkConstants;
import org.fai.enums.PropertyEnums;
import org.fai.reports.FrameworkLogger;
import org.fai.utils.EncryptDecrypt;
import org.fai.utils.ReadProperties;

public class DownloadMail {
	
	public static boolean downloadMail(String emlsubject,String fileName) throws MessagingException{

		Session session;
		boolean ismailFound = false;
		FrameworkLogger.logInfo("Start of Download mail");
	
		String host = ReadProperties.get(PropertyEnums.SMTPHOST);
		String port = ReadProperties.get(PropertyEnums.SMTPPORT);
		String sender = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.SENDER));
		String decryptedPass= EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.SENDERPWD));
		String      auth="tls";
		boolean     doAuth = !"none".equals(auth);
		boolean     useTLS = "tls".equals(auth);


		Properties properties = System.getProperties();
		properties.put("mail.smtp.host", host);
		properties.put("mail.smtp.port", port);
		properties.put("mail.smtp.ssl.enable", "true");

		if (useTLS) {
			properties.put("mail.smtp.socketFactory.port",     port);
			properties.put("mail.smtp.socketFactory.class",    "javax.net.ssl.SSLSocketFactory");
			properties.put("mail.smtp.socketFactory.fallback", "false");
			properties.put("mail.smtp.starttls.enable",        "true");
			properties.put("mail.smtp.ssl",                    "true");
		}

		if (doAuth) {

			properties.put("mail.user",      sender);
			properties.put("mail.smtp.auth", "true");

			session = Session.getInstance(properties, new javax.mail.Authenticator() {

				protected PasswordAuthentication getPasswordAuthentication() {

					return new PasswordAuthentication(sender, decryptedPass);

				}

			});
		}
		else 
			session = Session.getInstance(properties);

		Store store = session.getStore("imaps");
		store.connect("imap.gmail.com",sender,decryptedPass);
		Folder inbox = store.getFolder("inbox");
		inbox.open(Folder.READ_ONLY);
		MimeMultipart mm = null;
		Message[] messages = inbox.search(new FlagTerm(new Flags(
				Flags.Flag.USER), false));
		int maxMails = messages.length-30;
		System.out.println("Total Messages:- " + messages.length);
		System.out.println("------------------------------");

		for (int i = messages.length-1; i >=maxMails; i--) {
			try {
				if(messages[i].getSubject().contains(emlsubject)){
					MimeMessage mimeMessage = (MimeMessage) messages[i];
					File emlFile = new File(FrameworkConstants.getUploadFilePath()+fileName+".eml");
				
					try(FileOutputStream fos = new FileOutputStream(emlFile)){
						mimeMessage.writeTo(fos);
						ismailFound=true;
					}
				}
			} catch(FolderClosedException fe) {
				fe.printStackTrace();
			}catch (IOException e) {
				e.printStackTrace();
			} catch (MessagingException e) {
				e.printStackTrace();
			}
			System.out.println("Mail Subject:- " + messages[i].getSubject());   
			if(ismailFound)
				break;
		}
		FrameworkLogger.logInfo("End of Download mail");
		
		inbox.close(true);
		store.close();
		return ismailFound;
	}
	
}
