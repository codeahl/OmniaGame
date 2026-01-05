package coms309.people;


/**
 * Provides the Definition/Structure for the people row
 *
 * @author Vivek Bengre
 */


/// ADDED AGE AND SSN AS ATTRIBUTES OF PEOPLE
public class Person {

    private String firstName;

    private String lastName;

    private String address;

    private String telephone;

    private String ssn;

    private int age;

    public Person() {

    }

    public Person(String firstName, String lastName, String address, String telephone, String ssn, int age) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.telephone = telephone;
        this.ssn = ssn;
        this.age = age;
    }

    public String getFirstName() {
        return this.firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return this.lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getAddress() {
        return this.address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getTelephone() {
        return this.telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getSSN() {
        return this.ssn;
    }

    public void setSSN(String ssn) {
        this.ssn = ssn;
    }

    public int getAge() {
        return this.age;
    }

    public void setAge(int age) {
        this.age = age;
    }


    @Override
    public String toString() {
        return firstName + " " 
               + lastName + " "
               + address + " "
               + telephone + " "
                + ssn + " "
                + age;
    }
}
