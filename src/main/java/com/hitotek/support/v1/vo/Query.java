package com.hitotek.support.v1.vo;

import lombok.Data;

import javax.validation.constraints.Size;
import java.util.List;
import java.util.Map;

/**
 * @author 4everlynn
 * @version V1.0
 * @date 2020-06-17
 */

@Data
public class Query {

    /**
     * 小于
     */
    private String lt;

    /**
     * 模糊查询
     */
    private String lk;

    /**
     * 小于等于
     */
    private String lte;

    /**
     * 大于
     */
    private String gt;

    /**
     * 大于等于
     */
    private String gte;

    /**
     * 等于
     */
    private String eq;

    /**
     * 不等于
     */
    private String ne;
    /**
     * sql in
     */
    private List<String> in;
    /**
     * sql not in
     */
    private List<String> nin;

    /**
     * select cols
     */
    private String select;

    /**
     * 排序
     */
    private Map<String, List<Map<String, String>>> orderBy;

    /**
     * sql between
     */
    @Size(min = 2, max = 2, message = "when using between, only two elements are supported")
    private List<String> between;
}
