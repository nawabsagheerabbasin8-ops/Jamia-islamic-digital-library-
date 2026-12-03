package com.example.data.model

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import java.io.ByteArrayOutputStream

object SeedCatalog {

    val defaultSections: List<LibrarySection> = listOf(
        LibrarySection("section_1", 1L, "عامہ سال اول", "العامة السنة الأولى", "Aamma Year 1", "درسِ نظامی درجہ عامہ سال اول: صرف، نحو، فقہ اور بنیادی عربی کتب", true),
        LibrarySection("section_2", 2L, "عامہ سال دوم", "العامة السنة الثانية", "Aamma Year 2", "درسِ نظامی درجہ عامہ سال دوم: علمِ نحو، منطق، اصولِ فقہ اور عربی ادب", true),
        LibrarySection("section_3", 3L, "خاصہ سال اول", "الخاصة السنة الأولى", "Khassa Year 1", "درسِ نظامی درجہ خاصہ سال اول: فقہِ حنفی، بلاغت، اصولِ تفسیر اور سیرت", true),
        LibrarySection("section_4", 4L, "خاصہ سال دوم", "الخاصة السنة الثانية", "Khassa Year 2", "درسِ نظامی درجہ خاصہ سال دوم: ہدایہ، نور الانوار، مختصر المعانی اور ادب", true),
        LibrarySection("section_5", 5L, "عالیہ سال اول", "العالية السنة الأولى", "Aaliya Year 1", "درسِ نظامی درجہ عالیہ سال اول: تفسیرِ جلالین، ہدایہ ثالث، حسامی اور عقائد", true),
        LibrarySection("section_6", 6L, "عالیہ سال دوم", "العالية السنة الثانية", "Aaliya Year 2", "درسِ نظامی درجہ عالیہ سال دوم: تفسیرِ بیضاوی، مشکوٰۃ المصابیح اور اصولِ حدیث", true),
        LibrarySection("section_7", 7L, "عالمیہ سال اول", "العالمية السنة الأولى", "Aalamiya Year 1", "درسِ نظامی درجہ عالمیہ سال اول: شرح معانی الآثار، موطا امام مالک اور تفسیر", true),
        LibrarySection("section_8", 8L, "عالمیہ سال دوم", "العالمية السنة الثانية", "Aalamiya Year 2", "درسِ نظامی دورۂ حدیث شریف: صحیح بخاری، صحیح مسلم، ترمذی، ابوداؤد، نسائی اور ابن ماجہ", true),
        LibrarySection("section_9", 9L, "مختلف کتابیں نوٹس و شروحات", "كتب متنوعة ومذكرات وشروح", "Miscellaneous Books, Notes & Commentaries", "درسی کتب کی اردو و عربی شروحات، خلاصہ جات، فتاویٰ اور امتحانی نوٹس", true)
    )

