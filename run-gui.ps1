$maven = "C:\tmp\apache-maven-3.9.10\bin\mvn.cmd"

if (-not (Test-Path $maven)) {
    Write-Error "Maven was not found at $maven. Re-run the local Maven setup first."
    exit 1
}

& $maven javafx:run

