package com.campus.im.client.network;

import com.campus.im.protocol.JsonUtil;
import com.campus.im.protocol.Result;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * HTTP 客户端工具类
 * <p>
 * 基于 OkHttp 封装，提供 REST API 调用和文件上传下载功能。
 * 支持同步请求、文件上传（含分块上传）、文件下载（含断点续传）。
 * </p>
 * <p>
 * 负责人：李懿澔
 * </p>
 *
 * @author 李懿澔
 * @since 1.0.0
 */
public class HttpClientUtil {

    private static final Logger log = LoggerFactory.getLogger(HttpClientUtil.class);

    /** JSON 媒体类型 */
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    /** 文件媒体类型 */
    private static final MediaType FILE = MediaType.get("application/octet-stream");

    /** OkHttp 客户端实例 */
    private final OkHttpClient client;

    /** 服务器基础URL */
    private final String baseUrl;

    /**
     * 构造方法
     *
     * @param baseUrl 服务器基础URL（如 http://192.168.1.100:8081）
     */
    public HttpClientUtil(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(120, TimeUnit.SECONDS)
                .build();
    }

    // ==================== REST API 方法 ====================

    /**
     * POST 请求（JSON）
     *
     * @param path 请求路径
     * @param body 请求体（Map）
     * @return Result 对象
     */
    public Result post(String path, Map<String, Object> body) {
        String json = JsonUtil.toJson(body);
        RequestBody requestBody = RequestBody.create(json, JSON);
        Request request = new Request.Builder()
                .url(baseUrl + path)
                .post(requestBody)
                .build();
        return execute(request);
    }

    /**
     * GET 请求
     *
     * @param path 请求路径（含参数）
     * @return Result 对象
     */
    public Result get(String path) {
        Request request = new Request.Builder()
                .url(baseUrl + path)
                .get()
                .build();
        return execute(request);
    }

    /**
     * PUT 请求（JSON）
     *
     * @param path 请求路径
     * @param body 请求体
     * @return Result 对象
     */
    public Result put(String path, Map<String, Object> body) {
        String json = JsonUtil.toJson(body);
        RequestBody requestBody = RequestBody.create(json, JSON);
        Request request = new Request.Builder()
                .url(baseUrl + path)
                .put(requestBody)
                .build();
        return execute(request);
    }

