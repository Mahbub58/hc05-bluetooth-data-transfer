package com.example.paralysisdetector;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;

public class MainActivity extends AppCompatActivity implements TextWatcher {
    // Constants for Intent communication and request codes
    public static final String PAIRED_DEVICES = "com.example.paralysisdetector.PAIRED_DEVICES";
    public static final String SELECTED_DEVICE = "com.example.paralysisdetector.SELECTED_DEVICE";
    public static final int DEVICE_REQUEST_CODE = 1; // Request code for selecting a paired device
    public static final int ENABLE_BLUETOOTH_REQUEST_CODE = 2; // Request code for enabling Bluetooth

    // UI elements for sending data
    private EditText sendAddressEditText;
    private EditText sendCommandEditText; // Data 1 input
    private EditText sendCommand2EditText; // Data 2 input
    private EditText sendCommand3EditText;
    private EditText sendCommand4EditText;
    private EditText sendCommand5EditText;
    private EditText sendCommand6EditText;
    private EditText sendCommand7EditText;
    private EditText sendCommand8EditText;
    private Button selectDeviceButton;
    private Button sendButton;

    // UI elements for displaying received data
    private TextView receiveAddressTextView;
    private TextView receiveMessageTextView;

    // Stores the text entered by the user in the command input fields
    private String sendCommandText1;
    private String sendCommandText2;
    private String sendCommandText3;
    private String sendCommandText4;
    private String sendCommandText5;
    private String sendCommandText6;
    private String sendCommandText7;
    private String sendCommandText8;

    // Stores the currently selected Bluetooth device
    private BluetoothDevice currentSelectedDevice;

