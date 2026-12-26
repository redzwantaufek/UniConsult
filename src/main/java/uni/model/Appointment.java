package uni.model;

import java.sql.Date;
import java.sql.Time;
import java.io.Serializable;

public class Appointment implements Serializable{
    private int appointmentId;
    private Date appointmentDate;
    private Time appointmentStartTime;
    private Time appointmentEndTime;
    private String appointmentMode;
    private String appointmentStatus;
    private int lecturerId;

    public Appointment() {}

	public int getAppointmentId() {
		return appointmentId;
	}

	public void setAppointmentId(int appointmentId) {
		this.appointmentId = appointmentId;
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

	public String getAppointmentStatus() {
		return appointmentStatus;
	}

	public void setAppointmentStatus(String appointmentStatus) {
		this.appointmentStatus = appointmentStatus;
	}

	public int getLecturerId() {
		return lecturerId;
	}

	public void setLecturerId(int lecturerId) {
		this.lecturerId = lecturerId;
	}

   
}