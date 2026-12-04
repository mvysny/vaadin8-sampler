package example;

import com.github.mvysny.vaadinboot.VaadinBoot;
import org.jetbrains.annotations.Nullable;

public class Main {
    public static void main(String[] args) throws Exception {
        // don't open the browser automatically: Vaadin-Boot doesn't really support
        // Vaadin 8 and can't detect the production mode; it would assume dev mode and would try to
        // open the browser even when running from Docker.
        new VaadinBoot().openBrowserInDevMode(false).setPort(port(System.getenv("PORT"))).run();
    }

    /**
     * The port to listen on: {@code $PORT} when set, as v-herd.app (herokuish) sets it, otherwise
     * 8080. Vaadin Boot 10.x reads no environment variable for the port, not even {@code SERVER_PORT}.
     */
    static int port(@Nullable String env) {
        return env == null || env.trim().isEmpty() ? 8080 : Integer.parseInt(env.trim());
    }
}
