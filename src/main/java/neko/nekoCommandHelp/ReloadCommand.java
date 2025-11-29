package neko.nekoCommandHelp;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import net.kyori.adventure.text.Component;
import org.slf4j.Logger;

/**
 * ReloadCommand 重载命令处理器
 * 处理 /nh reload 命令，用于重载插件配置文件
 */
public class ReloadCommand implements SimpleCommand {
    
    private final NekoCommandHelp plugin;
    private final Logger logger;
    private final HelpCommand helpCommand;
    
    /**
     * 构造函数
     * @param plugin NekoCommandHelp主插件实例
     * @param logger 日志记录器
     * @param helpCommand HelpCommand实例，用于重载其配置
     */
    public ReloadCommand(NekoCommandHelp plugin, Logger logger, HelpCommand helpCommand) {
        this.plugin = plugin;
        this.logger = logger;
        this.helpCommand = helpCommand;
    }
    
    /**
     * 执行重载命令
     * 重新加载配置文件而不重启服务器
     */
    @Override
    public void execute(Invocation invocation) {
        CommandSource source = invocation.source();
        
        // 重新加载HelpCommand的配置
        helpCommand.loadConfig();
        
        // 向执行者发送成功消息
        source.sendMessage(Component.text("[NekoCommandHelp] 配置文件已成功重载！"));
        logger.info("配置文件已由 {} 重载", 
            source instanceof com.velocitypowered.api.proxy.Player ? 
            ((com.velocitypowered.api.proxy.Player) source).getUsername() : "控制台");
    }
    
    /**
     * 检查命令执行权限
     * 只有具有管理员权限的用户可以执行重载命令
     */
    @Override
    public boolean hasPermission(Invocation invocation) {
        return invocation.source().hasPermission("nekocommandhelp.reload");
    }
}