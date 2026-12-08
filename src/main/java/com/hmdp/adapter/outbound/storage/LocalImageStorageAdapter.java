package com.hmdp.adapter.outbound.storage;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.hmdp.core.port.ImageStoragePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 【出站适配器】ImageStoragePort 的本地磁盘实现。
 *
 * 对比原代码：上传目录硬编码在 SystemConstants 里（还是 Windows 路径），
 * 现在通过 @Value 配置，且可以整个换成 OSS/S3 实现。
 */
@Slf4j
@Component
public class LocalImageStorageAdapter implements ImageStoragePort {

    private final String baseDir;

    public LocalImageStorageAdapter(@Value("${hmdp.upload-dir:./uploads}") String baseDir) {
        this.baseDir = baseDir;
    }

    @Override
    public String store(String originalFilename, byte[] content) {
        String suffix = StrUtil.subAfter(originalFilename, ".", true);
        String name = UUID.randomUUID().toString();
        int hash = name.hashCode();
        int d1 = hash & 0xF;
        int d2 = (hash >> 4) & 0xF;
        File dir = new File(baseDir, StrUtil.format("blogs/{}/{}", d1, d2));
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("无法创建上传目录: " + dir);
        }
        File target = new File(dir, name + "." + suffix);
        try {
            FileUtil.writeBytes(content, target);
        } catch (Exception e) {
            throw new IllegalStateException("文件写入失败", e);
        }
        return StrUtil.format("/blogs/{}/{}/{}.{}", d1, d2, name, suffix);
    }

    @Override
    public void delete(String relativePath) {
        if (StrUtil.isBlank(relativePath) || !StrUtil.startWith(relativePath, "/blogs/")) {
            throw new IllegalArgumentException("错误的文件名称");
        }
        String normalized = FileUtil.normalize(baseDir + relativePath);
        if (!normalized.startsWith(FileUtil.normalize(baseDir))) {
            throw new IllegalArgumentException("错误的文件名称");
        }
        File file = new File(normalized);
        if (file.isDirectory() || !file.exists()) {
            throw new IllegalArgumentException("错误的文件名称");
        }
        FileUtil.del(file);
    }
}
