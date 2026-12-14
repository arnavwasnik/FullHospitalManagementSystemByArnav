package hospital;

public class Patient extends BasePerson{

	private	String patientId;
	private String gender;
	private String email;
	private String address;
	
	
	public Patient(String name, int age, String mobileNumber, String patientId, String gender, String email,
			String address) {
		super(name, age, mobileNumber);
		this.patientId = patientId;
		this.gender = gender;
		this.email = email;
		this.address = address;
	}


	@Override
	public String toString() {
		return "Patient [patientId=" + patientId + ", gender=" + gender + ", email=" + email + ", address=" + address
				+ ", getName()=" + getName() + ", getAge()=" + getAge() + ", getMobileNumber()=" + getMobileNumber()
				+ ", toString()=" + super.toString() + ", getClass()=" + getClass() + ", hashCode()=" + hashCode()
				+ "]";
	}


	public String getPatientId() {
		return patientId;
	}


	public void setPatientId(String patientId) {
		this.patientId = patientId;
	}


	public String getGender() {
		return gender;
	}


	public void setGender(String gender) {
		this.gender = gender;
	}


	public String getEmail() {
		return email;
	}


	public void setEmail(String email) {
		this.email = email;
	}


	public String getAddress() {
		return address;
	}


	public void setAddress(String address) {
		this.address = address;
	}


	

		
	}


