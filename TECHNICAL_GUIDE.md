# 技术实现指南

## 技术栈与运行边界

- Java 21。
- Maven 构建，目标服务端 API 为 Purpur API `1.21.10-R0.1-SNAPSHOT`。
- 插件通过 Bukkit/Purpur 事件 API 工作，不依赖其他插件、数据库或网络服务。
- 规则按世界名称匹配；未配置的世界不进入插件规则处理。

## 模块与入口

- `MMMWorldCreeperControlPlugin`：插件生命周期、配置加载、重载命令、Tab 补全和全部事件监听入口。
- `WorldRule`：单个世界的不可变规则值对象。
- `config.yml`：默认配置和配置项语义说明。
- `plugin.yml`：插件元数据、命令和权限声明。

领域规则的唯一入口是主类的事件处理方法。配置重载后，`worldRules` 会被完整清空并从当前配置重新构建。

## 关键流程与不变量

### 启动与重载

1. `onEnable` 调用 `saveDefaultConfig`，确保首次启动生成默认配置。
2. `reloadRules` 读取 `debug_logging` 和 `worlds`，为每个配置世界创建一个 `WorldRule`。
3. 重载命令使用同一套 `reloadRules`，不需要重启服务端。
4. 配置文件中缺少 `prevent_enderman_block_change` 时，已配置世界的兼容默认值为 `true`。

### 苦力怕爆炸

- `ExplosionPrimeEvent` 控制取消爆炸和是否点火。
- `EntityExplodeEvent` 控制爆炸是否清空方块破坏列表。
- `EntityDamageByEntityEvent` 按玩家、珍贵 NPC、敌对怪物、普通生物的优先级控制伤害。
- 事件处理只接受配置世界的规则；其他世界直接返回。

### 末影人方块变更

- 监听可取消的 `EntityChangeBlockEvent`。
- 仅处理 `Enderman` 实体，覆盖其搬起和放下方块的变更事件。
- 规则开启时取消事件，因此不区分方块类型、生成来源或实体名称。
- 使用 `HIGHEST` 优先级并设置 `ignoreCancelled = true`：尊重其他插件已经取消的事件，同时在尚未取消时执行本插件规则。
- 处理逻辑保持同步执行，不在异步线程访问世界或修改事件。

## 数据、配置与迁移

配置位于 `plugins/MMMWorldCreeperControl/config.yml`，结构为：

```yml
debug_logging: false
worlds:
  <world-name>:
    protect_blocks: true
    cancel_explosion: false
    prevent_fire: true
    prevent_player_damage: true
    prevent_monster_damage: false
    prevent_passive_mob_damage: true
    prevent_valuable_npc_damage: true
    prevent_enderman_block_change: true
```

`worlds` 下的键是服务端世界名称，布尔字段直接映射到 `WorldRule`。本次新增字段没有独立存储或数据库迁移；旧配置通过读取默认值兼容。管理员可以显式设置为 `false` 恢复某个已配置世界的原版末影人搬方块行为。

## 外部集成

- 不依赖 PlaceholderAPI、经济插件、权限插件或数据库。
- 对外可见接口只有 `mmmcreepercontrol.reload` 权限和 `/mmmcreepercontrol reload` 命令。
- 事件监听使用服务端主线程的 Bukkit 事件系统；不向其他插件发送自定义事件。

## 开发与验证

在本地已准备项目声明的系统依赖后，使用：

```text
mvn clean package
```

构建产物位于 `target/mmm-creeper-control-<version>.jar`。项目当前没有自动化测试目录或测试依赖，因此最低手工验证包括：

1. 启动服务端并确认配置正常加载。
2. 在配置世界中验证末影人不能搬起或放下方块。
3. 将该世界的 `prevent_enderman_block_change` 改为 `false`，执行重载后验证恢复原版行为。
4. 在未配置世界中验证末影人行为不受插件影响。
5. 开启 `debug_logging`，确认拦截日志包含方块类型和世界名。

升级部署前备份配置和世界数据；若出现异常，停止服务端后恢复旧 JAR 和备份配置。

## 维护风险

- `pom.xml` 使用本机绝对路径的系统依赖，换开发机或服务端目录时需要同步调整依赖路径。
- 事件 API 和 `api-version` 以 Purpur 1.21.10 为目标；升级服务端大版本时应复查 `EntityChangeBlockEvent` 和实体类型 API。
- `worldRules` 使用世界名称而不是 UUID；重命名世界会使旧规则失效，必须同步修改配置。
- `debug_logging` 逐事件输出，排障完成后应关闭，避免高频实体事件造成日志噪声。
- 事件取消只能阻止通过该 Bukkit 事件派发的方块变更，不能保证拦截服务端或其他插件绕过事件的直接世界修改。
