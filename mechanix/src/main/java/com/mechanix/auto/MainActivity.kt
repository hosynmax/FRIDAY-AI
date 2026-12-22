package com.mechanix.auto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

private val Ink=Color(0xFF080A0D)
private val Panel=Color(0xFF121A24)
private val Orange=Color(0xFFFF7A18)
private val Blue=Color(0xFF00B7FF)
private val Mint=Color(0xFF20D69A)
private val Muted=Color(0xFF9AA9B9)

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  enableEdgeToEdge()
  WindowCompat.setDecorFitsSystemWindows(window,false)
  WindowInsetsControllerCompat(window,window.decorView).apply{
   hide(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
   systemBarsBehavior=WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
  }
  setContent{MechanixApp()}
 }
}

data class Vehicle(val name:String,val maker:String,val group:String,val engine:String,val specs:String,val issues:List<String>,val checks:List<String>,val caveat:String)
data class Part(val name:String,val symptoms:String,val causes:String,val check:String,val fix:String,val safety:String)

private val vehicles=listOf(
 Vehicle("پژو ۲۰۶","ایران‌خودرو","سواری","TU3 / TU5 بسته به تیپ","هاچ‌بک دیفرانسیل جلو؛ تیپ و سال ساخت برای تشخیص قطعات ضروری است.",listOf("گزارش‌هایی از ایرادهای برقی، اتصالات و سنسورها در برخی نمونه‌ها","استهلاک دسته‌موتور و قطعات جلوبندی در کارکرد بالا","بررسی نشتی‌ها، وضعیت خنک‌کاری و سابقه تسمه‌تایم اهمیت دارد"),listOf("دیاگ و بررسی خطاهای فعال و ذخیره‌شده","بازدید دسته‌موتور، بوش‌ها، سیبک و لاستیک‌ها","بررسی فاکتور سرویس تسمه‌تایم و نشتی موتور"),"این موارد فهرست نقاط بررسی رایج‌اند، نه نرخ خرابی قطعی؛ تیپ، موتور و سال ساخت باید مشخص شود."),
 Vehicle("پژو ۲۰۷","ایران‌خودرو","سواری","TU5 / TU5P بسته به سال و تیپ","هاچ‌بک دیفرانسیل جلو؛ تجهیزات و قوای محرکه در نسخه‌های مختلف یکسان نیست.",listOf("بازدید مجموعه برقی، نمایشگر و تجهیزات رفاهی","بررسی جلوبندی، دسته‌موتور و صدای تعلیق","کنترل خنک‌کاری، نشتی و سوابق سرویس موتور"),listOf("تطبیق شماره موتور و تیپ با مدارک","تست تمام کلیدها، نمایشگر و تجهیزات","دیاگ و تست رانندگی روی مسیر ناهموار"),"تفاوت نسخه‌ها مهم است؛ مشخصات و خرابی یک تیپ را به تیپ دیگر تعمیم نده."),
 Vehicle("پژو ۴۰۵","ایران‌خودرو","سواری","XU7 و سایر نسخه‌ها بر اساس سال","سدان دیفرانسیل جلو؛ نوع موتور را پیش از انتخاب قطعه تعیین کنید.",listOf("بالا رفتن دما و آسیب واشر سرسیلندر در صورت تداوم داغ‌کردن","نشتی روغن از آب‌بندها و واشرها در خودروهای کارکرده","استهلاک کلاچ، جلوبندی و سیستم خنک‌کاری"),listOf("بررسی سابقه جوش آوردن، سطح آب و نشتی مدار در حالت سرد","تست فشار سیستم خنک‌کاری و بررسی آثار اختلاط روغن و آب توسط تعمیرکار","بررسی صدای گیربکس، کلاچ و لقی جلوبندی"),"واشر زدن را از روی یک علامت تشخیص نده؛ تست کمپرس/نشتی و بررسی تخصصی لازم است. در صورت داغی شدید توقف کن."),
 Vehicle("پژو پارس","ایران‌خودرو","سواری","XU7 / TU5 بسته به تیپ","سدان؛ موتور و تجهیزات با تیپ و سال تولید تغییر می‌کند.",listOf("در نسخه XU7 حساسیت ویژه به دمای موتور و سلامت خنک‌کاری","نشتی‌های روغن و آب در نمونه‌های پرکارکرد","بررسی کلاچ، جلوبندی و قطعات برقی"),listOf("شناسایی دقیق موتور از روی مدارک و کد موتور","بازدید رادیاتور، فن، ترموستات و نشتی","تست کلاچ، گیربکس و دیاگ"),"ایرادهای موتور XU7 را به نسخه TU5 نسبت نده؛ سابقه نگهداری تعیین‌کننده است."),
 Vehicle("دنا پلاس","ایران‌خودرو","سواری","EF7 / EF7 توربو بسته به تیپ","سدان؛ نوع تنفس موتور و گیربکس باید از روی تیپ تأیید شود.",listOf("کنترل مدار خنک‌کاری و نشتی‌ها","بررسی عملکرد توربو فقط در نسخه توربو","تست تجهیزات برقی، سنسورها و جلوبندی"),listOf("استارت سرد و دیاگ کامل","بررسی شیلنگ‌ها، سطح مایع و عملکرد فن","تست فشار بوست و نشتی روغن در نسخه توربو توسط متخصص"),"مشخصات توربو و تنفس طبیعی متفاوت است؛ داده‌های آن‌ها جدا نگه داشته شوند."),
 Vehicle("سورن پلاس","ایران‌خودرو","سواری","EF7 بسته به تیپ","سدان؛ مشخصات دقیق با سال و نوع سوخت تغییر می‌کند.",listOf("بررسی سیستم خنک‌کاری و آب‌بندی","کنترل عملکرد سنسورها و سیستم سوخت‌رسانی","بازدید جلوبندی و اتصالات برقی"),listOf("دیاگ، تست فن و ترموستات","بازدید نشتی روغن و آب","تطبیق قطعات با نوع سوخت و موتور"),"گزارش مالک به‌تنهایی اثبات نقص طراحی نیست."),
 Vehicle("رانا پلاس","ایران‌خودرو","سواری","TU5 / TU5P بسته به تیپ","سدان کوچک؛ تیپ و سال برای قطعات الکترونیکی مهم است.",listOf("بازدید جلوبندی و دسته‌موتور","کنترل خنک‌کاری و نشتی","تست تجهیزات برقی و سنسورها"),listOf("دیاگ و بررسی خطاهای ذخیره‌شده","تست رانندگی و بررسی لاستیک‌ها","بررسی سوابق سرویس"),"نقاط بررسی عمومی‌اند و نرخ خرابی مستند برای همه سال‌ها در دسترس نیست."),
 Vehicle("پراید ۱۳۱","سایپا","سواری","M13","سدان کوچک؛ ایمنی سازه‌ای و وضعیت شاسی در نمونه‌های کارکرده بسیار مهم است.",listOf("استهلاک جلوبندی، فرمان و بوش‌ها در کارکرد بالا","احتمال روغن‌سوزی در موتورهای فرسوده","بررسی سیم‌کشی، اتصالات و وضعیت بدنه و شاسی"),listOf("بررسی دود آبی و مصرف روغن","بازدید لقی چرخ، سیبک و اتصالات فرمان","کارشناسی شاسی و آثار تعمیر تصادف"),"خودروی قدیمی را از نظر ایمنی و سلامت سازه‌ای جدی کارشناسی کن."),
 Vehicle("تیبا","سایپا","سواری","M15","پلتفرم X200؛ موتور ۱.۵ لیتری در نسخه‌های رایج.",listOf("گزارش سفتی یا بد جا رفتن برخی دنده‌ها، به‌ویژه دنده عقب","صدای کابین و کیفیت مونتاژ از شکایت‌های مطرح‌شده","بازدید کلاچ، ترمز و جلوبندی"),listOf("تست تمام دنده‌ها در حالت سرد و گرم","گوش دادن به صدای اتاق و تعلیق","بررسی سوابق سرویس ترمز و کلاچ"),"گزارش‌ها از مالکان و راهنماهای خرید هستند؛ برای هر خودرو باید تست عملی انجام شود."),
 Vehicle("ساینا","سایپا","سواری","M15 / نسخه‌های به‌روزشده","پلتفرم X200؛ تجهیزات و استاندارد آلایندگی در سال‌ها فرق دارد.",listOf("گزارش‌هایی از ایراد تعویض دنده و کابل کلاچ","شکایت از بعضی ایرادهای برقی و کیفیت متریال","بررسی جلوبندی و صدای کابین"),listOf("تست کلاچ و تعویض دنده","تست چراغ‌ها، شیشه‌بالابر و تجهیزات","دیاگ و بازدید تعلیق"),"نسخه‌های S و دوگانه‌سوز ممکن است تجهیزات و قطعات متفاوت داشته باشند."),
 Vehicle("کوییک","سایپا","سواری","M15 / M15i بسته به نسخه","هاچ‌بک X200؛ نسخه‌های دستی، اتوماتیک و GX را تفکیک کنید.",listOf("شکایت از صدای کابین و کیفیت مونتاژ","گزارش‌هایی از ایرادهای برقی و سفتی تعویض دنده در دستی","بررسی وضعیت گیربکس CVT در نسخه اتوماتیک"),listOf("شناسایی دقیق گیربکس و موتور","تست تعویض دنده یا رفتار CVT","بررسی تجهیزات برقی و صدای اتاق"),"نسخه‌های GX و CVT را با مدل پایه یکی ندان؛ بررسی فنی متناسب با تیپ انجام شود."),
 Vehicle("شاهین","سایپا","سواری","M15TC توربو / ME16 در شاهین پلاس","پلتفرم SP100؛ G و GL و CVT و پلاس قوای محرکه یکسان ندارند.",listOf("در نسخه M15TC توربو: حساسیت بیشتر به نگهداری، روغن و کیفیت احتراق","گزارش صدای کمک‌های جلو و استهلاک برخی قطعات تعلیق","گزارش اختلال نمایشگر، دوربین یا صفحه‌آمپر در بعضی نمونه‌ها","در CVT: رفتار شروع حرکت، تأخیر و خطاهای گیربکس باید بررسی شود"),listOf("اول تیپ، کد موتور و نوع گیربکس را قطعی کن","استارت سرد، دود، نشتی اطراف توربو و خطاهای دیاگ","تست آرام D و R و حرکت در سربالایی برای CVT","بازدید کمک‌های جلو و تست نمایشگر و دوربین"),"موارد فوق گزارش‌های بررسی و مالکان‌اند، نه عیب قطعی همه خودروها. شاهین پلاس ME16 را با M15TC توربو اشتباه نگیر."),
 Vehicle("نیسان زامیاد","زامیاد","وانت","Z24 و نسخه‌های دیگر","وانت کاری؛ ظرفیت بار، نوع سوخت و سال ساخت در مشخصات فنی اثر دارد.",listOf("بازدید سیستم خنک‌کاری در کاربری پرفشار","کنترل کلاچ، گیربکس، دیفرانسیل و گاردان","بازرسی شاسی و فنرهای عقب در خودروهای پربار"),listOf("بازدید ترک و خوردگی شاسی","بررسی نشتی دیفرانسیل و گیربکس","تست ترمز با بار و بدون بار توسط متخصص"),"بار بیش از ظرفیت مجاز خطرناک است؛ ظرفیت دقیق را از پلاک و دفترچه همان مدل بخوان."),
 Vehicle("پادرا پلاس","زامیاد","وانت","بسته به تیپ و سال","وانت تجاری؛ تیپ و پیشرانه را از مدارک خودرو تطبیق دهید.",listOf("بازدید جلوبندی و تعلیق متناسب با بار","کنترل ترمز و سیستم انتقال قدرت","بررسی شاسی و اتصالات اتاق بار"),listOf("کارشناسی شاسی و نقاط اتصال","تست ترمز و فرمان","بررسی سرویس‌های انتقال قدرت"),"اطلاعات دقیق ظرفیت و موتور باید از پلاک و دفترچه همان نسخه تأیید شود."),
 Vehicle("وانت آریسان ۲","ایران‌خودرو","وانت","دوگانه‌سوز؛ کد موتور وابسته به نسخه","وانت سبک؛ مدار سوخت بنزین و گاز نیازمند بررسی مجزا است.",listOf("بازرسی اتصالات و نشتی مدار سوخت","کنترل سیستم خنک‌کاری و دمای موتور","بررسی کلاچ، تعلیق و شاسی در خودروهای باری"),listOf("تست نشتی گاز فقط با تجهیزات تخصصی","بازدید مدار خنک‌کاری و دیاگ","بررسی شاسی و فنرها"),"هرگونه نشتی گاز خطر فوری دارد؛ خودرو را خاموش و از منبع جرقه دور کن و به متخصص بسپار."),
 Vehicle("Volvo FH","Volvo","کامیون","بسته به نسل و کد موتور","کامیون سنگین؛ نسل، کد موتور، گیربکس و استاندارد آلایندگی باید مشخص شود.",listOf("بررسی خطاهای ECU و سامانه‌های پس‌پالایش","بازرسی ترمز بادی و تعلیق","کنترل نشتی و سوابق سرویس موتور و گیربکس"),listOf("خواندن خطا با ابزار سازگار ولوو","تست فشار و نشتی ترمز بادی توسط متخصص","تطبیق قطعات با VIN و نسل"),"برای کامیون از مشخصات سواری استفاده نکن؛ تعمیرات ترمز و هوای فشرده تخصصی‌اند."),
 Vehicle("Mercedes-Benz Actros","Mercedes-Benz","کامیون","بسته به نسل و کد موتور","کامیون سنگین؛ مشخصات بر اساس VIN و نسل متفاوت است.",listOf("بررسی خطاهای مدیریت موتور و گیربکس","بازرسی ترمز بادی و سامانه‌های ایمنی","کنترل سامانه آلایندگی و نشتی‌ها"),listOf("دیاگ تخصصی سازگار با نسل","بازرسی ترمز بادی","تطبیق شماره قطعات با VIN"),"مقادیر فشار، گشتاور و روش تعمیر باید از مستندات همان نسل استخراج شود."),
 Vehicle("Scania R","Scania","کامیون","بسته به نسل و کد موتور","کامیون سنگین؛ نسل و پیشرانه را از VIN شناسایی کنید.",listOf("بررسی سامانه مدیریت موتور و پس‌پالایش","کنترل ترمز بادی، تعلیق و انتقال قدرت","بررسی نشتی و سوابق سرویس"),listOf("دیاگ مخصوص اسکانیا","بازرسی ترمز و تعلیق توسط تعمیرکار سنگین","تطبیق مشخصات با VIN"),"راهنمای عمومی جایگزین دستورالعمل تعمیراتی سازنده نیست."),
 Vehicle("موتورسیکلت CG 125","متفرقه","موتورسیکلت","۱۲۵ سی‌سی؛ سازنده و نسخه متفاوت","تک‌سیلندر؛ نوع کاربراتور/انژکتور و ترمز با مدل فرق می‌کند.",listOf("بررسی زنجیر، دنده و کلاچ","کنترل نشتی روغن و صدای سوپاپ","بازرسی ترمز، لاستیک و سیستم شارژ"),listOf("تنظیم کشش زنجیر طبق دفترچه","بررسی روغن و نشتی","تست ترمز و چراغ‌ها"),"CG125 نام خانواده‌ای از مدل‌هاست؛ قطعات را فقط با مشخصات سازنده تطبیق بده.")
 ,Vehicle("تویوتا کرولا","Toyota","سواری","بسته به نسل: بنزینی یا هیبرید","سدان/هاچ‌بک کامپکت؛ نسل، بازار عرضه و کد موتور برای انتخاب قطعه ضروری است.",listOf("بررسی سلامت سیستم خنک‌کاری و پمپ آب در نسخه‌های مربوط","کنترل وضعیت گیربکس CVT یا اتوماتیک بر اساس نسل","بررسی باتری ۱۲ ولت و سامانه هیبرید در نسخه‌های هیبریدی"),listOf("تطبیق VIN و کد موتور","دیاگ همه واحدهای کنترل","بررسی سرویس گیربکس و خنک‌کاری طبق دفترچه"),"مشخصات کرولا بین نسل‌ها بسیار متفاوت است؛ این موارد چک‌لیست عمومی‌اند."),
 Vehicle("تویوتا کمری","Toyota","سدان","بنزینی یا هیبرید بسته به نسل","سدان متوسط؛ قوای محرکه و تجهیزات ایمنی وابسته به نسل و بازار است.",listOf("بررسی نشتی روغن و مایع خنک‌کننده","ارزیابی عملکرد گیربکس و تعویض نرم دنده","در نسخه هیبرید بررسی سلامت باتری و خنک‌کاری آن"),listOf("خواندن خطاهای همه ECUها","تست رانندگی و بررسی تعویض دنده","بازدید مدار خنک‌کاری و سوابق سرویس"),"برای تشخیص دقیق، سال و نسل خودرو باید مشخص شود."),
 Vehicle("تویوتا RAV4","Toyota","شاسی‌بلند","بنزینی یا هیبرید بسته به نسل","کراس‌اوور؛ نسخه AWD و FWD و پیشرانه‌های مختلف دارد.",listOf("بازرسی سیستم چهارچرخ محرک در نسخه AWD","کنترل تعلیق و بوش‌ها","بررسی سامانه هیبرید در نسخه مربوط"),listOf("تطبیق VIN و نوع انتقال قدرت","دیاگ سیستم AWD و قوای محرکه","بازدید روغن‌ها و سرویس‌های دوره‌ای"),"تفاوت نسل و بازار عرضه در قطعات و مشخصات مؤثر است."),
 Vehicle("هیوندای النترا","Hyundai","سدان","بسته به نسل و بازار؛ بنزینی/هیبرید در برخی نسل‌ها","سدان کامپکت؛ کد موتور و گیربکس با سال و بازار تغییر می‌کند.",listOf("بررسی صدای موتور و سابقه سرویس روغن","کنترل عملکرد گیربکس و دسته‌موتورها","بررسی جلوبندی و تجهیزات برقی"),listOf("شناسایی نسل و کد موتور","دیاگ و بررسی خطاهای ذخیره‌شده","تست گیربکس سرد و گرم"),"از تعمیم گزارش یک نسل به نسل دیگر خودداری شود."),
 Vehicle("هیوندای توسان","Hyundai","شاسی‌بلند","بسته به نسل: بنزینی، دیزل یا هیبرید","کراس‌اوور؛ سیستم انتقال قدرت و موتور بر اساس بازار متفاوت است.",listOf("بازرسی گیربکس و سیستم AWD در نسخه مربوط","کنترل توربو و مدار خنک‌کاری در موتورهای توربو","بررسی تعلیق و سنسورهای کمکی راننده"),listOf("تطبیق VIN و کد موتور","دیاگ موتور، گیربکس و سامانه‌های ایمنی","بازدید نشتی و تست رانندگی"),"مشخصات دقیق باید از اطلاعات همان خودرو استخراج شود."),
 Vehicle("کیا سراتو","Kia","سدان","بسته به نسل: بنزینی و گیربکس‌های متفاوت","سدان کامپکت؛ نسخه مونتاژی و وارداتی ممکن است تفاوت فنی داشته باشند.",listOf("بررسی عملکرد گیربکس اتوماتیک","کنترل جلوبندی و دسته‌موتور","بازدید سیستم خنک‌کاری و نشتی‌ها"),listOf("تطبیق نسل و موتور","دیاگ و تست گیربکس","بازرسی ترمز و تعلیق"),"قطعات نسخه‌های مختلف را بدون تطبیق کد فنی جایگزین نکن."),
 Vehicle("کیا اسپورتیج","Kia","شاسی‌بلند","بسته به نسل و بازار","کراس‌اوور؛ نسخه‌های دیفرانسیل جلو و چهارچرخ محرک موجودند.",listOf("کنترل عملکرد AWD در نسخه مربوط","بازرسی گیربکس و خنک‌کاری","بررسی سنسورها و تجهیزات برقی"),listOf("شناسایی نسل و VIN","دیاگ سامانه انتقال قدرت","تست رانندگی و بررسی نشتی"),"موارد بررسی به نسل و نوع موتور وابسته‌اند."),
 Vehicle("رنو تندر ۹۰","Renault","سواری","K4M در نسخه‌های رایج بازار ایران","سدان/هاچ‌بک اقتصادی؛ گیربکس دستی یا اتوماتیک بسته به نسخه.",listOf("بررسی دسته‌موتورها و لرزش","کنترل کوئل‌ها و سیستم جرقه‌زنی","بازرسی جلوبندی و نشتی‌ها"),listOf("دیاگ و بررسی misfire","تست دسته‌موتور و تعلیق","بررسی سرویس تسمه‌تایم طبق زمان‌بندی"),"نوع گیربکس و سال ساخت را پیش از سفارش قطعه تعیین کن."),
 Vehicle("رنو ساندرو","Renault","هاچ‌بک","K4M در نسخه‌های رایج بازار ایران","هاچ‌بک؛ مشخصات فنی نزدیک به خانواده تندر اما قطعات بدنه متفاوت‌اند.",listOf("بررسی کوئل و سیستم جرقه‌زنی","کنترل دسته‌موتورها و جلوبندی","بازرسی سیستم خنک‌کاری"),listOf("دیاگ موتور","بازدید بوش‌ها و سیبک‌ها","تطبیق قطعات با VIN"),"اشتراک فنی با تندر به معنی یکسان بودن همه قطعات نیست."),
 Vehicle("رنو داستر","Renault","شاسی‌بلند","بسته به نسل و بازار","کراس‌اوور؛ نسخه AWD و FWD و موتورهای متفاوت دارد.",listOf("بازرسی سامانه انتقال قدرت AWD","کنترل تعلیق و اتصالات زیر خودرو","بررسی گیربکس و مدار خنک‌کاری"),listOf("تطبیق VIN و نوع گیربکس","دیاگ و بررسی نشتی","بازدید اتصالات چهارچرخ محرک"),"قطعات و روش سرویس باید با نسل و موتور تطبیق داده شوند."),
 Vehicle("BMW سری ۳","BMW","سدان","بسته به نسل: بنزینی، دیزل یا هیبرید","سدان اسپرت؛ کد موتور و گیربکس برای هر نسل متفاوت است.",listOf("بررسی نشتی روغن و مایع خنک‌کننده","کنترل پمپ آب و ترموستات در موتورهای مربوط","بررسی خطاهای الکترونیکی و تعلیق"),listOf("دیاگ تخصصی BMW","تست فشار مدار خنک‌کاری","تطبیق قطعات با VIN و کد موتور"),"بدون تعیین نسل و کد موتور، ارائه مشخصات عددی دقیق قابل اعتماد نیست."),
 Vehicle("مرسدس‌بنز C-Class","Mercedes-Benz","سدان","بسته به نسل و تیپ","سدان لوکس؛ موتور، گیربکس و سامانه‌های الکترونیکی در نسل‌ها متفاوت‌اند.",listOf("بررسی نشتی روغن و خنک‌کننده","کنترل عملکرد گیربکس اتوماتیک","دیاگ سامانه‌های ایمنی و بدنه"),listOf("تطبیق VIN و کد موتور","اسکن تخصصی همه ماژول‌ها","بازدید مدار خنک‌کاری و سرویس گیربکس"),"از داده‌های عمومی برای تعیین گشتاور یا روغن دقیق استفاده نکن؛ مرجع سازنده لازم است.")

)

