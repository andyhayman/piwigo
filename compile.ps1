# Compile the Piwigo API Client

$JAR_DIR = "$HOME\.m2\repository"

# Build classpath with all dependencies
$CLASSPATH = @(
    "$JAR_DIR\org\apache\httpcomponents\client5\httpclient5\5.3\httpclient5-5.3.jar",
    "$JAR_DIR\org\apache\httpcomponents\core5\httpcore5\5.3\httpcore5-5.3.jar",
    "$JAR_DIR\org\apache\httpcomponents\core5\httpcore5-h2\5.3\httpcore5-h2-5.3.jar",
    "$JAR_DIR\org\slf4j\slf4j-api\2.0.9\slf4j-api-2.0.9.jar",
    "$JAR_DIR\org\slf4j\slf4j-simple\2.0.9\slf4j-simple-2.0.9.jar",
    "$JAR_DIR\com\google\code\gson\gson\2.10.1\gson-2.10.1.jar"
) -join ";"

# Create target/classes directory
New-Item -ItemType Directory -Force -Path "target\classes" | Out-Null

Write-Host "Compiling Main.java..."
javac -d "target\classes" -cp $CLASSPATH "src\main\java\com\example\piwigo\Main.java"

if ($LASTEXITCODE -eq 0) {
    Write-Host "Compilation successful!"
} else {
    Write-Host "Compilation failed with exit code $LASTEXITCODE"
    exit 1
}
