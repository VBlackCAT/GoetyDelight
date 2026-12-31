# 诡厄乐事 Buff 使用指南

适用于 Minecraft 1.21.1、NeoForge 21.1.235 和 Java 21。Buff 存在生物的 `goetydelight:active_buffs` 附件中，由服务端计时。用诡厄乐事的命令查看和移除它们。原版 `/effect` 管理的是另一套药水效果。

## 管理员快速上手

需要权限等级 2。在游戏内依次执行以下命令，观察护甲值变化。服务器控制台请把 `@s` 换成在线玩家名。

```mcfunction
/goetydelight buff give @s goetydelight:bone_lord_ash_rice 6000 0
/goetydelight buff list @s
/goetydelight buff remove @s goetydelight:bone_lord_ash_rice
```

第一条命令增加 15 点护甲和 10 点盔甲韧性，持续 6000 个实体 tick。正常每秒 20 tick 时约为 5 分钟。重复执行会刷新持续时间。最后一条命令立即撤销这两项加成。

| 命令 | 作用 |
| --- | --- |
| `/goetydelight buff give <玩家> <ID> [持续tick] [等级]` | 支持多个在线玩家。持续时间为 1 至 1000000，省略时为 200。等级为 0 至 255，省略时为 1 |
| `/goetydelight buff list <单个玩家>` | 列出所有类型及其各层的等级和剩余时间 |
| `/goetydelight buff remove <玩家> <ID>` | 支持多个在线玩家。移除该类型的所有层，触发清理 |

输入 ID 时可用 Tab 补全。命令使用固定的缺省值。要模拟食物的具体效果，请显式指定时长和等级。Java API 支持用 `-1` 表示永久，命令只接受正时长。

### 观察独立叠层

```mcfunction
/goetydelight buff give @s goetydelight:vigor 200 2
/goetydelight buff give @s goetydelight:vigor 600 3
/goetydelight buff list @s
```

列表中的 `goetydelight:vigor [2 × 180t, 3 × 590t]` 表示两层分别还剩 180 和 590 tick。总等级先为 5，第一层到期后为 3。永久层显示 `∞`。等级为 0 的标记仍可生效。

### 常用 ID

下表省略了 `goetydelight:` 前缀。当前只有 `vigor` 和 `minion_boost` 独立叠层，其余类型重复施加时会刷新。

| ID | 作用 |
| --- | --- |
| `vigor` | 每 tick 恢复 0.5 加上总等级的 0.25 倍生命值 |
| `burning` | 每 tick 尝试造成 1 加上等级的 0.5 倍火焰伤害 |
| `freeze_immunity` | 免疫冰冻伤害 |
| `sugar_scepter_immunity` | 抵消一次伤害后消失，糖权杖提供 400 tick |
| `ruby_hard_candy_damage_reduction` | 红宝石硬糖的 50% 减伤 |
| `bone_lord_ash_rice` | 骨灰拌饭的护甲和韧性加成 |
| `ancient_enchanted_golden_apple` | 等级表示剩余次数。食用设为 60，每次在已有减伤基础上再减 20%，归零移除 |
| `minion_boost` | 每级给玩家周围 64 格范围内的 Goety 仆从提供 10% 属性加成，红石巨兽不加移动速度。离开范围或换主人后，仆从每 20 tick 自查一次。与巫妖乱炖和暗夜之心豌豆汤的食物计数分开 |
| `apogee` | 远地点。自然到期接 600 tick 赛博精神病。刷新或手动移除不会触发后续效果 |
| `cyberpsychosis` | 赛博精神病。增加攻击力、攻击速度与来自其他实体的伤害，客户端伴随闪烁画面 |
| `sky_cake_storm_lift` | 天空蛋糕的雷击阶段。标准时长 100 tick，共 50 道雷。存活至自然到期才强化装备，每件物品一次。单独给予该 Buff 不会施加飘浮 |
| `sky_cake_elytra` | 天空蛋糕的滑翔与烟花推进阶段 |
| `baklava_vizier_cooldown` | 蜜糖果仁千层酥与维齐尔交互的冷却标记 |
| `night_stove`、`crimson_memories` | 伤害和生物目标选择等事件使用的标记 |
| `permanent_fire_resistance`、`permanent_save_effects` | 定期补充抗火或 Goety 永恒效果。移除 Buff 只停止补充，已存在的药水效果独立保留 |
| `warden_detected` | 监守者振动感知的目标标记 |

`empty`、`for_warden_effect` 和 `strawberry_permission` 属于占位或内部状态。完整定义见 [ModBuffTypes.java](../src/main/java/net/v_black_cat/goetydelight/init/ModBuffTypes.java)。

## 开发者接口

从服务端游戏逻辑调用 [BuffUtil](../src/main/java/net/v_black_cat/goetydelight/util/BuffUtil.java)。以下代码中的 `entity` 为 `LivingEntity`。

