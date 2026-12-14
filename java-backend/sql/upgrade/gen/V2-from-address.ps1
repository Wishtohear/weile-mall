# 生成 Flyway V2 地址数据迁移脚本
#
# 输入：sql/address.sql（1 表结构 + 56923 条全国省市区数据，约 6.9MB）
# 输出：ruoyi-admin/src/main/resources/db/migration/V2__init_address.sql
#
# 为什么单独一个版本：
#   地址数据量大（约 7MB），与业务表基线分开，便于：
#   1) 单独跳过（某些环境用外部地址库）
#   2) 单独重放
#   3) 排查迁移耗时
#
# 幂等规则：
#   CREATE TABLE `x`  -> CREATE TABLE IF NOT EXISTS `x`
#   INSERT INTO `x`   -> INSERT IGNORE INTO `x`（配合 code+parent_code 唯一索引去重）

$ErrorActionPreference = 'Stop'
$root   = 'f:\weile-mall\java-backend'
$src    = Join-Path $root 'sql\address.sql'
$outDir = Join-Path $root 'ruoyi-admin\src\main\resources\db\migration'
$out    = Join-Path $outDir 'V2__init_address.sql'

if (-not (Test-Path $outDir)) { New-Item -ItemType Directory -Path $outDir -Force | Out-Null }

$lines = [System.IO.File]::ReadAllLines($src, [System.Text.Encoding]::UTF8)

$sw = New-Object System.IO.StreamWriter($out, $false, (New-Object System.Text.UTF8Encoding($false)))
try {
    $sw.WriteLine('-- ============================================================')
    $sw.WriteLine('-- V2__init_address.sql')
    $sw.WriteLine('-- ------------------------------------------------------------')
    $sw.WriteLine('-- 威勒商城 · 全国省市区地址数据（由 sql/address.sql 自动转换）')
    $sw.WriteLine('--')
    $sw.WriteLine('-- 内容：address 表结构 + 56923 条省/市/区/街道数据')
    $sw.WriteLine('-- 幂等：CREATE TABLE IF NOT EXISTS + INSERT IGNORE')
    $sw.WriteLine('--       唯一索引 address_code_parent_code_unique 保证重复插入被忽略')
    $sw.WriteLine('-- 生成方式：见 java-backend/sql/upgrade/gen/V2-from-address.ps1')
    $sw.WriteLine('-- ============================================================')
    $sw.WriteLine('')

    $createCnt = 0
    $insertCnt = 0
    $dropCnt = 0

    foreach ($line in $lines) {
        $t = $line.Trim()

        if ($t -match '^DROP TABLE IF EXISTS') { $dropCnt++; continue }

        if ($t -match '^CREATE TABLE `') {
            $createCnt++
            $sw.WriteLine(($line -replace '^CREATE TABLE `', 'CREATE TABLE IF NOT EXISTS `'))
            continue
        }

        if ($t -match '^INSERT INTO `') {
            $insertCnt++
            $sw.WriteLine(($line -replace '^INSERT INTO `', 'INSERT IGNORE INTO `'))
            continue
        }

        $sw.WriteLine($line)
    }
} finally {
    $sw.Close()
}

Write-Output "生成完成: $out"
Write-Output "  CREATE TABLE 转换: $createCnt"
Write-Output "  INSERT 转换     : $insertCnt"
Write-Output "  跳过 DROP TABLE : $dropCnt"
Write-Output ("  输出大小        : " + [math]::Round((Get-Item $out).Length/1MB, 2) + " MB")
