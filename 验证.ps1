$ErrorActionPreference='Stop'
Set-Location -LiteralPath $PSScriptRoot
$agriJdk=Join-Path $env:USERPROFILE '.jdks/semeru-17.0.9'
if (Test-Path -LiteralPath $agriJdk) { $env:JAVA_HOME=$agriJdk; $env:PATH="$agriJdk\bin;$env:PATH" }
mvn -s settings.xml -f backend/pom.xml package
if ($LASTEXITCODE -ne 0) { throw '后端构建或测试失败。' }
Push-Location -LiteralPath 'frontend'
try {
 if (-not (Test-Path -LiteralPath 'node_modules')) { npm ci; if ($LASTEXITCODE -ne 0) { throw '前端依赖安装失败。' } }
 npm run build
 if ($LASTEXITCODE -ne 0) { throw '前端构建失败。' }
} finally { Pop-Location }
