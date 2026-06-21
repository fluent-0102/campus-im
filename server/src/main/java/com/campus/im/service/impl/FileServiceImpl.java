package com.campus.im.service.impl;

import com.campus.im.entity.FileInfo;
import com.campus.im.mapper.FileInfoMapper;
import com.campus.im.service.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.util.UUID;

/**
 * 文件服务实现类
 * <p>
 * 实现文件上传、下载、分块上传、断点续传、MD5校验等业务逻辑。
 * </p>
 * <p>
 * 负责人：杜一鸣
 * </p>
 *
 * @author 杜一鸣
 * @since 1.0.0
 */
@Service
public class FileServiceImpl implements FileService {

    @Value("${file.storage-path}")
    private String storagePath;

    @Resource
    private FileInfoMapper fileInfoMapper;

    @Override
    public FileInfo uploadFile(MultipartFile file, Long fromUserId, Long toUserId) {
        try {
            String fileId = UUID.randomUUID().toString().replace("-", "");
            String originalName = file.getOriginalFilename();
            String storedName = fileId + "_" + originalName;
            Path filePath = Paths.get(storagePath, storedName);

            // 确保目录存在
            Files.createDirectories(filePath.getParent());
            file.transferTo(filePath.toFile());

            // 计算 MD5
            String md5 = calculateMD5(filePath.toFile());

            // 保存文件信息
            FileInfo fileInfo = new FileInfo();
            fileInfo.setFileId(fileId);
            fileInfo.setFileName(originalName);
            fileInfo.setFilePath(storedName);
            fileInfo.setFileSize(file.getSize());
            fileInfo.setFileMd5(md5);
            fileInfo.setFromUserId(fromUserId);
            fileInfo.setToUserId(toUserId);
            fileInfoMapper.insert(fileInfo);

            return fileInfo;
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage(), e);
        }
    }

    @Override
    public long uploadChunk(String fileId, long offset, MultipartFile chunk) {
        try {
            String chunkDir = storagePath + File.separator + "chunks" + File.separator + fileId;
            Files.createDirectories(Paths.get(chunkDir));

            String chunkName = offset + ".chunk";
            Path chunkPath = Paths.get(chunkDir, chunkName);
            chunk.transferTo(chunkPath.toFile());

            return offset + chunk.getSize();
        } catch (IOException e) {
            throw new RuntimeException("分块上传失败: " + e.getMessage(), e);
        }
    }

    @Override
    public FileInfo mergeFile(String fileId) {
        try {
            String chunkDir = storagePath + File.separator + "chunks" + File.separator + fileId;
            File dir = new File(chunkDir);
            if (!dir.exists() || !dir.isDirectory()) {
                throw new RuntimeException("分块文件不存在");
            }

            File[] chunks = dir.listFiles((d, name) -> name.endsWith(".chunk"));
            if (chunks == null || chunks.length == 0) {
                throw new RuntimeException("没有分块文件");
            }

            // 按 offset 排序
            java.util.Arrays.sort(chunks, (a, b) -> {
                long offsetA = Long.parseLong(a.getName().replace(".chunk", ""));
                long offsetB = Long.parseLong(b.getName().replace(".chunk", ""));
                return Long.compare(offsetA, offsetB);
            });

            // 合并文件
            String mergedName = fileId + "_merged";
            Path mergedPath = Paths.get(storagePath, mergedName);
            try (OutputStream os = Files.newOutputStream(mergedPath, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                for (File chunk : chunks) {
                    Files.copy(chunk.toPath(), os);
                }
            }

            // 计算 MD5
            String md5 = calculateMD5(mergedPath.toFile());

            // 更新文件信息
            FileInfo fileInfo = fileInfoMapper.findByFileId(fileId);
            if (fileInfo != null) {
                fileInfoMapper.updateFilePath(fileId, mergedName);
                fileInfoMapper.updateMd5(fileId, md5);
                fileInfo.setFilePath(mergedName);
                fileInfo.setFileMd5(md5);
            }

            // 清理分块文件
            for (File chunk : chunks) {
                chunk.delete();
            }
            dir.delete();

            return fileInfo;
        } catch (IOException e) {
            throw new RuntimeException("文件合并失败: " + e.getMessage(), e);
        }
    }

    @Override
    public FileInfo getFileInfo(String fileId) {
        return fileInfoMapper.findByFileId(fileId);
    }

    @Override
    public String getFilePath(String fileId) {
        FileInfo info = fileInfoMapper.findByFileId(fileId);
        if (info == null) {
            throw new RuntimeException("文件不存在");
        }
        return storagePath + File.separator + info.getFilePath();
    }

    @Override
    public FileInfo getResumeInfo(String fileId) {
        FileInfo info = fileInfoMapper.findByFileId(fileId);
        if (info == null) {
            throw new RuntimeException("文件不存在");
        }
        // 检查已上传的分块
        String chunkDir = storagePath + File.separator + "chunks" + File.separator + fileId;
        File dir = new File(chunkDir);
        long uploadedSize = 0;
        if (dir.exists() && dir.isDirectory()) {
            File[] chunks = dir.listFiles((d, name) -> name.endsWith(".chunk"));
            if (chunks != null) {
                for (File chunk : chunks) {
                    uploadedSize += chunk.length();
                }
            }
        }
        info.setFileSize(uploadedSize > 0 ? uploadedSize : info.getFileSize());
        return info;
    }

    /**
     * 计算文件 MD5
     *
     * @param file 文件
     * @return MD5 字符串
     */
    private String calculateMD5(File file) {
        try (InputStream is = new FileInputStream(file)) {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = is.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
            byte[] md5Bytes = digest.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : md5Bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return null;
        }
    }
}
