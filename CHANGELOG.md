# 更新日志

## [1.6.0] - 2026-08-08

### 新增

- 新增按世界禁止末影人搬起或放下方块。
- 新增配置项 `prevent_enderman_block_change`。

### 兼容性影响

- 已配置世界缺少 `prevent_enderman_block_change` 时默认值为 `true`。
- 未配置在 `worlds:` 下的世界不受本次功能影响。
- 保持原有插件名称、命令、别名和重载权限不变。

### 升级注意事项

- 可直接替换插件 JAR，无需手动迁移已有配置。
- 如果某个已配置世界需要恢复末影人的原版行为，将该世界的 `prevent_enderman_block_change` 设置为 `false`，然后执行 `/mmmcreepercontrol reload`。

## [1.5.0]

### 新增

- 新增普通生物伤害控制。
- 支持分别控制玩家、敌对怪物、普通生物和珍贵 NPC 的苦力怕伤害。
- 新增配置项 `prevent_passive_mob_damage`。