    /**
     * 执行请求并解析响应
     *
     * @param request OkHttp Request
     * @return Result 对象
     */
    private Result execute(Request request) {
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                return Result.error("HTTP错误: " + response.code());
            }
            String body = response.body() != null ? response.body().string() : "{}";
            return JsonUtil.fromJson(body, Result.class);
        } catch (IOException e) {
            log.error("HTTP请求失败: {}", request.url(), e);
            return Result.error("网络请求失败: " + e.getMessage());
        }
    }

    // ==================== 文件上传方法 ====================

    /**
     * 完整文件上传
     *
     * @param file       文件
     * @param fromUserId 发送者ID
     * @param toUserId   接收者ID
     * @param listener   进度监听器
     * @return Result 对象
     */
    public Result uploadFile(File file, Long fromUserId, Long toUserId, ProgressListener listener) {
        if (listener != null) {
            listener.onStart(file.length());
        }

        try {
            ProgressRequestBody requestBody = new ProgressRequestBody(file, FILE, listener);
            MultipartBody multipartBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("file", file.getName(), requestBody)
                    .addFormDataPart("fromUserId", String.valueOf(fromUserId))
                    .addFormDataPart("toUserId", String.valueOf(toUserId))
                    .build();

            Request request = new Request.Builder()
                    .url(baseUrl + "/api/file/upload")
                    .post(multipartBody)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                String body = response.body() != null ? response.body().string() : "{}";
                Result result = JsonUtil.fromJson(body, Result.class);
                if (result.isSuccess() && listener != null) {
                    listener.onComplete();
                }
                return result;
            }
        } catch (IOException e) {
            log.error("文件上传失败", e);
            if (listener != null) {
                listener.onError(e.getMessage());
            }
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 分块上传文件
     *
     * @param fileId   文件ID
     * @param offset   偏移量
     * @param chunkData 分块数据
     * @return Result 对象
     */
    public Result uploadChunk(String fileId, long offset, byte[] chunkData) {
        try {
            RequestBody requestBody = RequestBody.create(chunkData, FILE);
            MultipartBody multipartBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("fileId", fileId)
                    .addFormDataPart("offset", String.valueOf(offset))
                    .addFormDataPart("chunk", "chunk", requestBody)
                    .build();

            Request request = new Request.Builder()
                    .url(baseUrl + "/api/file/chunk")
                    .post(multipartBody)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                String body = response.body() != null ? response.body().string() : "{}";
                return JsonUtil.fromJson(body, Result.class);
            }
        } catch (IOException e) {
            log.error("分块上传失败", e);
            return Result.error("分块上传失败: " + e.getMessage());
        }
    }

    /**
     * 合并分块文件
     *
     * @param fileId 文件ID
     * @return Result 对象
     */
    public Result mergeFile(String fileId) {
        HttpUrl url = HttpUrl.parse(baseUrl + "/api/file/merge");
        if (url == null) return Result.error("URL解析失败");

        HttpUrl fullUrl = url.newBuilder()
                .addQueryParameter("fileId", fileId)
                .build();

        Request request = new Request.Builder()
                .url(fullUrl)
                .post(RequestBody.create("", null))
                .build();
        return execute(request);
    }

    // ==================== 文件下载方法 ====================

    /**
     * 下载文件
     *
     * @param fileId   文件ID
     * @param savePath 保存路径
     * @param listener 进度监听器
     * @return 下载成功返回 true
     */
    public boolean downloadFile(String fileId, String savePath, ProgressListener listener) {
        try {
            HttpUrl url = HttpUrl.parse(baseUrl + "/api/file/download");
            if (url == null) return false;

            HttpUrl fullUrl = url.newBuilder()
                    .addQueryParameter("fileId", fileId)
                    .build();

            Request request = new Request.Builder()
                    .url(fullUrl)
                    .get()
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    if (listener != null) {
                        listener.onError("下载失败: HTTP " + response.code());
                    }
                    return false;
                }

                long totalSize = response.body() != null ? response.body().contentLength() : 0;
                if (listener != null) {
                    listener.onStart(totalSize);
                }

                try (InputStream is = response.body().byteStream();
                     java.io.FileOutputStream fos = new java.io.FileOutputStream(savePath)) {
                    byte[] buffer = new byte[8192];
                    int read;
                    long transferred = 0;
                    long startTime = System.currentTimeMillis();

                    while ((read = is.read(buffer)) != -1) {
                        fos.write(buffer, 0, read);
                        transferred += read;

                        if (listener != null) {
                            long elapsed = (System.currentTimeMillis() - startTime) / 1000;
                            long speed = elapsed > 0 ? transferred / elapsed : 0;
                            listener.onProgress(transferred, totalSize, speed);
                        }
                    }
                    fos.flush();

                    if (listener != null) {
                        listener.onComplete();
                    }
                    return true;
                }
            }
        } catch (IOException e) {
            log.error("文件下载失败", e);
            if (listener != null) {
                listener.onError(e.getMessage());
            }
            return false;
        }
    }

    /**
     * 查询断点信息
     *
     * @param fileId 文件ID
     * @return Result 对象
     */
    public Result getResumeInfo(String fileId) {
        return get("/api/file/resume?fileId=" + fileId);
    }

    /**
     * 获取文件信息
     *
     * @param fileId 文件ID
     * @return Result 对象
     */
    public Result getFileInfo(String fileId) {
        return get("/api/file/info?fileId=" + fileId);
    }

    // ==================== 进度请求体封装 ====================

    /**
     * 带进度的 RequestBody
     */
    private static class ProgressRequestBody extends RequestBody {
        private final File file;
        private final MediaType contentType;
        private final ProgressListener listener;

        ProgressRequestBody(File file, MediaType contentType, ProgressListener listener) {
            this.file = file;
            this.contentType = contentType;
            this.listener = listener;
        }

        @Override
        public MediaType contentType() {
            return contentType;
        }

        @Override
        public long contentLength() {
            return file.length();
        }

        @Override
        public void writeTo(okio.BufferedSink sink) throws IOException {
            long total = file.length();
            long transferred = 0;
            byte[] buffer = new byte[8192];
            long startTime = System.currentTimeMillis();

            try (java.io.FileInputStream fis = new java.io.FileInputStream(file)) {
                int read;
                while ((read = fis.read(buffer)) != -1) {
                    sink.write(buffer, 0, read);
                    transferred += read;

                    if (listener != null) {
                        long elapsed = (System.currentTimeMillis() - startTime) / 1000;
                        long speed = elapsed > 0 ? transferred / elapsed : 0;
                        listener.onProgress(transferred, total, speed);
                    }
                }
            }
        }
    }
}
