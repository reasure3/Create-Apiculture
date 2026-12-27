# 상태와 애니메이션

## 무엇이 바뀌는지 구분한다

- **상태**는 플레이에 따라 선택된다. 꿀 수위, 장착 수, 통풍 켜짐 여부는 각각 따로 바꿀 수 있어야 한다. 수위 세 단계를 시간에 따라 계속 재생하면 실제 저장량을 읽을 수 없다.
- **프레임**은 같은 상태에서 시간에 따라 바뀐다. 통풍이 켜진 동안 표시만 움직인다. 공통 바탕과 광원은 고정하고 표시 안의 밝은 덩어리를 이동한다. 마지막에서 처음으로 돌아갈 때 속도와 밝기가 튀는지 본다.
- **모델 동작**은 실제 축이나 날개 등 별개 부품의 움직임이다. 모델에서 회전하는 부품이 있으면 정지 외장과 따로 확인한다.

## Java Edition의 16×16 세로 시트

프레임 0을 맨 위에 놓는다. 네 장이면 PNG는 16×64가 된다. [모델 UV](block-texture.md)는 한 프레임인 16×16을 기준으로 한다. 같은 폴더에 `front_on_0.png`와 `front_on_0.png.mcmeta`처럼 짝을 둔다. 다음은 매 프레임을 4틱씩 순서대로 재생하는 예다.

```json
{
  "animation": {
    "frametime": 4,
    "interpolate": false
  }
}
```

`frames`를 생략하면 위에서부터 읽는다. 순서나 유지 시간을 바꿀 때는 `"frames": [0, 1, {"index": 2, "time": 6}, 1]`처럼 지정한다. `time`이 없으면 `frametime`을 따르고, 기본값은 1틱이다. 선명한 표시판은 보간을 끈다. 참조하는 게임 유체의 재생 설정은 유지한다.

## 물리적인 프레임과 재생 설정을 따로 검사한다

[mc-asset](mc-asset.md)으로 프레임 간 변화와 루프 경계, 프레임별 스타일을 확인한다. 아래 Python 명령으로 16×16 규격과 재생 순서, 허용 영역을 대조한다.

```powershell
$sheet = "$draft/front_on_0.png"
npx --yes mc-asset@0.8.0 animate validate "$sheet" --mcmeta "$sheet.mcmeta" --deltas --json
npx --yes mc-asset@0.8.0 style lint "$sheet" --mcmeta "$sheet.mcmeta" --category block --json
python -B "$tools/validate_texture.py" "$sheet" --mcmeta --json
python -B "$tools/compare_states.py" "$draft/front_off_0.png" "$draft/front_on_0.png" --sheet --allow '5,3,10,5' --require-change --json
python -B "$tools/compare_states.py" "$draft/front_on_1.png" "$draft/front_on_2.png" --sheet --allow '5,11,10,12' --allow '9,13,9,13' --require-change
```

- `--mcmeta`는 로컬 PNG의 모든 프레임을 검사하고 옆의 메타데이터에서 순서, 프레임별 틱, 한 주기의 틱 수와 보간 여부를 보고한다. 위의 4장 기본 예라면 `order=[0,1,2,3]`, `cycle_ticks=16`, 20 TPS에서 0.8초다. 결과를 [해당 자산의 지시](../../../../art/References/README.md)와 대조한다. 유효한 숫자라도 의도와 다를 수 있다.
- `compare_states.py --sheet`는 정지 면을 모든 프레임과 비교하거나 같은 길이의 두 시트를 **저장 순서**로 짝짓는다. 시간순 비교가 필요하면 양쪽 `order`와 `ticks`부터 맞는지 확인한다. 결과 좌표는 0부터 시작하는 `[프레임,x,y]`다.
- 실제 속도로 두 주기 이상 살피고 각 프레임을 정지해 꿀 수위와 켜짐 상태를 읽는다. `--require-change`는 각 쌍의 차이만 확인하므로 ON 프레임끼리 움직이는지도 본다.
- 원본 `minecraft:block/water_still`은 이 프로젝트의 1.21.1에서 16×512, 32프레임이다. `analyze_palette.py --sheet`로 픽셀을 살펴볼 수 있다. 생물군계 색조와 실제 게임 내 움직임의 검증은 별개다.
