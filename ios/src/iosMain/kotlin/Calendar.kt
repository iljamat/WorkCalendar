package com.iljamat.workcalendar
import androidx.compose.foundation.clickable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import kotlinx.coroutines.delay
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Euro
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.material.icons.filled.Palette
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import androidx.compose.ui.window.ComposeUIViewController
import platform.Foundation.*
import platform.UIKit.UIViewController

interface StoreLookup {
    fun check(manual: Boolean, status: StoreStatus, language: String)
}

class StoreStatus {
    var available by mutableStateOf(false)
}

fun mainController(storeLookup: StoreLookup): UIViewController = ComposeUIViewController {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        WorkCalendarApp(remember { Phone(storeLookup) }, maxWidth.value.toInt())
    }
}

@Serializable
private data class ActiveShift(val startMillis: Long, val date: String, val start: String, val breakStartMillis: Long, val breakTotalMillis: Long, val rate: Double)
private val LocalAppLanguage = compositionLocalOf { "ru" }
@Composable private fun tr(value: String): String {
    val language = LocalAppLanguage.current
    return if (language == "ru") value else appTranslations[value]?.get(language) ?: value
}
private val appTranslations = mapOf(
    "Доступно обновление" to mapOf("lv" to "Pieejams atjauninājums", "en" to "Update available"),
    "История обновлений" to mapOf("lv" to "Atjauninājumu vēsture", "en" to "Update history"),
    "Добавлен журнал изменений и колокольчик уведомлений." to mapOf("lv" to "Pievienota izmaiņu vēsture un paziņojumu zvaniņš.", "en" to "Added a changelog and notification bell."),
    "Добавлен индикатор доступного обновления." to mapOf("lv" to "Pievienots pieejama atjauninājuma indikators.", "en" to "Added an available-update indicator."),
    "Добавлена ручная проверка обновлений в колокольчике." to mapOf("lv" to "Zvana izvēlnē pievienota manuāla atjauninājumu pārbaude.", "en" to "Added a manual update check in the notification bell."),
    "Сохранена существующая безопасная установка обновлений с проверкой SHA-256." to mapOf("lv" to "Saglabāta droša atjauninājumu instalēšana ar SHA-256 pārbaudi.", "en" to "Kept the existing secure update installation with SHA-256 verification."),
    "Проверить обновления" to mapOf("lv" to "Pārbaudīt atjauninājumus", "en" to "Check for updates"),
    "Проверка обновлений…" to mapOf("lv" to "Pārbauda atjauninājumus…", "en" to "Checking for updates…"),
    "Установлена последняя версия." to mapOf("lv" to "Ir instalēta jaunākā versija.", "en" to "You have the latest version."),
    "Не удалось проверить обновления. Проверьте подключение к интернету." to mapOf("lv" to "Neizdevās pārbaudīt atjauninājumus. Pārbaudiet interneta savienojumu.", "en" to "Could not check for updates. Check your internet connection."),
    "Обновление опубликовано разработчиком и готово к установке." to mapOf("lv" to "Izstrādātājs ir publicējis atjauninājumu, un tas ir gatavs instalēšanai.", "en" to "The developer has published an update and it is ready to install."),
    "Скачать обновление" to mapOf("lv" to "Lejupielādēt atjauninājumu", "en" to "Download update"),
    "Позже" to mapOf("lv" to "Vēlāk", "en" to "Later"),
    "Главная" to mapOf("lv" to "Sākums", "en" to "Home"),
    "Календарь" to mapOf("lv" to "Kalendārs", "en" to "Calendar"),
    "Смены" to mapOf("lv" to "Maiņas", "en" to "Shifts"),
    "Нет смен" to mapOf("lv" to "Nav maiņu", "en" to "No shifts"),
    "Итог за день" to mapOf("lv" to "Dienas kopsavilkums", "en" to "Day summary"),
    "Как рассчитано" to mapOf("lv" to "Aprēķina skaidrojums", "en" to "How it's calculated"),
    "Разбор смены" to mapOf("lv" to "Maiņas aprēķins", "en" to "Shift breakdown"),
    "Продолжительность" to mapOf("lv" to "Ilgums", "en" to "Duration"),
    "Оплачиваемое время" to mapOf("lv" to "Apmaksātais laiks", "en" to "Paid time"),
    "Ставка и множитель" to mapOf("lv" to "Likme un reizinātājs", "en" to "Rate and multiplier"),
    "Перерыв вычтен" to mapOf("lv" to "Pārtraukums atskaitīts", "en" to "Break deducted"),
    "Ночная смена" to mapOf("lv" to "Nakts maiņa", "en" to "Overnight shift"),
    "Закрыть день" to mapOf("lv" to "Aizvērt dienu", "en" to "Close day"),
    "Дневная" to mapOf("lv" to "Dienas", "en" to "Day"),
    "Ночная" to mapOf("lv" to "Nakts", "en" to "Night"),
    "Повышенная" to mapOf("lv" to "Paaugstināta", "en" to "Higher rate"),
    "Системная" to mapOf("lv" to "Sistēmas", "en" to "System"),
    "Акцентный цвет" to mapOf("lv" to "Akcenta krāsa", "en" to "Accent colour"),
    "Выберите цвет приложения" to mapOf("lv" to "Izvēlieties lietotnes krāsu", "en" to "Choose the app colour"),
    "Текущий месяц" to mapOf("lv" to "Šis mēnesis", "en" to "Current month"),
    "Настройки" to mapOf("lv" to "Iestatījumi", "en" to "Settings"),
    "Добро пожаловать!" to mapOf("lv" to "Laipni lūdzam!", "en" to "Welcome!"),
    "Рабочая смена" to mapOf("lv" to "Darba maiņa", "en" to "Work shift"),
    "Перерыв" to mapOf("lv" to "Pārtraukums", "en" to "Break"),
    "Идёт работа" to mapOf("lv" to "Darbs turpinās", "en" to "Working"),
    "Готов к работе" to mapOf("lv" to "Gatavs darbam", "en" to "Ready to work"),
    "Запусти таймер в начале рабочего дня — время и ставка сохранятся автоматически." to mapOf("lv" to "Sāc taimeri darba dienas sākumā — laiks un likme tiks saglabāti automātiski.", "en" to "Start the timer at the beginning of your workday — time and rate are saved automatically."),
    "Начать смену" to mapOf("lv" to "Sākt maiņu", "en" to "Start shift"),
    "Продолжить" to mapOf("lv" to "Turpināt", "en" to "Resume"),
    "Завершить" to mapOf("lv" to "Pabeigt", "en" to "Finish"),
    "Часы" to mapOf("lv" to "Stundas", "en" to "Hours"),
    "Заработок" to mapOf("lv" to "Peļņa", "en" to "Earnings"),
    "Статистика заработка" to mapOf("lv" to "Peļņas statistika", "en" to "Earnings statistics"),
    "Общий заработок" to mapOf("lv" to "Kopējā peļņa", "en" to "Total earnings"),
    "Среднее за смену" to mapOf("lv" to "Vidēji par maiņu", "en" to "Average per shift"),
    "Смены за период" to mapOf("lv" to "Maiņas periodā", "en" to "Shifts in period"),
    "День" to mapOf("lv" to "Diena", "en" to "Day"),
    "Неделя" to mapOf("lv" to "Nedēļa", "en" to "Week"),
    "Месяц" to mapOf("lv" to "Mēnesis", "en" to "Month"),
    "Год" to mapOf("lv" to "Gads", "en" to "Year"),
    "Переработка за месяц" to mapOf("lv" to "Virsstundas mēnesī", "en" to "Monthly overtime"),
    "Подробнее" to mapOf("lv" to "Vairāk", "en" to "Details"),
    "Переработки нет" to mapOf("lv" to "Virsstundu nav", "en" to "No overtime"),
    "Прогресс месяца" to mapOf("lv" to "Mēneša progress", "en" to "Monthly progress"),
    "Добавить смену" to mapOf("lv" to "Pievienot maiņu", "en" to "Add shift"),
    "Почасовая оплата" to mapOf("lv" to "Stundas likme", "en" to "Hourly rate"),
    "Текущая ставка" to mapOf("lv" to "Pašreizējā likme", "en" to "Current rate"),
    "Новая ставка будет использоваться для новых смен. Для прошлых смен можно сохранить прежние значения или обновить ставку за последние 30 дней." to mapOf("lv" to "Jaunā likme tiks izmantota jaunām maiņām. Iepriekšējām maiņām var saglabāt vecās vērtības vai atjaunināt likmi par pēdējām 30 dienām.", "en" to "The new rate will apply to new shifts. For past shifts, keep previous values or update the rate for the last 30 days."),
    "Изменить ставку" to mapOf("lv" to "Mainīt likmi", "en" to "Change rate"),
    "Расчёт переработки" to mapOf("lv" to "Virsstundu aprēķins", "en" to "Overtime calculation"),
    "Выберите правило расчёта сверхурочных часов." to mapOf("lv" to "Izvēlieties virsstundu aprēķina noteikumu.", "en" to "Choose how overtime is calculated."),
    "За смену" to mapOf("lv" to "Par maiņu", "en" to "Per shift"),
    "За неделю" to mapOf("lv" to "Par nedēļu", "en" to "Per week"),
    "Норма часов за смену" to mapOf("lv" to "Stundu norma maiņā", "en" to "Hours per shift"),
    "Норма часов за неделю" to mapOf("lv" to "Stundu norma nedēļā", "en" to "Hours per week"),
    "Начальные значения: 8 часов за смену и 40 часов за неделю. Можно изменить в любое время." to mapOf("lv" to "Sākotnēji: 8 stundas maiņā un 40 stundas nedēļā. Var mainīt jebkurā laikā.", "en" to "Defaults: 8 hours per shift and 40 hours per week. You can change them anytime."),
    "Валюта" to mapOf("lv" to "Valūta", "en" to "Currency"),
    "Выберите валюту отображения заработка и почасовой ставки." to mapOf("lv" to "Izvēlieties valūtu peļņas un stundas likmes attēlošanai.", "en" to "Choose the currency for earnings and hourly rate."),
    "Евро (€)" to mapOf("lv" to "Eiro (€)", "en" to "Euro (€)"),
    "Доллар США ($)" to mapOf("lv" to "ASV dolārs ($)", "en" to "US dollar ($)"),
    "Фунт (£)" to mapOf("lv" to "Sterliņu mārciņa (£)", "en" to "Pound (£)"),
    "Злотый (zł)" to mapOf("lv" to "Zlots (zł)", "en" to "Zloty (zł)"),
    "Шведская крона (kr)" to mapOf("lv" to "Zviedrijas krona (kr)", "en" to "Swedish krona (kr)"),
    "Норвежская крона (kr)" to mapOf("lv" to "Norvēģijas krona (kr)", "en" to "Norwegian krone (kr)"),
    "Датская крона (kr)" to mapOf("lv" to "Dānijas krona (kr)", "en" to "Danish krone (kr)"),
    "Швейцарский франк (CHF)" to mapOf("lv" to "Šveices franks (CHF)", "en" to "Swiss franc (CHF)"),
    "Японская иена (¥)" to mapOf("lv" to "Japānas jena (¥)", "en" to "Japanese yen (¥)"),
    "Канадский доллар (C$)" to mapOf("lv" to "Kanādas dolārs (C$)", "en" to "Canadian dollar (C$)"),
    "Австралийский доллар (A$)" to mapOf("lv" to "Austrālijas dolārs (A$)", "en" to "Australian dollar (A$)"),
    "Российский рубль (₽)" to mapOf("lv" to "Krievijas rublis (₽)", "en" to "Russian ruble (₽)"),
    "Выбрать валюту" to mapOf("lv" to "Izvēlēties valūtu", "en" to "Choose currency"),
    "Язык приложения" to mapOf("lv" to "Lietotnes valoda", "en" to "App language"),
    "Выберите язык интерфейса или используйте язык устройства." to mapOf("lv" to "Izvēlieties saskarnes valodu vai izmantojiet ierīces valodu.", "en" to "Choose the interface language or use your device language."),
    "Изменить язык" to mapOf("lv" to "Mainīt valodu", "en" to "Change language"),
    "Оформление" to mapOf("lv" to "Izskats", "en" to "Appearance"),
    "Выберите тему приложения." to mapOf("lv" to "Izvēlieties lietotnes motīvu.", "en" to "Choose the app theme."),
    "Как на устройстве" to mapOf("lv" to "Kā ierīcē", "en" to "System"),
    "Светлая" to mapOf("lv" to "Gaišs", "en" to "Light"),
    "Тёмная" to mapOf("lv" to "Tumšs", "en" to "Dark"),
    "Закрыть" to mapOf("lv" to "Aizvērt", "en" to "Close"),
    "Выбор валюты" to mapOf("lv" to "Valūtas izvēle", "en" to "Choose currency"),
    "Завершить смену?" to mapOf("lv" to "Pabeigt maiņu?", "en" to "Finish shift?"),
    "Текущее время будет записано как окончание смены. Время перерыва вычтется из оплачиваемых часов." to mapOf("lv" to "Pašreizējais laiks tiks saglabāts kā maiņas beigu laiks. Pārtraukuma laiks tiks atskaitīts no apmaksātajām stundām.", "en" to "The current time will be saved as the shift end. Break time will be deducted from paid hours."),
    "Отмена" to mapOf("lv" to "Atcelt", "en" to "Cancel"),
    "Выберите язык" to mapOf("lv" to "Izvēlieties valodu", "en" to "Choose language"),
    "Как вас зовут?" to mapOf("lv" to "Kā jūs sauc?", "en" to "What is your name?"),
    "Ваша часовая ставка" to mapOf("lv" to "Jūsu stundas likme", "en" to "Your hourly rate"),
    "Всё верно?" to mapOf("lv" to "Vai viss ir pareizi?", "en" to "Is everything correct?"),
    "Его можно изменить позже в настройках" to mapOf("lv" to "To vēlāk var mainīt iestatījumos", "en" to "You can change this later in Settings"),
    "Имя появится в приветствии на главном экране" to mapOf("lv" to "Vārds būs redzams sākuma ekrāna sveicienā", "en" to "Your name will appear in the home screen greeting"),
    "Укажите сумму и выберите, до или после налогов" to mapOf("lv" to "Ievadiet summu un izvēlieties bruto vai neto likmi", "en" to "Enter the amount and choose net or gross"),
    "Проверьте данные. Чтобы исправить, вернитесь назад" to mapOf("lv" to "Pārbaudiet datus. Lai labotu, dodieties atpakaļ", "en" to "Review your details. Go back to make changes"),
    "Начать работу" to mapOf("lv" to "Sākt darbu", "en" to "Get started"),
    "Далее" to mapOf("lv" to "Tālāk", "en" to "Next"),
    "Назад" to mapOf("lv" to "Atpakaļ", "en" to "Back"),
    "Имя" to mapOf("lv" to "Vārds", "en" to "Name"),
    "Ваше имя" to mapOf("lv" to "Jūsu vārds", "en" to "Your name"),
    "Нетто (на руки)" to mapOf("lv" to "Neto", "en" to "Net"),
    "Брутто (до налогов)" to mapOf("lv" to "Bruto", "en" to "Gross"),
    "Ставка, € в час" to mapOf("lv" to "Likme, € stundā", "en" to "Rate, € per hour"),
    "ЧЧ" to mapOf("lv" to "HH", "en" to "HH"),
    "ММ" to mapOf("lv" to "MM", "en" to "MM"),
    "Сейчас" to mapOf("lv" to "Tagad", "en" to "Now"),
    "Новая смена" to mapOf("lv" to "Jauna maiņa", "en" to "New shift"),
    "Изменить смену" to mapOf("lv" to "Rediģēt maiņu", "en" to "Edit shift"),
    "Удалить смену?" to mapOf("lv" to "Dzēst maiņu?", "en" to "Delete this shift?"),
    "Это действие нельзя отменить." to mapOf("lv" to "Šo darbību nevar atsaukt.", "en" to "This action cannot be undone."),
    "Начало" to mapOf("lv" to "Sākums", "en" to "Start"),
    "Окончание" to mapOf("lv" to "Beigas", "en" to "End"),
    "Перерыв, минут" to mapOf("lv" to "Pārtraukums, min", "en" to "Break, minutes"),
    "Оплата" to mapOf("lv" to "Samaksa", "en" to "Pay"),
    "Если окончание раньше начала, смена считается ночной и продолжается на следующий день." to mapOf("lv" to "Ja beigu laiks ir agrāks par sākuma laiku, maiņa tiek uzskatīta par nakts maiņu un turpinās nākamajā dienā.", "en" to "If the end time is earlier than the start time, the shift is treated as an overnight shift."),
    "Сохранить" to mapOf("lv" to "Saglabāt", "en" to "Save"),
    "Удалить" to mapOf("lv" to "Dzēst", "en" to "Delete"),
    "Изменить почасовую ставку" to mapOf("lv" to "Mainīt stundas likmi", "en" to "Change hourly rate"),
    "Ставка, /час" to mapOf("lv" to "Likme, /st.", "en" to "Rate, /hour"),
    "Как применить новую ставку?" to mapOf("lv" to "Kā lietot jauno likmi?", "en" to "How should the new rate be applied?"),
    "Сохранить старые ставки в прошлых сменах" to mapOf("lv" to "Saglabāt iepriekšējās likmes vecajās maiņās", "en" to "Keep old rates for past shifts"),
    "Заменить ставку за последние 30 дней" to mapOf("lv" to "Aizstāt likmi pēdējām 30 dienām", "en" to "Replace rate for the last 30 days"),
    "Повторить начальную настройку" to mapOf("lv" to "Atkārtot sākotnējo iestatīšanu", "en" to "Restart setup"),

    "Добро пожаловать, " to mapOf("lv" to "Laipni lūdzam, ", "en" to "Welcome, "),
    "Предыдущий месяц" to mapOf("lv" to "Iepriekšējais mēnesis", "en" to "Previous month"),
    "Следующий месяц" to mapOf("lv" to "Nākamais mēnesis", "en" to "Next month"),
    "Пн" to mapOf("lv" to "Pr", "en" to "Mon"),
    "Вт" to mapOf("lv" to "Ot", "en" to "Tue"),
    "Ср" to mapOf("lv" to "Tr", "en" to "Wed"),
    "Чт" to mapOf("lv" to "Ce", "en" to "Thu"),
    "Пт" to mapOf("lv" to "Pk", "en" to "Fri"),
    "Сб" to mapOf("lv" to "Se", "en" to "Sat"),
    "Вс" to mapOf("lv" to "Sv", "en" to "Sun"),
    "Как в системе" to mapOf("lv" to "Kā ierīcē", "en" to "System default"),
    "Русский" to mapOf("lv" to "Krievu", "en" to "Russian"),
    "Язык" to mapOf("lv" to "Valoda", "en" to "Language"),
    "Ставка" to mapOf("lv" to "Likme", "en" to "Rate"),
    "Тип ставки" to mapOf("lv" to "Likmes veids", "en" to "Rate type"),
    "Нетто" to mapOf("lv" to "Neto", "en" to "Net"),
    "Брутто" to mapOf("lv" to "Bruto", "en" to "Gross"),
    "Отработано" to mapOf("lv" to "Nostrādāts", "en" to "Worked"),
    "Переработка" to mapOf("lv" to "Virsstundas", "en" to "Overtime"),
    "Норма" to mapOf("lv" to "Norma", "en" to "Target"),
    "за смену" to mapOf("lv" to "maiņā", "en" to "per shift"),
    "за неделю" to mapOf("lv" to "nedēļā", "en" to "per week"),

    "смен" to mapOf("lv" to "maiņas", "en" to "shifts"),
    "отработано" to mapOf("lv" to "nostrādāts", "en" to "worked"),
    "ч" to mapOf("lv" to "st", "en" to "h"),
    "мин" to mapOf("lv" to "min", "en" to "min"),
    "переработки" to mapOf("lv" to "virsstundas", "en" to "overtime"),
    "Прошло" to mapOf("lv" to "Pagājuši", "en" to "Elapsed"),
    "календарного месяца" to mapOf("lv" to "mēneša", "en" to "of the month"),
    "Вторник" to mapOf("lv" to "Otrdiena", "en" to "Tuesday"),

    "Евро (€)" to mapOf("lv" to "Eiro (€)", "en" to "Euro (€)"),
    "Доллар США ($)" to mapOf("lv" to "ASV dolārs ($)", "en" to "US dollar ($)"),
    "Фунт (£)" to mapOf("lv" to "Lielbritānijas mārciņa (£)", "en" to "Pound sterling (£)"),
    "Злотый (zł)" to mapOf("lv" to "Polijas zlots (zł)", "en" to "Polish złoty (zł)"),
    "Шведская крона (kr)" to mapOf("lv" to "Zviedrijas krona (kr)", "en" to "Swedish krona (kr)"),
    "Норвежская крона (kr)" to mapOf("lv" to "Norvēģijas krona (kr)", "en" to "Norwegian krone (kr)"),
    "Датская крона (kr)" to mapOf("lv" to "Dānijas krona (kr)", "en" to "Danish krone (kr)"),
    "Швейцарский франк (CHF)" to mapOf("lv" to "Šveices franks (CHF)", "en" to "Swiss franc (CHF)"),
    "Японская иена (¥)" to mapOf("lv" to "Japānas jena (¥)", "en" to "Japanese yen (¥)"),
    "Канадский доллар (C$)" to mapOf("lv" to "Kanādas dolārs (C$)", "en" to "Canadian dollar (C$)"),
    "Австралийский доллар (A$)" to mapOf("lv" to "Austrālijas dolārs (A$)", "en" to "Australian dollar (A$)"),
    "Российский рубль (₽)" to mapOf("lv" to "Krievijas rublis (₽)", "en" to "Russian ruble (₽)"),
    " € / ч" to mapOf("lv" to " € / st", "en" to " € / hr"),
    "Как на устройстве" to mapOf("lv" to "Kā ierīcē", "en" to "System default"),
    "Светлая" to mapOf("lv" to "Gaišā", "en" to "Light"),
    "Тёмная" to mapOf("lv" to "Tumšā", "en" to "Dark")
)
private fun resolvedLanguage(choice: String): String =
    if (choice != "system") choice else when (deviceLanguage()) {
        "lv" -> "lv"
        "ru" -> "ru"
        else -> "en"
    }