private val parts=listOf(
 Part("موتور و سرسیلندر","داغ کردن، بدکارکردن، افت توان یا دود غیرعادی","کمبود مایع خنک‌کننده، ترموستات، فن، نشتی، واشر سرسیلندر یا ایراد احتراق از احتمال‌ها هستند.","ابتدا در حالت سرد سطح مایع و نشتی را ببین؛ تست فشار، کمپرس و گازهای احتراق باید با ابزار مناسب انجام شود.","علت اصلی را رفع کن؛ تعویض واشر بدون بررسی تاب سرسیلندر و علت داغی ممکن است خرابی را برگرداند.","در داغی شدید درِ رادیاتور را باز نکن؛ خودرو را متوقف و خاموش کن."),
 Part("سیستم خنک‌کاری","بالا رفتن آمپر، کم شدن آب یا نشتی","رادیاتور، شیلنگ، واترپمپ، ترموستات، فن یا درپوش معیوب ممکن است علت باشد.","فقط در حالت سرد سطح مایع و نشتی را بررسی کن؛ عملکرد فن و تست فشار را به تعمیرکار بسپار.","قطعه معیوب را با مشخصات صحیح جایگزین و مدار را طبق دستور همان خودرو هواگیری کن.","مایع داغ تحت فشار می‌تواند سوختگی شدید ایجاد کند."),
 Part("سیستم ترمز","صدای غیرعادی، لرزش یا کاهش قدرت ترمز","لنت، دیسک، کالیپر، نشتی، هوا در مدار یا خرابی بوستر محتمل است.","سطح روغن، نشتی، ضخامت لنت و وضعیت دیسک باید اندازه‌گیری شود.","در صورت نشتی یا افت ترمز خودرو را حرکت نده؛ تعمیر و هواگیری را به فرد ماهر بسپار.","خرابی ترمز خطر جانی دارد؛ رانندگی آزمایشی نکن."),
 Part("باتری و شارژ","استارت ضعیف یا روشن شدن چراغ باتری","باتری فرسوده، اتصال بدنه، دینام، تسمه یا مصرف‌کننده پنهان ممکن است عامل باشد.","اتصالات را از نظر سولفاته و شل بودن بررسی کن؛ تست باتری و شارژ با ابزار انجام شود.","باتری و دینام را بر اساس نتیجه تست بررسی کن؛ قطب‌ها را اشتباه متصل نکن.","باتری گاز قابل اشتعال تولید می‌کند؛ از جرقه و اتصال کوتاه دوری کن."),
 Part("سوخت‌رسانی و انژکتور","ریپ زدن، بد روشن شدن یا افت شتاب","فشار سوخت، فیلتر، پمپ، انژکتور، نشتی هوا یا سنسورها ممکن است دخیل باشند.","کد خطا و فشار سوخت با ابزار مناسب بررسی شود؛ قطعه را بدون تست تعویض نکن.","سرویس را مطابق مشخصات سازنده انجام بده و نشتی سوخت را جدی بگیر.","سیستم سوخت را نزدیک شعله یا جرقه باز نکن."),
 Part("جلوبندی و فرمان","تق‌تق، کشیدن خودرو یا لرزش فرمان","بوش، سیبک، میل موج‌گیر، کمک‌فنر، لاستیک یا تنظیم زوایا ممکن است ایراد داشته باشد.","لقی قطعات، سایش لاستیک و کمک‌ها بازدید و زوایای چرخ با دستگاه سنجیده شود.","قطعه دارای لقی خطرناک را تعویض و سپس میزان فرمان را تنظیم کن.","زیر خودرویی که فقط با جک نگه داشته شده نرو."),
 Part("کلاچ و گیربکس","سخت جا رفتن دنده، لغزش، لرزش یا صدای زوزه","صفحه و دیسک، بلبرینگ، کابل یا پمپ کلاچ، روغن و اجزای داخلی گیربکس مطرح‌اند.","سطح نشتی، عملکرد پدال و رفتار دنده‌ها در سرد و گرم بررسی شود.","روغن و قطعات فقط با مشخصات گیربکس همان خودرو انتخاب شوند.","باز کردن گیربکس نیازمند ابزار و مهارت تخصصی است."),
 Part("روغن‌کاری موتور","چراغ فشار روغن، صدای یاتاقان یا روغن‌ریزی","کمبود روغن، روغن نامناسب، فیلتر یا پمپ معیوب و افت فشار واقعی از احتمال‌هاست.","سطح روغن طبق دفترچه و روی سطح صاف بررسی شود؛ فشار با گیج مکانیکی سنجیده شود.","اگر چراغ فشار روغن روشن است موتور را خاموش کن و تا رفع علت روشن نکن.","ادامه کار موتور با فشار روغن پایین می‌تواند آسیب سنگین ایجاد کند."),
 Part("برق و سنسورها","چراغ چک، خاموشی، بدکارکردن یا خطای متناوب","اتصال بدنه، سیم‌کشی، فیوز، رله، سنسور یا ECU ممکن است علت باشد.","کد خطا را پیش از پاک کردن ثبت کن؛ تغذیه، اتصال بدنه و سیم‌کشی با نقشه همان مدل بررسی شود.","قطعه را بر اساس تست و نقشه همان نسخه تعمیر یا تعویض کن.","در خودروهای هیبریدی/برقی به کابل‌های ولتاژ بالا دست نزن.")
)

