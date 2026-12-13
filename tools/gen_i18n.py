# -*- coding: utf-8 -*-
# Tek kaynak: her anahtar icin (tr, en, az, ru, es, de, ar). Cikti: assets/i18n.js
import json, re, sys
LANGS = ['tr', 'en', 'az', 'ru', 'es', 'de', 'ar']
NAMES = {'tr': 'Türkçe', 'en': 'English', 'az': 'Azərbaycanca', 'ru': 'Русский', 'es': 'Español', 'de': 'Deutsch', 'ar': 'العربية'}
T = {}
def k(key, tr, en, az, ru, es, de, ar):
    assert key not in T, key
    T[key] = dict(zip(LANGS, (tr, en, az, ru, es, de, ar)))

# ---------- baslik / nav ----------
k('app.title', 'Kick Drops Yardımcısı', 'Kick Drops Helper', 'Kick Drops Köməkçisi', 'Помощник Kick Drops', 'Asistente de Kick Drops', 'Kick-Drops-Helfer', 'مساعد Kick Drops')
k('app.sub', 'Arka planda yayın izler', 'Watches streams in the background', 'Yayımları arxa planda izləyir', 'Смотрит трансляции в фоне', 'Ve directos en segundo plano', 'Sieht Streams im Hintergrund', 'يشاهد البثوث في الخلفية')
k('nav.farm', 'Farm', 'Farm', 'Farm', 'Фарм', 'Farm', 'Farm', 'الفارم')
k('nav.drops', 'Drops', 'Drops', 'Drops', 'Drops', 'Drops', 'Drops', 'Drops')
k('nav.daily', 'Günlük', 'Daily', 'Gündəlik', 'Ежедневно', 'Diario', 'Täglich', 'يومي')
k('daily.title', 'Günlük ödül', 'Daily reward', 'Gündəlik mükafat', 'Ежедневная награда', 'Recompensa diaria', 'Tägliche Belohnung', 'المكافأة اليومية')
k('daily.take', 'Bugünkü ödülü aldım', 'I claimed today\'s reward', 'Bugünkü mükafatı aldım', 'Я забрал награду сегодня', 'Reclamé la recompensa de hoy', 'Heute abgeholt', 'استلمت مكافأة اليوم')
k('daily.taken', 'Bugün alındı ✓ (geri almak için dokun)', 'Claimed today ✓ (tap to undo)', 'Bu gün alındı ✓ (geri almaq üçün toxun)', 'Сегодня получено ✓ (нажмите для отмены)', 'Reclamada hoy ✓ (toca para deshacer)', 'Heute abgeholt ✓ (zum Rückgängig tippen)', 'تم الاستلام اليوم ✓ (اضغط للتراجع)')
k('daily.streak', 'Seri', 'Streak', 'Seriya', 'Серия', 'Racha', 'Serie', 'التتابع')
k('daily.best', 'En iyi', 'Best', 'Ən yaxşı', 'Рекорд', 'Mejor', 'Rekord', 'الأفضل')
k('daily.total', 'Toplam', 'Total', 'Cəmi', 'Всего', 'Total', 'Gesamt', 'المجموع')
k('daily.days', 'gün', 'days', 'gün', 'дн.', 'días', 'Tage', 'أيام')
k('daily.last', 'Son 14 gün', 'Last 14 days', 'Son 14 gün', 'Последние 14 дней', 'Últimos 14 días', 'Letzte 14 Tage', 'آخر 14 يومًا')
k('daily.open', 'Kick\'i aç ve ödülü al', 'Open Kick and claim', 'Kick-i aç və mükafatı al', 'Открыть Kick и забрать', 'Abrir Kick y reclamar', 'Kick öffnen und abholen', 'افتح Kick واستلم')
k('daily.note', 'Ödülü Kick\'te sen kendin alırsın; uygulama otomatik almaz. Burası yalnızca senin işaretlemene göre seriyi tutar, Kick verisi değildir.', 'You claim the reward on Kick yourself; the app never claims it. This only keeps a streak from your own marking and is not Kick data.', 'Mükafatı Kick-də özün alırsan; tətbiq avtomatik almır. Bura yalnız sənin işarələməyinə görə seriyanı saxlayır, Kick məlumatı deyil.', 'Награду вы забираете на Kick сами; приложение ничего не забирает. Здесь лишь серия по вашим отметкам, это не данные Kick.', 'La recompensa la reclamas tú en Kick; la app nunca la reclama. Esto solo guarda una racha según tu marca y no son datos de Kick.', 'Die Belohnung holst du selbst auf Kick ab; die App tut das nie. Hier wird nur eine Serie nach deiner Markierung geführt, keine Kick-Daten.', 'تستلم المكافأة بنفسك على Kick؛ التطبيق لا يستلمها أبدًا. هذا يحفظ التتابع حسب تأشيرك فقط وليس بيانات Kick.')
k('rw.kind.daily', 'Günlük', 'Daily', 'Gündəlik', 'Ежедневная', 'Diaria', 'Täglich', 'يومية')
k('rw.kind.weekly', 'Haftalık', 'Weekly', 'Həftəlik', 'Еженедельная', 'Semanal', 'Wöchentlich', 'أسبوعية')
k('rw.kind.season', 'Sezonluk', 'Seasonal', 'Mövsümi', 'Сезонная', 'De temporada', 'Saisonal', 'موسمية')
k('rw.claimed', 'Alındı ✓', 'Claimed ✓', 'Alındı ✓', 'Получено ✓', 'Reclamada ✓', 'Abgeholt ✓', 'تم الاستلام ✓')
k('rw.ready', 'Açılmaya hazır!', 'Ready to open!', 'Açılmağa hazırdır!', 'Готово к открытию!', '¡Lista para abrir!', 'Bereit zum Öffnen!', 'جاهزة للفتح!')
k('cr.left', '{0} daha izle', 'Watch {0} more', '{0} daha izlə', 'Смотрите ещё {0}', 'Mira {0} más', 'Noch {0} schauen', 'شاهد {0} أخرى')
k('rw.open', "Kick'te aç", 'Open on Kick', "Kick-də aç", 'Открыть на Kick', 'Abrir en Kick', 'Auf Kick öffnen', 'افتح على Kick')
k('rw.resets', 'Sıfırlanır: {0}', 'Resets in {0}', 'Sıfırlanır: {0}', 'Сброс через {0}', 'Se reinicia en {0}', 'Zurücksetzung in {0}', 'يُعاد التعيين بعد {0}')
k('rw.ends', 'Etkinlik bitiyor: {0}', 'Event ends in {0}', 'Tədbir bitir: {0}', 'Событие закончится через {0}', 'El evento termina en {0}', 'Event endet in {0}', 'ينتهي الحدث بعد {0}')
k('rw.odds', 'Şans oranları', 'Odds', 'Şans faizləri', 'Шансы', 'Probabilidades', 'Chancen', 'النسب')
k('rar.common', 'Yaygın', 'Common', 'Adi', 'Обычная', 'Común', 'Gewöhnlich', 'شائع')
k('rar.uncommon', 'Az bulunur', 'Uncommon', 'Az rast gəlinən', 'Необычная', 'Poco común', 'Ungewöhnlich', 'غير شائع')
k('rar.rare', 'Nadir', 'Rare', 'Nadir', 'Редкая', 'Rara', 'Selten', 'نادر')
k('rar.epic', 'Destansı', 'Epic', 'Epik', 'Эпическая', 'Épica', 'Episch', 'ملحمي')
k('rar.legendary', 'Efsanevi', 'Legendary', 'Əfsanəvi', 'Легендарная', 'Legendaria', 'Legendär', 'أسطوري')
k('rar.mythic', 'Mitik', 'Mythic', 'Mifik', 'Мифическая', 'Mítica', 'Mythisch', 'خرافي')
k('rw.recharge', 'Yedek hakkı: {0}', 'Streak saves: {0}', 'Ehtiyat hüququ: {0}', 'Запасы серии: {0}', 'Salvavidas de racha: {0}', 'Serien-Rettungen: {0}', 'فرص الإنقاذ: {0}')
k('rw.loading', "Kick'ten yükleniyor…", 'Loading from Kick…', "Kick-dən yüklənir…", 'Загрузка из Kick…', 'Cargando desde Kick…', 'Lädt von Kick…', 'جارٍ التحميل من Kick…')
k('rw.nodata', "Veri alınamadı. Kick'e giriş yapmış olman gerekir; aşağıdaki manuel takip kullanılabilir.", 'Could not load. You need to be signed in to Kick; the manual tracker below still works.', 'Məlumat alınmadı. Kick-ə daxil olmalısan; aşağıdakı manual izləmə işləyir.', 'Не удалось загрузить. Нужно войти в Kick; ручной трекер ниже работает.', 'No se pudo cargar. Debes iniciar sesión en Kick; el seguimiento manual de abajo funciona.', 'Konnte nicht geladen werden. Du musst bei Kick angemeldet sein; die manuelle Erfassung unten funktioniert.', 'تعذّر التحميل. يجب تسجيل الدخول إلى Kick؛ التتبع اليدوي أدناه يعمل.')
k('rw.note', "Bu bölüm Kick'in kendi verisini gösterir. Kutuları uygulama açmaz; hazır olunca Kick'te kendin açarsın.", "This section shows Kick's own data. The app never opens the cases; when one is ready you open it on Kick yourself.", 'Bu bölmə Kick-in öz məlumatını göstərir. Qutuları tətbiq açmır; hazır olduqda Kick-də özün açırsan.', 'Здесь данные самого Kick. Приложение ничего не открывает; когда кейс готов, вы открываете его на Kick сами.', 'Esta sección muestra los datos propios de Kick. La app nunca abre los cofres; cuando uno esté listo, lo abres tú en Kick.', 'Dieser Bereich zeigt die Daten von Kick. Die App öffnet nie Kisten; wenn eine bereit ist, öffnest du sie selbst auf Kick.', 'يعرض هذا القسم بيانات Kick نفسها. التطبيق لا يفتح الصناديق أبدًا؛ عندما يجهز صندوق تفتحه بنفسك على Kick.')
k('rw.manual', 'Manuel takip', 'Manual tracker', 'Manual izləmə', 'Ручной трекер', 'Seguimiento manual', 'Manuelle Erfassung', 'التتبع اليدوي')
k('alert.rewardTitle', 'Ödül kutusu hazır', 'Reward case ready', 'Mükafat qutusu hazırdır', 'Кейс с наградой готов', 'Cofre de recompensa listo', 'Belohnungskiste bereit', 'صندوق المكافأة جاهز')
k('alert.rewardBody', "{0} açılmaya hazır. Kick'te kendin aç.", '{0} is ready to open. Open it on Kick yourself.', "{0} açılmağa hazırdır. Kick-də özün aç.", '{0} готов к открытию. Откройте его на Kick сами.', '{0} está lista para abrir. Ábrela tú en Kick.', '{0} ist bereit. Öffne sie selbst auf Kick.', '{0} جاهز للفتح. افتحه بنفسك على Kick.')
k('gen.rewardAlerts', 'Ödül kutusu hazır bildirimi', 'Reward case ready alert', 'Mükafat qutusu hazır bildirişi', 'Уведомление о готовом кейсе', 'Aviso de cofre listo', 'Hinweis: Kiste bereit', 'تنبيه جاهزية الصندوق')
k('lvl.title', 'Seviye {0}', 'Level {0}', 'Səviyyə {0}', 'Уровень {0}', 'Nivel {0}', 'Level {0}', 'المستوى {0}')
k('lvl.xp', '{0} / {1} XP', '{0} / {1} XP', '{0} / {1} XP', '{0} / {1} XP', '{0} / {1} XP', '{0} / {1} XP', '{0} / {1} XP')
k('lvl.next', 'Seviye {0} için {1} XP kaldı', '{1} XP to level {0}', 'Səviyyə {0} üçün {1} XP qalıb', 'До уровня {0} осталось {1} XP', '{1} XP para el nivel {0}', 'Noch {1} XP bis Level {0}', '{1} XP متبقية للمستوى {0}')
k('lvl.total', 'Toplam {0} XP', 'Total {0} XP', 'Cəmi {0} XP', 'Всего {0} XP', 'Total {0} XP', 'Gesamt {0} XP', 'المجموع {0} XP')
k('nav.set', 'Ayarlar', 'Settings', 'Ayarlar', 'Настройки', 'Ajustes', 'Einstellungen', 'الإعدادات')