    val defaultDuas: List<MasnoonDua> = listOf(
        MasnoonDua(
            id = "dua_wake_up",
            titleUrdu = "صبح بیدار ہونے کی دعا",
            titleEnglish = "Dua Upon Waking Up",
            arabicText = "اَلْحَمْدُ لِلّٰہِ الَّذِیْ اَحْیَانَا بَعْدَ مَا اَمَاتَنَا وَاِلَیْہِ النُّشُوْرُ",
            urduTranslation = "تمام تعریفیں اللہ کے لیے ہیں جس نے ہمیں موت (نیند) کے بعد زندگی عطا فرمائی اور اسی کی طرف لوٹ کر جانا ہے۔",
            reference = "صحیح البخاری، کتاب الدعوات، حدیث 6312",
            methodUrdu = "نیند سے بیدار ہو کر آنکھیں ملتے ہوئے اور مسکراتے ہوئے یہ دعا پڑھیں۔",
            category = "صبح و شام"
        ),
        MasnoonDua(
            id = "dua_sleep",
            titleUrdu = "سونے سے پہلے کی دعا",
            titleEnglish = "Dua Before Sleeping",
            arabicText = "اَللّٰہُمَّ بِاسْمِکَ اَمُوْتُ وَاَحْیَا",
            urduTranslation = "اے اللہ! میں تیرے ہی نام کے ساتھ مرتا (سوتا) ہوں اور تیرے ہی نام سے زندہ رہتا (جاگتا) ہوں۔",
            reference = "صحیح البخاری، کتاب الدعوات، حدیث 6314",
            methodUrdu = "باوضو ہو کر، بستر جھاڑ کر، دائیں کروٹ لیٹ کر یہ دعا پڑھیں اور تین قل پڑھ کر جسم پر دم کریں۔",
            category = "صبح و شام"
        ),
        MasnoonDua(
            id = "dua_before_meal",
            titleUrdu = "کھانا کھانے سے پہلے کی دعا",
            titleEnglish = "Dua Before Eating",
            arabicText = "بِسْمِ اللّٰہِ وَعَلٰی بَرَکَۃِ اللّٰہِ",
            urduTranslation = "اللہ کے نام سے اور اللہ کی برکت پر (کھانا شروع کرتا ہوں)۔",
            reference = "المستدرک للحاکم، حدیث 7069 / سنن ابی داؤد",
            methodUrdu = "دونوں ہاتھ دھو کر دسترخوان پر بیٹھیں اور دائیں ہاتھ سے کھانے سے پہلے یہ دعا پڑھیں۔ بھول جائیں تو یاد آنے پر 'بِسْمِ اللّٰہِ اَوَّلَہٗ وَاٰخِرَہٗ' پڑھیں۔",
            category = "روزمرہ"
        ),
        MasnoonDua(
            id = "dua_after_meal",
            titleUrdu = "کھانا کھانے کے بعد کی دعا",
            titleEnglish = "Dua After Eating",
            arabicText = "اَلْحَمْدُ لِلّٰہِ الَّذِیْ اَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مِنَ الْمُسْلِمِیْنَ",
            urduTranslation = "تمام تعریفیں اللہ کے لیے ہیں جس نے ہمیں کھلایا، پلایا اور ہمیں مسلمانوں میں سے بنایا۔",
            reference = "سنن الترمذی، کتاب الدعوات، حدیث 3457",
            methodUrdu = "کھانے سے فارغ ہو کر برتن صاف کریں، اللہ کا شکر ادا کریں اور یہ دعا پڑھیں۔",
            category = "روزمرہ"
        ),
        MasnoonDua(
            id = "dua_enter_home",
            titleUrdu = "گھر میں داخل ہونے کی دعا",
            titleEnglish = "Dua Entering Home",
            arabicText = "بِسْمِ اللّٰہِ وَلَجْنَا وَبِسْمِ اللّٰہِ خَرَجْنَا وَعَلٰی رَبِّنَا تَوَکَّلْنَا",
            urduTranslation = "اللہ کے نام سے ہم داخل ہوئے اور اللہ کے نام سے نکلے اور اپنے رب ہی پر ہم نے بھروسہ کیا۔",
            reference = "سنن ابی داؤد، کتاب الادب، حدیث 5096",
            methodUrdu = "گھر میں داخل ہوتے وقت دایاں قدم اندر رکھیں، یہ دعا پڑھیں اور گھر والوں کو سلام کریں۔",
            category = "گھر و مسجد"
        ),
        MasnoonDua(
            id = "dua_leave_home",
            titleUrdu = "گھر سے نکلنے کی دعا",
            titleEnglish = "Dua Leaving Home",
            arabicText = "بِسْمِ اللّٰہِ تَوَکَّلْتُ عَلَی اللّٰہِ لَا حَوْلَ وَلَا قُوَّۃَ اِلَّا بِاللّٰہِ",
            urduTranslation = "اللہ کے نام سے (نکلتا ہوں)، میں نے اللہ پر بھروسہ کیا، نیکی کی طاقت اور گناہ سے بچنے کی قوت صرف اللہ ہی کی توفیق سے ہے۔",
            reference = "سنن ابی داؤد، حدیث 5095 / الترمذی 3426",
            methodUrdu = "گھر سے باہر قدم رکھتے وقت یہ دعا پڑھنے والے کو اللہ کی طرف سے ہدایت، کفایت اور حفاظت عطا ہوتی ہے۔",
            category = "گھر و مسجد"
        ),
        MasnoonDua(
            id = "dua_enter_mosque",
            titleUrdu = "مسجد میں داخل ہونے کی دعا",
            titleEnglish = "Dua Entering Mosque",
            arabicText = "اَللّٰہُمَّ افْتَحْ لِیْ اَبْوَابَ رَحْمَتِکَ",
            urduTranslation = "اے اللہ! میرے لیے اپنی رحمت کے دروازے کھول دے۔",
            reference = "صحیح مسلم، کتاب صلاۃ المسافرین، حدیث 713",
            methodUrdu = "مسجد میں پہلے دایاں پاؤں رکھیں، درود شریف پڑھیں اور یہ دعا پڑھ کر داخل ہوں۔",
            category = "گھر و مسجد"
        ),
        MasnoonDua(
            id = "dua_leave_mosque",
            titleUrdu = "مسجد سے نکلنے کی دعا",
            titleEnglish = "Dua Leaving Mosque",
            arabicText = "اَللّٰہُمَّ اِنِّیْ اَسْئَلُکَ مِنْ فَضْلِکَ",
            urduTranslation = "اے اللہ! بے شک میں تجھ سے تیرے فضل کا سوال کرتا ہوں۔",
            reference = "صحیح مسلم، حدیث 713",
            methodUrdu = "مسجد سے نکلتے وقت پہلے بایاں پاؤں باہر رکھیں، درود شریف پڑھیں اور یہ دعا پڑھیں۔",
            category = "گھر و مسجد"
        ),
        MasnoonDua(
            id = "dua_travel",
            titleUrdu = "سفر کی دعا",
            titleEnglish = "Dua for Traveling",
            arabicText = "سُبْحَانَ الَّذِیْ سَخَّرَ لَنَا ہٰذَا وَمَا کُنَّا لَہٗ مُقْرِنِیْنَ وَاِنَّا اِلٰی رَبِّنَا لَمُنْقَلِبُوْنَ",
            urduTranslation = "پاک ہے وہ ذات جس نے اس سواری کو ہمارے بس میں کر دیا حالانکہ ہم اسے قابو کرنے والے نہ تھے، اور بے شک ہمیں اپنے رب کی طرف لوٹ کر جانا ہے۔",
            reference = "القرآن الکریم (الزخرف 13-14) / صحیح مسلم 1342",
            methodUrdu = "سواری پر بیٹھتے وقت تین بار 'اَللّٰہُ اَکْبَرُ' اور 'بِسْمِ اللّٰہِ' کہہ کر یہ دعا پڑھیں۔",
            category = "سفر و موسم"
        ),
        MasnoonDua(
            id = "dua_rain",
            titleUrdu = "بارش کے وقت کی دعا",
            titleEnglish = "Dua When It Rains",
            arabicText = "اَللّٰہُمَّ صَیِّبًا نَافِعًا",
            urduTranslation = "اے اللہ! اسے نفع بخش اور برکت والی بارش بنا دے۔",
            reference = "صحیح البخاری، کتاب الاستسقاء، حدیث 1032",
            methodUrdu = "جب بارش برسنا شروع ہو تو آسمان کی طرف دیکھ کر یا ہاتھ اٹھا کر یہ دعا مانگیں، کیونکہ بارش کے وقت دعا قبول ہوتی ہے۔",
            category = "سفر و موسم"
        ),
        MasnoonDua(
            id = "dua_distress",
            titleUrdu = "پریشانی اور مشکلات سے نجات کی دعا",
            titleEnglish = "Dua for Relief from Distress",
            arabicText = "لَا اِلٰہَ اِلَّا اَنْتَ سُبْحَانَکَ اِنِّیْ کُنْتُ مِنَ الظّٰلِمِیْنَ",
            urduTranslation = "تیرے سوا کوئی معبود نہیں، تو پاک ہے، بے شک مجھ سے خطا ہوئی۔",
            reference = "القرآن الکریم (الانبیاء 87) / سنن الترمذی 3505",
            methodUrdu = "ہر غم، مصیبت اور مشکل کے وقت وضو کر کے دو رکعت صلوٰۃ الحاجت پڑھیں اور کثرت سے یہ آیت کریمہ پڑھیں۔",
            category = "مصائب و مشکلات"
        ),
        MasnoonDua(
            id = "dua_parents",
            titleUrdu = "والدین کے لیے مغفرت اور رحمت کی دعا",
            titleEnglish = "Dua for Parents",
            arabicText = "رَبِّ ارْحَمْہُمَا کَمَا رَبَّیَانِیْ صَغِیْرًا",
            urduTranslation = "اے میرے رب! ان دونوں (والدین) پر رحم فرما جیسا کہ انہوں نے مجھے بچپن میں محبت سے پالا۔",
            reference = "القرآن الکریم، سورۃ بنی اسرائیل، آیت 24",
            methodUrdu = "ہر فرض نماز کے بعد اور دن میں بار بار والدین کی صحت، عافیت اور مغفرت کے لیے یہ قرآنی دعا پڑھیں۔",
            category = "اہلِ خانہ"
        ),
        MasnoonDua(
            id = "dua_knowledge",
            titleUrdu = "علمِ نافع میں اضافے کی دعا",
            titleEnglish = "Dua for Increase in Knowledge",
            arabicText = "رَبِّ زِدْنِیْ عِلْمًا — اَللّٰہُمَّ انْفَعْنِیْ بِمَا عَلَّمْتَنِیْ وَعَلِّمْنِیْ مَا یَنْفَعُنِیْ وَزِدْنِیْ عِلْمًا",
            urduTranslation = "اے میرے رب! میرے علم میں اضافہ فرما۔ اے اللہ! جو علم تو نے مجھے عطا کیا ہے اس سے مجھے نفع دے، مجھے وہ علم سکھا جو میرے لیے نفع بخش ہو اور میرے علم میں برکت و اضافہ فرما۔",
            reference = "القرآن الکریم (طٰہٰ 114) / سنن الترمذی 3599",
            methodUrdu = "مطالعہ اور سبق شروع کرنے سے پہلے باوضو ہو کر خشوع کے ساتھ پڑھیں۔",
            category = "طلبِ علم"
        ),
        MasnoonDua(
            id = "dua_istikharah_summary",
            titleUrdu = "خیر و برکت اور آسانی کی دعا",
            titleEnglish = "Dua for Ease in Tasks",
            arabicText = "اَللّٰہُمَّ لَا سَہْلَ اِلَّا مَا جَعَلْتَہٗ سَہْلًا وَاَنْتَ تَجْعَلُ الْحَزْنَ اِذَا شِئْتَ سَہْلًا",
            urduTranslation = "اے اللہ! کوئی کام آسان نہیں مگر جسے تو آسان کر دے، اور جب تو چاہے مشکل کو بھی آسان فرما دیتا ہے۔",
            reference = "صحیح ابن حبان، حدیث 974",
            methodUrdu = "امتحان، درسِ نظامی کے مشکل اسباق یا کسی بھی اہم کام کے آغاز پر پڑھیں۔",
            category = "طلبِ علم"
        )
    )

