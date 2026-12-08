package com.hmdp.core.port;

/**
 * 【出站端口】图片存储。
 *
 * 原代码把上传目录硬编码成 Windows 路径写在 SystemConstants 里。
 * 抽成端口后，可以换成 OSS / S3 / 本地磁盘任意实现。
 */
public interface ImageStoragePort {

    /** 保存图片，返回可访问的相对路径 */
    String store(String originalFilename, byte[] content);

    void delete(String relativePath);
}
