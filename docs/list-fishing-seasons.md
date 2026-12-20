# List 自有渔获的季节配置

本表只覆盖 List 普通钓鱼表中的 83 种自有水产。启用静谧四季和 `restrictFishingLoot` 后，FT 在原表通过群系、时间和天气条件的候选中调整权重。List 自己的普通渔获替换尝试概率仍由 List 决定。标签不会新增原表没有的渔获。

- **活跃季节**覆盖 81 种。标记季节的权重为基础值的 1.5 倍，其他季节仍为 0.5 倍。全年都有机会，实际还要满足原表和栖息地条件。
- **捕捞季节**覆盖 2 种。只有标记的季节可以抽到，其他季节直接移出候选。两组互斥。外部数据包如造成重叠，捕捞季节优先。

| 季节 | 旺季物品 | 当季开放的限定物品 | 全年物品加当季限定，未筛钓点 |
|---|---:|---:|---:|
| 春 | 44 | 2 | 83 |
| 夏 | 57 | 2 | 83 |
| 秋 | 59 | 0 | 81 |
| 冬 | 16 | 0 | 81 |

## 捕捞窗口

以下窗口模拟北半球特定水域的成鱼鱼汛。月份按春 3–5、夏 6–8、秋 9–11、冬 12–2 归入游戏季节。此处的可钓范围只在游戏内有效，现实中的保护规定另行适用。

| 物品 | 允许季节 | 钓点与依据 |
|---|---|---|
| 鲥鱼 `list:chinese_shad` | 春、夏 | List 设在河流、海滩和河口一带。[鲥鱼历史记录](https://zh.wikipedia.org/wiki/鲥鱼)中成鱼在 4–6 月溯河，产后返回海洋。游戏采用这段成鱼鱼汛。 |
| 长颌鲚 `list:longjaw_coilia` | 春、夏 | 采用刀鲚洄游型这一解释。[长江种群](https://en.wikipedia.org/wiki/Coilia_nasus)春季上溯，[筑后川记录](https://ja.wikipedia.org/wiki/エツ)为 5 月中旬至 7 月中旬。游戏模拟河流与河口洄游群体。 |

## 旺季参考与推定

现实资料来自不同地区，摄食、近岸聚集和洄游可用于估计遇见概率。单一繁殖季、商业开渔期或某地的旺季不足以认定其他季节不存在。下列资料用于校正代表种。其余缺乏明确种名、缺少当地观测或属于虚构设定的物品按相近物种、原表水域和游戏节奏推定，保留全年机会。

- [鳜鱼](https://zh.wikipedia.org/wiki/鳜鱼)低温越冬时活动减弱。鳜鱼、桂鱼均安排春夏秋。[草鱼](https://en.wikipedia.org/wiki/Grass_carp)与[鲤鱼](https://en.wikipedia.org/wiki/Common_carp)按暖季生长与觅食推定春夏秋，冬季保留低权重。
- [秋刀鱼](https://zh.wikipedia.org/wiki/秋刀鱼)在不同海域有北上与南下洄游，取秋季为高峰。[大马哈鱼](https://www.fisheries.noaa.gov/species/chum-salmon)洄游繁殖期跨度长，List 同时覆盖冷海和河流，取夏秋冬。
- [大黄鱼](https://zh.wikipedia.org/wiki/大黄鱼)与[银鲳](https://zh.wikipedia.org/wiki/银鲳)暖季向近岸聚集，取春夏。[约拿蟹](https://www.fisheries.noaa.gov/species/jonah-crab)按春末夏季向岸移动取春夏。[比目鱼](https://www.fisheries.noaa.gov/species/summer-flounder)按夏鲆的暖季近岸活动作类比。
- [条纹鲈](https://www.fisheries.noaa.gov/species/atlantic-striped-bass)春季进入淡水或半咸水。[西班牙鲭](https://www.fisheries.noaa.gov/species/spanish-mackerel)随温度南北迁移。两者取春夏秋。[红鲷](https://www.fisheries.noaa.gov/species/red-snapper)参考 5–10 月繁殖期，仅作旺季推定。
- [蛇齿单线鱼](https://www.fisheries.noaa.gov/species/lingcod)参考秋末到春季的繁殖场聚集。[紫刺参](https://en.wikipedia.org/wiki/Apostichopus_japonicus)参考高温夏眠，夏季降低权重。[塔斯马尼亚巨型淡水螯虾](https://en.wikipedia.org/wiki/Tasmanian_giant_freshwater_crayfish)取当地夏秋活跃的季节名称。
- 火鼠鱼和冰棘鱼按原表炎热、冰雪群系分别取夏、冬。雨鱼、午夜鲤鱼、午夜鱿鱼沿用原表的天气或时间条件。

## 活跃季节清单

下列 ID 省略 `list:` 前缀。每种只在一个组合中列出。所有物品引用均为可选。更新标签后执行 `/reload`。

### 夏（1 种）

`fire_rat_fish`

### 秋（2 种）

`pacific_saury`、`river_crab`

### 冬（1 种）

`icethorn_fish`

### 春夏（15 种）

`australia_cherax_quadricarinatus`、`blue_discus`、`blue_flying_fish`、`checkerboard_wrasse`、`clownfish`、`conch`、`hermit_crab`、`jonah_crab`、`large_yellow_croaker`、`mantis_shrimp`、`needlefish`、`parrotfish`、`rainfish`、`rosy_barb`、`silver_pomfret`

### 春秋（7 种）

`anchovy`、`chub_mackerel`、`sardine`、`sea_bass`、`small_whitebait`、`sturgeon`、`tiger_trout`

### 春冬（5 种）

`blue_lobster`、`euastacus_armatus`、`horseface_fish`、`sole_fish`、`turbot`

### 夏秋（25 种）

`barracuda`、`camouflage_grouper`、`devil_ray`、`dungeness_crab`、`flower_spotted_grouper`、`greasyback_shrimp`、`hairtail`、`lionfish`、`marbled_lobster`、`marron_crayfish`、`moray_eel`、`pelagic_swimming_crab`、`red_grouper`、`red_mullet`、`red_song_carp`、`red_stingray`、`red_tilapia`、`rice_paddy_eel`、`stichopus_herrmanni`、`stingray`、`swimming_crab`、`tasmanian_giant_freshwater_crayfish`、`threadfin_bream`、`three_knife_fish`、`tongue_sole`

### 秋冬（7 种）

`cambaroides_dauricus`、`deep-sea_stag_shrimp`、`deep_sea_salmon`、`emperor_crab`、`horsehead_fish`、`midnight_carp`、`midnight_squid`

### 春夏秋（15 种）

`bighead_carp`、`black_amur_bream`、`bream`、`chinese_perch`、`crayfish`、`fluke`、`grass_carp`、`koi`、`red_snapper`、`river_shrimp`、`siniperca_chuatsi`、`snakehead_fish`、`spanish_mackerel`、`striped_bass`、`white_stripe_fish`

### 春秋冬（2 种）

`lingcod`、`purple_sea_cucumber`

### 夏秋冬（1 种）

`chum_salmon`
