# Galaxy DIAG

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

Galaxy DIAG는 삼성 Galaxy에서 모뎀 측정용 연결을 준비하는 root 앱입니다. 앱을 열면 DIAG 권한 요청을 전송하고 모뎀(MPSS) 연결 상태를 확인하며, 준비가 끝나면 **NSG 열기**로 Network Signal Guru(NSG)를 바로 실행할 수 있습니다.

## 지원 환경

- Android 17(API 37) 이상이 설치된 호환 삼성 Galaxy(`minSdk = 37`, `targetSdk = 37`)
- KernelSU 등 정상 동작하는 root 환경
- 측정용 Network Signal Guru(별도 설치)

미지원 기기에서는 지원하지 않는 기기라는 안내가 표시되며, One UI 버전을 읽지 못한 경우 **다시 확인**을 탭할 수 있습니다. 동일 모델이라도 OS·모뎀 업데이트에 따라 동작이 달라질 수 있습니다.

## 설치 및 사용 방법

1. [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) 또는 [Releases](https://github.com/OneUI-Mods/galaxy-diag/releases)에서 서명된 릴리스 APK를 설치합니다.
2. KernelSU 등 root 관리 앱에서 **Galaxy DIAG에 root 권한을 허용**합니다(`su`를 숨기는 환경이면 최초 실행 전에 허용하세요).
3. Galaxy DIAG를 엽니다. 연결 준비에 10초 이상 걸릴 수 있습니다.
4. 연결 카드에 **측정 준비 완료**가 표시되면 **NSG 열기**를 탭합니다.

하단의 **상태 확인**으로 연결 상태를 점검할 수 있으며, 일부만 연결된 경우 **다시 적용**을 탭하세요.

## 부팅 시 자동 적용 및 해제

**부팅 시 자동 적용**은 기본 활성화되어 있으며, 기기 부팅 또는 앱 업데이트 후 1회 DIAG 권한을 적용하고 실패 시 최대 2회 재시도합니다. 사용자가 끈 설정은 유지됩니다.

**DIAG 권한 해제 → 해제**를 탭하면 자동 적용이 꺼지고 연결 해제를 요청합니다. **자동 적용이 꺼져 있어도 Galaxy DIAG를 열면 DIAG 권한이 다시 적용되므로** 해제 상태를 유지하려면 다음 측정 전까지 앱을 열지 마세요.

## 화면, 외관 및 지원 언어

Material 3 기반의 시스템 기본/라이트/다크 테마와 **Material You** 다이나믹 컬러, 전체 화면 **오픈소스 라이선스**(검색·복사 지원)를 제공합니다.

### 지원 언어

앱은 아래 10개 언어를 모두 지원합니다. Android 13 이상에서는 OS 기본 **앱 언어** 설정(설정 → 애플리케이션 → Galaxy DIAG → 언어)으로 앱 언어를 별도 지정할 수 있습니다.

- 영어 (`en`)
- 일본어 (`ja`)
- 한국어 (`ko`)
- 중국어 간체 (`zh-CN`)
- 중국어 번체 (`zh-TW`)
- 러시아어 (`ru`)
- 포르투갈어(브라질) (`pt-BR`)
- 인도네시아어 (`id`)
- 튀르키예어 (`tr`)
- 스페인어 (`es`)

## 배터리, 개인정보 및 APK 최적화

상주 서비스나 주기적 모니터링, 자체 네트워크 통신이 없으며 root 보조 프로세스는 작업 중에만 실행된 뒤 즉시 종료됩니다. 릴리스 APK는 R8 축소, 불필요한 메타데이터 제외, 지원 10개 로케일 필터링, V2/V3 서명으로 경량화했습니다.

## 라이선스 및 관련 문서

Galaxy DIAG는 [MIT 라이선스](../LICENSE)로 공개됩니다. 문제 제보는 [Issues](https://github.com/OneUI-Mods/galaxy-diag/issues)를 이용해 주세요. 삼성 공식 앱이 아닙니다.

- [개발자 가이드(개발·서명·검증)](DEVELOPMENT.md)
- [펌웨어 비교를 통한 DIAG 동작 분석](qualcomm-diag-firmware-comparison.md)
- [빌드 환경](build-environment.md)

[OneUI Mods 앱 목록](https://github.com/OneUI-Mods)

## 개발 후원하기

이 프로젝트가 도움이 되었다면 [GitHub Sponsors](https://github.com/sponsors/ryuya0124)를 통해 개발을 후원해 주세요.

[![개발 후원하기](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
