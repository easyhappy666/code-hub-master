package com.codehub.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应状态码枚举
 *
 * @author Code Hub Team
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    // 成功
    SUCCESS(200, "操作成功"),

    // 客户端错误 4xx
    BAD_REQUEST(400, "请求参数错误"),
    ERROR(400, "操作失败"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "没有权限访问该资源"),
    NOT_FOUND(404, "请求的资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),

    // 服务器错误 5xx
    INTERNAL_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用"),

    // 业务错误 1xxx
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_DISABLED(1002, "用户已被禁用"),
    USERNAME_EXIST(1003, "用户名已存在"),
    EMAIL_EXIST(1004, "邮箱已被注册"),
    PHONE_EXIST(1005, "手机号已被注册"),
    CREDENTIALS_EXPIRED(1006, "凭证已过期"),
    INVALID_CREDENTIALS(1007, "用户名或密码错误"),
    TOKEN_INVALID(1008, "Token无效"),
    TOKEN_EXPIRED(1009, "Token已过期"),

    // 资源相关 2xxx
    RESOURCE_NOT_FOUND(2001, "资源不存在"),
    RESOURCE_DISABLED(2002, "资源已下架"),
    RESOURCE_COLLECTED(2003, "已收藏过该资源"),
    RESOURCE_NOT_COLLECTED(2004, "未收藏该资源"),

    // 博客相关 3xxx
    ARTICLE_NOT_FOUND(3001, "文章不存在"),
    ARTICLE_NOT_PUBLISHED(3002, "文章未发布"),

    // 问答相关 4xxx
    QUESTION_NOT_FOUND(4001, "问题不存在"),
    ANSWER_NOT_FOUND(4002, "回答不存在"),
    BEST_ANSWER_EXIST(4003, "已存在最佳答案"),

    // 社交相关 5xxx
    CANNOT_FOLLOW_SELF(5001, "不能关注自己"),
    ALREADY_FOLLOWED(5002, "已关注该用户"),
    NOT_FOLLOWED(5003, "未关注该用户"),

    // 文件相关 6xxx
    FILE_UPLOAD_ERROR(6001, "文件上传失败"),
    FILE_TYPE_NOT_SUPPORT(6002, "文件类型不支持"),
    FILE_SIZE_EXCEED(6003, "文件大小超出限制"),

    // 验证码相关 7xxx
    CODE_EXPIRED(7001, "验证码已过期"),
    CODE_ERROR(7002, "验证码错误"),
    CODE_SEND_FREQUENT(7003, "发送验证码过于频繁");

    private final Integer code;
    private final String message;
}