    val defaultTasbeehPresets: List<TasbeehPreset> = listOf(
        TasbeehPreset("tasbeeh_subhanallah", "سبحان اللہ", "سُبْحَانَ اللّٰہِ", "اللہ ہر عیب سے پاک ہے", 33L, "تسبیحات فاطمہ"),
        TasbeehPreset("tasbeeh_alhamdulillah", "الحمدللہ", "اَلْحَمْدُ لِلّٰہِ", "تمام تعریفیں اللہ کے لیے ہیں", 33L, "تسبیحات فاطمہ"),
        TasbeehPreset("tasbeeh_allahuakbar", "اللہ اکبر", "اَللّٰہُ اَکْبَرُ", "اللہ سب سے بڑا ہے", 34L, "تسبیحات فاطمہ"),
        TasbeehPreset("tasbeeh_istighfar", "استغفار شریف", "اَسْتَغْفِرُ اللّٰہَ رَبِّیْ مِنْ کُلِّ ذَنْبٍ وَّاَتُوْبُ اِلَیْہِ", "میں اللہ سے اپنے تمام گناہوں کی معافی مانگتا ہوں اور اس کی طرف توبہ کرتا ہوں", 100L, "توبہ و استغفار"),
        TasbeehPreset("tasbeeh_durood", "درودِ ابراہیمی / درودِ پاک", "اَللّٰہُمَّ صَلِّ عَلٰی مُحَمَّدٍ وَّعَلٰی اٰلِ مُحَمَّدٍ", "اے اللہ! حضرت محمد ﷺ اور آپ کی آل پر رحمت نازل فرما", 100L, "درود شریف"),
        TasbeehPreset("tasbeeh_kalima", "کلمہ طیبہ", "لَا اِلٰہَ اِلَّا اللّٰہُ مُحَمَّدٌ رَّسُوْلُ اللّٰہِ ﷺ", "اللہ کے سوا کوئی معبود نہیں، حضرت محمد ﷺ اللہ کے رسول ہیں", 100L, "اذکار"),
        TasbeehPreset("tasbeeh_morning_evening", "صبح و شام کا مسنون ذکر", "بِسْمِ اللّٰہِ الَّذِیْ لَا یَضُرُّ مَعَ اسْمِہٖ شَیْءٌ فِی الْاَرْضِ وَلَا فِی السَّمَاءِ وَہُوَ السَّمِیْعُ الْعَلِیْمُ", "اللہ کے نام سے جس کی برکت سے زمین و آسمان کی کوئی چیز نقصان نہیں پہنچا سکتی", 3L, "صبح و شام کے اذکار"),
        TasbeehPreset("tasbeeh_hawqala", "لا حول ولا قوۃ الا باللہ", "لَا حَوْلَ وَلَا قُوَّۃَ اِلَّا بِاللّٰہِ الْعَلِیِّ الْعَظِیْمِ", "نیکی کی طاقت اور برائی سے بچنے کی قوت صرف اللہ بزرگ و برتر ہی سے ہے", 100L, "مسنون اذکار"),
        TasbeehPreset("tasbeeh_tawhid", "تیسرا کلمہ / تسبیحِ عظیم", "سُبْحَانَ اللّٰہِ وَبِحَمْدِہٖ سُبْحَانَ اللّٰہِ الْعَظِیْمِ", "اللہ اپنی حمد کے ساتھ پاک ہے، اللہ عظمت والا پاک ہے", 100L, "مسنون اذکار")
    )

