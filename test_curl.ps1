$body = @{
    email = "admin@ecompilot.com"
    password = "password"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:8088/api/auth/login" -Method Post -Body $body -ContentType "application/json"
$token = $response.token
Write-Output "Token is: $token"

$headers = @{
    Authorization = "Bearer $token"
}

try {
    $members = Invoke-RestMethod -Uri "http://localhost:8088/api/team/members" -Method Get -Headers $headers
    Write-Output "Members:"
    Write-Output ($members | ConvertTo-Json)
} catch {
    Write-Output "Members Error:"
    Write-Output $_.Exception.Response.StatusCode.value__
}

try {
    $agentBody = @{
        fullName = "Test Agent"
        email = "agent.test@boutique.dz"
        password = "Agent1234!"
        role = "CALL_CENTER_AGENT"
    } | ConvertTo-Json
    $agent = Invoke-RestMethod -Uri "http://localhost:8088/api/team/agents" -Method Post -Headers $headers -Body $agentBody -ContentType "application/json"
    Write-Output "Agent Created:"
    Write-Output ($agent | ConvertTo-Json)
} catch {
    Write-Output "Agent Error:"
    Write-Output $_.Exception.Response.StatusCode.value__
}
