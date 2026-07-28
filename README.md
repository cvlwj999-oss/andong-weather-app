# 현장 체감온도 지도 (Field Apparent Temperature Map)

건설현장 및 야외 작업자를 위한 체감온도 확인 및 위험 알림 앱입니다.

## 기능 요약
- Open-Meteo API를 통한 체감온도, 기온, 습도, 풍속 실시간 확인
- OpenStreetMap(osmdroid) 기반 지도에 다중 위치 표시
- 위험단계별(주의, 경고, 위험, 매우 위험) 색상 및 경고 알림
- WorkManager를 이용한 백그라운드 매시간 자동 확인 및 푸시 알림
- Room Database를 활용한 등록 위치 및 알림 이력 오프라인 저장

## APK 빌드 및 설치 방법
1. 프로젝트 다운로드 후 Android Studio 설치
2. Android Studio에서 프로젝트 열기 (Open Project)
3. Gradle 동기화 완료 대기
4. 에뮬레이터 또는 휴대폰 연결 후 실행 버튼(▶) 클릭
5. Debug APK 생성: 상단 메뉴 `Build` -> `Build Bundle(s) / APK(s)` -> `Build APK(s)`
6. Release APK 생성: `Build` -> `Generate Signed Bundle / APK` 선택
7. 서명키(Keystore) 생성 및 정보 입력 후 서명된 APK 생성
8. 생성된 APK 파일을 휴대폰으로 전송
9. 휴대폰 설정에서 '출처를 알 수 없는 앱 설치' 허용 후 설치
10. 앱 실행 후 위치, 알림 권한 허용 및 배터리 최적화 예외 설정 필요
