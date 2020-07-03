package com.hitotek.support.v1.core;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hitotek.support.v1.factory.DataFactory;
import com.hitotek.support.v1.vo.QueryResult;
import com.hitotek.support.v1.vo.RestQueryWrapper;
import core.Data;
import core.MultipartData;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;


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

    protected static final Integer PSQL = 0x11;

    protected static final Integer MYSQL = 0x12;


    /**
     * 配置支持的类
     *
     * @return 支持的类
     */
    protected abstract Class<? extends T> clazz();

    protected Integer dialect() {
        return PSQL;
    }


    @SneakyThrows
    public ResponseEntity<Data> queryByPagination(RestQueryWrapper queryWrapper) {

        Class<?> clazz = this.clazz();

        if (null == clazz) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }

        QueryResult<T> queryResult = QueryResult.from(queryWrapper, this.clazz(), this.dialect());

        IPage<T> page = queryResult.getPage();

        QueryWrapper<T> wrapper = queryResult.getWrapper();

        IPage<T> target = service.page(page, wrapper);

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
    public interface Callback<T> {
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
