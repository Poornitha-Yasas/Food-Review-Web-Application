package com.kpjunaid.util;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.Objects;
import java.util.UUID;

@Component
public class FileNamingUtil {
    public String nameFile(MultipartFile multipartFile) {
        String originalFileName =
                StringUtils.cleanPath(Objects.requireNonNull(multipartFile.getOriginalFilename()));
        int fileDotIndex = originalFileName.lastIndexOf('.');
        String fileExtension = fileDotIndex >= 0 ? originalFileName.substring(fileDotIndex) : ".jpg";
        return UUID.randomUUID().toString() + fileExtension;
    }
}
