package com.sqx.app.base.file.service.impl;

import com.sqx.app.base.file.service.FileService;
import com.sqx.common.core.domain.Result;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.file.domain.UploadRes;
import com.sqx.common.file.factory.FileStorageFactory;
import com.sqx.common.file.storage.IFileStorage;
import com.sqx.common.redis.utils.ConfigUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Pattern;

/**
 * @author chengming
 * @since 2025/4/29
 */
@Service
public class FileServiceImpl implements FileService {

    private static final Pattern ALLOWED_HOST = Pattern.compile(
            "^(?:tu\\.mianyazuju\\.com|thirdwx\\.qlogo\\.cn|wx\\.qlogo\\.cn|.*\\.aliyuncs\\.com)$",
            Pattern.CASE_INSENSITIVE
    );

    @Override
    public Result<UploadRes> upload(MultipartFile file) {
        String fileStorageType = ConfigUtil.getConfigValue("file_storage_type");
        IFileStorage fileStorage = FileStorageFactory.getFileStorage(fileStorageType);
        UploadRes uploadRes = fileStorage.upload(file);

        return Result.success(uploadRes);
    }

    @Override
    public void proxyRemoteImage(String rawUrl, HttpServletResponse response) throws IOException {
        if (StringUtils.isBlank(rawUrl)) {
            throw new BizException("图片地址不能为空");
        }
        URL url = new URL(rawUrl.trim());
        if (!"https".equalsIgnoreCase(url.getProtocol())) {
            throw new BizException("仅支持 HTTPS 图片");
        }
        String host = url.getHost();
        if (!ALLOWED_HOST.matcher(host).matches()) {
            throw new BizException("不允许代理该域名图片");
        }
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(15000);
        conn.setRequestMethod("GET");
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (compatible; ShoubanProxy/1.0)");
        conn.setInstanceFollowRedirects(true);
        int status = conn.getResponseCode();
        if (status >= 400) {
            throw new BizException("图片下载失败");
        }
        String contentType = conn.getContentType();
        if (StringUtils.isBlank(contentType) || !contentType.toLowerCase().startsWith("image/")) {
            throw new BizException("目标不是有效图片");
        }
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, OPTIONS");
        response.setHeader("Cache-Control", "public, max-age=86400");
        response.setContentType(contentType);
        try (InputStream in = conn.getInputStream(); OutputStream out = response.getOutputStream()) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            out.flush();
        } finally {
            conn.disconnect();
        }
    }
}