# ---------- ortak butonlar ----------
k('btn.start', 'Başlat', 'Start', 'Başlat', 'Запустить', 'Iniciar', 'Starten', 'ابدأ')
k('btn.stop', 'Durdur', 'Stop', 'Dayandır', 'Остановить', 'Detener', 'Stoppen', 'إيقاف')
k('btn.add', 'Ekle', 'Add', 'Əlavə et', 'Добавить', 'Añadir', 'Hinzufügen', 'إضافة')
k('btn.close', 'Kapat', 'Close', 'Bağla', 'Закрыть', 'Cerrar', 'Schließen', 'إغلاق')
k('btn.copy', 'Kopyala', 'Copy', 'Kopyala', 'Копировать', 'Copiar', 'Kopieren', 'نسخ')
k('btn.clear', 'Temizle', 'Clear', 'Təmizlə', 'Очистить', 'Borrar', 'Löschen', 'مسح')
k('btn.refresh', 'Yenile', 'Refresh', 'Yenilə', 'Обновить', 'Actualizar', 'Aktualisieren', 'تحديث')
k('btn.undo', 'Geri al', 'Undo', 'Geri al', 'Отменить', 'Deshacer', 'Rückgängig', 'تراجع')
k('btn.did', 'Yaptım', 'Done it', 'Etdim', 'Сделано', 'Ya lo hice', 'Erledigt', 'تم'),
k('btn.disable', 'Kapat', 'Turn off', 'Söndür', 'Отключить', 'Desactivar', 'Ausschalten', 'إيقاف')
k('btn.allow', 'İzin ver', 'Allow', 'İcazə ver', 'Разрешить', 'Permitir', 'Erlauben', 'سماح')
k('btn.openSettings', 'Ayarları aç', 'Open settings', 'Ayarları aç', 'Открыть настройки', 'Abrir ajustes', 'Einstellungen öffnen', 'فتح الإعدادات')
k('btn.login', 'Giriş yap', 'Sign in', 'Daxil ol', 'Войти', 'Iniciar sesión', 'Anmelden', 'تسجيل الدخول')
k('btn.logout', 'Çıkış yap', 'Sign out', 'Çıxış et', 'Выйти', 'Cerrar sesión', 'Abmelden', 'تسجيل الخروج')

# ---------- farm ----------
k('pill.stopped', 'Durduruldu', 'Stopped', 'Dayandırıldı', 'Остановлено', 'Detenido', 'Gestoppt', 'متوقف')
k('pill.watching', 'İzleniyor · oynatıcı ilerliyor', 'Watching · player is progressing', 'İzlənilir · oynadıcı irəliləyir', 'Просмотр · плеер идёт', 'Viendo · el reproductor avanza', 'Wird angesehen · Player läuft', 'قيد المشاهدة · المشغّل يتقدّم')
k('pill.offline', 'Yayın çevrimdışı', 'Stream offline', 'Yayım oflayndır', 'Трансляция не в сети', 'Directo sin conexión', 'Stream offline', 'البث غير متصل')
k('pill.paused', 'Duraksadı / yükleniyor', 'Paused / loading', 'Dayandı / yüklənir', 'Пауза / загрузка', 'En pausa / cargando', 'Pausiert / lädt', 'متوقف مؤقتًا / جارٍ التحميل')
k('pill.waitPlayer', 'Oynatıcı bekleniyor', 'Waiting for player', 'Oynadıcı gözlənilir', 'Ожидание плеера', 'Esperando al reproductor', 'Warten auf Player', 'بانتظار المشغّل')
k('stat.verified', 'Oynatıcı doğrulamalı süre', 'Player-verified time', 'Oynadıcı ilə təsdiqlənmiş müddət', 'Время, подтверждённое плеером', 'Tiempo verificado por el reproductor', 'Vom Player bestätigte Zeit', 'الوقت الذي أكّده المشغّل')
k('stat.prev', 'Önceki oturumlar toplamı', 'Total of previous sessions', 'Əvvəlki sessiyaların cəmi', 'Сумма прошлых сессий', 'Total de sesiones anteriores', 'Summe früherer Sitzungen', 'مجموع الجلسات السابقة')
k('stat.res', 'Gerçek çözünürlük', 'Actual resolution', 'Real həll', 'Фактическое разрешение', 'Resolución real', 'Tatsächliche Auflösung', 'الدقة الفعلية')
k('stat.order', 'Yayın sırası', 'Stream order', 'Yayım sırası', 'Порядок трансляций', 'Orden de directos', 'Stream-Reihenfolge', 'ترتيب البثوث')
k('farm.note', "Bu süre, oynatıcının gerçekten ilerlediği saniyelerin toplamıdır; <b>Kick'in onayladığı Drop süresi değildir</b>. Kesin ilerleme için Drops sekmesine bak.",
  "This is the total of the seconds the player really advanced; it is <b>not the Drop time confirmed by Kick</b>. See the Drops tab for the exact progress.",
  "Bu müddət oynadıcının həqiqətən irəlilədiyi saniyələrin cəmidir; <b>Kick-in təsdiqlədiyi Drop müddəti deyil</b>. Dəqiq irəliləyiş üçün Drops bölməsinə bax.",
  "Это сумма секунд, на которые плеер реально продвинулся; это <b>не время Drop, подтверждённое Kick</b>. Точный прогресс смотрите на вкладке Drops.",
  "Es la suma de los segundos que el reproductor avanzó de verdad; <b>no es el tiempo de Drop confirmado por Kick</b>. Consulta la pestaña Drops para el progreso exacto.",
  "Das ist die Summe der Sekunden, die der Player wirklich gelaufen ist; es ist <b>nicht die von Kick bestätigte Drop-Zeit</b>. Den genauen Fortschritt zeigt der Drops-Tab.",
  "هذا مجموع الثواني التي تقدّم فيها المشغّل فعلًا؛ وهو <b>ليس وقت Drop الذي أكّدته Kick</b>. للاطلاع على التقدّم الدقيق افتح تبويب Drops.")
k('farm.active', 'Aktif kampanyalar', 'Active campaigns', 'Aktiv kampaniyalar', 'Активные кампании', 'Campañas activas', 'Aktive Kampagnen', 'الحملات النشطة')
k('pill.nodata', 'veri yok', 'no data', 'məlumat yoxdur', 'нет данных', 'sin datos', 'keine Daten', 'لا بيانات')
k('pill.requesting', 'isteniyor…', 'requesting…', 'sorğulanır…', 'запрос…', 'solicitando…', 'wird angefragt…', 'جارٍ الطلب…')
k('btn.allCamps', 'Tüm kampanyalar →', 'All campaigns →', 'Bütün kampaniyalar →', 'Все кампании →', 'Todas las campañas →', 'Alle Kampagnen →', 'كل الحملات ←')
k('queue.title', 'Yayın sırası', 'Stream queue', 'Yayım növbəsi', 'Очередь трансляций', 'Cola de directos', 'Stream-Warteschlange', 'قائمة البثوث')
k('queue.ph', 'kullanıcıadı (kick.com/…)', 'username (kick.com/…)', 'istifadəçi adı (kick.com/…)', 'имя пользователя (kick.com/…)', 'usuario (kick.com/…)', 'Benutzername (kick.com/…)', 'اسم المستخدم (kick.com/…)')
k('btn.findFromCamp', 'Kampanyadan yayın bul →', 'Find a stream from a campaign →', 'Kampaniyadan yayım tap →', 'Найти трансляцию по кампании →', 'Buscar directo desde una campaña →', 'Stream über Kampagne finden →', 'ابحث عن بث من الحملة ←')
k('queue.note', 'Yayınlar sırayla izlenir. Bir yayın bitince veya çevrimdışı olunca otomatik sıradakine geçilir; çevrimdışı olan yayın 10 dk sonra yeniden denenir. Çalışırken de ekleyip silebilirsin.',
  'Streams are watched in order. When a stream ends or goes offline, the next one starts automatically; an offline stream is retried after 10 min. You can add and remove streams while it runs.',
  'Yayımlar növbə ilə izlənilir. Yayım bitəndə və ya oflayn olanda avtomatik növbətiyə keçilir; oflayn yayım 10 dəq sonra yenidən yoxlanılır. İş zamanı da əlavə edib silə bilərsən.',
  'Трансляции смотрятся по очереди. Когда трансляция заканчивается или уходит офлайн, автоматически включается следующая; офлайн-трансляция проверяется снова через 10 мин. Добавлять и удалять можно во время работы.',
  'Los directos se ven en orden. Cuando uno termina o se desconecta, pasa automáticamente al siguiente; un directo sin conexión se reintenta a los 10 min. Puedes añadir y quitar mientras funciona.',
  'Die Streams werden der Reihe nach angesehen. Endet ein Stream oder geht offline, wird automatisch zum nächsten gewechselt; ein Offline-Stream wird nach 10 Min. erneut versucht. Hinzufügen und Entfernen ist auch während des Betriebs möglich.',
  'تُشاهَد البثوث بالترتيب. عند انتهاء بث أو انقطاعه يُنتقل تلقائيًا إلى التالي، ويُعاد اختبار البث غير المتصل بعد 10 دقائق. يمكنك الإضافة والحذف أثناء التشغيل.')
