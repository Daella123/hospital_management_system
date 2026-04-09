package com.daella.hospital.model;

import java.time.LocalDateTime;

/**
 * Model class representing a PatientFeedback entity.
 */
public class PatientFeedback {

    private int           feedbackId;
    private int           patientId;
    private int           doctorId;
    private int           appointmentId;
    private int           rating;       // 1–5
    private String        comments;
    private LocalDateTime submittedAt;

    // Convenience fields
    private String patientName;
    private String doctorName;

    public PatientFeedback() {}

    public PatientFeedback(int feedbackId, int patientId, int doctorId,
                           int appointmentId, int rating, String comments) {
        this.feedbackId    = feedbackId;
        this.patientId     = patientId;
        this.doctorId      = doctorId;
        this.appointmentId = appointmentId;
        this.rating        = rating;
        this.comments      = comments;
    }

    // --- Getters & Setters ---
    public int    getFeedbackId()                         { return feedbackId; }
    public void   setFeedbackId(int id)                   { this.feedbackId = id; }

    public int    getPatientId()                          { return patientId; }
    public void   setPatientId(int id)                    { this.patientId = id; }

    public int    getDoctorId()                           { return doctorId; }
    public void   setDoctorId(int id)                     { this.doctorId = id; }

    public int    getAppointmentId()                      { return appointmentId; }
    public void   setAppointmentId(int id)                { this.appointmentId = id; }

    public int    getRating()                             { return rating; }
    public void   setRating(int rating)                   { this.rating = rating; }

    public String getComments()                           { return comments; }
    public void   setComments(String comments)            { this.comments = comments; }

    public LocalDateTime getSubmittedAt()                 { return submittedAt; }
    public void          setSubmittedAt(LocalDateTime ts) { this.submittedAt = ts; }

    public String getPatientName()                        { return patientName; }
    public void   setPatientName(String n)                { this.patientName = n; }

    public String getDoctorName()                         { return doctorName; }
    public void   setDoctorName(String n)                 { this.doctorName = n; }

    @Override
    public String toString() {
        return "PatientFeedback{id=" + feedbackId + ", patient='" + patientName
             + "', rating=" + rating + "/5}";
    }
}
