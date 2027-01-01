param([int]$BookId=0,[int]$Requests=50,[switch]$ForceFailure)
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Net.Http
$ports=@(8081,8083,8084)
if($BookId -eq 0){
 $book=Invoke-RestMethod -Method Post -Uri 'http://localhost:8081/api/books' -ContentType 'application/json' -Body (@{title='TP-Concurrency';author='Demo';stock=10}|ConvertTo-Json)
 $BookId=$book.id
}
$http=New-Object System.Net.Http.HttpClient
$http.Timeout=[TimeSpan]::FromSeconds(60)
$requestsList=for($i=0;$i -lt $Requests;$i++){
 $port=$ports[$i % $ports.Count]
 $url="http://localhost:$port/api/books/$BookId/borrow"
 if($ForceFailure){$url+='?fail=true'}
 $http.PostAsync($url,(New-Object System.Net.Http.StringContent('')))
}
$results=foreach($task in $requestsList){
 try{$response=$task.GetAwaiter().GetResult();[PSCustomObject]@{Status=[int]$response.StatusCode;Body=$response.Content.ReadAsStringAsync().GetAwaiter().GetResult()}}catch{[PSCustomObject]@{Status=0;Body=$_.Exception.Message}}
}
$results|Group-Object Status|Select-Object Name,Count|Format-Table
$results|Where-Object Status -eq 200|ForEach-Object {$_.Body}
$book=Invoke-RestMethod "http://localhost:8081/api/books/$BookId"
Write-Host "Stock final : $($book.stock)"
if($book.stock -lt 0){throw 'Stock négatif'}
foreach($port in $ports){
 Write-Host "Metrics : instance $port"
 (Invoke-RestMethod "http://localhost:$port/actuator/metrics").names|Where-Object {$_ -match 'resilience4j'}
}
$http.Dispose()