private fun languageName(code: String): String = when (code) {
    "system" -> "Как в системе"
    "lv" -> "Latviešu"
    "en" -> "English"
    else -> "Русский"
}


@Serializable
internal data class Shift(
    val date: String, val start: String, val end: String,
    val breakMinutes: Int, val rate: Double, val multiplier: Double
) {
    fun paidMinutes(): Int {
        val s = start.split(":").map { it.toIntOrNull() ?: 0 }
        val e = end.split(":").map { it.toIntOrNull() ?: 0 }
        var minutes = (e[0] * 60 + e[1]) - (s[0] * 60 + s[1])
        if (minutes < 0) minutes += 24 * 60
        return (minutes - breakMinutes).coerceAtLeast(0)
    }
    fun earnings() = paidMinutes() / 60.0 * rate * multiplier
}

internal fun overtimeMinutesForMonth(shifts: List<Shift>, month: YearMonth, mode: String, dailyNormHours: Double, weeklyNormHours: Double): Int {
    val inMonth = shifts.filter { runCatching { YearMonth.from(LocalDate.parse(it.date)) == month }.getOrDefault(false) }
    if (mode == "shift") return inMonth.sumOf { (it.paidMinutes() - (dailyNormHours * 60).toInt()).coerceAtLeast(0) }
    val monthDates = inMonth.mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }.toSet()
    val weeks = shifts.mapNotNull { s ->
        val d = runCatching { LocalDate.parse(s.date) }.getOrNull() ?: return@mapNotNull null
        Triple(d.monday(), s, d)
    }.filter { (monday, _, _) -> (0..6).any { monday.plusDays(it) in monthDates } }.groupBy { it.first }
    var total = 0
    weeks.values.forEach { entries ->
        var cumulative = 0
        entries.sortedBy { it.third }.forEach { (_, shift, date) ->
            val before = cumulative
            cumulative += shift.paidMinutes()
            if (YearMonth.from(date) == month) {
                val norm = (weeklyNormHours * 60).toInt()
                total += (cumulative - norm).coerceAtLeast(0) - (before - norm).coerceAtLeast(0)
            }
        }
    }
    return total
}

