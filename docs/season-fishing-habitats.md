# 季节渔获栖息地

启用静谧四季和 `restrictFishingLoot` 后，FT 通过 Mixin 在原钓鱼战利品表抽取时调整候选物品的权重。原表决定物品能否出现，并提供基础权重和群系、时间、天气等条件。添加标签不会凭空生成原表中没有的物品。直接由模组代码发放、绕过战利品表的物品不经过这一步。

## 数据包配置

1. 用实际渔获物品 ID 配置季节。`farmerstales:active_seasons/<季节>` 表示活跃季节，旺季倍率为 1.5，淡季为 0.5。`sereneseasons:<季节>_fish` 表示可钓季节，未列出的季节禁钓。季节名为 `spring`、`summer`、`autumn`、`winter`。
2. 如需限制钓点，在 `data/<命名空间>/season_fishing/habitats/<名称>.json` 配置允许的维度、水域和群系。
3. 执行 `/reload` 更新数据。

例如，以下规则允许特定维度和群系中的岩浆渔获。请将 `example` 下的 ID 替换为实际资源。

```json
{
  "items": ["example:ember_fish", "#example:lava_fishes"],
  "dimensions": ["example:volcanic_world"],
  "habitats": ["lava"],
  "biomes": ["example:caldera", "#example:volcanic"]
}
```

`items`、`dimensions`、`habitats` 必填。省略 `biomes` 可允许该维度内所有符合水域条件的群系。每个数组至少一项，数组内任意一项匹配即可，各字段需同时匹配。多份规则取并集。要缩窄已有规则，请用同命名空间同路径的数据包文件覆盖原规则。无效规则在日志中报错并跳过。

## 水域分类与默认规则

按鱼钩所在格判断流体，空气格取正下方一格。水中的 `ocean` 和 `river` 对应原版海洋、河流群系标签，其余水域归 `inland`。`lava` 匹配岩浆流体标签，实际在岩浆中上钩仍需钓鱼机制支持。

默认主世界海洋允许鳕鱼、河豚和热带鱼，河流及其他内陆水域允许鲑鱼。[List 的栖息地](../src/main/resources/data/farmerstales/season_fishing/habitats/list_fish.json) 引用 `#farmerstales:season_fishing/list_fish`，仅允许主世界三类水域。该标签内的每个物品都使用 `required: false`，可用于兼容可选模组。详见 [List 季节分配](list-fishing-seasons.md)。
