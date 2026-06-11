# MMMWorldCreeperControl

一个按世界控制苦力怕爆炸行为的轻量插件。

默认行为：
- 苦力怕仍然会爆炸，但不会破坏方块
- 不会点燃火焰
- 不会伤害玩家
- 会正常伤害敌对怪物
- 不会伤害普通生物
- 不会伤害村民、流浪商人这类珍贵 NPC

这适合保护玩家房屋、主城和公共建筑。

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

  resource_world:
    protect_blocks: false
    cancel_explosion: false
    prevent_fire: false
    prevent_player_damage: false
    prevent_monster_damage: false
    prevent_passive_mob_damage: false
    prevent_valuable_npc_damage: false
```

## 版本

当前版本：`1.5.0`

`1.5.0` 更新内容：
- 新增“普通生物”伤害控制
- 现在可以分别控制：玩家、敌对怪物、普通生物、珍贵 NPC
- 新增配置项 `prevent_passive_mob_damage`

版本号规则：
- `x.y.z`
- `x`：重大架构变更
- `y`：功能新增
- `z`：Bug 修复