k('queue.empty', 'Henüz yayın yok. Yukarıya yaz ya da Drops sekmesinden bul.', 'No streams yet. Type one above or find one in the Drops tab.', 'Hələ yayım yoxdur. Yuxarıya yaz və ya Drops bölməsindən tap.', 'Трансляций пока нет. Введите выше или найдите на вкладке Drops.', 'Aún no hay directos. Escribe uno arriba o búscalo en la pestaña Drops.', 'Noch keine Streams. Oben eingeben oder im Drops-Tab finden.', 'لا توجد بثوث بعد. اكتب اسمًا أعلاه أو ابحث في تبويب Drops.')
k('ch.watching', 'İzleniyor', 'Watching', 'İzlənilir', 'Смотрю', 'Viendo', 'Wird angesehen', 'قيد المشاهدة')
k('ch.offline', 'Çevrimdışı', 'Offline', 'Oflayn', 'Офлайн', 'Sin conexión', 'Offline', 'غير متصل')
k('ch.queued', 'Sırada', 'Queued', 'Növbədə', 'В очереди', 'En cola', 'In Warteschlange', 'في الانتظار')
k('alert.needChannel', 'Önce en az bir yayın ekle.', 'Add at least one stream first.', 'Əvvəlcə ən azı bir yayım əlavə et.', 'Сначала добавьте хотя бы одну трансляцию.', 'Primero añade al menos un directo.', 'Füge zuerst mindestens einen Stream hinzu.', 'أضف بثًا واحدًا على الأقل أولًا.')
k('alert.badName', 'Geçerli bir kullanıcı adı yaz.', 'Enter a valid username.', 'Düzgün istifadəçi adı yaz.', 'Введите корректное имя пользователя.', 'Escribe un nombre de usuario válido.', 'Gib einen gültigen Benutzernamen ein.', 'اكتب اسم مستخدم صالحًا.')

# ---------- drops ----------
k('drops.title', 'Drop kampanyaları', 'Drop campaigns', 'Drop kampaniyaları', 'Кампании Drops', 'Campañas de Drops', 'Drop-Kampagnen', 'حملات Drops')
k('btn.refreshKick', "Kick'ten yenile", 'Refresh from Kick', "Kick-dən yenilə", 'Обновить с Kick', 'Actualizar desde Kick', 'Von Kick aktualisieren', 'تحديث من Kick')
k('seg.active', 'Aktif', 'Active', 'Aktiv', 'Активные', 'Activas', 'Aktiv', 'نشطة')
k('seg.done', 'Tamamlanan', 'Completed', 'Tamamlanan', 'Завершённые', 'Completadas', 'Abgeschlossen', 'المكتملة')
k('seg.all', 'Hepsi', 'All', 'Hamısı', 'Все', 'Todas', 'Alle', 'الكل')
k('finder.title', 'Canlı yayınlar', 'Live streams', 'Canlı yayımlar', 'Прямые эфиры', 'Directos', 'Live-Streams', 'البثوث المباشرة')
k('finder.titleFor', '{0} · canlı yayınlar', '{0} · live streams', '{0} · canlı yayımlar', '{0} · прямые эфиры', '{0} · directos', '{0} · Live-Streams', '{0} · البثوث المباشرة')
k('finder.searching', 'Aranıyor… (10–20 sn sürebilir)', 'Searching… (may take 10–20 s)', 'Axtarılır… (10–20 san çəkə bilər)', 'Поиск… (может занять 10–20 с)', 'Buscando… (puede tardar 10–20 s)', 'Suche läuft… (kann 10–20 s dauern)', 'جارٍ البحث… (قد يستغرق 10–20 ثانية)')
k('finder.timeout', 'Zaman aşımı. Tekrar dene.', 'Timed out. Try again.', 'Vaxt bitdi. Yenidən cəhd et.', 'Время ожидания истекло. Повторите.', 'Tiempo agotado. Inténtalo de nuevo.', 'Zeitüberschreitung. Versuche es erneut.', 'انتهت المهلة. حاول مرة أخرى.')
k('finder.unreadable', 'Okunamadı.', 'Could not be read.', 'Oxunmadı.', 'Не удалось прочитать.', 'No se pudo leer.', 'Konnte nicht gelesen werden.', 'تعذّرت القراءة.')
k('finder.found', 'Kategori sayfasından bulundu (en iyi çaba, en üstteki en kalabalık olma eğilimindedir). Eklemeden önce yayının canlı olduğundan emin ol.',
  'Found on the category page (best effort; the top ones tend to be the most popular). Make sure the stream is live before adding it.',
  'Kateqoriya səhifəsindən tapıldı (ən yaxşı cəhd, ən üstdəkilər adətən ən izlənilənlərdir). Əlavə etməzdən əvvəl yayımın canlı olduğundan əmin ol.',
  'Найдено на странице категории (по мере возможности; верхние обычно самые популярные). Перед добавлением убедитесь, что трансляция идёт.',
  'Encontrado en la página de la categoría (mejor esfuerzo; los primeros suelen ser los más vistos). Asegúrate de que el directo esté en vivo antes de añadirlo.',
  'Auf der Kategorieseite gefunden (nach bestem Bemühen; die obersten sind meist die beliebtesten). Stelle vor dem Hinzufügen sicher, dass der Stream live ist.',
  'تم العثور عليه في صفحة الفئة (بأفضل جهد؛ الأعلى عادةً الأكثر مشاهدة). تأكّد أن البث مباشر قبل إضافته.')
k('finder.none', "Yayın bulunamadı (sayfa okunamadı). Ayarlar → Kick'i aç ile elle seçebilirsin.",
  'No stream found (the page could not be read). You can pick one manually via Settings → Open Kick.',
  'Yayım tapılmadı (səhifə oxunmadı). Ayarlar → Kick-i aç ilə əl ilə seçə bilərsən.',
  'Трансляция не найдена (страницу не удалось прочитать). Можно выбрать вручную через Настройки → Открыть Kick.',
  'No se encontró ningún directo (no se pudo leer la página). Puedes elegir uno manualmente en Ajustes → Abrir Kick.',
  'Kein Stream gefunden (Seite nicht lesbar). Du kannst manuell über Einstellungen → Kick öffnen wählen.',
  'لم يُعثر على بث (تعذّرت قراءة الصفحة). يمكنك الاختيار يدويًا عبر الإعدادات ← فتح Kick.')
k('finder.foundElig', 'Yalnızca bu kampanyaya katılan kanallar listelendi. Canlı olanlar üstte; diğerlerinin canlı olup olmadığı doğrulanamadı (çevrimdışıysa farm otomatik atlar).',
  'Only channels that take part in this campaign are listed. Live ones come first; for the others live status could not be verified (Farm skips them automatically if offline).',
  'Yalnız bu kampaniyada iştirak edən kanallar göstərilir. Canlı olanlar yuxarıdadır; digərlərinin canlı olub-olmadığı təsdiqlənmədi (oflayndırsa farm avtomatik keçir).',
  'Показаны только каналы, участвующие в этой кампании. Сначала идут те, что в эфире; для остальных статус эфира проверить не удалось (если канал офлайн, фарм пропустит его сам).',
  'Solo se muestran los canales que participan en esta campaña. Los que están en directo van primero; del resto no se pudo verificar si emiten (Farm los omite solo si están sin conexión).',
  'Es werden nur Kanäle angezeigt, die an dieser Kampagne teilnehmen. Live-Kanäle stehen oben; bei den übrigen ließ sich der Live-Status nicht prüfen (Farm überspringt sie automatisch, wenn sie offline sind).',
  'تُعرض فقط القنوات المشاركة في هذه الحملة. القنوات المباشرة أولًا؛ أما البقية فلم يمكن التحقق من كونها مباشرة (يتجاوزها الفارم تلقائيًا إن كانت غير متصلة).')
