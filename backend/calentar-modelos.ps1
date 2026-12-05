function Initialize-ModelosLysandri {
    $urlModelo = if ($env:OLLAMA_URL) { $env:OLLAMA_URL.TrimEnd('/') } else { 'http://127.0.0.1:11434' }
    $modeloChat = if ($env:OLLAMA_MODEL) { $env:OLLAMA_MODEL } else { 'llama3:latest' }
    $modeloVector = if ($env:OLLAMA_EMBEDDING_MODEL) { $env:OLLAMA_EMBEDDING_MODEL } else { 'embeddinggemma:latest' }
    $permanenciaModelo = if ($env:OLLAMA_KEEP_ALIVE) { $env:OLLAMA_KEEP_ALIVE } else { '10m' }
    $opcionesModelo = @{}
    $capasModelo = 0
    if ($env:OLLAMA_GPU_LAYERS -and [int]::TryParse($env:OLLAMA_GPU_LAYERS, [ref]$capasModelo)) {
        if ($capasModelo -ge 0) { $opcionesModelo.num_gpu = $capasModelo }
    } else { $opcionesModelo.num_gpu = 0 }
    try {
        Invoke-RestMethod "$urlModelo/api/embed" -Method Post -ContentType 'application/json' -TimeoutSec 15 -ErrorAction Stop -Body (
            @{ model=$modeloVector; input='Lysandri Executive'; keep_alive=$permanenciaModelo; truncate=$false; options=$opcionesModelo } | ConvertTo-Json -Depth 4 -Compress
        ) | Out-Null
        Invoke-RestMethod "$urlModelo/api/generate" -Method Post -ContentType 'application/json' -TimeoutSec 18 -ErrorAction Stop -Body (
            @{ model=$modeloChat; prompt=''; stream=$false; keep_alive=$permanenciaModelo; options=$opcionesModelo } | ConvertTo-Json -Depth 4 -Compress
        ) | Out-Null
        Write-Host '  -> Modelos locales precargados para las consultas.' -ForegroundColor Green
    } catch {
        Write-Warning 'No se pudieron precargar los modelos. La primera consulta intentara cargarlos normalmente.'
    }
}
