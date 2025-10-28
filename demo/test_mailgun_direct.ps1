# Direct test MailGun API
$API_KEY = "4b12b525006f09c93a7cf4af146dd061-ba8a60cd-564ff316"
$DOMAIN = "sandboxb15c3fb06f2b4df7aa5b0037de0896cd.mailgun.org"
$FROM = "mailgun@sandboxb15c3fb06f2b4df7aa5b0037de0896cd.mailgun.org"
$TO = "promental.healthcare@gmail.com"

Write-Host "Testing MailGun API directly..." -ForegroundColor Cyan
Write-Host "Domain: $DOMAIN" -ForegroundColor Yellow
Write-Host "From: $FROM" -ForegroundColor Yellow
Write-Host "To: $TO" -ForegroundColor Yellow
Write-Host ""

# Create Basic Auth header
$pair = "api:$API_KEY"
$encodedCreds = [System.Convert]::ToBase64String([System.Text.Encoding]::ASCII.GetBytes($pair))

$headers = @{
    "Authorization" = "Basic $encodedCreds"
    "Content-Type" = "application/x-www-form-urlencoded"
}

$body = @{
    from = $FROM
    to = $TO
    subject = "Test Email"
    text = "This is a test email from PowerShell"
}

$url = "https://api.mailgun.net/v3/$DOMAIN/messages"

Write-Host "URL: $url" -ForegroundColor Gray
Write-Host "Authorization header: Basic $($encodedCreds.Substring(0,20))..." -ForegroundColor Gray
Write-Host ""
Write-Host "Sending..." -ForegroundColor Yellow

try {
    $response = Invoke-RestMethod -Uri $url -Method Post -Headers $headers -Body $body
    Write-Host "SUCCESS!" -ForegroundColor Green
    Write-Host ($response | ConvertTo-Json -Depth 5) -ForegroundColor Green
} catch {
    Write-Host "FAILED!" -ForegroundColor Red
    Write-Host "Status Code: $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Red
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
    
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $reader.BaseStream.Position = 0
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response Body: $responseBody" -ForegroundColor Red
    }
    
    Write-Host ""
    Write-Host "Possible issues:" -ForegroundColor Yellow
    Write-Host "1. API Key is incorrect or expired" -ForegroundColor White
    Write-Host "2. Domain doesn't match your MailGun account" -ForegroundColor White
    Write-Host "3. Recipient email not authorized (for sandbox domains)" -ForegroundColor White
    Write-Host ""
    Write-Host "Please verify in MailGun Dashboard:" -ForegroundColor Cyan
    Write-Host "- Settings > API Keys (copy Private API key)" -ForegroundColor White
    Write-Host "- Sending > Domains (verify domain name)" -ForegroundColor White
    Write-Host "- Domain > Authorized Recipients (add $TO)" -ForegroundColor White
}
