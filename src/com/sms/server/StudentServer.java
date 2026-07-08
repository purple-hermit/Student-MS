package com.sms.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * StudentServer listens on PORT and dispatches each accepted client
 * connection to a thread from a fixed-size ExecutorService thread pool.
 *
 * This design:
 *  - Avoids unbounded thread creation (no "thread-per-client" resource leak)
 *  - Demonstrates ExecutorService / thread pool usage as required by the spec
 *  - Gracefully shuts down the pool on JVM exit via a shutdown hook
 */
public class StudentServer {

    private static final int PORT            = 5000;
    private static final int THREAD_POOL_SIZE = 10;   // handles up to 10 concurrent clients

    public static void main(String[] args) {

        ExecutorService pool = Executors.newFixedThreadPool(THREAD_POOL_SIZE);

        // Graceful shutdown hook (Ctrl+C or JVM exit)
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n[Server] Shutting down...");
            pool.shutdown();
            try {
                if (!pool.awaitTermination(5, TimeUnit.SECONDS)) pool.shutdownNow();
            } catch (InterruptedException e) {
                pool.shutdownNow();
            }
            System.out.println("[Server] Stopped.");
        }));

        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║   Student Management Server  — Port " + PORT + "   ║");
        System.out.println("║   Thread pool size: " + THREAD_POOL_SIZE + "                       ║");
        System.out.println("╚══════════════════════════════════════════════╝");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("[Server] Waiting for client connections...\n");

            //noinspection InfiniteLoopStatement
            while (true) {
                Socket clientSocket = serverSocket.accept();
                pool.execute(new ClientHandler(clientSocket));
            }

        } catch (IOException e) {
            System.err.println("[Server] Fatal error: " + e.getMessage());
        }
    }
}