private fun shiftColor(s: Shift) = when {
    s.multiplier > 1.0 -> Color(0xFFC06CF0)
    s.end < s.start -> Color(0xFF35B8FF)
    else -> Color(0xFF35D07F)
}

@Composable
private fun SettingsRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, value: String, dark: Boolean, onClick: () -> Unit) {
    Surface(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f))) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon, contentDescription = null)
            Text(title, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            Text(value, style = MaterialTheme.typography.bodyMedium)
            Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

private fun cardNavBorder(dark: Boolean) = BorderStroke(1.dp, if (dark) Color.White.copy(alpha = 0.18f) else Color(0xFFD8E2F0))


@Composable
private fun ReorderableCard(
    id: String,
    order: List<String>,
    onOrderChange: (List<String>) -> Unit,
    content: @Composable () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val latestOrder = rememberUpdatedState(order)
    val latestOnOrderChange = rememberUpdatedState(onOrderChange)
    val density = androidx.compose.ui.platform.LocalDensity.current
    val step = with(density) { 76.dp.toPx() }
    var dragOffset by remember(id) { mutableFloatStateOf(0f) }
    var itemHeight by remember(id) { mutableFloatStateOf(step) }
    var dragging by remember(id) { mutableStateOf(false) }
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (dragging) 1.035f else 1f,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.72f,
            stiffness = 420f
        ),
        label = "cardDragScale"
    )
    val lift by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (dragging) 18f else 0f,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.78f,
            stiffness = 380f
        ),
        label = "cardDragLift"
    )
    Box(
        Modifier.fillMaxWidth()
            .onSizeChanged { itemHeight = it.height.toFloat() }
            .zIndex(if (dragging) 1f else 0f)
            .offset { androidx.compose.ui.unit.IntOffset(0, dragOffset.toInt()) }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                shadowElevation = lift
                // Rounded clipping is handled by each Card; do not clip the parent layer.
            }
            .pointerInput(id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = {
                        dragOffset = 0f
                        dragging = true
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        dragOffset += amount.y
                        var current = latestOrder.value
                        val moveStep = itemHeight + with(density) { 12.dp.toPx() }
                        while (kotlin.math.abs(dragOffset) >= moveStep) {
                            val from = current.indexOf(id)
                            val direction = if (dragOffset > 0) 1 else -1
                            val to = (from + direction).coerceIn(0, current.lastIndex)
                            if (from == to) {
                                dragOffset = dragOffset.coerceIn(-moveStep, moveStep)
                                break
                            }
                            val updated = current.toMutableList()
                            val item = updated.removeAt(from)
                            updated.add(to, item)
                            current = updated
                            latestOnOrderChange.value(updated)
                            dragOffset -= direction * moveStep
                        }
                    },
                    onDragEnd = {
                        dragging = false
                        dragOffset = 0f
                    },
                    onDragCancel = {
                        dragging = false
                        dragOffset = 0f
                    }
                )
            }
    ) { content() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorkCalendarApp(activity: Phone, screenWidthDp: Int) {
    val systemFontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
    val compactLayout = screenWidthDp < 360 || systemFontScale >= 1.25f
    val scope = rememberCoroutineScope()
    val key = stringPreferencesKey("shifts")
    val rateKey = doublePreferencesKey("hourly_rate")
    val activeShiftKey = stringPreferencesKey("active_shift")
    var activeShift by remember { mutableStateOf<ActiveShift?>(null) }
    var clockNow by remember { mutableLongStateOf(millis()) }
    var showFinishShiftConfirm by remember { mutableStateOf(false) }
    var shifts by remember { mutableStateOf(listOf<Shift>()) }
    var hourlyRate by remember { mutableDoubleStateOf(12.0) }
    val languageKey = stringPreferencesKey("app_language")
    val onboardingDoneKey = booleanPreferencesKey("onboarding_completed")
    val userNameKey = stringPreferencesKey("user_name")
    val rateTypeKey = stringPreferencesKey("rate_type")
    var appLanguage by remember { mutableStateOf("system") }
    var userName by remember { mutableStateOf("") }
    var rateType by remember { mutableStateOf("net") }
    var onboardingCompleted by remember { mutableStateOf(false) }
    var dataLoaded by remember { mutableStateOf(false) }
    var showLanguagePicker by remember { mutableStateOf(false) }
    var versionTapCount by remember { mutableIntStateOf(0) }
    var showDeveloperMenu by remember { mutableStateOf(false) }
    var showReleaseNotes by remember { mutableStateOf(false) }
    val themeKey = stringPreferencesKey("app_theme")
    val currencyKey = stringPreferencesKey("currency")
    val accentColorKey = stringPreferencesKey("accent_color")
    val accentPalette = listOf(
        "Синий" to "#168BFF", "Фиолетовый" to "#9B6DFF", "Бирюзовый" to "#00BFA6",
        "Зелёный" to "#35B86B", "Оранжевый" to "#FF9F43", "Красный" to "#F05D6C",
        "Розовый" to "#E56BBF", "Голубой" to "#36BDEB"
    )
    var accentHex by remember { mutableStateOf("#168BFF") }
    val accentColor = Color(rgb(accentHex))
    fun themed(base: Color, strength: Float): Color = androidx.compose.ui.graphics.lerp(base, accentColor, strength)
    var currency by remember { mutableStateOf("EUR") }
    var themeMode by remember { mutableStateOf("system") }
    val systemDark = isSystemInDarkTheme()
    val dark = when (themeMode) { "light" -> false; "dark" -> true; else -> systemDark }
    var month by remember { mutableStateOf(YearMonth.now()) }
    var selected by remember { mutableStateOf<LocalDate?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Shift?>(null) }
    var tab by remember { mutableIntStateOf(0) }
    var showRateEditor by remember { mutableStateOf(false) }
    var showCurrencyPicker by remember { mutableStateOf(false) }
    var showOvertimeDetails by remember { mutableStateOf(false) }
    var showEarningsStats by remember { mutableStateOf(false) }
    var earningsPeriod by remember { mutableStateOf("month") }
    var earningsAnchor by remember { mutableStateOf(today()) }
    var showDayPanel by remember { mutableStateOf(false) }
    var showShiftBreakdown by remember { mutableStateOf(false) }
    var breakdownShift by remember { mutableStateOf<Shift?>(null) }
    var deleteConfirmShift by remember { mutableStateOf<Shift?>(null) }
    var overtimeMonth by remember { mutableStateOf(YearMonth.now()) }
    val overtimeModeKey = stringPreferencesKey("overtime_mode")
    val dailyNormKey = doublePreferencesKey("daily_norm_hours")
    val weeklyNormKey = doublePreferencesKey("weekly_norm_hours")
    var overtimeMode by remember { mutableStateOf("shift") }
    var dailyNormHours by remember { mutableDoubleStateOf(8.0) }
    var weeklyNormHours by remember { mutableDoubleStateOf(40.0) }
    val homeOrderKey = stringPreferencesKey("home_card_order")
    val settingsOrderKey = stringPreferencesKey("settings_card_order")
    val defaultHomeOrder = listOf("welcome", "timer", "summary", "overtime", "progress")
    val defaultSettingsOrder = listOf("rate", "overtime", "currency", "language", "theme", "accent")
    var homeOrder by remember { mutableStateOf(defaultHomeOrder) }
    var settingsOrder by remember { mutableStateOf(defaultSettingsOrder) }
    fun normalizedOrder(raw: String?, defaults: List<String>): List<String> {
        val saved = raw.orEmpty().split(",").filter { it in defaults }.distinct()
        return saved + defaults.filterNot { it in saved }
    }
    fun saveHomeOrder(value: List<String>) {
        homeOrder = value
        scope.launch { activity.store.edit { it[homeOrderKey] = value.joinToString(",") } }
    }
    fun saveSettingsOrder(value: List<String>) {
        settingsOrder = value
        scope.launch { activity.store.edit { it[settingsOrderKey] = value.joinToString(",") } }
    }

    LaunchedEffect(Unit) {
        val prefs = activity.store
        hourlyRate = prefs[rateKey] ?: 12.0
        appLanguage = prefs[languageKey] ?: "system"
        userName = prefs[userNameKey] ?: ""
        rateType = prefs[rateTypeKey] ?: "net"
        onboardingCompleted = prefs[onboardingDoneKey] ?: (prefs.contains(themeKey) || prefs.contains(currencyKey) || prefs.contains(homeOrderKey) || prefs.contains(settingsOrderKey) || prefs.contains(key) || prefs.contains(rateKey))
        activeShift = prefs[activeShiftKey]?.let { Json.decodeFromString<ActiveShift>(it) }
        themeMode = prefs[themeKey] ?: "system"
        currency = prefs[currencyKey] ?: "EUR"
        accentHex = prefs[accentColorKey] ?: "#168BFF"
        overtimeMode = prefs[overtimeModeKey] ?: "shift"
        dailyNormHours = prefs[dailyNormKey] ?: 8.0
        weeklyNormHours = prefs[weeklyNormKey] ?: 40.0
        homeOrder = normalizedOrder(prefs[homeOrderKey], defaultHomeOrder)
        settingsOrder = normalizedOrder(prefs[settingsOrderKey], defaultSettingsOrder)
        val raw = prefs[key] ?: "[]"
        shifts = Json.decodeFromString<List<Shift>>(raw)
        dataLoaded = true
        activity.lookup.check(false, activity.status, resolvedLanguage(appLanguage))
    }
    fun persistActiveShift(value: ActiveShift?) {
        activeShift = value
        scope.launch {
            activity.store.edit { prefs ->
                if (value == null) prefs.remove(activeShiftKey)
                else prefs[activeShiftKey] = Json.encodeToString(value)
            }
        }
    }
    LaunchedEffect(activeShift?.startMillis) {
        while (activeShift != null) { clockNow = millis(); delay(1000) }
    }
    fun startWorkShift() {
        val now = millis()
        val time = timeText()
        persistActiveShift(ActiveShift(now, today().toString(), time, 0L, 0L, hourlyRate))
        clockNow = now
    }
    fun toggleWorkBreak() {
        val current = activeShift ?: return
        val now = millis()
        persistActiveShift(if (current.breakStartMillis == 0L) current.copy(breakStartMillis = now) else current.copy(breakStartMillis = 0L, breakTotalMillis = current.breakTotalMillis + (now - current.breakStartMillis).coerceAtLeast(0L)))
    }
    fun save(list: List<Shift>) {
        shifts = list
        scope.launch {
            activity.store.edit { it[key] = Json.encodeToString(list) }
        }
    }
    fun finishWorkShift() {
        val current = activeShift ?: return
        val now = millis()
        val breakMillis = current.breakTotalMillis + if (current.breakStartMillis > 0L) (now - current.breakStartMillis).coerceAtLeast(0L) else 0L
        val breakMinutes = (breakMillis / 60000L).toInt()
        val end = timeText()
        save(shifts + Shift(current.date, current.start, end, breakMinutes, current.rate, 1.0))
        persistActiveShift(null)
        showFinishShiftConfirm = false
    }
    fun saveRate(value: Double, replaceRecent: Boolean) {
        hourlyRate = value
        val cutoff = today().minusDays(30)
        val updated = if (replaceRecent) shifts.map { s ->
            val date = runCatching { LocalDate.parse(s.date) }.getOrNull()
            if (date != null && date in cutoff..today())
                s.copy(rate = value) else s
        } else shifts
        save(updated)
        scope.launch { activity.store.edit { it[rateKey] = value } }
    }

    val currencySymbol = when (currency) {
        "USD" -> "$"; "GBP" -> "£"; "PLN" -> "zł"; "SEK", "NOK", "DKK" -> "kr";
        "CHF" -> "CHF"; "JPY" -> "¥"; "CAD" -> "C$"; "AUD" -> "A$"; "RUB" -> "₽"; else -> "€"
    }
    val glassScheme = if (dark) {
        darkColorScheme(
            primary = accentColor, onPrimary = Color.White, secondary = accentColor, secondaryContainer = accentColor, onSecondary = Color.White, onSecondaryContainer = Color.White, onSurfaceVariant = Color(0xFFD5E4FA), outline = Color(0x99FFFFFF),
            background = Color(0xFF071A36),
            surface = Color(0xB32A5B91),
            surfaceVariant = Color(0x995B91C7),
            onSurface = Color(0xFFF2F6FF)
        )
    } else {
        lightColorScheme(
            primary = accentColor,
            secondary = accentColor,
            secondaryContainer = accentColor,
            onSecondaryContainer = Color.White,
            background = Color(0xFFE7F2FF),
            surface = Color(0xD9DFF0FF),
            surfaceVariant = Color(0xB3C5E1FA),
            onSurface = Color(0xFF18263A)
        )
    }

    CompositionLocalProvider(LocalAppLanguage provides resolvedLanguage(appLanguage)) {
    MaterialTheme(colorScheme = glassScheme) {
        if (!dataLoaded) {
            Box(Modifier.fillMaxSize().background(Color(0xFF0B1424)), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Color(0xFF9CCBFF)) }
        } else if (!onboardingCompleted) {
            OnboardingWizard(appLanguage, userName, hourlyRate, rateType) { lang, name, rate, type ->
                appLanguage = lang
                userName = name
                hourlyRate = rate
                rateType = type
                onboardingCompleted = true
                scope.launch {
                    activity.store.edit {
                        it[languageKey] = lang
                        it[userNameKey] = name
                        it[rateKey] = rate
                        it[rateTypeKey] = type
                        it[onboardingDoneKey] = true
                    }
                }
            }
        } else {
        Scaffold(
            modifier = Modifier.fillMaxSize().background(
                Brush.linearGradient(
                    if (dark) listOf(themed(Color(0xFF0A2A5E), 0.48f), themed(Color(0xFF1B4C92), 0.42f), themed(Color(0xFF4F86CC), 0.36f))
                    else listOf(themed(Color(0xFFB7D9F8), 0.18f), themed(Color(0xFFE7F3FF), 0.10f), themed(Color(0xFF9FC8EF), 0.22f))
                )
            ).drawWithContent {
        val w = size.width; val h = size.height
        listOf(0.55f to 0.10f, 0.72f to 0.14f).forEach { (y, a) ->
            val wave = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, h * y); cubicTo(w * 0.35f, h * (y + 0.12f), w * 0.6f, h * (y - 0.16f), w, h * (y - 0.1f))
                lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(wave, themed(Color(0xFF9CCBFF), 0.42f).copy(alpha = a))
        }
        drawContent()
    },
            containerColor = Color.Transparent,
            bottomBar = {
                Box(
                    Modifier.fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = if (screenWidthDp < 360) 12.dp else 28.dp, vertical = if (compactLayout) 6.dp else 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(if (screenWidthDp < 360) 0.98f else 0.90f).height(if (compactLayout) 68.dp else 76.dp),
                        color = themed(Color(0xE6DCEBFF), 0.08f),
                        shape = RoundedCornerShape(50.dp),
                        border = BorderStroke(1.dp, if (dark) Color.White.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.86f)),
                        shadowElevation = 12.dp
                    ) {
                        BoxWithConstraints(Modifier.fillMaxSize().padding(5.dp)) {
                            val itemWidth = maxWidth / 3
                            val indicatorOffset by animateDpAsState(
                                targetValue = itemWidth * tab,
                                animationSpec = tween(260),
                                label = "NavigationIndicator"
                            )
                            Box(
                                Modifier.offset(x = indicatorOffset)
                                    .size(width = itemWidth, height = if (compactLayout) 58.dp else 66.dp)
                                    .background(
                                        Brush.linearGradient(listOf(themed(Color(0xFF65C8FF), 0.30f), accentColor, themed(Color(0xFF1558C8), 0.22f))),
                                        RoundedCornerShape(50.dp)
                                    )
                            )
                            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                                listOf(Icons.Default.Home, Icons.Default.CalendarMonth, Icons.Default.Settings).forEachIndexed { index, icon ->
                                    Box(
                                        Modifier.weight(1f).fillMaxHeight().clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) { tab = index },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            val tint = if (tab == index) Color.White else Color(0xFF14284A)
                                            Icon(icon, contentDescription = null, modifier = Modifier.size(if (compactLayout) 22.dp else 26.dp), tint = tint)
                                            Text(listOf(tr("Главная"), tr("Календарь"), tr("Настройки"))[index], color = tint, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { padding ->
            CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            Column(Modifier.fillMaxSize().padding(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding())) {
                AnimatedContent(
                    targetState = tab,
                    modifier = Modifier.fillMaxSize(),
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally(initialOffsetX = { it / 3 }, animationSpec = tween(260)) +
                                fadeIn(animationSpec = tween(260))) togetherWith
                                (slideOutHorizontally(targetOffsetX = { -it / 4 }, animationSpec = tween(200)) +
                                    fadeOut(animationSpec = tween(180)))
                        } else {
                            (slideInHorizontally(initialOffsetX = { -it / 3 }, animationSpec = tween(260)) +
                                fadeIn(animationSpec = tween(260))) togetherWith
                                (slideOutHorizontally(targetOffsetX = { it / 4 }, animationSpec = tween(200)) +
                                    fadeOut(animationSpec = tween(180)))
                        }
                    },
                    label = "CalendarSettingsTransition"
                ) { page ->
                if (page == 0) {
                    val monthShifts = shifts.filter { runCatching { YearMonth.from(LocalDate.parse(it.date)) == month }.getOrDefault(false) }
                    val minutes = monthShifts.sumOf { it.paidMinutes() }
                    val money = monthShifts.sumOf { it.earnings() }
                    val monthProgress = if (month == YearMonth.now()) today().dayOfMonth.toFloat() / month.lengthOfMonth().toFloat() else 1f
                    val animatedMinutes by androidx.compose.animation.core.animateFloatAsState(minutes.toFloat(), animationSpec = tween(650), label = "hoursCounter")
                    val animatedMoney by androidx.compose.animation.core.animateFloatAsState(money.toFloat(), animationSpec = tween(700), label = "moneyCounter")
                    val animatedProgress by androidx.compose.animation.core.animateFloatAsState(monthProgress, animationSpec = tween(800), label = "monthProgress")
                    val cardColor = if (dark) themed(Color(0x554F86D0), 0.32f) else themed(Color(0xBFEAF5FF), 0.14f)
                    val cardBorder = BorderStroke(1.dp, Color.White.copy(alpha = if (dark) 0.34f else 0.78f))
                    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp).verticalScroll(rememberScrollState()).pointerInput(tab) {
                        var drag = 0f
                        detectHorizontalDragGestures(onHorizontalDrag = { _, amount -> drag += amount }, onDragEnd = { if (kotlin.math.abs(drag) > 65f) tab = (tab + if (drag < 0) 1 else -1).coerceIn(0, 2); drag = 0f })
                    }, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(shape = RoundedCornerShape(14.dp), color = accentColor, border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f))) { Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.padding(9.dp), tint = Color.White) }
                        Text("WorkCalendar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.weight(1f))
                            Box(Modifier.size(38.dp).clickable { showReleaseNotes = true }, contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Notifications, contentDescription = tr("История обновлений"), tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(23.dp))
                                if (activity.status.available) Box(Modifier.align(Alignment.TopEnd).padding(top = 3.dp, end = 3.dp).size(8.dp).background(Color(0xFFFF5B62), RoundedCornerShape(50)))
                            }
                    }
                    homeOrder.forEach { cardId ->
        key(cardId) {
            ReorderableCard(id = cardId, order = homeOrder, onOrderChange = { newOrder ->
                saveHomeOrder(newOrder)
            }) {
                when (cardId) {
        "welcome" -> {
        Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                                                  Text(today().label("EEEE, d MMMM yyyy", LocalAppLanguage.current).replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                                                  Text(if (userName.isBlank()) tr("Добро пожаловать!") else tr("Добро пожаловать, ") + userName + "!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                          }
        }
        "timer" -> {
        val current = activeShift
        val isOnBreak = current?.breakStartMillis?.let { it > 0L } == true
        val elapsedMillis = current?.let { (clockNow - it.startMillis - it.breakTotalMillis - if (isOnBreak) (clockNow - it.breakStartMillis).coerceAtLeast(0L) else 0L).coerceAtLeast(0L) } ?: 0L
        val elapsedSeconds = elapsedMillis / 1000L
        val breakMillisNow = current?.let { it.breakTotalMillis + if (isOnBreak) (clockNow - it.breakStartMillis).coerceAtLeast(0L) else 0L } ?: 0L
        val breakSeconds = breakMillisNow / 1000L
        val liveEarnings = elapsedMillis / 3600000.0 * (current?.rate ?: hourlyRate)
        Card(Modifier.fillMaxWidth().animateContentSize(animationSpec = tween(280)), shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = cardColor), border = cardBorder, elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(tr("Рабочая смена"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    if (current != null) {
                        Surface(color = if (isOnBreak) Color(0xFFFFB74D).copy(alpha = 0.18f) else Color(0xFF4CAF50).copy(alpha = 0.16f), shape = RoundedCornerShape(50.dp)) {
                            Text(if (isOnBreak) tr("Перерыв") else tr("Идёт работа"), modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp), color = if (isOnBreak) Color(0xFFFFA726) else Color(0xFF4CAF50), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                    } else Text(tr("Готов к работе"), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                }
                if (current == null) {
                    Text(tr("Запусти таймер в начале рабочего дня — время и ставка сохранятся автоматически."), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = { startWorkShift() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) { Icon(Icons.Default.PlayArrow, contentDescription = null); Spacer(Modifier.width(8.dp)); Text(tr("Начать смену"), fontWeight = FontWeight.SemiBold) }
                } else {
                    Text(timerText(elapsedSeconds / 3600, (elapsedSeconds / 60) % 60, elapsedSeconds % 60), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = if (isOnBreak) Color(0xFFFFA726) else MaterialTheme.colorScheme.primary, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    Text("Начало: ${current.start} · Ставка: ${decimal(2, current.rate)} $currencySymbol/ч", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Перерыв: ${timerText(breakSeconds / 3600, (breakSeconds / 60) % 60)}", style = MaterialTheme.typography.bodyMedium); Text("Заработок: ${decimal(2, liveEarnings)} $currencySymbol", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold) }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { toggleWorkBreak() }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) { Text(if (isOnBreak) tr("Продолжить") else tr("Перерыв")) }
                        Button(onClick = { showFinishShiftConfirm = true }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD94C4C))) { Text(tr("Завершить")) }
                    }
                }
            }
        }
        }
"summary" -> {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(
            Triple(Icons.Default.Schedule, tr("Часы"), "${animatedMinutes.toInt() / 60}:${(animatedMinutes.toInt() % 60).toString().padStart(2, '0')}"),
            Triple(Icons.Default.Payments, tr("Заработок"), "$currencySymbol${decimal(2, animatedMoney)}")
        ).forEach { (icon, label, value) ->
            Card(Modifier.weight(1f).clickable { if (label == "Заработок" || label == "Peļņa" || label == "Earnings") { earningsPeriod = "month"; earningsAnchor = today(); showEarningsStats = true } }, shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = cardColor), border = cardBorder) {
                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(30.dp))
                    Text(label, style = MaterialTheme.typography.bodyMedium)
                    Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}
"overtime" -> {
        val overtimeNow = overtimeMinutesForMonth(shifts, month, overtimeMode, dailyNormHours, weeklyNormHours)
        Card(Modifier.fillMaxWidth().clickable { overtimeMonth = month; showOvertimeDetails = true }, shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = cardColor), border = cardBorder, elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                                              Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                                  Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                                      Text(tr("Текущий месяц"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                      Icon(Icons.Default.ArrowForward, contentDescription = tr("Подробнее"), tint = MaterialTheme.colorScheme.primary)
                                                  }
                                                  Text("${monthShifts.sumOf { it.paidMinutes() } / 60} ${tr("ч")} ${monthShifts.sumOf { it.paidMinutes() } % 60} ${tr("мин")} • ${tr("Смены")}: ${monthShifts.size}")
                                              }
                                          }
        }
        "progress" -> {
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = cardColor), border = cardBorder, elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                                              Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                                  Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                                      Text(tr("Прогресс месяца"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                      LinearProgressIndicator(progress = animatedProgress, modifier = Modifier.fillMaxWidth().height(7.dp), color = MaterialTheme.colorScheme.primary, trackColor = Color.White.copy(alpha = if (dark) 0.12f else 0.30f))
                                                      Text("${tr("Прошло")} ${(animatedProgress * 100).toInt()}% ${tr("календарного месяца")}", style = MaterialTheme.typography.labelSmall)
                                                  }
                                                  Spacer(Modifier.width(12.dp))
                                                  Box(contentAlignment = Alignment.Center, modifier = Modifier.size(82.dp)) {
                                                      CircularProgressIndicator(progress = monthProgress, modifier = Modifier.fillMaxSize(), strokeWidth = 8.dp, color = MaterialTheme.colorScheme.primary, trackColor = Color.White.copy(alpha = if (dark) 0.12f else 0.30f))
                                                      Text("${(monthProgress * 100).toInt()}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                                  }
                                              }
                                          }
        }
                }
            }
        }
    }
                         Spacer(Modifier.height(136.dp))
                     }
                 } else if (page == 1) {
                    val cardColor = if (dark) themed(Color(0x554F86D0), 0.32f) else themed(Color(0xBFEAF5FF), 0.14f)
                    val cardBorder = BorderStroke(1.dp, Color.White.copy(alpha = if (dark) 0.34f else 0.78f))
                    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp).verticalScroll(rememberScrollState())
                        .pointerInput(month) {
                            var drag = 0f
                            detectHorizontalDragGestures(onHorizontalDrag = { _, amount -> drag += amount }, onDragEnd = {
                                if (kotlin.math.abs(drag) > 65f) {
                                    month = if (drag < 0) month.plusMonths(1) else month.minusMonths(1)
                                    selected = null
                                    showDayPanel = false
                                }
                                drag = 0f
                            })
                        }, horizontalAlignment = Alignment.CenterHorizontally) {
                        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = cardColor), border = cardBorder, elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                IconButton(onClick = { month = month.minusMonths(1) }) { Icon(Icons.Default.ArrowBack, contentDescription = tr("Предыдущий месяц")) }
                                Text(month.atDay(1).label("LLLL yyyy", LocalAppLanguage.current).replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                IconButton(onClick = { month = month.plusMonths(1) }) { Icon(Icons.Default.ArrowForward, contentDescription = tr("Следующий месяц")) }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Card(Modifier.fillMaxWidth().heightIn(max = 510.dp), shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = cardColor), border = cardBorder, elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                            Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                                    listOf(tr("Пн"),tr("Вт"),tr("Ср"),tr("Чт"),tr("Пт"),tr("Сб"),tr("Вс")).forEach { Text(it, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium) }
                                }
                                val firstOffset = month.atDay(1).dayOfWeek.isoDayNumber - 1
                                val cells: List<LocalDate?> = List(firstOffset) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
                                LazyVerticalGrid(columns = GridCells.Fixed(7), modifier = Modifier.heightIn(max = 360.dp).padding(top = 8.dp), contentPadding = PaddingValues(vertical = 3.dp)) {
                                    items(cells) { date ->
                                        Box(Modifier.aspectRatio(1.05f).padding(2.dp).then(if (date != null) Modifier.clickable {
                                            if (selected == date && showDayPanel) showDayPanel = false
                                            else { selected = date; showDayPanel = true }
                                        } else Modifier), contentAlignment = Alignment.Center) {
                                            if (date != null) {
                                                val hasShift = shifts.any { it.date == date.toString() }
                                                Surface(color = when {
                                                    date == (selected ?: today()) -> accentColor
                                                    date == today() -> Color.White.copy(alpha = 0.18f)
                                                    else -> Color.Transparent
                                                }, shape = RoundedCornerShape(14.dp), contentColor = if (date == (selected ?: today())) Color.White else MaterialTheme.colorScheme.onSurface) {
                                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                            Text(date.dayOfMonth.toString(), color = if (date.dayOfWeek.isoDayNumber > 5 && date != (selected ?: today())) Color(0xFF7CC8FF) else Color.Unspecified, fontWeight = if (date == today() || hasShift) FontWeight.Bold else FontWeight.Normal)
                                                            shifts.find { it.date == date.toString() }?.let { Box(Modifier.size(6.dp).background(shiftColor(it), RoundedCornerShape(50))) }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
              Spacer(Modifier.height(12.dp))
                    val day = selected ?: today()
                    val dayShifts = shifts.filter { it.date == day.toString() }
                    if (showDayPanel) {
                        Column(Modifier.fillMaxWidth().animateContentSize(animationSpec = tween(260)), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = cardColor), border = cardBorder, elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column(Modifier.weight(1f)) {
                                            Text(tr("Итог за день"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                            Text(day.label("EEEE, d MMMM yyyy", LocalAppLanguage.current).replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        IconButton(onClick = { showDayPanel = false }) { Icon(Icons.Default.ArrowBack, contentDescription = tr("Закрыть день")) }
                                    }
                                    val dayMinutes = dayShifts.sumOf { it.paidMinutes() }
                                    val dayEarnings = dayShifts.sumOf { it.earnings() }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Column(Modifier.weight(1f)) {
                                            Text(tr("Отработано"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("${dayMinutes / 60}:${(dayMinutes % 60).toString().padStart(2, '0')}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                        }
                                        Column(Modifier.weight(1f)) {
                                            Text(tr("Заработок"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("$currencySymbol${decimal(2, dayEarnings)}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    if (dayShifts.isEmpty()) Text(tr("Нет смен"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    dayShifts.forEach { shift ->
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                                 Text("${shift.start} – ${shift.end}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                 IconButton(onClick = { deleteConfirmShift = shift }, modifier = Modifier.size(40.dp)) {
                                                     Icon(Icons.Default.Delete, contentDescription = tr("Удалить"), tint = Color(0xFFFF6B75))
                                                 }
                                             }
                                            Text("${shift.paidMinutes() / 60} ${tr("ч")} ${shift.paidMinutes() % 60} ${tr("мин")} · ×${shift.multiplier}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("$currencySymbol${decimal(2, shift.earnings())}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedButton(
                                                     onClick = { editing = shift; showEditor = true },
                                                     modifier = Modifier.weight(1f),
                                                     shape = RoundedCornerShape(16.dp),
                                                     colors = ButtonDefaults.outlinedButtonColors(
                                                         contentColor = Color.White,
                                                         containerColor = Color.White.copy(alpha = 0.10f)
                                                     ),
                                                     border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f))
                                                 ) {
                                                     Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White)
                                                     Spacer(Modifier.width(5.dp))
                                                     Text(tr("Изменить смену"), color = Color.White, fontWeight = FontWeight.SemiBold)
                                                 }
                                                Button(onClick = { breakdownShift = shift; showShiftBreakdown = true }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) { Text(tr("Как рассчитано")) }
                                            }
                                        }
                                    }
                                    Button(onClick = {
                                         editing = null
                                         showEditor = true
                                     }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                                         Icon(Icons.Default.Add, contentDescription = null)
                                         Spacer(Modifier.width(8.dp))
                                         Text(tr("Добавить смену"))
                                     }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    }
                } else {
                    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()).pointerInput(tab) {
                        var drag = 0f
                        detectHorizontalDragGestures(onHorizontalDrag = { _, amount -> drag += amount }, onDragEnd = { if (kotlin.math.abs(drag) > 65f) tab = (tab + if (drag < 0) 1 else -1).coerceIn(0, 2); drag = 0f })
                    }, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                        Text(tr("Настройки"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                    settingsOrder.forEach { cardId ->
        key(cardId) {
            ReorderableCard(id = cardId, order = settingsOrder, onOrderChange = { newOrder ->
                saveSettingsOrder(newOrder)
            }) {
                when (cardId) {
        "rate" -> {
            SettingsRow(Icons.Default.Payments, tr("Почасовая оплата"), "$currencySymbol${decimal(2, hourlyRate)} / ${tr("ч")}", dark) { showRateEditor = true }
        }
        "overtime" -> {
        var open by remember { mutableStateOf(false) }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingsRow(Icons.Default.Settings, tr("Расчёт переработки"), "", dark) { open = !open }
        if (open) Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = themed(Color(0x554F86D0), if (dark) 0.32f else 0.14f), contentColor = MaterialTheme.colorScheme.onSurface), border = BorderStroke(1.dp, Color.White.copy(alpha = if (dark) 0.34f else 0.78f)), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                                              Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                  Text(tr("Расчёт переработки"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                                  Text(tr("Выберите правило расчёта сверхурочных часов."))
                                                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                      FilterChip(selected = overtimeMode == "shift", onClick = { overtimeMode = "shift"; scope.launch { activity.store.edit { it[overtimeModeKey] = "shift" } } }, label = { Text(tr("За смену")) }, colors = FilterChipDefaults.filterChipColors(containerColor = Color.Transparent, labelColor = MaterialTheme.colorScheme.onSurface, selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = Color.White))
                                                      FilterChip(selected = overtimeMode == "week", onClick = { overtimeMode = "week"; scope.launch { activity.store.edit { it[overtimeModeKey] = "week" } } }, label = { Text(tr("За неделю")) }, colors = FilterChipDefaults.filterChipColors(containerColor = Color.Transparent, labelColor = MaterialTheme.colorScheme.onSurface, selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = Color.White))
                                                  }
                                                  OutlinedTextField(
                                                      value = decimal(1, if (overtimeMode == "shift") dailyNormHours else weeklyNormHours),
                                                      onValueChange = { raw ->
                                                          val value = raw.replace(',', '.').filter { it.isDigit() || it == '.' }.toDoubleOrNull()
                                                          if (value != null && value in 0.5..168.0) {
                                                              if (overtimeMode == "shift") { dailyNormHours = value; scope.launch { activity.store.edit { it[dailyNormKey] = value } } }
                                                              else { weeklyNormHours = value; scope.launch { activity.store.edit { it[weeklyNormKey] = value } } }
                                                          }
                                                      },
                                                      label = { Text(if (overtimeMode == "shift") tr("Норма часов за смену") else tr("Норма часов за неделю")) },
                                                      singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                                                  )
                                                  Text(tr("Начальные значения: 8 часов за смену и 40 часов за неделю. Можно изменить в любое время."), style = MaterialTheme.typography.bodySmall)
                                              }
                                          }
        }
        }
        "currency" -> {
            SettingsRow(Icons.Default.Euro, tr("Валюта"), currency, dark) { showCurrencyPicker = true }
        }
        "language" -> {
            SettingsRow(Icons.Default.Language, tr("Язык приложения"), languageName(appLanguage), dark) { showLanguagePicker = true }
        }
        "accent" -> {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SettingsRow(Icons.Default.Palette, tr("Акцентный цвет"), "", dark) { }
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = if (dark) Color(0x554F86D0) else Color(0xBFEAF5FF)), border = BorderStroke(1.dp, Color.White.copy(alpha = if (dark) 0.34f else 0.78f)), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(tr("Выберите цвет приложения"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            accentPalette.forEach { (name, hex) ->
                                val swatch = Color(rgb(hex))
                                Box(
                                    Modifier.size(34.dp).clip(RoundedCornerShape(50)).background(swatch)
                                        .border(if (accentHex == hex) 3.dp else 1.dp, if (accentHex == hex) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.7f), RoundedCornerShape(50))
                                        .clickable {
                                            accentHex = hex
                                            scope.launch { activity.store.edit { it[accentColorKey] = hex } }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (accentHex == hex) Text("✓", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
        "theme" -> {
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = themed(Color(0x554F86D0), if (dark) 0.32f else 0.14f), contentColor = MaterialTheme.colorScheme.onSurface), border = BorderStroke(1.dp, Color.White.copy(alpha = if (dark) 0.34f else 0.78f)), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                                              Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                  Text(tr("Оформление"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                                  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                      listOf("system" to tr("Системная"), "light" to tr("Светлая"), "dark" to tr("Тёмная")).forEach { (mode, label) ->
                                                          FilterChip(selected = themeMode == mode, modifier = Modifier.weight(1f), shape = RoundedCornerShape(50.dp),
                                                              onClick = { themeMode = mode; scope.launch { activity.store.edit { it[themeKey] = mode } } },
                                                              label = { Text(label, maxLines = 1) },
                                                              colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = Color.White))
                                                      }
                                                  }
                                              }
                                          }
        }
                }
            }
        }
    }
                        Spacer(Modifier.height(20.dp))
                        Text(
                            "WorkCalendar • iOS " + appVersion,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 26.dp).clickable { versionTapCount++; if (versionTapCount >= 7) { versionTapCount = 0; showDeveloperMenu = true } },
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                         Spacer(Modifier.height(110.dp))

                    }

                }
                }
            }
            }
        }

        if (showLanguagePicker) {
            LanguagePickerDialog(appLanguage, dark, { code ->
                appLanguage = code
                scope.launch { activity.store.edit { it[languageKey] = code } }
                showLanguagePicker = false
            }, { showLanguagePicker = false })
        }
        if (showEditor && selected != null) {
            ShiftDialog(
                date = selected!!, initial = editing, defaultRate = hourlyRate,
                onDismiss = { showEditor = false; editing = null },
                 onSave = { shift ->
                     val updated = if (editing == null) {
                         shifts + shift
                     } else {
                         shifts.map { existing -> if (existing == editing) shift else existing }
                     }
                     save(updated)
                     showEditor = false
                     editing = null
                 },
                 onDelete = {
                     editing?.let { selectedShift ->
                         save(shifts.filterNot { s -> s == selectedShift })
                     }
                     showEditor = false
                     editing = null
                 }
            )
        }
        if (deleteConfirmShift != null) {
             val target = deleteConfirmShift!!
             AlertDialog(
                 onDismissRequest = { deleteConfirmShift = null },
                 shape = RoundedCornerShape(26.dp),
                 containerColor = if (dark) Color(0xFF17263B) else Color(0xFFF8FAFE),
                 title = { Text(tr("Удалить смену?")) },
                 text = { Text("${target.start} – ${target.end}\n${tr("Это действие нельзя отменить.")}") },
                 confirmButton = {
                     TextButton(onClick = {
                         val index = shifts.indexOf(target)
                         if (index >= 0) save(shifts.toMutableList().apply { removeAt(index) })
                         deleteConfirmShift = null
                     }) { Text(tr("Удалить"), color = Color(0xFFE5485D)) }
                 },
                 dismissButton = { TextButton(onClick = { deleteConfirmShift = null }) { Text(tr("Отмена")) } }
             )
         }
         if (showEarningsStats) {
            val periodStart = when (earningsPeriod) {
                "day" -> earningsAnchor
                "week" -> earningsAnchor.monday()
                "month" -> YearMonth.from(earningsAnchor).atDay(1)
                else -> LocalDate(earningsAnchor.year, 1, 1)
            }
            val periodEnd = when (earningsPeriod) {
                "day" -> periodStart
                "week" -> periodStart.plusDays(6)
                "month" -> periodStart.plusMonths(1).minusDays(1)
                else -> periodStart.plusYears(1).minusDays(1)
            }
            val periodShifts = shifts.filter { shift ->
                val date = runCatching { LocalDate.parse(shift.date) }.getOrNull()
                date != null && date in periodStart..periodEnd
            }.sortedByDescending { it.date }
            val totalMinutes = periodShifts.sumOf { it.paidMinutes() }
            val totalEarnings = periodShifts.sumOf { it.earnings() }
            val average = if (periodShifts.isEmpty()) 0.0 else totalEarnings / periodShifts.size
            AlertDialog(
                onDismissRequest = { showEarningsStats = false },
                shape = RoundedCornerShape(28.dp),
                containerColor = if (dark) Color(0xFF17263B) else Color(0xFFF8FAFE),
                title = {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(tr("Статистика заработка"), fontWeight = FontWeight.Bold)
                        IconButton(onClick = { showEarningsStats = false }) { Icon(Icons.Default.Close, contentDescription = tr("Закрыть")) }
                    }
                },
                text = {
                    Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("day" to "День", "week" to "Неделя", "month" to "Месяц", "year" to "Год").forEach { (key, label) ->
                                val selectedPeriod = earningsPeriod == key
                                TextButton(onClick = { earningsPeriod = key }) {
                                    Text(tr(label), color = if (selectedPeriod) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = if (selectedPeriod) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            IconButton(onClick = { earningsAnchor = when (earningsPeriod) { "day" -> earningsAnchor.minusDays(1); "week" -> earningsAnchor.minusWeeks(1); "month" -> earningsAnchor.minusMonths(1); else -> earningsAnchor.minusYears(1) } }) { Icon(Icons.Default.ArrowBack, contentDescription = null) }
                            Text(
                                when (earningsPeriod) {
                                    "day" -> earningsAnchor.label("d MMMM yyyy", LocalAppLanguage.current)
                                    "week" -> "${periodStart.label("d MMM", LocalAppLanguage.current)} – ${periodEnd.label("d MMM yyyy", LocalAppLanguage.current)}"
                                    "month" -> earningsAnchor.label("LLLL yyyy", LocalAppLanguage.current)
                                    else -> earningsAnchor.year.toString()
                                },
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { earningsAnchor = when (earningsPeriod) { "day" -> earningsAnchor.plusDays(1); "week" -> earningsAnchor.plusWeeks(1); "month" -> earningsAnchor.plusMonths(1); else -> earningsAnchor.plusYears(1) } }) { Icon(Icons.Default.ArrowForward, contentDescription = null) }
                        }
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)), shape = RoundedCornerShape(22.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(tr("Общий заработок"), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                                Text("$currencySymbol${decimal(2, totalEarnings)}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(Modifier.weight(1f)) {
                                Text(tr("Отработано"), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                                Text("${totalMinutes / 60} ч ${totalMinutes % 60} мин", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(tr("Смены"), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                                Text(periodShifts.size.toString(), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(tr("Среднее за смену"), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                                Text("$currencySymbol${decimal(2, average)}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        Text(tr("Смены за период"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        if (periodShifts.isEmpty()) {
                            Text(tr("Нет смен"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            periodShifts.forEach { shift ->
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(Modifier.weight(1f)) {
                                        Text("${LocalDate.parse(shift.date).label("d MMM", LocalAppLanguage.current)} · ${shift.start}–${shift.end}", fontWeight = FontWeight.SemiBold)
                                        Text("${shift.paidMinutes() / 60} ч ${shift.paidMinutes() % 60} мин · ×${shift.multiplier}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text("$currencySymbol${decimal(2, shift.earnings())}", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showEarningsStats = false }) { Text(tr("Закрыть")) } }
            )
        }
        if (showShiftBreakdown && breakdownShift != null) {
            val item = breakdownShift!!
            val startMinutes = item.start.split(":").let { (it.getOrNull(0)?.toIntOrNull() ?: 0) * 60 + (it.getOrNull(1)?.toIntOrNull() ?: 0) }
            val endMinutes = item.end.split(":").let { (it.getOrNull(0)?.toIntOrNull() ?: 0) * 60 + (it.getOrNull(1)?.toIntOrNull() ?: 0) }
            val durationMinutes = (endMinutes - startMinutes).let { if (it < 0) it + 1440 else it }
            AlertDialog(
                onDismissRequest = { showShiftBreakdown = false },
                shape = RoundedCornerShape(26.dp),
                containerColor = if (dark) Color(0xFF17263B) else Color(0xFFF8FAFE),
                title = { Text(tr("Разбор смены")) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("${item.start} – ${item.end}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${tr("Продолжительность")}: ${durationMinutes / 60} ${tr("ч")} ${durationMinutes % 60} ${tr("мин")}")
                        Text("${tr("Перерыв вычтен")}: ${item.breakMinutes} ${tr("мин")}")
                        Text("${tr("Оплачиваемое время")}: ${item.paidMinutes() / 60} ${tr("ч")} ${item.paidMinutes() % 60} ${tr("мин")}")
                        Text("${tr("Ставка и множитель")}: $currencySymbol${decimal(2, item.rate)} × ${item.multiplier}")
                        HorizontalDivider()
                        Text("${tr("Заработок")}: $currencySymbol${decimal(2, item.earnings())}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        if (endMinutes < startMinutes) Text(tr("Ночная смена"), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    }
                },
                confirmButton = { TextButton(onClick = { showShiftBreakdown = false }) { Text(tr("Закрыть")) } }
            )
        }
        if (showOvertimeDetails) {
            val monthShifts = shifts.filter { runCatching { YearMonth.from(LocalDate.parse(it.date)) == overtimeMonth }.getOrDefault(false) }
            val worked = monthShifts.sumOf { it.paidMinutes() }
            val overtime = overtimeMinutesForMonth(shifts, overtimeMonth, overtimeMode, dailyNormHours, weeklyNormHours)
            AlertDialog(
                onDismissRequest = { showOvertimeDetails = false },
                shape = RoundedCornerShape(26.dp),
                containerColor = if (dark) Color(0xFF17263B) else Color(0xFFF8FAFE),
                title = { Text(tr("Переработка за месяц")) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            IconButton(onClick = { overtimeMonth = overtimeMonth.minusMonths(1) }) { Icon(Icons.Default.ArrowBack, contentDescription = tr("Предыдущий месяц")) }
                            Text(overtimeMonth.atDay(1).label("LLLL yyyy", LocalAppLanguage.current).replaceFirstChar { it.uppercase() }, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { overtimeMonth = overtimeMonth.plusMonths(1) }) { Icon(Icons.Default.ArrowForward, contentDescription = tr("Следующий месяц")) }
                        }
                        Text("${tr("Отработано")}: ${worked / 60} ч ${worked % 60} мин", style = MaterialTheme.typography.titleMedium)
                        Text(if (overtime > 0) "${tr("Переработка")}: ${overtime / 60} ч ${overtime % 60} мин" else tr("Переработки нет"),
                            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                            color = if (overtime > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        Text(if (overtimeMode == "shift") "${tr("Норма")}: $dailyNormHours ч ${tr("за смену")}" else "${tr("Норма")}: $weeklyNormHours ч ${tr("за неделю")}", style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = { TextButton(onClick = { showOvertimeDetails = false }) { Text(tr("Закрыть")) } }
            )
        }
        if (showCurrencyPicker) {
            val currencies = listOf("EUR" to tr("Евро (€)"), "USD" to "Доллар США ($)", "GBP" to tr("Фунт (£)"), "PLN" to tr("Злотый (zł)"), "SEK" to tr("Шведская крона (kr)"), "NOK" to tr("Норвежская крона (kr)"), "DKK" to tr("Датская крона (kr)"), "CHF" to tr("Швейцарский франк (CHF)"), "JPY" to tr("Японская иена (¥)"), "CAD" to "Канадский доллар (C$)", "AUD" to "Австралийский доллар (A$)", "RUB" to tr("Российский рубль (₽)"))
            AlertDialog(
                onDismissRequest = { showCurrencyPicker = false },
                shape = RoundedCornerShape(26.dp),
                containerColor = if (dark) Color(0xFF17263B) else Color(0xFFF8FAFE),
                title = { Text(tr("Выбор валюты"), color = MaterialTheme.colorScheme.onSurface) },
                text = {
                    Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                        currencies.forEach { (code, name) ->
                            Row(Modifier.fillMaxWidth().clickable {
                                currency = code
                                scope.launch { activity.store.edit { it[currencyKey] = code } }
                                showCurrencyPicker = false
                            }, verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = currency == code, onClick = {
                                    currency = code
                                    scope.launch { activity.store.edit { it[currencyKey] = code } }
                                    showCurrencyPicker = false
                                })
                                Text(name, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showCurrencyPicker = false }) { Text(tr("Закрыть")) } }
            )
        }
        if (showReleaseNotes) {
            AlertDialog(
                onDismissRequest = { showReleaseNotes = false },
                shape = RoundedCornerShape(26.dp),
                containerColor = if (dark) Color(0xFF17263B) else Color(0xFFF8FAFE),
                title = { Text(tr("История обновлений")) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("WorkCalendar 1.3.0", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(when(LocalAppLanguage.current) {
                        "ru" -> "Первая версия для iPhone. Обновления через App Store будут доступны после публикации."
                        "lv" -> "Pirmā iPhone versija. Pēc publicēšanas atjauninājumi būs pieejami App Store."
                        else -> "First iPhone version. Updates will be available via the App Store after publication."
                    })
                    }
                },
                confirmButton = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { activity.lookup.check(true, activity.status, resolvedLanguage(appLanguage)) }) {
                            Text(tr("Проверить обновления"))
                        }
                        TextButton(onClick = { showReleaseNotes = false }) { Text(tr("Закрыть")) }
                    }
                }
            )
        }
        if (showFinishShiftConfirm) {
        AlertDialog(
            onDismissRequest = { showFinishShiftConfirm = false },
            title = { Text(tr("Завершить смену?")) },
            text = { Text(tr("Текущее время будет записано как окончание смены. Время перерыва вычтется из оплачиваемых часов.")) },
            confirmButton = { TextButton(onClick = { finishWorkShift() }) { Text(tr("Завершить")) } },
            dismissButton = { TextButton(onClick = { showFinishShiftConfirm = false }) { Text(tr("Отмена")) } },
            shape = RoundedCornerShape(26.dp),
            containerColor = if (dark) Color(0xFF17263B) else Color(0xFFF8FAFE)
        )
    }
    if (showDeveloperMenu) {
        AlertDialog(onDismissRequest = { showDeveloperMenu = false },
            title = { Text("Дополнительные возможности") },
            text = { TextButton(onClick = {
                showDeveloperMenu = false
                onboardingCompleted = false
                scope.launch { activity.store.edit { it[onboardingDoneKey] = false } }
            }) { Text("Принудительно открыть начальную настройку") } },
            confirmButton = { TextButton(onClick = { showDeveloperMenu = false }) { Text("Закрыть") } })
    }
    if (showRateEditor) {
            RateDialog(
                currentRate = hourlyRate,
                onDismiss = { showRateEditor = false },
                onSave = { value, replaceRecent ->
                    saveRate(value, replaceRecent)
                    showRateEditor = false
                }
            )
        }
    }
    }
    }
}

@Composable
private fun LanguagePickerDialog(selected: String, dark: Boolean, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = if (dark) Color(0xFF17263B) else Color(0xFFF8FAFE),
        title = { Text(tr("Язык приложения")) },
        text = {
            Column {
                listOf("system" to "Как в системе", "lv" to "Latviešu", "en" to "English", "ru" to "Русский").forEach { item ->
                    Row(Modifier.fillMaxWidth().clickable { onSelect(item.first) }, verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected == item.first, onClick = { onSelect(item.first) })
                        Text(tr(item.second))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("Закрыть")) } }
    )
}

@Composable
private fun OnboardingWizard(
    initialLanguage: String,
    initialName: String,
    initialRate: Double,
    initialRateType: String,
    onComplete: (String, String, Double, String) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var language by remember { mutableStateOf(initialLanguage) }
    var name by remember { mutableStateOf(initialName) }
    var rate by remember { mutableStateOf(if (initialRate > 0.0) decimal(2, initialRate) else "") }
    var rateType by remember { mutableStateOf(initialRateType) }
    val lang = resolvedLanguage(language)
    val bg = Color(0xFF0B1424)
    val card = Color(0xFF17263B)
    val accent = Color(0xFF9CCBFF)
    val white = Color(0xFFF2F6FF)
    val muted = Color(0xFFC5C5D1)
    val title = when (lang) {
        "lv" -> listOf("Izvēlieties valodu", "Kā jūs sauc?", "Jūsu stundas likme", "Vai viss ir pareizi?")[step]
        "en" -> listOf("Choose your language", "What is your name?", "Your hourly rate", "Is everything correct?")[step]
        else -> listOf(tr("Выберите язык"), tr("Как вас зовут?"), tr("Ваша часовая ставка"), tr("Всё верно?"))[step]
    }
    val subtitle = when (lang) {
        "lv" -> listOf("To vēlāk var mainīt iestatījumos", "Vārds būs redzams sākuma ekrānā", "Izvēlieties neto vai bruto likmi", "Pārbaudiet ievadītos datus")[step]
        "en" -> listOf("You can change it later in Settings", "Your name will appear on the home screen", "Choose a net or gross rate", "Review your details")[step]
        else -> listOf(tr("Его можно изменить позже в настройках"), tr("Имя появится в приветствии на главном экране"), tr("Укажите сумму и выберите, до или после налогов"), tr("Проверьте данные. Чтобы исправить, вернитесь назад"))[step]
    }
    val next = when (lang) { "lv" -> if (step == 3) "Sākt darbu" else "Tālāk"; "en" -> if (step == 3) "Start using WorkCalendar" else "Next"; else -> if (step == 3) tr("Начать работу") else tr("Далее") }
    Column(Modifier.fillMaxSize().background(bg).safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Column(verticalArrangement = Arrangement.spacedBy(26.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                repeat(4) { i ->
                    Box(Modifier.padding(horizontal = 7.dp).size(if (i == step) 24.dp else 12.dp).border(if (i == step) 2.dp else 0.dp, accent, RoundedCornerShape(50.dp)).background(if (i <= step) accent else Color(0xFF3B485B), RoundedCornerShape(50.dp)))
                }
            }
            if (step > 0) TextButton(onClick = { step-- }) { Text("←  " + when (lang) { "lv" -> "Atpakaļ"; "en" -> "Back"; else -> tr("Назад") }, color = accent) }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(title, color = white, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                Text(subtitle, color = muted, style = MaterialTheme.typography.titleMedium)
            }
            when (step) {
                0 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf("system" to "Как в системе", "lv" to "Latviešu", "en" to "English", "ru" to "Русский").forEach { item ->
                        Surface(Modifier.fillMaxWidth().clickable { language = item.first }, color = card, shape = RoundedCornerShape(28.dp), border = BorderStroke(if (language == item.first) 2.dp else 1.dp, if (language == item.first) accent else Color(0xFF3B485B))) {
                            Row(Modifier.padding(22.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(item.second, color = white, style = MaterialTheme.typography.titleLarge)
                                if (language == item.first) Text("✓", color = accent, style = MaterialTheme.typography.headlineMedium)
                            }
                        }
                    }
                }
                1 -> OutlinedTextField(value = name, onValueChange = { name = it }, modifier = Modifier.fillMaxWidth(), label = { Text(if (lang == "en") "Name" else if (lang == "lv") "Vārds" else tr("Имя")) }, placeholder = { Text(if (lang == "en") "Your name" else if (lang == "lv") "Jūsu vārds" else tr("Ваше имя")) }, singleLine = true, shape = RoundedCornerShape(28.dp), textStyle = MaterialTheme.typography.bodyLarge.copy(color = white), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = white, unfocusedTextColor = white, cursorColor = accent, focusedLabelColor = accent, unfocusedLabelColor = muted, focusedBorderColor = accent, unfocusedBorderColor = Color(0xFF65758D), focusedPlaceholderColor = muted, unfocusedPlaceholderColor = muted))
                2 -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(Modifier.fillMaxWidth().background(card, RoundedCornerShape(28.dp)).padding(5.dp)) {
                        listOf("net" to if (lang == "en") "Net" else if (lang == "lv") "Neto" else tr("Нетто (на руки)"), "gross" to if (lang == "en") "Gross" else if (lang == "lv") "Bruto" else tr("Брутто (до налогов)")).forEach { item ->
                            Box(Modifier.weight(1f).background(if (rateType == item.first) accent else Color.Transparent, RoundedCornerShape(24.dp)).clickable { rateType = item.first }.padding(vertical = 16.dp), contentAlignment = Alignment.Center) { Text(item.second, color = if (rateType == item.first) Color(0xFF34205E) else white, textAlign = TextAlign.Center) }
                        }
                    }
                    OutlinedTextField(value = rate, onValueChange = { rate = it.replace(',', '.').filter { ch -> ch.isDigit() || ch == '.' } }, modifier = Modifier.fillMaxWidth(), label = { Text(if (lang == "en") "Rate, € per hour" else if (lang == "lv") "Likme, € stundā" else tr("Ставка, € в час")) }, placeholder = { Text("0.00") }, singleLine = true, shape = RoundedCornerShape(28.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(color = white), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = white, unfocusedTextColor = white, cursorColor = accent, focusedLabelColor = accent, unfocusedLabelColor = muted, focusedBorderColor = accent, unfocusedBorderColor = Color(0xFF65758D), focusedPlaceholderColor = muted, unfocusedPlaceholderColor = muted))
                }
                3 -> Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(28.dp)).padding(22.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    listOf(tr("Язык") to languageName(language), tr("Имя") to name.ifBlank { "—" }, tr("Ставка") to (rate.ifBlank { "0.00" } + tr(" € / ч")), tr("Тип ставки") to if (rateType == "net") tr("Нетто") else tr("Брутто")).forEachIndexed { index, item ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(item.first, color = muted); Text(item.second, color = white, fontWeight = FontWeight.Medium) }
                            if (index != 3) HorizontalDivider(color = Color(0xFF3B485B))
                        }
                    }
                }
            }
        }
        Button(onClick = {
            if (step < 3) step++ else onComplete(language, name.trim(), rate.toDoubleOrNull() ?: 12.0, rateType)
        }, modifier = Modifier.fillMaxWidth().height(78.dp), shape = RoundedCornerShape(50.dp), colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF34205E))) {
            Text(next, style = MaterialTheme.typography.titleLarge)
        }
        }
    }

@Composable
private fun TimeInput(label: String, value: String, onValueChange: (String) -> Unit) {
    val parts = value.split(":")
    val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
    val inputWidth = if (fontScale >= 1.25f) 60.dp else 56.dp
    val groupWidth = if (fontScale >= 1.25f) 144.dp else 136.dp
    var hour by remember(value) { mutableStateOf(parts.getOrNull(0)?.take(2) ?: "") }
    var minute by remember(value) { mutableStateOf(parts.getOrNull(1)?.take(2) ?: "") }
    Column(Modifier.width(groupWidth), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            OutlinedTextField(
                value = hour,
                onValueChange = { input ->
                    hour = input.filter(Char::isDigit).take(2)
                    onValueChange("$hour:$minute")
                },
                modifier = Modifier.width(inputWidth).heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp), singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, textAlign = TextAlign.Center), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), placeholder = { Text(tr("ЧЧ"), textAlign = TextAlign.Center) }
            )
            Text(":", fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = minute,
                onValueChange = { input ->
                    minute = input.filter(Char::isDigit).take(2)
                    onValueChange("$hour:$minute")
                },
                modifier = Modifier.width(inputWidth).heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp), singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, textAlign = TextAlign.Center), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), placeholder = { Text(tr("ММ"), textAlign = TextAlign.Center) }
            )
        }
        TextButton(onClick = {
            val now = nowLocal().time
            hour = now.hour.toString().padStart(2, '0')
            minute = now.minute.toString().padStart(2, '0')
            onValueChange("$hour:$minute")
        }, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp), modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(tr("Сейчас"))
        }
    }
}

@Composable
private fun ShiftDialog(
    date: LocalDate, initial: Shift?, defaultRate: Double, onDismiss: () -> Unit,
    onSave: (Shift) -> Unit, onDelete: () -> Unit
) {
    var start by remember { mutableStateOf(initial?.start ?: "08:00") }
    var end by remember { mutableStateOf(initial?.end ?: "17:00") }
    var pause by remember { mutableStateOf((initial?.breakMinutes ?: 60).toString()) }
    var mult by remember { mutableStateOf(initial?.multiplier ?: 1.0) }
    val validTime = Regex("^([01][0-9]|2[0-3]):[0-5][0-9]$")
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(30.dp),
        containerColor = if (MaterialTheme.colorScheme.onSurface == Color(0xFFF2F6FF))
            Color(0xFF17263B) else Color(0xFFF8FAFE),
        tonalElevation = 0.dp,
        title = { Text(if (initial == null) tr("Новая смена") else tr("Изменить смену")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(date.label("dd.MM.yyyy", LocalAppLanguage.current))
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    if (maxWidth < 320.dp) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            TimeInput(tr("Начало"), start) { start = it }
                            TimeInput(tr("Окончание"), end) { end = it }
                        }
                    } else {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Top) {
                            TimeInput(tr("Начало"), start) { start = it }
                            TimeInput(tr("Окончание"), end) { end = it }
                        }
                    }
                }
                OutlinedTextField(pause, { pause = it.filter(Char::isDigit).take(3) },
                    label = { Text(tr("Перерыв, минут")) }, singleLine = true)
                Text(tr("Оплата"))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1.0, 1.5, 2.0).forEach { value ->
                        FilterChip(selected = mult == value, onClick = { mult = value },
                            label = { Text("x${value}") },
                            colors = FilterChipDefaults.filterChipColors(containerColor = Color.Transparent, labelColor = MaterialTheme.colorScheme.onSurface, selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = Color.White))
                    }
                }
                Text(tr("Если окончание раньше начала, смена считается ночной и продолжается на следующий день."),
                    style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (validTime.matches(start) && validTime.matches(end) &&
                    pause.toIntOrNull() != null) {
                    onSave(Shift(date.toString(), start, end, pause.toInt(), initial?.rate ?: defaultRate, mult))
                }
            }) { Text(tr("Сохранить")) }
        },
        dismissButton = {
            Row {
                if (initial != null) TextButton(onClick = onDelete) { Icon(Icons.Default.Delete, null); Text(tr("Удалить")) }
                TextButton(onClick = onDismiss) { Text(tr("Отмена")) }
            }
        }
    )
}

@Composable
private fun RateDialog(
    currentRate: Double, onDismiss: () -> Unit, onSave: (Double, Boolean) -> Unit
) {
    var rate by remember { mutableStateOf(decimal(2, currentRate)) }
    var replaceRecent by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = if (MaterialTheme.colorScheme.onSurface == Color(0xFFF2F6FF))
            Color(0xFF17263B) else Color(0xFFF8FAFE),
        tonalElevation = 0.dp,
        title = { Text(tr("Изменить почасовую ставку")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = rate,
                    onValueChange = { rate = it.replace(',', '.').filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(tr("Ставка, /час")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                Text(tr("Как применить новую ставку?"))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = !replaceRecent, onClick = { replaceRecent = false })
                    Text(tr("Сохранить старые ставки в прошлых сменах"))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = replaceRecent, onClick = { replaceRecent = true })
                    Text(tr("Заменить ставку за последние 30 дней"))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { rate.toDoubleOrNull()?.takeIf { it >= 0 }?.let { onSave(it, replaceRecent) } }) {
                Text(tr("Сохранить"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Отмена")) } }
    )
}
