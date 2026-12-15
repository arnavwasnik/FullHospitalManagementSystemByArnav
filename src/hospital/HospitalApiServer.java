package hospital;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HospitalApiServer {
    private final HospitalManagement management = new HospitalManagement();

    public static void main(String[] args) throws IOException {
    int port = Integer.parseInt(
        System.getenv().getOrDefault("PORT", "8080")
    );

    new HospitalApiServer().start(port);
}
    private void handleApiRoot(HttpExchange exchange) throws IOException {
    if (handleCors(exchange)) return;

    if ("GET".equals(exchange.getRequestMethod())) {
        sendJson(exchange, 200,
                "{\"status\":\"ok\",\"service\":\"City Care Hospital API\",\"endpoints\":[\"/api/patients\",\"/api/doctors\",\"/api/appointments\"]}");
    } else {
        sendError(exchange, 405, "Method not allowed");
    }
}

    public void start(int port) throws IOException {
        management.initializeDoctors();

        HttpServer server = HttpServer.create(
    new InetSocketAddress("0.0.0.0", port), 0
);
        server.createContext("/api/patients", this::handlePatients);
        server.createContext("/api/doctors", this::handleDoctors);
        server.createContext("/api/appointments", this::handleAppointments);
        server.createContext("/api", this::handleApiRoot);
        server.start();

        System.out.println("Hospital API running at http://localhost:" + port + "/api");
    }

    private void handlePatients(HttpExchange exchange) throws IOException {
        if (handleCors(exchange)) return;

        try {
            String method = exchange.getRequestMethod();
            if ("GET".equals(method)) {
                sendJson(exchange, 200, patientsArrayJson());
                return;
            }

            if ("POST".equals(method)) {
                Map<String, String> body = parseFlatJson(readBody(exchange));
                String name = body.get("name");
                String gender = body.get("gender");
                String mobile = body.get("mobileNumber");
                String email = body.get("email");
                if (mobile != null) {
    mobile = mobile.trim();
}

if (email != null) {
    email = email.trim();
}
                String address = body.get("address");
                int age = Integer.parseInt(body.getOrDefault("age", "0"));

                if (name == null || name.trim().isEmpty()) {
                    sendError(exchange, 400, "Patient name is required");
                    return;
                }
                if (age <= 0 || age > 100) {
                    sendError(exchange, 400, "Age must be between 1 and 100");
                    return;
                }
                if (mobile == null || !mobile.matches("[6-9][0-9]{9}")) {
                    sendError(exchange, 400, "Mobile number must be a valid 10-digit Indian mobile number");
                    return;
                }
                String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

if (email == null || !email.matches(emailRegex)) {
    sendError(exchange, 400, "Invalid email address");
    return;
}
                for (int i = 0; i < management.patientCount; i++) {
                    if (mobile.equals(management.patients[i].getMobileNumber())) {
                        sendError(exchange, 409, "Mobile number already registered");
                        return;
                    }
                }
                if (management.patientCount >= management.patients.length) {
                    sendError(exchange, 409, "Patient capacity reached");
                    return;
                }

                String id = "P" + (101 + management.patientCount);
                Patient patient = new Patient(name.trim(), age, mobile, id,
                        gender != null ? gender : "",
                        email != null ? email : "",
                        address != null ? address : "");
                management.patients[management.patientCount++] = patient;

                sendJson(exchange, 201, "{\"patient\":" + patientJson(patient) + "}");
                return;
            }

            sendError(exchange, 405, "Method not allowed");
        } catch (NumberFormatException e) {
            sendError(exchange, 400, "Invalid number format");
        } catch (Exception e) {
            sendError(exchange, 500, "Server error: " + e.getMessage());
        }
    }

    private void handleDoctors(HttpExchange exchange) throws IOException {
        if (handleCors(exchange)) return;

        if ("GET".equals(exchange.getRequestMethod())) {
            sendJson(exchange, 200, doctorsArrayJson());
        } else {
            sendError(exchange, 405, "Method not allowed");
        }
    }

    private void handleAppointments(HttpExchange exchange) throws IOException {
        if (handleCors(exchange)) return;

        try {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if ("GET".equals(method) && "/api/appointments".equals(path)) {
                sendJson(exchange, 200, appointmentsArrayJson());
                return;
            }

            if ("POST".equals(method) && "/api/appointments".equals(path)) {
                Map<String, String> body = parseFlatJson(readBody(exchange));
                Patient patient = findPatient(body.get("patientId"));
                Doctor doctor = findDoctor(body.get("doctorId"));

                if (patient == null) {
                    sendError(exchange, 404, "Patient not found");
                    return;
                }
                if (doctor == null) {
                    sendError(exchange, 404, "Doctor not found");
                    return;
                }
                if (!doctor.isAvailable()) {
                    sendError(exchange, 409, "Doctor is currently unavailable");
                    return;
                }

                String date = body.get("date");
                String time = body.get("time");
                String reason = body.getOrDefault("reason", "");

                if (date == null || date.trim().isEmpty()
        || time == null || time.trim().isEmpty()) {
    sendError(exchange, 400, "Appointment date and time are required");
    return;
}

                if (isSlotTaken(doctor.getDoctorId(), date, time, null)) {
                    sendError(exchange, 409, "Doctor is already booked for this slot");
                    return;
                }
                if (management.appointmentCount >= management.appointments.length) {
                    sendError(exchange, 409, "Appointment capacity reached");
                    return;
                }

                String id = "A" + (101 + management.appointmentCount);
                Appointment appt = new Appointment(id, date, time, reason, "BOOKED", patient, doctor);
                management.appointments[management.appointmentCount++] = appt;

                sendJson(exchange, 201, "{\"appointment\":" + appointmentJson(appt) + "}");
                return;
            }

            if ("POST".equals(method) && "/api/appointments/cancel".equals(path)) {
                Map<String, String> body = parseFlatJson(readBody(exchange));
                Appointment appt = findAppointment(body.get("appointmentId"));

                if (appt == null) {
                    sendError(exchange, 404, "Appointment not found");
                    return;
                }
                if ("CANCELLED".equals(appt.getStatus())) {
                    sendError(exchange, 409, "Appointment is already cancelled");
                    return;
                }

                appt.setStatus("CANCELLED");
                sendJson(exchange, 200, "{\"appointment\":" + appointmentJson(appt) + "}");
                return;
            }

            if ("POST".equals(method) && "/api/appointments/reschedule".equals(path)) {
                Map<String, String> body = parseFlatJson(readBody(exchange));
                Appointment appt = findAppointment(body.get("appointmentId"));

                if (appt == null) {
                    sendError(exchange, 404, "Appointment not found");
                    return;
                }
                if ("CANCELLED".equals(appt.getStatus())) {
                    sendError(exchange, 409, "Cannot reschedule a cancelled appointment");
                    return;
                }

                String newDate = body.get("date");
                String newTime = body.get("time");
                if (isSlotTaken(appt.getDoctor().getDoctorId(), newDate, newTime, appt.getAppointmentId())) {
                    sendError(exchange, 409, "Doctor is already booked for this new slot");
                    return;
                }

                appt.setAppointmentDate(newDate);
                appt.setAppointmentTime(newTime);
                appt.setStatus("RESCHEDULED");
                sendJson(exchange, 200, "{\"appointment\":" + appointmentJson(appt) + "}");
                return;
            }

            sendError(exchange, 405, "Method not allowed");
        } catch (Exception e) {
            sendError(exchange, 500, "Server error: " + e.getMessage());
        }
    }

    private boolean isSlotTaken(String doctorId, String date, String time, String ignoreApptId) {
        for (int i = 0; i < management.appointmentCount; i++) {
            Appointment a = management.appointments[i];
            if (ignoreApptId != null && ignoreApptId.equals(a.getAppointmentId())) continue;
            if (!"CANCELLED".equals(a.getStatus())
                    && a.getDoctor().getDoctorId().equals(doctorId)
                    && a.getAppointmentDate().equals(date)
                    && a.getAppointmentTime().equals(time)) {
                return true;
            }
        }
        return false;
    }

    private Patient findPatient(String id) {
        if (id == null) return null;
        for (int i = 0; i < management.patientCount; i++) {
            if (id.equals(management.patients[i].getPatientId())) return management.patients[i];
        }
        return null;
    }

    private Doctor findDoctor(String id) {
        if (id == null) return null;
        for (int i = 0; i < management.doctorCount; i++) {
            if (id.equals(management.doctors[i].getDoctorId())) return management.doctors[i];
        }
        return null;
    }

    private Appointment findAppointment(String id) {
        if (id == null) return null;
        for (int i = 0; i < management.appointmentCount; i++) {
            if (id.equals(management.appointments[i].getAppointmentId())) return management.appointments[i];
        }
        return null;
    }

    private boolean handleCors(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return true;
        }
        return false;
    }

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void sendError(HttpExchange exchange, int status, String message) throws IOException {
        sendJson(exchange, status, "{\"error\":\"" + escape(message) + "\"}");
    }

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[1024];
            int n;
            while ((n = is.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            return new String(baos.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private Map<String, String> parseFlatJson(String json) {
        Map<String, String> map = new HashMap<>();
        Pattern p = Pattern.compile("\"([^\"]+)\"\\s*:\\s*(?:\"([^\"]*)\"|(-?[0-9]+(?:\\.[0-9]+)?|true|false))");
        Matcher m = p.matcher(json);
        while (m.find()) {
            map.put(m.group(1), m.group(2) != null ? m.group(2) : m.group(3));
        }
        return map;
    }

    private String patientsArrayJson() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < management.patientCount; i++) {
            if (i > 0) sb.append(",");
            sb.append(patientJson(management.patients[i]));
        }
        return sb.append("]").toString();
    }

    private String doctorsArrayJson() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < management.doctorCount; i++) {
            if (i > 0) sb.append(",");
            sb.append(doctorJson(management.doctors[i]));
        }
        return sb.append("]").toString();
    }

    private String appointmentsArrayJson() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < management.appointmentCount; i++) {
            if (i > 0) sb.append(",");
            sb.append(appointmentJson(management.appointments[i]));
        }
        return sb.append("]").toString();
    }

    private String patientJson(Patient p) {
        return "{"
                + "\"patientId\":\"" + escape(p.getPatientId()) + "\","
                + "\"name\":\"" + escape(p.getName()) + "\","
                + "\"age\":" + p.getAge() + ","
                + "\"gender\":\"" + escape(p.getGender()) + "\","
                + "\"mobileNumber\":\"" + escape(p.getMobileNumber()) + "\","
                + "\"email\":\"" + escape(p.getEmail()) + "\","
                + "\"address\":\"" + escape(p.getAddress()) + "\""
                + "}";
    }

    private String doctorJson(Doctor d) {
        return "{"
                + "\"doctorId\":\"" + escape(d.getDoctorId()) + "\","
                + "\"name\":\"" + escape(d.getName()) + "\","
                + "\"age\":" + d.getAge() + ","
                + "\"mobileNumber\":\"" + escape(d.getMobileNumber()) + "\","
                + "\"specialization\":\"" + escape(d.getSpecialization()) + "\","
                + "\"consultationFee\":" + d.getConsultationFee() + ","
                + "\"available\":" + d.isAvailable()
                + "}";
    }

    private String appointmentJson(Appointment a) {
        return "{"
                + "\"appointmentId\":\"" + escape(a.getAppointmentId()) + "\","
                + "\"appointmentDate\":\"" + escape(a.getAppointmentDate()) + "\","
                + "\"appointmentTime\":\"" + escape(a.getAppointmentTime()) + "\","
                + "\"reason\":\"" + escape(a.getReason()) + "\","
                + "\"status\":\"" + escape(a.getStatus()) + "\","
                + "\"patient\":" + patientJson(a.getPatient()) + ","
                + "\"doctor\":" + doctorJson(a.getDoctor())
                + "}";
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}