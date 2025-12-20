package org.fai.outlookGraphApi;

//import com.azure.identity.ClientSecretCredential;
//import com.azure.identity.ClientSecretCredentialBuilder;
//import com.microsoft.graph.authentication.TokenCredentialAuthProvider;
//import com.microsoft.graph.models.*;
//import com.microsoft.graph.requests.AttachmentCollectionPage;
//import com.microsoft.graph.requests.AttachmentCollectionResponse;
//import com.microsoft.graph.requests.GraphServiceClient;
import okhttp3.Request;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedList;

import org.fai.constants.FrameworkConstants;
import org.fai.enums.PropertyEnums;
import org.fai.reports.FrameworkLogger;
import org.fai.utils.EncryptDecrypt;
import org.fai.utils.ReadProperties;

public class SendOutlookMail {

    public static void sendOutlookMail(String emailID,String emlsubject, String attachement) {
//        String clientId = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.OUTLOOKCLIENTID));
//        String clientSecret = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.OUTLOOKCLIENTSECRET));
//        String tenantId = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.OUTLOOKTENANTID));
//        String senderUserEmail = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.OUTLOOKSENDERUSEREMAIL));
//        String filePath;
//        String[] attachments = attachement.split(",");
//        FrameworkLogger.logInfo("Start of send mail through Outlook Graph Api");
//
//        try {
//        	// Set up Azure authentication
//            ClientSecretCredential credential = new ClientSecretCredentialBuilder()
//                    .clientId(clientId)
//                    .clientSecret(clientSecret)
//                    .tenantId(tenantId)
//                    .build();
//            TokenCredentialAuthProvider authProvider = new TokenCredentialAuthProvider(
//                    java.util.Collections.singletonList("https://graph.microsoft.com/.default"),
//                    credential
//            );
//
//            GraphServiceClient<Request> graphClient = GraphServiceClient
//                    .builder()
//                    .authenticationProvider(authProvider)
//                    .buildClient();
//            
//            // Create the email message
//            Message message = new Message();
//            message.subject = emlsubject;
//            ItemBody body = new ItemBody();
//            body.contentType = BodyType.TEXT;
//            body.content = "Hello, this is a test email please ignore.";
//            message.body = body;
//
//            // Add the recipient
//            LinkedList<Recipient> toRecipientsList = new LinkedList<>();
//            Recipient toRecipient = new Recipient();
//            EmailAddress emailAddress = new EmailAddress();
//            emailAddress.address = emailID;
//            toRecipient.emailAddress = emailAddress;
//            toRecipientsList.add(toRecipient);
//
//            message.toRecipients = toRecipientsList;
//            
//            //Add attachments
//            
//            FileAttachment fileAttachment = new FileAttachment();
//            fileAttachment.name = "FAI TEST File Please ignore";
//        	for (int i = 0; i < attachments.length; i++) {
//				filePath = FrameworkConstants.getUploadFilePath()+attachments[i];
//        	
//	            Path path = Paths.get(filePath);
//	        	
//	            byte[] fileContentBytes = Files.readAllBytes(path);
//	        	
//	            fileAttachment.oDataType = "#microsoft.graph.fileAttachment";
//	            fileAttachment.contentType = "application/pdf";  // set correct MIME type
//	            fileAttachment.contentBytes = fileContentBytes; 
//        	}
//            LinkedList<Attachment> attachmentsList = new LinkedList<Attachment>();
//            attachmentsList.add(fileAttachment);
//            AttachmentCollectionResponse attachmentCollectionResponse = new AttachmentCollectionResponse();
//            attachmentCollectionResponse.value = attachmentsList;
//            AttachmentCollectionPage attachmentCollectionPage = new AttachmentCollectionPage(attachmentCollectionResponse, null);
//            // add to your message
//            message.attachments = attachmentCollectionPage;
//
//            // Send the email
//            graphClient.users(senderUserEmail)
//                    .sendMail(
//                        UserSendMailParameterSet.newBuilder()
//                            .withMessage(message)
//                            .withSaveToSentItems(true)
//                            .build()
//                    )
//                    .buildRequest()
//                    .post();
//
//            System.out.println("Email Sent Successfully via Graph API!");
//
//        } catch (Exception e) {
//        	 e.printStackTrace();
//            System.err.println("Error occurred: " + e.getMessage());
//        }
    }
}
