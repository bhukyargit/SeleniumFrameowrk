package org.fai.mail;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.Enumeration;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.activation.DataHandler;
import javax.mail.Address;
import javax.mail.BodyPart;
import javax.mail.Flags;
import javax.mail.Folder;
import javax.mail.FolderClosedException;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Store;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMultipart;
import javax.mail.search.AndTerm;
import javax.mail.search.ComparisonTerm;
import javax.mail.search.FlagTerm;
import javax.mail.search.ReceivedDateTerm;
import javax.mail.search.SearchTerm;

import org.fai.constants.FrameworkConstants;
import org.fai.enums.PropertyEnums;
import org.fai.reports.ExtentLogger;
import org.fai.reports.FrameworkLogger;
import org.fai.utils.EncryptDecrypt;
import org.fai.utils.ReadProperties;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;

public class SearchMail {


	public static void main(String[] args) {
		SearchMail gmail = new SearchMail();
		FrameworkConstants.setConfigFilePath("configEDG.properties");
		FrameworkConstants.setExcelFilePath("testdataEDG.xlsx");
		try {
			boolean isMailFound = gmail.CheckMail("Upstream File Processing Failure Alert - Corrupted File - EDG","EDG","1144","");
			System.out.println("valus of is mail found is "+isMailFound);
		}
		catch (MessagingException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		} 
	}

	public void read() throws MessagingException {
		Session session = Session.getDefaultInstance(new Properties( ));
		Store store = session.getStore("imaps");
		store.connect("imap.googlemail.com", 993, "notifications.audit@foundationai.com", "&nKgL9Gqa");
		Folder inbox = store.getFolder( "INBOX" );
		inbox.open( Folder.READ_ONLY );

		// Fetch unseen messages from inbox folder
		Message[] messages = inbox.search(
				new FlagTerm(new Flags(Flags.Flag.SEEN), false));

		// Sort messages from recent to oldest
		Arrays.sort( messages, ( m1, m2 ) -> {
			try {
				return m2.getSentDate().compareTo( m1.getSentDate() );
			} catch ( MessagingException e ) {
				throw new RuntimeException( e );
			}
		} );

		for ( Message message : messages ) {
			System.out.println( 
					"sendDate: " + message.getSentDate()
					+ " subject:" + message.getSubject() );
		}
	}

