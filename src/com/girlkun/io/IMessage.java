package com.girlkun.io;

import java.io.DataInputStream;
import java.io.DataOutputStream;

/**
 *
 * @author ❤Girlkun75❤
 * @copyright ❤Trần Lại❤
 */
public interface IMessage extends IIOMessage{

    DataOutputStream writer();
    
    DataInputStream reader();
    
    byte[] getData();
    
    void cleanup();
    
    void dispose();
    
    byte getCommand();
    
    
}






















/**
 * Vui lòng không sao chép mã nguồn này dưới mọi hình thức.
 * Hãy tôn trọng tác giả của mã nguồn này.
 * Xin cảm ơn! - Girlkun75
 */