# Starts the Rocher backend in dev profile from the correct folder.
$backendDir = "C:\Users\DELL\Desktop\entrega_rocher\rocher-auscultacion-backend-main\rocher-auscultacion-backend-main"

Set-Location $backendDir
.\gradlew.bat bootRun --args="--spring.profiles.active=dev"
