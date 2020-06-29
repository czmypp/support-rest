package com.hitotek.support.v1.constants;

/**
 * 保存接口回调的键值对常量
 *
 * @author 4everlynn
 * @version V1.0
 * @date Create at 2018/7/21
 */
public interface Messages {
    /**
     * 接口回调键 msg 保存传给前端的消息
     */
    String KEY_MSG = "message";
    /**
     * 保存当前接口请求状态
     */
    String KEY_CODE = "err";
    /**
     * 保存当前请求数据内容
     */
    String KEY_DATA = "data";

    String KEY_PAGE_SIZE = "size";

    String KEY_ALL_PAGE = "pages";

    String KEY_INDEX = "current";

    String KEY_PAGE_TOTAL = "total";

    String KEY_PAGE_ORDER = "order";
    /**
     * 当前时间戳
     */
    String KEY_TIME = "timestamp";
    /**
     * 服务名称
     */
    String KEY_WEBSOCKET_SERVICE_TYPE = "serviceType";
    /**
     * 下一页
     */
    String KEY_PAGE_NEXT = "nextPage";
    /**
     * 请求成功
     */
    String CODE_SUCCESS = "ok";
    /**
     * 请求失败
     */
    int CODE_FAILED = 400;
    /**
     * 服务端错误
     */
    int CODE_ERROR = 500;

    int CODE_ERROR_BAD_FORM = 477;
    /**
     * 角色未认证错误
     */
    int CODE_ERROR_AUTHORIZATION = 520;
    /**
     * 权限未认证错误
     */
    int CODE_ERROR_AUTHENTICATED = 521;
    /**
     * 会话超时错误
     */
    int CODE_ERROR_SESSION_TIMEOUT = 601;
    /**
     * 空消息
     */
    int CODE_EMPTY = 402;
    /**
     * 请求成功消息回调
     */
    String MSG_SUCCESS = "请求成功";
    /**
     * 请求后数据空的回调
     */
    String MSG_EMPTY_DATA = "找不到记录...";

    String MSG_SERVICE_NOT_REGISTER = "当前服务未注册";

    String MSG_SERVICE_NO_RESPONSE = "请求服务未得到响应";

    /**
     * 请求失败消息回调
     */
    String MSG_FAILED = "请求失败，请检查参数是否正确";

    /**
     * 服务端错误消息回调
     */
    String MSG_ERROR = "server is too busy to handle request";
    /**
     * 角色未认证错误回调
     */
    String MSG_ERROR_AUTHORIZATION = "抱歉，您的角色权限不够";
    /**
     * 权限未认证错误回调
     */
    String MSG_ERROR_AUTHENTICATED = "抱歉，您的权限不够";
    /**
     * 会话超时
     */
    String MSG_ERROR_SESSION_TIMEOUT = "会话超时，请重新登录";

    /**
     * 表单验证失败
     */
    String MSG_FAIL_BAD_FROM = "表单验证失败, 请核对后提交";
}
