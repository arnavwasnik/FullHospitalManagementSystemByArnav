package hospital;

import java.util.Scanner;

public class HospitalManagement {
	Patient[] patients = new Patient[100];
	Doctor[] doctors = new Doctor[100];

	Appointment[] appointments = new Appointment[100];

	int patientCount = 0;
	int doctorCount = 0;
	int appointmentCount = 0;

	public void registerPatient() {
		Scanner sc = new Scanner(System.in);
		System.out.println("Enter Patient name ");
		String name = sc.nextLine();

		System.out.println("Enter Age");
		int age = sc.nextInt();
		if (age <= 0 || age > 100) {
			System.out.println("Invaid age");
			return;
		}

		sc.nextLine();

		System.out.println("Enter Gender: ");
		String gender = sc.nextLine();

		
System.out.println("Enter Mobile Number:");
String mobile = sc.nextLine().trim();

if (!mobile.matches("[6-9][0-9]{9}")) {
    System.out.println("Invalid mobile number. Enter a valid 10-digit Indian mobile number.");
    return;
}
for (int i = 0; i < patientCount; i++) {
    if (mobile.equals(patients[i].getMobileNumber())) {
        System.out.println("Mobile number already registered");
        return;
    }
}

System.out.println("Enter Email ID:");
String email = sc.nextLine().trim();

String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

if (!email.matches(emailRegex)) {
    System.out.println("Invalid email address");
    return;
}


		System.out.println("Enter The Address");
		String address = sc.nextLine();

		String patientId = "P" + (101 + patientCount);
		Patient p = new Patient(name, age, mobile, patientId, gender, email, address);

		patients[patientCount] = p;
		patientCount++;

		System.out.println("Patient registered succesffully");
		System.out.println("Patient id is " + patientId);

	}

	public void displayAllPatients() {
		if (patientCount == 0) {
			System.out.println("NO patient regsitred");
		} else {
			for (int i = 0; i < patientCount; i++) {
				System.out.println(patients[i]);
			}
		}
	}

	public void searchPatient() {
		Scanner sc = new Scanner(System.in);
		System.out.println("Enter Patient ID to search for details");
		boolean found = false;

		String patientID = sc.nextLine();
		for (int i = 0; i < patientCount; i++) {
			if (patientID.equals(patients[i].getPatientId())) {
				System.out.println(patients[i]);
				found = true;
				break;
			}

		}
		if (!found) {
			System.out.println("PAtient nOt FOund");
		}
	}

	public void initializeDoctors() {
		Doctor d1 = new Doctor("Dr AMit", 55, "7894567234", "D101", "Cardiologist", 1800, true);
		Doctor d2 = new Doctor("Dr Rahul", 45, "9994467234", "D102", "Dermatologist", 1200, true);
		Doctor d3 = new Doctor("Dr Sneha", 37, "8874127234", "D103", "Orthopedic", 800, true);
		Doctor d4 = new Doctor("Dr Raj", 29, "6894123434", "D104", "Dentist", 500, true);
		Doctor d5 = new Doctor("Dr Priya", 59, "9745567534", "D105", "Neurologist", 2000, true);

		Doctor[] temp = { d1, d2, d3, d4, d5 };
		for (int i = 0; i < temp.length; i++) {
			doctors[doctorCount] = temp[i];
			doctorCount++;
		}

	}

	public void displayAllDoctors() {
		if (doctorCount == 0) {
			System.out.println("No doctors");
		} else {
			int serial=1;
			for (int i = 0; i < doctorCount; i++) {
				System.out.println(serial+".  "+doctors[i]);
				serial++;
			}
			
		}
	}

	public void searchDoctor() {
		Scanner sc = new Scanner(System.in);
		System.out.println("Please eneter the dr id");
		String id= sc.nextLine();
		 
		boolean isfound= false;
		
		for(int i=0; i<doctorCount; i++) {
			if(id.equals(doctors[i].getDoctorId())) {
				System.out.println(doctors[i]);
				isfound= true;
			}
		}
		if(!isfound) {
			System.out.println("Doctors not found");
		}
	}

}

