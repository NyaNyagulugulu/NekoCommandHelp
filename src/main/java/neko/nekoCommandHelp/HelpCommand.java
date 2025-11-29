package neko.nekoCommandHelp;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.slf4j.Logger;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.Optional;

import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

/**
 * HelpCommand 帮助命令处理器
 * 处理 /help 命令的执行逻辑，根据玩家所在服务器显示不同的帮助信息
 */
public class HelpCommand implements SimpleCommand {
    
    private final NekoCommandHelp plugin;
    private final Logger logger;
    private Map<String, Object> config;
    
    /**
     * 构造函数
     * @param plugin NekoCommandHelp主插件实例
     * @param logger 日志记录器
     */
    public HelpCommand(NekoCommandHelp plugin, Logger logger) {
        this.plugin = plugin;
        this.logger = logger;
    }
    
    /**
     * 从配置文件加载帮助消息
     * 从插件的数据目录中读取config.yml文件
     */
    @SuppressWarnings("unchecked")
    public void loadConfig() {
        try {
            Yaml yaml = new Yaml(new SafeConstructor());
            
            // 获取插件数据目录中的配置文件
            Path configPath = plugin.getDataDirectory().resolve("config.yml").toAbsolutePath();
            File configFile = configPath.toFile();
            
            // 如果配置文件不存在，则从资源文件复制默认配置
            if (!configFile.exists()) {
                // 确保目录存在
                configFile.getParentFile().mkdirs();
                
                // 从JAR资源复制默认配置
                try (InputStream defaultConfigStream = getClass().getClassLoader().getResourceAsStream("config.yml")) {
                    if (defaultConfigStream != null) {
                        Files.copy(defaultConfigStream, configPath);
                        logger.info("默认配置文件已创建: {}", configPath);
                    } else {
                        logger.error("无法找到默认配置文件模板！");
                        config = Map.of();
                        return;
                    }
                } catch (IOException e) {
                    logger.error("复制默认配置文件时出错：", e);
                    config = Map.of();
                    return;
                }
            }
            
            // 从插件目录加载配置文件
            try (FileInputStream fileInputStream = new FileInputStream(configFile)) {
                config = yaml.load(fileInputStream);
                logger.info("帮助配置文件加载成功！");
            }
        } catch (Exception e) {
            logger.error("加载配置文件时出错：", e);
            config = Map.of();
        }
    }
    
    /**
     * 执行help命令
     * 根据玩家当前所在的服务器显示相应的帮助信息
     */
    @Override
    public void execute(Invocation invocation) {
        CommandSource source = invocation.source();
        
        if (!(source instanceof Player)) {
            source.sendMessage(Component.text("此命令只能由玩家执行！"));
            return;
        }
        
        Player player = (Player) source;
        
        // 获取玩家当前所在服务器名称
        String currentServer = "unknown";
        Optional<ServerConnection> serverOpt = player.getCurrentServer();
        if (serverOpt.isPresent()) {
            currentServer = serverOpt.get().getServerInfo().getName();
        }
        
        // 获取帮助消息
        List<String> helpMessages = getHelpMessagesForServer(currentServer);
        
        // 发送帮助消息
        for (String message : helpMessages) {
            Component component = parseColor(message);
            source.sendMessage(component);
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
     * 根据服务器名称获取相应的帮助消息
     * 新格式：支持一条消息在多个服务器上显示
     * 优先级：特定服务器配置 > 通配符(*)配置
     * @param serverName 服务器名称
     * @return 帮助消息列表
     */
    @SuppressWarnings("unchecked")
    private List<String> getHelpMessagesForServer(String serverName) {
        List<String> specificResult = new ArrayList<>();
        List<String> globalResult = new ArrayList<>();
        
        if (config != null && config.containsKey("help_messages")) {
            // 新的配置格式应该是一个列表，每项包含server和msg字段
            List<Map<String, Object>> helpMessagesList = (List<Map<String, Object>>) config.get("help_messages");
            
            if (helpMessagesList != null) {
                for (Map<String, Object> helpMessage : helpMessagesList) {
                    if (helpMessage.containsKey("server") && helpMessage.containsKey("msg")) {
                        List<String> servers = (List<String>) helpMessage.get("server");
                        List<String> messages = (List<String>) helpMessage.get("msg");
                        
                        // 如果当前服务器在配置的服务器列表中
                        if (servers.contains(serverName)) {
                            specificResult.addAll(messages);
                        }
                        // 保存通配符配置作为备选
                        else if (servers.contains("*")) {
                            globalResult.addAll(messages);
                        }
                    }
                }
            }
        }
        
        // 如果找到了特定服务器的配置，则只返回特定配置
        // 否则返回全局配置
        if (!specificResult.isEmpty()) {
            return specificResult;
        } else if (!globalResult.isEmpty()) {
            return globalResult;
        }
        
        // 如果没有找到任何配置，返回默认消息
        return List.of("&c没有找到帮助信息配置！");
    }
    
    /**
     * 检查命令执行权限
     * 所有玩家都可以使用help命令
     */
    @Override
    public boolean hasPermission(Invocation invocation) {
        return invocation.source().hasPermission("nekocommandhelp.use");
    }
    
    /**
     * 获取当前配置
     * 用于重载命令访问
     * @return 当前配置Map
     */
    public Map<String, Object> getConfig() {
        return config;
    }
}