# Hướng dẫn test Server Netty & Client

## 1. Build project

Từ thư mục gốc project (TestNetty):

```bash
ant compile
```

Hoặc trong NetBeans: **Build → Build Project** (F11).

---

## 2. Chạy Server

**Cách 1 – Ant (mặc định port 8007):**
```bash
ant run-server
```

**Cách 2 – Ant với port/host tùy chỉnh:**
```bash
ant run-server -Dapplication.args="9000"
ant run-server -Dapplication.args="9000 1 8"
```
- Tham số 1: port (vd: 9000)
- Tham số 2 (tùy chọn): số boss threads
- Tham số 3 (tùy chọn): số worker threads

**Cách 3 – Java trực tiếp:**
```bash
java -cp "build/classes;libs/netty-all-4.2.6.Final.jar" com.girlkun.test.HighPerformanceNettyServer 8007
```
(Trên Linux/Mac dùng `:` thay cho `;` trong classpath.)

**Cách 4 – NetBeans:**  
Chuột phải `HighPerformanceNettyServer.java` → **Run File** (Ctrl+F6). Có thể chỉnh **Project Properties → Run → Arguments** nếu cần (vd: `8007`).

Khi chạy thành công sẽ thấy dòng kiểu:
```
========================================
High Performance Netty Server Started!
Port: 8007
...
========================================
```

---

## 3. Chạy Client (trong terminal/IDE khác)

**Cách 1 – Ant (mặc định localhost:8007):**
```bash
ant run-client
```

**Cách 2 – Ant với host/port:**
```bash
ant run-client -Dapplication.args="localhost 8007"
```

**Cách 3 – Java trực tiếp:**
```bash
java -cp "build/classes;libs/netty-all-4.2.6.Final.jar" com.girlkun.test.HighPerformanceClient localhost 8007
```

**Cách 4 – NetBeans:**  
Chuột phải `HighPerformanceClient.java` → **Run File**. Có thể set Arguments là `localhost 8007`.

Sau khi kết nối:
- Gõ: `command data` (vd: `1 Hello` hoặc `2 Test message`)
- Command là số (byte), data là chuỗi tùy ý
- Gõ `exit` để thoát

---

## 4. Luồng test nhanh

1. Mở **terminal 1** → chạy server:
   ```bash
   ant run-server
   ```
2. Mở **terminal 2** → chạy client:
   ```bash
   ant run-client
   ```
3. Ở client gõ: `1 Xin chao server`
4. Server echo lại; client sẽ in ra message nhận được (command + data).

---

## 5. Lưu ý

- **Port:** Server mặc định 8007. Client phải dùng đúng host/port của server.
- **Gói tin:** Một packet tối đa 500KB (giới hạn trong `MessageDecoder.MAX_PACKET_SIZE`).
- **Thoát server:** Trong terminal nhấn Ctrl+C (shutdown hook sẽ đóng graceful).
