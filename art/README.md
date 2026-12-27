# Create: Apiculture 아트

새 블록을 그릴 때는 [형태와 재질 기준](References/README.md)을 먼저 확인한다. 기존 블록을 수정할 때는 해당 블록의 공개 도안과 게임에 적용된 면을 함께 비교한다.

| 폴더 | 용도 | Git 공개 범위 |
| --- | --- | --- |
| [References](References/README.md) | 여러 블록이 공유하는 도안 | 전체 |
| [Designs](Designs/) | 블록과 아이템별로 선정한 현재 도안 | 전체 |
| [Drafts](Drafts/README.md) | 버전별 시안, 미리보기와 검수 기록 | 이 폴더의 README만 |
| [Approved](Approved/README.md) | 검수를 통과한 채택본의 버전별 보관 | 이 폴더의 README만 |

## 공개 도안

- [기계식 벌통](Designs/mechanical_beehive/README.md) — 통풍 표시, 꿀창, 벌집틀 손잡이와 면별 합성 순서
- [벌집틀](Designs/bee_frame/README.md) — 손잡이와 가로살 하나가 있는 아이템 텍스처
- [벌 포획틀](Designs/bee_catcher/README.md) — 망문과 황동 잠금쇠의 위치로 구분하는 열림·닫힘 도안
- [공동 급수대](Designs/watering_station/README.md) — 부유식 고리, 수위별 공용 모델 5개와 안산암 합금 꺾쇠

## 작업 순서

1. [제작 지침](../.agents/skills/create-apiculture-pixel-art/SKILL.md)을 참고해 Drafts에 새 버전을 만들고 검수한다.
2. 채택한 버전은 Approved에 보관한다. 시안과 채택본은 로컬에만 남으므로 새로 복제한 저장소에서는 Designs를 기준으로 삼는다.
3. 공개할 때는 재사용에 필요한 도안과 설명을 `Designs/<asset>/`에 갱신한다. 공통 부품은 References에서 연결한다. 게임에서 직접 사용하는 모델과 텍스처는 복제하지 않고 모드 리소스에 링크한다.
4. 게임 반영은 별도로 진행한다. 모드에 들어가는 리소스는 [src/main/resources](../src/main/resources/)에서 관리한다.
