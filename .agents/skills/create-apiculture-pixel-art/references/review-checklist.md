# 시안 검수

[아트 기준](../../../../art/References/README.md)과 사용자 요청에서 자산, 비교 버전, 변경 가능한 부위와 필요한 장면을 고른다. 실제 파일을 직접 살핀다. 검수만 요청받으면 mc-asset과 `python -B`의 읽기 전용 명령만 사용하고 부족한 자료를 명시한다. `$tools`와 `$draft`는 [시작 문서](../SKILL.md)를 따른다.

## 1. 부위별로 맞는 기준과 비교한다

- **공통 자체 도안**은 프로젝트 승인본과 조명 적용 전의 픽셀을 비교한다. 바닐라나 Create JAR을 일치 기준으로 삼지 않는다. 원본 ID로 치환한 부위, 위치가 밀린 결이나 바뀐 반사광은 좌표를 기록한다.
- **직접 연결하는 재질**은 지정된 리소스 ID, UV, 방향과 결 밀도를 확인한다. 수종별 판자는 모델의 해당 UV가 같은지, 물은 원본 스프라이트와 색조 경로가 유지되는지 확인한다. 이 경우에만 `--jar`를 이용한 원본 대조가 알맞고, 실제로 동일한 좌표가 노출되어 있을 때만 비교한다.
- **새 도안**은 재질별 RGB 출처와 추가색 사유, 기능과 형태의 가독성을 검사한다. [픽셀 결함과 교정](anti-patterns.md)을 적용한다. 팔레트가 같아도 용도, 결 방향과 명암 비중은 달라질 수 있다.

### 공통 부품을 합친 면 검사

