package request;

public class CreateSuccess extends Success {
    public String name;
    public String password;
    public CreateSuccess() {
    }

    public CreateSuccess(String message) {
        super(message);
    }

    public CreateSuccess(String message, String name, String password) {
        super(message);
        this.name = name;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}