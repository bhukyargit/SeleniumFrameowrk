package org.fai.sharepoint;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.fai.constants.FrameworkConstants;
import org.json.JSONArray;
import org.json.JSONObject;
import okhttp3.*;

public class SharepointIngestion {
	
	 public static Headers getHeaders(String tokenUrl, String tenantId, String clientId, String clientSecret) throws IOException {
	        OkHttpClient client = new OkHttpClient();
	        String url = tokenUrl.replace("{tenant_id}", tenantId);
	        String accessToken = null;

	       
	        String payload = "client_id=" + clientId +
	                         "&client_secret=" + clientSecret +
	                         "&grant_type=client_credentials" +
	                         "&scope=https%3A%2F%2Fgraph.microsoft.com%2F.default";

	        RequestBody body = RequestBody.create(payload, MediaType.parse("application/x-www-form-urlencoded"));
	        Request request = new Request.Builder()
	                .url(url)
	                .post(body)
	                .addHeader("Content-Type", "application/x-www-form-urlencoded")
	                .build();

	        try {
	        	Response response = client.newCall(request).execute();
	            if (response.isSuccessful()) {
	                
	                String responseBody = response.body().string();	           
	                JSONObject jsonResponse = new JSONObject(responseBody);
	                accessToken = jsonResponse.get("access_token").toString();
	            } else {
	                System.out.println("Error: " + response.message());
	                throw new IOException("Error getting access token");
	            }
	        }catch(IOException ie) {
	        	ie.printStackTrace();
	        }
	     
            return new Headers.Builder()
                    .add("Authorization", "Bearer " + accessToken)
                    .add("Content-Type", "application/json")
                    .build();
	    }
	 
	 public static String getSiteId(String apiUrl, String accessToken) throws IOException {
	        OkHttpClient client = new OkHttpClient();
	        String siteId = null;
	       
	        Request headersRequest = new Request.Builder()
	                .url(apiUrl)
	                .addHeader("Authorization", "Bearer " + accessToken)
	                .build();
	        try {
	            
	            Response response = client.newCall(headersRequest).execute();
	            
	            String resBody = response.body().string();
	            System.out.println(resBody);
	            JSONObject jsonResponse = new JSONObject(resBody);

	          
	            if (jsonResponse.has("id")) {
	                siteId = jsonResponse.get("id").toString();  // Get the value of 'id' as a string
	                System.out.println("Site id is - " + siteId);
	            } else {
	                System.out.println("No 'id' field found in the response.");
	            }
	        } catch (IOException e) {
	            e.printStackTrace();
	        }
	        return siteId;
	    }
	 
	 public static String getDriveId(String siteId, String accessToken, Headers headers) throws IOException {
		 
		 String driveId = null;
		 
		 Request drivesReq = new Request.Builder()
	                .url("https://graph.microsoft.com/v1.0/sites/" + siteId + "/drives")
	                .addHeader("Authorization", "Bearer " + accessToken)
	                .get()
	                .build();

        try (Response drivesResp = new OkHttpClient().newCall(drivesReq).execute()) {
            if (!drivesResp.isSuccessful()) {
                throw new IOException("Drives request failed: " + drivesResp.code() + " – " + drivesResp.message());
            }
            String drivesJson = drivesResp.body().string();	           
            JSONObject jsonResponse = new JSONObject(drivesJson);
            JSONArray drivesArray  = (JSONArray) jsonResponse.get("value");
            System.out.printf("Found %d drive(s)%n", drivesArray.length());

            for (int i = 0; i < drivesArray.length(); i++) {
                JSONObject drive = drivesArray.getJSONObject(i);
                driveId = drive.getString("id");
                drive.getString("name");
                drive.getString("webUrl");

            }
            
        }
	                
		return driveId;
	 }
	 
	 public static Map<String, String> getFoldersListInDrive(String accessToken, String driveId) throws IOException {
		
         Map<String, String> globalfolders = new HashMap<>();
         String folderId = null;
         String folderName = null;
         String folderWebUrl = null;
		 
        Request request = new Request.Builder()
            .url("https://graph.microsoft.com/v1.0/drives/" + driveId + "/root/children")
            .addHeader("Authorization", "Bearer " + accessToken)
            .get()
            .build();

        try (Response response = new OkHttpClient().newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Request failed: " + response.code());
            }
            String body = response.body().string();
            JSONObject root = new JSONObject(body);
            JSONArray arr = root.getJSONArray("value");
            int foldersize = arr.length();
            System.out.printf("Found %d folder(s) in the given drive – %s%n%n", foldersize, driveId);

            List<String> folders = new ArrayList<>();
            

            for (int i = 0; i < foldersize; i++) {
                JSONObject o = arr.getJSONObject(i);
                folderId = o.getString("id");
                folderName = o.getString("name");
                folderWebUrl = o.getString("webUrl");

                folders.add(folderId);
                globalfolders.put(folderName, folderId);
            }

        }
        
