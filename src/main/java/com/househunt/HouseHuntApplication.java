package com.househunt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.net.InetSocketAddress;
import java.net.Socket;

@SpringBootApplication
@EnableRetry
@EnableScheduling
public class HouseHuntApplication {

    public static void main(String[] args) {
        logDatabaseTarget();
        SpringApplication.run(HouseHuntApplication.class, args);
    }

    /**
     * Logs the database target (host/port/name - never the password) and does a
     * quick TCP reachability probe before Spring/Flyway start. This makes a
     * blocked/unreachable MySQL (e.g. cPanel "Remote MySQL" allow-list not
     * including the container's egress IP) obvious in the first lines of the log.
     */
    private static void logDatabaseTarget() {
        String host = System.getenv().getOrDefault("DB_HOST", "(unset)");
        String port = System.getenv().getOrDefault("DB_PORT", "3306");
        String name = System.getenv().getOrDefault("DB_NAME", "(unset)");
        System.out.println("[startup] DB target: host=" + host + " port=" + port + " name=" + name);

        if ("(unset)".equals(host) || "localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host)) {
            System.out.println("[startup] WARNING: DB_HOST is not set to a remote host. "
                    + "From a container this will fail - set DB_HOST to the MySQL server host/IP.");
            return;
        }
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, Integer.parseInt(port)), 5000);
            System.out.println("[startup] TCP probe to " + host + ":" + port + " succeeded");
        } catch (Exception e) {
            System.out.println("[startup] TCP probe to " + host + ":" + port + " FAILED: "
                    + e.getClass().getSimpleName() + ": " + e.getMessage()
                    + " -> check cPanel Remote MySQL allow-list / firewall for this container's egress IP");
        }
    }
}
