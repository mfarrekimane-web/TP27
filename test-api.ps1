$ErrorActionPreference='Stop'
$base='http://localhost:8081'
Invoke-RestMethod "$base/actuator/health"
$b=Invoke-RestMethod -Method POST -Uri "$base/api/books" -ContentType application/json -Body (@{title='Microservices';author='Demo';stock=10}|ConvertTo-Json)
Invoke-RestMethod -Method POST -Uri "$base/api/books/$($b.id)/borrow"
Invoke-RestMethod -Method POST -Uri "$base/api/books/$($b.id)/borrow?fail=true"
Invoke-RestMethod "$base/api/books"
Invoke-RestMethod "$base/actuator/metrics"