    // Standard UUID for the Serial Port Profile (SPP).
    private static final UUID MY_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setTextChangeListeners();
        updateSendButtonState();
    }

    /**
     * Initializes all UI elements by finding them by their IDs from the layout file.
     * Sets up their initial properties and click listeners.
     */
    private void initViews() {
        sendAddressEditText = findViewById(R.id.edit_text_send_address);
        sendAddressEditText.setEnabled(false);
        sendAddressEditText.setFocusable(false);
        sendAddressEditText.setClickable(false);

        sendCommandEditText = findViewById(R.id.edit_text_send_command);
        sendCommand2EditText = findViewById(R.id.edit_text_send_command2);
        sendCommand3EditText = findViewById(R.id.edit_text_send_command3);
        sendCommand4EditText = findViewById(R.id.edit_text_send_command4);
        sendCommand5EditText = findViewById(R.id.edit_text_send_command5);
        sendCommand6EditText = findViewById(R.id.edit_text_send_command6);
        sendCommand7EditText = findViewById(R.id.edit_text_send_command7);
        sendCommand8EditText = findViewById(R.id.edit_text_send_command8);

        selectDeviceButton = findViewById(R.id.select_device_button);
        selectDeviceButton.setOnClickListener(new View.OnClickListener() { // Anonymous inner class
            @Override
            public void onClick(View v) {
                launchPairedDevicesActivity();
            }
        });

        sendButton = findViewById(R.id.send_button);
        sendButton.setOnClickListener(new View.OnClickListener() { // Anonymous inner class
            @Override
            public void onClick(View v) {
                if (currentSelectedDevice != null) {
                    initiateSendReceiveProcess(currentSelectedDevice);
                } else {
                    displayShortUIToast("Please select a Bluetooth device first.");
                }
            }
        });

        receiveAddressTextView = findViewById(R.id.text_view_received_address);
        receiveMessageTextView = findViewById(R.id.text_view_received_message);
    }

    /**
     * Sets up TextWatcher listeners for the EditText fields.
     * These listeners are used to enable/disable the send button dynamically.
     */
    private void setTextChangeListeners() {
        sendCommandEditText.addTextChangedListener(this);
        sendCommand2EditText.addTextChangedListener(this);
        sendCommand3EditText.addTextChangedListener(this);
        sendCommand4EditText.addTextChangedListener(this);
        sendCommand5EditText.addTextChangedListener(this);
        sendCommand6EditText.addTextChangedListener(this);
        sendCommand7EditText.addTextChangedListener(this);
        sendCommand8EditText.addTextChangedListener(this);
    }

    /**
     * Checks if the Bluetooth adapter is available and enabled.
     * Displays appropriate Toast messages if Bluetooth is not set up.
     * @param adapter The BluetoothAdapter instance.
     * @return True if Bluetooth is not set up (either not available or not enabled), false otherwise.
     */
    private boolean bluetoothIsNotSetUp(BluetoothAdapter adapter) {
        if (adapter == null) {
            Toast.makeText(getApplicationContext(), R.string.no_bluetooth_adapter_error, Toast.LENGTH_LONG).show();
            return true;
        }
        if (!adapter.isEnabled()) {
            Toast.makeText(getApplicationContext(), R.string.enable_bluetooth_message, Toast.LENGTH_SHORT).show();
            Intent enableBluetooth = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableBluetooth, ENABLE_BLUETOOTH_REQUEST_CODE);
            return true;
        }
        return false;
    }

    /**
     * Launches PairedDevicesActivity.
     * No permission checks are performed within this method as per request.
     */
    private void launchPairedDevicesActivity() {
        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothIsNotSetUp(adapter)) {
            return;
        }

        // Proceed directly assuming necessary permissions are handled externally (e.g., manifest for older APIs)
        Set<BluetoothDevice> bondedDevices = adapter.getBondedDevices();
        ArrayList<BluetoothDevice> pairedDevices = new ArrayList<>(bondedDevices);

        if (pairedDevices.isEmpty()) {
            displayShortUIToast("No paired devices found. Please pair a device first via device settings.");
            return;
        }

        Bundle bundle = new Bundle();
        bundle.putSerializable(PAIRED_DEVICES, pairedDevices);
        Intent intent = new Intent(this, PairedDevicesActivity.class);
        intent.putExtras(bundle);
        startActivityForResult(intent, DEVICE_REQUEST_CODE);
    }

    // --- TextWatcher Interface Methods ---
    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        // Not used in this implementation.
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        // Not used in this implementation.
    }

    @Override
    public void afterTextChanged(Editable s) {
        updateSendButtonState();
    }
    // --- End TextWatcher Interface Methods ---

    /**
     * Updates the enabled/disabled state of the send button.
     * The send button is enabled only if a Bluetooth device is selected AND
     * both command input fields contain text.
     */
    private void updateSendButtonState() {
        sendCommandText1 = sendCommandEditText.getText().toString().trim();
        sendCommandText2 = sendCommand2EditText.getText().toString().trim();
        sendCommandText3 = sendCommand3EditText.getText().toString().trim();
        sendCommandText4 = sendCommand4EditText.getText().toString().trim();
        sendCommandText5 = sendCommand5EditText.getText().toString().trim();
        sendCommandText6 = sendCommand6EditText.getText().toString().trim();
        sendCommandText7 = sendCommand7EditText.getText().toString().trim();
        sendCommandText8 = sendCommand8EditText.getText().toString().trim();
        boolean isSendButtonEnabled = (currentSelectedDevice != null) && !sendCommandText1.isEmpty() && !sendCommandText2.isEmpty()
                && !sendCommandText3.isEmpty() && !sendCommandText4.isEmpty()&& !sendCommandText5.isEmpty() && !sendCommandText6.isEmpty()
                && !sendCommandText7.isEmpty() && !sendCommandText8.isEmpty();
        sendButton.setEnabled(isSendButtonEnabled);
    }

    /**
     * Callback for the result of activities started with startActivityForResult().
     * @param requestCode The request code passed to startActivityForResult().
     * @param resultCode The result code returned by the child activity.
     * @param data The Intent returned by the child activity.
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == DEVICE_REQUEST_CODE && resultCode == RESULT_OK) {
            if (data != null && data.getExtras() != null) {
                Bundle bundle = data.getExtras();
                BluetoothDevice selectedDevice = bundle.getParcelable(SELECTED_DEVICE);
                if (selectedDevice != null) {
                    currentSelectedDevice = selectedDevice;
                    sendAddressEditText.setText(selectedDevice.getName() + " (" + selectedDevice.getAddress() + ")");
                    displayShortUIToast("Device selected: " + selectedDevice.getName());
                    updateSendButtonState();
                }
            }
        } else if (requestCode == ENABLE_BLUETOOTH_REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                displayShortUIToast("Bluetooth enabled. Please select a device.");
                launchPairedDevicesActivity(); // Retry launching device selection after Bluetooth is enabled
            } else {
                displayShortUIToast("Bluetooth not enabled. Cannot proceed with Bluetooth operations.");
            }
        }
    }

    /**
     * Initiates the entire send and receive process in a background thread.
     * This method handles connection, sending two data packets, waiting, and then receiving two data packets.
     * No permission checks are performed within this method as per request.
     * @param selectedDevice The BluetoothDevice to connect to.
     */
    private void initiateSendReceiveProcess(final BluetoothDevice selectedDevice) {
        new Thread(new Runnable() { // Anonymous inner class for Thread
            @Override
            public void run() {
                BluetoothSocket socket = null;
                OutputStream out = null;
                InputStream in = null;
                try {
                    // Proceed directly with socket creation and connection, assuming permissions are handled externally.
                    socket = selectedDevice.createRfcommSocketToServiceRecord(MY_UUID);
                    displayShortUIToast("Connecting to " + selectedDevice.getName() + "...");
                    socket.connect(); // Blocking call to establish connection

                    out = socket.getOutputStream();
                    in = socket.getInputStream();

                    // Send Data 1
                    int data1 = Integer.parseInt(sendCommandText1, 16);
                    sendData(out, data1, "Data 1");

                    // Wait 5 milliseconds
                    Thread.sleep(5);

                    // Send Data 2
                    int data2 = Integer.parseInt(sendCommandText2, 16);
                    sendData(out, data2, "Data 2");

                    // Wait 5 milliseconds
                    Thread.sleep(5);

                    // Send Data 2
                    int data3 = Integer.parseInt(sendCommandText3, 16);
                    sendData(out, data3, "Data 3");

                    // Wait 5 milliseconds
                    Thread.sleep(5);

                    // Send Data 2
                    int data4 = Integer.parseInt(sendCommandText4, 16);
                    sendData(out, data4, "Data 4");

                    // Wait 5 milliseconds
                    Thread.sleep(5);

                    // Send Data 2
                    int data5 = Integer.parseInt(sendCommandText5, 16);
                    sendData(out, data5, "Data 5");

                    // Wait 5 milliseconds
                    Thread.sleep(5);

                    // Send Data 2
                    int data6 = Integer.parseInt(sendCommandText6, 16);
                    sendData(out, data6, "Data 6");

                    // Wait 5 milliseconds
                    Thread.sleep(5);

                    // Send Data 2
                    int data7 = Integer.parseInt(sendCommandText7, 16);
                    sendData(out, data7, "Data 7");

                    // Wait 5 milliseconds
                    Thread.sleep(5);

                    // Send Data 2
                    int data8 = Integer.parseInt(sendCommandText8, 16);
                    sendData(out, data8, "Data 8");

                    displayShortUIToast("Successfully sent both data packets. Waiting for response...");

                    // Wait 5 seconds for response
                    Thread.sleep(5000);

                    // Receive two bytes
                    byte[] receivedBytes = receiveTwoBytes(in);

                    if (receivedBytes != null ) {
                        if(receivedBytes != null && receivedBytes.length == 8){
                            final int receivedAddressByte = receivedBytes[0] & 0xFF;
                            final int receivedMessageByte = receivedBytes[1] & 0xFF;
                            updateReceivedUI(receivedAddressByte, receivedMessageByte, "Received: Addr=0x" + Integer.toHexString(receivedAddressByte).toUpperCase() + ", Msg=0x" + Integer.toHexString(receivedMessageByte).toUpperCase());
                        }else{
                            final int receivedAddressByte = receivedBytes[0] & 0xFF;
                            updateReceivedUI(receivedAddressByte, Integer.parseInt("FF"), "Received: Addr=0x" + Integer.toHexString(receivedAddressByte).toUpperCase()
                                    + ", Msg=0x" + "FF");
                        }
                    }
                    else {
                        updateReceivedUI_Error("00", "FF", "No data or not enough data received within timeout.");
                    }

                } catch (NumberFormatException e) {
                    displayShortUIToast("Error: Invalid hexadecimal input for command.");
                    e.printStackTrace();
                } catch (IOException e) {
                    displayShortUIToast("Could not send/receive data: " + e.getMessage());
                    e.printStackTrace();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    displayShortUIToast("Send/Receive thread interrupted.");
                    e.printStackTrace();
                } finally {
                    // Ensure streams and socket are closed
                    try {
                        if (out != null) out.close();
                        if (in != null) in.close();
                        if (socket != null) socket.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }).start();
    }

    /**
     * Sends a single byte of data through the OutputStream.
     * @param out The OutputStream to write to.
     * @param data The integer data to send (will be cast to byte).
     * @param dataName A descriptive name for the data (e.g., "Data 1", "Command").
     * @throws IOException If an I/O error occurs during writing.
     */
    private void sendData(OutputStream out, int data, String dataName) throws IOException {
        out.write(data);
        displayShortUIToast("Sent " + dataName + ": 0x" + Integer.toHexString(data).toUpperCase());
    }

    /**
     * Attempts to read exactly two bytes from the InputStream.
     * @param in The InputStream to read from.
     * @return A byte array containing the two received bytes, or null if less than two bytes were read.
     * @throws IOException If an I/O error occurs during reading.
     */
    private byte[] receiveTwoBytes(InputStream in) throws IOException {
        byte[] buffer = new byte[2];
        int bytesRead = 0;
        long startTime = System.currentTimeMillis();
        long timeout = 5000; // 5 seconds timeout for receiving

        // Loop to ensure we read exactly two bytes or timeout
        while (bytesRead < 2 && (System.currentTimeMillis() - startTime) < timeout) {
            if (in.available() > 0) {
                // Read one byte at a time to ensure we don't block indefinitely if only one byte arrives
                int byteRead = in.read();
                if (byteRead != -1) { // -1 indicates end of stream
                    buffer[bytesRead++] = (byte) byteRead;
                }
            } else {
                // Small sleep to prevent busy-waiting if no data is available
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return null; // Return null if interrupted
                }
            }
        }

        if (bytesRead == 2) {
            return buffer;
        } else {
            return null; // Did not receive two bytes within the timeout
        }
    }

    /**
     * Helper method to update the received data TextViews on the UI thread.
     * @param addressByte The received address byte.
     * @param messageByte The received message byte.
     * @param toastMessage The message to display in a Toast.
     */
    private void updateReceivedUI(final int addressByte, final int messageByte, final String toastMessage) {
        runOnUiThread(new Runnable() { // Anonymous inner class
            @Override
            public void run() {
                receiveAddressTextView.setText("0x" + Integer.toHexString(addressByte).toUpperCase());
                receiveMessageTextView.setText("0x" + Integer.toHexString(messageByte).toUpperCase());
                Toast.makeText(getApplicationContext(), toastMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Helper method to update the received data TextViews and show a toast for error cases.
     * @param addressText The text to set for the address TextView.
     * @param messageText The text to set for the message TextView.
     * @param toastMessage The message to display in a Toast.
     */
    private void updateReceivedUI_Error(final String addressText, final String messageText, final String toastMessage) {
        runOnUiThread(new Runnable() { // Anonymous inner class
            @Override
            public void run() {
                receiveAddressTextView.setText(addressText);
                receiveMessageTextView.setText(messageText);
                Toast.makeText(getApplicationContext(), toastMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Helper method to display a short Toast message on the UI thread.
     * @param message The message to display.
     */
    private void displayShortUIToast(final String message) {
        runOnUiThread(new Runnable() { // Anonymous inner class
            @Override
            public void run() {
                Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}