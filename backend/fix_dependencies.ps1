$ErrorActionPreference = "Stop"

# 1. Maven İndirme URL'si (Stabil Sürüm)
$mavenVersion = "3.9.6"
$mavenUrl = "https://archive.apache.org/dist/maven/maven-3/$mavenVersion/binaries/apache-maven-$mavenVersion-bin.zip"
$zipFile = "maven_temp.zip"
$extractPath = "maven_temp_dir"

Write-Host ">>> Maven $mavenVersion indiriliyor... Lütfen bekleyin." -ForegroundColor Cyan
Invoke-WebRequest -Uri $mavenUrl -OutFile $zipFile

# 2. Zip'i Açma
Write-Host ">>> Zip dosyası açılıyor..." -ForegroundColor Cyan
if (Test-Path $extractPath) { Remove-Item -Recurse -Force $extractPath }
Expand-Archive -Path $zipFile -DestinationPath $extractPath -Force

# 3. Maven Yolunu Bulma
$mvnExec = "$PSScriptRoot\$extractPath\apache-maven-$mavenVersion\bin\mvn.cmd"

# 4. Projeyi Derleme (Bağımlılıkları İndirme)
Write-Host ">>> Bağımlılıklar indiriliyor ve proje derleniyor (mvn clean install)..." -ForegroundColor Green
& $mvnExec clean install

# 5. Maven Wrapper Oluşturma (Gelecekteki kullanımlar için)
Write-Host ">>> Maven Wrapper (mvnw) dosyaları oluşturuluyor..." -ForegroundColor Green
& $mvnExec wrapper:wrapper

# 6. Temizlik
Write-Host ">>> Geçici dosyalar temizleniyor..." -ForegroundColor Cyan
Remove-Item -Force $zipFile
Remove-Item -Recurse -Force $extractPath

Write-Host ">>> İŞLEM BAŞARIYLA TAMAMLANDI!" -ForegroundColor Green
Write-Host ">>> Artık IDE'nize döndüğünüzde kırmızı çizgilerin kaybolduğunu göreceksiniz."
Write-Host ">>> Projeyi çalıştırmak için artık './mvnw spring-boot:run' komutunu kullanabilirsiniz."
