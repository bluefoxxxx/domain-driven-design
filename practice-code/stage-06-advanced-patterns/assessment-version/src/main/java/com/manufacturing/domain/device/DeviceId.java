package com.manufacturing.domain.device;

import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 设备标识值对象
 * 
 * 设备ID是值对象，具有不可变性和自验证特性。
 * 支持两种ID格式：
 * 1. UUID格式：用于系统内部标识
 * 2. 设备编号格式：用于业务识别，格式为 DEV-YYYY-NNNNNN
 * 
 * 设计要点：
 * - 值对象特性：不可变、相等性基于值、自验证
 * - 业务友好：支持人类可读的设备编号
 * - 系统集成：支持UUID用于技术集成
 */
public final class DeviceId {
    
    // 设备编号格式：DEV-YYYY-NNNNNN（如：DEV-2024-000001）
    private static final Pattern DEVICE_NUMBER_PATTERN = 
        Pattern.compile("^DEV-\\d{4}-\\d{6}$");
    
    private final String value;
    
    private DeviceId(String value) {
        this.value = Objects.requireNonNull(value, "设备ID不能为空");
        validateFormat(value);
    }
    
    /**
     * 从UUID创建设备ID
     */
    public static DeviceId fromUuid(UUID uuid) {
        return new DeviceId(uuid.toString());
    }
    
    /**
     * 从设备编号创建设备ID
     */
    public static DeviceId fromDeviceNumber(String deviceNumber) {
        return new DeviceId(deviceNumber);
    }
    
    /**
     * 从字符串创建设备ID
     */
    public static DeviceId of(String value) {
        return new DeviceId(value);
    }
    
    /**
     * 生成新的设备ID
     */
    public static DeviceId generate() {
        return fromUuid(UUID.randomUUID());
    }
    
    /**
     * 生成业务设备编号
     * 
     * @param year 年份
     * @param sequence 序号
     * @return 设备ID
     */
    public static DeviceId generateDeviceNumber(int year, int sequence) {
        String deviceNumber = String.format("DEV-%04d-%06d", year, sequence);
        return fromDeviceNumber(deviceNumber);
    }
    
    private void validateFormat(String value) {
        // 验证UUID格式
        if (isUuidFormat(value)) {
            try {
                UUID.fromString(value);
                return;
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("无效的UUID格式: " + value);
            }
        }
        
        // 验证设备编号格式
        if (!DEVICE_NUMBER_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException(
                "无效的设备ID格式，期望格式：UUID或DEV-YYYY-NNNNNN，实际：" + value);
        }
    }
    
    private boolean isUuidFormat(String value) {
        return value.length() == 36 && value.charAt(8) == '-' 
            && value.charAt(13) == '-' && value.charAt(18) == '-' && value.charAt(23) == '-';
    }
    
    /**
     * 检查是否为设备编号格式
     */
    public boolean isDeviceNumber() {
        return DEVICE_NUMBER_PATTERN.matcher(value).matches();
    }
    
    /**
     * 检查是否为UUID格式
     */
    public boolean isUuid() {
        return isUuidFormat(value);
    }
    
    /**
     * 获取年份（仅设备编号格式）
     */
    public int getYear() {
        if (!isDeviceNumber()) {
            throw new UnsupportedOperationException("只有设备编号格式支持获取年份");
        }
        return Integer.parseInt(value.substring(4, 8));
    }
    
    /**
     * 获取序号（仅设备编号格式）
     */
    public int getSequence() {
        if (!isDeviceNumber()) {
            throw new UnsupportedOperationException("只有设备编号格式支持获取序号");
        }
        return Integer.parseInt(value.substring(9));
    }
    
    public String getValue() {
        return value;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DeviceId deviceId = (DeviceId) o;
        return Objects.equals(value, deviceId.value);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
    
    @Override
    public String toString() {
        return value;
    }
}