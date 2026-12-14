# 生成 Flyway V1 基线迁移脚本
#
# 输入：sql/数据和结构.sql（原始 45 表 + 16 条初始化）
# 输出：ruoyi-admin/src/main/resources/db/migration/V1__init_baseline.sql
#
# 转换规则（保证幂等）：
#   1. DROP TABLE IF EXISTS  -> 删除（新库无需，且 Flyway 只执行一次）
#   2. CREATE TABLE `x`      -> CREATE TABLE IF NOT EXISTS `x`
#   3. INSERT INTO `t` VALUES (...) -> INSERT IGNORE INTO `t` VALUES (...)
#   4. SET NAMES / SET FOREIGN_KEY_CHECKS 保留（45 张表有引用顺序，删掉会建表失败）
#
# 说明：Flyway 本身靠 checksum 保证同一版本只执行一次；
# 这里的 IF NOT EXISTS / INSERT IGNORE 是额外的纵深防御，
# 用于「手工重放脚本」或「多环境库已部分存在」的场景。

$ErrorActionPreference = 'Stop'
$root = 'f:\weile-mall\java-backend'
$src  = Join-Path $root 'sql\数据和结构.sql'
$outDir = Join-Path $root 'ruoyi-admin\src\main\resources\db\migration'
$out  = Join-Path $outDir 'V1__init_baseline.sql'

if (-not (Test-Path $outDir)) { New-Item -ItemType Directory -Path $outDir -Force | Out-Null }

$lines = [System.IO.File]::ReadAllLines($src, [System.Text.Encoding]::UTF8)

$result = New-Object System.Collections.Generic.List[string]

# 头部说明
$result.Add('-- ============================================================')
$result.Add('-- V1__init_baseline.sql')
$result.Add('-- ------------------------------------------------------------')
$result.Add('-- 威勒商城 · 数据库基线（由 sql/数据和结构.sql 自动转换）')
$result.Add('--')
$result.Add('-- 内容：45 张表结构 + 16 条若依/商城初始化数据 + 地址基础表结构')
$result.Add('-- 幂等：CREATE TABLE IF NOT EXISTS / INSERT IGNORE（额外防御）')
$result.Add('-- 注意：Flyway 按 checksum 保证只执行一次；如需变更请新增 V2、V3...')
$result.Add('-- 生成方式：见 java-backend/sql/upgrade/gen/V1-from-baseline.ps1')
$result.Add('-- ============================================================')
$result.Add('')

$createCnt = 0
$insertCnt = 0
$dropCnt = 0

foreach ($line in $lines) {
    $t = $line.Trim()

    # 1) 跳过原始 DROP TABLE（新库/Flyway 单次执行无需）
    if ($t -match '^DROP TABLE IF EXISTS') {
        $dropCnt++
        continue
    }

    # 2) CREATE TABLE -> CREATE TABLE IF NOT EXISTS
    if ($t -match '^CREATE TABLE `') {
        $createCnt++
        $result.Add(($line -replace '^CREATE TABLE `', 'CREATE TABLE IF NOT EXISTS `'))
        continue
    }

    # 3) INSERT INTO -> INSERT IGNORE INTO
    if ($t -match '^INSERT INTO `') {
        $insertCnt++
        $result.Add(($line -replace '^INSERT INTO `', 'INSERT IGNORE INTO `'))
        continue
    }

    $result.Add($line)
}

[System.IO.File]::WriteAllLines($out, $result, (New-Object System.Text.UTF8Encoding($false)))

Write-Output "生成完成: $out"
Write-Output "  CREATE TABLE 转换: $createCnt"
Write-Output "  INSERT 转换     : $insertCnt"
Write-Output "  跳过 DROP TABLE : $dropCnt"
Write-Output ("  输出大小        : " + [math]::Round((Get-Item $out).Length/1KB, 1) + " KB")