        return globalfolders;
	 }
	 
	 public static List<Map<String, String>> listFolderContents(String driveId, String folderId, String accessToken) throws IOException {
		
		List<Map<String, String>> foldersList = null;
        String url = "https://graph.microsoft.com/v1.0/drives/" + driveId
                   + "/items/" + folderId + "/children/";

        Request request = new Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer " + accessToken)
            .get()
            .build();

        try (Response response = new OkHttpClient().newCall(request).execute()) {
            System.out.println("HTTP Status: " + response.code());
            String body = response.body().string();

            JSONObject root = new JSONObject(body);
            JSONArray arr = root.getJSONArray("value");
            System.out.printf("Found %d item(s)%n", arr.length());
            
            foldersList = new ArrayList<>();
            	
        	for(int j=0; j<arr.length(); j++) {
        		Map<String, String> localFolders = new TreeMap<>();
        		JSONObject item = arr.getJSONObject(j);
                String itemId = item.getString("id");
                String itemName = item.getString("name");
                String itemWebUrl = item.getString("webUrl");
                
                localFolders.put("id", itemId);
                localFolders.put("name", itemName);
                localFolders.put("webUrl", itemWebUrl);
                foldersList.add(localFolders);
        	}
            
        }
        return foldersList;
	 }
	
	public static boolean uploadFileInFolder(String tokenUrl ,String tenantId, String clientId, String clientSecret, String fileNames , String folderName, String subFolder) throws IOException{
		
		boolean isUploaded = false;
		
		Headers headers = getHeaders(tokenUrl,tenantId, clientId, clientSecret);
		String accessToken = headers.get("Authorization").split(" ")[1];		
		
		String siteId = getSiteId("https://graph.microsoft.com/v1.0/sites/jsberrylaw.sharepoint.com:/sites/FoundationAI",accessToken);
		System.out.println(siteId);
		
		String driveId = getDriveId(siteId,accessToken,headers);
		System.out.println(driveId);
		
		Map<String, String> foldersInDrive = getFoldersListInDrive(accessToken,driveId);
		System.out.println(foldersInDrive);
		
		String expectedFolderId = null;
		expectedFolderId = foldersInDrive.get(folderName);
		
		if(!subFolder.isEmpty()) {
			for(String fld : subFolder.split(",")) {
				List<Map<String, String>> foldersList = listFolderContents(driveId,expectedFolderId,accessToken);
				for(Map<String, String> map: foldersList) {
					if(map.get("name").equalsIgnoreCase(fld))
						expectedFolderId = map.get("id");
				}
			}
		}
		
		System.out.println(expectedFolderId);
		
		for(String f : fileNames.split(",")) {
			String filePath = FrameworkConstants.getUploadFilePath()+f;
			System.out.println(f);
			System.out.println(filePath);
			File file = new File(filePath);
	        byte[] fileBytes = Files.readAllBytes(file.toPath());
	        Response createResp = null;

	        JSONObject sessionBody = new JSONObject()
	            .put("@microsoft.graph.conflictBehavior", "fail")
	            .put("description", "description")
	            .put("name", file);

	        Request createReq = new Request.Builder()
	            .url("https://graph.microsoft.com/v1.0/drives/" + driveId +
	                 "/items/" + expectedFolderId + ":/" + f + ":/createUploadSession")
	            .addHeader("Authorization", "Bearer " + accessToken)
	            .addHeader("Content-Type", "application/json")
	            .post(RequestBody.create(sessionBody.toString(), MediaType.parse("application/json")))
	            .build();

	        createResp = new OkHttpClient().newCall(createReq).execute();
	        if (!createResp.isSuccessful()) 
	        	throw new IOException("Create session failed: " + createResp.code());
	        String sessionJson = createResp.body().string();
	        System.out.println(sessionJson);
	        String uploadUrl = new JSONObject(sessionJson).getString("uploadUrl");
	        System.out.println("Upload URL: " + uploadUrl);

	        Request uploadReq = new Request.Builder()
	            .url(uploadUrl)
	            .addHeader("Authorization", "Bearer " + accessToken)
	            .addHeader("Content-Type", "application/octet-stream")
	            .addHeader("Content-Length", String.valueOf(fileBytes.length))
	            .addHeader("Content-Range", "bytes 0-" + (fileBytes.length - 1) + "/" + fileBytes.length)
	            .put(RequestBody.create(fileBytes, MediaType.parse("application/octet-stream")))
	            .build();

	        Response uploadResp = new OkHttpClient().newCall(uploadReq).execute();
	        if (uploadResp.isSuccessful()) {
	        	isUploaded = true;
	        }
	        	
	        System.out.println("Upload response: " + uploadResp.body().string());
	   
	}	
		return isUploaded;
	}
}
