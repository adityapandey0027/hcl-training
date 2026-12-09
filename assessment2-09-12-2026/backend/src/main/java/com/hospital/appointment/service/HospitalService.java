package com.hospital.appointment.service;

import com.hospital.appointment.model.*;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.Collectors;

@Service
public class HospitalService {

    // Predefined immutable collections using List.of() & Map.of()
    private final List<Doctor> doctors = List.of(
            new Doctor(101, "Dr. Amit", "Cardiologist", 800),
            new Doctor(102, "Dr. Priya", "Dermatologist", 600),
            new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
            new Doctor(104, "Dr. Neha", "Dentist", 500),
            new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );

    private final Map<Integer, Patient> patients = Map.of(
            201, new Patient(201, "Rahul", 34, "9876543210"),
            202, new Patient(202, "Ananya", 28, "9876543211"),
            203, new Patient(203, "Vikram", 45, "9876543212"),
            204, new Patient(204, "Sneha", 31, "9876543213")
    );

    private final Map<Integer, Appointment> appointments = new ConcurrentHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(5001);
    private final ExecutorService executor = Executors.newFixedThreadPool(2);

    // --- Module 1: Doctor & Patient Management ---

    public List<Doctor> getDoctors(String specialization, Boolean above600, String sortByFee) {
        Predicate<Doctor> specFilter = doc -> (specialization == null || specialization.isBlank())
                || doc.specialization().equalsIgnoreCase(specialization.strip());

        Predicate<Doctor> feeFilter = doc -> (above600 == null || !above600) || doc.fee() > 600;

        var stream = doctors.stream()
                .filter(specFilter.and(feeFilter));

        if ("asc".equalsIgnoreCase(sortByFee)) {
            stream = stream.sorted(Comparator.comparingDouble(Doctor::fee));
        } else if ("desc".equalsIgnoreCase(sortByFee)) {
            stream = stream.sorted(Comparator.comparingDouble(Doctor::fee).reversed());
        }

        return stream.toList();
    }

    public Optional<Doctor> findDoctorById(int id) {
        return doctors.stream().filter(d -> d.id() == id).findFirst();
    }

    public Optional<Patient> findPatientById(int id) {
        return Optional.ofNullable(patients.get(id));
    }

    public List<Patient> getAllPatients() {
        return List.copyOf(patients.values());
    }

    // --- Module 2: Appointment Booking & Management ---

    public BookingResult bookAppointment(BookingRequest req) {
        if (req.patientId() == null || req.patientId().isBlank()
                || req.doctorId() == null || req.doctorId().isBlank()) {
            return new BookingResult.Failure("Patient ID and Doctor ID must not be blank.");
        }

        int pId, dId;
        try {
            pId = Integer.parseInt(req.patientId().strip());
            dId = Integer.parseInt(req.doctorId().strip());
        } catch (NumberFormatException e) {
            return new BookingResult.Failure("Patient ID and Doctor ID must be numeric.");
        }

        Optional<Patient> patientOpt = findPatientById(pId);
        if (patientOpt.isEmpty()) {
            return new BookingResult.Failure("Invalid Patient ID: " + pId);
        }

        Optional<Doctor> doctorOpt = findDoctorById(dId);
        if (doctorOpt.isEmpty()) {
            return new BookingResult.Failure("Invalid Doctor ID: " + dId);
        }

        Doctor doctor = doctorOpt.get();
        Patient patient = patientOpt.get();

        // Prevent duplicate bookings for same doctor, date, and time
        boolean duplicate = appointments.values().stream()
                .anyMatch(a -> a.status() == AppointmentStatus.BOOKED
                        && a.doctorId() == doctor.id()
                        && a.appointmentDate().equals(req.date())
                        && a.appointmentTime().equals(req.time()));

        if (duplicate) {
            return new BookingResult.Failure(
                    "Slot unavailable: %s already has a booking on %s at %s."
                            .formatted(doctor.name(), req.date(), req.time())
            );
        }

        Supplier<Integer> nextId = idGenerator::getAndIncrement;
        Appointment appointment = new Appointment(
                nextId.get(),
                patient.id(),
                patient.name(),
                doctor.id(),
                doctor.name(),
                req.date(),
                req.time(),
                doctor.fee(),
                AppointmentStatus.BOOKED
        );

        appointments.put(appointment.appointmentId(), appointment);
        return new BookingResult.Success(appointment);
    }

    public List<Appointment> getAllAppointments() {
        return appointments.values().stream()
                .sorted(Comparator.comparingInt(Appointment::appointmentId))
                .toList();
    }

