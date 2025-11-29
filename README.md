# NekoCommandHelp

一个为Velocity代理服务器提供帮助命令的插件，可以根据玩家所在服务器显示不同的帮助信息。

## 功能

- 根据玩家当前所在的服务器显示不同的帮助信息
- 支持通配符(*)配置，适用于所有服务器
- 支持特定服务器的个性化帮助信息
- 提供配置重载功能，无需重启服务器

## 命令

- `/help` - 显示当前服务器的特定帮助信息
- `/nh reload` - 重载配置文件 (需要 `nekocommandhelp.reload` 权限)

## 权限

- `nekocommandhelp.use` - 使用 /help 命令 (默认: true)
- `nekocommandhelp.reload` - 使用 /nh reload 命令 (默认: op)

## 配置

配置文件位于 `config.yml`，支持以下格式：

```yaml
# Help command configuration
# 支持将一组消息配置应用于多个服务器
help_messages:
  # 为所有服务器配置帮助消息
  - server:
      - "*"
    msg:
      - "&a-------- &6NekoCommandHelp &a--------"
      - "&e/help &7- &f显示此帮助信息"
      - "&e/command1 &7- &f功能描述1"
      - "&e/command2 &7- &f功能描述2"
      - "&a---------------------------"

  # 为特定服务器配置帮助消息（例如大厅服务器）
  - server:
      - "lobby"
      - "lobby1"
    msg:
      - "&a-------- &6大厅服务器帮助 &a--------"
      - "&e/help &7- &f显示此帮助信息"
      - "&e/hub &7- &f返回大厅"
      - "&e/ver &7- &f查看服务器信息"
      - "&a-------------------------------"

```

## 安装

1. 将 `NekoCommandHelp.jar` 文件放入Velocity服务器的 `plugins` 目录
2. 重启服务器或重新加载插件
3. 根据需要编辑 `config.yml` 文件以自定义帮助信息

## 构建

如果要从源码构建插件：

```bash
git clone <repository-url>
cd NekoCommandHelp
mvn clean package
```

构建后的文件将位于 `target/` 目录中。

## 依赖

- Velocity 3.0.0 或更高版本

## 作者

不穿胖次の小奶猫