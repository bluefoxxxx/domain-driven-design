package com.wiseconsult.application.shared;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 用例标记注解
 * 
 * 用于标记应用服务层的用例接口，表示这是一个六边形架构中的入站端口。
 * 用例接口定义了应用程序对外提供的业务功能。
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface UseCase {
    
    /**
     * 用例名称
     * 
     * @return 用例的业务名称
     */
    String name() default "";
    
    /**
     * 用例描述
     * 
     * @return 用例的业务描述
     */
    String description() default "";
}