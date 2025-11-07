#!/bin/bash
set -e

cd "$(dirname "$0")"

echo "正在检查并修复 nDPI 子模块..."
echo ""

# 方法1: 尝试使用 HTTPS（带重试）
if [ ! -d "submodules/nDPI/src/lib" ]; then
    echo "尝试方法 1: 使用 HTTPS 克隆（带重试）..."
    for i in {1..3}; do
        echo "第 $i 次尝试..."
        if git clone https://github.com/emanuele-f/nDPI.git submodules/nDPI 2>&1; then
            echo "✓ 克隆成功！"
            break
        else
            echo "✗ 克隆失败，等待 5 秒后重试..."
            sleep 5
            rm -rf submodules/nDPI
        fi
    done
fi

# 方法2: 如果 HTTPS 失败，尝试使用 SSH
if [ ! -d "submodules/nDPI/src/lib" ]; then
    echo ""
    echo "尝试方法 2: 使用 SSH 克隆..."
    if git clone git@github.com:emanuele-f/nDPI.git submodules/nDPI 2>&1; then
        echo "✓ SSH 克隆成功！"
    else
        echo "✗ SSH 克隆也失败"
    fi
fi

# 方法3: 如果都失败，提供手动下载提示
if [ ! -d "submodules/nDPI/src/lib" ]; then
    echo ""
    echo "自动克隆失败，请尝试以下方法："
    echo ""
    echo "方法 A: 配置 git 代理（如果有代理）"
    echo "  git config --global http.proxy http://your-proxy:port"
    echo "  git config --global https.proxy http://your-proxy:port"
    echo ""
    echo "方法 B: 手动下载并解压"
    echo "  1. 访问 https://github.com/emanuele-f/nDPI/archive/refs/heads/master.zip"
    echo "  2. 下载 zip 文件"
    echo "  3. 解压到 submodules/nDPI 目录"
    echo ""
    echo "方法 C: 使用镜像站点（如果可用）"
    echo "  例如使用 gitee 或其他镜像"
    echo ""
    exit 1
fi

# 验证
echo ""
echo "验证 nDPI 子模块："
if [ -d "submodules/nDPI/src/lib" ]; then
    echo "✓ nDPI/src/lib 目录存在"
    file_count=$(find submodules/nDPI/src/lib -name '*.c' 2>/dev/null | wc -l | xargs)
    echo "  找到 $file_count 个 .c 文件"
    if [ "$file_count" -gt 0 ]; then
        echo "✓ nDPI 子模块初始化成功！"
    else
        echo "✗ nDPI 子模块内容不完整"
        exit 1
    fi
else
    echo "✗ nDPI/src/lib 目录不存在"
    exit 1
fi

echo ""
echo "所有子模块检查完成！"
