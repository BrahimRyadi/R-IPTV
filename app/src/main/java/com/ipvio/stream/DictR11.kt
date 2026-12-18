package com.ipvio.stream

// T-221: texts of the IBO-style start page and the Live TV preview. Format as in DictT212: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it;
// the remaining languages fall back to English. Written by the assistant; not yet checked by native speakers.

/** Registers the rows of R11. Called once at app start (see Lang.kt). */
fun loadR11Texts() {
    I18nCore.load(DictR11)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("ar"), DictR11Ar)
}

val DictR11 = """
Vollbild¦Full screen¦Tam ekran¦Cijeli ekran¦Cijeli zaslon¦Ceo ekran¦Pantalla completa¦Plein écran¦Schermo intero
Sender, Filme, Serien¦Channels, movies, series¦Kanallar, filmler, diziler¦Kanali, filmovi, serije¦Kanali, filmovi, serije¦Kanali, filmovi, serije¦Canales, películas, series¦Chaînes, films, séries¦Canali, film, serie
Bild, Ton, Menü¦Picture, sound, menu¦Görüntü, ses, menü¦Slika, zvuk, meni¦Slika, zvuk, izbornik¦Slika, zvuk, meni¦Imagen, sonido, menú¦Image, son, menu¦Immagine, audio, menu
"""

/** Arabic column (the format of the other DictAr blocks: German key ¦ text). */
val DictR11Ar = """
Vollbild¦ملء الشاشة
Sender, Filme, Serien¦القنوات والأفلام والمسلسلات
Bild, Ton, Menü¦الصورة والصوت والقائمة
"""
