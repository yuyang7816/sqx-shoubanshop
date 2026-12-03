package com.sqx.common.file.storage;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.model.PutObjectRequest;
import com.aliyun.oss.model.PutObjectResult;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.file.domain.UploadParam;
import com.sqx.common.file.domain.UploadRes;
import com.sqx.common.file.enums.FileError;
import com.sqx.common.file.utils.FileUtil;
import com.sqx.common.redis.utils.ConfigUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 阿里云 OSS 上传：文件写入 Bucket，接口返回 CDN HTTPS 直链。
 */
@Slf4j
public class AliOssFileStorage implements IFileStorage {

    @Override
    public UploadRes upload(MultipartFile file) {
        String extension = FileUtil.getFileExtension(file.getOriginalFilename());
        String objectKey = buildObjectKey(extension);

        String endpoint = normalizeEndpoint(ConfigUtil.getConfigValue("file_endpoint"));
        String bucketName = requireConfig("file_bucket");
        String accessKeyId = requireConfig("file_ali_oss_accessKeyId");
        String secretAccessKey = requireConfig("file_ali_oss_secretAccessKey");

        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, secretAccessKey);
        try (InputStream inputStream = file.getInputStream()) {
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, objectKey, inputStream);
            PutObjectResult result = ossClient.putObject(putObjectRequest);
            log.info("OSS 文件上传成功, key={}, eTag={}", objectKey, result.getETag());
        } catch (OSSException oe) {
            log.error("OSS 上传失败: {}", oe.getErrorMessage());
            log.error("Request ID: {}", oe.getRequestId());
            log.error("Host ID: {}", oe.getHostId());
            throw new BizException(FileError.UPLOAD_FAILED);
        } catch (IOException e) {
            log.error("文件读取失败: {}", e.getMessage());
            throw new BizException(FileError.UPLOAD_FAILED);
        } finally {
            ossClient.shutdown();
        }

        return buildUploadRes(objectKey, extension, file.getSize());
    }

    @Override
    public UploadRes upload(UploadParam uploadParam) {
        String extension = FileUtil.getFileExtension(uploadParam.getFileName());
        String objectKey = buildObjectKey(extension);

        OSS ossClient = new OSSClientBuilder().build(
                normalizeEndpoint(uploadParam.getEndpoint()),
                uploadParam.getAccessKeyId(),
                uploadParam.getSecretAccessKey()
        );
        try {
            PutObjectRequest putObjectRequest = new PutObjectRequest(uploadParam.getBucket(), objectKey, uploadParam.getInputStream());
            PutObjectResult result = ossClient.putObject(putObjectRequest);
            log.info("OSS 文件上传成功, key={}, eTag={}", objectKey, result.getETag());
        } catch (OSSException oe) {
            log.error("OSS 上传失败: {}", oe.getErrorMessage());
            throw new BizException(FileError.UPLOAD_FAILED);
        } finally {
            ossClient.shutdown();
        }

        return buildUploadRes(objectKey, extension, null);
    }

    private UploadRes buildUploadRes(String objectKey, String extension, Long size) {
        String publicUrl = buildCdnUrl(objectKey);
        UploadRes res = new UploadRes();
        res.setPath(publicUrl);
        res.setRelativePath("/" + objectKey);
        res.setExtension(extension);
        res.setSize(size);
        return res;
    }

    private String buildObjectKey(String extension) {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"))
                + "/"
                + UUID.randomUUID()
                + "."
                + extension;
    }

    private String buildCdnUrl(String objectKey) {
        String domain = requireConfig("file_cdn_domain");
        domain = domain.trim().replaceAll("/+$", "");
        if (domain.startsWith("http://")) {
            domain = "https://" + domain.substring(7);
        } else if (!domain.startsWith("https://")) {
            domain = "https://" + domain;
        }
        return domain + "/" + objectKey;
    }

    private String normalizeEndpoint(String endpoint) {
        String value = requireConfigValue(endpoint, "file_endpoint");
        if (value.startsWith("https://")) {
            return value.substring(8);
        }
        if (value.startsWith("http://")) {
            return value.substring(7);
        }
        return value;
    }

    private String requireConfig(String key) {
        return requireConfigValue(ConfigUtil.getConfigValue(key), key);
    }

    private String requireConfigValue(String value, String key) {
        if (StringUtils.isBlank(value)) {
            throw new BizException(FileError.OSS_NOT_CONFIGURED);
        }
        return value.trim();
    }
}
