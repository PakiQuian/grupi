package ar.edu.itba.paw.models;

public class Message {
    private final String type, icon, message;

    public Message(final String type, final String icon, final String message) {
        this.type = type;
        this.icon = icon;
        this.message = message;
    }

    public static Message success(final String message) {
        return new Message("success", "circle-check", message);
    }

    public static Message error(final String message) {
        return new Message("danger", "skull", message);
    }

    public static Message warning(final String message) {
        return new Message("warning", "warning", message);
    }

    public static Message info(final String message) {
        return new Message("info", "circle-info", message);
    }

    public String getType() {
        return type;
    }

    public String getIcon() {
        return icon;
    }

    public String getMessage() {
        return message;
    }

}
