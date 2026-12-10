# Builds a Windows app folder with its own Java inside:
#   dist\HimagarManager\HimagarManager.exe
# Needs: JDK 17+ (for jpackage) and Maven on PATH.

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

Write-Host "1/3  Building the JAR with Maven..."
mvn -q clean package
if ($LASTEXITCODE -ne 0) { throw "Maven build failed." }

Write-Host "2/3  Preparing input folder..."
if (Test-Path "dist") { Remove-Item "dist" -Recurse -Force }
New-Item -ItemType Directory -Path "build-input" -Force | Out-Null
Copy-Item "target\HimagarManager.jar" "build-input\" -Force

Write-Host "3/3  Running jpackage..."
jpackage `
    --type app-image `
    --name HimagarManager `
    --app-version 1.0.0 `
    --input build-input `
    --main-jar HimagarManager.jar `
    --main-class com.himagar.ui.HimagarApp `
    --dest dist
if ($LASTEXITCODE -ne 0) { throw "jpackage failed." }

Remove-Item "build-input" -Recurse -Force
Write-Host ""
Write-Host "Done! Run: dist\HimagarManager\HimagarManager.exe"
Write-Host "To share it, zip the whole dist\HimagarManager folder."