k('finder.live', 'Canlı', 'Live', 'Canlı', 'В эфире', 'En directo', 'Live', 'مباشر')
k('finder.unverified', 'Canlı durumu doğrulanamadı', 'Live status not verified', 'Canlı statusu təsdiqlənmədi', 'Статус эфира не проверен', 'Estado en directo sin verificar', 'Live-Status nicht geprüft', 'لم يتم التحقق من حالة البث')
k('finder.added', '✓ Eklendi', '✓ Added', '✓ Əlavə edildi', '✓ Добавлено', '✓ Añadido', '✓ Hinzugefügt', '✓ تمت الإضافة')
k('finder.add', '＋ Ekle', '＋ Add', '＋ Əlavə et', '＋ Добавить', '＋ Añadir', '＋ Hinzufügen', '＋ إضافة')
k('raw.summary', 'Ham yanıt (doğrulama için)', 'Raw response (for verification)', 'Xam cavab (yoxlama üçün)', 'Сырой ответ (для проверки)', 'Respuesta sin procesar (para verificar)', 'Rohantwort (zur Überprüfung)', 'الاستجابة الخام (للتحقق)')
k('btn.copyRaw', 'Ham yanıtı kopyala', 'Copy raw response', 'Xam cavabı kopyala', 'Копировать сырой ответ', 'Copiar respuesta sin procesar', 'Rohantwort kopieren', 'نسخ الاستجابة الخام')
k('raw.sample', 'Örnek ödül alanları:', 'Sample reward fields:', 'Nümunə mükafat sahələri:', 'Примеры полей наград:', 'Campos de recompensa de ejemplo:', 'Beispiel-Belohnungsfelder:', 'أمثلة على حقول المكافآت:')
k('raw.hidden', 'Gizlenen (Emote/Badge olarak tanınmayan) ödüller:', 'Hidden rewards (not recognised as Emote/Badge):', 'Gizlədilən (Emote/Badge kimi tanınmayan) mükafatlar:', 'Скрытые награды (не распознаны как Emote/Badge):', 'Recompensas ocultas (no reconocidas como Emote/Badge):', 'Ausgeblendete Belohnungen (nicht als Emote/Badge erkannt):', 'مكافآت مخفية (لم تُعرَّف كـ Emote/Badge):')
k('drops.note', "Veriler Kick'in kendi sunucusundan, senin oturumunla çekilir; tahmin gösterilmez. Farm çalışırken 5 dakikada bir otomatik yenilenir.",
  "Data is fetched from Kick's own servers with your session; no estimates are shown. It refreshes automatically every 5 minutes while Farm is running.",
  "Məlumatlar Kick-in öz serverindən sənin sessiyanla çəkilir; təxmin göstərilmir. Farm işləyərkən 5 dəqiqədən bir avtomatik yenilənir.",
  'Данные берутся с серверов Kick в вашей сессии; оценки не показываются. Пока работает Фарм, обновление происходит автоматически раз в 5 минут.',
  'Los datos se obtienen de los servidores de Kick con tu sesión; no se muestran estimaciones. Se actualizan automáticamente cada 5 minutos mientras Farm funciona.',
  'Die Daten kommen von Kicks eigenen Servern mit deiner Sitzung; es werden keine Schätzungen angezeigt. Bei laufendem Farm werden sie alle 5 Minuten automatisch aktualisiert.',
  'تُجلب البيانات من خوادم Kick بجلستك؛ ولا تُعرض أي تقديرات. تُحدَّث تلقائيًا كل 5 دقائق أثناء عمل الفارم.')
k('drops.errs', 'Alınamayan: {0}', 'Could not fetch: {0}', 'Alınmayan: {0}', 'Не получено: {0}', 'No se pudo obtener: {0}', 'Nicht abrufbar: {0}', 'تعذّر الجلب: {0}')
k('err.generic', 'hata', 'error', 'xəta', 'ошибка', 'error', 'Fehler', 'خطأ')
k('err.json', 'JSON değil', 'not JSON', 'JSON deyil', 'не JSON', 'no es JSON', 'kein JSON', 'ليس JSON')
k('list.empty', 'Bu filtrede kampanya yok.', 'No campaigns in this filter.', 'Bu filtrdə kampaniya yoxdur.', 'В этом фильтре нет кампаний.', 'No hay campañas en este filtro.', 'Keine Kampagnen in diesem Filter.', 'لا توجد حملات في هذا الفلتر.')
k('drops.noEmote', 'Rozet (Badge) ödülü olan kampanya yok.', 'No campaign has a Badge reward.', 'Badge (nişan) mükafatı olan kampaniya yoxdur.', 'Нет кампаний с наградой Badge (значок).', 'Ninguna campaña tiene recompensa de Badge (insignia).', 'Keine Kampagne mit Badge-Belohnung (Abzeichen).', 'لا توجد حملة بمكافأة Badge (شارة).')
k('drops.unreadable', "Kick yanıtından kampanya okunamadı. Ham yanıtı kopyalayıp Claude'a gönder.", "No campaign could be read from Kick's response. Copy the raw response and send it to Claude.", "Kick cavabından kampaniya oxunmadı. Xam cavabı kopyalayıb Claude-a göndər.", 'Не удалось прочитать кампании из ответа Kick. Скопируйте сырой ответ и отправьте Claude.', 'No se pudo leer ninguna campaña de la respuesta de Kick. Copia la respuesta sin procesar y envíasela a Claude.', 'Aus Kicks Antwort konnte keine Kampagne gelesen werden. Kopiere die Rohantwort und sende sie an Claude.', 'تعذّرت قراءة أي حملة من استجابة Kick. انسخ الاستجابة الخام وأرسلها إلى Claude.')
k('farm.waiting', 'Kampanya verisi bekleniyor…', 'Waiting for campaign data…', 'Kampaniya məlumatı gözlənilir…', 'Ожидание данных кампаний…', 'Esperando datos de campañas…', 'Warte auf Kampagnendaten…', 'بانتظار بيانات الحملات…')
k('farm.none', "İlerlemeye başladığın aktif kampanya yok (%1 ve üzeri). Tüm kampanyalar Drops sekmesinde.", "No active campaign with progress yet (1% or more). All campaigns are in the Drops tab.", "İrəliləməyə başladığın aktiv kampaniya yoxdur (1% və üzəri). Bütün kampaniyalar Drops bölməsindədir.", 'Нет активных кампаний с прогрессом (от 1%). Все кампании на вкладке Drops.', 'No hay campañas activas con progreso (1 % o más). Todas las campañas están en la pestaña Drops.', 'Keine aktive Kampagne mit Fortschritt (ab 1 %). Alle Kampagnen findest du im Drops-Tab.', 'لا توجد حملة نشطة بها تقدّم (1% أو أكثر). كل الحملات في تبويب Drops.')
k('farm.unreadable', 'Kampanya okunamadı', 'Could not read campaigns', 'Kampaniya oxunmadı', 'Не удалось прочитать кампании', 'No se pudieron leer las campañas', 'Kampagnen konnten nicht gelesen werden', 'تعذّرت قراءة الحملات')
k('farm.checkLogin', '. Ayarlar sekmesinden giriş yaptığından emin ol.', '. Make sure you are signed in from the Settings tab.', '. Ayarlar bölməsindən daxil olduğundan əmin ol.', '. Убедитесь, что вы вошли через вкладку «Настройки».', '. Asegúrate de haber iniciado sesión desde la pestaña Ajustes.', '. Stelle sicher, dass du im Einstellungen-Tab angemeldet bist.', '. تأكّد من تسجيل الدخول من تبويب الإعدادات.')
k('camp.done', 'Tamamlandı', 'Completed', 'Tamamlandı', 'Завершено', 'Completada', 'Abgeschlossen', 'مكتملة')
k('camp.ended', 'Bitti', 'Ended', 'Bitdi', 'Закончилась', 'Finalizada', 'Beendet', 'انتهت')
k('camp.soon', 'Yakında', 'Soon', 'Tezliklə', 'Скоро', 'Próximamente', 'Demnächst', 'قريبًا')
k('camp.active', 'Aktif', 'Active', 'Aktiv', 'Активна', 'Activa', 'Aktiv', 'نشطة')
k('left.ended', 'Bitti: {0}', 'Ended: {0}', 'Bitdi: {0}', 'Закончилась: {0}', 'Finalizó: {0}', 'Beendet: {0}', 'انتهت: {0}')
k('left.dh', '{0} gün {1} sa kaldı', '{0} d {1} h left', '{0} gün {1} saat qalıb', 'осталось {0} д {1} ч', 'quedan {0} d {1} h', 'noch {0} T {1} Std.', 'متبقٍّ {0} يوم {1} ساعة')
k('left.h', '{0} saat kaldı', '{0} h left', '{0} saat qalıb', 'осталось {0} ч', 'quedan {0} h', 'noch {0} Std.', 'متبقٍّ {0} ساعة')
k('time.h', '{0} saat', '{0} hr', '{0} saat', '{0} ч', '{0} h', '{0} Std.', '{0} ساعة')
k('time.m', '{0} dakika', '{0} min', '{0} dəqiqə', '{0} мин', '{0} min', '{0} Min.', '{0} دقيقة')
k('unit.min', '{0} dk', '{0} min', '{0} dəq', '{0} мин', '{0} min', '{0} Min.', '{0} د')
k('btn.findLive', 'Canlı yayın bul', 'Find a live stream', 'Canlı yayım tap', 'Найти прямой эфир', 'Buscar directo', 'Live-Stream finden', 'ابحث عن بث مباشر')
k('rw.noProgress', 'ilerleme yok', 'no progress', 'irəliləyiş yoxdur', 'нет прогресса', 'sin progreso', 'kein Fortschritt', 'لا تقدّم')
k('rw.leftDone', 'Kalan süre: Tamamlandı', 'Time left: Completed', 'Qalan müddət: Tamamlandı', 'Осталось: завершено', 'Tiempo restante: completado', 'Verbleibende Zeit: abgeschlossen', 'الوقت المتبقي: مكتمل')
k('rw.left', 'Kalan süre: {0}', 'Time left: {0}', 'Qalan müddət: {0}', 'Осталось: {0}', 'Tiempo restante: {0}', 'Verbleibende Zeit: {0}', 'الوقت المتبقي: {0}')
k('rw.assumed', ' (birim dakika varsayıldı)', ' (unit assumed to be minutes)', ' (vahid dəqiqə qəbul edildi)', ' (единица принята за минуты)', ' (se asumió que la unidad son minutos)', ' (Einheit als Minuten angenommen)', ' (افتُرض أن الوحدة دقائق)')
k('rw.leftUnknown', 'Kalan süre: Kick bildirmiyor', 'Time left: Kick does not report it', 'Qalan müddət: Kick bildirmir', 'Осталось: Kick не сообщает', 'Tiempo restante: Kick no lo indica', 'Verbleibende Zeit: Kick meldet sie nicht', 'الوقت المتبقي: Kick لا تُبلغ عنه')
k('tag.badge', 'Badge', 'Badge', 'Badge', 'Badge', 'Badge', 'Badge', 'Badge')
k('tag.emote', 'Emote', 'Emote', 'Emote', 'Emote', 'Emote', 'Emote', 'Emote')

