package com.hmdp.interfaces.web;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.hmdp.common.constant.SystemConstants;
import com.hmdp.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("upload")
public class UploadController {

    @PostMapping("blog")
    public Result uploadImage(@RequestParam("file") MultipartFile image) {
        try {
            String fileName = createNewFileName(image.getOriginalFilename());
            image.transferTo(new File(SystemConstants.IMAGE_UPLOAD_DIR, fileName));
            log.debug("文件上传成功，{}", fileName);
            return Result.ok(fileName);
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败", e);
        }
    }

    @DeleteMapping("/blog/delete")
    public Result deleteBlogImg(@RequestParam("name") String filename) {
        // 只允许删除博客上传目录内的图片，阻止路径穿越
        if (StrUtil.isBlank(filename) || !StrUtil.startWith(filename, "/blogs/")) {
            return Result.fail("错误的文件名称");
        }
        String normalized = FileUtil.normalize(SystemConstants.IMAGE_UPLOAD_DIR + filename);
        String dir = FileUtil.normalize(SystemConstants.IMAGE_UPLOAD_DIR);
        if (!normalized.startsWith(dir)) {
            return Result.fail("错误的文件名称");
        }
        File file = new File(normalized);
        if (file.isDirectory() || !file.exists()) {
            return Result.fail("错误的文件名称");
        }
        FileUtil.del(file);
        return Result.ok();
    }

    private String createNewFileName(String originalFilename) {
        String suffix = StrUtil.subAfter(originalFilename, ".", true);
        String name = UUID.randomUUID().toString();
        int hash = name.hashCode();
        int d1 = hash & 0xF;
        int d2 = (hash >> 4) & 0xF;
        File dir = new File(SystemConstants.IMAGE_UPLOAD_DIR, StrUtil.format("/blogs/{}/{}", d1, d2));
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return StrUtil.format("/blogs/{}/{}/{}.{}", d1, d2, name, suffix);
    }
}