다음은 [벌통의 공통 레이어](../../../../art/References/README.md#공통으로-재사용할-자체-도안)를 쓰는 예다. 공용 재질은 References/common에서, 벌통 전용 홈은 Designs에서 읽는다. `--layer`는 기준 이미지 위에 **지정 순서로** 정적인 투명 레이어를 메모리에서 겹친다. 승인 폴더의 내보내기 스크립트는 실행하지 않는다.

```powershell
$design = 'art/Designs/mechanical_beehive'
$parts = "art/References/common"
python -B "$tools/compare_states.py" "$parts/rim.png" "$draft/bottom.png" --layer "$parts/collar.png" --layer "$parts/pipe.png" --identical
python -B "$tools/compare_states.py" "$parts/wood/wall.png" "$draft/back.png" --layer "$parts/rim.png" --identical
python -B "$tools/compare_states.py" "$parts/wood/top.png" "$draft/top_0.png" --layer "$parts/rim.png" --layer "$design/overlays/grooves.png" --identical
```

- 금속 띠만 검사할 때는 `rim.png`를 첫 인수로 두고 `--allow '2,2,13,13'`으로 중앙만 허용한다. 바깥 112칸을 모든 면에서 확인한다. 공용 띠의 모서리를 제외하고 위·아래·왼쪽·오른쪽 각 12쌍에서 바깥 픽셀이 안쪽보다 어두운지 확인한다. 위·아래는 같은 x에서 y=0과 1, 15와 14를 비교한다. 왼쪽·오른쪽은 같은 y에서 x=0과 1, 15와 14를 비교한다. 밝기가 같거나 뒤집힌 쌍은 변과 좌표를 기록한다.
- 기능부가 있는 면은 같은 방향과 상태의 승인된 완성 면으로 비교한다. 또는 유지할 바탕과 띠 위에 검토 중인 기능부 레이어를 더한다. 이때 **기능부 자체가 허용 구역을 넘어가지 않았는지** 별도로 검사한다. 투명한 구멍에 드러나는 나뭇결까지 본다.
- 승인 레이어가 없는 환경에서는 동일 버전으로 확인된 프로젝트 완성 면을 비교하고 레이어 출처는 `UNVERIFIED`로 남긴다. 시안 자체를 비교 기준으로 재사용하지 않는다.

## 2. 형식과 상태별 차이를 검사한다

정적 PNG는 [mc-asset으로 형식과 스타일](mc-asset.md)을 확인한다. 아래 예시는 벌통의 16×16 규격과 상태별 변경 영역을 추가로 검사한다.

```powershell
python -B "$tools/validate_texture.py" "$draft/front_off_0.png" --kind block --json
python -B "$tools/compare_states.py" "$draft/front_off_0.png" "$draft/front_off_1.png" --allow '5,11,10,12' --require-change
python -B "$tools/compare_states.py" "$draft/front_off_1.png" "$draft/front_off_2.png" --allow '5,11,10,12' --allow '9,13,9,13' --require-change
python -B "$tools/compare_states.py" "$draft/top_0.png" "$draft/top_1.png" --allow '3,11,12,12' --require-change
```

| 도구 | 해석 |
| --- | --- |
| `analyze_palette.py` | 완전 투명은 제외한 RGB별 수와 밝기, 알파 분포, 보이는 폭·높이와 사방 여백을 본다. `--region`을 주면 여백은 그 영역 기준이다. |
| `validate_texture.py` | 정적 16×16, 비어 있지 않은 그림을 검사한다. 모든 유형에서 완전 투명 픽셀과 여백 0칸을 허용한다. 반투명 픽셀은 `--allow-alpha`를 지정할 때만 허용한다. |
| 색 수 | 14색 초과는 기본 경고다. `--max-colors N`은 명시한 상한을 초과하면 실패한다. 승인본이나 여러 레이어를 합친 면의 경고는 [색의 역할](palettes.md)로 해석한다. |
| `compare_states.py` | 기본 입력은 정적 16×16 두 장이다. `--allow`는 양 끝 포함, 반복하면 합집합이다. 양쪽이 완전히 투명할 때만 숨은 RGB 차이를 무시한다. 알파 변화는 검사한다. |
| 변경 요구 | `--identical`은 차이가 없어야 한다. `--require-change`는 각 쌍에 보이는 변화가 있어야 한다. `--allow`가 없으면 일반 비교는 모든 변화를 허용하며 `--jar` 또는 `--layer` 기준은 완전 일치를 요구한다. |
| 시트 | `--sheet`는 16×16 세로 시트를 프레임별로 처리한다. 재생 설정과 첫 프레임 이후의 변경도 [애니메이션 절차](animation.md)로 확인한다. |

세 검사 도구는 `--json`을 지원한다. 종료 코드 0은 해당 검사 통과, 1은 기준 위반, 2는 입력·경로 오류다. 특정 픽셀이 반드시 나타나야 할 때는 `changed` 목록과 실제 색을 본다. 예컨대 창 안에서 다른 픽셀 하나만 바뀌어도 `--require-change`는 통과하므로 만충 시 방울도 직접 확인한다.

시안 제작 중에는 필요에 따라 `--diff "$draft/diff.png"`로 새 차이 지도를 남길 수 있다. 투명은 동일, 녹색은 허용된 변화, 빨강은 위반이다.

## 3. 플레이어가 보는 모습으로 판정한다

- **블록**은 1배, 확대, 전개도와 두 사선에서 본다. 반복 재질은 3×3 벽, 기계는 네 개 밀착 장면에서 흑백으로도 상태를 구별한다. [블록 미리보기](block-texture.md)와 실제 모델의 요소 경계·UV는 따로 확인한다.
- **아이템**은 밝은 슬롯과 어두운 슬롯에서 윤곽이 의도치 않게 잘렸는지, 안쪽 빈칸과 상태별 차이가 유지되는지 본다. 가장자리에 닿는 것만으로는 결함으로 판정하지 않는다.
- **보고**는 확인한 범위에서 `PASS`, 고칠 결함이 있으면 `REVISE`, 필요한 근거가 부족하면 `UNVERIFIED`로 시작한다. 문제마다 파일·면·프레임·좌표, 기대와 실제, 최소 수정안을 적는다. 픽셀, 미리보기, 모델, 인게임 결과를 나눠 보고한다.
