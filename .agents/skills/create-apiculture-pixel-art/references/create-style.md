# Create 장치를 읽는 법

## 같은 부품을 다시 쓸 때

[프로젝트 공통 도안](../../../../art/References/README.md#공통으로-재사용할-자체-도안)부터 확인한다. 금속 테두리는 `rim`, 구리 배출구는 `pipe`와 `collar`, 벌통 바탕은 `wall`과 `top`이다. 같은 부품을 쓸 때는 승인된 레이어를 원래 좌표에 놓고 [합성 결과를 대조](review-checklist.md)한다. 아래 Create 자료는 새 부품의 비례와 색, 기존 장치 옆에 놓았을 때의 차이를 파악하는 데 쓴다.

## 먼저 플레이어의 동작을 정한다

| 플레이어가 볼 것 | 비교할 장치 | 새로 그릴 때 |
| --- | --- | --- |
| 장치의 경계와 방향 | `create:block/andesite_casing`, `create:block/fan_side` | 외곽의 어두운 띠와 안쪽의 짧은 밝은 면으로 판재를 묶는다. 1배에서 조작면 하나가 먼저 보이게 한다. |
| 배관이 닿는 위치 | `create:block/pipes`, `create:block/pump` | 실제 접속 축과 관구 중심을 맞춘다. 짙은 안쪽, 중간색 몸체, 밝은 가장자리를 구별한다. 막힌 면에 같은 관구를 반복하지 않는다. |
| 통풍·회전 | `create:block/fan_side`, `create:block/fan_casing`, `create:block/fan_blades` | 고정 외장과 움직이는 부품을 나눠 본다. 통풍 표시만 있는 면에 축이나 회전 날개를 추가하면 동력 입력부처럼 보인다. |
| 저장량과 관찰창 | `create:block/fluid_tank_window_single`, `create:fluid/honey_still` | 창틀은 고정하고 내용물의 높이와 경계로 양을 보여 준다. 반사광이 수위선처럼 보이는지 흑백으로 본다. |
| 작은 정밀 부품 | `create:block/brass_casing`, `create:item/goggles` | 황동의 좁은 밝은 면을 어두운 지지대와 짝짓는다. 꿀과 비슷해 보이면 두 재질 사이에 어두운 경계를 둔다. |

한 기계에 모든 재질을 넣을 필요는 없다. 같은 기능은 여러 면에서 모양과 연결 높이를 공유하고, 실제로 동작하는 부분에만 색 대비와 움직임을 집중한다.

## 현재 JAR에서 확인한 구조

[버전](../../../../gradle.properties)이 바뀌면 해당 모델의 `parent`, `textures`, `elements[].faces`와 원본 PNG의 크기를 다시 본다. 다음은 Create 6.0.10-280의 예다.

- 단독 안산암 케이싱은 16×16이다. 가장 바깥 60칸에 어두운 회색, 다음 52칸에 밝은 회색, 안쪽 144칸에 짙은 목재가 분포한다. 밝은색이 한 줄로 계속 이어지면 새 부품이 흰 사각 테두리처럼 보인다. [재질별 표본](palettes.md)으로 면적과 대비를 조절한다.
- `models/block/fluid_pipe/rim/up.json`의 `up` 면은 `create:block/pipes`의 UV `[11,11,16,16]`, 회전 90°다. 32×32 시트에서 회전 전 실제 범위는 x·y 22–31, 즉 10×10이다. 시트 전체를 16×16으로 줄이면 여러 부품이 섞인다. 이 범위는 **색 분석용**이다.
- `models/block/encased_fan/block.json`의 고정 외장과 `encased_fan/propeller.json`의 축·날개를 구분한다. 모델에서 움직이는 부품과 표시용 [스프라이트 애니메이션](animation.md)은 별도로 검수한다.
- `create:honey`는 유체 ID다. 정지 유체의 텍스처 ID는 `create:fluid/honey_still`이다. 벌통 눈금은 [아트 기준](../../../../art/References/README.md)에서 지정한 꿀색을 유지한다.

```powershell
python -B "$tools/analyze_palette.py" create:block/andesite_casing --jar "$createJar"
python -B "$tools/analyze_palette.py" create:block/pipes --jar "$createJar" --region '22,22,31,31'
python -B "$tools/analyze_palette.py" create:fluid/honey_still --jar "$createJar" --json
```

## 밀착과 연결 텍스처

먼저 단독 면, 같은 블록 네 개의 밀착, Create 장치와 맞댄 상태를 본다. 양 끝과 가운데에서 띠가 기둥으로 보이거나 통풍구가 한 칸 어긋나지 않는지 확인한다. 고정된 외장이면 시안의 반복 배치를 그대로 평가한다.

실제 연결 텍스처가 적용되는 블록만 이웃 방향과 선택된 타일을 따로 확인한다. `create:block/andesite_casing_connected`는 128×128에 16×16 타일이 8×8로 들어 있다. 세로 애니메이션 검사를 적용하지 않는다. 반복 미리보기만으로 게임의 연결 동작을 판정할 수 없다.
