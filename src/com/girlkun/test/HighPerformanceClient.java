package com.girlkun.test;

import com.girlkun.io.Message;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

/**
 * High Performance Socket Client để gửi/nhận Message packets
 * 
 * Tối ưu hóa:
 * - Sử dụng DataInputStream/DataOutputStream để đọc/ghi binary
 * - Buffer sizes tối ưu
 * - Connection management
 * - Thread riêng để đọc response từ server
 * 
 * @author ❤Girlkun75 nèk❤
 * @copyright ❤Trần Lại 752❤
 */
public class HighPerformanceClient {
    
    private Socket socket;
    private DataInputStream dis;
    private DataOutputStream dos;
    private boolean running = false;
    private Thread readThread;
    
    public HighPerformanceClient(String host, int port) throws IOException {
        socket = new Socket(host, port);
        
        // Tối ưu socket options - buffer cho gói tin tối đa 500KB
        socket.setTcpNoDelay(true); // Giảm latency
        socket.setKeepAlive(true); // Keep alive
        socket.setReceiveBufferSize(512 * 1024); // 512KB receive buffer (>= 500KB packet)
        socket.setSendBufferSize(512 * 1024); // 512KB send buffer
        
        dis = new DataInputStream(socket.getInputStream());
        dos = new DataOutputStream(socket.getOutputStream());
        
        running = true;
        
        // Thread riêng để đọc response từ server
        readThread = new Thread(() -> {
            try {
                while (running && !socket.isClosed()) {
                    // Đọc command (1 byte)
                    byte command = dis.readByte();
                    
                    // Đọc data length (4 bytes)
                    int dataLength = dis.readInt();
                    
                    // Đọc data
                    byte[] data = new byte[dataLength];
                    if (dataLength > 0) {
                        dis.readFully(data);
                    }
                    
                    // Tạo Message và xử lý
                    Message response = new Message(command, data);
                    handleMessage(response);
                    response.dispose();
                }
            } catch (IOException e) {
                if (running) {
                    System.err.println("Error reading from server: " + e.getMessage());
                }
            }
        });
        readThread.setDaemon(true);
        readThread.start();
    }
    
    /**
     * Gửi Message đến server
     */
    public void sendMessage(Message msg) throws IOException {
        if (socket.isClosed() || !running) {
            throw new IOException("Socket is closed");
        }
        
        synchronized (dos) {
            // Ghi command (1 byte)
            dos.writeByte(msg.getCommand());
            
            // Ghi data length (4 bytes)
            byte[] data = msg.getData();
            int dataLength = data != null ? data.length : 0;
            dos.writeInt(dataLength);
            
            // Ghi data nếu có
            if (dataLength > 0) {
                dos.write(data);
            }
            
            dos.flush();
        }
    }
    
    /**
     * Xử lý message nhận được từ server
     */
    private void handleMessage(Message msg) {
        try {
            byte command = msg.getCommand();
            System.out.println("Received message - Command: " + command);
            
            // Xử lý message tùy theo command
            // Ví dụ: đọc và hiển thị dữ liệu
            if (msg.reader() != null && msg.reader().available() > 0) {
                try {
                    StringBuilder sb = new StringBuilder("Data: ");
                    while (msg.reader().available() > 0) {
                        byte b = msg.readByte();
                        sb.append(String.format("%02X ", b));
                    }
                    System.out.println(sb.toString());
                } catch (Exception e) {
                    // Đã đọc hết
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Đóng kết nối
     */
    public void close() throws IOException {
        running = false;
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
        if (readThread != null) {
            try {
                readThread.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
    
    public boolean isConnected() {
        return socket != null && !socket.isClosed() && socket.isConnected();
    }
    
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 8007;
        
        try {
            System.out.println("Connecting to server " + host + ":" + port + "...");
            HighPerformanceClient client = new HighPerformanceClient(host, port);
            System.out.println("Connected! Type commands (format: command data) or 'exit' to quit");
            
            Scanner scanner = new Scanner(System.in);
            
            while (client.isConnected()) {
                System.out.print(">> ");
                String line = scanner.nextLine();
                
                if ("exit".equalsIgnoreCase(line)) {
                    break;
                }
                
                // Parse command và data
                String[] parts = line.split(" ", 2);
                byte command = (byte) (parts.length > 0 ? Integer.parseInt(parts[0]) : 0);
                
                Message msg = new Message(command);
                if (parts.length > 1) {
                    msg.writeUTF(parts[1]);
                }
                
                client.sendMessage(msg);
                msg.dispose();
            }
            
            client.close();
            System.out.println("Disconnected from server");
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
