<#
.SYNOPSIS
  Publica os pacotes de dist\ (Android e Windows) como release no GitHub (requer gh autenticado).
  Rode .\scripts\build.ps1 antes.
#>
param(
    [string]$Version,
    [string]$Notes = ''
)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root
if (-not $Version) {
    $Version = (Select-String -Path gradle.properties -Pattern '^nostalgia\.version=(.+)$').Matches[0].Groups[1].Value.Trim()
}
$files = Get-ChildItem dist -File | ForEach-Object { $_.FullName }
if (-not $files) { throw 'dist\ está vazio: rode .\scripts\build.ps1 primeiro.' }
$tag = "v$Version"
if (-not $Notes) {
    $section = (Get-Content CHANGELOG.md -Raw) -split "(?m)^## " | Where-Object { $_ -match "^\[$([regex]::Escape($Version))\]" } | Select-Object -First 1
    $Notes = if ($section) { ($section -split "`n", 2)[1].Trim() } else { "Age of Nostalgia $Version para Android e Windows." }
}
gh release create $tag @files --title "Age of Nostalgia $Version" --notes $Notes --latest