@Composable fun MechanixApp(){
 var tab by remember{mutableStateOf("خانه")}
 var query by remember{mutableStateOf("")}
 var selectedVehicle by remember{mutableStateOf<Vehicle?>(null)}
 var selectedPart by remember{mutableStateOf<Part?>(null)}
 var about by remember{mutableStateOf(false)}
 BackHandler(enabled=selectedVehicle!=null || selectedPart!=null || tab!="خانه") {
  when { selectedPart!=null -> selectedPart=null; selectedVehicle!=null -> selectedVehicle=null; else -> { tab="خانه"; query="" } }
 }
 val filteredVehicles=vehicles.filter{it.name.contains(query,true)||it.maker.contains(query,true)||it.group.contains(query,true)||it.engine.contains(query,true)}
 val filteredParts=parts.filter{it.name.contains(query,true)||it.symptoms.contains(query,true)}
 MaterialTheme(colorScheme=darkColorScheme(primary=Orange,secondary=Blue,background=Ink,surface=Panel,onPrimary=Ink,onBackground=Color.White,onSurface=Color.White)){
  Box(Modifier.fillMaxSize().background(Ink)){
   Column(Modifier.fillMaxSize().padding(horizontal=16.dp)){
    Spacer(Modifier.height(32.dp))
    Row(verticalAlignment=Alignment.CenterVertically){
     Column(Modifier.weight(1f)){
      Text("MECHANIX",color=Orange,fontSize=25.sp,fontWeight=FontWeight.Black,letterSpacing=2.sp)
      Text("AUTOMOTIVE INTELLIGENCE • مکانیکز",color=Muted,fontSize=9.sp,letterSpacing=1.sp)
     }
     IconButton(onClick={about=true}){Icon(Icons.Default.Info,"درباره",tint=Blue)}
    }
    Spacer(Modifier.height(10.dp))
    when{
     selectedPart!=null->PartDetail(selectedPart!!){selectedPart=null}
     selectedVehicle!=null->VehicleDetail(selectedVehicle!!){selectedVehicle=null}
     tab=="خودروها"->VehicleList(query,{query=it},filteredVehicles){selectedVehicle=it}
     tab=="قطعات"->PartsList(query,{query=it},filteredParts){selectedPart=it}
     tab=="عیب‌یابی"->Diagnosis{selectedPart=it}
     else->Home({tab="خودروها"},{tab="قطعات"},{tab="عیب‌یابی"},{selectedPart=it})
    }
    Spacer(Modifier.weight(1f))
    NavigationBar(containerColor=Panel,modifier=Modifier.padding(bottom=10.dp),windowInsets=WindowInsets(0)){
     listOf("خانه","خودروها","قطعات","عیب‌یابی").forEach{t->
      NavigationBarItem(selected=tab==t,onClick={tab=t;selectedVehicle=null;selectedPart=null;query=""},
       icon={Icon(when(t){"خانه"->Icons.Default.Home;"خودروها"->Icons.Default.DirectionsCar;"قطعات"->Icons.Default.Settings;else->Icons.Default.Build},null)},
       label={Text(t,fontSize=10.sp)},colors=NavigationBarItemDefaults.colors(selectedIconColor=Orange,selectedTextColor=Orange,indicatorColor=Orange.copy(alpha=.15f),unselectedIconColor=Muted,unselectedTextColor=Muted))
     }
    }
   }
   if(about)AlertDialog(onDismissRequest={about=false},confirmButton={TextButton(onClick={about=false}){Text("باشه")}},title={Text("MECHANIX 1.1",color=Orange)},text={Text("دانشنامه آموزشی خودرو با بانک نمونه خودروها، راهنمای قطعات، نقاط بررسی و عیب‌یابی اولیه. داده‌های خرابی با برچسب گزارش/نقطه بررسی نمایش داده می‌شوند و تشخیص قطعی نیستند. اطلاعات دقیق هر خودرو باید با سال، تیپ و کد موتور تطبیق داده شود.")},containerColor=Panel)
  }
 }
}

