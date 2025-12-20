package org.fai.db;

	
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import org.fai.constants.FrameworkConstants;
import org.fai.enums.PropertyEnums;
import org.fai.utils.EncryptDecrypt;
import org.fai.utils.ReadProperties;
import org.json.simple.parser.ParseException;

import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;

	
public class DBConnection {
	
	private static Connection con;
	private static Session session;
	
	  public static void doSshTunnel( String strSshUser, String strSshHost, int nSshPort, String strRemoteHost, int nLocalPort, int nRemotePort ) throws JSchException
	  {
	    final JSch jsch = new JSch();
	    String privateKeyName = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.PRIVATEKEY));
	    String privateKeyPath = FrameworkConstants.getDBKeyPath();
	    String identity = privateKeyPath+privateKeyName;
	    jsch.addIdentity(identity);
	    session = jsch.getSession( strSshUser, strSshHost, 22 );
	    final Properties config = new Properties();
	    config.put("StrictHostKeyChecking", "no" );
	    session.setConfig( config );
	    session.connect();
	    session.setPortForwardingL(nLocalPort, strRemoteHost, nRemotePort);
	     
	  }
	   
	  public static Connection connectDatabase() throws SQLException, ParseException, ClassNotFoundException, JSchException
	  {
		  String strSshUser = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.SSHUSER));                
	      String strSshHost = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.SSHHOST));         
	      int nSshPort = Integer.valueOf(ReadProperties.get(PropertyEnums.SSHPORT));
	      String strRemoteHost = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.REMOTEHOST));   
	      int nLocalPort = Integer.valueOf(ReadProperties.get(PropertyEnums.LOCALPORT));   
	      int nRemotePort = Integer.valueOf(ReadProperties.get(PropertyEnums.REMOTEPORT));   
	      String strDbUser = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.DBUSER));   
	       String decryptedPassword = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.DBPASSWORD));
	      String dbName = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.DBNAME));   
//	      String JDBCURL = "jdbc:postgresql://localhost"+":"+nLocalPort+"/"+dbName;
	      String JDBCURL = "jdbc:postgresql://"+strRemoteHost+":"+nRemotePort+"/"+dbName;
