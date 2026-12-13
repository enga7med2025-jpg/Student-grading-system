public abstract class Person {

    private String id;
    private String name;
    private String email;
    private String phone;

    public Person(String id, String name, String email, String phone) {
<<<<<<< HEAD
        super();
        this.id = id;
=======
        if (id == null || id.trim().isEmpty()) {// Validate that the ID is not null or empty
            throw new IllegalArgumentException("ID cannot be null or empty.");
        }
        this.id = id.trim();
>>>>>>> 1059a70e8cceed6fa94b2c8d9a1b7530e94f5b83
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public abstract String getRole();
<<<<<<< HEAD
=======

    @Override
    public String toString() {//return more detailed string representation of the Person object, including role, ID, name, email, and phone
        return "[" + getRole() + "] ID: " + id + " | Name: " + name + " | Email: " + email + " | Phone: " + phone;
    }
>>>>>>> 1059a70e8cceed6fa94b2c8d9a1b7530e94f5b83
}