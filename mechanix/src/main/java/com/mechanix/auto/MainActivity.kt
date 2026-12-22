package com.mechanix.auto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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

private val Ink = Color(0xFF080B10)
private val Panel = Color(0xFF131A23)
private val Orange = Color(0xFFFF8A24)
private val Mint = Color(0xFF20D69A)
private val Muted = Color(0xFF91A0B2)

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  enableEdgeToEdge()
  WindowCompat.setDecorFitsSystemWindows(window, false)
  WindowInsetsControllerCompat(window, window.decorView).apply {
   hide(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
   systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
  }
  setContent { MechanixApp() }
 }
}

data class Vehicle(val name:String,val maker:String,val group:String,val spec:String)
data class Part(val name:String,val symptoms:String,val causes:String,val check:String,val fix:String)

private val vehicles = listOf(
 Vehicle("پژو ۲۰۶","ایران‌خودرو","سواری","تیپ ۲ و ۵"),
 Vehicle("پژو ۲۰۷","ایران‌خودرو","سواری","دنده‌ای و اتومات"),
 Vehicle("پژو پارس","ایران‌خودرو","سواری","TU5 و XU7"),
 Vehicle("دنا پلاس","ایران‌خودرو","سواری","EF7"),
 Vehicle("تارا","ایران‌خودرو","سواری","دنده‌ای و اتومات"),
 Vehicle("سورن پلاس","ایران‌خودرو","سواری","EF7"),
 Vehicle("رانا پلاس","ایران‌خودرو","سواری","TU5"),
 Vehicle("پراید ۱۳۱","سایپا","سواری","M13"),
 Vehicle("تیبا","سایپا","سواری","M15"),
 Vehicle("ساینا","سایپا","سواری","M15"),
 Vehicle("کوییک","سایپا","سواری","M15"),
 Vehicle("شاهین","سایپا","سواری","توربو"),
 Vehicle("نیسان زامیاد","زامیاد","وانت","Z24"),
 Vehicle("پادرا پلاس","زامیاد","وانت","بنزینی"),
 Vehicle("وانت آریسان ۲","ایران‌خودرو","وانت","دوگانه‌سوز"),
 Vehicle("Volvo FH","Volvo","کامیون","سری FH"),
 Vehicle("Mercedes Actros","Mercedes-Benz","کامیون","Actros"),
 Vehicle("Scania R","Scania","کامیون","سری R"),
 Vehicle("موتورسیکلت CG 125","متفرقه","موتورسیکلت","۱۲۵ سی‌سی")
)
private val parts = listOf(
 Part("سیستم خنک‌کاری","بالا رفتن آمپر، کم شدن آب یا نشتی","نشتی شیلنگ و رادیاتور، خرابی ترموستات یا فن از علت‌های محتمل‌اند.","سطح مایع را فقط در حالت سرد بررسی کن؛ نشتی، عملکرد فن و ترموستات را طبق دستورالعمل همان خودرو بررسی کن.","قطعه معیوب را با نمونه استاندارد تعویض و مدار را اصولی هواگیری کن. در داغی شدید رانندگی را متوقف کن."),
 Part("سیستم ترمز","صدای غیرعادی، لرزش یا کاهش قدرت ترمز","لنت فرسوده، دیسک تاب‌دار، نشتی یا وجود هوا در مدار ممکن است عامل باشد.","سطح روغن و نشتی را بررسی کن؛ ضخامت لنت و وضعیت دیسک باید اندازه‌گیری شود.","در صورت نشتی یا افت ترمز خودرو را حرکت نده؛ تعمیر و هواگیری باید توسط فرد ماهر انجام شود."),
 Part("باتری و شارژ","استارت ضعیف یا روشن شدن چراغ باتری","اتصال بدنه ضعیف، باتری فرسوده یا ایراد دینام و تسمه ممکن است عامل باشد.","اتصالات را از نظر سولفاته و شل بودن بررسی کن؛ ولتاژ باتری و شارژ با مولتی‌متر اندازه‌گیری شود.","اتصالات را ایمن تمیز و محکم کن؛ باتری و دینام را بر اساس نتیجه تست بررسی کن."),
 Part("سیستم سوخت‌رسانی","ریپ زدن، بد روشن شدن یا افت شتاب","فیلتر گرفته، فشار سوخت نامناسب یا ایراد انژکتور و سنسورها ممکن است مطرح باشد.","کد خطا و فشار سوخت را با ابزار مناسب بررسی کن؛ قطعه را بدون تست تعویض نکن.","قطعه معیوب را مطابق مشخصات سازنده سرویس کن؛ از شعله و جرقه دوری کن."),
 Part("جلوبندی و فرمان","صدای تق‌تق، کشیدن خودرو یا لرزش فرمان","بوش، سیبک، میل موج‌گیر، لاستیک یا تنظیم زوایا ممکن است ایراد داشته باشد.","بازدید لقی قطعات و بررسی لاستیک‌ها؛ میزان فرمان با دستگاه انجام شود.","قطعه دارای لقی خطرناک را تعویض کن و پس از تعمیر، زوایای چرخ را تنظیم کن."),
 Part("روغن‌کاری موتور","صدای موتور یا روشن شدن چراغ فشار روغن","کمبود روغن، روغن نامناسب یا افت فشار واقعی روغن از احتمال‌هاست.","سطح روغن را طبق دفترچه و روی سطح صاف بررسی کن؛ چراغ فشار روغن را جدی بگیر.","اگر چراغ فشار روغن روشن است موتور را خاموش کن و علت را پیش از روشن‌کردن مجدد پیدا کن.")
)

