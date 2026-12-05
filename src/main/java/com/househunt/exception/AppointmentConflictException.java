package com.househunt.exception;

/**
 * Exception thrown when an appointment time slot conflict is detected
 * (double-booking prevention)
 */
public class AppointmentConflictException extends RuntimeException {

    private Long agentId;
    private String appointmentDate;
    private String timeSlot;

    public AppointmentConflictException(String message) {
        super(message);
    }

    public AppointmentConflictException(String message, Long agentId, String appointmentDate, String timeSlot) {
        super(message);
        this.agentId = agentId;
        this.appointmentDate = appointmentDate;
        this.timeSlot = timeSlot;
    }

    public Long getAgentId() {
        return agentId;
    }

    public String getAppointmentDate() {
        return appointmentDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }
}