    val defaultArticles: List<IslamicArticle> = listOf(
        IslamicArticle(
            id = "art_ilm_fazilat",
            titleUrdu = "طلبِ علمِ دین کی فضیلت قرآن و حدیث کی روشنی میں",
            summaryUrdu = "علمِ دین حاصل کرنا ہر مسلمان پر فرض ہے اور علمائے کرام انبیائے کرام علیہم السلام کے وارث ہیں۔",
            bodyUrdu = "اللہ تبارک و تعالیٰ نے قرآنِ مجید میں ارشاد فرمایا: 'قُلْ ہَلْ یَسْتَوِی الَّذِیْنَ یَعْلَمُوْنَ وَالَّذِیْنَ لَا یَعْلَمُوْنَ' (کیا علم والے اور بے علم برابر ہو سکتے ہیں؟)۔ نبی کریم ﷺ نے فرمایا: 'مَنْ یُّرِدِ اللّٰہُ بِہٖ خَیْرًا یُّفَقِّہْہُ فِی الدِّیْنِ' یعنی اللہ جس کے ساتھ بھلائی کا ارادہ فرماتا ہے اسے دین کی سمجھ عطا فرماتا ہے۔ درسِ نظامی کے طلبہ کو چاہیے کہ اخلاصِ نیت، ادبِ استاذ اور باقاعدہ مطالعے کو اپنا شعار بنائیں۔",
            authorName = "دارالافتاء و شعبہ تصنیف جامعہ",
            category = "طلبِ علم"
        ),
        IslamicArticle(
            id = "art_namaz_ahmiyat",
            titleUrdu = "پنج وقتہ نماز کی پابندی اور مستند اوقات کا خیال",
            summaryUrdu = "نماز دین کا ستون ہے اور اسے اس کے مقررہ وقت پر ادا کرنا مومن کی پہچان ہے۔",
            bodyUrdu = "قرآن مجید میں ارشاد ہے: 'اِنَّ الصَّلٰوۃَ کَانَتْ عَلَی الْمُؤْمِنِیْنَ کِتٰبًا مَّوْقُوْتًا'۔ یعنی بے شک نماز مسلمانوں پر وقت مقررہ کے ساتھ فرض ہے۔ فقہِ حنفی اور دعوتِ اسلامی کے مستند اوقاتِ نماز کے مطابق فجر، ظہر، عصر، مغرب اور عشاء کی ادائیگی باجماعت کرنا ایمان کی تازگی اور دنیا و آخرت کی کامیابی کا ضامن ہے۔",
            authorName = "شعبہ اوقاتِ نماز و فقہ",
            category = "نماز و عبادات"
        ),
        IslamicArticle(
            id = "art_kanzul_iman",
            titleUrdu = "ترجمہ کنزالایمان کی علمی و ایمانی انفرادیت",
            summaryUrdu = "اعلیٰ حضرت امام احمد رضا خان رحمۃ اللہ علیہ کے اردو ترجمے کنزالایمان کی خصوصیات کا تعارف۔",
            bodyUrdu = "ترجمہ کنزالایمان اردو زبان میں قرآنِ مجید کا وہ شاہکار ترجمہ ہے جس میں اللہ تعالیٰ کی شانِ الوہیت اور انبیائے کرام علیہم السلام کی تعظیم و توقیر کا ہر مقام پر مکمل لحاظ رکھا گیا ہے۔ طلبہ و عوام کو چاہیے کہ روزانہ کم از کم ایک رکوع ترجمہ کنزالایمان کے ساتھ تلاوت کریں۔",
            authorName = "شعبہ علومِ القرآن",
            category = "قرآن فہمی"
        )
    )

