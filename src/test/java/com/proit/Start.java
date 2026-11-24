package com.proit;

import java.time.Duration;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.ee10.webapp.WebAppContext;

public class Start {

    public static void main(String[] args) throws Exception {
        int timeout = (int) Duration.ofHours(1).toMillis();

        Server server = new Server();

        ServerConnector connector = new ServerConnector(server);
        connector.setIdleTimeout(timeout);
        connector.setPort(8080);
        server.addConnector(connector);

        WebAppContext webApp = new WebAppContext();
        webApp.setServer(server);
        webApp.setContextPath("/");
        webApp.setWar("src/main/webapp");

        server.setHandler(webApp);

        try {
            System.out.println(
                    ">>> STARTING EMBEDDED JETTY SERVER, PRESS ENTER TO STOP");

            server.start();
            server.join();
        } catch (Exception e) {
            e.printStackTrace();
            server.stop();
            System.exit(1);
        }
    }
}