package uni.model;

import java.sql.Timestamp;
import java.io.Serializable;

public class Lecturer implements Serializable{
    private int lecturerId;
    private String lecturerName;
    private String staffId;
    private String lecturerEmail;
    private String lecturerPassword;
    private String lecturerPhoneNum;
    private String lecturerOfficeNum;
    private String lecturerMeetingLink;
    private String accountStatus;
    private Timestamp createdAt;

    public Lecturer() {}

	public int getLecturerId() {
		return lecturerId;
	}

	public void setLecturerId(int lecturerId) {
		this.lecturerId = lecturerId;
	}

	public String getLecturerName() {
		return lecturerName;
	}

	public void setLecturerName(String lecturerName) {
		this.lecturerName = lecturerName;
	}

	public String getStaffId() {
		return staffId;
	}

	public void setStaffId(String staffId) {
		this.staffId = staffId;
	}

	public String getLecturerEmail() {
		return lecturerEmail;
	}

	public void setLecturerEmail(String lecturerEmail) {
		this.lecturerEmail = lecturerEmail;
	}

	public String getLecturerPassword() {
		return lecturerPassword;
	}

	public void setLecturerPassword(String lecturerPassword) {
		this.lecturerPassword = lecturerPassword;
	}

	public String getLecturerPhoneNum() {
		return lecturerPhoneNum;
	}

	public void setLecturerPhoneNum(String lecturerPhoneNum) {
		this.lecturerPhoneNum = lecturerPhoneNum;
	}

	public String getLecturerOfficeNum() {
		return lecturerOfficeNum;
	}

	public void setLecturerOfficeNum(String lecturerOfficeNum) {
		this.lecturerOfficeNum = lecturerOfficeNum;
	}

	public String getLecturerMeetingLink() {
		return lecturerMeetingLink;
	}

	public void setLecturerMeetingLink(String lecturerMeetingLink) {
		this.lecturerMeetingLink = lecturerMeetingLink;
	}

	public String getAccountStatus() {
		return accountStatus;
	}

	public void setAccountStatus(String accountStatus) {
		this.accountStatus = accountStatus;
	}

	public Timestamp getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Timestamp createdAt) {
		this.createdAt = createdAt;
	}

}