@Composable fun MechanixApp() {
 var tab by remember { mutableStateOf("خانه") }
 var query by remember { mutableStateOf("") }
 var vehicle by remember { mutableStateOf<Vehicle?>(null) }
 var part by remember { mutableStateOf<Part?>(null) }
 var about by remember { mutableStateOf(false) }
 val filtered = vehicles.filter { it.name.contains(query,true) || it.maker.contains(query,true) || it.group.contains(query,true) }
 MaterialTheme(colorScheme=darkColorScheme(primary=Orange,secondary=Mint,background=Ink,surface=Panel,onPrimary=Ink,onBackground=Color.White,onSurface=Color.White)) {
  Box(Modifier.fillMaxSize().background(Ink)) {
   Column(Modifier.fillMaxSize().padding(horizontal=18.dp)) {
    Spacer(Modifier.height(34.dp))
    Row(verticalAlignment=Alignment.CenterVertically) {
     Column(Modifier.weight(1f)) {
      Text("MECHANIX",color=Orange,fontSize=25.sp,fontWeight=FontWeight.Black,letterSpacing=2.sp)
      Text("دانشنامه هوشمند تعمیر و عیب‌یابی خودرو",color=Muted,fontSize=11.sp)
     }
     IconButton(onClick={about=true}) { Icon(Icons.Default.Info,"درباره",tint=Orange) }
    }
    Spacer(Modifier.height(16.dp))
    when {
     part!=null -> PartDetail(part!!) { part=null }
     vehicle!=null -> VehicleDetail(vehicle!!) { vehicle=null }
     tab=="خودروها" -> VehicleList(query,{query=it},filtered) { vehicle=it }
     tab=="قطعات" -> PartsList { part=it }
     tab=="عیب‌یابی" -> Diagnosis { part=it }
     else -> Home({tab="خودروها"},{tab="قطعات"},{tab="عیب‌یابی"}) { part=it }
    }
    Spacer(Modifier.weight(1f))
    NavigationBar(containerColor=Panel,modifier=Modifier.padding(bottom=12.dp),windowInsets=WindowInsets(0)) {
     listOf("خانه","خودروها","قطعات","عیب‌یابی").forEach { t ->
      NavigationBarItem(selected=tab==t,onClick={tab=t;vehicle=null;part=null},
       icon={Icon(when(t){"خانه"->Icons.Default.Home;"خودروها"->Icons.Default.DirectionsCar;"قطعات"->Icons.Default.Settings;else->Icons.Default.Build},null)},
       label={Text(t,fontSize=10.sp)},
       colors=NavigationBarItemDefaults.colors(selectedIconColor=Orange,selectedTextColor=Orange,indicatorColor=Orange.copy(alpha=.14f),unselectedIconColor=Muted,unselectedTextColor=Muted))
     }
    }
   }
   if(about) AlertDialog(onDismissRequest={about=false},confirmButton={TextButton(onClick={about=false}){Text("متوجه شدم")}},
    title={Text("درباره MECHANIX",color=Orange)},
    text={Text("نسخه اولیه دانشنامه مکانیکز. اطلاعات این نسخه آموزشی و عمومی است؛ مشخصات دقیق باید با دفترچه تعمیراتی همان مدل و سال تطبیق داده شود. تصاویر واقعی قطعات و اتصال OBD2 در نسخه‌های بعدی افزوده می‌شوند.")},
    containerColor=Panel,titleContentColor=Color.White,textContentColor=Muted)
  }
 }
}

