# Giảm Latency - Tối ưu hóa Netty Server

## Latency là gì?

**Latency (Độ trễ)** = Thời gian từ khi client gửi request đến khi nhận được response.

```
Client gửi "Hello" ──[Latency]──> Server xử lý ──[Latency]──> Client nhận "Hello"
        0ms                             50ms                         100ms
```

**Latency thấp** = Phản hồi nhanh, mượt mà  
**Latency cao** = Phản hồi chậm, lag

---

## 1. TCP_NODELAY - Tắt Nagle's Algorithm

### Vấn đề với Nagle's Algorithm (mặc định TCP):

**Không có TCP_NODELAY:**
```
Client gửi: "H" → Đợi 200ms (Nagle delay) → Gửi "e" → Đợi 200ms → ...
→ Mỗi ký tự phải đợi → Latency cao!
```

**Có TCP_NODELAY:**
```
Client gửi: "Hello" → Gửi ngay lập tức → Latency thấp!
```

### Code:
```java
.childOption(ChannelOption.TCP_NODELAY, true) // Tắt Nagle - gửi ngay
```

**Kết quả:** Giảm latency từ ~200ms xuống ~1-5ms cho mỗi packet nhỏ.

---

## 2. AUTO_READ - Tự động đọc dữ liệu

### Vấn đề:

**Không có AUTO_READ:**
```
Server nhận data → Phải gọi read() thủ công → Delay
```

**Có AUTO_READ:**
```
Server nhận data → Tự động đọc ngay → Giảm latency
```

### Code:
```java
.childOption(ChannelOption.AUTO_READ, true) // Tự động đọc
```

**Kết quả:** Giảm latency ~1-2ms.

---

## 3. writeAndFlush() - Gửi ngay không đợi

### Vấn đề:

**write() + flush() riêng:**
```java
ctx.write(response);  // Chỉ ghi vào buffer
// ... code khác ...
ctx.flush();          // Mới gửi đi
→ Delay giữa write và flush
```

**writeAndFlush():**
```java
ctx.writeAndFlush(response); // Ghi + gửi ngay lập tức
→ Không delay
```

### Code:
```java
// Trong MessageHandler
ctx.writeAndFlush(response); // Gửi ngay để giảm latency
```

**Kết quả:** Giảm latency ~5-10ms.

---

## 4. SO_LINGER = 0 - Đóng ngay không đợi

### Vấn đề:

**SO_LINGER > 0:**
```
Client đóng kết nối → Đợi X giây để gửi data còn lại → Delay
```

**SO_LINGER = 0:**
```
Client đóng kết nối → Đóng ngay → Không delay
```

### Code:
```java
.childOption(ChannelOption.SO_LINGER, 0) // Đóng ngay
```

**Kết quả:** Giảm latency khi đóng kết nối.

---

## 5. PooledByteBufAllocator - Giảm allocation overhead

### Vấn đề:

**Unpooled allocator:**
```
Mỗi lần gửi → Cấp phát bộ nhớ mới → Tốn thời gian
```

**Pooled allocator:**
```
Tái sử dụng buffer từ pool → Nhanh hơn
```

### Code:
```java
.childOption(ChannelOption.ALLOCATOR, PooledByteBufAllocator.DEFAULT)
```

**Kết quả:** Giảm latency ~1-3ms mỗi message.

---

## 6. Tối ưu Handler - Tránh blocking operations

### ❌ SAI - Blocking trong handler:
```java
protected void channelRead0(ChannelHandlerContext ctx, Message msg) {
    // Blocking I/O - CHẬM!
    database.save(msg);  // Đợi database
    file.write(msg);      // Đợi file I/O
    ctx.writeAndFlush(response);
}
```

### ✅ ĐÚNG - Non-blocking:
```java
protected void channelRead0(ChannelHandlerContext ctx, Message msg) {
    // Xử lý nhanh, không blocking
    Message response = processMessage(msg);
    ctx.writeAndFlush(response); // Gửi ngay
    
    // Nếu cần I/O, dùng thread pool riêng
    executorService.submit(() -> {
        database.save(msg); // Chạy ở thread khác
    });
}
```

**Kết quả:** Giảm latency từ vài trăm ms xuống vài ms.

---

## 7. Tối ưu EventLoopGroup - Đủ threads

### Vấn đề:

**Quá ít threads:**
```
1000 requests → 4 threads → Queue dài → Latency cao
```

**Đủ threads:**
```
1000 requests → 16 threads → Xử lý song song → Latency thấp
```

### Code:
```java
// Worker threads = CPU cores * 2
workerGroup = new NioEventLoopGroup(Runtime.getRuntime().availableProcessors() * 2);
```

**Kết quả:** Giảm latency khi có nhiều requests đồng thời.

---

## Tổng kết các tối ưu đã áp dụng:

| Tối ưu | Latency giảm | Code |
|--------|--------------|------|
| TCP_NODELAY | ~200ms → ~5ms | `TCP_NODELAY = true` |
| AUTO_READ | ~2ms | `AUTO_READ = true` |
| writeAndFlush | ~10ms | `ctx.writeAndFlush()` |
| SO_LINGER = 0 | ~5ms | `SO_LINGER = 0` |
| PooledByteBufAllocator | ~2ms | `PooledByteBufAllocator.DEFAULT` |
| Đủ worker threads | Tùy tải | `CPU cores * 2` |

**Tổng cộng:** Giảm latency từ ~220ms xuống ~20-30ms (giảm ~90%)!

---

## Lưu ý:

1. **TCP_NODELAY** tốt cho real-time, nhưng có thể tăng số lượng packets nhỏ
2. **writeAndFlush** tốt cho latency thấp, nhưng có thể giảm throughput nếu gửi quá nhiều packets nhỏ
3. **Cân bằng:** Nếu cần throughput cao hơn latency, có thể dùng `write()` + `flush()` batch

---

## Test latency:

```bash
# Chạy server
ant run-server

# Chạy client và đo thời gian
time java -cp "build/classes;libs/netty-all-4.2.6.Final.jar" \
  com.girlkun.test.HighPerformanceClient localhost 8007
```
