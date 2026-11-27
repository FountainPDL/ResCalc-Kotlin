package com.fountainpdl.rescalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

data class Resolution(val width: Int, val height: Int, val label: String)
private val presets = listOf(
    Resolution(256,144,"144p"), Resolution(640,360,"360p"), Resolution(1280,720,"720p HD"),
    Resolution(1920,1080,"1080p FHD"), Resolution(2560,1440,"2K QHD"),
    Resolution(3840,2160,"4K UHD"), Resolution(7680,4320,"8K"),
    Resolution(1080,2340,"Galaxy S24"), Resolution(1080,2400,"Pixel 8"),
    Resolution(1080,2412,"OnePlus 12"), Resolution(1440,3088,"Galaxy S24 Ultra"),
    Resolution(2560,1600,"Galaxy Tab S9"), Resolution(3440,1440,"Ultrawide 21:9"),
    Resolution(5120,1440,"Super Ultrawide 32:9")
)
fun ratio(w:Int,h:Int):String {
    if(w<=0 || h<=0) return "—"
    fun gcd(a:Int,b:Int):Int=if(b==0)a else gcd(b,a%b)
    val d=gcd(w,h)
    val r=maxOf(w,h).toDouble()/minOf(w,h)
    val known=listOf(4.0/3 to "4:3",16.0/10 to "16:10",16.0/9 to "16:9",18.0/9 to "18:9",19.5/9 to "19.5:9",20.0/9 to "20:9",21.0/9 to "21:9")
    known.firstOrNull { kotlin.math.abs(r-it.first)<0.02 }?.second ?: "${w/d}:${h/d}"
}
@OptIn(ExperimentalMaterial3Api::class)
class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent { ResCalcApp() }}
}
@Composable fun ResCalcApp(){
 var width by remember { mutableStateOf("1920") }; var height by remember { mutableStateOf("1080") }
 var diagonal by remember { mutableStateOf("") }; var customPercent by remember { mutableStateOf("30") }
 var preset by remember { mutableStateOf("") }; var results by remember { mutableStateOf<List<Resolution>>(emptyList()) }
 var history by remember { mutableStateOf<List<Resolution>>(emptyList()) }; var tab by remember { mutableStateOf(0) }
 var reverseW by remember { mutableStateOf("") }; var reverseH by remember { mutableStateOf("") }; var reverseText by remember { mutableStateOf("") }
 val w=width.toIntOrNull()?:0; val h=height.toIntOrNull()?:0
 val density=if(diagonal.toDoubleOrNull()?.let{it>0}==true && w>0&&h>0) "${(kotlin.math.sqrt(w.toDouble()*w+h.toDouble()*h)/diagonal.toDouble()).roundToInt()} PPI" else "—"
 MaterialTheme(colorScheme=darkColorScheme(primary=androidx.compose.ui.graphics.Color(0xFF9F7AEA),background=androidx.compose.ui.graphics.Color(0xFF09090D),surface=androidx.compose.ui.graphics.Color(0xFF191922))){
  Scaffold(topBar={ TopAppBar(title={Text("ResCalc")}, colors=TopAppBarDefaults.topAppBarColors(containerColor=MaterialTheme.colorScheme.surface)) }) { padding ->
   Column(Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
    TabRow(selectedTabIndex=tab){Tab(tab==0,{tab=0},text={Text("Calculator")});Tab(tab==1,{tab=1},text={Text("History (${history.size})")})}
    if(tab==1){ LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.padding(top=12.dp)){items(history){item->Card(Modifier.fillMaxWidth()){Column(Modifier.padding(12.dp)){Text("${item.width} × ${item.height}",style=MaterialTheme.typography.titleMedium);Text("${ratio(item.width,item.height)} • ${(item.width.toDouble()*item.height/1_000_000).let{"%.2f".format(it)} } MP");Button(onClick={width=item.width.toString();height=item.height.toString();tab=0}){Text("Use")}}}}}; if(history.isNotEmpty()) Button(onClick={history=emptyList()}){Text("Clear history")} }
    else LazyColumn(verticalArrangement=Arrangement.spacedBy(12.dp)) {
     item { Card { Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text("Resolution input",style=MaterialTheme.typography.titleLarge)
      Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedTextField(width,{width=it},label={Text("Width")},modifier=Modifier.weight(1f));OutlinedTextField(height,{height=it},label={Text("Height")},modifier=Modifier.weight(1f))}
      Text("Aspect ratio: ${ratio(w,h)}",style=MaterialTheme.typography.titleMedium)
      OutlinedTextField(diagonal,{diagonal=it},label={Text("Screen diagonal (inches, optional)")})
      Text("Pixel density: $density")
      var expanded by remember { mutableStateOf(false) }
      ExposedDropdownMenuBox(expanded=expanded,onExpandedChange={expanded=it}){OutlinedTextField(preset,{preset=it},readOnly=true,label={Text("Preset resolutions")},trailingIcon={ExposedDropdownMenuDefaults.TrailingIcon(expanded)},modifier=Modifier.menuAnchor().fillMaxWidth());ExposedDropdownMenu(expanded,onDismissRequest={expanded=false}){presets.forEach{p->DropdownMenuItem(text={Text("${p.label} • ${p.width}×${p.height}")},onClick={width=p.width.toString();height=p.height.toString();preset=p.label;expanded=false})}}}
      Button(onClick={if(w>0&&h>0){history=listOf(Resolution(w,h,"Current"))+history.take(49);results=listOf(-75,-50,-25,0,25,50,100,200).map{pct->val nw=(w*(1+pct/100.0)).roundToInt();Resolution(nw,(nw.toDouble()*h/w).roundToInt(),if(pct==0)"Original" else "$pct%")}} ,modifier=Modifier.fillMaxWidth()){Text("Calculate scale variations")}
     }}}
     item {Card{Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text("Percentage tool",style=MaterialTheme.typography.titleMedium);OutlinedTextField(customPercent,{customPercent=it},label={Text("Percent")});Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Button(onClick={val p=customPercent.toDoubleOrNull();if(p!=null&&w>0&&h>0)results=listOf(Resolution((w*(1+p/100)).roundToInt(),(h*(1+p/100)).roundToInt(),"Increase"))},modifier=Modifier.weight(1f)){Text("Increase")};Button(onClick={val p=customPercent.toDoubleOrNull();if(p!=null&&w>0&&h>0)results=listOf(Resolution((w*(1-p/100)).roundToInt(),(h*(1-p/100)).roundToInt(),"Decrease"))},modifier=Modifier.weight(1f)){Text("Decrease")}}}}}
     item {Card{Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text("Compare against another resolution",style=MaterialTheme.typography.titleMedium);OutlinedTextField(reverseW,{reverseW=it},label={Text("New width")});OutlinedTextField(reverseH,{reverseH=it},label={Text("New height")});Button(onClick={val nw=reverseW.toDoubleOrNull();val nh=reverseH.toDoubleOrNull();if(nw!=null&&nh!=null&&w>0&&h>0)reverseText="Width: %.2f%% • Height: %.2f%%".format((nw-w)/w*100,(nh-h)/h*100)},modifier=Modifier.fillMaxWidth()){Text("Compare change")};Text(reverseText)}}}
     items(results){r->Card{Column(Modifier.padding(16.dp)){Text(r.label,style=MaterialTheme.typography.titleMedium);Text("${r.width} × ${r.height}",style=MaterialTheme.typography.headlineSmall);Text("${ratio(r.width,r.height)} • %.2f MP".format(r.width.toDouble()*r.height/1_000_000));Button(onClick={width=r.width.toString();height=r.height.toString()}){Text("Use resolution")}}}}
    }
   }
  }
 }
}
