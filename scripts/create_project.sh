#!/bin/sh
# Creates a new Android project from this template in the current directory.
# The folder name becomes the project name.
# Usage: sh /path/to/BaseAndroid/scripts/create_project.sh [--package com.company.app]

set -eu

TEMPLATE_NAME="BaseAndroid"
TEMPLATE_PACKAGE="com.vutheanh.baseandroid"
TEMPLATE_SNAKE="base_android"
SCRIPT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd -P)
TEMPLATE_ROOT=$(CDPATH= cd -- "$SCRIPT_DIR/.." && pwd -P)
DESTINATION_ROOT=$(pwd -P)
PROJECT_NAME=$(basename "$DESTINATION_ROOT")
PACKAGE_NAME=""

fail() {
  printf 'Error: %s\n' "$1" >&2
  exit 1
}

while [ "$#" -gt 0 ]; do
  case "$1" in
    --package)
      [ "$#" -ge 2 ] || fail "Thiếu giá trị cho --package."
      PACKAGE_NAME=$2
      shift 2
      ;;
    *) fail "Tham số không hợp lệ: $1" ;;
  esac
done

case "$PROJECT_NAME" in
  ""|[0-9]*|*[!A-Za-z0-9_]*)
    fail "Tên thư mục project phải dùng chữ, số hoặc dấu gạch dưới và không được bắt đầu bằng số."
    ;;
esac

if [ -z "$PACKAGE_NAME" ]; then
  PACKAGE_NAME="com.vutheanh.$(printf '%s' "$PROJECT_NAME" | tr '[:upper:]' '[:lower:]' | tr -d '_')"
fi
printf '%s' "$PACKAGE_NAME" | grep -Eq '^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$' || \
  fail "Package không hợp lệ: $PACKAGE_NAME (ví dụ: com.company.app)."

if [ "$DESTINATION_ROOT" = "$TEMPLATE_ROOT" ]; then
  fail "Hãy chạy script từ thư mục project mới, không chạy ngay trong template."
fi

case "$DESTINATION_ROOT/" in
  "$TEMPLATE_ROOT"/*)
    fail "Thư mục project mới không được nằm bên trong template."
    ;;
esac

OLD_PACKAGE_PATH=$(printf '%s' "$TEMPLATE_PACKAGE" | tr . /)
NEW_PACKAGE_PATH=$(printf '%s' "$PACKAGE_NAME" | tr . /)

if [ ! -f "$TEMPLATE_ROOT/settings.gradle.kts" ] || \
   [ ! -d "$TEMPLATE_ROOT/app/src/main/java/$OLD_PACKAGE_PATH" ]; then
  fail "Không tìm thấy cấu trúc template tại $TEMPLATE_ROOT."
fi

command -v rsync >/dev/null 2>&1 || fail "Máy chưa có rsync."
command -v perl >/dev/null 2>&1 || fail "Máy chưa có perl."
command -v git >/dev/null 2>&1 || fail "Máy chưa có Git."

EXISTING_ENTRY=$(find "$DESTINATION_ROOT" -mindepth 1 -maxdepth 1 \
  ! -name '.git' \
  ! -name '.DS_Store' \
  -print -quit)

if [ -n "$EXISTING_ENTRY" ]; then
  if [ ! -f "$DESTINATION_ROOT/settings.gradle.kts" ] && [ ! -f "$DESTINATION_ROOT/settings.gradle" ]; then
    fail "Thư mục không rỗng và không chứa project Android ở cấp ngoài cùng. Dừng để tránh xóa nhầm dữ liệu."
  fi

  printf 'Removing the existing project from %s...\n' "$DESTINATION_ROOT"
  find "$DESTINATION_ROOT" -mindepth 1 -maxdepth 1 \
    ! -name '.git' \
    ! -name '.DS_Store' \
    -exec rm -rf {} +
fi

printf 'Creating %s (%s) from %s...\n' "$PROJECT_NAME" "$PACKAGE_NAME" "$TEMPLATE_ROOT"

rsync -a \
  --exclude '.git/' \
  --exclude '.gradle/' \
  --exclude '.idea/' \
  --exclude '.kotlin/' \
  --exclude 'build/' \
  --exclude '.DS_Store' \
  --exclude 'local.properties' \
  --exclude '.team-tools/.env' \
  --exclude '/scripts/' \
  "$TEMPLATE_ROOT/" "$DESTINATION_ROOT/"

# Starter profile: Splash -> tab bar. Sample screens are dropped; core, data and DI stay.
for sample in home postdetail settings; do
  rm -rf "$DESTINATION_ROOT/app/src/main/java/$OLD_PACKAGE_PATH/presentation/$sample"
done
rsync -a "$SCRIPT_DIR/starter/" "$DESTINATION_ROOT/"

# Exact, checked README edits: stop before renaming if the template text drifted.
README="$DESTINATION_ROOT/README.md"
for expected in \
  '- Per-app language (en/vi) through the platform API, with a Settings screen' \
  ' (see `PostDetailViewModel`)'; do
  grep -qF -- "$expected" "$README" || fail "README template drifted: $expected"
done
perl -0pi -e '
  s/\Q, with a Settings screen\E//;
  s/\Q (see `PostDetailViewModel`)\E//;
  s/(## Foundation\n\n)/$1- Starter: system splash, then a tab bar with placeholder tabs (`presentation\/main\/MainScreen.kt`)\n/;
' "$README"

# Move sources to the new package directory. A temporary name keeps this safe
# when the new package is nested inside the old one.
for source_set in main test androidTest; do
  java_root="$DESTINATION_ROOT/app/src/$source_set/java"
  [ -d "$java_root/$OLD_PACKAGE_PATH" ] || continue
  staging="$DESTINATION_ROOT/app/src/$source_set/.package-move"
  mv "$java_root/$OLD_PACKAGE_PATH" "$staging"
  find "$java_root" -depth -type d -empty -delete
  mkdir -p "$(dirname "$java_root/$NEW_PACKAGE_PATH")"
  mv "$staging" "$java_root/$NEW_PACKAGE_PATH"
done

# Room schema folders are named after the database class's package.
for schema_dir in "$DESTINATION_ROOT/app/schemas/$TEMPLATE_PACKAGE".*; do
  [ -d "$schema_dir" ] || continue
  mv "$schema_dir" "$DESTINATION_ROOT/app/schemas/$PACKAGE_NAME${schema_dir##*/"$TEMPLATE_PACKAGE"}"
