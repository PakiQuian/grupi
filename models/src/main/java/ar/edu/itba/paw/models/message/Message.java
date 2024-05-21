package ar.edu.itba.paw.models.message;

public class Message {

    private final String type, icon, code;

    public Message(final String type, final String icon, final String code) {
        this.type = type;
        this.icon = icon;
        this.code = code;
    }

    public static Message success(final String code) {
        return new Message("success", "circle-check", code);
    }

    public static Message error(final String code) {
        return new Message("danger", "skull", code);
    }

    public static Message warning(final String code) {
        return new Message("warning", "warning", code);
    }

    public static Message info(final String code) {
        return new Message("info", "circle-info", code);
    }

    public String getType() {
        return type;
    }

    public String getIcon() {
        return icon;
    }

    public String getCode() {
        return code;
    }

}
