package server;

import java.io.IOException;

public class ServerMain {

    public static void main(String[] args) {

        EventPlannerServer server = new EventPlannerServer(5555);

        try {
            server.listen();
            System.out.println("Server started on port 5555");
        } catch (IOException e) {
            System.out.println("Failed to start server: " + e.getMessage());
        }
    }
}