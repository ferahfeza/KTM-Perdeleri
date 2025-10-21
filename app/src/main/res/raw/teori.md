# Türk Müziği Frekans Hesaplama ve Spektral Analiz

Bu doküman, `main_V2-Sesli_hotingo.py` ve ilgili kodlarda yapılan temel hesaplamaları ve müzik teorisi parametrelerini özetler.

## 1. Ahenk Frekansları

| Ahenk         | Frekans (Hz) $f_0$ |
|---------------|--------------|
| Bolahenk      | 440.00       |
| Sipürde       | 391.14       |
| Müstahzen     | 371.21       |
| Yıldız        | 352.29       |
| Kız           | 329.99       |
| Kız Mabeyn    | 313.17       |
| Mansur        | 293.34       |
| Mansur Mabeyn | 278.39       |
| Şah           | 260.77       |
| Davud         | 247.48       |
| Davud Mabeyn  | 234.86       |

## 2. Koma Sistemi

- Bir oktav: 53 koma
- Her koma: $2^{1/53}$ oranında frekans artışı
- Koma frekansı: $f_0 \times 2^{koma\_num/53}$

## 3. Rast Makamı Dizisi

| Perde     | Koma No | Formül                        |
|-----------|---------|-------------------------------|
| Rast      | 22      | $f_0 \times 2^{22/53}$        |
| Dügah     | 31      | $f_0 \times 2^{31/53}$        |
| Segah     | 39      | $f_0 \times 2^{39/53}$        |
| Çargah    | 44      | $f_0 \times 2^{44/53}$        |
| Neva      | 53      | $f_0 \times 2^{53/53}$        |
| Hüseyni   | 62      | $f_0 \times 2^{62/53}$        |
| Eviç      | 70      | $f_0 \times 2^{70/53}$        |
| Gerdaniye | 75      | $f_0 \times 2^{75/53}$        |

## 4. Hüseyni Makamı Dizisi

| Perde     | Koma No | Formül                        |
|-----------|---------|-------------------------------|
| Dügah     | 31      | $f_0 \times 2^{31/53}$        |
| Segah     | 39      | $f_0 \times 2^{39/53}$        |
| Çargah    | 44      | $f_0 \times 2^{44/53}$        |
| Neva      | 53      | $f_0 \times 2^{53/53}$        |
| Hüseyni   | 62      | $f_0 \times 2^{62/53}$        |
| Eviç      | 70      | $f_0 \times 2^{70/53}$        |
| Gerdaniye | 75      | $f_0 \times 2^{75/53}$        |
| Muhayyer  | 84      | $f_0 \times 2^{84/53}$        |

## 5. Spektral Analiz

- Sinyal: Seçilen perdelerin sinüs dalgalarının toplamı
- FFT ile spektrum çıkarılır
- En yüksek genlikli frekans ve karşılık gelen perde bulunur

## 6. Kullanılan Kütüphaneler
- numpy: Matematiksel işlemler, dizi ve sinyal üretimi
- matplotlib: Grafik çizimi
- tkinter: Arayüz
- sounddevice: Ses çalma (isteğe bağlı)

---
Bu doküman, kodda yapılan müzik teorisi hesaplamalarını ve kullanılan parametreleri özetler. Herhangi bir perde için frekans hesaplamak için ilgili formülü kullanabilirsiniz.