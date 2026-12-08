package com.hmdp.adapter.inbound.web;

import com.hmdp.adapter.inbound.web.dto.ApiResult;
import com.hmdp.core.port.ImageStoragePort;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("upload")
public class UploadController {

    private final ImageStoragePort imageStorage;

    public UploadController(ImageStoragePort imageStorage) {
        this.imageStorage = imageStorage;
    }

    @PostMapping("blog")
    public ApiResult uploadImage(@RequestParam("file") MultipartFile image) {
        try {
            return ApiResult.ok(imageStorage.store(
                    image.getOriginalFilename(), image.getBytes()));
        } catch (IOException e) {
            throw new IllegalStateException("文件上传失败", e);
        }
    }

    @DeleteMapping("/blog/delete")
    public ApiResult deleteBlogImg(@RequestParam("name") String filename) {
        imageStorage.delete(filename);
        return ApiResult.ok();
    }
}
