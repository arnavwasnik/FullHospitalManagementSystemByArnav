package hospital;

import java.util.Scanner;

public class HospitalApp {
	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);

        HospitalManagement hm = new HospitalManagement();
        AppointmentService service = new AppointmentService(hm);
        
        hm.initializeDoctors();
        
        int choice;

        do {
            System.out.println("\n       HOSPITAL APPOINTMENT SYSTEM        ");
            System.out.println("1. Patient Registration");
            System.out.println("2. View All Patients");
            System.out.println("3. Search Patient");
            System.out.println("4. View All Doctors");
            System.out.println("5. Search Doctor");
            System.out.println("6. Book Appointment");
            System.out.println("7. View Appointment");
            System.out.println("8. Cancel Appointment");
            System.out.println("9. Reschedule Appointment");
            System.out.println("10. Generate Receipt");
            System.out.println("11. Exit");

            System.out.println("Enter your choice:");
            choice = sc.nextInt();

            switch (choice) {

            case 1:
                hm.registerPatient();
                break;

            case 2:
                hm.displayAllPatients();
                break;

            case 3:
                hm.searchPatient();
                break;

            case 4:
                hm.displayAllDoctors();
                break;

            case 5:
                hm.searchDoctor();
                break;

            case 6:
                try {
                    service.bookAppointment();
                } catch (PatientNotFoundException e) {
                    System.out.println(e.getMessage());
                }
                break;

            case 7:
                service.viewAppointment();
                break;

            case 8:
                service.cancelAppointment();
                break;

            case 9:
                service.rescheduleAppointment();
                break;

            case 10:
                service.generateReceipt();
                break;

            case 11:
                System.out.println("Thank you for using the system!");
                break;

            default:
                System.out.println("Invalid choice");
            }

        } while (choice != 11);

        sc.close();
    }

}
