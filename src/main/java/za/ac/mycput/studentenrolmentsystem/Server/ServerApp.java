
package za.ac.mycput.studentenrolmentsystem.Server;

import java.io.*;
import java.net.*;
import za.ac.mycput.studentenrolmentsystem.Shared.Request;
import za.ac.mycput.studentenrolmentsystem.Shared.Response;



/**
 *
 * @author Mojalefa
 */
public class ServerApp {

    public static void main(String[] args) {
        int port = 12345;
        System.out.println("Server starting...");
        System.out.println("Listening on port " + port);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("Client connected: " + clientSocket.getInetAddress());
                    
                    // Handle each client in a separate thread
                    new ClientHandler(clientSocket).start();
                    
                } catch (IOException e) {
                    System.err.println("Error accepting client connection: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Could not start server on port " + port);
            e.printStackTrace();
        }
    }
    
    private static class ClientHandler extends Thread {
        private Socket clientSocket;
        
        public ClientHandler(Socket socket) {
            this.clientSocket = socket;
        }
        
        @Override
        public void run() {
            try (ObjectOutputStream out = new ObjectOutputStream(clientSocket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(clientSocket.getInputStream())) {
                
                boolean running = true;
                while (running && !clientSocket.isClosed()) {
                    try {
                        Request request = (Request) in.readObject();
                        System.out.println("Received: " + request.getAction());

                        Response response = RequestHandler.handle(request);
                        out.writeObject(response);
                        out.flush();
                        System.out.println("Sent response for: " + request.getAction());
                        
                    } catch (EOFException e) {
                        System.out.println("Client disconnected: " + clientSocket.getInetAddress());
                        running = false;
                    } catch (ClassNotFoundException e) {
                        System.err.println("Error deserializing request: " + e.getMessage());
                    }
                }
                
            } catch (IOException e) {
                System.err.println("Error handling client: " + e.getMessage());
            } finally {
                try {
                    clientSocket.close();
                } catch (IOException e) {
                    System.err.println("Error closing client socket: " + e.getMessage());
                }
            }
        }
    }
}