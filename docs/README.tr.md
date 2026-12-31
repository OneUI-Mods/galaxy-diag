# Galaxy DIAG

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

Galaxy DIAG, Samsung Galaxy cihazları modem ölçümleri için hazırlayan bir root uygulamasıdır. Açıldığında DIAG izin isteği gönderir, modem (MPSS) bağlantısını doğrular ve hazır olduğunda **NSG’yi aç** düğmesiyle Network Signal Guru’yu (NSG) başlatmanıza olanak tanır.

## Gereksinimler

- Android 17 (API 37) veya üzeri çalışan uyumlu bir Samsung Galaxy cihaz (`minSdk = 37`, `targetSdk = 37`)
- KernelSU gibi çalışan bir root ortamı
- Ölçümler için ayrıca kurulu Network Signal Guru

Desteklenmeyen cihazlarda uyarı gösterilir; One UI sürümü okunamazsa **Tekrar dene**ye dokunun. Aynı modelde bile OS veya modem güncellemeleri uyumluluğu etkileyebilir.

## Kurulum ve Kullanım

1. [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) veya [Releases](https://github.com/OneUI-Mods/galaxy-diag/releases) üzerinden imzalı sürüm APK’sını yükleyin.
2. KernelSU veya root yöneticinizde **Galaxy DIAG’a root erişimi verin** (`su` gizliyse ilk açılıştan önce izin verin).
3. Galaxy DIAG’ı açın; bağlantının hazırlanması on saniyeden uzun sürebilir.
4. Bağlantı kartında ölçüme hazır bilgisi göründüğünde **NSG’yi aç**a dokunun.

Durumu kontrol etmek için **Durumu kontrol et**, kısmi bağlantı görünüyorsa **Yeniden uygula** düğmesini kullanın.

## Açılışta Otomatik Uygulama ve İptal

**Açılışta uygula** varsayılan olarak açıktır; cihaz açıldıktan veya uygulama güncellendikten sonra DIAG iznini bir kez uygular (başarısız olursa en fazla iki kez yeniden dener). Kapalı olarak kaydedilen tercih korunur.

Otomatik uygulamayı kapatmak ve bağlantıyı kesmek için **DIAG iznini iptal et → İptal et** seçeneğini kullanın. **Açılışta uygula kapalı olsa bile Galaxy DIAG’ı açmak DIAG iznini yeniden uygular**; kapalı kalması için bir sonraki ölçüme kadar uygulamayı açmayın.

## Arayüz ve Desteklenen Diller

Material 3 ile sistem varsayılanı/açık/koyu tema, **Material You** dinamik renkleri ve tam ekran arama/kopyalama destekli **Açık kaynak lisansları** sunar.

### Desteklenen Diller

Uygulama aşağıdaki 10 dili tam olarak destekler. Android 13 ve sonrasında Android’in uygulama başına dil ayarlarından (**Ayarlar → Uygulamalar → Galaxy DIAG → Dil**) uygulama dilini bağımsız olarak seçebilirsiniz.

- İngilizce (`en`)
- Japonca (`ja`)
- Korece (`ko`)
- Basitleştirilmiş Çince (`zh-CN`)
- Geleneksel Çince (`zh-TW`)
- Rusça (`ru`)
- Portekizce (Brezilya) (`pt-BR`)
- Endonezce (`id`)
- Türkçe (`tr`)
- İspanyolca (`es`)

## Pil, Gizlilik ve APK Boyutu

Kalıcı servis, düzenli izleme veya kendi ağ isteği yoktur; root yardımcı süreci yalnızca işlem sırasında çalışır ve hemen sonlanır. Sürüm APK’sı R8 küçültme, gereksiz meta veri temizliği, yalnızca desteklenen 10 dil ve V2/V3 imzalama ile hafif tutulur.

## Lisans ve İlgili Belgeler

Galaxy DIAG [MIT License](../LICENSE) ile lisanslanmıştır. Sorunları [Issues](https://github.com/OneUI-Mods/galaxy-diag/issues) üzerinden bildirin. Resmî bir Samsung uygulaması değildir.

- [Geliştirici kılavuzu (geliştirme, imzalama ve doğrulama)](DEVELOPMENT.md)
- [DIAG davranışı ve ürün yazılımı karşılaştırması](qualcomm-diag-firmware-comparison.md)
- [Derleme ortamı](build-environment.md)

[OneUI Mods uygulama kataloğu](https://github.com/OneUI-Mods)

## Geliştirmeye destek olun

Bu projeyi yararlı bulduysanız çalışmalarıma [GitHub Sponsors](https://github.com/sponsors/ryuya0124) üzerinden destek olabilirsiniz.

[![Geliştirmeye destek olun](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
