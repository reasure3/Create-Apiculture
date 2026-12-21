# 기계식 벌통

[디자인과 상태 규칙](../../../docs/mechanical-beehive-art.ko.md) · [공용 부품](../../References/common/) · [벌통 전용 도안](overlays/) · [게임용 완성 면](../../../src/main/resources/assets/createapiculture/textures/block/mechanical_beehive/)

모든 레이어는 16×16이다. 왼쪽 위를 맞추고 표의 왼쪽부터 순서대로 겹친다. 투명한 가장자리도 좌표에 포함한다.

| 면 | 공용 부품 | 벌통 전용 도안 |
| --- | --- | --- |
| 뒤 | `wood/wall.png` → `rim.png` | 없음 |
| 양옆 | `wood/wall.png` → `rim.png` | `side.png` |
| 앞 | `wood/wall.png` → `rim.png` | 통풍과 꿀 양에 맞는 정면 프레임 한 장 |
| 위 | `wood/top.png` → `rim.png` | `grooves.png` → 장착 수에 맞는 `top_1.png`부터 `top_3.png` 중 한 장. 0개면 홈만 표시 |
| 아래 | `rim.png` → `collar.png` → `pipe.png` | 없음 |

정면의 `N`은 꿀창에 차오른 줄 수(0–2)다. 통풍이 꺼지면 `front_off_N.png`를 쓴다. 켜지면 `front_on_N` 뒤에 접미사 없음, `_left`, `_alt`, `_right` 순으로 붙인 네 장을 각각 합성해 세로로 잇는다. 프레임당 4틱이며 보간하지 않는다.
