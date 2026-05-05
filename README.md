# PermanentEffect

**一个 Paper 服务器插件**，为所有在线玩家自动持续应用可配置的药水效果（支持同时多个效果），每秒刷新，效果永不中断。

## 功能特性

- 为所有在线玩家自动应用永久药水效果（默认夜视）
- 支持同时配置多个效果（例如夜视+速度+水下呼吸）
- 效果持续时间 **10 秒**，每秒刷新一次，确保永久生效
- 配置文件支持热重载（`/permanenteffect reload`）
- 兼容旧版单效果配置自动转换
- 基于 Paper 26.1.2 API，Java 25

## 命令与权限

| 命令 | 描述 | 权限 | 默认 |
|------|------|------|------|
| `/permanenteffect reload` | 重载插件配置（无需重启） | `permanenteffect.reload` | OP |

## 安装

1. 下载最新版本的 `PermanentEffect.jar`（从 [Releases](#) 或自行构建）
2. 将 JAR 文件放入 Paper 服务器的 `plugins/` 文件夹
3. 重启服务器（或执行 `reload` 命令）
4. 插件将自动生成配置文件 `plugins/PermanentEffect/config.yml`

## 配置

### 配置文件路径
`plugins/PermanentEffect/config.yml`

### 配置示例（多效果）
```yaml
# 要持续的效果列表，每个效果使用格式: effect.minecraft.<效果名>
effects:
  - effect.minecraft.night_vision   # 夜视
  - effect.minecraft.speed          # 速度 I
  - effect.minecraft.water_breathing # 水下呼吸
  - effect.minecraft.fire_resistance # 抗火
```

### 常用效果名称（命名空间 ID）
| 中文名 | 配置值 |
|--------|--------|
| 夜视 | `effect.minecraft.night_vision` |
| 速度 I | `effect.minecraft.speed` |
| 力量 I | `effect.minecraft.strength` |
| 跳跃提升 I | `effect.minecraft.jump_boost` |
| 水下呼吸 | `effect.minecraft.water_breathing` |
| 抗火 | `effect.minecraft.fire_resistance` |
| 隐形 | `effect.minecraft.invisibility` |
| 生命恢复 I | `effect.minecraft.regeneration` |
| 急迫 I | `effect.minecraft.haste` |

> **完整列表**：参见 [Minecraft Wiki: 状态效果](https://minecraft.wiki/w/Effect)（使用 `minecraft:` 前缀后的名称）

### 兼容旧配置
如果你之前使用单效果格式：
```yaml
effect: "effect.minecraft.night_vision"
```
插件会自动识别并转换为多效果列表，同时输出提示日志。

## 使用

1. 修改配置文件后，执行 `/permanenteffect reload`
2. 所有在线玩家将**立即**获得新配置中的效果
3. 新加入的玩家也会自动获得效果

## 构建（开发者）

本项目使用 Gradle 构建。要求 JDK 25+。

```bash
git clone <repo-url>
cd PermanentEffect
./gradlew build   # Linux/macOS
gradlew.bat build # Windows
```

构建产物位于 `build/libs/` 目录。

## 常见问题

### Q: 效果每 1 秒会闪烁（图标消失又出现）？
A: 这是因为插件先清除旧效果再添加新效果，以保证效果等级和持续时间准确更新。如果不希望闪烁，可编辑 `EffectApplier.java` 删除 `player.removePotionEffect(type);` 这行，但效果持续时间可能无法严格保持 10 秒。

### Q: 如何添加更高等级的效果（如速度 II）？
A: 目前版本固定为等级 I。你可以自行修改 `EffectApplier.java` 中的 `amplifier` 变量（等级 = amplifier + 1），或者等待后续版本支持配置等级。

### Q: 支持自定义插件添加的效果吗？
A: 支持，只要该效果在 Paper 的 `PotionEffectType` 注册表中通过 `NamespacedKey` 注册。配置时使用 `effect.minecraft.<你的命名空间ID>` 格式。

### Q: 可以只对特定世界的玩家生效吗？
A: 当前版本对所有在线玩家生效。如需按世界过滤，请修改 `EffectApplier.java` 添加世界判断。

## 协议

本项目采用 [Apache License 2.0](LICENSE) 开源协议。

## 反馈与贡献

欢迎提交 Issue 或 Pull Request。