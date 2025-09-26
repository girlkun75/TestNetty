package com.girlkun.test2;

/**
 * @author ❤Girlkun75 nèk❤
 * @copyright ❤Trần Lại 752❤
 */
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class SimpleBinaryClient {

    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 9000);
                Scanner scanner = new Scanner(System.in)) {

            OutputStream out = socket.getOutputStream();
            InputStream in = socket.getInputStream();

            System.out.println("Kết nối server thành công. Nhập tin nhắn, gõ 'exit' để thoát.");

            while (true) {
                System.out.print(">> ");
                String line = scanner.nextLine();
                if ("exit".equalsIgnoreCase(line)) {
                    break;
                }

                // Gửi dữ liệu binary
                byte[] sendData = line.getBytes(StandardCharsets.UTF_8);
                out.write(sendData);
                out.flush();

                // Nhận dữ liệu binary (echo từ server)
                byte[] buffer = new byte[1024];
                int read = in.read(buffer);
                if (read != -1) {
                    byte[] received = new byte[read];
                    System.arraycopy(buffer, 0, received, 0, read);
                    System.out.println("Server trả về: " + new String(received, StandardCharsets.UTF_8));
                } else {
                    System.out.println("Mất kết nối server.");
                    break;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

/**
 * Vui lòng không sao chép mã nguồn này dưới mọi hình thức. Hãy tôn trọng tác
 * giả của mã nguồn này. Xin cảm ơn! - Girlkun75
 */
