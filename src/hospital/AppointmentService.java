package hospital;

import java.util.Scanner;

public class AppointmentService {
	HospitalManagement hm;

	public AppointmentService(HospitalManagement hm) {
		this.hm = hm;
	}

	public void bookAppointment() throws PatientNotFoundException {

		Scanner sc = new Scanner(System.in);
		System.out.println("Enter PAtient id");
		String id = sc.nextLine();
		boolean isfound = false;
		Patient selectedPatient = null;

		for (int i = 0; i < hm.patientCount; i++) {
			if (hm.patients[i].getPatientId().equals(id)) {
				isfound = true;
				selectedPatient = hm.patients[i];
				break;
			}
		}
		if (!isfound) {
			throw new PatientNotFoundException("Patient not found in records");
		}

		hm.displayAllDoctors();
		System.out.println("Select form 1 - 5 ");
		int choice = sc.nextInt();
		Doctor selectedDoctor = null;
		if (choice >= 1 && hm.doctorCount >= choice) {
			selectedDoctor = hm.doctors[choice - 1];
		} else {
			System.out.println("invalid doctor selecetion");
			return;
		}
		System.out.println("Enter Appointment Date (dd-MM-yyyy):");
		String appointmentDate = sc.next();
		System.out.println("Enter Appointment Time (HH:mm):");
		String appointmentTime = sc.next();

		boolean slotAvailable = true;

		for (int i = 0; i < hm.appointmentCount; i++) {
			Appointment ap = hm.appointments[i];
			if (ap.getDoctor().getDoctorId().equals(selectedDoctor.getDoctorId())
					&& ap.getAppointmentDate().equals(appointmentDate)
					&& ap.getAppointmentTime().equals(appointmentTime) && ap.getStatus().equals("BOOKED")) {

				slotAvailable = false;
				break;
			}
		}
		if (!slotAvailable) {
			System.out.println("Doctor is already booked for this slot.");
			return;
		}
		System.out.println("Enter Reason for Appointment:");
		String reason = sc.next();

		String appointmentId = "A" + (101 + hm.appointmentCount);
		String status = "BOOKED";

		Appointment appointment = new Appointment(appointmentId, appointmentDate, appointmentTime, reason, status,
				selectedPatient, selectedDoctor);
		hm.appointments[hm.appointmentCount] = appointment;
		hm.appointmentCount++;

		System.out.println("Your Appointment is booked successfully.........");
		System.out.println(appointment);
	}

	public void viewAppointment() {
		Scanner sc = new Scanner(System.in);
		System.out.println("Eneter appointment id to view");
		String appointmentid = sc.nextLine();
		boolean isFound = false;

		for (int i = 0; i < hm.appointmentCount; i++) {
			if (appointmentid.equals(hm.appointments[i].getAppointmentId())) {
				isFound = true;
				System.out.println(hm.appointments[i]);
				break;
			}
		}
		if (!isFound) {
			System.out.println("Appointment not found");
		}
	}

	public void cancelAppointment() {
		Scanner sc = new Scanner(System.in);
		System.out.println("Enter appointment id to Cancel");
		String appointmentid = sc.nextLine();

		boolean isFound = false;

		for (int i = 0; i < hm.appointmentCount; i++) {

			if (appointmentid.equals(hm.appointments[i].getAppointmentId())) {

				isFound = true;

				if (hm.appointments[i].getStatus().equals("CANCELLED")) {
					System.out.println("Appointment is already cancelled");
				} else {
					hm.appointments[i].setStatus("CANCELLED");
					System.out.println("Appointment cancelled successfully");
				}

				break;
			}
		}

		if (!isFound) {
			System.out.println("Appointment not found");
		}
	}

	public void rescheduleAppointment() {
		Scanner sc = new Scanner(System.in);

		System.out.println("Enter appointment id to reschedule");
		String appointmentId = sc.nextLine();

		boolean isFound = false;

		for (int i = 0; i < hm.appointmentCount; i++) {

			if (appointmentId.equals(hm.appointments[i].getAppointmentId())) {

				isFound = true;

				if (hm.appointments[i].getStatus().equals("CANCELLED")) {
					System.out.println("Cannot reschedule a cancelled appointment");
					break;
				}

				System.out.println("Enter new appointment date (dd-MM-yyyy):");
				String newDate = sc.next();

				System.out.println("Enter new appointment time (HH:mm):");
				String newTime = sc.next();

				hm.appointments[i].setAppointmentDate(newDate);
				hm.appointments[i].setAppointmentTime(newTime);
				hm.appointments[i].setStatus("RESCHEDULED");

				System.out.println("Appointment rescheduled successfully");
				break;
			}
		}

		if (!isFound) {
			System.out.println("Appointment not found");
		}
	}
	public void generateReceipt() {
	    Scanner sc = new Scanner(System.in);

	    System.out.println("Enter appointment id");
	    String appointmentId = sc.nextLine();

	    boolean isFound = false;

	    for (int i = 0; i < hm.appointmentCount; i++) {

	        Appointment ap = hm.appointments[i];

	        if (appointmentId.equals(ap.getAppointmentId())) {

	            isFound = true;

	            System.out.println("\n------ APPOINTMENT RECEIPT ------");
	            System.out.println("Appointment ID: " + ap.getAppointmentId());
	            System.out.println("Patient Name: " + ap.getPatient().getName());
	            System.out.println("Doctor Name: " + ap.getDoctor().getName());
	            System.out.println("Specialization: " + ap.getDoctor().getSpecialization());
	            System.out.println("Date: " + ap.getAppointmentDate());
	            System.out.println("Time: " + ap.getAppointmentTime());
	            System.out.println("Reason: " + ap.getReason());
	            System.out.println("Status: " + ap.getStatus());
	            System.out.println("Consultation Fee: " + ap.getDoctor().getConsultationFee());
	            System.out.println("---------------------------------");

	            break;
	        }
	    }

	    if (!isFound) {
	        System.out.println("Appointment not found");
	    }
	}
}
