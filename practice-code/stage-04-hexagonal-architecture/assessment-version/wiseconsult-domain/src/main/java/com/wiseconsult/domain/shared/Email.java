package com.wiseconsult.domain.shared;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.regex.Pattern;

/**
 * 邮箱地址值对象
 * 
 * 封装邮箱地址的业务逻辑和验证规则。
 * 作为共享内核的一部分，可以在多个限界上下文中复用。
 */
@Getter
@EqualsAndHashCode(callSuper = true)
public final class Email extends ValueObject {
    
    /**
     * 邮箱地址格式验证正则表达式
     */
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );
    
    /**
     * 最大长度限制
     */
    private static final int MAX_LENGTH = 254;
    
    /**
     * 邮箱地址值
     */
    private final String value;
    
    /**
     * 私有构造函数，通过静态工厂方法创建
     * 
     * @param value 邮箱地址值
     */
    private Email(String value) {
        this.value = value.toLowerCase().trim();
        validate();
    }
    
    /**
     * 静态工厂方法：创建邮箱地址对象
     * 
     * @param value 邮箱地址字符串
     * @return 邮箱地址对象
     * @throws IllegalArgumentException 如果邮箱地址格式不正确
     */
    public static Email of(String value) {
        return new Email(value);
    }
    
    /**
     * 静态工厂方法：尝试创建邮箱地址对象
     * 
     * @param value 邮箱地址字符串
     * @return 如果格式正确返回邮箱地址对象，否则返回null
     */
    public static Email tryParse(String value) {
        try {
            return new Email(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    
    /**
     * 验证邮箱地址格式
     * 
     * @throws IllegalArgumentException 如果邮箱地址格式不正确
     */
    @Override
    protected void validate() {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("邮箱地址不能为空");
        }
        
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("邮箱地址长度不能超过" + MAX_LENGTH + "个字符");
        }
        
        if (!EMAIL_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("邮箱地址格式不正确: " + value);
        }
    }
    
    /**
     * 获取邮箱的域名部分
     * 
     * @return 域名字符串
     */
    public String getDomain() {
        int atIndex = value.indexOf('@');
        if (atIndex > 0 && atIndex < value.length() - 1) {
            return value.substring(atIndex + 1);
        }
        return "";
    }
    
    /**
     * 获取邮箱的本地部分（@符号前面的部分）
     * 
     * @return 本地部分字符串
     */
    public String getLocalPart() {
        int atIndex = value.indexOf('@');
        if (atIndex > 0) {
            return value.substring(0, atIndex);
        }
        return "";
    }
    
    /**
     * 检查是否为指定域名的邮箱
     * 
     * @param domain 域名
     * @return 如果是指定域名的邮箱返回true
     */
    public boolean isFromDomain(String domain) {
        return getDomain().equalsIgnoreCase(domain);
    }
    
    /**
     * 生成掩码邮箱地址（用于日志和显示）
     * 例如：john.doe@example.com -> j***e@example.com
     * 
     * @return 掩码邮箱地址
     */
    public String toMaskedString() {
        String localPart = getLocalPart();
        String domain = getDomain();
        
        if (localPart.length() <= 2) {
            return localPart.charAt(0) + "***@" + domain;
        }
        
        return localPart.charAt(0) + 
               "*".repeat(localPart.length() - 2) + 
               localPart.charAt(localPart.length() - 1) + 
               "@" + domain;
    }
    
    /**
     * 获取字符串表示
     * 
     * @return 邮箱地址字符串
     */
    @Override
    public String toString() {
        return value;
    }
    
    /**
     * 获取值对象的字符串表示内容
     * 
     * @return 邮箱地址值
     */
    @Override
    protected String getStringRepresentation() {
        return value;
    }
}