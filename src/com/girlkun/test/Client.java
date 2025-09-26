package com.girlkun.test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * @author ❤Girlkun75 nèk❤
 * @copyright ❤Trần Lại 752❤
 */
public class Client {

    public static void main(String[] args) throws Exception {
        try (Socket socket = new Socket("localhost", 8007);
                PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                Scanner scanner = new Scanner(System.in)) {

            System.out.println("Connected. Type lines to send:");
            while (true) {
                String line = scanner.nextLine();
                out.println(line); // gửi kèm newline -> server sẽ nhận
                // Nếu muốn đọc phản hồi từ server:
                String response = in.readLine();
                System.out.println("Server replied: " + response);
            }
        }
    }
}
/**
 * Vui lòng không sao chép mã nguồn này dưới mọi hình thức. Hãy tôn trọng tác
 * giả của mã nguồn này. Xin cảm ơn! - Girlkun75
 */