done

OLD_APP_FILE="$DESTINATION_ROOT/app/src/main/java/$NEW_PACKAGE_PATH/${TEMPLATE_NAME}Application.kt"
if [ -f "$OLD_APP_FILE" ]; then
  mv "$OLD_APP_FILE" "$DESTINATION_ROOT/app/src/main/java/$NEW_PACKAGE_PATH/${PROJECT_NAME}Application.kt"
fi

# "GameEmu" -> "game_emu" for database, preference and keystore names.
PROJECT_SNAKE=$(printf '%s' "$PROJECT_NAME" | perl -pe 's/([a-z0-9])([A-Z])/$1_$2/g; $_ = lc')
# Agent skills: "baseandroid-architecture" -> "gameemu-architecture".
TEMPLATE_SKILL_PREFIX="baseandroid"
PROJECT_SKILL_PREFIX=$(printf '%s' "$PROJECT_NAME" | tr '[:upper:]' '[:lower:]' | tr '_' '-')

for skill_dir in "$DESTINATION_ROOT/.codex/skills/$TEMPLATE_SKILL_PREFIX-"*; do
  [ -d "$skill_dir" ] || continue
  skill_name=$(basename "$skill_dir")
  mv "$skill_dir" "$DESTINATION_ROOT/.codex/skills/$PROJECT_SKILL_PREFIX-${skill_name#"$TEMPLATE_SKILL_PREFIX-"}"
done

export TEMPLATE_NAME PROJECT_NAME TEMPLATE_PACKAGE PACKAGE_NAME TEMPLATE_SNAKE PROJECT_SNAKE \
  OLD_PACKAGE_PATH NEW_PACKAGE_PATH TEMPLATE_SKILL_PREFIX PROJECT_SKILL_PREFIX
find "$DESTINATION_ROOT" \
  -path "$DESTINATION_ROOT/.git" -prune -o \
  -type f \( \
    -name '*.kt' -o \
    -name '*.kts' -o \
    -name '*.xml' -o \
    -name '*.md' -o \
    -name '*.toml' -o \
    -name '*.json' -o \
    -name '*.yml' -o \
    -name '*.yaml' -o \
    -name '*.pro' -o \
    -name '*.properties' -o \
    -name '*.py' -o \
    -name '.gitignore' \
  \) -exec perl -pi -e '
    s/\Q$ENV{TEMPLATE_PACKAGE}\E/$ENV{PACKAGE_NAME}/g;
    s/\Q$ENV{OLD_PACKAGE_PATH}\E/$ENV{NEW_PACKAGE_PATH}/g;
    s/\b\Q$ENV{TEMPLATE_SKILL_PREFIX}\E-/$ENV{PROJECT_SKILL_PREFIX}-/g;
    s/\Q$ENV{TEMPLATE_NAME}\E(?!\.sh|JC)/$ENV{PROJECT_NAME}/g;
    s/\Q$ENV{TEMPLATE_SNAKE}\E/$ENV{PROJECT_SNAKE}/g;
  ' {} +

SDK_DIR=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Library/Android/sdk}}
if [ -d "$SDK_DIR" ] && [ ! -f "$DESTINATION_ROOT/local.properties" ]; then
  printf 'sdk.dir=%s\n' "$SDK_DIR" > "$DESTINATION_ROOT/local.properties"
fi

if ! git -C "$DESTINATION_ROOT" rev-parse --git-dir >/dev/null 2>&1; then
  git -C "$DESTINATION_ROOT" init --quiet
  git -C "$DESTINATION_ROOT" symbolic-ref HEAD refs/heads/main
fi

if ! git -C "$DESTINATION_ROOT" rev-parse --verify HEAD >/dev/null 2>&1; then
  git -C "$DESTINATION_ROOT" add --all
  if git -C "$DESTINATION_ROOT" config user.name >/dev/null 2>&1 && \
     git -C "$DESTINATION_ROOT" config user.email >/dev/null 2>&1; then
    git -C "$DESTINATION_ROOT" -c commit.gpgSign=false commit --quiet \
      --no-verify -m "Initial $PROJECT_NAME baseline"
  else
    git -C "$DESTINATION_ROOT" \
      -c user.name="Project Bootstrap" \
      -c user.email="bootstrap@localhost" \
      -c commit.gpgSign=false commit --quiet --no-verify \
      -m "Initial $PROJECT_NAME baseline"
  fi
fi

printf '\nCreated successfully.\n'
printf 'Project: %s\n' "$PROJECT_NAME"
printf 'Package / applicationId: %s\n' "$PACKAGE_NAME"
printf 'Git: ready with a baseline commit.\n'
printf 'Open: open -a "Android Studio" "%s"\n' "$DESTINATION_ROOT"
