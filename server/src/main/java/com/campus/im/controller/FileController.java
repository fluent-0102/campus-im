package com.campus.im.controller;

import com.campus.im.entity.FileInfo;
import com.campus.im.protocol.Result;
import com.campus.im.service.FileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件传输接口 Controller
 * <p>
 * 提供文件上传（完整/分块）、下载、断点续传、文件信息查询等 REST 接口。
 * 支持大文件分块上传和断点续传，保证文件传输的可靠性。
 * </p>
 * <p>
 * 负责人：杜一鸣
 * </p>
 *
 * @author 杜一鸣
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    private static final Logger log = LoggerFactory.getLogger(FileController.class);

    @Resource
    private FileService fileService;

    /**
     * 完整文件上传
     * <p>
     * 一次性上传整个文件，适用于小文件（&lt;10MB）。
     * </p>
     *
     * @param file       文件
     * @param fromUserId 发送者ID
     * @param toUserId   接收者ID
     * @return 文件信息
     */
    @PostMapping("/upload")
    public Result<FileInfo> upload(@RequestParam("file") MultipartFile file,
                                   @RequestParam("fromUserId") Long fromUserId,
                                   @RequestParam("toUserId") Long toUserId) {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }
        try {
            FileInfo fileInfo = fileService.uploadFile(file, fromUserId, toUserId);
            log.info("文件上传成功: fileId={}, fileName={}", fileInfo.getFileId(), fileInfo.getFileName());
            return Result.success("上传成功", fileInfo);
        } catch (RuntimeException e) {
            log.error("文件上传失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 分块上传
     * <p>
     * 将大文件分块上传，每块默认 1MB。所有分块上传完成后调用合并接口。
     * </p>
     *
     * @param fileId 文件ID（首次上传时由客户端生成）
     * @param offset 偏移量（当前分块在文件中的起始位置）
     * @param chunk  文件块
     * @return 新的偏移量
     */
    @PostMapping("/chunk")
    public Result<Map<String, Object>> uploadChunk(@RequestParam("fileId") String fileId,
                                                   @RequestParam("offset") long offset,
                                                   @RequestParam("chunk") MultipartFile chunk) {
        try {
            long newOffset = fileService.uploadChunk(fileId, offset, chunk);
            Map<String, Object> data = new HashMap<>();
            data.put("fileId", fileId);
            data.put("offset", newOffset);
            return Result.success(data);
        } catch (RuntimeException e) {
            log.error("分块上传失败: fileId={}", fileId, e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 合并分块文件
     * <p>
     * 所有分块上传完成后，调用此接口合并为完整文件。
     * </p>
     *
     * @param fileId 文件ID
     * @return 合并后的文件信息
     */
    @PostMapping("/merge")
    public Result<FileInfo> mergeFile(@RequestParam("fileId") String fileId) {
        try {
            FileInfo fileInfo = fileService.mergeFile(fileId);
            log.info("文件合并成功: fileId={}", fileId);
            return Result.success("合并成功", fileInfo);
        } catch (RuntimeException e) {
            log.error("文件合并失败: fileId={}", fileId, e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 文件下载
     * <p>
     * 根据文件ID下载完整文件。
     * </p>
     *
     * @param fileId 文件ID
     * @return 文件流
     */
    @GetMapping("/download")
    public ResponseEntity<FileSystemResource> download(@RequestParam("fileId") String fileId) {
        try {
            FileInfo fileInfo = fileService.getFileInfo(fileId);
            if (fileInfo == null) {
                return ResponseEntity.notFound().build();
            }

            String filePath = fileService.getFilePath(fileId);
            File file = new File(filePath);
            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }

            FileSystemResource resource = new FileSystemResource(file);
            String encodedFileName = URLEncoder.encode(fileInfo.getFileName(), StandardCharsets.UTF_8)
                    .replaceAll("\\+", "%20");

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(file.length())
                    .body(resource);
        } catch (RuntimeException e) {
            log.error("文件下载失败: fileId={}", fileId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 断点续传查询
     * <p>
     * 查询已上传的文件大小，用于断点续传恢复上传。
     * </p>
     *
     * @param fileId 文件ID
     * @return 断点信息
     */
    @GetMapping("/resume")
    public Result<FileInfo> getResumeInfo(@RequestParam("fileId") String fileId) {
        try {
            FileInfo info = fileService.getResumeInfo(fileId);
            return Result.success(info);
        } catch (RuntimeException e) {
            log.error("查询断点信息失败: fileId={}", fileId, e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取文件信息
     *
     * @param fileId 文件ID
     * @return 文件信息
     */
    @GetMapping("/info")
    public Result<FileInfo> getFileInfo(@RequestParam("fileId") String fileId) {
        FileInfo fileInfo = fileService.getFileInfo(fileId);
        if (fileInfo == null) {
            return Result.error("文件不存在");
        }
        return Result.success(fileInfo);
    }
}
