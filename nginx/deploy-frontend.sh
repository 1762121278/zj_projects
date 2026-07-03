#!/bin/bash
# ============================================================
#  之检报告管理系统 - 前端打包 & 部署脚本
#  使用方式:
#    1. 本地执行打包:  npm run build:prod
#    2. 将 dist 目录上传到服务器
#    3. 在服务器上执行本脚本完成部署
# ============================================================

set -e

# ---- 可配置项 ----
NGINX_CONF_DIR="/etc/nginx/conf.d"
NGINX_HTML_DIR="/usr/share/nginx/html"
NGINX_CONF_NAME="ruoyi.conf"
PROJECT_CONF_NAME="nginx.conf"

# ---- 颜色输出 ----
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}  之检报告管理系统 - 前端部署${NC}"
echo -e "${GREEN}========================================${NC}"

# ---- 步骤1: 检查 Nginx ----
echo -e "${YELLOW}[1/4] 检查 Nginx 环境...${NC}"
if ! command -v nginx &> /dev/null; then
    echo -e "${RED}Nginx 未安装，正在安装...${NC}"
    yum install -y nginx || apt-get install -y nginx
else
    echo -e "${GREEN}Nginx 已安装: $(nginx -v 2>&1)${NC}"
fi

# ---- 步骤2: 备份旧配置 & 部署新配置 ----
echo -e "${YELLOW}[2/4] 部署 Nginx 配置...${NC}"
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
if [ -f "${NGINX_CONF_DIR}/${NGINX_CONF_NAME}" ]; then
    cp "${NGINX_CONF_DIR}/${NGINX_CONF_NAME}" "${NGINX_CONF_DIR}/${NGINX_CONF_NAME}.bak.$(date +%Y%m%d%H%M%S)"
    echo -e "${YELLOW}  已备份旧配置${NC}"
fi
cp "${SCRIPT_DIR}/${PROJECT_CONF_NAME}" "${NGINX_CONF_DIR}/${NGINX_CONF_NAME}"
echo -e "${GREEN}  Nginx 配置已部署到 ${NGINX_CONF_DIR}/${NGINX_CONF_NAME}${NC}"

# ---- 步骤3: 部署前端静态文件 ----
echo -e "${YELLOW}[3/4] 部署前端静态文件...${NC}"
DIST_DIR="${SCRIPT_DIR}/../ruoyi-ui/dist"
if [ ! -d "$DIST_DIR" ]; then
    echo -e "${RED}错误: 未找到 dist 目录 (${DIST_DIR})${NC}"
    echo -e "${RED}请先在本地执行: cd ruoyi-ui && npm run build:prod${NC}"
    exit 1
fi

# 备份旧文件
if [ -d "${NGINX_HTML_DIR}" ]; then
    cp -r "${NGINX_HTML_DIR}" "${NGINX_HTML_DIR}.bak.$(date +%Y%m%d%H%M%S)"
fi

# 清空并复制新文件
rm -rf "${NGINX_HTML_DIR}"/*
cp -r "${DIST_DIR}"/* "${NGINX_HTML_DIR}/"
echo -e "${GREEN}  静态文件已部署到 ${NGINX_HTML_DIR}${NC}"

# ---- 步骤4: 验证 & 重载 Nginx ----
echo -e "${YELLOW}[4/4] 验证配置 & 重载 Nginx...${NC}"
nginx -t
if [ $? -eq 0 ]; then
    systemctl reload nginx || nginx -s reload
    echo -e "${GREEN}  Nginx 已重载${NC}"
else
    echo -e "${RED}  Nginx 配置验证失败，请检查配置文件${NC}"
    exit 1
fi

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}  部署完成!${NC}"
echo -e "${GREEN}  访问地址: http://120.27.204.109/${NC}"
echo -e "${GREEN}========================================${NC}"
