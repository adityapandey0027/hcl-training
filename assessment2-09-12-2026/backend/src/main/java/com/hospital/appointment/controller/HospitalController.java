package com.hospital.appointment.controller;

import com.hospital.appointment.model.*;
import com.hospital.appointment.service.HospitalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class HospitalController {

    private final HospitalService hospitalService;

    public HospitalController(HospitalService hospitalService) {
        this.hospitalService = hospitalService;
    }

    // Module 1 Endpoints
    @GetMapping("/doctors")
    public List<Doctor> getDoctors(
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) Boolean above600,
            @RequestParam(required = false) String sort) {
        return hospitalService.getDoctors(specialization, above600, sort);
    }

    @GetMapping("/patients")
    public List<Patient> getAllPatients() {
        return hospitalService.getAllPatients();
    }

    @GetMapping("/patients/{id}")
    public ResponseEntity<?> getPatient(@PathVariable int id) {
        return hospitalService.findPatientById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Patient not found with ID: " + id)));
    }

    // Module 2 Endpoints
    @PostMapping("/appointments")
    public ResponseEntity<?> bookAppointment(@RequestBody BookingRequest request) {
        BookingResult result = hospitalService.bookAppointment(request);

        // Sealed Interface Pattern Matching
        return switch (result) {
            case BookingResult.Success s -> ResponseEntity.status(HttpStatus.CREATED).body(s.appointment());
            case BookingResult.Failure f -> ResponseEntity.badRequest().body(Map.of("error", f.reason()));
        };
    }

    @GetMapping("/appointments")
    public List<Appointment> getAppointments() {
        return hospitalService.getAllAppointments();
    }

    @GetMapping("/appointments/today")
    public List<Appointment> getTodaysAppointments() {
        return hospitalService.getTodaysAppointments();
    }

    @GetMapping("/appointments/{id}")
    public ResponseEntity<?> getAppointmentById(@PathVariable int id) {
        return hospitalService.findAppointmentById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Appointment not found with ID: " + id)));
    }

    @PatchMapping("/appointments/{id}/cancel")
    public ResponseEntity<?> cancelAppointment(@PathVariable int id) {
        return hospitalService.cancelAppointment(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Appointment not found with ID: " + id)));
    }

    // Module 3 Endpoints
    @GetMapping("/reports/sync")
    public HospitalReport getSyncReport() {
        return hospitalService.generateReportSync();
    }

    @GetMapping("/reports/async")
    public CompletableFuture<HospitalReport> getAsyncReport() {
        return hospitalService.generateReportAsync();
    }
}