#!/usr/bin/env bash
set -euo pipefail

PNG_PATH="artifacts/emulator_screenshot.png"
DEFAULT_COMMIT_MESSAGE="Update emulator screenshot asset"
DEFAULT_REMOTE="origin"
DEFAULT_BRANCH=""
DEFAULT_BASE_BRANCH="main"

usage() {
  cat <<'EOF'
사용법: publish_png_only.sh [옵션]

PNG 자산만 커밋하고 지정된 원격/브랜치로 푸시합니다.

옵션:
  -r, --remote <이름>        푸시할 원격 이름 (기본: origin)
  -b, --branch <브랜치명>    커밋을 올릴 대상 브랜치. 존재하지 않으면 생성합니다.
  -B, --base <브랜치명>      새 브랜치를 생성할 때 기준이 되는 베이스 브랜치 (기본: main)
  -m, --message <메시지>     커밋 메시지 (기본: "Update emulator screenshot asset")
  -h, --help                 이 도움말을 표시하고 종료합니다.

예시:
  ./scripts/publish_png_only.sh -b screenshot/update-2024-05-01
  ./scripts/publish_png_only.sh -b feature/png-refresh -B develop -m "Refresh screenshot"
EOF
}

if [ ! -f "$PNG_PATH" ]; then
  echo "오류: $PNG_PATH 파일을 찾을 수 없습니다." >&2
  exit 1
fi

REMOTE=$DEFAULT_REMOTE
TARGET_BRANCH=$DEFAULT_BRANCH
BASE_BRANCH=$DEFAULT_BASE_BRANCH
COMMIT_MESSAGE=$DEFAULT_COMMIT_MESSAGE

while [[ $# -gt 0 ]]; do
  case "$1" in
    -r|--remote)
      REMOTE=$2
      shift 2
      ;;
    -b|--branch)
      TARGET_BRANCH=$2
      shift 2
      ;;
    -B|--base)
      BASE_BRANCH=$2
      shift 2
      ;;
    -m|--message)
      COMMIT_MESSAGE=$2
      shift 2
      ;;
    -h|--help)
      usage
      exit 0
      ;;
    *)
      echo "알 수 없는 인자: $1" >&2
      usage >&2
      exit 1
      ;;
  esac
done

if ! git rev-parse --git-dir >/dev/null 2>&1; then
  echo "오류: Git 저장소가 아닙니다." >&2
  exit 1
fi

if ! git remote get-url "$REMOTE" >/dev/null 2>&1; then
  cat <<MSG >&2
오류: '$REMOTE' 원격 저장소를 찾을 수 없습니다.
먼저 다음 명령으로 GitHub 원격을 등록하세요.
  git remote add $REMOTE <github_repository_url>
MSG
  exit 1
fi

# PNG 외 다른 변경 사항이 있는지 확인합니다.
OTHER_CHANGES=$(git status --short | awk '$2 != "artifacts/emulator_screenshot.png"')
if [ -n "$OTHER_CHANGES" ]; then
  cat <<MSG >&2
오류: PNG 파일 외에 변경된 파일이 감지되었습니다.
다음 파일을 먼저 커밋하거나 되돌린 뒤 다시 시도하세요.

$OTHER_CHANGES
MSG
  exit 1
fi

if [ -n "$TARGET_BRANCH" ]; then
  CURRENT_BRANCH=$(git symbolic-ref --short HEAD)
  if git rev-parse --verify "$TARGET_BRANCH" >/dev/null 2>&1; then
    if [ "$CURRENT_BRANCH" != "$TARGET_BRANCH" ]; then
      echo "기존 브랜치 '$TARGET_BRANCH'로 전환합니다."
      git switch "$TARGET_BRANCH"
    fi
  else
    echo "새 브랜치 '$TARGET_BRANCH'를 '$BASE_BRANCH' 기준으로 생성합니다."
    git fetch "$REMOTE" "$BASE_BRANCH":"refs/tmp/base-branch" >/dev/null 2>&1 || true
    if git show-ref --verify --quiet "refs/tmp/base-branch"; then
      git switch -c "$TARGET_BRANCH" "refs/tmp/base-branch"
      git update-ref -d "refs/tmp/base-branch"
    elif git rev-parse --verify "$BASE_BRANCH" >/dev/null 2>&1; then
      git switch -c "$TARGET_BRANCH" "$BASE_BRANCH"
    else
      cat <<MSG >&2
오류: 기준 브랜치 '$BASE_BRANCH'를 찾을 수 없습니다.
다음 중 하나를 먼저 수행하세요.
  1) git fetch $REMOTE $BASE_BRANCH
  2) 스크립트 실행 시 --base <존재하는-브랜치> 옵션을 지정하세요.
MSG
      exit 1
    fi
  fi
fi

echo "PNG 자산을 스테이징합니다: $PNG_PATH"
git add "$PNG_PATH"

if git diff --cached --quiet "$PNG_PATH"; then
  echo "변경 사항이 없습니다. 푸시를 건너뜁니다."
  exit 0
fi

if git status --short --cached | grep -q "^M"; then
  echo "PNG 변경 사항을 커밋합니다."
else
  echo "PNG 파일을 새로 추가합니다."
fi

git commit -m "$COMMIT_MESSAGE"

CURRENT_BRANCH=$(git symbolic-ref --short HEAD)
PUSH_BRANCH=${TARGET_BRANCH:-$CURRENT_BRANCH}

echo "원격 '$REMOTE'의 브랜치 '$PUSH_BRANCH'로 푸시합니다."
if ! git push "$REMOTE" "$CURRENT_BRANCH":"$PUSH_BRANCH"; then
  cat <<MSG >&2
오류: 푸시에 실패했습니다. GitHub 자격 증명(PAT 혹은 SSH 키)이 필요할 수 있습니다.
다음 명령으로 자격 증명을 확인하세요.
  git remote -v
  git config credential.helper
필요하다면 'git push' 명령을 직접 실행해 오류 메시지를 확인하세요.
MSG
  exit 1
fi
