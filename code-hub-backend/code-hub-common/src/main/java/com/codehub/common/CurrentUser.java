package com.codehub.common;

import java.lang.annotation.*;

/**
 * 获取当前登录用户注解
 *
 * @author Code Hub Team
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CurrentUser {
}