@Composable private fun Home(onVehicles:()->Unit,onParts:()->Unit,onDiagnosis:()->Unit,onPart:(Part)->Unit){
 LazyColumn(verticalArrangement=Arrangement.spacedBy(12.dp),contentPadding=PaddingValues(bottom=8.dp)){
  item{
   Box(Modifier.fillMaxWidth().height(188.dp).background(Brush.linearGradient(listOf(Color(0xFF152A3A),Color(0xFF151B25),Color(0xFF54290F))),RoundedCornerShape(24.dp)).padding(18.dp)){
    Column(Modifier.align(Alignment.CenterStart)){
     Text("کارگاه هوشمند خودرو",color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Black)
     Text("از نشانه تا علت احتمالی و روش بررسی",color=Muted,fontSize=11.sp)
     Spacer(Modifier.height(13.dp))
     Button(onClick=onDiagnosis,colors=ButtonDefaults.buttonColors(containerColor=Orange),shape=RoundedCornerShape(12.dp)){Text("شروع عیب‌یابی")}
    }
    Icon(Icons.Default.Build,null,tint=Blue.copy(alpha=.45f),modifier=Modifier.align(Alignment.CenterEnd).size(76.dp))
   }
  }
  item{Row(horizontalArrangement=Arrangement.spacedBy(9.dp)){MetricCard("خودروها",vehicles.size.toString(),Icons.Default.DirectionsCar,Modifier.weight(1f),onVehicles);MetricCard("سیستم‌ها",parts.size.toString(),Icons.Default.Settings,Modifier.weight(1f),onParts)}}
  item{Text("سیستم‌های پرکاربرد",color=Color.White,fontSize=17.sp,fontWeight=FontWeight.Bold)}
  items(parts.take(5)){p->PartRow(p){onPart(p)}}
  item{Text("محتوای آموزشی است؛ برای تعمیر واقعی از دفترچه همان خودرو و متخصص استفاده کن.",color=Muted,fontSize=10.sp,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth().padding(10.dp))}
 }
}
@Composable private fun MetricCard(title:String,value:String,icon:ImageVector,modifier:Modifier,onClick:()->Unit){
 Surface(modifier.clickable{onClick()},color=Panel,shape=RoundedCornerShape(17.dp)){Column(Modifier.padding(13.dp)){Icon(icon,null,tint=Blue);Text(value,color=Orange,fontSize=23.sp,fontWeight=FontWeight.Bold);Text(title,color=Muted,fontSize=11.sp)}}
}
@Composable private fun SearchBox(value:String,onChange:(String)->Unit,hint:String){
 OutlinedTextField(value=value,onValueChange=onChange,modifier=Modifier.fillMaxWidth(),placeholder={Text(hint,fontSize=12.sp)},leadingIcon={Icon(Icons.Default.Search,null,tint=Orange)},singleLine=true,shape=RoundedCornerShape(14.dp),colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Orange,unfocusedBorderColor=Panel,focusedTextColor=Color.White,unfocusedTextColor=Color.White))
}
@Composable private fun VehicleList(query:String,onQuery:(String)->Unit,list:List<Vehicle>,onSelect:(Vehicle)->Unit){
 Column{Text("بانک خودروها",color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.height(9.dp));SearchBox(query,onQuery,"نام خودرو، سازنده یا کد موتور…");Spacer(Modifier.height(8.dp))
  LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)){items(list){v->Surface(Modifier.fillMaxWidth().clickable{onSelect(v)},color=Panel,shape=RoundedCornerShape(15.dp)){Row(Modifier.padding(13.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.DirectionsCar,null,tint=Orange,modifier=Modifier.size(28.dp));Spacer(Modifier.width(10.dp));Column(Modifier.weight(1f)){Text(v.name,color=Color.White,fontWeight=FontWeight.Bold);Text("${v.maker} • ${v.group} • ${v.engine}",color=Muted,fontSize=10.sp)};Icon(Icons.Default.ChevronLeft,null,tint=Blue)}}}}
 }
}
@Composable private fun VehicleDetail(v:Vehicle,back:()->Unit){
 LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp),contentPadding=PaddingValues(bottom=8.dp)){
  item{Text("‹ بازگشت",color=Orange,modifier=Modifier.clickable{back()});Spacer(Modifier.height(4.dp));Text(v.name,color=Color.White,fontSize=25.sp,fontWeight=FontWeight.Black);Text("${v.maker} • ${v.group}",color=Blue,fontSize=12.sp)}
  item{InfoCard("پیشرانه / نسخه",v.engine)}
  item{InfoCard("معرفی فنی",v.specs)}
  item{SectionTitle("نقاط ضعف و موارد پرتکرار برای بررسی")}
  items(v.issues){issue->InfoCard("گزارش / نقطه بررسی",issue)}
  item{SectionTitle("چک‌لیست کارشناسی")}
  items(v.checks){check->InfoCard("آزمون پیشنهادی",check)}
  item{InfoCard("محدودیت و اعتبار داده",v.caveat)}
  item{InfoCard("ایمنی","در صورت روشن شدن چراغ فشار روغن، بالا رفتن شدید دما، افت ترمز، بوی سوخت یا نشتی گاز، رانندگی را متوقف کن و از متخصص کمک بگیر.")}
 }
}
@Composable private fun PartsList(query:String,onQuery:(String)->Unit,list:List<Part>,onSelect:(Part)->Unit){
 Column{Text("دانشنامه قطعات و سیستم‌ها",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.height(8.dp));SearchBox(query,onQuery,"جستجوی قطعه یا نشانه خرابی…");Spacer(Modifier.height(8.dp));LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)){items(list){PartRow(it){onSelect(it)}}}}
}
@Composable private fun PartRow(p:Part,onClick:()->Unit){
 Surface(Modifier.fillMaxWidth().clickable(onClick=onClick),color=Panel,shape=RoundedCornerShape(15.dp)){Row(Modifier.padding(13.dp),verticalAlignment=Alignment.CenterVertically){Surface(color=Orange.copy(alpha=.14f),shape=RoundedCornerShape(12.dp)){Icon(Icons.Default.Build,null,tint=Orange,modifier=Modifier.padding(10.dp))};Spacer(Modifier.width(10.dp));Column(Modifier.weight(1f)){Text(p.name,color=Color.White,fontWeight=FontWeight.Bold);Text(p.symptoms,color=Muted,fontSize=10.sp,maxLines=2)};Icon(Icons.Default.ChevronLeft,null,tint=Blue)}}
}
@Composable private fun PartDetail(p:Part,back:()->Unit){
 LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp),contentPadding=PaddingValues(bottom=8.dp)){
  item{Text("‹ بازگشت",color=Orange,modifier=Modifier.clickable{back()});Text(p.name,color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Bold)}
  item{InfoCard("علائم",p.symptoms)};item{InfoCard("علت‌های محتمل",p.causes)};item{InfoCard("روش بررسی",p.check)};item{InfoCard("اقدام پیشنهادی",p.fix)};item{InfoCard("هشدار ایمنی",p.safety)}
 }
}
@Composable private fun Diagnosis(onSelect:(Part)->Unit){
 Column{Text("عیب‌یابی بر اساس نشانه",color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Bold);Text("نشانه را انتخاب کن؛ موارد زیر احتمال‌های اولیه‌اند، نه تشخیص قطعی.",color=Muted,fontSize=11.sp);Spacer(Modifier.height(9.dp));LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)){items(parts){p->Surface(Modifier.fillMaxWidth().clickable{onSelect(p)},color=Panel,shape=RoundedCornerShape(14.dp)){Column(Modifier.padding(13.dp)){Text(p.symptoms,color=Color.White,fontWeight=FontWeight.SemiBold);Text("سیستم: ${p.name}  ←",color=Orange,fontSize=11.sp)}}}}}
}
@Composable private fun SectionTitle(s:String){Text(s,color=Blue,fontSize=15.sp,fontWeight=FontWeight.Bold)}
@Composable private fun InfoCard(title:String,body:String){
 Surface(color=Panel,shape=RoundedCornerShape(15.dp),modifier=Modifier.fillMaxWidth()){Column(Modifier.padding(13.dp)){Text(title,color=Orange,fontWeight=FontWeight.Bold,fontSize=12.sp);Spacer(Modifier.height(5.dp));Text(body,color=Color(0xFFD8E0E9),fontSize=12.sp,lineHeight=19.sp)}}
}
