package com.company.training.modules.file.controller;

import com.company.training.common.security.AuthUtil;
import com.company.training.common.web.Result;
import com.company.training.modules.auth.entity.User;
import com.company.training.modules.file.enums.FileType;
import com.company.training.modules.file.service.FileStorageService;
import com.company.training.modules.file.vo.UploadResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传接口：视频仅教师可传，图片/头像教师和学生均可传；删除会校验上传人与业务引用。
 */
@Slf4j
@Tag(name = "文件上传", description = "图片、视频、头像上传与删除")
@RestController
@RequestMapping("/api/upload")
public class FileUploadController {

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private AuthUtil authUtil;

    @Operation(summary = "上传视频（仅教师）")
    @PostMapping("/video")
    public Result<UploadResultVO> uploadVideo(@RequestParam("file") MultipartFile file,
                                              HttpServletRequest request) {
        authUtil.requireTeacher(request);
        Long userId = authUtil.currentUserId(request);
        return Result.success(fileStorageService.store(file, FileType.VIDEO, userId));
    }

    @Operation(summary = "上传图片（教师/学生）")
    @PostMapping("/image")
    public Result<UploadResultVO> uploadImage(@RequestParam("file") MultipartFile file,
                                              HttpServletRequest request) {
        User user = authUtil.currentUser(request);
        return Result.success(fileStorageService.store(file, FileType.IMAGE, user.getId()));
    }

    @Operation(summary = "上传头像（教师/学生）")
    @PostMapping("/avatar")
    public Result<UploadResultVO> uploadAvatar(@RequestParam("file") MultipartFile file,
                                               HttpServletRequest request) {
        User user = authUtil.currentUser(request);
        return Result.success(fileStorageService.store(file, FileType.AVATAR, user.getId()));
    }

    @Operation(summary = "删除文件")
    @DeleteMapping("/{type}/{filename}")
    public Result<Boolean> deleteFile(@PathVariable String type,
                                      @PathVariable String filename,
                                      HttpServletRequest request) {
        User user = authUtil.currentUser(request);
        return Result.success(fileStorageService.delete(type, filename, user.getId(), user.getRole()));
    }
}
