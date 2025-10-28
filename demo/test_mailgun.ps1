# Test MailGun API Configuration
# Run this script to test your MailGun credentials

Write-Host "=== MailGun API Test ===" -ForegroundColor Cyan
Write-Host ""

# Your MailGun credentials
$API_KEY = "4b12b525006f09c93a7cf4af146dd061-ba8a60cd-564ff316"
$DOMAIN = "sandboxb15c3fb06f2b4df7aa5b0037de0896cd.mailgun.org"
$FROM_EMAIL = "mailgun@sandboxb15c3fb06f2b4df7aa5b0037de0896cd.mailgun.org"
$TO_EMAIL = Read-Host "Enter your email to receive test (must be authorized in MailGun)"

Write-Host ""
Write-Host "Testing with:" -ForegroundColor Yellow
Write-Host "  Domain: $DOMAIN"
Write-Host "  From: $FROM_EMAIL"
Write-Host "  To: $TO_EMAIL"
Write-Host ""

# Create Basic Auth
$pair = "api:$API_KEY"
$bytes = [System.Text.Encoding]::ASCII.GetBytes($pair)
$base64 = [System.Convert]::ToBase64String($bytes)

# Test API
$url = "https://api.mailgun.net/v3/$DOMAIN/messages"

$headers = @{
    "Authorization" = "Basic $base64"
}

$body = @{
    from = $FROM_EMAIL
    to = $TO_EMAIL
    subject = "Test Email from MailGun"
    text = "This is a test email to verify MailGun configuration."
}

Write-Host "Sending test email..." -ForegroundColor Yellow

try {
    $response = Invoke-RestMethod -Uri $url -Method Post -Headers $headers -Body $body
    Write-Host ""
    Write-Host "✓ SUCCESS! Email sent successfully!" -ForegroundColor Green
    Write-Host "Response: $($response | ConvertTo-Json)" -ForegroundColor Green
    Write-Host ""
    Write-Host "Check your email inbox for the test message." -ForegroundColor Cyan
} catch {
    Write-Host ""
    Write-Host "✗ FAILED!" -ForegroundColor Red
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host ""
    
    if ($_.Exception.Response.StatusCode -eq 401) {
        Write-Host "Problem: Invalid API Key or Authentication" -ForegroundColor Yellow
        Write-Host "Solutions:" -ForegroundColor Yellow
        Write-Host "  1. Check your API key in MailGun Dashboard > Settings > API Keys" -ForegroundColor White
        Write-Host "  2. Make sure you're using the PRIVATE API key (not public)" -ForegroundColor White
        Write-Host "  3. Copy the entire key including any dashes" -ForegroundColor White
    }
    elseif ($_.Exception.Response.StatusCode -eq 403) {
        Write-Host "Problem: Recipient not authorized (Sandbox limitation)" -ForegroundColor Yellow
        Write-Host "Solutions:" -ForegroundColor Yellow
        Write-Host "  1. Go to MailGun Dashboard > Your Domain > Authorized Recipients" -ForegroundColor White
        Write-Host "  2. Add the email address you want to send to" -ForegroundColor White
        Write-Host "  3. Check that email and click the verification link" -ForegroundColor White
    }
    elseif ($_.Exception.Response.StatusCode -eq 404) {
        Write-Host "Problem: Domain not found" -ForegroundColor Yellow
        Write-Host "Solutions:" -ForegroundColor Yellow
        Write-Host "  1. Check your domain name in MailGun Dashboard > Sending > Domains" -ForegroundColor White
        Write-Host "  2. Make sure there are no typos" -ForegroundColor White
        Write-Host "  3. Copy the exact domain name from the dashboard" -ForegroundColor White
    }
}

Write-Host ""
Write-Host "=== End of Test ===" -ForegroundColor Cyan
