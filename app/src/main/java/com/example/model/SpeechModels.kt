package com.example.model

enum class MuqaddimahStyle(
  val label: String,
  val subtitle: String,
  val arabic: String,
  val latin: String,
  val translation: String,
) {
  LENGKAP(
    label = "Lengkap (Standar)",
    subtitle = "Alhamdulillahi rabbil 'alamin wa bihi nasta'in…",
    arabic = "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ، وَبِهِ نَسْتَعِيْنُ عَلَى أُمُوْرِ الدُّنْيَا وَالدِّيْنِ، وَالصَّلَاةُ وَالسَّلَامُ عَلَى أَشْرَفِ الْأَنْبِيَاءِ وَالْمُرْسَلِيْنَ، سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِيْنَ، أَمَّا بَعْدُ.",
    latin = "Alhamdulillahi rabbil 'alamin, wa bihi nasta'inu 'ala umurid-dunya wad-din, wash-shalatu was-salamu 'ala asyrafil anbiya-i wal mursalin, sayyidina Muhammadin wa 'ala alihi wa shahbihi ajma'in. Amma ba'du.",
    translation = "Segala puji bagi Allah Tuhan semesta alam, kepada-Nya kami memohon pertolongan atas urusan dunia dan agama. Shalawat serta salam semoga tercurah kepada semulia-mulia nabi dan rasul, junjungan kita Nabi Muhammad SAW beserta keluarga dan seluruh sahabatnya. Adapun setelah itu…",
  ),
  RINGKAS(
    label = "Ringkas (Anak Pemula)",
    subtitle = "Cocok untuk anak TK / SD kelas awal",
    arabic = "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ، وَالصَّلَاةُ وَالسَّلَامُ عَلَى رَسُوْلِ اللّٰهِ، أَمَّا بَعْدُ.",
    latin = "Alhamdulillahi rabbil 'alamin, wash-shalatu was-salamu 'ala rasulillah, sayyidina Muhammadin wa 'ala alihi wa shahbihi ajma'in. Amma ba'du.",
    translation = "Segala puji bagi Allah Tuhan seluruh alam, shalawat dan salam semoga tercurah kepada Rasulullah SAW, keluarga, dan sahabatnya. Adapun setelah itu…",
  ),
  PILDACIL(
    label = "Pildacil (Resmi Lomba)",
    subtitle = "Pembukaan lengkap disertai syahadat & shalawat",
    arabic = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ، اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ، وَبِهِ نَسْتَعِيْنُ عَلَى أُمُوْرِ الدُّنْيَا وَالدِّيْنِ، أَشْهَدُ أَنْ لَا إِلٰهَ إِلَّا اللّٰهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا رَسُوْلُ اللّٰهِ، اَللّٰهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِيْنَ، أَمَّا بَعْدُ.",
    latin = "Bismillahirrahmanirrahim. Alhamdulillahi rabbil 'alamin, wa bihi nasta'inu 'ala umurid-dunya wad-din. Asyhadu alla ilaha illallah, wa asyhadu anna Muhammadar-rasulullah. Allahumma shalli 'ala sayyidina Muhammad wa 'ala alihi wa shahbihi ajma'in. Amma ba'du.",
    translation = "Dengan menyebut nama Allah Yang Maha Pengasih lagi Maha Penyayang. Segala puji bagi Allah Tuhan semesta alam, kepada-Nya kami memohon pertolongan dalam urusan dunia dan agama. Aku bersaksi tiada Tuhan selain Allah dan Nabi Muhammad utusan Allah. Ya Allah limpahkan shalawat kepada junjungan kami Nabi Muhammad beserta keluarga dan sahabatnya. Adapun setelah itu…",
  ),
}

data class SambutanConfig(
  val speakerName: String = "",
  val kiaiName: String = "Bapak Kiai Fulan",
  val eventName: String = "",
  val includeUstaz: Boolean = true,
  val includeJuri: Boolean = true,
  val includeHadirin: Boolean = true,
  val includeTeman: Boolean = true,
  val muqaddimahStyle: MuqaddimahStyle = MuqaddimahStyle.LENGKAP,
) {
  fun buildSambutanLines(speechTitle: String): List<String> {
    val lines = mutableListOf<String>()
    val kiaiDisplay = kiaiName.trim().ifBlank { "Bapak Kiai Fulan" }

    if (includeUstaz) {
      lines += "Yang kami hormati dan muliakan, Al-Mukarrom $kiaiDisplay, beserta para alim ulama, kiai, ustaz dan ustazah yang kami ta'dzimi."
    }
    if (includeJuri) {
      lines += "Yang terhormat Dewan Juri yang arif dan bijaksana, Bapak/Ibu Kepala Sekolah, Bapak dan Ibu Guru, serta segenap panitia pelaksana yang kami hormati."
    }
    if (includeHadirin) {
      lines += "Yang terhormat Bapak-bapak, Ibu-ibu, para orang tua wali santri, serta segenap hadirin wal hadirat rahimakumullah."
    }
    if (includeTeman) {
      lines += "Serta tidak ketinggalan, teman-teman, kakak-kakak, dan adik-adikku yang sholeh dan sholehah yang saya cintai dan banggakan karena Allah."
    }
    if (lines.isEmpty()) {
      lines += "Yang terhormat Al-Mukarrom $kiaiDisplay, Bapak-bapak, Ibu-ibu, serta seluruh hadirin wal hadirat rahimakumullah."
    }

    val cleanSpeaker = speakerName.trim()
    val cleanEvent = eventName.trim()
    val intro = buildString {
      append("Pertama-tama, marilah kita panjatkan puji dan syukur ke hadirat Allah SWT yang telah melimpahkan rahmat, taufik, dan kesehatan sehingga kita dapat berkumpul")
      if (cleanEvent.isNotEmpty()) {
        append(" dalam acara $cleanEvent")
      }
      append(" dalam keadaan sehat wal 'afiat. ")
      append("Shalawat serta salam semoga senantiasa tercurah kepada baginda Nabi Muhammad SAW, yang syafaatnya kita nantikan di hari kiamat kelak. ")
      if (cleanSpeaker.isNotEmpty()) {
        append("Perkenalkan, nama saya $cleanSpeaker. ")
      }
      append("Pada kesempatan yang berbahagia ini, izinkan saya menyampaikan pidato singkat berjudul \"$speechTitle\".")
    }
    lines += intro
    return lines
  }
}

data class Speech(
  val id: Int,
  val number: Int,
  val title: String,
  val category: String,
  val level: String,
  val durationMinutes: Int,
  val dalilArabic: String,
  val dalilLatin: String,
  val dalilTranslation: String,
  val paragraphs: List<String>,
  val closingPantun: String,
)

data class UserPreferences(
  val sambutanConfig: SambutanConfig = SambutanConfig(),
  val favoriteIds: Set<Int> = emptySet(),
  val practicedIds: Set<Int> = emptySet(),
  val fontSizeSp: Float = 17f,
  val showArabic: Boolean = true,
  val showStageCues: Boolean = true,
  val lastReadId: Int? = null,
)
