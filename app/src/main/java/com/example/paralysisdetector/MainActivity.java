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
import android.text.InputFilter;
import android.text.Spanned;
import android.text.InputType;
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
    private EditText sendCommand9EditText;
    private EditText sendCommand10EditText;
    private EditText sendCommand11EditText;
    private EditText sendCommand12EditText;
    private Button selectDeviceButton;
    private Button sendButton;

    // UI elements for displaying received data
    private TextView receiveAddressTextView;
    private TextView receiveMessageTextView;
    private TextView receiveAddressTextView2;
    private TextView receiveMessageTextView3;
    private TextView receiveAddressTextView4;
    private TextView receiveMessageTextView5;
    private TextView receiveAddressTextView6;
    private TextView receiveMessageTextView7;
    private TextView receiveAddressTextView8;
    private TextView receiveMessageTextView9;
    private TextView receiveAddressTextView10;
    private TextView receiveMessageTextView11;

    // Stores the text entered by the user in the command input fields
    private String sendCommandText1;
    private String sendCommandText2;
    private String sendCommandText3;
    private String sendCommandText4;
    private String sendCommandText5;
    private String sendCommandText6;
    private String sendCommandText7;
    private String sendCommandText8;
    private String sendCommandText9;
    private String sendCommandText10;
    private String sendCommandText11;
    private String sendCommandText12;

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
        loadSavedData();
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
        sendCommand9EditText = findViewById(R.id.edit_text_send_command9);
        sendCommand10EditText = findViewById(R.id.edit_text_send_command10);
        sendCommand11EditText = findViewById(R.id.edit_text_send_command11);
        sendCommand12EditText = findViewById(R.id.edit_text_send_command12);

        applyHexFilter(sendCommandEditText);
        applyHexFilter(sendCommand2EditText);
        applyHexFilter(sendCommand3EditText);
        applyHexFilter(sendCommand4EditText);
        applyHexFilter(sendCommand5EditText);
        applyHexFilter(sendCommand6EditText);
        applyHexFilter(sendCommand7EditText);
        applyHexFilter(sendCommand8EditText);
        applyHexFilter(sendCommand9EditText);
        applyHexFilter(sendCommand10EditText);
        applyHexFilter(sendCommand11EditText);
        applyHexFilter(sendCommand12EditText);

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
        receiveAddressTextView2 = findViewById(R.id.text_view_received_address_2);
        receiveMessageTextView3 = findViewById(R.id.text_view_received_message_3);
        receiveAddressTextView4 = findViewById(R.id.text_view_received_address_4);
        receiveMessageTextView5 = findViewById(R.id.text_view_received_message_5);
        receiveAddressTextView6 = findViewById(R.id.text_view_received_address_6);
        receiveMessageTextView7 = findViewById(R.id.text_view_received_message_7);
        receiveAddressTextView8 = findViewById(R.id.text_view_received_address_8);
        receiveMessageTextView9 = findViewById(R.id.text_view_received_message_9);
        receiveAddressTextView10 = findViewById(R.id.text_view_received_address_10);
        receiveMessageTextView11 = findViewById(R.id.text_view_received_message_11);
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
        sendCommand9EditText.addTextChangedListener(this);
        sendCommand10EditText.addTextChangedListener(this);
        sendCommand11EditText.addTextChangedListener(this);
        sendCommand12EditText.addTextChangedListener(this);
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
        sendCommandText9 = sendCommand9EditText.getText().toString().trim();
        sendCommandText10 = sendCommand10EditText.getText().toString().trim();
        sendCommandText11 = sendCommand11EditText.getText().toString().trim();
        sendCommandText12 = sendCommand12EditText.getText().toString().trim();
        boolean isSendButtonEnabled = (currentSelectedDevice != null)
                && !sendCommandText1.isEmpty() && !sendCommandText2.isEmpty()
                && !sendCommandText3.isEmpty() && !sendCommandText4.isEmpty()
                && !sendCommandText5.isEmpty() && !sendCommandText6.isEmpty()
                && !sendCommandText7.isEmpty() && !sendCommandText8.isEmpty()
                && !sendCommandText9.isEmpty() && !sendCommandText10.isEmpty()
                && !sendCommandText11.isEmpty() && !sendCommandText12.isEmpty();
        sendButton.setEnabled(isSendButtonEnabled);
    }

    private void applyHexFilter(EditText editText) {
        editText.setFilters(new InputFilter[]{new HexInputFilter(), new android.text.InputFilter.LengthFilter(2)});
        editText.setInputType(InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
    }

    private static class HexInputFilter implements InputFilter {
        @Override
        public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
            StringBuilder filtered = new StringBuilder();
            int existingLength = dest.length() - (dend - dstart);
            for (int i = start; i < end; i++) {
                char c = source.charAt(i);
                boolean isHex = (c >= '0' && c <= '9') || (c >= 'A' && c <= 'F') || (c >= 'a' && c <= 'f');
                if (isHex && (existingLength + filtered.length() < 2)) {
                    filtered.append(Character.toUpperCase(c));
                }
            }
            if (filtered.length() == (end - start)) return null;
            return filtered.toString();
        }
    }

    private void loadSavedData() {
        android.content.SharedPreferences prefs = getSharedPreferences("paralysis_prefs", MODE_PRIVATE);
        String d1 = prefs.getString("data1", null);
        String d2 = prefs.getString("data2", null);
        String d3 = prefs.getString("data3", null);
        String d4 = prefs.getString("data4", null);
        String d5 = prefs.getString("data5", null);
        String d6 = prefs.getString("data6", null);
        String d7 = prefs.getString("data7", null);
        String d8 = prefs.getString("data8", null);
        String d9 = prefs.getString("data9", null);
        String d10 = prefs.getString("data10", null);
        String d11 = prefs.getString("data11", null);
        String d12 = prefs.getString("data12", null);
        if (d1 != null) sendCommandEditText.setText(d1);
        if (d2 != null) sendCommand2EditText.setText(d2);
        if (d3 != null) sendCommand3EditText.setText(d3);
        if (d4 != null) sendCommand4EditText.setText(d4);
        if (d5 != null) sendCommand5EditText.setText(d5);
        if (d6 != null) sendCommand6EditText.setText(d6);
        if (d7 != null) sendCommand7EditText.setText(d7);
        if (d8 != null) sendCommand8EditText.setText(d8);
        if (d9 != null) sendCommand9EditText.setText(d9);
        if (d10 != null) sendCommand10EditText.setText(d10);
        if (d11 != null) sendCommand11EditText.setText(d11);
        if (d12 != null) sendCommand12EditText.setText(d12);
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
                    android.content.SharedPreferences prefs = getSharedPreferences("paralysis_prefs", MODE_PRIVATE);
                    android.content.SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("data1", sendCommandText1);
                    editor.putString("data2", sendCommandText2);
                    editor.putString("data3", sendCommandText3);
                    editor.putString("data4", sendCommandText4);
                    editor.putString("data5", sendCommandText5);
                    editor.putString("data6", sendCommandText6);
                    editor.putString("data7", sendCommandText7);
                    editor.putString("data8", sendCommandText8);
                    editor.putString("data9", sendCommandText9);
                    editor.putString("data10", sendCommandText10);
                    editor.putString("data11", sendCommandText11);
                    editor.putString("data12", sendCommandText12);
                    editor.apply();

                    ArrayList<Integer> dataList = new ArrayList<>();
                    dataList.add(Integer.parseInt(sendCommandText1, 16));
                    dataList.add(Integer.parseInt(sendCommandText2, 16));
                    dataList.add(Integer.parseInt(sendCommandText3, 16));
                    dataList.add(Integer.parseInt(sendCommandText4, 16));
                    dataList.add(Integer.parseInt(sendCommandText5, 16));
                    dataList.add(Integer.parseInt(sendCommandText6, 16));
                    dataList.add(Integer.parseInt(sendCommandText7, 16));
                    dataList.add(Integer.parseInt(sendCommandText8, 16));
                    dataList.add(Integer.parseInt(sendCommandText9, 16));
                    dataList.add(Integer.parseInt(sendCommandText10, 16));
                    dataList.add(Integer.parseInt(sendCommandText11, 16));
                    dataList.add(Integer.parseInt(sendCommandText12, 16));

                    for (int i = 0; i < 10; i += 2) {
                        int pairIndex = i / 2;
                        sendData(out, dataList.get(i), "Data " + (i + 1));
                        Thread.sleep(5);
                        sendData(out, dataList.get(i + 1), "Data " + (i + 2));
                        Thread.sleep(500);
                        byte[] receivedBytes = receiveTwoBytes(in);
                        if (receivedBytes != null && receivedBytes.length == 2) {
                            final int addr = receivedBytes[0] & 0xFF;
                            final int msg = receivedBytes[1] & 0xFF;
                            updateReceivedUIAtIndex(pairIndex, addr, msg);
                        } else if (receivedBytes != null && receivedBytes.length == 1) {
                            final int addr = receivedBytes[0] & 0xFF;
                            updateReceivedUIAtIndex(pairIndex, addr, 0xFF);
                        } else {
                            updateReceivedUI_ErrorAtIndex(pairIndex, "00", "FF");
                        }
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
        long timeout = 500; // 500 ms timeout per spec
        while (bytesRead < 2 && (System.currentTimeMillis() - startTime) < timeout) {
            if (in.available() > 0) {
                int byteRead = in.read();
                if (byteRead != -1) {
                    buffer[bytesRead++] = (byte) byteRead;
                }
            } else {
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return null;
                }
            }
        }
        if (bytesRead == 2) return buffer;
        if (bytesRead == 1) return new byte[]{buffer[0]};
        return null;
    }

    /**
     * Helper method to update the received data TextViews on the UI thread.
     * @param addressByte The received address byte.
     * @param messageByte The received message byte.
     * @param toastMessage The message to display in a Toast.
     */
    private void updateReceivedUI(final int addressByte, final int messageByte, final String toastMessage) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                receiveAddressTextView.setText("0x" + Integer.toHexString(addressByte).toUpperCase());
                receiveMessageTextView.setText("0x" + Integer.toHexString(messageByte).toUpperCase());
                Toast.makeText(getApplicationContext(), toastMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateReceivedUIAtIndex(final int index, final int addressByte, final int messageByte) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                TextView addrView = getAddressViewByIndex(index);
                TextView msgView = getMessageViewByIndex(index);
                if (addrView != null) addrView.setText("0x" + Integer.toHexString(addressByte).toUpperCase());
                if (msgView != null) msgView.setText("0x" + Integer.toHexString(messageByte).toUpperCase());
            }
        });
    }

    private void updateReceivedUI_ErrorAtIndex(final int index, final String addressText, final String messageText) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                TextView addrView = getAddressViewByIndex(index);
                TextView msgView = getMessageViewByIndex(index);
                if (addrView != null) addrView.setText(addressText);
                if (msgView != null) msgView.setText(messageText);
            }
        });
    }

    private TextView getAddressViewByIndex(int index) {
        switch (index) {
            case 0: return receiveAddressTextView;
            case 1: return receiveAddressTextView2;
            case 2: return receiveAddressTextView4;
            case 3: return receiveAddressTextView6;
            case 4: return receiveAddressTextView8;
            case 5: return receiveAddressTextView10;
        }
        return null;
    }

    private TextView getMessageViewByIndex(int index) {
        switch (index) {
            case 0: return receiveMessageTextView;
            case 1: return receiveMessageTextView3;
            case 2: return receiveMessageTextView5;
            case 3: return receiveMessageTextView7;
            case 4: return receiveMessageTextView9;
            case 5: return receiveMessageTextView11;
        }
        return null;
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
