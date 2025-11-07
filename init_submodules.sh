#!/bin/bash
set -e

cd "$(dirname "$0")"

echo "正在初始化 git 子模块..."

# 初始化所有子模块
git submodule update --init --recursive

echo "子模块初始化完成！"
echo ""
echo "检查子模块状态："
ls -la submodules/

