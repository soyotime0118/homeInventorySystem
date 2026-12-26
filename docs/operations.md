# 운영 방법

## 설치와 업데이트

```sh
./scripts/install-service.sh
```

- 로그인하면 자동으로 시작하고, 종료되면 다시 시작한다.
- 주소: `http://localhost:8080`, 같은 와이파이의 폰에서는 `http://<컴퓨터 이름>.local:8080`
- 설치 위치: `~/home-inventory` (로그는 `logs/app.log`)
- DB: `~/homedb.mv.db`

**로그인 기능이 없으므로 같은 네트워크의 누구나 조회·수정할 수 있다.** 공유기에서 포트를 외부로 열지 않는다.

컴퓨터가 잠자기 상태이면 폰에서 접속할 수 없다.

## 중지와 제거

```sh
launchctl bootout gui/$(id -u)/com.mason.home-inventory
rm ~/Library/LaunchAgents/com.mason.home-inventory.plist
```

데이터와 백업은 남는다.

## 백업

하루 한 번 `~/home-inventory/backups/homedb-날짜.zip` 을 만들고 최근 14개를 남긴다.

같은 디스크에 저장되므로 디스크 고장에는 대비되지 않는다. 외장 디스크나 동기화 폴더에 저장하려면:

```sh
BACKUP_DIR=/원하는/경로 ./scripts/install-service.sh
```

## 복원

```sh
launchctl bootout gui/$(id -u)/com.mason.home-inventory
mv ~/homedb.mv.db ~/homedb.mv.db.old
unzip ~/home-inventory/backups/homedb-날짜.zip -d ~
launchctl bootstrap gui/$(id -u) ~/Library/LaunchAgents/com.mason.home-inventory.plist
```
