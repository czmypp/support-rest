package com.hitotek.support.v1.support;

import lombok.Data;
import lombok.experimental.Accessors;
import org.apache.logging.log4j.util.Strings;

/**
 * @author 4everlynn
 * @version V1.0
 * @date 2020-07-01
 */
public class ResourceMapping {
    /**
     * 匹配字符串
     */
    private String matcher;
    /**
     * 文件夹名称
     */
    private String directory;


    public ResourceMapping addMatcher(String matcher) {
        this.matcher = matcher;
        return this;
    }

    public ResourceMapping transferTo(String directory) {
        this.directory = directory;
        return this;
    }

    public String getDirectory() {
        return directory;
    }

    /**
     * 是否匹配，此次使用正则匹配
     *
     * @param target 目标字符串
     * @return 匹配 | 不匹配
     */
    public boolean matches(String target) {
        if (Strings.isEmpty(target) || Strings.isEmpty(matcher)) {
            return false;
        }
        return target.matches(matcher);
    }
}
