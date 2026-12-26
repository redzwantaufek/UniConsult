package uni.model;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

public class StudentAppointment implements Serializable{
    private int studentAppointmentId;
    private String saTopic;
    private String saBookingStatus;
    private String saRemark;
    private String studentMatric;
    private int appointmentId;
    private Timestamp createdAt;


    private String studentName;
    private String lecturerName;
    private Date appointmentDate;
    private Time appointmentStartTime;
    private Time appointmentEndTime;
    private String appointmentMode;

    public StudentAppointment() {}

	public int getStudentAppointmentId() {
		return studentAppointmentId;
	}

	public void setStudentAppointmentId(int studentAppointmentId) {
		this.studentAppointmentId = studentAppointmentId;
	}

	public String getSaTopic() {
		return saTopic;
	}

	public void setSaTopic(String saTopic) {
		this.saTopic = saTopic;
	}

	public String getSaBookingStatus() {
		return saBookingStatus;
	}

	public void setSaBookingStatus(String saBookingStatus) {
		this.saBookingStatus = saBookingStatus;
	}

	public String getSaRemark() {
		return saRemark;
	}

	public void setSaRemark(String saRemark) {
		this.saRemark = saRemark;
	}

	public String getStudentMatric() {
		return studentMatric;
	}

	public void setStudentMatric(String studentMatric) {
		this.studentMatric = studentMatric;
	}

	public int getAppointmentId() {
		return appointmentId;
	}

	public void setAppointmentId(int appointmentId) {
		this.appointmentId = appointmentId;
	}

	public Timestamp getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Timestamp createdAt) {
		this.createdAt = createdAt;
	}

	public String getStudentName() {
		return studentName;
	}

	public void setStudentName(String studentName) {
		this.studentName = studentName;
	}

	public String getLecturerName() {
		return lecturerName;
	}

	public void setLecturerName(String lecturerName) {
		this.lecturerName = lecturerName;
	}

	public Date getAppointmentDate() {
		return appointmentDate;
	}

	public void setAppointmentDate(Date appointmentDate) {
		this.appointmentDate = appointmentDate;
	}

	public Time getAppointmentStartTime() {
		return appointmentStartTime;
	}

	public void setAppointmentStartTime(Time appointmentStartTime) {
		this.appointmentStartTime = appointmentStartTime;
	}

	public Time getAppointmentEndTime() {
		return appointmentEndTime;
	}

	public void setAppointmentEndTime(Time appointmentEndTime) {
		this.appointmentEndTime = appointmentEndTime;
	}

	public String getAppointmentMode() {
		return appointmentMode;
	}

	public void setAppointmentMode(String appointmentMode) {
		this.appointmentMode = appointmentMode;
	}

}