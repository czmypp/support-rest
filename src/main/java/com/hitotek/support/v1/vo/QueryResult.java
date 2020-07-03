package com.hitotek.support.v1.vo;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import core.MultipartData;
import lombok.Data;
import org.apache.logging.log4j.util.Strings;
import weapon.EntityWeapons;
import weapon.KeyWeapons;

import java.lang.reflect.Field;
import java.util.*;

/**
 * @author 4everlynn
 * @version V1.0
 * @date 2020-07-03
 */

@Data
public class QueryResult<T> {

    private QueryWrapper<T> wrapper;

    private IPage<T> page;

    private Integer dialect = PSQL;

    private static final String DESC = "desc";

    private static final String ASC = "asc";

    public static final Integer PSQL = 0x11;

    public static final Integer MYSQL = 0x12;

    private QueryResult() {
    }

    private String getAlias(String key) {
        if (PSQL.equals(this.dialect())) {
            return "\"".concat(key).concat("\"");
        } else if (MYSQL.equals(this.dialect())) {
            return "`".concat(key).concat("`");
        }
        return key;
    }

    private Integer dialect() {
        return PSQL;
    }


    private static Object[] reflex(String value, Class<?> type) {
        if (Strings.isNotEmpty(value)) {
            List<Object> list = new ArrayList<>();

            String[] items = value.split(",");

            for (String item : items) {
                try {
                    if (Byte.class.isAssignableFrom(type)) {
                        list.add(Byte.valueOf(item));
                    } else if (Short.class.isAssignableFrom(type)) {
                        list.add(Short.valueOf(item));
                    } else if (Integer.class.isAssignableFrom(type)) {
                        list.add(Integer.valueOf(item));
                    } else if (Long.class.isAssignableFrom(type)) {
                        list.add(Long.valueOf(item));
                    } else if (Float.class.isAssignableFrom(type)) {
                        list.add(Float.valueOf(item));
                    } else if (Double.class.isAssignableFrom(type)) {
                        list.add(Double.valueOf(item));
                    } else if (Boolean.class.isAssignableFrom(type)) {
                        list.add(Boolean.valueOf(item));
                    } else {
                        list.add(item);
                    }
                } catch (Exception ignored) {
                }
            }

            return list.toArray();
        }
        return null;
    }

    public static <V> QueryResult<V> from(RestQueryWrapper restQueryWrapper, Class<? extends V> vClass) {
        return from(restQueryWrapper, vClass, PSQL);
    }

    public static <V> QueryResult<V> from(RestQueryWrapper restQueryWrapper, Class<? extends V> vClass, Integer dialect) {
        QueryResult<V> queryResult = new QueryResult<>();
        queryResult.setDialect(dialect);
        Map<String, Field> cachedField;

        // 分页的信息封装入page
        IPage<V> page = new Page<>();
        page.setCurrent(restQueryWrapper.getCurrent());
        page.setSize(restQueryWrapper.getSize());

        QueryWrapper<V> wrapper = new QueryWrapper<>();

        // 字段
        if (null != restQueryWrapper.getSelect()) {
            List<String> keys = new ArrayList<>();
            for (String key : restQueryWrapper.getSelect()) {
                keys.add(queryResult.getAlias(KeyWeapons.convertLine(key)));
            }
            wrapper.select(keys.toArray(new String[]{}));
        }

        // 取出query中的数据处理
        Map<String, MultipartData> query = restQueryWrapper.getQuery();

        Field[] fields = EntityWeapons.getAllDeclaredFields(vClass);
        cachedField = new HashMap<>(fields.length);

        for (Field field : fields) {
            cachedField.put(field.getName(), field);
        }

        // 需要判断查询条件是否为空
        if (!Objects.isNull(query)) {
            Set<String> keys = query.keySet();
            for (String tk : keys) {

                String key = queryResult.getAlias(KeyWeapons.convertLine(tk));

                Field field = cachedField.get(tk);

                if (null == field) {
                    continue;
                }

                Class<?> type = field.getType();

                MultipartData multipartData = query.get(tk);

                // 等于
                Object eq = multipartData.getPart("eq", type);
                wrapper.eq(Objects.nonNull(eq), key, type.cast(eq));

                // 小于
                Object lt = multipartData.getPart("lt", type);
                wrapper.lt(Objects.nonNull(lt), key, lt);

                // 小于等于
                Object lte = multipartData.getPart("lte", type);
                if (Objects.nonNull(lte)) {
                    wrapper.and(qw -> qw.lt(key, type.cast(lte)).or().eq(key, type.cast(lte)));
                }

                // 大于
                Object gt = multipartData.getPart("gt", type);
                wrapper.gt(Objects.nonNull(gt), key, gt);

                // 大于等于
                Object gte = multipartData.getPart("gte", type);
                if (Objects.nonNull(gte)) {
                    wrapper.and(qw -> qw.lt(key, gte).or().eq(key, gte));
                }

                // 不等于
                Object ne = multipartData.getPart("ne", type);
                wrapper.ne(Objects.nonNull(ne), key, ne);

                // in
                Object[] in = reflex(multipartData.getStringPart("in"), type);
                wrapper.in(!Objects.isNull(in), key, in);

                // like
                Object lk = multipartData.getPart("lk", type);
                if (Objects.nonNull(lk)) {
                    wrapper.like(key, "%".concat(lk.toString()));
                }

                // not in
                Object[] nin = reflex(multipartData.getStringPart("nin"), type);
                wrapper.notIn(!Objects.isNull(nin), key, nin);

                String sort = multipartData.getStringPart("sort");

                // sort
                if (Strings.isNotEmpty(sort)) {
                    if (ASC.equals(sort)) {
                        wrapper.orderByAsc(key);
                    }
                    if (DESC.equals(sort)) {
                        wrapper.orderByDesc(key);
                    }
                }
                // between
                Object[] between = reflex(multipartData.getStringPart("between"), type);
                // 判断是否有两个值组成范围，超过两个数据只取前两个值
                if (!Objects.isNull(between) && between.length >= 2) {
                    wrapper.between(key, between[0], between[1]);
                }
            }
        }

        queryResult.setPage(page);
        queryResult.setWrapper(wrapper);

        return queryResult;
    }
}
