# 벌 포획틀

v32에서 채택한 두 [게임용 텍스처](../../../src/main/resources/assets/createapiculture/textures/item/)를 원본으로 사용한다. 두 파일 모두 16×16 RGBA이며 좌표는 왼쪽 위 (0, 0)부터 센다.

| 상태 | 텍스처 | 망문과 잠금쇠 |
| --- | --- | --- |
| 열림 · 0마리 | [bee_catcher_open.png](../../../src/main/resources/assets/createapiculture/textures/item/bee_catcher_open.png) · 불투명 16색 | 망은 y 6–7, 가로대는 y 8, 잠금쇠는 y 8–9에 둔다. 아래로 보이는 판자의 세로 이음새는 x 9, y 9–12에 둔다. |
| 닫힘 · 1–3마리 | [bee_catcher_closed.png](../../../src/main/resources/assets/createapiculture/textures/item/bee_catcher_closed.png) · 불투명 15색 | 망은 y 6–11, 가로대는 y 12, 잠금쇠는 y 12–14에 둔다. 마릿수와 관계없이 같은 도안을 쓴다. |

망문은 x 4–11, 중앙 잠금쇠는 x 7–8을 차지한다. 양쪽 기둥(x 2–3, 12–13)은 바깥쪽이 어둡다. 하단 가로대(y 13–14)는 위아래 나뭇결의 색 경계를 엇갈리게 하고 맨 밑줄(y 15)은 투명하게 비운다. 색상은 [재질 기준](../../References/README.md#벌-포획틀-아이템)을 따른다.

[기본 모델](../../../src/main/resources/assets/createapiculture/models/item/bee_catcher.json)은 열린 모습이다. 아이템 속성 `createapiculture:occupied`가 1일 때 [닫힘 모델](../../../src/main/resources/assets/createapiculture/models/item/bee_catcher_closed.json)을 선택하도록 정의했다. 실제 전환에는 아이템과 클라이언트 속성 등록이 필요하다.