    val defaultAnnouncements: List<Announcement> = listOf(
        Announcement(
            id = "ann_welcome",
            titleUrdu = "جامعہ اسلامی ڈیجیٹل لائبریری کا باقاعدہ آغاز",
            messageUrdu = "الحمدللہ! تمام طلبہ اور عام صارفین کے لیے درسِ نظامی کے 9 درجات کی کتب، قرآن مجید مع کنزالایمان اور مستند نماز ٹائم ٹیبل ایپ میں شامل کر دیا گیا ہے۔",
            type = "general"
        ),
        Announcement(
            id = "ann_friday",
            titleUrdu = "جمعۃ المبارک کی خصوصی یاد دہانی",
            messageUrdu = "جمعہ کے دن غسل، خوشبو، سورۃ الکہف کی تلاوت اور کثرت سے درود شریف پڑھنے کا اہتمام فرمائیں۔",
            type = "prayer"
        )
    )

    fun createSampleCurriculumPdfBytes(
        titleUrdu: String,
        authorUrdu: String,
        sectionTitle: String,
        summaryLines: List<String>
    ): ByteArray {
        val document = PdfDocument()
        val pageInfo1 = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page1 = document.startPage(pageInfo1)
        drawIslamicPdfPage(
            canvas = page1.canvas,
            header = sectionTitle,
            title = titleUrdu,
            author = authorUrdu,
            bodyLines = summaryLines,
            pageNumber = 1
        )
        document.finishPage(page1)

        val pageInfo2 = PdfDocument.PageInfo.Builder(595, 842, 2).create()
        val page2 = document.startPage(pageInfo2)
        drawIslamicPdfPage(
            canvas = page2.canvas,
            header = titleUrdu,
            title = "درسِ اول — مقدمہ و اہم مباحث",
            author = "جامعہ اسلامی ڈیجیٹل لائبریری",
            bodyLines = listOf(
                "بِسْمِ اللّٰہِ الرَّحْمٰنِ الرَّحِیْمِ",
                "اَلْحَمْدُ لِلّٰہِ رَبِّ الْعٰلَمِیْنَ وَالصَّلٰوۃُ وَالسَّلَامُ عَلٰی خَاتَمِ النَّبِیِّیْنَ۔",
                "1۔ علمِ دین کی نیت خالص اللہ کی رضا کے لیے ہونی چاہیے۔",
                "2۔ سبق سے پہلے مطالعہ اور سبق کے بعد تکرار کامیابی کی کنجی ہے۔",
                "3۔ اس کتاب کا مکمل نصاب جامعہ کے اساتذہ کی نگرانی میں پڑھایا جاتا ہے۔",
                "مزید کتب اور مکمل شروحات ایڈمن کنٹرول پینل کے ذریعے اپ لوڈ کی جا سکتی ہیں۔"
            ),
            pageNumber = 2
        )
        document.finishPage(page2)

        val baos = ByteArrayOutputStream()
        document.writeTo(baos)
        document.close()
        return baos.toByteArray()
    }

    private fun drawIslamicPdfPage(
        canvas: Canvas,
        header: String,
        title: String,
        author: String,
        bodyLines: List<String>,
        pageNumber: Int
    ) {
        canvas.drawColor(Color.parseColor("#FBF9F4"))
        val borderPaint = Paint().apply {
            color = Color.parseColor("#0D4A2E")
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawRect(28f, 28f, 567f, 814f, borderPaint)

        val goldPaint = Paint().apply {
            color = Color.parseColor("#C99A2E")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRect(38f, 38f, 557f, 804f, goldPaint)

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0D4A2E")
            textSize = 16f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(header, 297.5f, 85f, headerPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#15201B")
            textSize = 24f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(title, 297.5f, 145f, titlePaint)

        val authorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#7D5D0F")
            textSize = 15f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(author, 297.5f, 182f, authorPaint)

        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#15201B")
            textSize = 15f
            textAlign = Paint.Align.RIGHT
        }
        var y = 250f
        bodyLines.forEach { line ->
            canvas.drawText(line, 530f, y, bodyPaint)
            y += 38f
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4A6356")
            textSize = 12f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("صفحہ $pageNumber — جامعہ اسلامی ڈیجیٹل لائبریری", 297.5f, 785f, footerPaint)
    }
}
