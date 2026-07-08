package com.sms.server;

import com.sms.db.DatabaseHelper;
import com.sms.model.Student;

import java.io.*;
import java.net.Socket;

/**
 * ClientHandler is a Runnable assigned to each connected client by the thread pool.
 * It reads text commands from the client, delegates to DatabaseHelper, and writes back responses.
 *
 * Protocol (all plain-text, newline-terminated):
 *   Client → Server                  Server → Client
 *   ADD|name|roll|dept|sem|marks  →  SUCCESS|message  or  ERROR|message
 *   GET_ALL                       →  DATA|rec1;;rec2  or  ERROR|message
 *   GET|roll                      →  DATA|record      or  ERROR|message
 *   UPDATE|name|roll|dept|sem|marks→  SUCCESS|message  or  ERROR|message
 *   DELETE|roll                   →  SUCCESS|message  or  ERROR|message
 */
public class ClientHandler implements Runnable {

    private final Socket         socket;
    private final DatabaseHelper db;

    public ClientHandler(Socket socket) {
        this.socket = socket;
        this.db     = new DatabaseHelper();
    }

    @Override
    public void run() {
        System.out.println("[Server] Client connected: " + socket.getInetAddress());
        try (
            BufferedReader in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter    out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String line;
            while ((line = in.readLine()) != null) {
                System.out.println("[Server] Received: " + line);
                String response = process(line.trim());
                System.out.println("[Server] Responding: " + response);
                out.println(response);
            }
        } catch (IOException e) {
            System.out.println("[Server] Client disconnected: " + socket.getInetAddress());
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    // ── Command Dispatcher ────────────────────────────────────────────────────
    private String process(String request) {
        // Split into command + payload (limit 2 so payload can still contain pipes)
        String[] tokens  = request.split("\\|", 2);
        String   command = tokens[0].toUpperCase();
        String   payload = tokens.length > 1 ? tokens[1] : "";

        switch (command) {
            case "ADD":      return handleAdd(payload);
            case "GET_ALL":  return db.getAllStudents();
            case "GET":      return db.getStudentByRoll(payload);
            case "UPDATE":   return handleUpdate(payload);
            case "DELETE":   return db.deleteStudent(payload);
            default:         return "ERROR|Unknown command: " + command;
        }
    }

    // ── ADD handler ───────────────────────────────────────────────────────────
    private String handleAdd(String payload) {
        // payload: name|roll|dept|sem|marks
        String[] d = payload.split("\\|");
        if (d.length < 5) return "ERROR|Malformed ADD request.";
        try {
            Student s = new Student(
                d[0].trim(),
                d[1].trim(),
                d[2].trim(),
                Integer.parseInt(d[3].trim()),
                Double.parseDouble(d[4].trim())
            );
            return db.addStudent(s);
        } catch (NumberFormatException e) {
            return "ERROR|Invalid semester or marks value.";
        }
    }

    // ── UPDATE handler ────────────────────────────────────────────────────────
    private String handleUpdate(String payload) {
        // payload: name|roll|dept|sem|marks
        String[] d = payload.split("\\|");
        if (d.length < 5) return "ERROR|Malformed UPDATE request.";
        try {
            Student s = new Student(
                d[0].trim(),
                d[1].trim(),
                d[2].trim(),
                Integer.parseInt(d[3].trim()),
                Double.parseDouble(d[4].trim())
            );
            return db.updateStudent(s);
        } catch (NumberFormatException e) {
            return "ERROR|Invalid semester or marks value.";
        }
    }
}