@Composable private fun Home(onVehicles:()->Unit,onParts:()->Unit,onDiagnosis:()->Unit,onPart:(Part)->Unit) {
 LazyColumn(verticalArrangement=Arrangement.spacedBy(13.dp),contentPadding=PaddingValues(bottom=8.dp)) {
  item {
   Box(Modifier.fillMaxWidth().height(175.dp).background(Brush.linearGradient(listOf(Color(0xFF25202A),Color(0xFF101923),Color(0xFF44240F))),RoundedCornerShape(24.dp)).padding(18.dp)) {
    Column(Modifier.align(Alignment.CenterStart)) {
     Text("از نشانه تا راه‌حل",color=Color.White,fontSize=23.sp,fontWeight=FontWeight.Bold)
     Text("راهنمای عیب‌یابی، سرویس و شناخت قطعات",color=Muted,fontSize=11.sp)
     Spacer(Modifier.height(13.dp))
     Button(onClick=onDiagnosis,colors=ButtonDefaults.buttonColors(containerColor=Orange),shape=RoundedCornerShape(12.dp)){Text("شروع عیب‌یابی",fontWeight=FontWeight.Bold)}
    }
    Icon(Icons.Default.Build,null,tint=Orange.copy(alpha=.28f),modifier=Modifier.align(Alignment.CenterEnd).size(82.dp))
   }
  }
  item { Text("دسترسی سریع",color=Color.White,fontSize=17.sp,fontWeight=FontWeight.Bold) }
  item { Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
   QuickCard("خودروها","مدل‌ها و مشخصات",Icons.Default.DirectionsCar,Modifier.weight(1f),onVehicles)
   QuickCard("قطعات","شناخت سیستم‌ها",Icons.Default.Settings,Modifier.weight(1f),onParts)
  } }
  item { Text("راهنمای پرکاربرد",color=Color.White,fontSize=17.sp,fontWeight=FontWeight.Bold) }
  items(parts.take(4)){p->PartRow(p){onPart(p)}}
  item { Text("نسخه ۱.۰ • محتوای آموزشی عمومی",color=Muted,fontSize=10.sp,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth().padding(10.dp)) }
 }
}