    public Optional<Appointment> findAppointmentById(int id) {
        return Optional.ofNullable(appointments.get(id));
    }

    public List<Appointment> getTodaysAppointments() {
        LocalDate today = LocalDate.now();
        return appointments.values().stream()
                .filter(a -> a.appointmentDate().equals(today))
                .sorted(Comparator.comparing(Appointment::appointmentTime))
                .toList();
    }

    public Optional<Appointment> cancelAppointment(int id) {
        return Optional.ofNullable(appointments.computeIfPresent(id, (k, existing) ->
                switch (existing.status()) {
                    case CANCELLED -> existing;
                    case BOOKED -> existing.withStatus(AppointmentStatus.CANCELLED);
                }
        ));
    }

    // --- Module 3: Analytics & Async Report ---

    public HospitalReport generateReportSync() {
        var all = new ArrayList<>(appointments.values());
        long total = all.size();
        long booked = all.stream().filter(a -> a.status() == AppointmentStatus.BOOKED).count();
        long cancelled = all.stream().filter(a -> a.status() == AppointmentStatus.CANCELLED).count();

        Function<List<Appointment>, Double> revenueCalc = list -> list.stream()
                .filter(a -> a.status() == AppointmentStatus.BOOKED)
                .mapToDouble(Appointment::fee)
                .sum();

        double totalRevenue = revenueCalc.apply(all);

        Map<String, Long> doctorWise = all.stream()
                .collect(Collectors.groupingBy(Appointment::doctorName, Collectors.counting()));

        String topDoctor = doctorWise.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey() + " (" + e.getValue() + ")")
                .orElse("N/A");

        String formattedText = formatReportTextBlock(total, booked, cancelled, totalRevenue, topDoctor, doctorWise);
        return new HospitalReport(total, booked, cancelled, totalRevenue, topDoctor, doctorWise, formattedText);
    }

    public CompletableFuture<HospitalReport> generateReportAsync() {
        // Task 1: Callable/Future style stats calculation via ExecutorService
        Callable<long[]> statsCallable = () -> {
            Thread.sleep(300); // Simulate analytics computation
            var all = new ArrayList<>(appointments.values());
            long total = all.size();
            long booked = all.stream().filter(a -> a.status() == AppointmentStatus.BOOKED).count();
            long cancelled = all.stream().filter(a -> a.status() == AppointmentStatus.CANCELLED).count();
            return new long[]{total, booked, cancelled};
        };

        CompletableFuture<long[]> statsFuture = CompletableFuture.supplyAsync(() -> {
            try {
                return executor.submit(statsCallable).get();
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        }, executor);

        // Task 2: Revenue & doctor grouping via CompletableFuture
        CompletableFuture<Double> revenueFuture = CompletableFuture.supplyAsync(() ->
                appointments.values().stream()
                        .filter(a -> a.status() == AppointmentStatus.BOOKED)
                        .mapToDouble(Appointment::fee)
                        .sum(), executor);

        return statsFuture.thenCombine(revenueFuture, (stats, revenue) -> {
            Map<String, Long> doctorWise = appointments.values().stream()
                    .collect(Collectors.groupingBy(Appointment::doctorName, Collectors.counting()));

            String topDoctor = doctorWise.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(e -> e.getKey() + " (" + e.getValue() + ")")
                    .orElse("N/A");

            String text = formatReportTextBlock(stats[0], stats[1], stats[2], revenue, topDoctor, doctorWise);
            return new HospitalReport(stats[0], stats[1], stats[2], revenue, topDoctor, doctorWise, text);
        }).thenApply(report -> {
            Consumer<HospitalReport> logger = r -> System.out.println("Async Report Ready:\n" + r.generatedReportText());
            logger.accept(report);
            return report;
        });
    }

    private String formatReportTextBlock(long total, long booked, long cancelled,
                                         double revenue, String topDoctor, Map<String, Long> doctorWise) {
        String breakdown = doctorWise.isEmpty()
                ? "  No appointments recorded"
                : doctorWise.entrySet().stream()
                .map(e -> "  %-12s : %d".formatted(e.getKey(), e.getValue()))
                .collect(Collectors.joining("\n"));

        return """
                ========== HOSPITAL REPORT ==========
                Total Appointments  : %d
                Booked Appointments : %d
                Cancelled           : %d
                Total Revenue       : Rs.%.0f
                Top Doctor          : %s
                Doctor Wise Appointments:
                %s
                =====================================
                """.formatted(total, booked, cancelled, revenue, topDoctor, breakdown);
    }

    @PreDestroy
    public void shutdown() {
        executor.shutdown();
    }
}