# ---------- ayarlar ----------
k('acct.title', 'Kick hesabı', 'Kick account', 'Kick hesabı', 'Аккаунт Kick', 'Cuenta de Kick', 'Kick-Konto', 'حساب Kick')
k('acct.in', 'Giriş yapıldı', 'Signed in', 'Daxil olundu', 'Вход выполнен', 'Sesión iniciada', 'Angemeldet', 'تم تسجيل الدخول')
k('acct.out', 'Giriş yapılmadı', 'Not signed in', 'Daxil olunmayıb', 'Вход не выполнен', 'Sesión no iniciada', 'Nicht angemeldet', 'لم يتم تسجيل الدخول')
k('acct.reading', 'Hesap bilgisi okunuyor…', 'Reading account info…', 'Hesab məlumatı oxunur…', 'Чтение данных аккаунта…', 'Leyendo datos de la cuenta…', 'Kontoinformationen werden gelesen…', 'جارٍ قراءة معلومات الحساب…')
k('acct.default', 'Kick hesabı', 'Kick account', 'Kick hesabı', 'Аккаунт Kick', 'Cuenta de Kick', 'Kick-Konto', 'حساب Kick')
k('acct.note', 'Giriş bir kez yapılır, oturum saklanır. E-posta ile giriş önerilir (Google/Apple girişi uygulama içi tarayıcıda engellenebilir). Giriş bittikten sonra ◀ Panel ile geri dön. Farm çalışırken bu ekran sadece mevcut yayını gösterir.',
  'You sign in once and the session is kept. Email sign-in is recommended (Google/Apple sign-in may be blocked in the in-app browser). After signing in, go back with ◀ Panel. While Farm is running, this screen only shows the current stream.',
  'Giriş bir dəfə edilir, sessiya saxlanılır. E-poçtla giriş tövsiyə olunur (Google/Apple girişi tətbiqdaxili brauzerdə bloklana bilər). Giriş bitdikdən sonra ◀ Panel ilə geri qayıt. Farm işləyərkən bu ekran yalnız cari yayımı göstərir.',
  'Вход выполняется один раз, сессия сохраняется. Рекомендуется вход по e-mail (вход через Google/Apple может блокироваться во встроенном браузере). После входа вернитесь кнопкой ◀ Панель. Пока работает Фарм, этот экран показывает только текущую трансляцию.',
  'Inicias sesión una vez y la sesión se guarda. Se recomienda iniciar con correo (el acceso con Google/Apple puede bloquearse en el navegador integrado). Al terminar, vuelve con ◀ Panel. Mientras Farm funciona, esta pantalla solo muestra el directo actual.',
  'Die Anmeldung erfolgt einmalig, die Sitzung bleibt gespeichert. Anmeldung per E-Mail wird empfohlen (Google-/Apple-Login kann im In-App-Browser blockiert sein). Danach mit ◀ Panel zurück. Während Farm läuft, zeigt dieser Bildschirm nur den aktuellen Stream.',
  'تسجّل الدخول مرة واحدة وتُحفظ الجلسة. يُنصح بالدخول بالبريد الإلكتروني (قد يُحظر دخول Google/Apple في المتصفح المدمج). بعد الانتهاء عُد بزر ◀ اللوحة. أثناء عمل الفارم تعرض هذه الشاشة البث الحالي فقط.')
