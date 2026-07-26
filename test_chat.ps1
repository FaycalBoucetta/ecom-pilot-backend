$bodyAdmin = @{
    email = "admin@ecompilot.com"
    password = "password"
} | ConvertTo-Json

$responseAdmin = Invoke-RestMethod -Uri "http://localhost:8088/api/auth/login" -Method Post -Body $bodyAdmin -ContentType "application/json"
$tokenAdmin = $responseAdmin.token
$adminId = $responseAdmin.user.id

$headersAdmin = @{
    Authorization = "Bearer $tokenAdmin"
}

# Create Agent if doesn't exist
try {
    $agentBody = @{
        fullName = "Test Agent Chat"
        email = "chat@boutique.dz"
        password = "Agent1234!"
        role = "CALL_CENTER_AGENT"
    } | ConvertTo-Json
    Invoke-RestMethod -Uri "http://localhost:8088/api/team/agents" -Method Post -Headers $headersAdmin -Body $agentBody -ContentType "application/json"
} catch {}

$bodyAgent = @{
    email = "chat@boutique.dz"
    password = "Agent1234!"
} | ConvertTo-Json
$responseAgent = Invoke-RestMethod -Uri "http://localhost:8088/api/auth/login" -Method Post -Body $bodyAgent -ContentType "application/json"
$tokenAgent = $responseAgent.token
$agentId = $responseAgent.user.id
$headersAgent = @{ Authorization = "Bearer $tokenAgent" }

Write-Output "Testing Admin conversations"
$convs = Invoke-RestMethod -Uri "http://localhost:8088/api/chat/conversations" -Method Get -Headers $headersAdmin
Write-Output ($convs | ConvertTo-Json -Depth 3)

Write-Output "Sending STOMP message is hard in powershell, so let's verify conversations list and then browser test"
