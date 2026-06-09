package lk.ijse;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;

public class ClientController {

    @FXML private TextField client_bid_amount;
    @FXML private TextField client_name;
    @FXML private TextArea client_text_area;

    private Socket remoteSocket;
    private DataInputStream dataInputStream;
    private DataOutputStream dataOutputStream;
    private String clientName = "";
    private boolean nameSubmitted = false;

    @FXML
    public void initialize() {

        new Thread(() -> {
            try {
                remoteSocket = new Socket("127.0.0.1", 6000);
                dataInputStream = new DataInputStream(remoteSocket.getInputStream());
                dataOutputStream = new DataOutputStream(remoteSocket.getOutputStream());

                while (true) {
                    String message = dataInputStream.readUTF();
                    Platform.runLater(() ->
                            client_text_area.appendText(message + "\n"));
                }

            } catch (Exception e) {
                Platform.runLater(() ->
                        client_text_area.appendText("Disconnected from server.\n"));
            }
        }).start();
    }

    @FXML
    void onBidButtonClicked(ActionEvent event) {
        if (!nameSubmitted) {
            client_text_area.appendText("Please enter your name first.\n");
            return;
        }

        String bidText = client_bid_amount.getText().trim();
        if (bidText.isEmpty()) {
            client_text_area.appendText("Please enter a bid amount.\n");
            return;
        }

        try {
            int bidValue = Integer.parseInt(bidText);

            if (bidValue <= 0) {
                client_text_area.appendText("Please enter a valid bid amount.\n");
                return;
            }

            client_bid_amount.clear();

            new Thread(() -> {
                try {
                    dataOutputStream.writeUTF("BID:" + bidValue);
                    dataOutputStream.flush();
                } catch (Exception e) {
                    Platform.runLater(() ->
                            client_text_area.appendText("Failed to send bid.\n"));
                }
            }).start();

        } catch (NumberFormatException e) {
            client_text_area.appendText("Please enter a valid number.\n");
        }
    }

    @FXML
    void onNameButtonClicked(ActionEvent event) {
        String name = client_name.getText().trim();

        if (name.isEmpty()) {
            return;
        }

        clientName = name;
        nameSubmitted = true;
        client_name.clear();
        client_name.setDisable(true);

        new Thread(() -> {
            try {
                dataOutputStream.writeUTF(clientName);
                dataOutputStream.flush();
            } catch (Exception e) {
                Platform.runLater(() ->
                        client_text_area.appendText("Failed to send name.\n"));
            }
        }).start();
    }
}
