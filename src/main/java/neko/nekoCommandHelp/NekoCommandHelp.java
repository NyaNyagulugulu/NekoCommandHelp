package neko.nekoCommandHelp;

import com.google.inject.Inject;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;

import java.nio.file.Path;

/**
 * NekoCommandHelp 主插件类
 * 这是一个Velocity代理服务器插件，提供帮助命令功能
 * 根据玩家所在的服务器显示不同的帮助信息
 */
@Plugin(
    id = "nekocommandhelp", 
    name = "NekoCommandHelp", 
    version = "1.0-SNAPSHOT", 
    url = "https://cnmsb.xin/", 
    authors = {"不穿胖次の小奶猫"}
)
public class NekoCommandHelp {

    @Inject
    private Logger logger;
    
    @Inject
    private ProxyServer proxyServer;
    
    @Inject
    @DataDirectory
    private Path dataDirectory;
    
    private HelpCommand helpCommand;

    /**
     * 代理服务器初始化事件处理器
     * 当代理服务器初始化时调用，用于注册插件命令
     */
    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        // 创建HelpCommand实例
        helpCommand = new HelpCommand(this, logger);
        
        // 在初始化时加载配置（"释放"配置）
        helpCommand.loadConfig();
        
        // 注册Help命令
        proxyServer.getCommandManager().register(
            proxyServer.getCommandManager().metaBuilder("help").build(),
            helpCommand
        );
        
        // 注册NekoHelp管理命令 (nh)，包含reload子命令
        proxyServer.getCommandManager().register(
            proxyServer.getCommandManager().metaBuilder("nh").build(),
            new NhCommand(this, logger, helpCommand)
        );
        
        logger.info("NekoCommandHelp 插件加载成功！配置已加载。");
    }
    
    /**
     * 获取插件数据目录
     * @return 数据目录路径
     */
    public Path getDataDirectory() {
        return dataDirectory;
    }
}
