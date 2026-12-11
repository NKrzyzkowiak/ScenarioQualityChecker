$book = Join-Path $PSScriptRoot 'book.json'
$out  = Join-Path $env:TEMP 'wynik.json'

if (-not (Test-Path $book)) {
    throw "Nie znaleziono pliku book.json: $book"
}

Remove-Item $out -ErrorAction SilentlyContinue

curl.exe -sS -o $out -w "%{http_code}" `
    -X POST 'http://localhost:8080/api/scenario/analyze' `
    -H 'Content-Type: application/json; charset=utf-8' `
    --data-binary "@$book"

if ($LASTEXITCODE -ne 0) {
    throw "Blad curl. Kod: $LASTEXITCODE. Sprawdz, czy aplikacja dziala."
}

if (-not (Test-Path $out)) {
    throw "Nie otrzymano odpowiedzi z API."
}

$r = Get-Content -Raw -Encoding UTF8 $out | ConvertFrom-Json

Write-Host "`n========== WYNIK ANALIZY ==========" -ForegroundColor Cyan
Write-Host "Liczba krokow: $($r.stepCount)"
Write-Host "Kroki ze slowami kluczowymi: $($r.keywordStepCount)"

Write-Host "`n========== PONUMEROWANY SCENARIUSZ ==========" -ForegroundColor Cyan
$r.numberedScenario