//	      DBConnection.doSshTunnel(strSshUser,strSshHost, nSshPort, strRemoteHost, nLocalPort, nRemotePort);
		      Class.forName("org.postgresql.Driver");
		      con = DriverManager.getConnection(JDBCURL, strDbUser, decryptedPassword);
			return con;
  
	  }
	  public static void disconnectTunnel() {
		  
		  if (session != null) {
	            session.disconnect();
	        }
	  }
	  
	  public static Connection connectUATDatabase() throws SQLException, ParseException, ClassNotFoundException, JSchException
	  {
	
	     
	      int nRemotePort = Integer.valueOf(ReadProperties.get(PropertyEnums.UATHOSTPORT));   
	      String strDbUser = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.UATDBUSER));   
	       String decryptedPassword = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.UATDBPASSORD));
	      String dbName = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.UATDATABASE)); 
	      String host = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.UATHOST)); 
	      String JDBCURL = "jdbc:postgresql://"+host+""+":"+nRemotePort+"/"+dbName;
	      Class.forName("org.postgresql.Driver");
		      con = DriverManager.getConnection(JDBCURL, strDbUser, decryptedPassword);
			return con;
  
	  }
	  public static Connection connectCustomerDatabase(String customerName) throws SQLException, ParseException, ClassNotFoundException, JSchException
	  	{
		  String dbenv = ReadProperties.get(PropertyEnums.DBENV);
		  if(dbenv.equals("uat")) {
		     //To connect to UAT customer DB
		      int nRemotePort = Integer.valueOf(ReadProperties.get(PropertyEnums.UATHOSTPORT));   
		      String strDbUser = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.UATDBUSER));   
		       String decryptedPassword = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.UATDBPASSORD));
		      String dbName =ReadProperties.get(PropertyEnums.MAPPINGINFOSCHEMA); 
		      String host = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.UATHOST)); 
		      String JDBCURL = "jdbc:postgresql://"+host+""+":"+nRemotePort+"/"+dbName;
		      Class.forName("org.postgresql.Driver");
			      con = DriverManager.getConnection(JDBCURL, strDbUser, decryptedPassword);
				return con;
		  }
		  else {
			  //To connect to Staging customer DB
			  String strSshUser = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.SSHUSER));                
		      String strSshHost = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.SSHHOST));         
		      int nSshPort = Integer.valueOf(ReadProperties.get(PropertyEnums.SSHPORT));
		      String strRemoteHost = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.REMOTEHOST));   
		      int nLocalPort = Integer.valueOf(ReadProperties.get(PropertyEnums.LOCALPORT));   
		      int nRemotePort = Integer.valueOf(ReadProperties.get(PropertyEnums.REMOTEPORT));   
		      String strDbUser = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.DBUSER));   
		       String decryptedPassword = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.DBPASSWORD));
		      String dbName = customerName;   
		      //String JDBCURL = "jdbc:postgresql://localhost"+":"+nLocalPort+"/"+dbName;
		      String JDBCURL = "jdbc:postgresql://"+strRemoteHost+":"+nRemotePort+"/"+dbName;
		     // DBConnection.doSshTunnel(strSshUser,strSshHost, nSshPort, strRemoteHost, nLocalPort, nRemotePort);
			      Class.forName("org.postgresql.Driver");
			      con = DriverManager.getConnection(JDBCURL, strDbUser, decryptedPassword);
				return con;
		  }
	  }
	  public static void main(String[] args) throws ClassNotFoundException, SQLException, ParseException, JSchException {
		
			  FrameworkConstants.setConfigFilePath("configEDG.properties");
			  FrameworkConstants.setExcelFilePath("testdataEDG.xlsx");
			  connectUATDatabase();
	  }
	  
	  public static Connection connectProdDatabase() throws SQLException, ParseException, ClassNotFoundException, JSchException
	  {
		  String strSshUser = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.SSHUSER));                
	      String strSshHost = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.PSSHHOST));         
	      int nSshPort = Integer.valueOf(ReadProperties.get(PropertyEnums.SSHPORT));
	      String strRemoteHost = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.PREMOTEHOST));   
	      int nLocalPort = Integer.valueOf(ReadProperties.get(PropertyEnums.LOCALPORT));   
	      int nRemotePort = Integer.valueOf(ReadProperties.get(PropertyEnums.REMOTEPORT));   
	      String strDbUser = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.DBUSER));   
	       String decryptedPassword = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.DBPASSWORD));
	      String dbName = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.DBNAME));   
	      String JDBCURL = "jdbc:postgresql://localhost"+":"+nLocalPort+"/"+dbName;
	      DBConnection.doProdSshTunnel(strSshUser,strSshHost, nSshPort, strRemoteHost, nLocalPort, nRemotePort);
		      Class.forName("org.postgresql.Driver");
		      con = DriverManager.getConnection(JDBCURL, strDbUser, decryptedPassword);
			return con;
  
	  }
	  
	  private static void doProdSshTunnel( String strSshUser, String strSshHost, int nSshPort, String strRemoteHost, int nLocalPort, int nRemotePort ) throws JSchException
	  {
	    final JSch jsch = new JSch();
	    String privateKeyName = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.PKEY));
	    String privateKeyPath = FrameworkConstants.getDBKeyPath();
	    String identity = privateKeyPath+privateKeyName;
	    jsch.addIdentity(identity);
	    session = jsch.getSession( strSshUser, strSshHost, 22 );
	    final Properties config = new Properties();
	    config.put("StrictHostKeyChecking", "no" );
	    session.setConfig( config );
	    session.connect();
	    session.setPortForwardingL(nLocalPort, strRemoteHost, nRemotePort);
	     
	  }
	  
	  public static Connection connectClientDatabase() throws SQLException, ParseException, ClassNotFoundException, JSchException
	  {
		  String strSshUser = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.SSHUSER));                
	      String strSshHost = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.SSHHOST));         
	      int nSshPort = Integer.valueOf(ReadProperties.get(PropertyEnums.SSHPORT));
	      String strRemoteHost = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.REMOTEHOST));   
	      int nLocalPort = Integer.valueOf(ReadProperties.get(PropertyEnums.LOCALPORT));   
	      int nRemotePort = Integer.valueOf(ReadProperties.get(PropertyEnums.REMOTEPORT));   
	      String strDbUser = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.DBUSER));   
	       String decryptedPassword = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.DBPASSWORD));
	      String dbName = EncryptDecrypt.decryptPassword(ReadProperties.get(PropertyEnums.CDBNAME));   
//	      String JDBCURL = "jdbc:postgresql://localhost"+":"+nLocalPort+"/"+dbName;
	      String JDBCURL = "jdbc:postgresql://"+strRemoteHost+":"+nRemotePort+"/"+dbName;
//	      DBConnection.doSshTunnel(strSshUser,strSshHost, nSshPort, strRemoteHost, nLocalPort, nRemotePort);
		      Class.forName("org.postgresql.Driver");
		      con = DriverManager.getConnection(JDBCURL, strDbUser, decryptedPassword);
			return con;
  
	  }
}

