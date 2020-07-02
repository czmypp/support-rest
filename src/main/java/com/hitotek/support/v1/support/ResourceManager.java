package com.hitotek.support.v1.support;

import com.hitotek.support.v1.core.AbstractRestSupport;
import com.hitotek.support.v1.factory.DataFactory;
import core.Data;
import org.apache.logging.log4j.util.Strings;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Calendar;
import java.util.List;
import java.util.UUID;

/**
 * @author 4everlynn
 * @version V1.0
 * @date 2020-07-01
 */
public interface ResourceManager {

    String TYPE_IMAGE = "img";

    default ResponseEntity<Data> upload(MultipartFile multipartFile, AbstractRestSupport.Callback<File> callback) throws IOException {
        if (null != callback) {
            callback.before();
        }
        String filename = multipartFile.getOriginalFilename();
        String contentType = multipartFile.getContentType();

        String extraType = null;

        if (Strings.isEmpty(filename)) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(DataFactory
                            .createFail()
                            .plugin()
                            .message("上传的文件必须包含 filename")
                            .attach()
                    );
        }

        if (MediaType.IMAGE_JPEG_VALUE.equals(contentType)) {
            extraType = this.imgDirectory();
        } else if (MediaType.IMAGE_GIF_VALUE.equals(contentType)) {
            extraType = this.imgDirectory();
        } else if (MediaType.IMAGE_PNG_VALUE.equals(contentType)) {
            extraType = this.imgDirectory();
        } else {

            List<ResourceMapping> mapping = this.mapping();

            boolean resolved = false;

            if (null != mapping) {
                for (ResourceMapping resourceMapping : mapping) {
                    if (resourceMapping.matches(filename)) {
                        extraType = resourceMapping.getDirectory();
                        resolved = true;
                    }
                }
            }

            // 找不到匹配类
            if (!resolved) {
                return ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(DataFactory
                                .createFail()
                                .plugin()
                                .message("不支持的文件类型")
                                .attach()
                        );
            }

        }

        int index = filename.lastIndexOf(".");

        // 文件扩展名
        String extType = filename.substring(index);


        String store = store();

        Calendar instance = Calendar.getInstance();
        instance.set(Calendar.HOUR_OF_DAY, 0);
        instance.set(Calendar.MINUTE, 0);
        instance.set(Calendar.SECOND, 0);

        String targetDir = store
                .concat(File.separator)
                .concat((instance.getTime().getTime() / 1000) + "")
                .concat(File.separator).concat(extraType);

        String fileName = UUID.randomUUID()
                .toString()
                .replaceAll("-", "")
                .concat(extType);

        File targetDirFile = new File(targetDir);

        // 当前归档的文件夹不存在时，先创建
        if (!targetDirFile.exists()) {
            boolean res = targetDirFile.mkdirs();
            if (!res) {
                return ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(DataFactory.createError());
            }
        }


        String resultFileName = targetDir.concat(File.separator).concat(fileName);
        File file = new File(resultFileName);

        multipartFile.transferTo(file);

        if (null != callback) {
            callback.beforeReturn(file);
        }

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(DataFactory
                        .createSuccess()
                        .plugin()
                        .data(resultFileName.replaceAll(store, ""))
                        .attach()
                );
    }

    /**
     * 资源文件映射
     *
     * @return 资源文件映射
     */
    default List<ResourceMapping> mapping() {
        return null;
    }

    /**
     * 资源仓库
     *
     * @return 资源仓库绝对路径
     */
    String store();

    /**
     * 指定图片的文件夹名称
     *
     * @return 图片的文件夹名称
     */
    default String imgDirectory() {
        return TYPE_IMAGE;
    }
}
