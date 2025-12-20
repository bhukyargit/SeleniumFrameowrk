package org.fai.gdriveutils;


import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.google.api.services.drive.Drive;

	public class GetFolderNameByID {
	   
	    public static final List<String> GetGdriveFolderNameByID(String googleFolderIdParent) throws IOException {

	        Drive driveService = GoogleDriveUtils.getDriveService();

	        String pageToken = null;
	        List<String> result = new ArrayList<String>();
	        String[] folderIDs = googleFolderIdParent.replace("[", "").replace("]", "").split(",");
	      
	        for(String folderID : folderIDs) {
		        do {
		            String res = driveService.files().get(folderID.trim())
		                    .setFields("name")
		                    .execute().getName();
		            result.add(res);
		        } while (pageToken != null);
	        }
	        return result;
	    }
}