```java
if (!entity.level().isClientSide) {
    BuffUtil.applyBuff(entity, ModBuffTypes.VIGOR, 200, 2);
    BuffUtil.applyBuff(entity, ModBuffTypes.VIGOR, 600, 3);
    int total = BuffUtil.getTotalAmplifier(entity, ModBuffTypes.VIGOR); // 5
    var id = ModBuffTypes.VIGOR.getId();
    int last = BuffUtil.getBuffAmplifier(entity, id); // 3
    int ticks = BuffUtil.getRemainingTicks(entity, id); // 600
    BuffUtil.removeBuff(entity, ModBuffTypes.VIGOR);
}
```

- `applyBuff`、`removeBuff`、`hasBuff` 和 `getTotalAmplifier` 均可接受注册对象或 `ResourceLocation`。未知 ID、0 tick 和小于 -1 的时长不会生效。
- `getBuffAmplifier` 和 `getRemainingTicks` 查询最后加入且仍有效的一层。不存在时返回 0。请用 `hasBuff` 判断存在性。
- `getExistingBuffs(entity)` 可能返回 `null`。用 `getActiveTypes()` 和 `getInstances(id)` 读取只读视图。遍历时如需增删，先用 `List.copyOf` 拍下当前列表。
- 所有客户端查询都读取最新收到的附件。服务端只在成员改变时同步，纯倒计时不会逐 tick 发包。需要精确剩余时间时请在服务端读取。不要跨帧保存附件引用，也无需手动调用 `syncData`。

## 添加自定义 Buff

在 [ModBuffTypes](../src/main/java/net/v_black_cat/goetydelight/init/ModBuffTypes.java) 内声明注册项。效果简单时可以使用 lambda。

```java
public static final DeferredHolder<BuffType, BuffType> SLOW_HEAL =
        registerWithEffect("slow_heal", new BuffType(200, 1, true),
                (entity, total) -> {
                    if (entity.tickCount % 20 == 0) entity.heal(total);
                });
```

`BuffType` 的三个参数依次为默认时长、默认等级、是否允许叠层。上面的 ID 将是 `goetydelight:slow_heal`。在注册完成后，可从物品的服务端食用回调显式传入默认值。

```java
var type = ModBuffTypes.SLOW_HEAL.get();
BuffUtil.applyBuff(entity, ModBuffTypes.SLOW_HEAL, type.defaultDuration(), type.defaultAmplifier());
```

需要属性修饰符、到期奖励或效果衔接时，实现 [BuffEffect](../src/main/java/net/v_black_cat/goetydelight/buff/effect/BuffEffect.java)。同一类型的效果对象由所有实体共享，避免在对象字段里存放单个玩家的计时状态。

| 回调 | 何时调用 | 建议用途 |
| --- | --- | --- |
| `onApply` | 第一层加入 | 初始化属性或状态 |
| `onRefresh` | 非叠加类型被刷新 | 更新等级和时长。默认重用 `onApply`，有一次性奖励时应单独重写 |
| `onStackChanged` | 追加一层或部分层到期 | 根据前后总等级更新属性，同轮同时到期的层合并处理 |
| `onRestore` | 存档加载或重生复制后的首次服务端 Buff 更新 | 恢复临时属性。默认空实现 |
| `apply` | 每个类型每轮一次，含最后一 tick | 持续逻辑，参数为本轮开始时的总等级 |
| `onRemove` | 最后一层消失或手动移除 | 撤销修饰符，此时查询已看不到原类型 |
| `onExpire` | 最后一层自然到期，在 `onRemove` 之后 | 发放完成奖励或施加后续 Buff |

[ActiveBuffs](../src/main/java/net/v_black_cat/goetydelight/buff/ActiveBuffs.java) 在服务端实体 tick 结束时先恢复状态，再执行本轮效果，最后扣时并处理到期。回调可以同步调用 `BuffUtil` 增删效果。已移除的组会跳过，回调中新加或刷新的实例从下一轮开始计时。同一轮的变更在结束时合并同步。属性恢复应使用稳定的修饰符 ID，并保证重复调用不会叠加数值。

## 存档与回归验证

附件仍沿用 `buffs` 列表和 `type`、`duration`、`amplifier` 三个字段，保留死亡复制。跨维度不会清空附件。读档保留金苹果剩余次数，舍弃旧版已耗尽的记录。旧版已经丢失的 Buff 无法从空记录还原。

在项目根目录执行以下命令。Windows 可将 `sh gradlew` 换成 `gradlew.bat`。

```sh
sh gradlew build
sh gradlew runGameTestServer
```

服务端测试使用 `build/gametest` 下的独立世界。[BuffGameTests](../src/main/java/net/v_black_cat/goetydelight/gametest/BuffGameTests.java) 与测试结构随开发环境加载，发布 JAR 会排除它们。

客户端联调时可用两个玩家观察糖权杖环绕效果。先让观察者看见目标，再给目标施加或移除 `sugar_scepter_immunity`，确认环绕效果随之出现和消失。再让目标带着骨灰拌饭 Buff 经过下界门并重新登录，核对剩余时间、护甲与韧性。
