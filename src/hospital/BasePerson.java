package hospital;

public abstract class BasePerson {
	private String name;
	private int age;
	private String mobileNumber;
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public int getAge() {
		return age;
	}
	public void setAge(int age) {
		this.age = age;
	}
	public String getMobileNumber() {
		return mobileNumber;
	}
	public void setMobileNumber(String mobileNumber) {
		this.mobileNumber = mobileNumber;
	}
	public BasePerson(String name, int age, String mobileNumber) {
		super();
		this.name = name;
		this.age = age;
		this.mobileNumber = mobileNumber;
	}
//	public BasePerson() {
//		super();
//		// TODO Auto-generated constructor stub
//	}
	@Override
	public String toString() {
		return "BasePerson [name=" + name + ", age=" + age + ", mobileNumber=" + mobileNumber + "]";
	}
}
