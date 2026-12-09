public class Administrator extends Person {
    public Administrator(String id, String name, String email, String phone) {
        super(id, name, email, phone);
    }

    @Override
    public String getRole() {
        return "Administrator";
    }
}