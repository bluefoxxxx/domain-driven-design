package com.manufacturing.cqrs.command;

/**
 * 命令处理器接口
 * 
 * 每个命令类型对应一个处理器，遵循单一职责原则。
 * 处理器负责：
 * - 执行具体的业务逻辑
 * - 产生和发布领域事件
 * - 返回处理结果
 * 
 * TODO 任务：实现具体的命令处理器
 * 需要实现的处理器：
 * 1. RegisterDeviceCommandHandler - 设备注册
 * 2. UpdateDeviceStatusCommandHandler - 设备状态更新
 * 3. ScheduleMaintenanceCommandHandler - 安排维护
 * 4. CreateProductionOrderCommandHandler - 创建生产订单
 * 
 * 实现要点：
 * 1. 处理器必须是无状态的，确保线程安全
 * 2. 在处理过程中进行业务规则验证
 * 3. 处理成功后发布相应的领域事件
 * 4. 提供完整的异常处理和日志记录
 * 
 * @param <T> 处理的命令类型
 */
@FunctionalInterface
public interface CommandHandler<T extends Command> {
    
    /**
     * 处理命令
     * 
     * TODO：实现命令处理逻辑
     * 标准处理流程：
     * 1. 命令验证：检查命令的有效性和权限
     * 2. 业务执行：执行具体的业务逻辑
     * 3. 事件发布：发布领域事件通知其他组件
     * 4. 结果返回：返回执行结果
     * 
     * @param command 要处理的命令
     * @return 命令执行结果
     */
    CommandResult handle(T command);
    
    /**
     * 获取处理器支持的命令类型
     * 
     * TODO：子类必须实现此方法
     * 用于命令路由和处理器注册
     */
    default Class<T> getSupportedCommandType() {
        throw new UnsupportedOperationException(
            "处理器必须实现getSupportedCommandType方法");
    }
    
    /**
     * 检查处理器是否可以处理指定命令
     * 默认实现基于命令类型匹配
     */
    default boolean canHandle(Command command) {
        return getSupportedCommandType().isInstance(command);
    }
    
    /**
     * 获取处理器优先级
     * 当多个处理器可以处理同一命令时，优先级高的优先执行
     * 数值越小优先级越高
     */
    default int getPriority() {
        return Integer.MAX_VALUE;
    }
}