	public boolean CheckMail(String emlsubject,String customerName,String queueName,String fileName) throws MessagingException, IOException {
		
		Session session;
		boolean ismailFound = false;
		FrameworkLogger.logInfo("Start of search mail");
	
		String host = ReadProperties.get(PropertyEnums.SMTPHOST);
		String port = ReadProperties.get(PropertyEnums.SMTPPORT);
		String sender = ReadProperties.get(PropertyEnums.NOTIMAIL);
		String decryptedPass= EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.NOTIMAILPWD));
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
					Date dt = messages[i].getReceivedDate();
					System.out.println("rcvd Date is " + dt);
					DataHandler dh =  (DataHandler) messages[i].getDataHandler();
					mm =  (MimeMultipart) messages[i].getContent();
					int bodyCount = mm.getCount();
					BodyPart bp = mm.getBodyPart(bodyCount-1);
					Enumeration he = bp.getAllHeaders();
					while(he.hasMoreElements()) {
					Object obj=	he.nextElement();
				
					}
					String type = bp.getContentType();
					if(type.contains("TEXT/HTML")) {
						String result= org.jsoup.Jsoup
								.parse(bp.getContent().toString())
								.text();
						System.out.println("Body part content "+result);
							
						if(result.contains(customerName) && result.contains(queueName) && result.contains(fileName)) {
							ismailFound= true;
							break;
						}
						if(result.contains(customerName) && result.contains(queueName)) {
							ismailFound= true;
							break;
						}
						if(bp.getContent().toString().contains(customerName) && result.contains(queueName) && result.contains(fileName)) {
							ismailFound= true;
							break;
						}
						if(result.contains(fileName)) {
							ismailFound= true;
							break;
						}
					}else if(type.contains("APPLICATION/OCTET-STREAM")&& (type.contains(fileName)) ) {
						ismailFound= true;
						break;
					}else if(type.contains("MESSAGE/RFC822")) {
						String result = "";
						 Message nestedMessage = (Message)bp.getContent();
						 if(nestedMessage.isMimeType("multipart/*")) {
							 int count = mm.getCount();
					            for (i = 0; i < count; i++) {
					                BodyPart bodyPart = mm.getBodyPart(i);
					                if (bodyPart.isMimeType("text/plain")) {
					                	result = bodyPart.getContent().toString();
					                	System.out.println(result);
					                	}
									if(result.contains(customerName) && result.contains(queueName) && result.contains(fileName)) {
										ismailFound= true;
										break;
									}
					            }
						 }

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

		inbox.close(true);
		store.close();
		return ismailFound;

	}
	
	public static Store connectToMail(String userName, String password) throws MessagingException, IOException {

		Session session;
		FrameworkLogger.logInfo("Start of ConnectToMail");

		String host = ReadProperties.get(PropertyEnums.SMTPHOST);
		String port = ReadProperties.get(PropertyEnums.SMTPPORT);
		String sender = userName;
		String decryptedPass= EncryptDecrypt.decryptPassword(password);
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
		return store;
	}

	public static boolean checkAssigneeMail(String emlsubject,String userName,String pwd ,String customerName,String emailBody,String fileName ) throws MessagingException, IOException {

		boolean ismailFound = false;
		FrameworkLogger.logInfo("Start of checkAssigneeMail");
		
		Store store = SearchMail.connectToMail(userName, pwd);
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
					Date dt = messages[i].getReceivedDate();
					System.out.println("rcvd Date is " + dt);
					DataHandler dh =  (DataHandler) messages[i].getDataHandler();
						mm =  (MimeMultipart) messages[i].getContent();
						int bodyCount = mm.getCount();
						BodyPart bp = mm.getBodyPart(bodyCount-1);
						Enumeration he = bp.getAllHeaders();
						while(he.hasMoreElements()) {
						Object obj=	he.nextElement();
					
						}
						String type = bp.getContentType();
						if(type.contains("TEXT/HTML")) {
							String result= org.jsoup.Jsoup
									.parse(bp.getContent().toString())
									.text();
							System.out.println("Body part content "+result);
								
							if(result.contains(customerName) && result.contains(emailBody) && result.contains(fileName)) {
								ismailFound= true;
								break;
							}
						}else if(type.contains("APPLICATION/OCTET-STREAM"))  {
							InputStream inputStream = bp.getInputStream();
							ByteArrayOutputStream buffer = new ByteArrayOutputStream();
							byte[] temp = new byte[1024];
							int bytesRead;
							while((bytesRead = inputStream.read(temp)) != -1) {
								buffer.write(temp, 0, bytesRead);
							}
							byte[] resultinBytes = buffer.toByteArray();
							
							String text = new String(resultinBytes,StandardCharsets.UTF_8);
							System.out.println("Body part content "+text);
							if(text.contains(fileName)) {
								ismailFound= true;
								break;
							}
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
		
		inbox.close(true);
		store.close();
		return ismailFound;
	}
	
	public boolean checkLogoInMail(String emlsubject,String userName,String pwd ,String customerName,String fileName , String queueName) throws MessagingException, IOException {

		boolean ismailFound = false;
		FrameworkLogger.logInfo("Start of checkLogoInMail");
		
		Store store = SearchMail.connectToMail(userName, pwd);
		Folder inbox = store.getFolder("inbox");
		inbox.open(Folder.READ_ONLY);
		
		MimeMultipart mm = null;
		Message[] messages = inbox.search(new FlagTerm(new Flags(
				Flags.Flag.USER), false));
		int maxMails = messages.length-50;
		System.out.println("Total Messages:- " + messages.length);
		System.out.println("------------------------------");

		for (int i = messages.length-1; i >=maxMails; i--) {
			try {
				if(messages[i].getSubject().contains(emlsubject)){
					Date dt = messages[i].getReceivedDate();
					System.out.println("rcvd Date is " + dt);
					mm =  (MimeMultipart) messages[i].getContent();
					int bodyCount = mm.getCount();
					BodyPart bp = mm.getBodyPart(bodyCount-1);
					String type = bp.getContentType();
					if(type.contains("TEXT/HTML")) {
						String result= org.jsoup.Jsoup
								.parse(bp.getContent().toString())
								.text();
						System.out.println("Body part content "+result);
						System.out.println(bp.getContent());
						Pattern pattern = Pattern.compile(".*<img.*"+customerName+".*/>");
				        Matcher matcher = pattern.matcher(bp.getContent().toString());
				 
				        if (matcher.find()) {
				            String instr = matcher.group(0);
				            System.out.println(instr);
				            ismailFound= true;
				        }
						if(bp.getContent().toString().contains(customerName) && result.contains(queueName) && result.contains(fileName)) {
							ismailFound= true;
							break;
						}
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
		
		inbox.close(true);
		store.close();
		return ismailFound;
	}
	
	public static String checkAlertsForOTP(String emlsubject,String userName,String pwd ,String emailBody,String customerUserName) throws MessagingException, IOException {

		boolean ismailFound = false;
		FrameworkLogger.logInfo("Start of check alerts mail");
		
		Store store = SearchMail.connectToMail(userName, pwd);
		Folder inbox = store.getFolder("inbox");
		inbox.open(Folder.READ_ONLY);
		
		String otp = null;
		MimeMultipart mm = null;
		Message[] messages = inbox.search(new FlagTerm(new Flags(
				Flags.Flag.USER), false));
		int maxMails = messages.length-50;
		System.out.println("Total Messages:- " + messages.length);
		System.out.println("------------------------------");

		for (int i = messages.length-1; i >=maxMails; i--) {
			try {
				if(messages[i].getSubject().contains(emlsubject)){
					Date dt = messages[i].getReceivedDate();
					
					System.out.println("Recieved Date is " + dt);

					mm =  (MimeMultipart) messages[i].getContent();
					int bodyCount = mm.getCount();
					BodyPart bp = mm.getBodyPart(bodyCount-1);
					String type = bp.getContentType();
					if(type.contains("TEXT/HTML")) {
						String resultContent= org.jsoup.Jsoup
								.parse(bp.getContent().toString())
								.text();
						System.out.println("Body part content : "+resultContent);
						
							
						if(resultContent.contains(customerUserName) || (resultContent.contains("Verification Code")|| resultContent.contains("authentication code"))) {
							        Pattern pattern = Pattern.compile("Verification Code: (\\d+)");
							        Matcher matcher = pattern.matcher(resultContent);
							        if (matcher.find()) {
							            otp = matcher.group(1);
							            ismailFound= true;
							        }
							        
							        Pattern pattern1 = Pattern.compile("(\\d+) is your verification code");
							        Matcher matcher1 = pattern1.matcher(resultContent);
							        if (matcher1.find()) {
							            otp = matcher1.group(1);
							            ismailFound= true;
							        } 
							        
								Pattern pattern2 = Pattern.compile("(?s)Your authentication code for logging into CASEpeer.*?(\\d+)");
								 Matcher matcher2 = pattern2.matcher(resultContent);
							        if (matcher2.find()) {
							            otp = matcher2.group(1);
							            ismailFound= true;
							        } 
							        
							     Pattern pattern3 = Pattern.compile("Your authentication code for logging into 8am CasePeer (\\d+)");
								 Matcher matcher3 = pattern3.matcher(resultContent);
							        if (matcher3.find()) {
							            otp = matcher3.group(1);
							            ismailFound= true;
							        } 
								break;
							}
						}
					}
				}
			catch(FolderClosedException fe) {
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
		
		inbox.close(true);
		store.close();
		return otp;
	}
	
	public List<String> getMailandReturnRecipients(String emlsubject,String customerName,String queueName,String fileName) throws MessagingException, IOException {
		
		Session session;
		boolean ismailFound = false;
		 List<String> toEmailList = new ArrayList<>();
		FrameworkLogger.logInfo("Start of search mail");
	
		String host = ReadProperties.get(PropertyEnums.SMTPHOST);
		String port = ReadProperties.get(PropertyEnums.SMTPPORT);
		String sender = ReadProperties.get(PropertyEnums.NOTIMAIL);
		String decryptedPass= EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.NOTIMAILPWD));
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
					Date dt = messages[i].getReceivedDate();
					System.out.println("rcvd Date is " + dt);
					DataHandler dh =  (DataHandler) messages[i].getDataHandler();
					mm =  (MimeMultipart) messages[i].getContent();
					int bodyCount = mm.getCount();
					BodyPart bp = mm.getBodyPart(bodyCount-1);
					Enumeration he = bp.getAllHeaders();
					while(he.hasMoreElements()) {
					Object obj=	he.nextElement();
				
					}
					String type = bp.getContentType();
					if(type.contains("TEXT/HTML")) {
						String result= org.jsoup.Jsoup
								.parse(bp.getContent().toString())
								.text();
						System.out.println("Body part content "+result);
							
					
						if(result.contains(fileName)& result.contains(customerName)) {
							ismailFound= true;
							ExtentLogger.pass("Email is found");
							System.out.println("To: " + Arrays.toString(messages[i].getRecipients(Message.RecipientType.TO)));
							System.out.println("CC: " + Arrays.toString(messages[i].getRecipients(Message.RecipientType.CC)));
							System.out.println("BCC: " + Arrays.toString(messages[i].getRecipients(Message.RecipientType.BCC)));


							 Address[] ccAddresses = messages[i].getRecipients(Message.RecipientType.TO);
							 toEmailList = new ArrayList<>();

					            if (ccAddresses != null) {
					                for (Address address : ccAddresses) {
					                	toEmailList.add(((InternetAddress) address).getAddress());
					                }
					            }
					            System.out.println("To Email List: " + toEmailList);
					            
							break;
						}
					}else if(type.contains("APPLICATION/OCTET-STREAM")&& (type.contains(fileName)) ) {
						ismailFound= true;
						break;
					}else if(type.contains("MESSAGE/RFC822")) {
						String result = "";
						 Message nestedMessage = (Message)bp.getContent();
						 if(nestedMessage.isMimeType("multipart/*")) {
							 int count = mm.getCount();
					            for (i = 0; i < count; i++) {
					                BodyPart bodyPart = mm.getBodyPart(i);
					                if (bodyPart.isMimeType("text/plain")) {
					                	result = bodyPart.getContent().toString();
					                	System.out.println(result);
					                	}
									if(result.contains(customerName) && result.contains(queueName) && result.contains(fileName)) {
										ismailFound= true;
										break;
									}
					            }
						 }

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

		inbox.close(true);
		store.close();
		return toEmailList;

	}
	

}
