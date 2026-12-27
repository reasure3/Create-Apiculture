---
name: create-apiculture-pixel-art
description: "Create: Apiculture 전용 Minecraft 픽셀 아트 스킬. 양봉 블록·아이템의 도안 제작, 수정, 아트 디렉션과 검수에 사용한다. 바닐라식 16×16 실루엣과 명암, Create 케이싱·배관·기계 부품, UV와 재질, 상태 표시와 애니메이션을 다룬다. 일반 모드 구현에는 적용하지 않는다."
---

# Create: Apiculture 픽셀 아트

[프로젝트 아트 기준](../../../art/References/README.md)이 있으면 먼저 읽는다. 사용자가 바꾸려는 부분과 **1배에서 플레이어가 알아봐야 할 기능**을 정한다. 텍스처 수정에서는 첫 시안의 치수와 기능 배치를 고정한다. 작동 방식은 구현 코드에서, 외형은 해당 자산의 최신 승인 자료에서 확인한다. 로컬 기획과 디자인 문서가 필요하면 [저장소 지침](../../../AGENTS.md#repository-wide-rules)의 열람 범위를 따른다. 자료가 없으면 제공된 파일로 진행하고 확인하지 못한 부분을 남긴다.

## 부위마다 비교 기준을 정한다

| 구분 | 제작과 검수 |
| --- | --- |
| 승인본 유지 | 지정된 프로젝트 도안과 같은 좌표를 비교한다. 사용자가 요청한 영역만 수정한다. |
| 원본 재질 연결 | 해당 버전의 리소스 ID와 UV로 연결한다. 해상도, 방향, 노출된 결, 색조와 애니메이션 경로를 확인한다. |
| 새 도안 | 참조할 재질과 색의 역할을 고르고 고유한 형태와 무늬를 그린다. 1배 가독성과 주변 블록과의 조화를 평가한다. |

**금속 띠, 구리 파이프 밑면, 벌통 바탕**을 쓸 때는 [프로젝트 공통 자체 도안](../../../art/References/README.md#공통으로-재사용할-자체-도안)을 우선한다. [공용 폴더](../../../art/References/common/)의 `rim.png`, `collar.png`와 `pipe.png`, `wood/wall.png`와 `wood/top.png`를 재사용한다. 이 부위에 바닐라나 Create의 픽셀·UV를 대입하지 않는다. 공용 레이어가 없으면 [기계식 벌통의 완성 면](../../../src/main/resources/assets/createapiculture/textures/block/mechanical_beehive/)에서 확인 가능한 범위만 비교한다.

수종별 원본 판자를 지정한 급수대에는 재질 ID와 UV 검사를 적용한다. 제3자 그림을 따라 그리거나 파일로 동봉하지 않는다.

## 작업별 참고

| 작업 | 읽을 자료 |
| --- | --- |
| 재질 기준과 배색 | [바닐라 재질](references/vanilla-style.md) · [Create 장치와 연결부](references/create-style.md) · [팔레트와 명암](references/palettes.md) |
| 면과 모서리, 반복 벽, 3D 미리보기 | [블록](references/block-texture.md) |
| 손에 드는 도구, 틀, 용기 | [아이템](references/item-texture.md) |
| 상태 전환, 움직이는 표시, 유체 | [시트와 재생 순서](references/animation.md) |
| 검수와 수정 | [픽셀 결함과 교정](references/anti-patterns.md) · [대조 명령과 판정](references/review-checklist.md) |

## 직접 그리는 순서

1. **형태**를 중간색 한 가지로 잡는다. 16×16 정수 격자에 직접 그린다. 큰 그림을 축소하거나 서로 다른 픽셀 크기를 섞지 않는다. 아이템은 바깥 윤곽과 안쪽 빈칸, 블록은 기능부의 위치와 크기를 먼저 읽는다.
2. **명암**은 재질마다 그림자와 밝은색을 하나씩 더해 본다. 아이템은 왼쪽 위에서 받는 빛에 따라 면을 나눈다. 블록에는 모서리와 접점의 짧은 명암을 남겨 게임 조명과 겹치지 않게 한다.
3. **재질**은 색 덩어리의 방향과 대비로 구별한다. 나뭇결과 금속 무늬는 같은 색이 두 픽셀씩 규칙적으로 반복되지 않도록 결을 따라 1–3픽셀 길이를 자연스럽게 섞는다. 좌우 대칭인 부품도 표면의 결까지 거울처럼 복제하지 않는다. 기능상 필요한 대칭과 연속된 긴 선은 유지한다. 한 점 반사광은 역할이 분명할 때만 쓴다. 직접 그린 부분과 합성 결과의 색 수를 따로 본다.
4. **상태**는 공통 바탕에서 한 변수씩 바꾼다. 1배와 최근접 8배 이상, 흑백과 실제 배치에서 확인한다. 판정 전 두 검수 문서를 적용한다.

## 시안 제작과 검수

[아트 작업 절차](../../../art/AGENTS.md)에 따라 유지할 형태, 바꿀 좌표, 부위별 대조 기준과 비교 장면을 정한다. 검수만 요청받으면 기존 파일을 변경하지 않고 결과를 보고한다.

1. [새 시안](../../../art/Drafts/README.md)에 도안 또는 모델과 재질 명세, 색상 출처와 상태별 미리보기를 남긴다.
2. 실제 파일과 미리보기를 기준 자료와 대조한다. 직접 그린 결의 반복과 좌우 대칭을 살피고 금속 띠는 네 변의 안팎 명암을 [검수 절차](references/review-checklist.md)에 따라 확인한다. 수정한 부분은 다시 검사하고 결과와 미확인 항목을 시안의 `review.md`에 기록한다.
3. 시안만 요청받으면 여기서 마친다. 최종본을 요청받으면 검수를 통과한 시안 중 채택한 버전만 [Approved](../../../art/Approved/README.md)에 복사한다. 게임 반영은 별도 작업이다.

## 로컬 도구

저장소 루트의 PowerShell에서 [mc-asset 사용 가이드](references/mc-asset.md)에 따라 일반 PNG 분석, 스타일 검수, 애니메이션 검사와 단일 미리보기를 진행한다. Node.js 22 이상과 npm의 npx를 사용한다. 패키지를 프로젝트에 설치하거나 전역 등록할 필요는 없다.

16×16 규격, JAR 재질, 승인 레이어, 변경 허용 영역과 프로젝트 전용 비교 장면에는 Python 3.10 이상과 Pillow를 사용한다. `python`이 실행되지 않으면 Pillow가 있는 Python 실행 파일을 지정한다. `$draft`는 시안 폴더로 바꾸고 `$clientJar`와 `$createJar`는 필요할 때 [프로젝트 버전](../../../gradle.properties)에 맞는 로컬 파일로 지정한다.

```powershell
$tools = '.agents/skills/create-apiculture-pixel-art/scripts'
$draft = 'art/Drafts/<asset>/vNN'
npx --yes mc-asset@0.8.0 analyze "$draft/front.png" --json
python -B "$tools/validate_texture.py" "$draft/front.png" --kind block
```

미리보기와 차이 지도는 시안 폴더의 새 경로에 만든다. 도구 변경 시 `python -B .agents/skills/create-apiculture-pixel-art/tests/test_tools.py -v`로 검증한다.

## 출처 및 라이선스

이 스킬은 [smile-minecraft/mc-asset](https://github.com/smile-minecraft/mc-asset)을 바탕으로 Create: Apiculture의 도안 제작과 검수 절차에 맞게 수정했다. 원본의 저작권 고지와 허가 조건은 [MIT 라이선스](LICENSE)에 수록했다.

## Attribution and License

This skill was adapted from [smile-minecraft/mc-asset](https://github.com/smile-minecraft/mc-asset) and modified to fit the pixel art creation and review process for Create: Apiculture. The [MIT license](LICENSE) includes the original copyright and permission notices.
