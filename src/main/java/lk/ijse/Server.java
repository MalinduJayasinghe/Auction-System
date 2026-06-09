package lk.ijse;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Server {

    private static final int MAX_CLIENTS = 2;
    private static final List<DataOutputStream> clients = new ArrayList<>();
    private static final List<String> clientNames = new ArrayList<>();
    static ServerSocket serverSocket = null;

    private static int highestBid = 0;
    private static String highestBidder = "";

    public static void main(String[] args) throws IOException {

        serverSocket = new ServerSocket(6000);
        System.out.println("Auction Server Started - Port 6000\n");
        System.out.println("Item: Vintage Watch | Starting Price: LKR 5,000\n");

        new Thread(() -> {
            try {
                for (int i = 0; i < MAX_CLIENTS; i++) {
                    Socket clientSocket = serverSocket.accept();
                    DataOutputStream dos = new DataOutputStream(clientSocket.getOutputStream());
                    DataInputStream dis = new DataInputStream(clientSocket.getInputStream());

                    synchronized (clients) {
                        clients.add(dos);
                    }

                    new Thread(() -> {
                        String name = "";
                        try {
                            name = dis.readUTF();
                            final String clientName = name;
                            synchronized (clientNames) {
                                clientNames.add(clientName);
                            }
                            System.out.println("Client Connected: " + clientName);

                            dos.writeUTF("Auction Server Started - Port 6000");
                            dos.flush();
                            dos.writeUTF("Item: Vintage Watch | Starting Price: LKR 5,000");
                            dos.flush();
                            dos.writeUTF("Client Connected: " + clientName);
                            dos.flush();

                            while (true) {
                                String message = dis.readUTF();
                                if (message.startsWith("BID:")) {
                                    int bidValue = Integer.parseInt(message.substring(4).trim());
                                    String result = validBid(clientName, bidValue);
                                    System.out.println(result);
                                    broadcastMessage(result);
                                }
                            }

                        } catch (Exception e) {
                        }
                    }).start();
                }
            } catch (Exception e) {
            }
        }).start();

        Scanner scanner = new Scanner(System.in);
        while (true) {
            String message = scanner.nextLine();
            if (message.equalsIgnoreCase("END")) {
                String endMsg;
                if (highestBidder.isEmpty()) {
                    endMsg = "[Auction Closed] No bids were placed.";
                } else {
                    endMsg = "[Auction Closed] WINNER: " + highestBidder + " - LKR " + highestBid;
                }
                System.out.println(endMsg);
                broadcastMessage(endMsg);
                try { serverSocket.close(); } catch (IOException ignored) {}
                break;
            }
        }
    }

    public static String validBid(String clientName, int bidAmount) {
        int startingPrice = 5000;

        if (bidAmount < startingPrice) {
            return "BID REJECTED - " + clientName + ": LKR " + bidAmount + " (too low)";
        } else if (bidAmount > highestBid) {
            highestBid = bidAmount;
            highestBidder = clientName;
            return "BID ACCEPTED - " + clientName + ": LKR " + bidAmount + " (new highest)";
        } else {
            return "BID REJECTED - " + clientName + ": LKR " + bidAmount + " (too low)";
        }
    }

    private static void broadcastMessage(String message) {
        synchronized (clients) {
            for (DataOutputStream dos : clients) {
                try {
                    dos.writeUTF(message);
                    dos.flush();
                } catch (IOException e) {
                }
            }
        }
    }
}
