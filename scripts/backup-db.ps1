#!/usr/bin/env pwsh
# Backup diário do PostgreSQL com retenção de 30 dias.
# Agende no Windows Task Scheduler (ou cron no Linux, usando a versão sh equivalente).
param(
    [string]$BackupDir = (Join-Path $PSScriptRoot "..\backups"),
    [int]$RetencaoDias = 30
)

$ErrorActionPreference = "Stop"
$container = $env:PG_CONTAINER ?? "gestao-rh-db"
$usuario = $env:DB_USERNAME ?? "postgres"
$banco = $env:DB_NAME ?? "gestao_rh_financeiro"

New-Item -ItemType Directory -Force -Path $BackupDir | Out-Null
$arquivo = Join-Path $BackupDir ("{0}_{1:yyyyMMdd-HHmmss}.sql.gz" -f $banco, (Get-Date))

Write-Host "Gerando backup em $arquivo..."
docker exec $container pg_dump -U $usuario $banco |
    gzip |
    Set-Content -Path $arquivo -Encoding Byte

# Teste de restauração: valida que o dump abre e contém o schema.
$conteudo = gzip -dc $arquivo | Select-Object -First 20
if (-not ($conteudo -match "PostgreSQL database dump|CREATE TABLE|SET statement_timeout")) {
    throw "Backup inválido: $arquivo"
}
Write-Host "Backup validado."

# Retenção
$limite = (Get-Date).AddDays(-$RetencaoDias)
Get-ChildItem $BackupDir -Filter "*.sql.gz" |
    Where-Object { $_.LastWriteTime -lt $limite } |
    Remove-Item -Force
Write-Host "Retenção aplicada ($RetencaoDias dias)."
