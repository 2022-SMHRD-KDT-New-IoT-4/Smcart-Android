"""실제 Gradle XML 결과를 읽어 검증 수치와 남은 경고를 기록합니다."""
from pathlib import Path
import json,hashlib,xml.etree.ElementTree as ET
from datetime import datetime,timezone
root=Path(__file__).resolve().parents[1];out=root/'evidence';out.mkdir(exist_ok=True)
def results(path):
 rows=[]
 for file in sorted(root.glob(path)):
  suite=ET.parse(file).getroot()
  rows.append({'suite':suite.get('name'),'tests':int(suite.get('tests',0)),'failures':int(suite.get('failures',0)),'errors':int(suite.get('errors',0)),'skipped':int(suite.get('skipped',0))})
 assert rows,'테스트 XML이 없습니다.'
 assert all(r['failures']==0 and r['errors']==0 and r['skipped']==0 for r in rows),rows
 return {'tests':sum(r['tests']for r in rows),'suites':rows,'passed':True}
unit=results('app/build/test-results/testDebugUnitTest/TEST-*.xml')
device=results('app/build/outputs/androidTest-results/connected/**/*.xml')
lint=ET.parse(root/'app/build/reports/lint-results-debug.xml').getroot();issues=list(lint.findall('issue'))
errors=[i for i in issues if i.get('severity')in('Error','Fatal')];warnings=[i for i in issues if i.get('severity')=='Warning'];assert not errors
counts={}
for issue in warnings:counts[issue.get('id')]=counts.get(issue.get('id'),0)+1
apk=root/'app/build/outputs/apk/debug/app-debug.apk';release=root/'app/build/outputs/apk/release/app-release-unsigned.apk'
assert apk.exists()and release.exists()
release_config=(root/'app/build/generated/source/buildConfig/release/com/example/smcart/BuildConfig.java').read_text('utf-8');assert 'DEMO_MODE = false' in release_config
report={'checked_at':datetime.now(timezone.utc).isoformat(),'baseline_commit':'bb4aba1094f9e8ef3d7bc8de3b5d61e5927f1279','baseline_build':'JDK 21 + Gradle 7.5 assembleDebug failed: Unsupported class file major version 65','environment':{'os':'Windows','jdk':'21.0.13','compile_sdk':35,'target_sdk':35,'emulator':'Pixel_8 API 37 Android 17 x86_64','gradle':'8.13','agp':'8.13.2','kotlin':'2.2.21'},'unit':unit,'instrumentation':device,'lint':{'errors':len(errors),'warnings':len(warnings),'warning_categories':counts},'debug_apk_sha256':hashlib.sha256(apk.read_bytes()).hexdigest(),'unsigned_release_apk_sha256':hashlib.sha256(release.read_bytes()).hexdigest(),'release_demo_disabled':True,'unverified':['실제 운영 백엔드와 인증 프로토콜','실물 QR 모듈과 카메라 스캔·권한 거부','실결제와 서버 장바구니 변경','다른 Android 버전·제조사 실기기','릴리스 서명 및 스토어 배포'],'scope':'settings.gradle의 app 모듈. app2/appcopy/copyy는 보존한 비활성 과거 복사본.'}
(out/'validation-2026-12-02.json').write_text(json.dumps(report,ensure_ascii=False,indent=2),'utf-8')
print(json.dumps({'unit':unit['tests'],'device':device['tests'],'lint_errors':0,'lint_warnings':len(warnings)}))
