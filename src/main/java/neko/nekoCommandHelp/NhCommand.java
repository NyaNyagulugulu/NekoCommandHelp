package neko.nekoCommandHelp;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.slf4j.Logger;

import java.util.List;

/**
 * NhCommand 主管理命令处理器
 * 处理 /nh 命令及其子命令，如 /nh reload
 */
public class NhCommand implements SimpleCommand {
    
    private final NekoCommandHelp plugin;
    private final Logger logger;
    private final HelpCommand helpCommand;
    
    /**
     * 构造函数
     * @param plugin NekoCommandHelp主插件实例
     * @param logger 日志记录器
     * @param helpCommand HelpCommand实例，用于重载其配置
     */
    public NhCommand(NekoCommandHelp plugin, Logger logger, HelpCommand helpCommand) {
        this.plugin = plugin;
        this.logger = logger;
        this.helpCommand = helpCommand;
    }
    
    /**
     * 执行nh命令
     * 处理子命令如 reload
     */
    @Override
    public void execute(Invocation invocation) {
        CommandSource source = invocation.source();
        String[] args = invocation.arguments();
        
        // 如果没有参数，显示帮助信息
        if (args.length == 0) {
            source.sendMessage(parseColor("&6[NekoCommandHelp] 可用命令："));
            source.sendMessage(parseColor("&e/nh reload &7- &f重载配置文件"));
            return;
        }
        
        // 处理子命令
        String subCommand = args[0].toLowerCase();
        
        switch (subCommand) {
            case "reload":
                if (source.hasPermission("nekocommandhelp.reload")) {
                    // 重新加载HelpCommand的配置
                    helpCommand.loadConfig();
                    
                    // 向执行者发送成功消息
                    source.sendMessage(parseColor("&a[NekoCommandHelp] 配置文件已成功重载！"));
                    logger.info("配置文件已由 {} 重载", 
                        source instanceof com.velocitypowered.api.proxy.Player ? 
                        ((com.velocitypowered.api.proxy.Player) source).getUsername() : "控制台");
                } else {
                    source.sendMessage(parseColor("&c你没有权限执行此命令！"));
                }
                break;
                
            default:
                source.sendMessage(parseColor("&c未知的子命令: " + subCommand));
                source.sendMessage(parseColor("&6[NekoCommandHelp] 可用命令："));
                source.sendMessage(parseColor("&e/nh reload &7- &f重载配置文件"));
                break;
        }
    }
    
    /**
     * 解析颜色代码
     * 将&颜色代码转换为Adventure组件
     * @param message 包含颜色代码的消息
     * @return Adventure组件
     */
    private Component parseColor(String message) {
        // 使用MiniMessage解析&颜色代码
        return MiniMessage.miniMessage().deserialize(message
            .replace("&0", "<black>")
            .replace("&1", "<dark_blue>")
            .replace("&2", "<dark_green>")
            .replace("&3", "<dark_aqua>")
            .replace("&4", "<dark_red>")
            .replace("&5", "<dark_purple>")
            .replace("&6", "<gold>")
            .replace("&7", "<gray>")
            .replace("&8", "<dark_gray>")
            .replace("&9", "<blue>")
            .replace("&a", "<green>")
            .replace("&b", "<aqua>")
            .replace("&c", "<red>")
            .replace("&d", "<light_purple>")
            .replace("&e", "<yellow>")
            .replace("&f", "<white>")
            .replace("&l", "<bold>")
            .replace("&n", "<underlined>")
            .replace("&o", "<italic>")
            .replace("&k", "<obfuscated>")
            .replace("&r", "<reset>")
        );
    }
    
    /**
     * 检查命令执行权限
     * 只有具有相应权限的用户可以执行命令
     */
    @Override
    public boolean hasPermission(Invocation invocation) {
        String[] args = invocation.arguments();
        
        if (args.length == 0) {
            // 无参数时，检查基础权限
            return invocation.source().hasPermission("nekocommandhelp.use");
        }
        
        String subCommand = args[0].toLowerCase();
        
        switch (subCommand) {
            case "reload":
                return invocation.source().hasPermission("nekocommandhelp.reload");
            default:
                return invocation.source().hasPermission("nekocommandhelp.use");
        }
    }
    
    /**
     * 提供命令参数补全
     */
    @Override
    public List<String> suggest(Invocation invocation) {
        String[] args = invocation.arguments();
        
        if (args.length == 1) {
            return List.of("reload");
        }
        
        return List.of();
    }
}