package com.hitotek.support.v1.core;

import com.hitotek.support.v1.support.ResourceManager;
import core.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;


/**
 * 抽象的 restful 接口
 *
 * @author 4everlynn
 * @version V1.0
 * @date 2020-06-16
 */
public abstract class GlobalRestSupport implements ResourceManager {
    /**
     * 文件上传
     *
     * @param multipartFile 文件
     * @return 响应结果
     */
    public ResponseEntity<Data> transfer(MultipartFile multipartFile, AbstractRestSupport.Callback<File> callback) throws IOException {
        return this.upload(multipartFile, callback);
    }

    public ResponseEntity<Data> transfer(MultipartFile multipartFile) throws IOException {
        return this.transfer(multipartFile, null);
    }
}
