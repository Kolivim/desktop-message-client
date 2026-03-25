package desktop.client.dto;

public class Contact {

    private String name;
    private String avatar;
    private boolean online;


    public Contact(String name, String avatar, boolean online) {
        this.name = name;
        this.avatar = avatar;
        this.online = online;
    }

    public String getName() { return name; }
    public String getAvatar() { return avatar; }
    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }


}
