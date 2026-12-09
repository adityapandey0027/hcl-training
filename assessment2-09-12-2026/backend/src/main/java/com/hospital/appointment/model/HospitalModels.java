package com.hospital.appointment.model;

import java.time.LocalDate;
import java.time.LocalTime;

public record Doctor(int id, String name, String specialization, double fee) {}

public record Patient(int id, String name, int age, String contact) {}

public enum AppointmentStatus {
    BOOKED, CANCELLED
}

public record Appointment(
        int appointmentId,
        int patientId,
        String patientName,
        int doctorId,
        String doctorName,
        LocalDate appointmentDate,
        LocalTime appointmentTime,
        double fee,
        AppointmentStatus status
) {
    public Appointment withStatus(AppointmentStatus newStatus) {
        return new Appointment(
                appointmentId, patientId, patientName, doctorId, doctorName,
                appointmentDate, appointmentTime, fee, newStatus
        );
    }
}

public record BookingRequest(
        String patientId,
        String doctorId,
        LocalDate date,
        LocalTime time
) {}

public record HospitalReport(
        long totalAppointments,
        long bookedAppointments,
        long cancelledAppointments,
        double totalRevenue,
        String topDoctor,
        java.util.Map<String, Long> doctorWiseAppointments,
        String generatedReportText
) {}

// Sealed Interface for Booking Outcomes (Pattern Matching)
public sealed interface BookingResult permits BookingResult.Success, BookingResult.Failure {
    record Success(Appointment appointment) implements BookingResult {}
    record Failure(String reason) implements BookingResult {}
}