# UnbraX Limbs (Forge 1.12.2)

Kesilebilen kol ve bacaklar. Metamorph / Blockbuster / McLib ile birlikte çalışır (hepsi oyunda `mods` klasöründe olmalı).

## Jar'ı GitHub'da derleme
1. Bu klasörün **tüm içeriğini** (`.github` klasörü ve `gradlew` dahil) yeni bir GitHub deposuna yükle.
2. Depoda **Actions** sekmesi -> "Build UnbraX Limbs" çalışır (push yapınca otomatik, ya da "Run workflow").
3. Bitince çalışma sayfasının altındaki **Artifacts -> UnbraX-Limbs-jar** dosyasını indir, içinden `UnbraX-Limbs-2.5.0.jar` çıkar.
4. Bu jar'ı Blockbuster, McLib ve Metamorph ile birlikte `mods` klasörüne at (sunucuda ve istemcide aynı).

Derleme için Blockbuster/McLib/Metamorph jar'ları GEREKMEZ: bu mod onlarla yansıma (reflection) ile konuşur.

## Oyun içi
- **Kesici**: elde görünmez, envanterde testere ikonu. Oyuncuya vurunca sırayla: sol kol -> sağ bacak -> sağ kol -> sol bacak kopar (10 tick bekleme).
- Kopan uzuv yere düşer, kaybolmaz. **Shift basılı + sağ tık** ile alınır.
- Takmak: kolu **göğüslük**, bacağı **pantolon** slotuna koy (ya da elde sağ tık). En az bir kolun olmalı.
- Survival envanterinin üstündeki sekme (kesici ikonlu) zırh yerine **uzuvlar panelini** açar: boş imleçle dolu yuvaya tıkla = çıkar, imleçte uzuv varken boş yuvaya tıkla = tak.
- Creative'de **UnbraX** sekmesi: kesici + Steve/Alex kol ve bacakları.
- Kolsuzken: blok kırma/koyma, sandık/kapı, eşya kullanma, vurma, eşya atma, yerden alma yok.
- Tek bacak: koşamaz, yürürken otomatik zıplar. Bacak yok: hareket/zıplama yok.
- Ölünce her şey sıfırlanır; takılı yabancı uzuvlar yere düşer.

## Skin kuralları
Uzuv, koptuğu andaki görünüşü taşır: Blockbuster morph ise morphun skini (URL dahil) ve kol tipi (ince/kalın), Metamorph oyuncu morphu ise o oyuncunun skini, morph yoksa oyuncunun kendi skini. Takılınca yalnızca o uzuv bu skinle çizilir, diğer uzuvlar kendi skininde kalır. Kendi uzvunu geri takarsan normale döner.

## Bilinen sınırlar
- Uzuv görselleri: normal oyuncu modeli ve Blockbuster özel modelleri (limb adları `left_arm`, `right_arm`, `left_leg`, `right_leg`). Diğer Metamorph varlık morphlarında görsel değişmez, kurallar yine geçerlidir.
- Birinci şahıs elinde yabancı kol, kendi skininle görünür; eksik kolda el çizilmez.
- Zırh parçaları eksik uzvun yerinde görünmeye devam eder.

## Başkasına uzuv takma ve komut
- Elinde bir kol/bacak varken **eğilip (Shift)** başka bir oyuncuya **sağ tıkla**: o uzuv ona takılır (hedefte o yuva boş olmalı; takan oyuncunun en az bir kolu olmalı, hedefin kolsuz olması sorun değil).
- `/limbs reset <oyuncu> [sol_kol|sag_kol|sol_bacak|sag_bacak]` (kısmi komut adı: `/uzuv`, yalnızca operatör; uzuv adı yazılmazsa dördü de yenilenir): oyuncunun uzuvlarını kendi haline döndürür; takılı yabancı uzuvlar yere düşer.
- Kolu olmayan elde eşya görünmez (birinci ve üçüncü şahıs).
- Creative sekmesinde **Toprak Sol Kol** ve **Toprak Sağ Kol** vardır (toprak dokulu kollar).
