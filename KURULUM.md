# OmniBase kurulumu (Paper 1.21.11)

Eklentiyi önce **derleyip** bir `.jar` dosyası elde etmen, sonra sunucuya atman gerekiyor.
En kolay yol 1. yöntem: bilgisayarına hiçbir şey kurmazsın.

## 1) En kolay: GitHub ile derle (hiçbir şey kurmadan)
1. https://github.com adresinde ücretsiz hesap aç, sağ üstten **New repository** de, adı `omnibase` olsun, **Create**.
2. Bu zip'i aç. İçindeki `omnibase` klasörünün **içindekileri** (pom.xml, src, .github ...) tarayıcıdan
   "uploading an existing file" bağlantısına sürükle-bırak yap, **Commit changes** de.
   - `.github` klasörü gizli olabilir. Yüklenmediyse: **Add file > Create new file**, ad kısmına
     `.github/workflows/build.yml` yaz, bu zip'teki aynı dosyanın içeriğini yapıştır, commit et.
3. Üstteki **Actions** sekmesine gir. "Build OmniBase" çalışır (1-2 dk). Yeşil tik olunca işe tıkla,
   en altta **Artifacts > OmniBase-jar** indir. Zip'in içinde `OmniBase-0.6.0.jar` var.
4. Kırmızı çarpı çıkarsa işe tıkla, hata satırlarını kopyalayıp bana gönder, düzeltirim.

## 2) Bilgisayarında derlemek (IntelliJ ile)
1. IntelliJ IDEA Community'yi indir ve kur (içinde Maven var). JDK 21 seç (File > Project Structure > SDK > Download JDK > 21).
2. `omnibase` klasörünü **Open** ile aç, "Trust project" de.
3. Sağdaki **Maven** sekmesi > omnibase > Lifecycle > **package** üzerine çift tıkla.
4. Jar `target/OmniBase-0.6.0.jar` olarak çıkar.

## 3) Komut satırı
JDK 21 ve Maven kuruluysa klasörde: `mvn package`

## Sunucuya kurma
1. Sunucun **Paper 1.21.11** ve **Java 21** olmalı.
2. `OmniBase-0.6.0.jar` dosyasını sunucunun `plugins/` klasörüne at.
3. Sunucuyu yeniden başlat. Konsolda "OmniBase hazır: 70 modül yüklendi." yazmalı.
4. Oyuna gir, kendini op yap (`op oyuncuadı` konsoldan) ve **/omnibase** yaz: kontrol paneli açılır.
   - Kategoriye tıkla, modüle **sol tık** = aç/kapat, **sağ tık** = ayarlar.
5. Bazı modüller varsayılan kapalıdır (Bots, WorldEdit, Death Ban, Auto Restart gibi). Panelden aç.

## Sorun olursa
- Sunucu logunda `[OmniBase]` satırlarına bak. Hata varsa log'u bana yapıştır.
- Skin modülü sunucunun internete (Mojang) erişmesine ihtiyaç duyar.