@Composable private fun QuickCard(title:String,sub:String,icon:ImageVector,modifier:Modifier,onClick:()->Unit) {
 Surface(modifier.clickable(onClick=onClick),color=Panel,shape=RoundedCornerShape(18.dp)) {
  Column(Modifier.padding(15.dp)){Icon(icon,null,tint=Orange,modifier=Modifier.size(28.dp));Spacer(Modifier.height(9.dp));Text(title,color=Color.White,fontWeight=FontWeight.Bold);Text(sub,color=Muted,fontSize=10.sp)}
 }
}
@Composable private fun VehicleList(query:String,onQuery:(String)->Unit,list:List<Vehicle>,onSelect:(Vehicle)->Unit) {
 Column {
  Text("بانک خودروها",color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Bold)
  Spacer(Modifier.height(10.dp))
  OutlinedTextField(value=query,onValueChange=onQuery,modifier=Modifier.fillMaxWidth(),placeholder={Text("جستجوی نام خودرو یا سازنده…")},leadingIcon={Icon(Icons.Default.Search,null,tint=Orange)},singleLine=true,shape=RoundedCornerShape(15.dp),colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Orange,unfocusedBorderColor=Panel,focusedTextColor=Color.White,unfocusedTextColor=Color.White))
  Spacer(Modifier.height(8.dp))
  LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)){items(list){v->
   Surface(Modifier.fillMaxWidth().clickable{onSelect(v)},color=Panel,shape=RoundedCornerShape(15.dp)){
    Row(Modifier.padding(13.dp),verticalAlignment=Alignment.CenterVertically){
     Icon(Icons.Default.DirectionsCar,null,tint=Orange,modifier=Modifier.size(28.dp));Spacer(Modifier.width(11.dp))
     Column(Modifier.weight(1f)){Text(v.name,color=Color.White,fontWeight=FontWeight.Bold);Text("${v.maker} • ${v.group} • ${v.spec}",color=Muted,fontSize=10.sp)}
     Icon(Icons.Default.ChevronLeft,null,tint=Muted)
    }
   }
  }}
 }
}
@Composable private fun VehicleDetail(v:Vehicle,back:()->Unit) {
 Column(verticalArrangement=Arrangement.spacedBy(11.dp)){
  Text("‹ بازگشت",color=Orange,modifier=Modifier.clickable{back()})
  Text(v.name,color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Bold)
  InfoCard("سازنده",v.maker);InfoCard("دسته",v.group);InfoCard("تیپ / خانواده موتور",v.spec)
  InfoCard("راهنمای تعمیر","برای اطلاعات دقیق سیم‌کشی، روغن، گشتاور پیچ‌ها و ترتیب باز و بست، دفترچه تعمیراتی همان تیپ و سال ساخت ملاک است.")
  Text("اطلاعات پایه این مدل ثبت شده است. راهنماهای اختصاصی و تصاویر قطعات در به‌روزرسانی‌های بعدی تکمیل می‌شوند.",color=Muted,fontSize=12.sp)
 }
}
@Composable private fun PartsList(onSelect:(Part)->Unit) {
 Column {Text("سیستم‌ها و قطعات",color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.height(10.dp));LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)){items(parts){PartRow(it){onSelect(it)}}}}
}
@Composable private fun PartRow(p:Part,onClick:()->Unit) {
 Surface(Modifier.fillMaxWidth().clickable(onClick=onClick),color=Panel,shape=RoundedCornerShape(15.dp)){
  Row(Modifier.padding(13.dp),verticalAlignment=Alignment.CenterVertically){
   Surface(color=Orange.copy(alpha=.13f),shape=RoundedCornerShape(12.dp)){Icon(Icons.Default.Build,null,tint=Orange,modifier=Modifier.padding(10.dp))}
   Spacer(Modifier.width(11.dp));Column(Modifier.weight(1f)){Text(p.name,color=Color.White,fontWeight=FontWeight.Bold);Text(p.symptoms,color=Muted,fontSize=10.sp,maxLines=2)}
   Icon(Icons.Default.ChevronLeft,null,tint=Muted)
  }
 }
}
@Composable private fun PartDetail(p:Part,back:()->Unit) {
 LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp),contentPadding=PaddingValues(bottom=8.dp)){
  item{Text("‹ بازگشت به فهرست",color=Orange,modifier=Modifier.clickable{back()})}
  item{Text(p.name,color=Color.White,fontSize=23.sp,fontWeight=FontWeight.Bold)}
  item{InfoCard("علائم احتمالی",p.symptoms)}
  item{InfoCard("علت‌های محتمل",p.causes)}
  item{InfoCard("روش بررسی",p.check)}
  item{InfoCard("اقدام پیشنهادی",p.fix)}
  item{InfoCard("نکته ایمنی","این راهنما جایگزین دفترچه تعمیراتی و تشخیص متخصص نیست. در ترمز، فرمان، سوخت و برق فشارقوی، بدون ابزار و مهارت کافی تعمیر نکن.")}
 }
}
@Composable private fun Diagnosis(onPart:(Part)->Unit) {
 Column {Text("عیب‌یابی بر اساس نشانه",color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Bold);Text("نشانه را انتخاب کن تا راهنمای بررسی مرتبط نمایش داده شود.",color=Muted,fontSize=11.sp);Spacer(Modifier.height(12.dp))
  LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)){items(parts){p->Surface(Modifier.fillMaxWidth().clickable{onPart(p)},color=Panel,shape=RoundedCornerShape(15.dp)){Column(Modifier.padding(14.dp)){Text(p.symptoms,color=Color.White,fontWeight=FontWeight.SemiBold);Text("سیستم: ${p.name}  ←",color=Orange,fontSize=11.sp)}}}}
 }
}
@Composable private fun InfoCard(title:String,body:String) {
 Surface(color=Panel,shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth()){
  Column(Modifier.padding(14.dp)){Text(title,color=Orange,fontWeight=FontWeight.Bold,fontSize=13.sp);Spacer(Modifier.height(6.dp));Text(body,color=Color(0xFFD5DCE5),fontSize=12.sp,lineHeight=19.sp)}
 }
}
