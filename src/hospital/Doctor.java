package hospital;

public class Doctor extends BasePerson {
	private String doctorId;
	private String specialization;
	private double consultationFee;
	private boolean available;
	
	@Override
	public String toString() {
	    return "Doctor ID: " + doctorId
	            + "\nName: " + getName()
	            + "\nAge: " + getAge()
	            + "\nMobile: " + getMobileNumber()
	            + "\nSpecialization: " + specialization
	            + "\nConsultation Fee: ₹" + consultationFee
	            + "\nAvailable: " + available;
	}

	public String getDoctorId() {
		return doctorId;
	}

	public void setDoctorId(String doctorId) {
		this.doctorId = doctorId;
	}

	public String getSpecialization() {
		return specialization;
	}

	public void setSpecialization(String specialization) {
		this.specialization = specialization;
	}

	public double getConsultationFee() {
		return consultationFee;
	}

	public void setConsultationFee(double consultationFee) {
		this.consultationFee = consultationFee;
	}

	public boolean isAvailable() {
		return available;
	}

	public void setAvailable(boolean available) {
		this.available = available;
	}

	public Doctor(String name, int age, String mobileNumber, String doctorId, String specialization,
			double consultationFee, boolean available) {
		super(name, age, mobileNumber);
		this.doctorId = doctorId;
		this.specialization = specialization;
		this.consultationFee = consultationFee;
		this.available = available;
	}
	
	

}
