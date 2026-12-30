package ohiro.nest.shotcrete.platform;

public interface CommandActor {
    void sendMessage(String message);
    boolean hasPermission(String permission);
}
