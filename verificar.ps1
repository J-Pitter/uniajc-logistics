$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    $app = 'build/app'
    $tests = 'build/tests'
    $plugin = 'build/plugin'
    New-Item -ItemType Directory -Force $app, $tests, $plugin | Out-Null

    $fuentes = @(Get-ChildItem src/main/java -Recurse -Filter *.java | ForEach-Object FullName)
    & javac --release 17 -encoding UTF-8 -d $app @fuentes
    if ($LASTEXITCODE -ne 0) { throw 'Falló la compilación de la aplicación' }
    Copy-Item -Recurse -Force src/main/resources/META-INF $app
    $fuentes = @(Get-ChildItem src/plugin/java -Recurse -Filter *.java | ForEach-Object FullName)
    & javac --release 17 -encoding UTF-8 -cp $app -d $plugin @fuentes
    if ($LASTEXITCODE -ne 0) { throw 'Falló la compilación de la extensión' }
    Copy-Item -Recurse -Force src/plugin/resources/META-INF $plugin
    & jar --create --file build/retiro-en-punto.jar -C $plugin .
    if ($LASTEXITCODE -ne 0) { throw 'Falló la creación del JAR de extensión' }
    $fuentes = @(Get-ChildItem src/test/java -Recurse -Filter *.java | ForEach-Object FullName)
    & javac --release 17 -encoding UTF-8 -cp $app -d $tests @fuentes
    if ($LASTEXITCODE -ne 0) { throw 'Falló la compilación de las pruebas' }
    $cp = $app + [IO.Path]::PathSeparator + $tests
    & java '-Dfile.encoding=UTF-8' -cp $cp logistics.PruebasPedidos build/retiro-en-punto.jar
    if ($LASTEXITCODE -ne 0) { throw 'Fallaron las pruebas' }
} finally {
    Pop-Location
}
