$webClient = New-Object System.Net.WebClient
$downloads = @(
    @{ Url="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/css/bootstrap.min.css"; Path="d:\LapTrinhJava\manhhaikieu\src\main\resources\static\css\bootstrap.min.css" },
    @{ Url="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/js/bootstrap.min.js"; Path="d:\LapTrinhJava\manhhaikieu\src\main\resources\static\js\bootstrap.min.js" },
    @{ Url="https://code.jquery.com/jquery-3.7.0.min.js"; Path="d:\LapTrinhJava\manhhaikieu\src\main\resources\static\js\jquery-3.7.0.min.js" }
)

foreach ($item in $downloads) {
    Write-Host "Downloading $($item.Url)..."
    try {
        $webClient.DownloadFile($item.Url, $item.Path)
        Write-Host "Saved to $($item.Path)"
    } catch {
        Write-Host "Failed to download $($item.Url): $_"
    }
}
