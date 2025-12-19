package com.hitotek.support.v1.vo;

import core.MultipartData;
import lombok.Data;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * @author 4everlynn
 * @version V1.0
 * @date 2020-06-16
 */

@Data
public class RestQueryWrapper {
    /**
     * 条件拼装
     */
    @Valid
    private Map<String, MultipartData> query;

    private String[] select;

    @Valid
    private List<Map<String, String>> orderBy;

    /**
     * 当前页码
     */
    private Integer current = 1;

    /**
     * 一页数据量
     */
    private Integer size = 10;
}
