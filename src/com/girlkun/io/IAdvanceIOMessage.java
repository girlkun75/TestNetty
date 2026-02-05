package com.girlkun.io;

import java.awt.image.BufferedImage;
import java.io.IOException;

/**
 *
 * @author ❤Girlkun75❤
 * @copyright ❤Trần Lại❤
 */
public interface IAdvanceIOMessage extends IMessage {

    BufferedImage readImage() throws IOException;

    void writeImage(BufferedImage image, String format) throws IOException;

}






















/**
 * Vui lòng không sao chép mã nguồn này dưới mọi hình thức.
 * Hãy tôn trọng tác giả của mã nguồn này.
 * Xin cảm ơn! - Girlkun75
 */