k('confirm.logout', 'Kick oturumu kapatılsın mı?', 'Sign out of Kick?', 'Kick sessiyası bağlansın?', 'Выйти из Kick?', '¿Cerrar la sesión de Kick?', 'Von Kick abmelden?', 'هل تريد تسجيل الخروج من Kick؟')
k('gen.title', 'Genel ayarlar', 'General settings', 'Ümumi ayarlar', 'Общие настройки', 'Ajustes generales', 'Allgemeine Einstellungen', 'الإعدادات العامة')
k('gen.notify', 'Yayın değişince bildirim gönder', 'Notify when the stream changes', 'Yayım dəyişəndə bildiriş göndər', 'Уведомлять при смене трансляции', 'Notificar cuando cambie el directo', 'Bei Stream-Wechsel benachrichtigen', 'إشعار عند تغيّر البث')
k('gen.sound', 'Arayüz sesleri', 'Interface sounds', 'İnterfeys səsləri', 'Звуки интерфейса', 'Sonidos de la interfaz', 'Oberflächentöne', 'أصوات الواجهة')
k('gen.accent', 'Vurgu rengi', 'Accent color', 'Vurğu rəngi', 'Акцентный цвет', 'Color de acento', 'Akzentfarbe', 'لون التمييز')
k('cel.title', 'Rozet tamamlandı', 'Badge completed', 'Nişan tamamlandı', 'Значок получен', 'Insignia completada', 'Abzeichen abgeschlossen', 'اكتملت الشارة')
k('coll.title', 'Rozet koleksiyonu', 'Badge collection', 'Nişan kolleksiyası', 'Коллекция значков', 'Colección de insignias', 'Abzeichen-Sammlung', 'مجموعة الشارات')
k('coll.note', "Kick'in verdiği ilerleme verisinde alınmış görünen rozetler.", "Badges that show as claimed in Kick's progress data.", 'Kick-in verdiyi irəliləyiş məlumatında alınmış görünən nişanlar.', 'Значки, отмеченные как полученные в данных прогресса Kick.', 'Insignias que figuran como obtenidas en los datos de progreso de Kick.', 'Abzeichen, die in den Fortschrittsdaten von Kick als erhalten gelten.', 'الشارات التي تظهر كمستلمة في بيانات تقدّم Kick.')
k('live.near', 'En yakın rozet', 'Closest badge', 'Ən yaxın nişan', 'Ближайший значок', 'Insignia más cercana', 'Nächstes Abzeichen', 'أقرب شارة')
k('sheet.camp', 'Kampanya', 'Campaign', 'Kampaniya', 'Кампания', 'Campaña', 'Kampagne', 'الحملة')
k('sheet.cat', 'Kategori', 'Category', 'Kateqoriya', 'Категория', 'Categoría', 'Kategorie', 'الفئة')
k('sheet.end', 'Bitiş', 'Ends', 'Bitmə', 'Окончание', 'Finaliza', 'Endet', 'ينتهي')
k('sheet.units', 'Birim', 'Units', 'Vahid', 'Единицы', 'Unidades', 'Einheiten', 'الوحدات')
k('sheet.start', 'Başlangıç', 'Starts', 'Başlanğıc', 'Начало', 'Inicio', 'Beginn', 'البداية')
k('sheet.created', 'Kampanya oluşturuldu', 'Campaign created', 'Kampaniya yaradıldı', 'Кампания создана', 'Campaña creada', 'Kampagne erstellt', 'تم إنشاء الحملة')
k('sheet.got', 'Rozet alındı', 'Badge received', 'Nişan alındı', 'Значок получен', 'Insignia recibida', 'Abzeichen erhalten', 'تم استلام الشارة')
k('sheet.gotDet', '{0} (uygulama tespit etti)', '{0} (detected by the app)', '{0} (tətbiq aşkarladı)', '{0} (обнаружено приложением)', '{0} (detectado por la app)', '{0} (von der App erkannt)', '{0} (اكتشفها التطبيق)')
k('sheet.gotNone', 'Kick bu saati vermiyor', 'Kick does not provide this time', 'Kick bu saatı vermir', 'Kick не предоставляет это время', 'Kick no proporciona esta hora', 'Kick liefert diese Zeit nicht', 'لا توفر Kick هذا الوقت')
k('sheet.src', 'Tarih ve saatler Kick’in kendi kampanya verisinden alınır; cihaz saat dilimine göre gösterilir.', 'Dates and times come from Kick’s own campaign data and are shown in your device time zone.', 'Tarix və saatlar Kick-in öz kampaniya məlumatından alınır və cihazın saat qurşağı ilə göstərilir.', 'Даты и время берутся из данных кампании Kick и показаны в часовом поясе устройства.', 'Las fechas y horas provienen de los datos de campaña de Kick y se muestran en la zona horaria del dispositivo.', 'Datum und Uhrzeit stammen aus den Kampagnendaten von Kick und werden in der Zeitzone des Geräts angezeigt.', 'التواريخ والأوقات مأخوذة من بيانات حملة Kick وتُعرض بتوقيت جهازك.')
k('alert.newTitle', 'Yeni rozet kampanyası', 'New badge campaign', 'Yeni nişan kampaniyası', 'Новая кампания со значком', 'Nueva campaña de insignia', 'Neue Abzeichen-Kampagne', 'حملة شارة جديدة')
k('alert.newBody', '{0} · {1}', '{0} · {1}', '{0} · {1}', '{0} · {1}', '{0} · {1}', '{0} · {1}', '{0} · {1}')
k('alert.doneTitle', 'Rozet tamamlandı', 'Badge completed', 'Nişan tamamlandı', 'Значок получен', 'Insignia completada', 'Abzeichen abgeschlossen', 'اكتملت الشارة')
k('alert.doneBody', '{0} · {1}', '{0} · {1}', '{0} · {1}', '{0} · {1}', '{0} · {1}', '{0} · {1}', '{0} · {1}')
k('gen.badgeAlerts', 'Rozet bildirimleri (yeni kampanya, tamamlanan rozet)', 'Badge alerts (new campaign, completed badge)', 'Nişan bildirişləri (yeni kampaniya, tamamlanan nişan)', 'Уведомления о значках (новая кампания, полученный значок)', 'Avisos de insignias (nueva campaña, insignia completada)', 'Abzeichen-Hinweise (neue Kampagne, abgeschlossenes Abzeichen)', 'تنبيهات الشارات (حملة جديدة، شارة مكتملة)')
k('finder.addAll', '＋ Hepsini ekle', '＋ Add all', '＋ Hamısını əlavə et', '＋ Добавить все', '＋ Añadir todos', '＋ Alle hinzufügen', '＋ إضافة الكل')
k('wk.title', 'Son 7 gün', 'Last 7 days', 'Son 7 gün', 'Последние 7 дней', 'Últimos 7 días', 'Letzte 7 Tage', 'آخر 7 أيام')
k('wk.note', 'Yalnızca uygulamanın doğruladığı izleme süresi; Kick’in onayladığı süre değildir.', 'Only watch time verified by the app, not time confirmed by Kick.', 'Yalnız tətbiqin təsdiqlədiyi izləmə müddəti; Kick-in təsdiqlədiyi müddət deyil.', 'Только время просмотра, проверенное приложением, а не подтверждённое Kick.', 'Solo el tiempo verificado por la app, no el confirmado por Kick.', 'Nur von der App verifizierte Wiedergabezeit, nicht von Kick bestätigt.', 'وقت المشاهدة الذي تحقق منه التطبيق فقط، وليس المؤكد من Kick.')
k('wk.total', 'Toplam', 'Total', 'Cəmi', 'Всего', 'Total', 'Gesamt', 'المجموع')
k('gen.theme', 'Tema', 'Theme', 'Tema', 'Тема', 'Tema', 'Design', 'السمة')
k('theme.dark', 'Koyu', 'Dark', 'Tünd', 'Тёмная', 'Oscuro', 'Dunkel', 'داكن')
k('theme.black', 'Saf siyah', 'Pure black', 'Qara', 'Чёрная', 'Negro', 'Schwarz', 'أسود')
k('theme.light', 'Açık', 'Light', 'Açıq', 'Светлая', 'Claro', 'Hell', 'فاتح')
k('drops.search', 'Kampanya veya oyun ara…', 'Search campaign or game…', 'Kampaniya və ya oyun axtar…', 'Поиск кампании или игры…', 'Buscar campaña o juego…', 'Kampagne oder Spiel suchen…', 'ابحث عن حملة أو لعبة…')
k('sort.smart', 'Önerilen', 'Suggested', 'Tövsiyə olunan', 'Рекомендуемые', 'Sugerido', 'Empfohlen', 'مقترح')
k('sort.pct', 'İlerleme', 'Progress', 'İrəliləyiş', 'Прогресс', 'Progreso', 'Fortschritt', 'التقدم')
k('sort.end', 'Bitiş tarihi', 'End date', 'Bitmə tarixi', 'Дата окончания', 'Fecha de fin', 'Enddatum', 'تاريخ الانتهاء')
k('sort.az', 'A–Z', 'A–Z', 'A–Z', 'А–Я', 'A–Z', 'A–Z', 'أ–ي')
k('q.ok', 'Rozet için uygun', 'Eligible for a badge', 'Nişan üçün uyğundur', 'Подходит для значка', 'Apto para insignia', 'Für Abzeichen geeignet', 'مؤهل للحصول على شارة')
k('q.cat', 'Kategoriye bağlı', 'Depends on category', 'Kateqoriyadan asılıdır', 'Зависит от категории', 'Depende de la categoría', 'Hängt von der Kategorie ab', 'يعتمد على الفئة')
k('q.no', 'Aktif rozet kampanyalarında yok', 'Not in any active badge campaign', 'Aktiv nişan kampaniyalarında yoxdur', 'Нет в активных кампаниях со значками', 'No está en campañas de insignias activas', 'In keiner aktiven Abzeichen-Kampagne', 'غير موجود في حملات الشارات النشطة')
k('gen.offline', 'Çevrimdışı yayını yeniden deneme süresi', 'Retry delay for an offline stream', 'Oflayn yayımı yenidən yoxlama müddəti', 'Через сколько повторять офлайн-трансляцию', 'Espera para reintentar un directo sin conexión', 'Wartezeit für erneuten Versuch bei Offline-Stream', 'مدة إعادة محاولة البث غير المتصل')
k('gen.drops', 'Kampanya verisini yenileme (farm çalışırken)', 'Campaign data refresh (while Farm runs)', 'Kampaniya məlumatını yeniləmə (farm işləyərkən)', 'Обновление данных кампаний (во время фарма)', 'Actualización de datos de campañas (con Farm activo)', 'Aktualisierung der Kampagnendaten (bei laufendem Farm)', 'تحديث بيانات الحملات (أثناء عمل الفارم)')
k('gen.note', "Değişiklikler çalışan farm'a birkaç saniye içinde uygulanır.", 'Changes reach a running Farm within a few seconds.', 'Dəyişikliklər işləyən farm-a bir neçə saniyə ərzində tətbiq olunur.', 'Изменения применяются к работающему фарму за несколько секунд.', 'Los cambios llegan a un Farm en marcha en unos segundos.', 'Änderungen wirken sich innerhalb weniger Sekunden auf einen laufenden Farm aus.', 'تُطبَّق التغييرات على الفارم العامل خلال ثوانٍ.')
k('gen.lang', 'Dil', 'Language', 'Dil', 'Язык', 'Idioma', 'Sprache', 'اللغة')
k('setup.title', 'Ekran kapalıyken çalışması için', 'To keep working with the screen off', 'Ekran bağlı olanda işləməsi üçün', 'Чтобы работало при выключенном экране', 'Para que funcione con la pantalla apagada', 'Damit es bei ausgeschaltetem Bildschirm läuft', 'لكي يعمل والشاشة مطفأة')
k('setup.battery', 'Pil optimizasyonu kapalı', 'Battery optimization off', 'Batareya optimallaşdırması söndürülüb', 'Оптимизация батареи отключена', 'Optimización de batería desactivada', 'Akku-Optimierung aus', 'تحسين البطارية متوقف')
k('setup.batteryD', 'Arka planda kesintisiz çalışması için gerekli', 'Required to run uninterrupted in the background', 'Arxa planda fasiləsiz işləməsi üçün lazımdır', 'Нужно для непрерывной работы в фоне', 'Necesario para funcionar sin interrupciones en segundo plano', 'Nötig für unterbrechungsfreien Betrieb im Hintergrund', 'مطلوب للعمل دون انقطاع في الخلفية')
k('setup.notif', 'Bildirim izni', 'Notification permission', 'Bildiriş icazəsi', 'Разрешение на уведомления', 'Permiso de notificaciones', 'Benachrichtigungsberechtigung', 'إذن الإشعارات')
k('setup.notifD', '"Arka plan izleme" bildirimi görünmeli', 'The "Background watching" notification must be visible', '"Arxa plan izləmə" bildirişi görünməlidir', 'Уведомление «Фоновый просмотр» должно быть видно', 'La notificación «Vigilancia en segundo plano» debe verse', 'Die Benachrichtigung „Hintergrundbetrieb“ muss sichtbar sein', 'يجب أن يظهر إشعار «المشاهدة في الخلفية»')
k('setup.restrict', 'Pil tasarrufu: Kısıtlama yok', 'Battery saver: No restrictions', 'Batareya qənaəti: Məhdudiyyət yoxdur', 'Экономия заряда: без ограничений', 'Ahorro de batería: sin restricciones', 'Energiesparen: Keine Einschränkungen', 'توفير البطارية: بلا قيود')
k('setup.restrictD', 'Uygulama ayarları → Pil tasarrufu → Kısıtlama yok', 'App settings → Battery saver → No restrictions', 'Tətbiq ayarları → Batareya qənaəti → Məhdudiyyət yoxdur', 'Настройки приложения → Экономия заряда → Без ограничений', 'Ajustes de la app → Ahorro de batería → Sin restricciones', 'App-Einstellungen → Energiesparen → Keine Einschränkungen', 'إعدادات التطبيق ← توفير البطارية ← بلا قيود')
k('setup.autostart', 'Otomatik başlatma açık', 'Autostart on', 'Avtomatik başlatma açıqdır', 'Автозапуск включён', 'Inicio automático activado', 'Autostart an', 'التشغيل التلقائي مفعّل')
k('setup.autostartD', 'Uygulama ayarları → Otomatik başlatma', 'App settings → Autostart', 'Tətbiq ayarları → Avtomatik başlatma', 'Настройки приложения → Автозапуск', 'Ajustes de la app → Inicio automático', 'App-Einstellungen → Autostart', 'إعدادات التطبيق ← التشغيل التلقائي')
k('setup.lock', 'Son uygulamalarda kilitli', 'Locked in recent apps', 'Son tətbiqlərdə kilidlidir', 'Закреплено в недавних приложениях', 'Bloqueada en aplicaciones recientes', 'In den letzten Apps gesperrt', 'مقفل في التطبيقات الأخيرة')
k('setup.lockD', 'Son uygulamalar ekranında kartı aşağı çekip kilitle', 'In the recent apps screen, pull the card down and lock it', 'Son tətbiqlər ekranında kartı aşağı çəkib kilidlə', 'На экране недавних приложений потяните карточку вниз и закрепите', 'En la pantalla de apps recientes, baja la tarjeta y bloquéala', 'Auf dem Bildschirm der letzten Apps die Karte nach unten ziehen und sperren', 'في شاشة التطبيقات الأخيرة اسحب البطاقة للأسفل وثبّتها')
k('setup.done', 'Tamamlandı', 'Done', 'Tamamlandı', 'Готово', 'Hecho', 'Erledigt', 'تم')
k('setup.count', '{0}/{1} tamamlandı', '{0}/{1} done', '{0}/{1} tamamlandı', '{0}/{1} выполнено', '{0}/{1} hechos', '{0}/{1} erledigt', 'اكتمل {0}/{1}')
k('setup.note', 'Pil ve bildirim durumu sistemden otomatik okunur. Diğerleri telefonda otomatik algılanamaz; yaptığında "Yaptım"a bas. Durumlar uygulama kapanıp açılsa da saklanır.',
  'Battery and notification status is read from the system automatically. The others cannot be detected on the phone; tap "Done it" when you have done them. States are kept even if the app is closed and reopened.',
  'Batareya və bildiriş statusu sistemdən avtomatik oxunur. Digərləri telefonda avtomatik aşkarlanmır; etdikdə "Etdim"ə bas. Statuslar tətbiq bağlanıb açılsa da saxlanılır.',
  'Состояние батареи и уведомлений считывается из системы автоматически. Остальное на телефоне определить нельзя; когда сделаете, нажмите «Сделано». Состояния сохраняются и после перезапуска приложения.',
  'El estado de la batería y las notificaciones se lee automáticamente del sistema. Lo demás no se puede detectar en el teléfono; pulsa «Ya lo hice» cuando lo hagas. Los estados se conservan aunque cierres y abras la app.',
  'Akku- und Benachrichtigungsstatus werden automatisch aus dem System gelesen. Die übrigen Punkte lassen sich am Telefon nicht erkennen; tippe auf „Erledigt“, wenn du sie gemacht hast. Die Stände bleiben auch nach Schließen und Öffnen der App erhalten.',
  'تُقرأ حالة البطارية والإشعارات من النظام تلقائيًا. أما البقية فلا يمكن اكتشافها على الهاتف؛ اضغط «تم» بعد تنفيذها. تُحفظ الحالات حتى بعد إغلاق التطبيق وفتحه.')
