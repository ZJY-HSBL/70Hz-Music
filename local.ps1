param([ValidateSet('start','stop','db','preview')] [string]$Action = 'start')
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$run = Join-Path $PSScriptRoot '.local'
$server = Join-Path $PSScriptRoot 'music-server-master'
$null = New-Item -ItemType Directory -Force -Path $run
$client = '--defaults-file=.local/admin.ini'
$port = 3307

# Reused process IDs must never cause another program to be stopped.
function Get-MusicProcess($name) {
    $file = "$run\$name.process"
    if (Test-Path -LiteralPath $file) {
        $idNumber, $stamp = (Get-Content -LiteralPath $file -TotalCount 1) -split ' '
        $proc = Get-Process -Id $idNumber -ErrorAction SilentlyContinue
        if ($proc -and $proc.StartTime.ToUniversalTime().Ticks -eq [long]$stamp) { return $proc }
    }
}

function Assert-FreePort($number) {
    if ([Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners().Port -contains $number) {
        throw "Port $number is in use. The existing service was left unchanged."
    }
}

function Start-MusicProcess($name, $exe, $arguments, $dir) {
    Write-Host "Starting $name..."
    $proc = Start-Process -FilePath $exe -ArgumentList $arguments -WorkingDirectory $dir -WindowStyle Hidden -PassThru -RedirectStandardOutput "$run\$name.log" -RedirectStandardError "$run\$name.err"
    "$($proc.Id) $($proc.StartTime.ToUniversalTime().Ticks)" | Set-Content "$run\$name.process" -Encoding ASCII
}

function Stop-MusicProcess($name) {
    $proc = Get-MusicProcess $name
    if (!$proc) { return }
    Write-Host "Stopping $name..."
    if ($name -eq 'mysql') {
        & mysqladmin.exe $client --no-login-paths shutdown
        if ($LASTEXITCODE) { throw "Failed to shut down project MySQL." }
    } else {
        Stop-Process -InputObject $proc
    }
    if (!$proc.WaitForExit(30000)) { throw "$name did not stop in time." }
}

if ($Action -eq 'stop') {
    foreach ($name in 'user','manage','api','mysql') { Stop-MusicProcess $name }
    Write-Host "Music services stopped."
    exit 0
}

function Start-MusicDatabase {
    $mysql = (Get-Command mysqld.exe).Source
    $base = Split-Path (Split-Path $mysql)
    $data = "$run\mysql-data"
    $seed = "$run\bootstrap.sql"
    # The Windows MySQL supervisor re-parses non-ASCII paths. Use the .local working directory.
    $options = @('--no-defaults', ('--basedir="{0}"' -f $base), '--datadir=./mysql-data')
    $first = !(Test-Path -LiteralPath $data)
    if (!$first -and !(Test-Path "$run\imported")) {
        throw 'Incomplete database initialization. Check .local\mysql.err and .local\init.err. Existing data was not overwritten.'
    }
    if (!(Get-MusicProcess 'mysql')) {
        Assert-FreePort $port
        if ($first) {
            if (Test-Path "$run\admin.ini") { throw 'Missing project database directory. Restore it before restarting.' }
            Write-Host 'Preparing a private MySQL instance...'
            $rootPassword = [guid]::NewGuid().ToString('N')
            $appPassword = [guid]::NewGuid().ToString('N')
            @('[client]', 'host=127.0.0.1', "port=$port", 'protocol=TCP', 'user=root', "password=$rootPassword", 'default-character-set=utf8mb4', 'ssl-mode=REQUIRED') | Set-Content "$run\admin.ini" -Encoding ASCII
            "spring.datasource.password=$appPassword" | Set-Content "$run\music-db.properties" -Encoding ASCII
            @(
                "ALTER USER 'root'@'localhost' IDENTIFIED BY '$rootPassword';"
                'CREATE DATABASE s_music CHARACTER SET utf8mb4;'
                "CREATE USER 'music_app'@'127.0.0.1' IDENTIFIED BY '$appPassword';"
                "GRANT SELECT,INSERT,UPDATE,DELETE ON s_music.* TO 'music_app'@'127.0.0.1';"
            ) | Set-Content $seed -Encoding ASCII
            $init = Start-Process $mysql -ArgumentList ($options + @('--initialize-insecure','--console')) -WorkingDirectory $run -WindowStyle Hidden -Wait -PassThru -RedirectStandardError "$run\init.err"
            if ($init.ExitCode) { throw 'MySQL initialization failed. Check .local\init.err.' }
            $options += '--init-file=../bootstrap.sql'
        }
        $options += @('--console', '--bind-address=127.0.0.1', "--port=$port", '--mysqlx=OFF', '--skip-log-bin', '--secure-file-priv=NULL', '--innodb-buffer-pool-size=64M')
        Start-MusicProcess 'mysql' $mysql $options $run
    }

    $ready = $false
    for ($i=0; $i -lt 60; $i++) {
        if (!(Get-MusicProcess 'mysql')) { break }
        $tcp = New-Object Net.Sockets.TcpClient
        try { $tcp.Connect('127.0.0.1', $port); $ready = $true; break }
        catch { Start-Sleep -Milliseconds 500 }
        finally { $tcp.Dispose() }
    }
    if (!$ready) { throw 'Database unavailable. Check .local\mysql.err.' }
    $uuid = & mysql.exe $client --no-login-paths -N -B --raw -e 'SELECT @@server_uuid'
    if ($LASTEXITCODE -or !$uuid -or !(Select-String -Path "$data\auto.cnf" -SimpleMatch "server-uuid=$uuid")) {
        throw 'Unexpected MySQL instance. Import cancelled.'
    }
    if ($first) {
        Remove-Item -LiteralPath $seed
        # Existing local installations may include a private dataset. Fresh clones use the bundled demo.
        $schema = if (Test-Path -LiteralPath 's_music.sql') { 's_music.sql' } else { 'database/demo.sql' }
        Write-Host "Importing $schema into the new database..."
        & mysql.exe $client --no-login-paths --default-character-set=utf8mb4 --database=s_music --execute="source $schema"
        if ($LASTEXITCODE) { throw 'SQL import failed.' }
        $count = & mysql.exe $client --no-login-paths -N -B -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='s_music'"
        if ($LASTEXITCODE -or $count -ne '16') { throw 'Unexpected table count after import.' }
        's_music' | Set-Content "$run\imported" -Encoding ASCII
    }
    Write-Host "Project database is ready on 127.0.0.1:$port."
}

function Wait-MusicPage($name, $url) {
    for ($i=0; $i -lt 90; $i++) {
        if (!(Get-MusicProcess $name)) { break }
        try {
            $page = Invoke-WebRequest -UseBasicParsing -Uri $url -TimeoutSec 4
            if ($page.StatusCode -eq 200) { return }
        } catch {}
        Start-Sleep -Milliseconds 500
    }
    throw "$name did not respond. See .local\$name.err and .local\$name.log."
}

if ($Action -eq 'db') { Start-MusicDatabase; exit 0 }
if ($env:JAVA25_HOME) { $env:JAVA_HOME = $env:JAVA25_HOME }
$java = (Get-Command java.exe).Source
if ($env:JAVA_HOME) { $java = Join-Path $env:JAVA_HOME 'bin\java.exe' }
$node = (Get-Command node.exe).Source
$jar = 'target\musicserver-0.0.1-SNAPSHOT.jar'
$entries = [ordered]@{
    user = @('music-user', 'node_modules\vite\bin\vite.js', 8088)
    manage = @('music-manage', 'node_modules\vite\bin\vite.js', 8889)
}

if (!(Get-MusicProcess 'api')) {
    Assert-FreePort 8081
    Push-Location $server
    try {
        $built = Get-Item $jar -ErrorAction SilentlyContinue
        if (!$built -or (Get-ChildItem src,pom.xml -Recurse -File | Where-Object LastWriteTime -gt $built.LastWriteTime)) {
            & mvn.cmd -B -ntp package
            if ($LASTEXITCODE) { throw 'Backend build failed.' }
        }
    } finally { Pop-Location }
}
foreach ($name in $entries.Keys) {
    if (Get-MusicProcess $name) { continue }
    $dir, $entry, $number = $entries[$name]
    Assert-FreePort $number
    if (!(Test-Path "$dir\$entry") -or !(Test-Path "$dir\node_modules\unplugin-vue-components\package.json") -or
        ($name -eq 'user' -and !(Test-Path "$dir\node_modules\vite-plugin-pwa\package.json"))) {
        Push-Location $dir
        try {
            & npm.cmd ci --ignore-scripts --no-audit --no-fund
            if ($LASTEXITCODE) { throw "npm ci failed in $dir" }
        } finally { Pop-Location }
    }
}
Start-MusicDatabase
if (!(Get-MusicProcess 'api')) {
    Start-MusicProcess 'api' $java "-Dfile.encoding=UTF-8 -jar $jar" $server
}
foreach ($name in $entries.Keys) {
    if (Get-MusicProcess $name) { continue }
    $dir, $entry, $number = $entries[$name]
    if ($Action -eq 'preview') {
        if (!(Test-Path -LiteralPath "$dir\dist\index.html")) {
            throw "Run npm.cmd --prefix $dir run build before preview."
        }
        $entry = "$entry preview"
    }
    Start-MusicProcess $name $node $entry "$PSScriptRoot\$dir"
}
Wait-MusicPage 'api' 'http://127.0.0.1:8081/lists/topLists'
Wait-MusicPage 'user' 'http://127.0.0.1:8088/'
Wait-MusicPage 'manage' 'http://127.0.0.1:8889/'
Write-Host 'User    http://127.0.0.1:8088/'
Write-Host 'Admin   http://127.0.0.1:8889/'
Write-Host 'Use stop.cmd to stop the project.'
