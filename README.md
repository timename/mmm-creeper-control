# MMMWorldCreeperControl

一个按世界控制苦力怕爆炸和末影人方块行为的轻量插件。

作者：Xiaomenxin
当前版本：`1.6.0`

- [更新日志](CHANGELOG.md)
- [技术实现指南](TECHNICAL_GUIDE.md)

## 能力与边界

- 按世界控制苦力怕是否破坏方块、点火和伤害不同类别实体。
- 按世界禁止末影人搬起或放下方块。
- 未写入 `worlds:` 的世界不应用本插件规则，保留服务端原版行为。
- 本插件不提供方块保护、领地管理或对其他实体行为的通用控制。

## 运行要求

- Java 21。
- 目标验证环境：Purpur 1.21.10。
- 需要 Bukkit/Paper/Purpur 1.21 兼容服务端；不依赖其他插件。

默认行为：
- 苦力怕仍然会爆炸，但不会破坏方块
- 不会点燃火焰
- 不会伤害玩家
- 会正常伤害敌对怪物
- 不会伤害普通生物
- 不会伤害村民、流浪商人这类珍贵 NPC

这适合保护玩家房屋、主城和公共建筑。

## 安装与升级

1. 将构建得到的 `mmm-creeper-control-1.6.0.jar` 放入服务端的 `plugins/` 目录。
2. 启动服务端一次，确认生成 `plugins/MMMWorldCreeperControl/config.yml`。
3. 编辑 `config.yml` 后重启服务端，或使用下方重载命令。
4. 从旧版本升级时可直接替换 JAR；已有世界配置缺少新字段时，`prevent_enderman_block_change` 默认按 `true` 处理，无需手动迁移。
5. 升级前建议备份插件配置和服务端世界数据。

## 配置文件

插件启动后会自动生成配置文件：
- `plugins/MMMWorldCreeperControl/config.yml`

只有写在 `worlds:` 下的世界才会启用本插件规则。

支持的配置项：
- `protect_blocks`
  - `true`：苦力怕仍会爆炸，但不会破坏方块
  - `false`：苦力怕可以正常炸方块
- `cancel_explosion`
  - `true`：直接取消爆炸
  - `false`：不取消爆炸
- `prevent_fire`
  - `true`：不让爆炸点火
  - `false`：允许爆炸点火
- `prevent_player_damage`
  - `true`：不伤害玩家
  - `false`：正常伤害玩家
- `prevent_monster_damage`
  - `true`：不伤害敌对怪物
  - `false`：正常伤害敌对怪物
- `prevent_passive_mob_damage`
  - `true`：不伤害普通生物
  - 当前主要包括：牛、羊、猪、鸡、马、猫、狼、铁傀儡、雪傀儡等
  - `false`：正常伤害这些普通生物
- `prevent_valuable_npc_damage`
  - `true`：不伤害珍贵 NPC
  - 当前默认珍贵 NPC：`Villager`、`WanderingTrader`
  - `false`：正常伤害这些珍贵 NPC
- `prevent_enderman_block_change`
  - `true`：禁止末影人搬起或放下方块
  - `false`：允许末影人恢复原版搬动行为

只有配置在 `worlds:` 下的世界会应用这些规则。新配置项缺失时，已配置世界默认禁止末影人搬动方块。

伤害判断优先级：
1. 玩家
2. 珍贵 NPC
3. 敌对怪物
4. 普通生物

这样可以避免分类重叠导致规则互相冲突。

## 重载命令

- 命令：`/mmmcreepercontrol reload`
- 别名：`/mcc reload`
- 权限：`mmmcreepercontrol.reload`
- 默认仅 OP 可用

这个命令会重新读取 `config.yml`，不需要重启服务器。

## 配置示例

```yml
worlds:
  world:
    protect_blocks: true
    cancel_explosion: false
    prevent_fire: true
    prevent_player_damage: true
    prevent_monster_damage: false
    prevent_passive_mob_damage: true
    prevent_valuable_npc_damage: true
    prevent_enderman_block_change: true

  resource_world:
    protect_blocks: false
    cancel_explosion: false
    prevent_fire: false
    prevent_player_damage: false
    prevent_monster_damage: false
    prevent_passive_mob_damage: false
    prevent_valuable_npc_damage: false
    prevent_enderman_block_change: false
```

## 权限与接口

- `mmmcreepercontrol.reload`：允许执行重载命令，默认仅 OP 拥有。
- 命令：`/mmmcreepercontrol reload`。
- 别名：`/mcc reload`。
- 不提供 PlaceholderAPI、服务 API 或对外事件接口。

## 兼容性与排障

- 修改配置后执行 `/mmmcreepercontrol reload`，确认控制台显示已加载的世界数量。
- 末影人规则只对已配置世界生效；检查 `worlds.<世界名>.prevent_enderman_block_change` 是否为 `true`。
- `debug_logging: true` 可记录被拦截的末影人方块变更和苦力怕规则处理；排障完成后建议关闭。
- 本插件仅处理 Bukkit/Purpur 已派发的实体事件；其他插件或服务端特殊机制可能在事件之外改变方块。


版本号规则：
- `x.y.z`
- `x`：重大架构变更
- `y`：功能新增
- `z`：Bug 修复
