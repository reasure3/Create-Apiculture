# 바닐라 재질과 자체 도안의 경계

[아트 기준](../../../../art/References/README.md)에서 해당 부위의 재질 출처를 정하고 [프로젝트 버전](../../../../gradle.properties)에 맞는 클라이언트 JAR을 읽기 전용으로 분석한다. ID는 확장자 없이 사용한다. 원본 PNG를 추출해 시안이나 저장소에 넣지 않는다.

## 색과 비례를 참고할 때

- 목재 벌통을 비교할 때는 `minecraft:block/beehive_front`의 입구와 판재, `beehive_side`의 가로결, `beehive_end`의 윗면 구조를 같은 배율에서 본다. 기계식 벌통은 승인된 `wood/wall.png`와 `wood/top.png`의 노출된 결을 보존한다.
- 정면에 꿀이 찬 상태를 그리려면 `beehive_front_honey`와 빈 면의 팔레트를 비교한다. 목재에서 공유하는 색을 빼면 [꿀의 다섯 단계](palettes.md)가 남는다. 구리나 황동 테두리의 색을 꿀에 섞지 않는다.
- 새 목재에는 가로로 긴 낮은 대비의 덩어리, 판재 끝의 짧은 이음선, 중간색의 넓은 면을 먼저 둔다. 기능부와 나뭇결의 방향이 겹치면 새로 그린 부분의 명암을 줄여 본다. 고정된 바탕 위에서는 기능부 안에서 해결한다.
- 아이템은 실제 쓰임과 비슷한 `minecraft:item/shears`, `minecraft:item/honey_bottle`, `minecraft:item/honeycomb` 등을 골라 외곽 크기와 빈칸, 재질 간 대비를 비교한다.

```powershell
python -B "$tools/analyze_palette.py" minecraft:block/beehive_front --jar "$clientJar"
python -B "$tools/analyze_palette.py" minecraft:block/beehive_front_honey --jar "$clientJar"
python -B "$tools/analyze_palette.py" minecraft:item/honey_bottle --jar "$clientJar"
```

## 모델이 게임 재질을 직접 참조할 때

원본 사용이 지정된 부품은 ID와 UV를 모델에 연결한다. 판재에는 수종에 맞는 `minecraft:block/oak_planks`, `minecraft:block/spruce_planks` 등을, 통나무 외피에는 해당 수종의 `_log`를 쓴다. 같은 위치의 수종을 바꾸면 모델과 UV는 유지하고 ID를 바꾼다. 색만 덧씌우면 다른 판재의 실제 결을 잃는다.

16×16 원본의 중앙 12칸은 UV `[2,2,14,14]`에 해당한다. 높이 8인 벽에는 8칸을 사용한다. 이음선의 방향과 폭을 인접 면까지 확인한다.

물은 수면과 관찰창 모두 `minecraft:block/water_still`의 원본 스프라이트와 설정을 유지한다. 클라이언트의 색조 적용과 실제 재생은 별도 검증한다. 정지 화면의 회색 원본이나 임시 색을 보고 물을 파란 단색으로 교체하지 않는다.

```powershell
python -B "$tools/analyze_palette.py" minecraft:block/oak_planks --jar "$clientJar"
python -B "$tools/analyze_palette.py" minecraft:block/spruce_planks --jar "$clientJar"
python -B "$tools/analyze_palette.py" minecraft:block/water_still --jar "$clientJar" --sheet --json
```
