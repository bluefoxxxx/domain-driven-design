package com.wiseconsult.domain.shared;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 聚合根标记注解
 * 
 * 用于标记哪些实体是聚合根。聚合根是唯一可以从外部直接引用的实体，
 * 负责维护聚合内部的一致性边界。
 * 
 * 聚合根的职责：
 * 1. 作为聚合的唯一入口点
 * 2. 维护聚合内部的不变条件
 * 3. 发布领域事件
 * 4. 控制对聚合内部实体的访问
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface AggregateRoot {
    
    /**
     * 聚合名称
     * 
     * @return 聚合的业务名称
     */
    String name() default "";
    
    /**
     * 聚合描述
     * 
     * @return 聚合的业务描述
     */
    String description() default "";
}