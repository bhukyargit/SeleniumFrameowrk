package org.fai.utils;

import java.util.List;

public class AlertConfig {
	
	private String fromEmailId;
	private String smtpHost;
	private Long smtpPort;
	private String smtpUsername;
	private String smtpPassword;
	private List<String> offshoremailIds;
	private List<String> onshoremailIds;
	private String awsBucketName;
	private String awsAccessKey;
	private String awsSecrtKey;
	private String region;
	private String inputFolder;
	
	public String getFromEmailId() {
		return fromEmailId;
	}
	public void setFromEmailId(String fromEmailId) {
		this.fromEmailId = fromEmailId;
	}
	public String getSmtpHost() {
		return smtpHost;
	}
	public void setSmtpHost(String smtpHost) {
		this.smtpHost = smtpHost;
	}


	public Long getSmtpPort() {
		return smtpPort;
	}
	public void setSmtpPort(Long smtpPort) {
		this.smtpPort = smtpPort;
	}
	public String getSmtpUsername() {
		return smtpUsername;
	}
	public void setSmtpUsername(String smtpUsername) {
		this.smtpUsername = smtpUsername;
	}
	public String getSmtpPassword() {
		return smtpPassword;
	}
	public void setSmtpPassword(String smtpPassword) {
		this.smtpPassword = smtpPassword;
	}
	public List<String> getOffshoremailIds() {
		return offshoremailIds;
	}
	public void setOffshoremailIds(List<String> offshoremailIds) {
		this.offshoremailIds = offshoremailIds;
	}
	public List<String> getOnshoremailIds() {
		return onshoremailIds;
	}
	public void setOnshoremailIds(List<String> onshoremailIds) {
		this.onshoremailIds = onshoremailIds;
	}
	
	public String getAwsBucketName() {
		return awsBucketName;
	}
	public void setAwsBucketName(String awsBucketName) {
		this.awsBucketName = awsBucketName;
	}
	public String getAwsAccessKey() {
		return awsAccessKey;
	}
	public void setAwsAccessKey(String awsAccessKey) {
		this.awsAccessKey = awsAccessKey;
	}
	public String getAwsSecrtKey() {
		return awsSecrtKey;
	}
	public void setAwsSecrtKey(String awsSecrtKey) {
		this.awsSecrtKey = awsSecrtKey;
	}
	
	public String getRegion() {
		return region;
	}
	public void setRegion(String region) {
		this.region = region;
	}
	public String getInputFolder() {
		return inputFolder;
	}
	public void setInputFolder(String inputFolder) {
		this.inputFolder = inputFolder;
	}
	@Override
	public String toString() {
		return "AlertConfig [fromEmailId=" + fromEmailId + ", smtpHost=" + smtpHost + ", smtpPort=" + smtpPort
				+ ", smtpUsername=" + smtpUsername + ", smtpPassword=" + smtpPassword + ", offshoremailIds="
				+ offshoremailIds + ", onshoremailIds=" + onshoremailIds + ", awsBucketName=" + awsBucketName
				+ ", awsAccessKey=" + awsAccessKey + ", awsSecrtKey=" + awsSecrtKey + ", region=" + region
				+ ", inputFolder=" + inputFolder + "]";
	}
	
	
	

}
