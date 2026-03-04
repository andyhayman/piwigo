# Run the Piwigo API Client with HttpClient

$MAIN_CLASS = "com.example.piwigo.Main"
$JAR_DIR = "$HOME\.m2\repository"

# Build classpath with all required libraries
$CLASSPATH = @(
    "target\classes",
    "$JAR_DIR\org\apache\httpcomponents\client5\httpclient5\5.3\httpclient5-5.3.jar",
    "$JAR_DIR\org\apache\httpcomponents\core5\httpcore5\5.3\httpcore5-5.3.jar",
    "$JAR_DIR\org\apache\httpcomponents\core5\httpcore5-h2\5.3\httpcore5-h2-5.3.jar",
    "$JAR_DIR\org\slf4j\slf4j-api\2.0.9\slf4j-api-2.0.9.jar",
    "$JAR_DIR\org\slf4j\slf4j-simple\2.0.9\slf4j-simple-2.0.9.jar",
    "$JAR_DIR\com\google\code\gson\gson\2.10.1\gson-2.10.1.jar"
) -join ";"

Write-Host "Starting Piwigo API Client with Apache HttpClient..."
Write-Host "Classpath: $CLASSPATH"
Write-Host ""

# Run the application
java -cp $CLASSPATH $MAIN_CLASS
