package com.sms.client;

import java.io.*;
import java.net.Socket;

/**
 * StudentClient opens a fresh socket per request (stateless / connection-per-request model).
 * This keeps the client simple and avoids managing persistent connections from the GUI.
 *
 * Usage:
 *   StudentClient client = new StudentClient("localhost", 5000);
 *   String response = client.sendRequest("GET_ALL");
 */
public class StudentClient {

    private final String host;
    private final int    port;

    public StudentClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    /**
     * Sends a single-line request to the server and returns the single-line response.
     * Returns "ERROR|<reason>" if the connection or I/O fails.
     *
     * @param request  Plain-text command following the SMS protocol
     * @return         Server response string
     */
    public String sendRequest(String request) {
        try (
            Socket       socket = new Socket(host, port);
            PrintWriter  out    = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in   = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            out.println(request);
            String response = in.readLine();
            return response != null ? response : "ERROR|Server returned empty response.";

        } catch (IOException e) {
            return "ERROR|Cannot connect to server at " + host + ":" + port + " — " + e.getMessage();
        }
    }
}
