package com.ruoyi.common.utils.qrcode;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.uuid.IdUtils;

/**
 * 二维码工具类
 *
 * @author ruoyi
 */
public class QRCodeUtils
{
    /**
     * 默认二维码宽度
     */
    private static final int DEFAULT_WIDTH = 300;

    /**
     * 默认二维码高度
     */
    private static final int DEFAULT_HEIGHT = 300;

    /**
     * 默认二维码图片格式
     */
    private static final String DEFAULT_FORMAT = "png";

    /**
     * 默认编码
     */
    private static final String DEFAULT_CHARSET = "UTF-8";

    /**
     * 二维码默认保存路径
     */
    private static final String QR_CODE_DIR = "/qrcode";

    /**
     * 生成二维码图片并保存到本地
     *
     * @param content 二维码内容
     * @return 保存后的文件路径（相对路径，带 /profile 前缀）
     * @throws Exception 生成异常
     */
    public static String generateQRCode(String content) throws Exception
    {
        return generateQRCode(content, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    /**
     * 生成二维码图片并保存到本地
     *
     * @param content 二维码内容
     * @param width 二维码宽度
     * @param height 二维码高度
     * @return 保存后的文件路径（相对路径，带 /profile 前缀）
     * @throws Exception 生成异常
     */
    public static String generateQRCode(String content, int width, int height) throws Exception
    {
        if (StringUtils.isEmpty(content))
        {
            throw new IllegalArgumentException("二维码内容不能为空");
        }

        // 设置二维码参数
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, DEFAULT_CHARSET);
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.MARGIN, 2);

        // 生成二维码矩阵
        BitMatrix bitMatrix = new MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, width, height, hints);

        // 转换为BufferedImage
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < width; x++)
        {
            for (int y = 0; y < height; y++)
            {
                image.setRGB(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
            }
        }

        // 构建保存路径
        String profile = RuoYiConfig.getProfile();
        String datePath = DateUtils.datePath();
        String fileName = IdUtils.fastSimpleUUID() + "." + DEFAULT_FORMAT;
        String relativePath = QR_CODE_DIR + "/" + datePath + "/" + fileName;
        String absolutePath = profile + relativePath;

        // 确保目录存在
        File desc = new File(absolutePath);
        if (!desc.getParentFile().exists())
        {
            desc.getParentFile().mkdirs();
        }

        // 保存图片
        ImageIO.write(image, DEFAULT_FORMAT, desc);

        return "/profile" + relativePath;
    }

    /**
     * 生成二维码图片并保存到本地（自定义保存路径）
     *
     * @param content 二维码内容
     * @param savePath 保存目录（绝对路径）
     * @param fileName 文件名
     * @return 保存后的文件绝对路径
     * @throws Exception 生成异常
     */
    public static String generateQRCode(String content, String savePath, String fileName) throws Exception
    {
        if (StringUtils.isEmpty(content))
        {
            throw new IllegalArgumentException("二维码内容不能为空");
        }

        // 设置二维码参数
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, DEFAULT_CHARSET);
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.MARGIN, 2);

        // 生成二维码矩阵
        BitMatrix bitMatrix = new MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, DEFAULT_WIDTH, DEFAULT_HEIGHT, hints);

        // 转换为BufferedImage
        BufferedImage image = new BufferedImage(DEFAULT_WIDTH, DEFAULT_HEIGHT, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < DEFAULT_WIDTH; x++)
        {
            for (int y = 0; y < DEFAULT_HEIGHT; y++)
            {
                image.setRGB(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
            }
        }

        // 确保目录存在
        File dir = new File(savePath);
        if (!dir.exists())
        {
            dir.mkdirs();
        }

        String absolutePath = savePath + File.separator + fileName;
        File desc = new File(absolutePath);

        // 保存图片
        ImageIO.write(image, DEFAULT_FORMAT, desc);

        return absolutePath;
    }
}
