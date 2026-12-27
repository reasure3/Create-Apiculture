# 공동 급수대

[블록 아트 기준](../../References/README.md#공동-급수대) · [공용 모델](../../../src/main/resources/assets/createapiculture/models/block/watering_station/) · [꺾쇠 도안](../../../src/main/resources/assets/createapiculture/textures/block/watering_station/)

Minecraft 1.21.1용 최종 도안이다. 수종에 따라 판자 재질을 바꾸고, 수위에 따라 수면과 부유식 고리의 높이를 함께 바꾼다.

## 수반과 발판

모델의 한 변은 16칸이다. Y는 바닥에서 위로 잰 높이이고, X와 Z는 수평축이다. 수반은 16×8×16, 벽 두께는 2, 안쪽 바닥은 Y=3이다. 네 외벽은 동일하며 관찰창이 없다.

고리는 두께 1, 면적 52칸이다. 아래는 12×12 수반 내부를 위에서 본 모습이다. X는 오른쪽, Z는 아래로 증가한다. 각 줄의 양 끝에도 한 칸씩 여유를 둔다. `#`은 발판, `.`은 수면 또는 빈 수반의 바닥이다.

```text
............
...######...
...######...
.###....###.
.##......##.
.##......##.
.##......##.
.##......##.
.###....###.
...######...
...######...
............
```

## 수위별 공용 모델

| 저장량(mB) | `water_level` | 부모 모델 | 발판 하단 Y |
| --- | --- | --- | --- |
| 0 | 0 | [level_0.json](../../../src/main/resources/assets/createapiculture/models/block/watering_station/level_0.json) | 3 |
| 1–250 | 1 | [level_1.json](../../../src/main/resources/assets/createapiculture/models/block/watering_station/level_1.json) | 3.75 |
| 251–500 | 2 | [level_2.json](../../../src/main/resources/assets/createapiculture/models/block/watering_station/level_2.json) | 4.5 |
| 501–750 | 3 | [level_3.json](../../../src/main/resources/assets/createapiculture/models/block/watering_station/level_3.json) | 5.25 |
| 751–1,000 | 4 | [level_4.json](../../../src/main/resources/assets/createapiculture/models/block/watering_station/level_4.json) | 6 |

0단계에서는 고리가 바닥에 닿아 물과 발판 밑면을 생략한다. 1–4단계에서는 발판 하단과 같은 높이에 수면 92칸을 배치한다. 고리 안쪽과 바깥쪽 모두 물의 UV는 (X, Z)다.

## 재질과 UV

- **목재** — 수반과 발판 모두 `#wood`를 사용한다. 한 칸에 한 텍셀을 대응시킨다. 외벽은 판자 상단 8줄을 사용한다.
- **고리** — 블록의 0부터 시작하는 칸 번호로 윗면 UV를 정한다. Z=3–4는 (X, Z−2), Z=11–12는 (X, Z−6)이다. 두 가로재 사이에서 왼쪽은 (Z, X−3), 오른쪽은 (Z, X−5)로 결을 돌린다. 오른쪽 끝 X=12, Z=5–10의 윗면만 (Z, 0)으로 바꿔 판자 이음매를 피한다.
- **안산암 합금 꺾쇠** — [윗면](../../../src/main/resources/assets/createapiculture/textures/block/watering_station/cap.png)은 폭 2, 길이 4인 ㄱ자이고 [외벽](../../../src/main/resources/assets/createapiculture/textures/block/watering_station/clip.png)은 리벳 없는 4×3 사각판이다. 두 도안은 각각 16×16이다. [공용 금속 띠](../../References/common/rim.png)의 회색 계열에서 윗면 5색, 외벽 6색을 골랐다. 바깥선은 어둡게, 안쪽은 밝게 유지하고 인접한 칸에는 가까운 명도의 색을 섞는다. 윗면의 네 변과 외벽 첫 줄은 색이 이어진다.
- **물** — `minecraft:block/water_still`을 참조한다. 빈 모델은 `minecraft:solid`, 물이 있는 모델은 `minecraft:translucent`다. 물 면에만 `tintindex: 0`을 지정했다. 게임 연동 시 클라이언트에서 생물군계 물 색상을 연결하고 투명도 정렬과 애니메이션을 확인한다.

## 게임 리소스와 Datagen

공용 부모 모델과 꺾쇠 텍스처는 [모드 리소스](../../../src/main/resources/assets/createapiculture/)에서 직접 관리한다.

수종별 자식 모델, 블록 상태, 아이템 모델은 향후 Datagen으로 생성한다. 대상은 `oak`, `spruce`, `birch`, `jungle`, `acacia`, `dark_oak`, `mangrove`, `cherry`, `bamboo`, `crimson`, `warped` 11종이다.

1. 자식 모델은 `createapiculture:block/watering_station/level_{level}`을 상속하고 `wood`에 `minecraft:block/{wood}_planks`, `particle`에 `#wood`를 지정한다.
2. `{wood}_watering_station`의 블록 상태는 `water_level`에 맞춰 `createapiculture:block/watering_station/{wood}_{level}`을 선택한다.
3. 아이템 모델은 같은 수종의 0단계 모델을 상속한다.
