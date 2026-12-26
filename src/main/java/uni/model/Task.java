package uni.model;

import java.io.Serializable;
import java.sql.Date;

public class Task implements Serializable {
    private int taskId;
    private String taskTitle;
    private String taskDescription;
    private String taskStatus;
    private String svComment;
    private Date taskTargetDate;
    private String studentMatric;


    private String studentName;
    
    private String submissionLink;

    public String getSubmissionLink() {
        return submissionLink;
    }

    public void setSubmissionLink(String submissionLink) {
        this.submissionLink = submissionLink;
    }

    public Task() {}

	public int getTaskId() {
		return taskId;
	}

	public void setTaskId(int taskId) {
		this.taskId = taskId;
	}

	public String getTaskTitle() {
		return taskTitle;
	}

	public void setTaskTitle(String taskTitle) {
		this.taskTitle = taskTitle;
	}

	public String getTaskDescription() {
		return taskDescription;
	}

	public void setTaskDescription(String taskDescription) {
		this.taskDescription = taskDescription;
	}

	public String getTaskStatus() {
		return taskStatus;
	}

	public void setTaskStatus(String taskStatus) {
		this.taskStatus = taskStatus;
	}

	public String getSvComment() {
		return svComment;
	}

	public void setSvComment(String svComment) {
		this.svComment = svComment;
	}

	public Date getTaskTargetDate() {
		return taskTargetDate;
	}

	public void setTaskTargetDate(Date taskTargetDate) {
		this.taskTargetDate = taskTargetDate;
	}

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

}