k('diag.title', 'Tanılama (sandık / ödül günlüğü)', 'Diagnostics (chest / reward log)', 'Diaqnostika (sandıq / mükafat jurnalı)', 'Диагностика (сундук / журнал наград)', 'Diagnóstico (cofre / registro de recompensas)', 'Diagnose (Truhe / Belohnungsprotokoll)', 'التشخيص (الصندوق / سجل المكافآت)')
k('diag.note', "Günlük sandık özelliği için Kick'in hangi isteği kullandığını yakalar.", 'Captures which request Kick uses for the daily chest feature.', 'Gündəlik sandıq xüsusiyyəti üçün Kick-in hansı sorğunu istifadə etdiyini tutur.', 'Фиксирует, какой запрос Kick использует для ежедневного сундука.', 'Captura qué petición usa Kick para la función del cofre diario.', 'Erfasst, welche Anfrage Kick für die tägliche Truhe verwendet.', 'يلتقط الطلب الذي تستخدمه Kick لميزة الصندوق اليومي.')
k('diag.li1', "Aşağıdan <b>Kick'i aç (gelişmiş)</b>'e bas", 'Tap <b>Open Kick (advanced)</b> below', "Aşağıdan <b>Kick-i aç (qabaqcıl)</b> düyməsinə bas", 'Нажмите ниже <b>Открыть Kick (расширенно)</b>', 'Pulsa abajo <b>Abrir Kick (avanzado)</b>', 'Tippe unten auf <b>Kick öffnen (erweitert)</b>', 'اضغط أدناه على <b>فتح Kick (متقدم)</b>')
k('diag.li2', 'Kick\'te sandık simgesine dokun, paneli aç, biraz bekle', 'In Kick tap the chest icon, open the panel and wait a moment', 'Kick-də sandıq ikonasına toxun, paneli aç, bir az gözlə', 'В Kick коснитесь значка сундука, откройте панель и немного подождите', 'En Kick toca el icono del cofre, abre el panel y espera un momento', 'Tippe in Kick auf das Truhen-Symbol, öffne das Panel und warte kurz', 'في Kick المس أيقونة الصندوق وافتح اللوحة وانتظر قليلًا')
k('diag.li3', "<b>◀ Panel</b> ile dön, <b>Günlüğü yenile</b> → <b>Kopyala</b> ve Claude'a yapıştır", 'Go back with <b>◀ Panel</b>, tap <b>Refresh log</b> → <b>Copy</b> and paste it to Claude', '<b>◀ Panel</b> ilə qayıt, <b>Jurnalı yenilə</b> → <b>Kopyala</b> və Claude-a yapışdır', 'Вернитесь кнопкой <b>◀ Панель</b>, нажмите <b>Обновить журнал</b> → <b>Копировать</b> и вставьте Claude', 'Vuelve con <b>◀ Panel</b>, pulsa <b>Actualizar registro</b> → <b>Copiar</b> y pégalo a Claude', 'Mit <b>◀ Panel</b> zurück, <b>Protokoll aktualisieren</b> → <b>Kopieren</b> und an Claude senden', 'عُد بزر <b>◀ اللوحة</b> ثم اضغط <b>تحديث السجل</b> ← <b>نسخ</b> والصقه في Claude')
k('btn.openKickAdv', "Kick'i aç (gelişmiş)", 'Open Kick (advanced)', 'Kick-i aç (qabaqcıl)', 'Открыть Kick (расширенно)', 'Abrir Kick (avanzado)', 'Kick öffnen (erweitert)', 'فتح Kick (متقدم)')
k('btn.refreshLog', 'Günlüğü yenile', 'Refresh log', 'Jurnalı yenilə', 'Обновить журнал', 'Actualizar registro', 'Protokoll aktualisieren', 'تحديث السجل')
k('net.empty', 'Henüz kayıt yok.', 'No records yet.', 'Hələ qeyd yoxdur.', 'Записей пока нет.', 'Aún no hay registros.', 'Noch keine Einträge.', 'لا توجد سجلات بعد.')
k('elog.title', 'Hata günlüğü', 'Error log', 'Xəta jurnalı', 'Журнал ошибок', 'Registro de errores', 'Fehlerprotokoll', 'سجل الأخطاء')
k('elog.note', "Çökme, oynatıcı ve ağ hataları otomatik kaydedilir (en fazla ~200 KB). Sorun olursa <b>İndirilenlere kaydet</b> ya da <b>Kopyala</b> ile Claude'a gönder.",
  'Crashes, player and network errors are saved automatically (up to ~200 KB). If something goes wrong, send it to Claude with <b>Save to Downloads</b> or <b>Copy</b>.',
  'Çökmə, oynadıcı və şəbəkə xətaları avtomatik qeyd olunur (ən çox ~200 KB). Problem olarsa <b>Yükləmələrə yaz</b> və ya <b>Kopyala</b> ilə Claude-a göndər.',
  'Сбои, ошибки плеера и сети сохраняются автоматически (до ~200 КБ). При проблеме отправьте Claude через <b>Сохранить в «Загрузки»</b> или <b>Копировать</b>.',
  'Los fallos y errores del reproductor y de red se guardan automáticamente (hasta ~200 KB). Si hay un problema, envíaselo a Claude con <b>Guardar en Descargas</b> o <b>Copiar</b>.',
  'Abstürze sowie Player- und Netzwerkfehler werden automatisch gespeichert (bis ca. 200 KB). Bei Problemen sende sie mit <b>In Downloads speichern</b> oder <b>Kopieren</b> an Claude.',
  'تُحفظ الأعطال وأخطاء المشغّل والشبكة تلقائيًا (حتى ~200 كيلوبايت). عند حدوث مشكلة أرسلها إلى Claude عبر <b>حفظ في التنزيلات</b> أو <b>نسخ</b>.')
k('btn.saveDl', 'İndirilenlere kaydet', 'Save to Downloads', 'Yükləmələrə yaz', 'Сохранить в «Загрузки»', 'Guardar en Descargas', 'In Downloads speichern', 'حفظ في التنزيلات')
k('elog.none', 'Kayıtlı hata yok.', 'No errors recorded.', 'Qeydə alınmış xəta yoxdur.', 'Ошибок нет.', 'No hay errores registrados.', 'Keine Fehler gespeichert.', 'لا توجد أخطاء مسجّلة.')
k('footer', 'Resmi Kick uygulaması değildir. Sahte izleme olayı veya ödül isteği üretmez; yalnızca yayını gerçekten oynatır.',
  'This is not the official Kick app. It does not fake watch events or reward requests; it only really plays the stream.',
  'Rəsmi Kick tətbiqi deyil. Saxta izləmə hadisəsi və ya mükafat sorğusu yaratmır; yalnız yayımı həqiqətən oynadır.',
  'Это не официальное приложение Kick. Оно не подделывает события просмотра и запросы наград; оно только по-настоящему воспроизводит трансляцию.',
  'No es la aplicación oficial de Kick. No falsifica eventos de visualización ni solicitudes de recompensa; solo reproduce el directo de verdad.',
  'Keine offizielle Kick-App. Sie erzeugt keine gefälschten Zuschauer-Ereignisse oder Belohnungsanfragen; sie spielt den Stream nur wirklich ab.',
  'ليس تطبيق Kick الرسمي. لا يصطنع أحداث مشاهدة ولا طلبات مكافآت؛ بل يشغّل البث فعليًا فقط.')

