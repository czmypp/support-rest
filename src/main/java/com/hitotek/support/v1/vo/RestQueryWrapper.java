package com.hitotek.support.v1.vo;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import core.MultipartData;
import lombok.Data;
import org.apache.logging.log4j.util.Strings;
import weapon.EntityWeapons;
import weapon.KeyWeapons;

import javax.validation.Valid;
import java.lang.reflect.Field;
import java.util.*;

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

    /**
     * 当前页码
     */
    private Integer current = 1;

    /**
     * 一页数据量
     */
    private Integer size = 10;
}
