# 블록 아트 기준

블록과 아이템의 [공개 도안](../README.md#공개-도안)에 정한 형태와 기능 배치를 유지한다.

## 기계식 벌통

[최종 도안](../Designs/mechanical_beehive/README.md)과 [게임용 텍스처](../../src/main/resources/assets/createapiculture/textures/block/mechanical_beehive/)를 함께 확인한다. 아래 재질 ID와 영역은 편집할 때의 기준이다. 게임 모델에는 합성된 불투명 PNG를 사용한다.

한 변이 16인 정육면체 한 종류로 만든다. 직접 만든 금속 테두리가 밝은 목재 벌통을 감싼다. 판재와 프레임, 착륙턱, 꿀창, 통풍 표시를 **한 평면**에 그린다. 별도의 움푹 들어간 패널, 돌출된 발판, 안쪽 벽이나 깊은 단차를 흉내 낸 그림자는 넣지 않는다. 출입구만 짙은 가로 홈으로 읽히게 한다.

### 공통으로 재사용할 자체 도안

같은 금속 띠, 구리 배출구, 벌통 바탕을 쓸 때는 [공용 도안](common/)을 사용한다. 기준은 [기계식 벌통 도안](../Designs/mechanical_beehive/README.md)이며, 홈과 손잡이 등 블록별 기능부는 해당 도안에서 확인한다. 바닐라 벌통과 Create 케이싱·배관은 색과 비례를 살펴보는 용도다. 이 부위에 원본 픽셀이나 원본 UV를 가져오지 않는다.

| 부위 | 16×16 자체 제작 레이어와 합성 순서 |
| --- | --- |
| 금속 띠 | [rim.png](common/rim.png) 한 장을 각 면 바깥 2칸에 같은 방향으로 쓴다. 네 변과 모서리 112칸을 보존한다. 모서리 사이의 네 변은 모두 바깥 줄이 어둡고 안쪽 줄이 밝다. |
| 구리 파이프가 있는 밑면 | 빈 면에 `rim.png` → [collar.png](common/collar.png) 44칸 → [pipe.png](common/pipe.png) 100칸을 놓는다. [완성 밑면](../../src/main/resources/assets/createapiculture/textures/block/mechanical_beehive/bottom.png)과 비교한다. 목재는 깔지 않는다. |
| 벌통 정면·양옆·뒷면 | [wood/wall.png](common/wood/wall.png) → `rim.png` → 해당 면의 기능부 순이다. 뒷면에는 기능부가 없다. 중앙 12×12의 노출된 결을 유지한다. 가로줄(y 9)은 같은 색이 왼쪽부터 2·1·3·2·1·1·2칸씩 이어진다. |
| 벌통 윗면 | [wood/top.png](common/wood/top.png) → `rim.png` → [overlays/grooves.png](../Designs/mechanical_beehive/overlays/grooves.png) → 장착 수에 맞는 손잡이 순이다. 0개면 홈까지 그린다. |

모든 레이어는 좌상단 (0, 0)을 맞춰 원래 크기로 겹친다. 편집은 새 시안에서 하고 기준 도안은 읽기만 한다. 같은 부위를 새 장치에 재사용할 때도 이 파일부터 확인한다. 급수대처럼 수종별 원본 판자 ID를 지정한 부위는 아래의 별도 기준을 따른다.

합성 전에 확인할 색은 다음과 같다. 테두리는 8색, 고정띠는 6색, 배출구는 8색이다. 배출구는 안쪽 6×6 관구의 네 모서리를 어둡게 남기고 네 변의 16칸만 자체 색 `#66312B`로 한 단계 밝게 그렸다. 벽면 7색에는 `#8A6938`과 `#987E47`도 포함된다. 윗면은 5색이다. 이 색들을 원본 재질과 다르다는 이유로 바꾸지 않는다.

### 기능부의 색

- 기능부만 별도로 표현한다. [꿀이 가득 찬 정면](../../src/main/resources/assets/createapiculture/textures/block/mechanical_beehive/front_off_2.png)은 `minecraft:block/beehive_front_honey` 원본의 꿀 5색을 쓴다. 새로 고른 색은 원본 ID와 RGB를 기록하고, 별도 색이 필요하면 해당 픽셀과 사유를 남긴다.

### 고정할 형태

아래는 첫 시안의 기준 좌표다. 각 면을 정면에서 본 왼쪽 위가 (0, 0)이고 x는 오른쪽, y는 아래로 증가한다. 범위에 양 끝을 포함한다.

| 면 | 유지할 위치와 형태 | 재질 및 상태 |
| --- | --- | --- |
| 정면 | 바깥 2칸 테두리, 가로 판재와 8×2 입구(x 4–11, y 7–8) | 벽면과 금속 테두리 |
| 정면 위 | 통풍 표시판(x 5–10, y 3–5) | [도안](../Designs/mechanical_beehive/overlays/)의 OFF는 정지하고 ON은 기본, left, alt, right 순서로 200ms씩 반복한다. 보간은 끈다. |
| 정면 아래 | [회색 유리 꿀창](../Designs/mechanical_beehive/overlays/front_off_0.png)(x 5–10, y 11–12) | 빈 부분은 #4C4C4C, 반사는 (6,11) #A7AEA7와 (9,12) #797C7A이다. 한 줄은 윗줄 유리만 남긴다. 가득 찼을 때만 (9,13)에 꿀 한 방울을 더한다. 빈 유리의 갈색 양끝을 보존한다. |
| 양옆 | 통풍구(x 5–10, y 8–11) | [측면 도안](../Designs/mechanical_beehive/overlays/side.png)을 양쪽에 적용한다. 둘레 한 칸의 목재 마감을 유지한다. 위아래 테두리(x 5–10)는 왼쪽부터 같은 색이 위(y 7)는 3·2·1칸, 아래(y 12)는 1·2·3칸씩 이어진다. |
| 윗면 | 손잡이 3자리(x 3–12, y 11–12, 7–8, 3–4) | [목재 손잡이](../Designs/mechanical_beehive/overlays/top_1.png)에 양끝 금속 두 칸과 중앙 반사광을 유지한다. 빈 자리에는 [갈색 홈](../Designs/mechanical_beehive/overlays/grooves.png)을 x 4–11, y 11·7·3에 양끝보다 안쪽을 짙게 한 갈색 3색으로 한 줄씩 그린다. 앞에서부터 틀 0–3개를 넣으면 손잡이가 해당 홈을 완전히 가린다. 꿀 양과 독립적이다. |
| 뒷면과 밑면 | 뒷면은 판재, 바닥 중앙은 [사각 배출구](common/pipe.png) | 중앙 10×10 배출구에 6×6 관구와 4×4 중심을 유지한다. 고정띠와 테두리는 별도 도안이다. |

## 벌집틀 아이템

[벌집틀 도안](../Designs/bee_frame/README.md)의 가로살 하나와 안쪽 빈칸 두 곳을 유지한다.

- 벌집틀 아이템의 윗부분은 [블록의 손잡이](../Designs/mechanical_beehive/overlays/top_1.png)와 동일한 **짙은 가문비나무**로 그린다. 양끝은 안산암으로 마감하고 윗줄 중앙에 짧은 반사광을 넣는다.
- 손잡이 목재는 minecraft:block/spruce_planks의 #886539, #7A5A34, #614B2E, #553A1F를 쓴다. 양끝은 create:block/andesite_casing의 #A8B3AB와 #505351, 중앙 반사광 두 칸은 minecraft:block/oak_trapdoor에서 고른 #B38C51을 쓴다. 16×16 아이템 여백에 맞춰 길이를 조절하고 블록 윗면과 1배로 나란히 검수한다.

## 공동 급수대

[최종 도안과 수위표](../Designs/watering_station/README.md)를 기준으로 한다. 11개 수종이 [공용 모델 5개](../../src/main/resources/assets/createapiculture/models/block/watering_station/)와 같은 UV를 사용한다. X와 Z는 수평축, Y는 바닥에서 위로 잰 높이다.

| 부위 | 유지할 형태와 재질 |
| --- | --- |
| 수반 | 윗면이 열린 16×8×16 반 블록. 벽 두께 2, 안쪽 12×12, 바닥 윗면 Y=3, 테두리 Y=8. 관찰창 없이 네 외벽이 같다. |
| 안산암 합금 꺾쇠 | 네 모서리에 [윗면 ㄱ자](../../src/main/resources/assets/createapiculture/textures/block/watering_station/cap.png)와 [외벽 4×3 사각판](../../src/main/resources/assets/createapiculture/textures/block/watering_station/clip.png)을 맞춘다. 리벳 없이 어두운 외곽과 밝은 안쪽 띠의 미세한 명암을 유지한다. |
| 부유식 발판 | 두께 1의 연결된 팔각 고리 52칸. 벽과 최소 한 칸을 띄운다. 오른쪽 끝 여섯 칸은 최종 도안의 보정 UV를 유지한다. |
| 수위 | `water_level` 0–4에 따라 발판 하단 Y는 3, 3.75, 4.5, 5.25, 6이다. 0에서는 물 없이 바닥에 놓이고 1–4에서는 발판 하단에 맞춰 수면 92칸이 드러난다. |

- 수반과 고리에 수종별 `minecraft:block/{wood}_planks`를 직접 연결한다. 반 블록 높이에 판자 8줄을 대응시키고 목재의 결 방향을 지킨다.
- 물은 `minecraft:block/water_still`을 참조한다. 기본 1.21.1 시트는 16×512, 16×16 프레임 32개, 프레임 시간 2다. 리소스 팩의 애니메이션 설정을 유지하고 게임에서 생물군계 색조를 확인한다.

## 원본과 검수

원본 목재를 직접 연결하도록 지정한 부위에서는 수종과 부위에 맞는 재질 ID를 사용한다. 참나무 통나무는 `minecraft:block/oak_log`, 판자는 `minecraft:block/oak_planks`를 쓴다. 가문비나무와 정글 나무 등도 해당 수종의 통나무와 판자를 구분한다.

버전은 `gradle.properties`를 따른다. 바닐라 `minecraft:block/beehive_front`와 Create `create:block/andesite_casing`을 같은 배율에서 비교한다. 참조용 원본 PNG나 JAR은 저장소에 복제하지 않는다. 재질 ID와 사용한 UV, 직접 제작한 부분을 구분해 기록한다.

1. **픽셀** — 직접 그린 정적 텍스처는 16×16이다. 안티앨리어싱, 흐림, 불필요한 반투명 픽셀, 무작위 노이즈를 피한다. 직접 그린 부분은 8–14색 안팎을 목표로 더 단순한 면을 허용한다. 바닐라와 Create 원본 및 합성 결과에는 이 색 수를 강제하지 않는다. 조명 적용 전에 노출된 목재, 테두리와 구리 배출구를 위의 공용 도안과 대조한다.
2. **형태** — 1배와 정수배 최근접 확대, 정면과 사선, 위·아래 시점에서 살핀다. 벌통 정면을 옆으로 돌려 단차가 없는지 본다. 12개 모서리의 띠와 맞닿는 양쪽 통풍구를 확인한다.
3. **연결** — 벌통 네 개를 밀착한다. 왼쪽부터 통풍은 켬·켬·끔·끔, 꿀은 비움·가득·가득·비움, 틀은 0·1·2·3개로 놓는다. 흑백에서도 각 상태를 구별하고 경계가 두꺼운 기둥처럼 보이지 않는지 확인한다.
4. **변경 범위** — 벌통 상태별 차이는 표시판, 눈금창과 꿀방울, 손잡이에 한정한다. 급수대는 수종을 바꿔도 치수, UV, 금속과 수면 위치가 같아야 한다. 수위별로 수반과 꺾쇠를 고정하고 고리의 높이와 수면만 바뀌는지 확인한다.
5. **검증 한계** — 도안, 모델 미리보기, 실제 게임에서 확인한 항목을 나눠 보고한다. 정지 화면만으로 물의 애니메이션이나 생물군계 색조를 검증했다고 쓰지 않는다.
