package com.girlkun.io;

import java.io.IOException;

/**
 *
 * @author ❤Girlkun75❤
 * @copyright ❤Trần Lại❤
 */
public interface IIOMessage {

    int read() throws IOException;

    int read(byte[] b) throws IOException;

    int read(byte[] b, int off, int len) throws IOException;

    boolean readBoolean() throws IOException;

    byte readByte() throws IOException;

    short readShort() throws IOException;

    int readInt() throws IOException;

    long readLong() throws IOException;

    float readFloat() throws IOException;

    double readDouble() throws IOException;

    char readChar() throws IOException;

    String readUTF() throws IOException;

    void readFully(byte[] b) throws IOException;

    void readFully(byte[] b, int off, int len) throws IOException;

    int readUnsignedByte() throws IOException;

    int readUnsignedShort() throws IOException;

    byte[] readByteArray() throws IOException;

    void write(byte[] b) throws IOException;

    void write(int b) throws IOException;

    void write(byte[] b, int off, int len) throws IOException;

    void writeBoolean(boolean v) throws IOException;

    void writeByte(int v) throws IOException;

    void writeBytes(String s) throws IOException;

    void writeChar(int v) throws IOException;

    void writeChars(String s) throws IOException;

    void writeDouble(double v) throws IOException;

    void writeFloat(float v) throws IOException;

    void writeInt(int v) throws IOException;

    void writeLong(long v) throws IOException;

    void writeShort(int v) throws IOException;

    void writeUTF(String str) throws IOException;

    void writeByteArray(byte[] data) throws IOException;

    void reset() throws IOException;
}

/**
 * Vui lòng không sao chép mã nguồn này dưới mọi hình thức. Hãy tôn trọng tác
 * giả của mã nguồn này. Xin cảm ơn! - Girlkun75
 */
