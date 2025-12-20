package org.fai.db;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.fai.constants.FrameworkConstants;
import org.fai.enums.PropertyEnums;
import org.fai.reports.FrameworkLogger;
import org.fai.utils.ReadProperties;
import org.json.simple.parser.ParseException;
import org.postgresql.util.PGobject;

import com.jcraft.jsch.JSchException;

public class DbOperations {

	static Connection con;
	static String configDetails ;
	static String optionalFields;
	static String category;
	static String subCategory;

	public static List<Map<String,String>> getFieldOrder(String customerName) {

		String query = "select distinct fsm.customer_subcategory ,mc.category_name ,mc.configurations->>'order' as configurations,fsm.file_name_convention->>'field_names' as fieldnames,fsm.file_name_convention->>'seperators' as seperators,fsm.external_tags from master_category mc, fai_subcategory_mapping fsm  where fsm.customer_name =? and mc.customer_id =(select customer_id from customer_master cm where cm.\"CustomerName\"=?) and mc.category_name =fsm.customer_category and fsm.is_delete is null order by mc.category_name , fsm.customer_subcategory"; 

		List<Map<String,String>> listCatMaps = null;
		ResultSetMetaData rsmd;
		Map<String, String>  mapTestDetails = null;
		try(ResultSet rs= getDataFromDB(customerName,query);) {
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			listCatMaps = new ArrayList<>();
			while (rs.next()) {
				mapTestDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					mapTestDetails.put(key, value);
					if(i==coulumnCount) {
						String allFields=stringToMap(mapTestDetails.get("configurations"),mapTestDetails.get("fieldnames"));
						mapTestDetails.put("fieldOrder", allFields);

					}
				}
				listCatMaps.add(mapTestDetails);
			}

			return listCatMaps;
		}catch(SQLException se){
			se.printStackTrace();
			return listCatMaps;

		}finally {
			listCatMaps=null;
			mapTestDetails=null;

		}



	}

	public static ResultSet getDataFromDB(String customerName,String query) {
		
		

		ResultSet rs = null;
		try {
		//	con = DBConnection.connectDatabase();
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
			else if(dbenv.equals("prod")) {
				con = DBConnection.connectProdDatabase();
			}
			else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, customerName);
			preparedStatement.setString(2, customerName);
			rs = preparedStatement.executeQuery();


		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (JSchException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();
				} catch (SQLException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}

		return rs;
	}

	@SuppressWarnings("removal")
	private static String stringToMap(String allFilds, String optionalFields){
		Map<Integer, String> dbFieldOrderMap = null;
		String[] optionsFlds;
		ArrayList<String> expFieldsList = new ArrayList<String>();
		ArrayList<String> finalOrderList = new ArrayList<String>();
		try {
			allFilds = allFilds.substring(1, allFilds.lastIndexOf('}'));
			optionalFields = optionalFields.substring(1, optionalFields.lastIndexOf(']'));
			dbFieldOrderMap = Arrays.stream(allFilds.split(","))
					.map(s -> s.split(":"))
					.collect(Collectors.toMap(s -> new Integer(s[1].trim().replace("\"","")), s -> s[0].trim().replace("\"","")));
			optionsFlds =optionalFields.split(",");


			expFieldsList.add(dbFieldOrderMap.get(2).trim().replace("\"",""));
			expFieldsList.add(dbFieldOrderMap.get(3).trim().replace("\"",""));
			expFieldsList.add(dbFieldOrderMap.get(4).trim().replace("\"",""));
			expFieldsList.add(dbFieldOrderMap.get(5).trim().replace("\"",""));
			expFieldsList.add(dbFieldOrderMap.get(6).trim().replace("\"",""));
			for(String opFld:optionsFlds) {
				expFieldsList.add(opFld.trim().replace("\"",""));
			}
			Iterator<Entry<Integer, String>>
			iterator = dbFieldOrderMap.entrySet().iterator();
			while (iterator.hasNext()) {
				boolean isExists=false;
				Map.Entry<Integer, String>
				entry
				= iterator.next();
				String sss= entry.getValue();
				// Check if this value is the required value
				for(String s:expFieldsList) {

					if (sss.equals(s)) {
						isExists=true;
					}
				}
				if(isExists==false)
					iterator.remove();
			}
			iterator = dbFieldOrderMap.entrySet().iterator();
			while (iterator.hasNext()) {

				Map.Entry<Integer, String>
				entry
				= iterator.next();
				String fieldName= entry.getValue();
				finalOrderList.add(fieldName);

			}
			return finalOrderList.toString();
		}
		finally {
			allFilds=null;
			optionalFields=null;
			dbFieldOrderMap=null;
			expFieldsList=null;
			finalOrderList=null;
		}


	}

	public static List<Map<String,String>> getFileNameFormat(String customerName) throws SQLException {
		String query = "select distinct mc.category_name ,fsm.customer_subcategory ,fsm.file_name_convention->>'field_names' as fieldnames,fsm.file_name_convention->>'seperators' as seperators from master_category mc, fai_subcategory_mapping fsm  where fsm.customer_name =? and mc.customer_id =(select customer_id from customer_master cm where cm.\"CustomerName\"=?) and mc.category_name =fsm.customer_category and fsm.is_delete is null order by mc.category_name , fsm.customer_subcategory";


		List<Map<String,String>> listCatMaps = new ArrayList<>();
		Map<String, String>  mapFileNameFormatDetails = null;
		List<String> fields;
		List<String> seperators;
		try(ResultSet rs= getDataFromDB(customerName,query);) {
			ResultSetMetaData rsmd=rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			while (rs.next()) {
				mapFileNameFormatDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					mapFileNameFormatDetails.put(key, value);
					if(i==coulumnCount) {
						fields=jsonToString(mapFileNameFormatDetails.get("fieldnames"));
						seperators = jsonToString(mapFileNameFormatDetails.get("seperators"));
						//String fielName = generateFileNameFormat(fields,seperators);
						mapFileNameFormatDetails.put("fileNameFields", fields.toString());
						mapFileNameFormatDetails.put("seperators", seperators.toString());

					}
				}
				listCatMaps.add(mapFileNameFormatDetails);
				
			}
			return listCatMaps;
		}finally {
			mapFileNameFormatDetails=null;
			fields=null;
			seperators=null;


		}

	}

	private static List<String> jsonToString(String fileNameFields) {

		String[] optionsFlds;
		fileNameFields = fileNameFields.substring(1, fileNameFields.lastIndexOf(']'));
		optionsFlds =fileNameFields.split(",");
		ArrayList<String> expFieldsList = new ArrayList<String>();
		try {
			for(String opFld:optionsFlds) {
				String tmp = opFld.trim();
				expFieldsList.add(tmp);
			}
			return expFieldsList;
		}finally {
			optionsFlds=null;
			fileNameFields=null;
			optionsFlds=null;
			expFieldsList=null;
		}
	}

	public static List<Map<String,String>> getFileNameFormatForSpecificCat(String customerName,String docType) throws SQLException, ClassNotFoundException, ParseException, JSchException {
		String query = "select fsm.file_name_convention->>'field_names' as fieldnames,fsm.file_name_convention->>'seperators' "
				+ "as seperators from fai_subcategory_mapping fsm  where customer_name =? and customer_subcategory =?";


		List<Map<String,String>> listCatMaps = new ArrayList<>();
		Map<String, String>  mapFileNameFormatDetails = null;
		List<String> fields;
		List<String> seperators;
		String dbenv = ReadProperties.get(PropertyEnums.DBENV);
		if(dbenv.equals("uat")) {
			con = DBConnection.connectUATDatabase();
		}
			else {
				con = DBConnection.connectDatabase();
			}
		PreparedStatement preparedStatement = con.prepareStatement(query);
		preparedStatement.setString(1, customerName);
		preparedStatement.setString(2, docType);
		ResultSet rs = preparedStatement.executeQuery();

		try {
			ResultSetMetaData rsmd=rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			while (rs.next()) {
				mapFileNameFormatDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					mapFileNameFormatDetails.put(key, value);
					if(i==coulumnCount) {
						fields=jsonToString(mapFileNameFormatDetails.get("fieldnames"));
						seperators = jsonToString(mapFileNameFormatDetails.get("seperators"));
						//String fielName = generateFileNameFormat(fields,seperators);
						mapFileNameFormatDetails.put("fileNameFields", fields.toString());
						mapFileNameFormatDetails.put("seperators", seperators.toString());

					}
				}
				listCatMaps.add(mapFileNameFormatDetails);

			}
			return listCatMaps;
		}finally {
			mapFileNameFormatDetails=null;
			fields=null;
			seperators=null;


		}

	}

	public static String getCustomerID(String customerName, String queueName) {

		String query = "select user_id from user_master where \"Email\" like '%intake%' and \"UserName\" =? and customer_id =(select customer_id from customer_master cm where cm.\"CustomerName\"=?)";
		
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		String customerID = null;
		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, queueName);
			preparedStatement.setString(2, customerName);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			while (rs.next()) {

				for(int i=1;i<=coulumnCount;i++) {

					customerID = rs.getString(i);


				}
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();
					rs.close();
				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}



		return customerID;
	}

	public static List<Map<String,String>> getOutputFileDetails(String fileName) {

		String query= "select documnt_class ,res_json->'Document Type'->'value' as subcat,output_file_name, output_file_status,modified_date  from document_classification dc where case_id =(select case_id from case_master cm  where file_name =? order by last_modified  desc limit 1) and isvalidated  is true";

		ResultSet rs = null;
		ResultSetMetaData rsmd;

		List<Map<String,String>> listDBdoc = null;
		Map<String, String>  dbdocdetails = null;
		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, fileName);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			listDBdoc = new ArrayList<>();
			while (rs.next()) {
				dbdocdetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {

					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					dbdocdetails.put(key, value);

				}
				listDBdoc.add(dbdocdetails);
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();
					rs.close();
				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}



		return listDBdoc;
	}

	public static boolean checkforFilestatus(String fileName) {

		String query="select count(*)  from document_classification dc where case_id =(select case_id from case_master cm  where file_name =? order by last_modified  desc limit 1) and output_file_name is not null";
		boolean isStatusUpdated = false;
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, fileName);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();

			while (rs.next()) {

				for(int i=1;i<=coulumnCount;i++) {
					String value = rs.getString(i);
					if(value.equals("0")) {
						isStatusUpdated=false;
					}else {
						isStatusUpdated=true;
						break;
					}

				}

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();
					rs.close();
				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}



		return isStatusUpdated;
	}

	public static List<Map<String,String>> getEmailForIngestion() {


		String query = "select email from emlingestion_test_details etd where ingestionmethod in('Google Mail','AWS SES')";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> queueDetailsList = null;
		Map<String, String>  queueDetailsMap = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PreparedStatement preparedStatement = con.prepareStatement(query);

			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			queueDetailsList = new ArrayList<>();
			while (rs.next()) {
				queueDetailsMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {

					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					queueDetailsMap.put(key, value);


				}
				queueDetailsList.add(queueDetailsMap);
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();
					rs.close();
				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}
		return queueDetailsList;
	}

	public static List<Map<String,String>> getDetailsForIngestion() {

		String query = "select user_id,customer_id,\"Email\" from user_master um where \"Email\" like '%@file-intake.foundationai.com%' or \"Email\" like '%faxes%' or \"Email\" like '%eams%' or \"Email\" like '%scans%' order by customer_id";


		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> queueDetailsList = null;
		Map<String, String>  queueDetailsMap = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PreparedStatement preparedStatement = con.prepareStatement(query);

			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			queueDetailsList = new ArrayList<>();
			while (rs.next()) {
				queueDetailsMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {

					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					queueDetailsMap.put(key, value);


				}
				queueDetailsList.add(queueDetailsMap);
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();
					rs.close();
				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}
		return queueDetailsList;
	}

	public static List<Map<String,String>> getEmailIngestedFilestatus(String fileName,Date date){
		//List<Map<String,String>> eIngestedDetailsList = null;

		String allFileStatusquery = "select customer_id ,queue_name ,status,count(*) from case_master cm where file_name like ? and uploaded_date > ? group by customer_id ,queue_name ,status";



		//String nonAVStatusQuery ="select customer_id ,queue_name ,status,count(*) from case_master cm where file_name like ? and status  <> 'Awaiting Validation' group by customer_id ,queue_name ,status";
		///fileName = 	
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> fileStatusList = null;
		Map<String, String>  fileStatusMap = null;

		try {
			con = ProdDBConnection.connectDatabase();
			PreparedStatement preparedStatement = con.prepareStatement(allFileStatusquery);
			preparedStatement.setString(1, fileName);
			preparedStatement.setDate(2, date);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			fileStatusList = new ArrayList<>();
			while (rs.next()) {

				fileStatusMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					fileStatusMap.put(key, value);


				}
				fileStatusList.add(fileStatusMap);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}



		return fileStatusList;


	}

	public static List<Map<String,String>> insertIngestionDetails() {

		String query = "select user_id,customer_id,\"Email\" from user_master um where \"Email\" like '%@file-intake.foundationai.com%' or \"Email\" like '%faxes%' or \"Email\" like '%eams%' or \"Email\" like '%scans%'";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> queueDetailsList = null;
		Map<String, String>  queueDetailsMap = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			queueDetailsList = new ArrayList<>();
			while (rs.next()) {
				queueDetailsMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {

					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					queueDetailsMap.put(key, value);


				}
				queueDetailsList.add(queueDetailsMap);
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();
					rs.close();
				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}
		return queueDetailsList;
	}

	public static void updatEmailIngestionDetails(String fileName, Timestamp timestamp , String email,String status) {

		String query = "update emlingestion_test_details set filename =? ,createdate=?,emailstatus=? where email=?";


		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, fileName);
			preparedStatement.setTimestamp(2, timestamp);
			preparedStatement.setString(3, status);
			preparedStatement.setString(4, email);
			int count = preparedStatement.executeUpdate();
			if(count==0) {
				FrameworkLogger.logInfo("No rows updated");
			}else
				FrameworkLogger.logInfo(count+" rows updated");

		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}


	}

	public static void updateFileDeletionStatus(String status, String customername,String queueName) {

		String query = "update emlingestion_test_details set status  =? where customername =? and queuename =?";


		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, status);
			preparedStatement.setString(2, customername);
			preparedStatement.setString(3, queueName);
			int count = preparedStatement.executeUpdate();
			if(count==0) {
				FrameworkLogger.logInfo("No rows updated");
			}else
				FrameworkLogger.logInfo(count+" rows updated");

		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}


	}

	public static String getCountofEmailsIngested(String emailStatus) {
		String query = "select coalesce(count(1)) from emlingestion_test_details where emailstatus =?";
		ResultSet rs = null;

		String count = null ;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}

			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, emailStatus);
			rs = preparedStatement.executeQuery();

			while (rs.next()) {

				count = rs.getString("coalesce");

			}


		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();
					rs.close();
				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}


		return count;
	}

	public static List<Map<String,String>> getClientIds(){
		String query = "select distinct  clientid,clientname  from duplicatefiledetails etd order by clientid ";


		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> clientIdsList = null;
		Map<String, String>  clientIdsMap = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PreparedStatement preparedStatement = con.prepareStatement(query);

			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			clientIdsList = new ArrayList<>();
			while (rs.next()) {
				clientIdsMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {

					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					clientIdsMap.put(key, value);


				}
				clientIdsList.add(clientIdsMap);
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();
					rs.close();
				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}
		return clientIdsList;
	}

	public static List<Map<String,String>> getEMLFileDetails(String fileName,int customerID) {

		String query = "select status, file_name ,id ,to_char(email_timestamp,'yyyy-MM-dd') as email_timestamp  from email_ingestion ei where file_name =? and customer_id =?";


		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> fileStatusList = null;
		Map<String, String>  fileIdsMap = null;

		try {
			
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, fileName);
			preparedStatement.setInt(2, customerID);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			fileStatusList = new ArrayList<>();
			while (rs.next()) {
				fileIdsMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {

					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					fileIdsMap.put(key, value);


				}
				fileStatusList.add(fileIdsMap);
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();
					rs.close();
				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			ProdDBConnection.disconnectTunnel();
		}
		return fileStatusList;


	}

	public static List<Map<String,String>> getDuplicateFileDetails(String fileName,String queue){

		String query = "select file_name,file_path,user_id ,ingested_by ,status,pages ,to_char(uploaded_date,'yyyy-MM-dd') as uploaded_date from case_master cm where file_name like ? and cm.user_id = ?";


		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> fileStatusList = null;
		Map<String, String>  fileIdsMap = null;

		try {
			con = ProdDBConnection.connectDatabase();
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, fileName);
			preparedStatement.setInt(2, Integer.valueOf(queue));
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			fileStatusList = new ArrayList<>();
			while (rs.next()) {
				fileIdsMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {

					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					fileIdsMap.put(key, value);


				}
				fileStatusList.add(fileIdsMap);
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();
					rs.close();
				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			ProdDBConnection.disconnectTunnel();
		}
		return fileStatusList;


	}

	public static List<Map<String,String>> getUserDetails(String emailtatus,String fileStatus){
		//List<Map<String,String>> eIngestedDetailsList = null;


		String allFileStatusquery = "select username , password,filename,profilename,customername,queuename from emlingestion_test_details etd where emailstatus =? and status is null";



		//String nonAVStatusQuery ="select customer_id ,queue_name ,status,count(*) from case_master cm where file_name like ? and status  <> 'Awaiting Validation' group by customer_id ,queue_name ,status";
		///fileName = 	
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> fileStatusList = null;
		Map<String, String>  fileStatusMap = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PreparedStatement preparedStatement = con.prepareStatement(allFileStatusquery);
			preparedStatement.setString(1, emailtatus);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			fileStatusList = new ArrayList<>();
			while (rs.next()) {

				fileStatusMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					fileStatusMap.put(key, value);


				}
				fileStatusList.add(fileStatusMap);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}



		return fileStatusList;


	}

	public static int updateQueueInformation(int customerID,String queueName,String queueInfo) {

		String query = "update task_queues set queue_information =? where customer_id =? and queue_name =?";
		int count = 0;
		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, queueInfo);
			preparedStatement.setInt(2, customerID);
			preparedStatement.setString(3, queueName);
			count = preparedStatement.executeUpdate();

		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}

		return count;
	}

	
	public static List<Map<String,String>> getDocClassificationForFile(String fileName){

		String allFileStatusquery = "select case_id ,document_classification_id,id  from document_classification dc where case_id =(select case_id  from case_master where file_name =? and status ='Validated' and file_status is null) and isvalidated =true";

		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> docClassficationDetailsList = null;
		Map<String, String>  docClassficationDetails = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(allFileStatusquery);
			preparedStatement.setString(1, fileName);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			docClassficationDetailsList = new ArrayList<>();
			while (rs.next()) {

				docClassficationDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					docClassficationDetails.put(key, value);


				}
				docClassficationDetailsList.add(docClassficationDetails);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return docClassficationDetailsList;

	}
	
	public static List<Map<String,String>> getDIAuditDetails(int caseid , String docid){

		String allFileStatusquery = "select case_id,doc_id,api_id,response_code,response_message  from di_audit da where case_id =?";

		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> docAuditList = null;
		Map<String, String>  docAuditDetails = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(allFileStatusquery);
			preparedStatement.setInt(1, caseid);
			//preparedStatement.setString(2, docid);
			
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			docAuditList = new ArrayList<>();
			while (rs.next()) {

				docAuditDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					docAuditDetails.put(key, value);


				}
				docAuditList.add(docAuditDetails);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			
			DBConnection.disconnectTunnel();
		}



		return docAuditList;

	}

	public static Map<String, String> getSingleQueueInformation(String customerID,String queueName){
		String taskQueuesquery = "select queue_information from task_queues where customer_id =? and queue_name =?";

		ResultSet rs = null;
		ResultSetMetaData rsmd;
		Map<String, String> queueInfo = new TreeMap<>();
		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(taskQueuesquery);
			preparedStatement.setInt(1, Integer.valueOf(customerID));
			preparedStatement.setString(2, queueName);
			
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			while (rs.next()) {
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					queueInfo.put(key, value);
				}
			}
			}catch(SQLException se) {
				se.printStackTrace();
			} catch (ClassNotFoundException e) {

				e.printStackTrace();
			} catch (ParseException e) {

				e.printStackTrace();
			} catch (JSchException e) {

				e.printStackTrace();
			}finally {

				if(Objects.nonNull(con)) {
					try {
						con.close();

					} catch (SQLException e) {

						e.printStackTrace();
					}
					if(Objects.nonNull(rs)) {
						try {
							rs.close();
						} catch (SQLException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
					}
				}
				
				DBConnection.disconnectTunnel();
			}
			return queueInfo;
			
		}

	
	public static List<Map<String,String>> getQueueInformation(int customerID,String queueName){

		String allFileStatusquery = "select queue_information from task_queues where customer_id =? and queue_name =?";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> queueInfoList = null;
		Map<String, String>  fileStatusMap = null;


		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}

			PreparedStatement preparedStatement = con.prepareStatement(allFileStatusquery);
			preparedStatement.setInt(1, customerID);
			preparedStatement.setString(2, queueName);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			queueInfoList = new ArrayList<>();
			while (rs.next()) {

				fileStatusMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					fileStatusMap.put(key, value);

				}
				queueInfoList.add(fileStatusMap);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}

			DBConnection.disconnectTunnel();
		}

		return queueInfoList;
	}
	public static List<Map<String,String>> getOcrJobID(String fileName) throws SQLException {
		String query = "select ocr_job_id,ocr_job_status from case_master cm where file_name=?";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> fileStatusList = null;
		Map<String, String>  fileStatusMap = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, fileName);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			fileStatusList = new ArrayList<>();
			while (rs.next()) {

				fileStatusMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					fileStatusMap.put(key, value);


				}
				fileStatusList.add(fileStatusMap);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return fileStatusList;



	}
	public static List<Map<String,String>> getExceptionDetails(String fileName) throws SQLException {
		String query = "select \"exception\"  from exception_logs el where file_name like CONCAT( '%',?,'%')";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> fileStatusList = null;
		Map<String, String>  fileStatusMap = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, fileName);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			fileStatusList = new ArrayList<>();
			while (rs.next()) {

				fileStatusMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					fileStatusMap.put(key, value);


				}
				fileStatusList.add(fileStatusMap);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return fileStatusList;



	}
	
	public static List<Map<String,String>> getDownstreamRowCount(int userID) throws SQLException {
		String query = "select id  from downstream_status ds where created_by =? order by id desc  limit 1";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> fileStatusList = null;
		Map<String, String>  fileStatusMap = null;

		try {
					con = DBConnection.connectDatabase();
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setInt(1, userID);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			fileStatusList = new ArrayList<>();
			while (rs.next()) {

				fileStatusMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					fileStatusMap.put(key, value);


				}
				fileStatusList.add(fileStatusMap);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return fileStatusList;

	}
	public static List<Map<String,String>> getIngestionFilesDetails(int customerId , String queueName, String fileName){

		String allFileStatusquery = "select id,customer_id,user_id,queue_name,file_path,file_extension,ingestion_status  from ingestion_files if2 where customer_id = ? and queue_name = ? and file_path like ? and ingestion_status not in ('Deleted') order by id desc limit 1";
		
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> IngestionList = null;
		Map<String, String>  ingestedDocDetails = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PreparedStatement preparedStatement = con.prepareStatement(allFileStatusquery);
			preparedStatement.setInt(1, customerId);
			preparedStatement.setString(2, queueName);
			preparedStatement.setString(3, "%" + fileName + "%");
			
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			IngestionList = new ArrayList<>();
			while (rs.next()) {

				ingestedDocDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					ingestedDocDetails.put(key, value);


				}
				IngestionList.add(ingestedDocDetails);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			
			DBConnection.disconnectTunnel();
		}
		return IngestionList;
	}
	public static List<Map<String,String>> getUserDetailsfromUserMaster(String email){


		String userDetQuery = "select customer_id,\"UserName\",\"Email\",\"PhoneNumber\",\"UserRole\",\"ActivationStatus\",\"user_group\"  from user_master where \"Email\" = ? and \"ActivationStatus\" = true";

		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> userList = null;
		Map<String, String>  userMap = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PreparedStatement preparedStatement = con.prepareStatement(userDetQuery);
			preparedStatement.setString(1, email);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			userList = new ArrayList<>();
			while (rs.next()) {

				userMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					userMap.put(key, value);


				}
				userList.add(userMap);
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return userList;
	}
	
	public static List<Map<String,String>> getMappingInfo(String customerName) throws SQLException {
		String query = "select office from bbb.public.mapping_info mi where matter_id =?";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> fileStatusList = null;
		Map<String, String>  fileStatusMap = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectCustomerDatabase(customerName);
			}
				else {
					con = DBConnection.connectCustomerDatabase(customerName);
				}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, "FILE0001testing");
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();System.out.println("Here1" + rsmd);
			int coulumnCount = rsmd.getColumnCount();
			fileStatusList = new ArrayList<>();
			while (rs.next()) {

				fileStatusMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					fileStatusMap.put(key, value);
				}
				fileStatusList.add(fileStatusMap);
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return fileStatusList;
	}

	public static List<Map<String, String>> getLogsforLegacyCustomer(int caseId) {
		String query = "select * from downstream_status ds  where downstream_type ='legacy' and doc_id= (select id from document_classification dc where case_id =? and documnt_class <> 'Trash')";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> legacyStatusList = null;
		Map<String, String>  legacyStatusMap = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setInt(1, caseId);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			legacyStatusList = new ArrayList<>();
			while (rs.next()) {

				legacyStatusMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					legacyStatusMap.put(key, value);


				}
				legacyStatusList.add(legacyStatusMap);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return legacyStatusList;
	}
	
	public static List<Map<String, String>> getUserID( int customerId,String emailId1,String emailId2, String emailId3) {
		String query = "select user_id  from user_master um where customer_id = ? and \"Email\" in ( ?,?,?)";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> IngestionStatusList = null;
		Map<String, String>  IngestionStatusMap = null;

		try {
					con = DBConnection.connectDatabase();
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setInt(1, customerId);
			preparedStatement.setString(2,emailId1);
			preparedStatement.setString(3,emailId2);
			preparedStatement.setString(4,emailId3);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			IngestionStatusList = new ArrayList<>();
			while (rs.next()) {

				IngestionStatusMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					IngestionStatusMap.put(key, value);


				}
				IngestionStatusList.add(IngestionStatusMap);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return IngestionStatusList;
	}
	
	public static List<Map<String, String>> getIngestedFileStatus( String fileName) {
		String query = "select ingestion_status,user_id  from ingestion_files if2   where  file_path like CONCAT( '%',?,'%') order by id desc limit 1";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> IngestionStatusList = null;
		Map<String, String>  IngestionStatusMap = null;

		try {
					con = DBConnection.connectDatabase();
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, fileName);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			IngestionStatusList = new ArrayList<>();
			while (rs.next()) {

				IngestionStatusMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					IngestionStatusMap.put(key, value);


				}
				IngestionStatusList.add(IngestionStatusMap);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return IngestionStatusList;
	}
	public static int updateQueueInfoBatchConfig(int customerID,String queueName,String queueInfo,String config) {

		String query = "update task_queues  set queue_information = JSONB_SET(queue_information ::jsonb, ?, ?) where queue_name =? and customer_id = ?";
		
		PGobject jsonObject = new PGobject();
		
		 
		int count = 0;
		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			 jsonObject.setType(config);
			 jsonObject.setValue(queueInfo);
			 preparedStatement.setObject(1, jsonObject);
			preparedStatement.setInt(2, customerID);
			preparedStatement.setString(3, queueName);
			count = preparedStatement.executeUpdate();

		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}

		return count;
	}
	
	public static int removeQueueInfoConfig(int customerID,String queueName,String config) {

		String query = "UPDATE task_queues SET queue_information = queue_information::jsonb - ? where queue_name = ? and customer_id = ?;";
		int count = 0;
		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, config);
			preparedStatement.setString(2, queueName);
			preparedStatement.setInt(3, customerID);
			count = preparedStatement.executeUpdate();

		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}

		return count;
	}
	
	public static List<Map<String, String>> docClassificationDetails( String fileName) {
		String query = "select * from document_classification dc where case_id  = (select case_id  from case_master where file_name like  CONCAT( '%',?,'%')  and file_status is null and status = 'In Progress')and documnt_class  <> 'Trash'";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> docClassificationList = null;
		Map<String, String>  docClassificationMap = null;

		try {
					con = DBConnection.connectDatabase();
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, fileName);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			docClassificationList = new ArrayList<>();
			while (rs.next()) {

				docClassificationMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					docClassificationMap.put(key, value);


				}
				docClassificationList.add(docClassificationMap);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return docClassificationList;
	}
	
	public static List<Map<String,String>> getMappingInfo(String customerName, String matterId) throws SQLException {
		String query = "select office,status from "+customerName+".public.mapping_info mi where matter_id =?";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> mappingInfoList = null;
		Map<String, String>  mappingInfoMap = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectCustomerDatabase(customerName);
			}
				else {
					con = DBConnection.connectCustomerDatabase(customerName);
				}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, matterId);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			mappingInfoList = new ArrayList<>();
			while (rs.next()) {

				mappingInfoMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					mappingInfoMap.put(key, value);
				}
				mappingInfoList.add(mappingInfoMap);
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return mappingInfoList;
	}

	public static List<Map<String, String>> gettaskQueueDetails( int customerID) {
		String query = "SELECT * FROM public.task_queues WHERE customer_id = ?";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> taskQueueList = null;
		Map<String, String>  taskQueueMap = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")){
				con = ProdDBConnection.connectDatabase();
			}else {
					con = DBConnection.connectDatabase();
				}
			
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setInt(1, customerID);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			taskQueueList = new ArrayList<>();
			while (rs.next()) {

				taskQueueMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					taskQueueMap.put(key, value);
				}
				taskQueueList.add(taskQueueMap);
			}
			}catch(SQLException se) {
				se.printStackTrace();
			} catch (ClassNotFoundException e) {

				e.printStackTrace();
			} catch (ParseException e) {

				e.printStackTrace();
			} catch (JSchException e) {

				e.printStackTrace();
			}finally {

				if(Objects.nonNull(con)) {
					try {
						con.close();

					} catch (SQLException e) {

						e.printStackTrace();
					}
					if(Objects.nonNull(rs)) {
						try {
							rs.close();
						} catch (SQLException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
					}
				}
				DBConnection.disconnectTunnel();
			}
			return taskQueueList;
		}

	
	public static int updateMappingInfo(String customerName, String matterId, String office) throws SQLException {
		String query = "UPDATE "+customerName+".public.mapping_info mi SET office=? where matter_id =?";
		int count = 0;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectCustomerDatabase(customerName);
			}
				else {
					con = DBConnection.connectCustomerDatabase(customerName);
				}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, office);
			preparedStatement.setString(2, matterId);
			count = preparedStatement.executeUpdate();
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}
		return count;
	}

	
	public static void main(String[] args) {
		 FrameworkConstants.setConfigFilePath("configEDG.properties");
		 getDIAuditDetails(91311,"627634");
		
		
	}
	
	public static List<Map<String, String>> getExceptionLogs(String fileName) {
		String query = "select queue_name ,\"exception\" ,exception_trace  from exception_logs el where file_name=?";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> exceptionLogsList = null;
		Map<String, String>  exceptionLogMap = null;

		try {
			con = DBConnection.connectDatabase();
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, fileName);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			exceptionLogsList = new ArrayList<>();
			while (rs.next()) {

				exceptionLogMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					exceptionLogMap.put(key, value);


				}
				exceptionLogsList.add(exceptionLogMap);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return exceptionLogsList;
	}
	
	
	public static int updateAttorneyActiveInactive(String customerName, boolean status, String email) throws SQLException {
		String query = "UPDATE "+customerName+".public.attorney_details SET status=? WHERE email = ?";
		int count = 0;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectCustomerDatabase(customerName);
			}
				else {
					con = DBConnection.connectCustomerDatabase(customerName);
				}
			
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setBoolean(1, status);
			preparedStatement.setString(2, email);
			System.out.println(preparedStatement);
			count = preparedStatement.executeUpdate();
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {
			
			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}
		return count;
	}
	public static int updateConfig(int customerID,String queueName,String configurations,String config) {

		String query = "update master_category  set configurations = JSONB_SET(configurations ::jsonb, '{order}',?::jsonb) where queue_name =? and customer_id = ?";
		int count = 0;
		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PGobject jsonObject = new PGobject();
			PreparedStatement preparedStatement = con.prepareStatement(query);
			 jsonObject.setType("jsonb");
			 jsonObject.setValue(configurations);
			 preparedStatement.setObject(1, jsonObject);
			preparedStatement.setString(2, queueName);
			preparedStatement.setInt(3, customerID);
			count = preparedStatement.executeUpdate();

		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}

		return count;
	}
	
	public static int updateCustomerConfigCustomerMaster(int customerID,String configurations,String config,String value,String queue) {
		String query = "";
		if(queue.isEmpty()) {
		 query = "update customer_master  set customer_config  = JSONB_SET(customer_config ::jsonb, ?::text[],?::jsonb) where  customer_id = ?";
		}else {
		 query = "update customer_master  set customer_config  = JSONB_SET(customer_config ::jsonb, ?::text[],?::jsonb) where  customer_id = ?";
		}
		int count = 0;
		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}
			PGobject jsonObject = new PGobject();
			PreparedStatement preparedStatement = con.prepareStatement(query);
			 jsonObject.setType("jsonb");
			 preparedStatement.setString(1,config);
			 jsonObject.setValue(value);
			 preparedStatement.setObject(2,jsonObject);
			preparedStatement.setInt(3, customerID);
			count = preparedStatement.executeUpdate();

		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}

		return count;
	}
	public static List<Map<String, String>> getEmailRequestDetails() {
		
		String query = "select * from email_request order by request_id desc limit 1";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> emailRequestDetailsList = null;
		Map<String, String>   emailRequestDetailsMap = null;

		try {
			con = DBConnection.connectDatabase();
			PreparedStatement preparedStatement = con.prepareStatement(query);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			emailRequestDetailsList = new ArrayList<>();
			while (rs.next()) {

				emailRequestDetailsMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					emailRequestDetailsMap.put(key, value);
				}
				emailRequestDetailsList.add(emailRequestDetailsMap);
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return emailRequestDetailsList;
		
		
	}
	public static List<Map<String, String>> getEmailSubjectEMailTypeRegTable() {
		String query = "SELECT email_subject FROM email_type_registration;";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> emailSubList = null;
		Map<String, String>  emailSub = null;

		try {
			con = DBConnection.connectDatabase();
			PreparedStatement preparedStatement = con.prepareStatement(query);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			emailSubList = new ArrayList<>();
			while (rs.next()) {

				emailSub = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					emailSub.put(key, value);


				}
				emailSubList.add(emailSub);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return emailSubList;
	}
	
	public static List<Map<String,String>> getTaxonomyDetails(String customerName) {
		String query = "select mc.category_name, fsm.fai_category ,fsm.customer_subcategory ,fsm.external_tags ,fsm.file_name_convention->>'field_names' as fieldnames,fsm.file_name_convention->>'seperators' as seperators from master_category mc, fai_subcategory_mapping fsm  where fsm.customer_name = ? and mc.customer_id =(select customer_id from customer_master cm where cm.\"CustomerName\" =?) and mc.category_name =fsm.customer_category and fsm.is_delete is null order by mc.category_name , fsm.customer_subcategory;";
		List<Map<String,String>> listCatMaps = null;
		ResultSetMetaData rsmd;
		Map<String, String>  mapTestDetails = null;
		try(ResultSet rs= getDataFromDB(customerName,query);) {
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			listCatMaps = new ArrayList<>();
			while (rs.next()) {
				mapTestDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					mapTestDetails.put(key, value);
					if(i==coulumnCount) {
						String allFields=stringToMap(mapTestDetails.get("configurations"),mapTestDetails.get("fieldnames"));
						mapTestDetails.put("fieldOrder", allFields);

					}
				}
				listCatMaps.add(mapTestDetails);
			}

			return listCatMaps;
		}catch(SQLException se){
			se.printStackTrace();
			return listCatMaps;

		}finally {
			listCatMaps=null;
			mapTestDetails=null;

		}

	}

	
	public static List<Map<String, String>> getAPIMappingTableInfo(String customerName, String catName, String queueName) {
		String query = "select * from api_mapping where customer_name = ? and category_name = ? and queue_name = ?";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> apiMappingInfoList = null;
		Map<String, String>  apiMappingInfoMap = null;

		try {
			con = DBConnection.connectDatabase();
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, customerName);
			preparedStatement.setString(2, catName);
			preparedStatement.setString(3, queueName);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			apiMappingInfoList = new ArrayList<>();
			while (rs.next()) {

				apiMappingInfoMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					apiMappingInfoMap.put(key, value);
				}
				apiMappingInfoList.add(apiMappingInfoMap);
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (JSchException e) {
			e.printStackTrace();
		}finally {
			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return apiMappingInfoList;
	}
	
	public static Map<String, String> getCustomerConfig(int customerID) {
		String query = "select customer_config from customer_master where customer_id = ?";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		Map<String, String>  customerConfigMap = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")){
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setInt(1, customerID);
			
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			while (rs.next()) {

				customerConfigMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					customerConfigMap.put(key, value);
				}
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (JSchException e) {
			e.printStackTrace();
		}finally {
			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return customerConfigMap;
	}
	
	
	public static List<Map<String,String>> getEMAILIngestionDetails(String emailSubject,int customerID) {

		String query = "select status, file_name ,id ,to_char(email_timestamp,'yyyy-MM-dd') as email_timestamp  from email_ingestion ei where email_subject = ? and customer_id =? order by id desc limit 1";


		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> fileStatusList = null;
		Map<String, String>  fileIdsMap = null;

		try {
			con = ProdDBConnection.connectDatabase();
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, emailSubject);
			preparedStatement.setInt(2, customerID);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			fileStatusList = new ArrayList<>();
			while (rs.next()) {
				fileIdsMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {

					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					fileIdsMap.put(key, value);


				}
				fileStatusList.add(fileIdsMap);
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();
					rs.close();
				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			ProdDBConnection.disconnectTunnel();
		}
		return fileStatusList;

	}
	
	public static List<Map<String,String>> getUserDetailsOfCustomerfromUserMaster(int customerId){


		String userDetQuery = "select customer_id,\"UserName\",\"Email\",\"PhoneNumber\",\"UserRole\",\"ActivationStatus\",\"user_group\"  from user_master where \"customer_id\" = ? and \"ActivationStatus\" = true";

		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> userList = null;
		Map<String, String>  userMap = null;
		String dbenv = ReadProperties.get(PropertyEnums.DBENV);

		try {
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(userDetQuery);
			preparedStatement.setInt(1, customerId);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			userList = new ArrayList<>();
			while (rs.next()) {

				userMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					userMap.put(key, value);
				}
				userList.add(userMap);
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (JSchException e) {
			e.printStackTrace();
		}finally {
			if(Objects.nonNull(con)) {
				try {
					con.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			if(dbenv.equals("prod")) {
				ProdDBConnection.disconnectTunnel();;
			}else {
				DBConnection.disconnectTunnel();
			}
		}
		return userList;
	}
	
	public static List<Map<String,String>> getpipeLineMasterData(int apiID){

		String allFileStatusquery = "SELECT * FROM pipeline_master WHERE api_id = ? ORDER BY pipeline_id,api_id";

		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> pipeLineDataList = null;
		Map<String, String>  pipeLineDataDetails = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(allFileStatusquery);
			preparedStatement.setInt(1, apiID);
			
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			pipeLineDataList = new ArrayList<>();
			while (rs.next()) {

				pipeLineDataDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					pipeLineDataDetails.put(key, value);


				}
				pipeLineDataList.add(pipeLineDataDetails);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			
			DBConnection.disconnectTunnel();
		}
		return pipeLineDataList;
	}
	
	public static List<Map<String,String>> getCustomerPreferences(int customerID) {
		
		String query = "select * from customer_preferences where customer_id = ?";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		
//		Map<String, String>  cutomerPreferenceDetails = null;
		List<Map<String,String>>  customerPreferenceList = null;
		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setInt(1, customerID);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			customerPreferenceList = new ArrayList<>();
			while (rs.next()) {
				 Map<String, String> cutomerPreferenceDetails = new TreeMap<>();
				
				for(int i=1;i<=coulumnCount;i++) {
					
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					  System.out.println("Column: " + key + ", Value: " + value);
					cutomerPreferenceDetails.put(key, value);
					
				}
				customerPreferenceList.add(cutomerPreferenceDetails);
				  System.out.println("Row added: " + cutomerPreferenceDetails);

			}
			System.out.println("Total rows processed: " + customerPreferenceList.size());
			System.out.println("Total rows fetched: " + customerPreferenceList);
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (JSchException e) {
			e.printStackTrace();
		}finally {
			if(Objects.nonNull(con)) {
				try {
					con.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return customerPreferenceList;
	}
	
	public static List<Map<String,String>> getKeycloakClientMapping(int customerID) {
		
		String query = "select * from keycloak_client_mapping where customer_id = ?";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>>  KeycloakClientMappingList = null;
		Map<String, String>  KeycloakClientMappingDetails = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setInt(1, customerID);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			KeycloakClientMappingList = new ArrayList<>();
			while (rs.next()) {

				KeycloakClientMappingDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					KeycloakClientMappingDetails.put(key, value);

				}
				KeycloakClientMappingList.add(KeycloakClientMappingDetails);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (JSchException e) {
			e.printStackTrace();
		}finally {
			if(Objects.nonNull(con)) {
				try {
					con.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return KeycloakClientMappingList;
	}

	public static List<Map<String,String>> getfeatureMasterdetails(int customerID,String role){
		
		String featureDetailsquery = "select *  from feature_master fm where feature_id in (SELECT feature_id  FROM public.customer_role_feature_mapping x\r\n"
				+ "WHERE  role_id = (SELECT role_id FROM public.customer_roles x\r\n"
				+ "WHERE customer_id = ? and customer_role = ?));";
	
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> featureDescList = null;
		Map<String, String>  featureDescDetailsMap = null;
	
		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(featureDetailsquery);
			preparedStatement.setInt(1, customerID);
			preparedStatement.setString(2, role);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			featureDescList = new ArrayList<>();
			while (rs.next()) {
	
				featureDescDetailsMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					featureDescDetailsMap.put(key, value);
	
	
				}
				featureDescList.add(featureDescDetailsMap);
	
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {
	
			e.printStackTrace();
		} catch (ParseException e) {
	
			e.printStackTrace();
		} catch (JSchException e) {
	
			e.printStackTrace();
		}finally {
	
			if(Objects.nonNull(con)) {
				try {
					con.close();
	
				} catch (SQLException e) {
	
					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			
			DBConnection.disconnectTunnel();
		}
		return featureDescList;
	}
	
			public static int updateLedgerDueDays(int customerID, String ledgerTag, String dueDays) {
				
				String query = "UPDATE public.customer_preferences SET preference_value = jsonb_set(preference_value::jsonb,?::text[],?::jsonb)::json WHERE preference_name = 'Email Notification' AND customer_id = ?";
				int count = 0;
				try {
					String dbenv = ReadProperties.get(PropertyEnums.DBENV);
					if(dbenv.equals("uat")) {
						con = DBConnection.connectUATDatabase();
					}else if(dbenv.equals("prod")) {
						con = ProdDBConnection.connectDatabase();
					}else {
						con = DBConnection.connectDatabase();
					}

					PreparedStatement preparedStatement = con.prepareStatement(query);
					preparedStatement.setString(1, ledgerTag);
					preparedStatement.setString(2, dueDays);
					preparedStatement.setInt(3, customerID);
					count = preparedStatement.executeUpdate();
			
				}catch(SQLException se) {
					se.printStackTrace();
				} catch (ClassNotFoundException e) {
			
					e.printStackTrace();
				} catch (ParseException e) {
			
					e.printStackTrace();
				} catch (JSchException e) {
			
					e.printStackTrace();
				}finally {
			
					if(Objects.nonNull(con)) {
						try {
							con.close();
			
						} catch (SQLException e) {
			
							e.printStackTrace();
						}
					}
					DBConnection.disconnectTunnel();
				}
			
				return count;
			}
	
	public static List<Map<String,String>> getTransferDocQueuesConfig(int customerID,String queueName) {
		
		String query = "WITH jsondata AS (SELECT queue_information -> 'transfer_docs_queues' as data, customer_id , queue_name FROM task_queues tq WHERE customer_id = ? and queue_name = ?) SELECT customer_id , queue_name , key as tag, value -> 'metadata' as metadata, value ->> 'send_downstream' as send_downstream, value ->> 'destination_queue' as destination_queue,value -> 'naming_convention'->> 'seperators' as seperators, value -> 'naming_convention'-> 'fields' as fields, to_json(value -> 'naming_convention'-> 'fields')->-1 as staticText, value ->> 'retain_unitization' as retain_unitization, value ->> 'retain_classification' as retain_classification, value ->> 'send_individual' as send_individual FROM jsondata, json_each(data)";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>>  transferDocQueuesConfigList = null;
		Map<String, String>  transferDocQueuesConfigDetails = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setInt(1, customerID);
			preparedStatement.setString(2, queueName);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			transferDocQueuesConfigList = new ArrayList<>();
			while (rs.next()) {

				transferDocQueuesConfigDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					transferDocQueuesConfigDetails.put(key, value);

				}
				transferDocQueuesConfigList.add(transferDocQueuesConfigDetails);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (JSchException e) {
			e.printStackTrace();
		}finally {
			if(Objects.nonNull(con)) {
				try {
					con.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return transferDocQueuesConfigList;
	}
	
	
	public static Map<String,String> getCaseMasterDetails(String caseId){

		String query = "SELECT cm.case_id ,cm.pages as pages,cm.notes as caseNotes, cm.file_name ,cm.uploaded_date , cm.queue_name ,dc.documnt_class as document_class , cm.last_modified as last_modified_date, dc.res_json -> 'Document Type' ->> 'value' as \"Document Type\", dc.res_json  FROM case_master cm JOIN document_classification dc ON cm.case_id = dc.case_id WHERE cm.case_id = ? and dc.documnt_class <> 'Trash' and dc.isvalidated = true";

		ResultSet rs = null;
		ResultSetMetaData rsmd;
		Map<String, String>  caseMasterDetails = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setInt(1, Integer.valueOf(caseId));
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();

			caseMasterDetails = new TreeMap<>();
			int coulumnCount = rsmd.getColumnCount();
			while (rs.next()) {
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					caseMasterDetails.put(key, value);
				}
			}

		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}

		return caseMasterDetails;
	}
	
	public static List<Map<String,String>> getTransferDocLogs(String parentCaseID) {

		String query = "select * from transfer_docs_logs where parent_case_id = ?";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>>  transferDocQueuesConfigList = null;
		Map<String, String>  transferDocQueuesConfigDetails = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setInt(1, Integer.valueOf(parentCaseID));
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			transferDocQueuesConfigList = new ArrayList<>();
			while (rs.next()) {

				transferDocQueuesConfigDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					transferDocQueuesConfigDetails.put(key, value);

				}
				transferDocQueuesConfigList.add(transferDocQueuesConfigDetails);
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (JSchException e) {
			e.printStackTrace();
		}finally {
			if(Objects.nonNull(con)) {
				try {
					con.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return transferDocQueuesConfigList;
	}
		
		public static List<Map<String,String>> getDistictQueueNames(int customerID){

			String allFileStatusquery = "SELECT distinct (queue_name) FROM public.queue_mapping x\r\n"
					+ "WHERE customer_id = ?";
			ResultSet rs = null;
			ResultSetMetaData rsmd;
			List<Map<String,String>> queueInfoList = null;
			Map<String, String>  fileStatusMap = null;


			try {
				String dbenv = ReadProperties.get(PropertyEnums.DBENV);
				if(dbenv.equals("uat")) {
					con = DBConnection.connectUATDatabase();
				}
					else {
						con = DBConnection.connectDatabase();
					}

				PreparedStatement preparedStatement = con.prepareStatement(allFileStatusquery);
				preparedStatement.setInt(1, customerID);
				rs = preparedStatement.executeQuery();
				rsmd = rs.getMetaData();
				int coulumnCount = rsmd.getColumnCount();
				queueInfoList = new ArrayList<>();
				while (rs.next()) {

					fileStatusMap = new TreeMap<>();
					for(int i=1;i<=coulumnCount;i++) {
						String key = rsmd.getColumnName(i);
						String value = rs.getString(i);
						fileStatusMap.put(key, value);

					}
					queueInfoList.add(fileStatusMap);

				}
			}catch(SQLException se) {
				se.printStackTrace();
			} catch (ClassNotFoundException e) {

				e.printStackTrace();
			} catch (ParseException e) {

				e.printStackTrace();
			} catch (JSchException e) {

				e.printStackTrace();
			}finally {

				if(Objects.nonNull(con)) {
					try {
						con.close();

					} catch (SQLException e) {

						e.printStackTrace();
					}
					if(Objects.nonNull(rs)) {
						try {
							rs.close();
						} catch (SQLException e) {
							// TODO Auto-generated catch block
						e.printStackTrace();
						}
					}
				}

				DBConnection.disconnectTunnel();
			}
				return queueInfoList;
		}
		
				
	
	

	public static List<Map<String,String>> getQueueMappingForUser(int customerID,int userId){

		String allFileStatusquery = "SELECT x.* FROM public.queue_mapping x\r\n"
				+ "WHERE customer_id = ? and user_id = ?\r\n"
				+ "";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> queueInfoList = null;
		Map<String, String>  fileStatusMap = null;


		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else {
					con = DBConnection.connectDatabase();
				}

			PreparedStatement preparedStatement = con.prepareStatement(allFileStatusquery);
			preparedStatement.setInt(1, customerID);
			preparedStatement.setInt(2, userId);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			queueInfoList = new ArrayList<>();
			while (rs.next()) {

				fileStatusMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					fileStatusMap.put(key, value);

				}
				queueInfoList.add(fileStatusMap);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
							e.printStackTrace();
						}
					}
				}

				DBConnection.disconnectTunnel();
			}

			return queueInfoList;
		}
		
		
		
		public static List<Map<String,String>> getmerusCaseDetails() {

			String query= "SELECT x.* FROM public.meruscase_tags_master x";

			ResultSet rs = null;
			ResultSetMetaData rsmd;

			List<Map<String,String>> listDBdoc = null;
			Map<String, String>  dbdocdetails = null;
			try {
				String dbenv = ReadProperties.get(PropertyEnums.DBENV);
				if(dbenv.equals("uat")) {
					con = DBConnection.connectUATDatabase();
				}
					else if(dbenv.equals("eks")){
						con = DBConnection.connectDatabase();
					}else {
						con = DBConnection.connectClientDatabase();
					}
				PreparedStatement preparedStatement = con.prepareStatement(query);
//				preparedStatement.setString(1, fileName);
				rs = preparedStatement.executeQuery();
				rsmd = rs.getMetaData();
				int coulumnCount = rsmd.getColumnCount();
				listDBdoc = new ArrayList<>();
				while (rs.next()) {
					dbdocdetails = new TreeMap<>();
					for(int i=1;i<=coulumnCount;i++) {

						String key = rsmd.getColumnName(i);
						String value = rs.getString(i);
						dbdocdetails.put(key, value);

					}
					listDBdoc.add(dbdocdetails);
				}
			}catch(SQLException se) {
				se.printStackTrace();
			} catch (ClassNotFoundException e) {

				e.printStackTrace();
			} catch (ParseException e) {

				e.printStackTrace();
			} catch (JSchException e) {

				e.printStackTrace();
			}finally {

				if(Objects.nonNull(con)) {
					try {
						con.close();
						rs.close();
					} catch (SQLException e) {

						e.printStackTrace();
					}
				}
				DBConnection.disconnectTunnel();
			}



			return listDBdoc;
		}
		
	public static List<Map<String,String>> getData(String query) {
			
			//String query = "select * from transfer_doc_logs where parent_case_id = ?";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>>  transferDocQueuesConfigList = null;
		Map<String, String>  transferDocQueuesConfigDetails = null;
	
		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			//preparedStatement.setString(1, parentCaseID);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			transferDocQueuesConfigList = new ArrayList<>();
			while (rs.next()) {
	
				transferDocQueuesConfigDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					transferDocQueuesConfigDetails.put(key, value);
	
				}
				transferDocQueuesConfigList.add(transferDocQueuesConfigDetails);
				}
			}catch(SQLException se) {
				se.printStackTrace();
			} catch (ClassNotFoundException e) {			
				e.printStackTrace();
			} catch (ParseException e) {
		
				e.printStackTrace();
			} catch (JSchException e) {
		
				e.printStackTrace();
			}finally {
		
				if(Objects.nonNull(con)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}					
	
				DBConnection.disconnectTunnel();
			}
				return transferDocQueuesConfigList;
		}
	
	public static List<Map<String,String>> getZipFileMasterTable(String zipFileName) {
		
		String query = "select * from zip_file_master_table where zip_file_name = ? and status in ('Processing','Processed','Failed') order by id  desc limit 1";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>>  zipFileMasterTableList = null;
		Map<String, String>  zipFileMasterTableDetails = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, zipFileName);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			zipFileMasterTableList = new ArrayList<>();
			while (rs.next()) {

				zipFileMasterTableDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					zipFileMasterTableDetails.put(key, value);

				}
				zipFileMasterTableList.add(zipFileMasterTableDetails);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (JSchException e) {
			e.printStackTrace();
		}finally {
			if(Objects.nonNull(con)) {
				try {
					con.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return zipFileMasterTableList;
	}
	
	public static List<Map<String,String>> getZipFileDetailsTable(int zipMasterId) {
		
		String query = "select * from zip_file_details_table zfdt where zip_master_id = ? order by id";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>>  zipFileDetailsTableList = null;
		Map<String, String>  zipFileDetailsTableDetails = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setInt(1, zipMasterId);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			zipFileDetailsTableList = new ArrayList<>();
			while (rs.next()) {

				zipFileDetailsTableDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					zipFileDetailsTableDetails.put(key, value);

				}
				zipFileDetailsTableList.add(zipFileDetailsTableDetails);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (JSchException e) {
			e.printStackTrace();
		}finally {
			if(Objects.nonNull(con)) {
				try {
					con.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return zipFileDetailsTableList;
	}
	
	public static List<Map<String,String>> getIngestionFilesDetailsById(int customerId , int Id){

		String allFileStatusquery = "select id,customer_id,user_id,queue_name,file_path,file_extension,ingestion_status,created_date  from ingestion_files if2 where customer_id = ? and id = ?";
		
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> IngestionList = null;
		Map<String, String>  ingestedDocDetails = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(allFileStatusquery);
			preparedStatement.setInt(1, customerId);
			preparedStatement.setInt(2, Id);
			
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			IngestionList = new ArrayList<>();
			while (rs.next()) {

				ingestedDocDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					ingestedDocDetails.put(key, value);


				}
				IngestionList.add(ingestedDocDetails);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			
			DBConnection.disconnectTunnel();
		}
		return IngestionList;
	}
	
	public static List<Map<String,String>> getFieldLevelLogs(int caseID) {
		
		String query = "select * from field_level_logs where case_id = ?";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>>  customerPreferenceList = null;
		Map<String, String>  cutomerPreferenceDetails = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setInt(1, caseID);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			customerPreferenceList = new ArrayList<>();
			while (rs.next()) {

				cutomerPreferenceDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					cutomerPreferenceDetails.put(key, value);

				}
				customerPreferenceList.add(cutomerPreferenceDetails);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (JSchException e) {
			e.printStackTrace();
		}finally {
			if(Objects.nonNull(con)) {
				try {
					con.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return customerPreferenceList;
	}
	
public static List<Map<String,String>> getIdentifierMasterDetails(int caseID) {
		
		String query = "select * from identifier_master where case_id = ?";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>>  identifier_masterList = null;
		Map<String, String>  identifier_masterDetails = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setInt(1, caseID);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			identifier_masterList = new ArrayList<>();
			while (rs.next()) {

				identifier_masterDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					identifier_masterDetails.put(key, value);

				}
				identifier_masterList.add(identifier_masterDetails);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (JSchException e) {
			e.printStackTrace();
		}finally {
			if(Objects.nonNull(con)) {
				try {
					con.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return identifier_masterList;
	}

public static List<Map<String,String>> getEmailIngestionDetailsTable(String emailIngestionID) {
	
	String query = "select * from email_ingestion_details where email_ingestion_id = ?";
	ResultSet rs = null;
	ResultSetMetaData rsmd;
	List<Map<String,String>>  zipFileMasterTableList = null;
	Map<String, String>  zipFileMasterTableDetails = null;

	try {
		String dbenv = ReadProperties.get(PropertyEnums.DBENV);
		if(dbenv.equals("uat")) {
			con = DBConnection.connectUATDatabase();
		}else if(dbenv.equals("prod")) {
			con = ProdDBConnection.connectDatabase();
		}else {
			con = DBConnection.connectDatabase();
		}
		PreparedStatement preparedStatement = con.prepareStatement(query);
		preparedStatement.setInt(1, Integer.valueOf(emailIngestionID));
		rs = preparedStatement.executeQuery();
		rsmd = rs.getMetaData();
		int coulumnCount = rsmd.getColumnCount();
		zipFileMasterTableList = new ArrayList<>();
		while (rs.next()) {

			zipFileMasterTableDetails = new TreeMap<>();
			for(int i=1;i<=coulumnCount;i++) {
				
				String key = rsmd.getColumnName(i);
				String value = rs.getString(i);
				zipFileMasterTableDetails.put(key, value);

			}
			zipFileMasterTableList.add(zipFileMasterTableDetails);

		}
	}catch(SQLException se) {
		se.printStackTrace();
	} catch (ClassNotFoundException e) {
		e.printStackTrace();
	} catch (ParseException e) {
		e.printStackTrace();
	} catch (JSchException e) {
		e.printStackTrace();
	}finally {
		if(Objects.nonNull(con)) {
			try {
				con.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
			if(Objects.nonNull(rs)) {
				try {
					rs.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
		}
		DBConnection.disconnectTunnel();
	}
	return zipFileMasterTableList;
}

	public static List<Map<String, String>> getEmailRequestDetails(String caseId) {
		
		String query = "select * from email_request where json_data ->> 'case_id' = ?;";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> emailRequestDetailsList = null;
		Map<String, String>   emailRequestDetailsMap = null;
	
		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, caseId);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			emailRequestDetailsList = new ArrayList<>();
			while (rs.next()) {
	
				emailRequestDetailsMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					emailRequestDetailsMap.put(key, value);
				}
				emailRequestDetailsList.add(emailRequestDetailsMap);
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {
	
			e.printStackTrace();
		} catch (ParseException e) {
	
			e.printStackTrace();
		} catch (JSchException e) {
	
			e.printStackTrace();
		}finally {
	
			if(Objects.nonNull(con)) {
				try {
					con.close();
	
				} catch (SQLException e) {
	
					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return emailRequestDetailsList;	
	}
	
	public static List<Map<String,String>> getDocClassificationForCaseID(String caseID){

		String allFileStatusquery = "select * from document_classification dc where case_id =? and documnt_class <> 'Trash' order by id";

		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> docClassficationDetailsList = null;
		Map<String, String>  docClassficationDetails = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(allFileStatusquery);
			preparedStatement.setInt(1, Integer.valueOf(caseID));
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			docClassficationDetailsList = new ArrayList<>();
			while (rs.next()) {

				docClassficationDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					docClassficationDetails.put(key, value);
				}
				docClassficationDetailsList.add(docClassficationDetails);
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}

		return docClassficationDetailsList;

	}
	
	public static List<Map<String,String>> getFileNameFormatQueueBased(String customerName, String queueName) throws SQLException {
		String query = "select distinct fsm.customer_category as category_name, fsm.customer_subcategory as customer_subcategory,fsm.file_name_convention->>'field_names' as fieldnames,fsm.file_name_convention->>'seperators' as seperators from fai_subcategory_mapping fsm  where fsm.customer_name =? and fsm.queue_name = ? and fsm.is_delete is null order by fsm.customer_category";

		List<Map<String,String>> listCatMaps = new ArrayList<>();
		Map<String, String>  mapFileNameFormatDetails = null;
		List<String> fields;
		List<String> seperators;
		try(ResultSet rs= getQueueDataFromDB(customerName,queueName,query);) {
			ResultSetMetaData rsmd=rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			while (rs.next()) {
				mapFileNameFormatDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					mapFileNameFormatDetails.put(key, value);
					if(i==coulumnCount) {
						fields=jsonToString(mapFileNameFormatDetails.get("fieldnames"));
						seperators = jsonToString(mapFileNameFormatDetails.get("seperators"));
						//String fielName = generateFileNameFormat(fields,seperators);
						mapFileNameFormatDetails.put("fileNameFields", fields.toString());
						mapFileNameFormatDetails.put("seperators", seperators.toString());

					}
				}
				listCatMaps.add(mapFileNameFormatDetails);
				
			}
			return listCatMaps;
		}finally {
			mapFileNameFormatDetails=null;
			fields=null;
			seperators=null;


		}

	}
	
	public static ResultSet getQueueDataFromDB(String customerName,String queueName, String query) {
		
		ResultSet rs = null;
		try {
		//	con = DBConnection.connectDatabase();
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
			else if(dbenv.equals("prod")) {
				con = DBConnection.connectProdDatabase();
			}
			else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, customerName);
			preparedStatement.setString(2, queueName);
			rs = preparedStatement.executeQuery();


		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (JSchException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();
				} catch (SQLException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}

		return rs;
	}
	
	public static String getPipeLineCustomerID(String pipelineNname) {

		String query = "select pipeline_customer_id  from pipleline_customer_config join pipeline_master on pipeline_master.pipeline_id = pipleline_customer_config.pipeline_id where pipeline_name = ?";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		String pipeLineCustomerID = null;
		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}
				else if(dbenv.equals("prod")){
					con = DBConnection.connectProdDatabase();
				}else {
					con = DBConnection.connectDatabase();
				}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, pipelineNname);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			while (rs.next()) {

				for(int i=1;i<=coulumnCount;i++) {

					pipeLineCustomerID = rs.getString(i);


				}
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();
					rs.close();
				} catch (SQLException e) {

					e.printStackTrace();
				}
			}
			DBConnection.disconnectTunnel();
		}



		return pipeLineCustomerID;
	}

	
	public static List<Map<String,String>> getDIAuditDetailsWithCaseId(String caseid){

		String allFileStatusquery = "select case_id,doc_id,api_id,response_code,response_message  from di_audit da where case_id =?";

		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> diAuditList = null;
		Map<String, String>  diAuditDetails = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(allFileStatusquery);
			preparedStatement.setInt(1, Integer.valueOf(caseid));
			
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			diAuditList = new ArrayList<>();
			while (rs.next()) {

				diAuditDetails = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					diAuditDetails.put(key, value);
				}
				diAuditList.add(diAuditDetails);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			
			DBConnection.disconnectTunnel();
		}

		return diAuditList;

	}
	
	public static List<Map<String,String>> getCustomerMaster(String customerName) {
		
		String query = "select * from customer_master cm where \"CustomerName\" = ?";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		
		List<Map<String,String>>  customerMasterList = null;
		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, customerName);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			customerMasterList = new ArrayList<>();
			while (rs.next()) {
				 Map<String, String> customerMasterDetails = new TreeMap<>();
				
				for(int i=1;i<=coulumnCount;i++) {
					
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					customerMasterDetails.put(key, value);
					
				}
				customerMasterList.add(customerMasterDetails);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (JSchException e) {
			e.printStackTrace();
		}finally {
			if(Objects.nonNull(con)) {
				try {
					con.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return customerMasterList;
	}
	
	public static List<Map<String,String>> getMasterCategory(int customerID) {
		
		String query = "select * from master_category cm where customer_id = ?";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		
		List<Map<String,String>>  customerMasterList = null;
		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setInt(1, customerID);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			customerMasterList = new ArrayList<>();
			while (rs.next()) {
				 Map<String, String> customerMasterDetails = new TreeMap<>();
				
				for(int i=1;i<=coulumnCount;i++) {
					
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					customerMasterDetails.put(key, value);
					
				}
				customerMasterList.add(customerMasterDetails);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (JSchException e) {
			e.printStackTrace();
		}finally {
			if(Objects.nonNull(con)) {
				try {
					con.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return customerMasterList;
	}
	
	public static List<Map<String,String>> getCustomerMappingInfo(String customerName, String status) throws SQLException {
		String query = "select * from "+customerName+".public.mapping_info mi where status = ? order by id  desc limit 1";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		List<Map<String,String>> mattersList = null;
		Map<String, String>  mattersMap = null;

		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);			
			if(dbenv.equals("uat")) {
				con = DBConnection.connectCustomerDatabase(customerName);
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectCustomerDatabase(customerName);
			}else {
				con = DBConnection.connectCustomerDatabase(customerName);
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, status);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			mattersList = new ArrayList<>();
			while (rs.next()) {

				mattersMap = new TreeMap<>();
				for(int i=1;i<=coulumnCount;i++) {
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					mattersMap.put(key, value);
				}
				mattersList.add(mattersMap);
			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {

			e.printStackTrace();
		} catch (ParseException e) {

			e.printStackTrace();
		} catch (JSchException e) {

			e.printStackTrace();
		}finally {

			if(Objects.nonNull(con)) {
				try {
					con.close();

				} catch (SQLException e) {

					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return mattersList;
	}
	
	public static List<Map<String,String>> getFaiSubCategoryMapping(String customerName, String queueName, String categoryName, String subCategory) {
		
		String query = "select * from fai_subcategory_mapping fsm where customer_name = ? and queue_name = ? and is_delete is null and customer_category = ? and customer_subcategory = ?";
		ResultSet rs = null;
		ResultSetMetaData rsmd;
		
		List<Map<String,String>>  categoryList = null;
		try {
			String dbenv = ReadProperties.get(PropertyEnums.DBENV);
			if(dbenv.equals("uat")) {
				con = DBConnection.connectUATDatabase();
			}else if(dbenv.equals("prod")) {
				con = ProdDBConnection.connectDatabase();
			}else {
				con = DBConnection.connectDatabase();
			}
			PreparedStatement preparedStatement = con.prepareStatement(query);
			preparedStatement.setString(1, customerName);
			preparedStatement.setString(2, queueName);
			preparedStatement.setString(3, categoryName);
			preparedStatement.setString(4, subCategory);
			rs = preparedStatement.executeQuery();
			rsmd = rs.getMetaData();
			int coulumnCount = rsmd.getColumnCount();
			categoryList = new ArrayList<>();
			while (rs.next()) {
				 Map<String, String> categoryDetails = new TreeMap<>();
				
				for(int i=1;i<=coulumnCount;i++) {
					
					String key = rsmd.getColumnName(i);
					String value = rs.getString(i);
					categoryDetails.put(key, value);
					
				}
				categoryList.add(categoryDetails);

			}
		}catch(SQLException se) {
			se.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (JSchException e) {
			e.printStackTrace();
		}finally {
			if(Objects.nonNull(con)) {
				try {
					con.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
				if(Objects.nonNull(rs)) {
					try {
						rs.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
			DBConnection.disconnectTunnel();
		}
		return categoryList;
	}
}
