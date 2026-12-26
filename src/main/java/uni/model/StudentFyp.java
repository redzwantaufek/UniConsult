package uni.model;

import java.sql.Timestamp;
import java.io.Serializable;

public class StudentFyp implements Serializable {
    private String studentMatric;
    private String studentName;
    private String studentEmail;
    private String studentPassword;
    private Integer lecturerId;
    private String studentFypTitle;
    private String accountStatus;
    private Timestamp createdAt;

    private String lecturerName;

    public StudentFyp() {}

	public String getStudentMatric() {
		return studentMatric;
	}

	public void setStudentMatric(String studentMatric) {
		this.studentMatric = studentMatric;
	}

	public String getStudentName() {
		return studentName;
	}

	public void setStudentName(String studentName) {
		this.studentName = studentName;
	}

	public String getStudentEmail() {
		return studentEmail;
	}

	public void setStudentEmail(String studentEmail) {
		this.studentEmail = studentEmail;
	}

	public String getStudentPassword() {
		return studentPassword;
	}

	public void setStudentPassword(String studentPassword) {
		this.studentPassword = studentPassword;
	}

	public Integer getLecturerId() {
		return lecturerId;
	}

	public void setLecturerId(Integer lecturerId) {
		this.lecturerId = lecturerId;
	}

	public String getStudentFypTitle() {
		return studentFypTitle;
	}

	public void setStudentFypTitle(String studentFypTitle) {
		this.studentFypTitle = studentFypTitle;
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

	public String getLecturerName() {
		return lecturerName;
	}

	public void setLecturerName(String lecturerName) {
		this.lecturerName = lecturerName;
	}

}