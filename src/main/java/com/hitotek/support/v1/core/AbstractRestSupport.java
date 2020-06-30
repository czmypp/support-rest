package com.hitotek.support.v1.core;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hitotek.support.v1.factory.DataFactory;
import com.hitotek.support.v1.vo.RestQueryWrapper;
import core.Data;
import core.MultipartData;
import lombok.SneakyThrows;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import weapon.EntityWeapons;
import weapon.KeyWeapons;

import java.lang.reflect.Field;
import java.util.*;


/**
 * 抽象的 restful 接口
 *
 * @author 4everlynn
 * @version V1.0
 * @date 2020-06-16
 */
public abstract class AbstractRestSupport<T, S extends IService<T>> {

    @Autowired
    protected S service;

    private static final String DESC = "desc";

    private static final String ASC = "asc";

    private Map<String, Field> cachedField;

    protected static final Integer PSQL = 0x11;

    protected static final Integer MYSQL = 0x12;


    /**
     * 配置支持的类
     *
     * @return 支持的类
     */
    protected abstract Class<?> clazz();

    protected Integer dialect() {
        return PSQL;
    }

    private Object[] reflex(String value, Class<?> type) {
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

    private String getAlias(String key) {
        if (PSQL.equals(this.dialect())) {
            return "\"".concat(key).concat("\"");
        } else if (MYSQL.equals(this.dialect())) {
            return "`".concat(key).concat("`");
        }
        return key;
    }

    @SneakyThrows
    public ResponseEntity<Data> queryByPagination(RestQueryWrapper queryWrapper) {

        Class<?> clazz = this.clazz();

        if (null == clazz) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }

        // 分页的信息封装入page
        Page<T> page = new Page<>();
        page.setCurrent(queryWrapper.getCurrent());
        page.setSize(queryWrapper.getSize());

        QueryWrapper<T> wrapper = new QueryWrapper<>();

        // 字段
        if (null != queryWrapper.getSelect()) {
            List<String> keys = new ArrayList<>();
            for (String key : queryWrapper.getSelect()) {
                keys.add(getAlias(KeyWeapons.convertLine(key)));
            }
            wrapper.select(keys.toArray(new String[]{}));
        }

        // 取出query中的数据处理
        Map<String, MultipartData> query = queryWrapper.getQuery();

        if (null == this.cachedField) {
            Field[] fields = EntityWeapons.getAllDeclaredFields(clazz);
            this.cachedField = new HashMap<>(fields.length);

            for (Field field : fields) {
                this.cachedField.put(field.getName(), field);
            }

        }

        // 需要判断查询条件是否为空
        if (!Objects.isNull(query)) {
            Set<String> keys = query.keySet();
            for (String tk : keys) {

                String key = getAlias(KeyWeapons.convertLine(tk));

                Field field = this.cachedField.get(tk);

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
                Object[] in = this.reflex(multipartData.getStringPart("in"), type);
                wrapper.in(!Objects.isNull(in), key, in);

                // like
                Object lk = multipartData.getPart("lk", type);
                if (Objects.nonNull(lk)) {
                    wrapper.like(key, "%".concat(lk.toString()));
                }

                // not in
                Object[] nin = this.reflex(multipartData.getStringPart("nin"), type);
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
                Object[] between = this.reflex(multipartData.getStringPart("between"), type);
                // 判断是否有两个值组成范围，超过两个数据只取前两个值
                if (!Objects.isNull(between) && between.length >= 2) {
                    wrapper.between(key, between[0], between[1]);
                }
            }
        }

        Page<T> target = service.page(page, wrapper);

        if (null == target) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(DataFactory
                            .createFail()
                            .plugin()
                            .message("找不到数据")
                            .attach());
        }


        // 查到数据
        return ResponseEntity.status(HttpStatus.OK)
                .body(DataFactory
                        .createPagingModel(page));
    }


    /**
     * 根据 ID 查找
     *
     * @param id 主键
     * @return 响应结果
     */
    public ResponseEntity<Data> queryById(Long id, Callback<MultipartData> callback) {
        T target = service.getById(id);

        // 找不到数据
        if (null == target) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(DataFactory
                            .createFail()
                            .plugin()
                            .message("找不到数据")
                            .attach());
        }

        MultipartData data = new MultipartData().parties(target);

        if (null != callback) {
            callback.beforeReturn(data);
        }

        // 查到数据
        return ResponseEntity.status(HttpStatus.OK)
                .body(DataFactory
                        .createSuccess()
                        .plugin()
                        .data(data)
                        .attach());
    }

    public ResponseEntity<Data> queryById(Long id) {
        return queryById(id, null);
    }


    /**
     * 根据 ID 删除
     *
     * @param id 主键
     * @return 响应结果
     */

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<Data> deleteById(Long id) {
        boolean result = service.removeById(id);

        // 删除失败
        if (!result) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(DataFactory
                            .createFail()
                            .plugin()
                            .message("删除失败")
                            .attach());
        }

        // 删除成功
        return ResponseEntity.status(HttpStatus.OK)
                .body(DataFactory
                        .createSuccess()
                        .plugin()
                        .data(id)
                        .attach());
    }

    /**
     * 根据 ID 更新
     *
     * @param target 目标实体
     * @return 响应结果
     */
    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<Data> updateById(T target) {

        boolean result = service.updateById(target);

        // 删除失败
        if (!result) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(DataFactory
                            .createFail()
                            .plugin()
                            .message("更新失败")
                            .attach());
        }

        // 删除成功
        return ResponseEntity.status(HttpStatus.OK)
                .body(DataFactory
                        .createSuccess()
                        .plugin()
                        .data(target)
                        .attach());
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<Data> create(T target, BindingResult bindingResult) {
        return this.create(target, bindingResult, null);
    }

    /**
     * 回调类
     *
     * @param <T>
     */
    protected interface Callback<T> {
        /**
         * 保存数据之前
         */
        default void before() {
        }

        /**
         * 回调
         *
         * @param t 目标
         */
        void beforeReturn(T t);
    }


    /**
     * 创建实体
     *
     * @param target 目标实体
     * @return 响应结果
     */
    protected ResponseEntity<Data> create(T target, BindingResult bindingResult, Callback<T> callback) {

        if (bindingResult.hasFieldErrors()) {
            return Core.verify(bindingResult);
        }

        if (null != callback) {
            try {
                callback.before();
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(DataFactory
                                .createFail()
                                .plugin()
                                .message(e.getMessage())
                                .attach());
            }
        }

        boolean result = service.save(target);

        // 创建失败
        if (!result) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(DataFactory
                            .createFail()
                            .plugin()
                            .message("创建失败")
                            .attach());
        }

        // 返回前的回调，可处理一些不需要返回的字段
        if (null != callback) {
            callback.beforeReturn(target);
        }

        // 创建成功
        return ResponseEntity.status(HttpStatus.OK)
                .body(DataFactory
                        .createSuccess()
                        .plugin()
                        .data(target)
                        .attach());
    }
}
