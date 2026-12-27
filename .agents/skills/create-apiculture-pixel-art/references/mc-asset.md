# mc-asset으로 시안 검수하기

[mc-asset](https://github.com/smile-minecraft/mc-asset) 0.8.0을 사용한다. 저장소 루트에서 [시작 문서](../SKILL.md)의 `$draft`와 `$tools`를 먼저 설정한다. 첫 실행 시 npm이 패키지를 내려받아 캐시한다. Windows에서 PowerShell이 `npx.ps1`을 차단하면 `npx.cmd`를 쓴다.

첫 실행 때는 npm 캐시 충돌을 피하도록 명령을 하나씩 실행한다.

## 정적 PNG

대상에 맞는 명령을 고른다. 색상과 알파 분포는 `analyze`, Minecraft 형식 검사는 `validate`, 광원과 명암은 `style lint`로 확인한다. 아이템이면 `$kind`를 `item`으로 바꾼다.

```powershell
$png = "$draft/front.png"
$kind = 'block'
npx --yes mc-asset@0.8.0 analyze "$png" --json
npx --yes mc-asset@0.8.0 validate "$png" --profile "minecraft:$kind" --json
npx --yes mc-asset@0.8.0 style lint "$png" --category $kind --json
python -B "$tools/validate_texture.py" "$png" --kind $kind --json
```

- 종료 코드가 0이어도 `style lint`의 `result.findings`에 경고가 있을 수 있다. 지적된 명암이나 광원을 1배와 확대 장면에서 확인한다. 공용 부품이나 합성된 면은 승인본과 비교한 뒤 수정 여부를 정한다.
- Minecraft 프로필만으로는 16×16을 보장하지 않는다. 크기, 빈 프레임, 부분 알파는 Python으로 검사한다. 투명 픽셀과 가장자리에 닿는 윤곽은 허용한다.
- JAR 내부 재질, 영역별 밝기와 여백은 [팔레트 분석](palettes.md), 변경 허용 좌표와 레이어 합성은 [상태 대조](review-checklist.md), 프레임과 재생 설정은 [애니메이션 검사](animation.md)를 따른다.
- 실행 오류와 시안 결함을 구분한다. 도구를 실행할 수 없으면 가능한 검사를 계속하고 확인하지 못한 항목과 이유를 남긴다.

## 제작 중 미리보기

시안 폴더의 새 경로에만 출력한다. 읽기 전용 검수에서는 기존 이미지를 사용한다.

```powershell
npx --yes mc-asset@0.8.0 preview "$draft/front.png" --scale 8 --output "$draft/front-8x.png"
npx --yes mc-asset@0.8.0 preview "$draft/empty.png" --context inventory --output "$draft/empty-slot.png"
```

여러 상태를 한 장에 놓거나 급수대 수면, 흑백, 두 사선을 함께 보려면 [블록](block-texture.md)과 [아이템](item-texture.md)의 `render_preview.py`를 사용한다.