# ---------- servis / bildirim / native (Java + panel) ----------
k('msg.ready', 'Hazır', 'Ready', 'Hazırdır', 'Готово', 'Listo', 'Bereit', 'جاهز')
k('msg.starting', 'Başlatılıyor…', 'Starting…', 'Başladılır…', 'Запуск…', 'Iniciando…', 'Wird gestartet…', 'جارٍ البدء…')
k('msg.resumed', 'Servis yeniden başlatıldı', 'Service restarted', 'Servis yenidən başladıldı', 'Служба перезапущена', 'Servicio reiniciado', 'Dienst neu gestartet', 'أُعيد تشغيل الخدمة')
k('msg.playing', 'Oynatıcı ilerliyor', 'Player is progressing', 'Oynadıcı irəliləyir', 'Плеер идёт', 'El reproductor avanza', 'Player läuft', 'المشغّل يتقدّم')
k('msg.waiting', 'Oynatıcı bekleniyor…', 'Waiting for player…', 'Oynadıcı gözlənilir…', 'Ожидание плеера…', 'Esperando al reproductor…', 'Warten auf Player…', 'بانتظار المشغّل…')
k('msg.stuck', 'Takıldı, yeniden yükleniyor ({0})', 'Stuck, reloading ({0})', 'Ilişdi, yenidən yüklənir ({0})', 'Завис, перезагрузка ({0})', 'Atascado, recargando ({0})', 'Hängt, wird neu geladen ({0})', 'تعطّل، جارٍ إعادة التحميل ({0})')
k('msg.retry', '{0} → yeniden deneniyor', '{0} → retrying', '{0} → yenidən cəhd edilir', '{0} → повторная попытка', '{0} → reintentando', '{0} → neuer Versuch', '{0} ← إعادة المحاولة')
k('msg.next', '{0} → sıradaki yayına geçildi', '{0} → switched to the next stream', '{0} → növbəti yayıma keçildi', '{0} → переключено на следующую трансляцию', '{0} → se pasó al siguiente directo', '{0} → zum nächsten Stream gewechselt', '{0} ← تم الانتقال إلى البث التالي')
k('msg.netBack', 'Ağ geri geldi, yeniden yükleniyor', 'Network is back, reloading', 'Şəbəkə geri gəldi, yenidən yüklənir', 'Сеть вернулась, перезагрузка', 'La red volvió, recargando', 'Netzwerk ist zurück, wird neu geladen', 'عادت الشبكة، جارٍ إعادة التحميل')
k('msg.netLost', 'Ağ bağlantısı yok, bekleniyor', 'No network connection, waiting', 'Şəbəkə bağlantısı yoxdur, gözlənilir', 'Нет сети, ожидание', 'Sin conexión de red, esperando', 'Keine Netzwerkverbindung, warte', 'لا يوجد اتصال بالشبكة، بالانتظار')
k('msg.stopped', 'Durduruldu', 'Stopped', 'Dayandırıldı', 'Остановлено', 'Detenido', 'Gestoppt', 'تم الإيقاف')
k('why.emptyList', 'Yayın listesi boş', 'The stream list is empty', 'Yayım siyahısı boşdur', 'Список трансляций пуст', 'La lista de directos está vacía', 'Die Stream-Liste ist leer', 'قائمة البثوث فارغة')
k('why.offline', 'Yayın bitti/çevrimdışı: {0}', 'Stream ended/offline: {0}', 'Yayım bitdi/oflayn: {0}', 'Трансляция закончилась/офлайн: {0}', 'Directo terminado/sin conexión: {0}', 'Stream beendet/offline: {0}', 'انتهى البث/غير متصل: {0}')
k('why.unrecoverable', 'Oynatıcı kurtarılamadı: {0}', 'Player could not be recovered: {0}', 'Oynadıcı bərpa edilə bilmədi: {0}', 'Не удалось восстановить плеер: {0}', 'No se pudo recuperar el reproductor: {0}', 'Player konnte nicht wiederhergestellt werden: {0}', 'تعذّر استعادة المشغّل: {0}')
k('why.allTried', '{0} — tüm yayınlar denendi', '{0} — all streams were tried', '{0} — bütün yayımlar sınandı', '{0} — перепробованы все трансляции', '{0} — se probaron todos los directos', '{0} — alle Streams wurden versucht', '{0} — جُرّبت كل البثوث')
k('msg.allWait', '{0} — tüm yayınlar denendi, 5 dk sonra yeniden denenecek', '{0} — all streams were tried, retrying in 5 min', '{0} — bütün yayımlar sınandı, 5 dəq sonra yenidən cəhd ediləcək', '{0} — перепробованы все трансляции, повтор через 5 мин', '{0} — se probaron todos los directos, se reintentará en 5 min', '{0} — alle Streams wurden versucht, neuer Versuch in 5 Min.', '{0} — جُرّبت كل البثوث، ستُعاد المحاولة بعد 5 دقائق')
k('alert.waitTitle', 'Yayınlar bekleniyor', 'Waiting for streams', 'Yayımlar gözlənilir', 'Ожидание трансляций', 'Esperando directos', 'Warte auf Streams', 'بانتظار البثوث')
k('notif.chWatch', 'Arka plan izleme', 'Background watching', 'Arxa plan izləmə', 'Фоновый просмотр', 'Vigilancia en segundo plano', 'Hintergrundbetrieb', 'المشاهدة في الخلفية')
k('notif.chAlert', 'Uyarılar', 'Alerts', 'Xəbərdarlıqlar', 'Оповещения', 'Avisos', 'Hinweise', 'التنبيهات')
k('notif.text', '{0} · oynatıcı doğrulamalı süre {1}{2}', '{0} · player-verified time {1}{2}', '{0} · oynadıcı ilə təsdiqlənmiş müddət {1}{2}', '{0} · время, подтверждённое плеером, {1}{2}', '{0} · tiempo verificado por el reproductor {1}{2}', '{0} · vom Player bestätigte Zeit {1}{2}', '{0} · الوقت المؤكَّد من المشغّل {1}{2}')
k('notif.badge', 'En yakın rozet: {0} · %{1}', 'Closest badge: {0} · {1}%', 'Ən yaxın nişan: {0} · %{1}', 'Ближайший значок: {0} · {1}%', 'Insignia más cercana: {0} · {1}%', 'Nächstes Abzeichen: {0} · {1}%', 'أقرب شارة: {0} · {1}%')
k('alert.switchTitle', 'Yayın değişti', 'Stream changed', 'Yayım dəyişdi', 'Трансляция сменилась', 'Cambió el directo', 'Stream gewechselt', 'تغيّر البث')
k('alert.switchBody', '{0}. Şimdi: {1}', '{0}. Now: {1}', '{0}. İndi: {1}', '{0}. Сейчас: {1}', '{0}. Ahora: {1}', '{0}. Jetzt: {1}', '{0}. الآن: {1}')
k('alert.stopTitle', 'Kick Drops durdu', 'Kick Drops stopped', 'Kick Drops dayandı', 'Kick Drops остановлен', 'Kick Drops se detuvo', 'Kick Drops wurde gestoppt', 'توقّف Kick Drops')
k('bar.panel', '◀ Panel', '◀ Panel', '◀ Panel', '◀ Панель', '◀ Panel', '◀ Panel', '◀ اللوحة')
k('bar.add', '＋ Bu yayını ekle', '＋ Add this stream', '＋ Bu yayımı əlavə et', '＋ Добавить эту трансляцию', '＋ Añadir este directo', '＋ Diesen Stream hinzufügen', '＋ أضف هذا البث')
k('toast.added', '{0} listeye eklendi', '{0} added to the list', '{0} siyahıya əlavə edildi', '{0} добавлен в список', '{0} añadido a la lista', '{0} zur Liste hinzugefügt', 'أُضيف {0} إلى القائمة')
k('toast.openStream', 'Önce bir yayın sayfası aç (kick.com/kullanıcıadı)', 'Open a stream page first (kick.com/username)', 'Əvvəlcə bir yayım səhifəsi aç (kick.com/istifadəçi)', 'Сначала откройте страницу трансляции (kick.com/имя)', 'Primero abre la página de un directo (kick.com/usuario)', 'Öffne zuerst eine Stream-Seite (kick.com/benutzername)', 'افتح صفحة بث أولًا (kick.com/اسم_المستخدم)')
k('toast.needChannel', 'Önce en az bir yayın ekle', 'Add at least one stream first', 'Əvvəlcə ən azı bir yayım əlavə et', 'Сначала добавьте хотя бы одну трансляцию', 'Primero añade al menos un directo', 'Füge zuerst mindestens einen Stream hinzu', 'أضف بثًا واحدًا على الأقل أولًا')
k('toast.copied', 'Kopyalandı', 'Copied', 'Kopyalandı', 'Скопировано', 'Copiado', 'Kopiert', 'تم النسخ')
k('toast.loggedOut', 'Çıkış yapıldı', 'Signed out', 'Çıxış edildi', 'Вы вышли', 'Sesión cerrada', 'Abgemeldet', 'تم تسجيل الخروج')
k('log.empty', 'Günlük boş', 'The log is empty', 'Jurnal boşdur', 'Журнал пуст', 'El registro está vacío', 'Das Protokoll ist leer', 'السجل فارغ')
k('log.failed', 'Kaydedilemedi', 'Could not be saved', 'Yazıla bilmədi', 'Не удалось сохранить', 'No se pudo guardar', 'Konnte nicht gespeichert werden', 'تعذّر الحفظ')
k('log.saved', 'Indirilenler/KickDrops-log.txt olarak kaydedildi', 'Saved as Downloads/KickDrops-log.txt', 'Yükləmələr/KickDrops-log.txt kimi yazıldı', 'Сохранено как «Загрузки»/KickDrops-log.txt', 'Guardado como Descargas/KickDrops-log.txt', 'Gespeichert als Downloads/KickDrops-log.txt', 'تم الحفظ باسم التنزيلات/KickDrops-log.txt')

# ---------- dogrulama ----------
def check():
    ok = True
    for key, d in T.items():
        ph0 = sorted(re.findall(r'\{\d+\}', d['tr']))
        for l in LANGS:
            v = d[l]
            if not isinstance(v, str) or not v.strip():
                print('EKSIK', key, l); ok = False
            elif sorted(re.findall(r'\{\d+\}', v)) != ph0:
                print('YER TUTUCU UYUSMUYOR', key, l, ph0, v); ok = False
            if re.sub(r'<b>|</b>', '', d['tr']) != d['tr'] and v.count('<b>') != d['tr'].count('<b>'):
                print('HTML UYUSMUYOR', key, l); ok = False
    return ok

if __name__ == '__main__':
    if not check():
        sys.exit(1)
    out = {l: {key: T[key][l] for key in T} for l in LANGS}
    names = [[l, NAMES[l]] for l in LANGS]
    js = '// Otomatik uretildi (gen_i18n.py). Panel ve Java ayni dosyayi okur.\n' \
         'window.I18N=' + json.dumps(out, ensure_ascii=False, indent=0) + ';\n' \
         'window.I18N_NAMES=' + json.dumps(names, ensure_ascii=False) + ';\n'
    open(sys.argv[1], 'w', encoding='utf-8').write(js)
    print('OK', len(T), 'anahtar x', len(LANGS), 'dil')
