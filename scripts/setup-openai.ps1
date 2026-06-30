param(
    [Parameter(Mandatory = $true, HelpMessage = "Your OpenAI API key (starts with sk-)")]
    [string]$ApiKey,

    [string]$Model = "gpt-4o-mini",

    [switch]$RestartDocker
)

$ErrorActionPreference = "Stop"
$root = Resolve-Path (Join-Path $PSScriptRoot "..")
$envFile = Join-Path $root ".env"

if ($ApiKey -match "your-key-here|sk-your-key") {
    Write-Error "Use your real OpenAI API key from https://platform.openai.com/api-keys"
}

$masked = if ($ApiKey.Length -gt 8) { $ApiKey.Substring(0, 7) + "..." } else { "***" }

$lines = @(
    "# Local secrets — never commit this file",
    "DB_URL=jdbc:mysql://localhost:3306/ai_chat_application",
    "DB_USERNAME=root",
    "DB_PASSWORD=root",
    "SERVER_PORT=8082",
    "OPENAI_API_KEY=$ApiKey",
    "OPENAI_MODEL=$Model"
)

$lines | Set-Content -Path $envFile -Encoding UTF8
Write-Host "Saved API key to .env only ($masked). Key is not stored in git or system environment." -ForegroundColor Green
Write-Host ""
Write-Host "Next steps:" -ForegroundColor Cyan
Write-Host "  cd 'backend/Spring Boot Project'; docker compose up -d --force-recreate app"
Write-Host ""

if ($RestartDocker) {
    $composeDir = Join-Path $root "backend\Spring Boot Project"
    Push-Location $composeDir
    try {
        docker compose up -d --force-recreate app
        Write-Host "App running at http://localhost:8082" -ForegroundColor Green
    } finally {
        Pop-Location
    }
}
