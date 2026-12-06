param(
    [string]$BinMySql = '',
    [ValidatePattern('^[A-Za-z0-9.:-]+$')][string]$Servidor = '127.0.0.1',
    [ValidateRange(1, 65535)][int]$Puerto = 3306,
    [ValidatePattern('^[^"\x00-\x1f]*$')][string]$Usuario = '',
    [ValidatePattern('^[A-Za-z0-9_-]*$')][string]$LoginPath = '',
    [string]$Directorio = (Join-Path (Split-Path -Parent $PSScriptRoot) 'target/respaldos')
)

$ErrorActionPreference = 'Stop'
$origen = 'inmobiliaria_apf2_test'
$id = [Guid]::NewGuid().ToString('N')
$destino = "inmobiliaria_restauracion_$id"
New-Item -ItemType Directory -Force -Path $Directorio | Out-Null
$directorioReal = (Resolve-Path -LiteralPath $Directorio).Path
$respaldo = Join-Path $directorioReal "$origen-$id.sql"
$verificacion = Join-Path $directorioReal "$destino.sql"

function Resolver-Cliente([string]$Nombre) {
    if ($BinMySql) {
        return (Resolve-Path -LiteralPath (Join-Path $BinMySql "$Nombre.exe")).Path
    }
    return (Get-Command "$Nombre.exe" -CommandType Application).Source
}

$mysql = Resolver-Cliente 'mysql'
$mysqldump = Resolver-Cliente 'mysqldump'
$conexion = @('--no-defaults')
if ($LoginPath) { $conexion += "--login-path=$LoginPath" }
$conexion += @("--host=$Servidor", "--port=$Puerto", '--default-character-set=utf8mb4')
if ($Usuario) { $conexion += "--user=$Usuario" }

function Guardar-Respaldo([string]$Base, [string]$Archivo) {
    & $mysqldump @conexion --single-transaction --skip-lock-tables --no-tablespaces `
        --set-gtid-purged=OFF --order-by-primary --skip-comments --skip-dump-date `
        --skip-add-drop-table "--result-file=$Archivo" $Base
    if ($LASTEXITCODE -ne 0 -or !(Test-Path -LiteralPath $Archivo)) {
        throw "No se pudo respaldar $Base."
    }
}

function Comparar-Respaldos([string]$Original, [string]$Restaurado) {
    $primero = [IO.File]::OpenText($Original)
    try {
        $segundo = [IO.File]::OpenText($Restaurado)
        try {
            $definicion = $false
            $redundante = '^(\s+\x60[^\x60]+\x60\s+.*?) CHARACTER SET ([a-z0-9]+)(?= COLLATE \2_)'
            while (!$primero.EndOfStream -and !$segundo.EndOfStream) {
                $a = $primero.ReadLine()
                $b = $segundo.ReadLine()
                if ($a.StartsWith('CREATE TABLE ')) { $definicion = $true }
                if ($definicion) {
                    # MySQL puede volver explícito el juego de caracteres ya indicado por COLLATE.
                    $a = $a -replace $redundante, '$1'
                    $b = $b -replace $redundante, '$1'
                    if ($a.EndsWith(';')) { $definicion = $false }
                }
                if ($a -cne $b) { return $false }
            }
            return $primero.EndOfStream -and $segundo.EndOfStream
        } finally { $segundo.Dispose() }
    } finally { $primero.Dispose() }
}

$consulta = "SELECT DEFAULT_CHARACTER_SET_NAME, DEFAULT_COLLATION_NAME FROM INFORMATION_SCHEMA.SCHEMATA WHERE SCHEMA_NAME = '$origen'"
$configOrigen = & $mysql @conexion --batch --skip-column-names --raw "--execute=$consulta"
if ($LASTEXITCODE -ne 0 -or $configOrigen -notmatch '^([A-Za-z0-9_]+)\t([A-Za-z0-9_]+)$') {
    throw "No se pudo leer el juego de caracteres y la intercalación de $origen."
}
$juegoCaracteres = $Matches[1]
$intercalacion = $Matches[2]

Guardar-Respaldo $origen $respaldo
& $mysql @conexion "--execute=CREATE DATABASE $destino CHARACTER SET $juegoCaracteres COLLATE $intercalacion"
if ($LASTEXITCODE -ne 0) { throw "No se pudo crear la base nueva $destino." }

# Los argumentos se pasan al proceso de MySQL, y el SQL entra como archivo UTF-8 sin recodificar.
$argumentos = @($conexion | ForEach-Object { '"' + $_ + '"' })
$argumentos += "--database=$destino"
$proceso = Start-Process -FilePath $mysql -ArgumentList $argumentos -RedirectStandardInput $respaldo `
    -WindowStyle Hidden -PassThru -Wait
if ($proceso.ExitCode -ne 0) { throw "No se pudo restaurar el respaldo en $destino." }

Guardar-Respaldo $destino $verificacion
$hash = (Get-FileHash -LiteralPath $respaldo -Algorithm SHA256).Hash
if (!(Comparar-Respaldos $respaldo $verificacion)) {
    throw "El volcado de $destino difiere del respaldo. Revisa ambos archivos en $directorioReal."
}

Write-Output "Origen: $origen"
Write-Output "Destino: $destino"
Write-Output "Respaldo: $respaldo"
Write-Output 'Verificación: estructura y datos coinciden.'
Write-Output "SHA-256 del respaldo: $hash"
