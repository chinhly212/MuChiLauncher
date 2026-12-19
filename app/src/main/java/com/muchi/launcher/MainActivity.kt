package com.muchi.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { MuChiHome() } }
    }
}
private data class LaunchApp(val name: String, val packageName: String, val icon: Drawable)

@Composable private fun MuChiHome() {
    val context = LocalContext.current
    var drawer by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val apps = remember {
        val pm = context.packageManager
        pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), PackageManager.MATCH_ALL)
            .map { LaunchApp(it.loadLabel(pm).toString(), it.activityInfo.packageName, it.loadIcon(pm)) }
            .distinctBy { it.packageName }.sortedBy { it.name.lowercase() }
    }
    val shown = apps.filter { it.name.contains(query, true) }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF66718F),Color(0xFFB88C91),Color(0xFFFFB66E),Color(0xFF493B42))))) {
        Box(Modifier.offset((-55).dp,250.dp).size(220.dp).background(Color(0x55FFD4B1),CircleShape).blur(55.dp))
        Box(Modifier.align(Alignment.CenterEnd).offset(x=70.dp).size(230.dp).background(Color(0x5578D8E4),CircleShape).blur(65.dp))
        if (!drawer) {
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(20.dp)) {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                    WidgetTile("Thời tiết",Icons.Default.Cloud)
                    WidgetTile("Đồng hồ",Icons.Default.AccessTime)
                }
                Spacer(Modifier.height(28.dp))
                GlassRow(Modifier.align(Alignment.CenterHorizontally)) {
                    GlassGlyph(Icons.Default.Photo,"Ảnh"); GlassGlyph(Icons.Default.Settings,"Cài đặt"); GlassGlyph(Icons.Default.Collections,"Bộ sưu tập")
                }
                Spacer(Modifier.weight(1f))
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly) {
                    apps.take(4).forEach { AppBadge(it,Modifier.size(66.dp)){ openApp(context,it.packageName) } }
                }
                Spacer(Modifier.height(24.dp))
                GlassRow(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(13.dp),horizontalArrangement=Arrangement.SpaceEvenly) {
                        listOf(Icons.Default.Folder,Icons.Default.CameraAlt,Icons.Default.Cloud,Icons.Default.Settings).forEachIndexed { i,ic -> GlassGlyph(ic,listOf("Tệp","Camera","Thời tiết","Cài đặt")[i]) }
                    }
                }
                Spacer(Modifier.height(18.dp))
                GlassRow(Modifier.fillMaxWidth().clickable { drawer=true }) {
                    Row(Modifier.fillMaxWidth().padding(13.dp),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically) {
                        Icon(Icons.Default.Search,null,tint=Color.White); Spacer(Modifier.width(8.dp)); Text("Tìm kiếm ứng dụng",color=Color.White)
                    }
                }
                Spacer(Modifier.height(14.dp))
                GlassRow(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(12.dp),horizontalArrangement=Arrangement.SpaceEvenly) {
                        apps.takeLast(4).forEach { AppBadge(it,Modifier.size(58.dp)){ openApp(context,it.packageName) } }
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxSize().statusBarsPadding().padding(18.dp)) {
                Text("Ứng dụng",fontSize=27.sp,fontWeight=FontWeight.SemiBold,color=Color.White)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),placeholder={Text("Tìm ứng dụng")},singleLine=true,leadingIcon={Icon(Icons.Default.Search,null)})
                Spacer(Modifier.height(12.dp))
                LazyVerticalGrid(columns=GridCells.Fixed(4),verticalArrangement=Arrangement.spacedBy(16.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    items(shown,key={it.packageName}) { app -> Column(horizontalAlignment=Alignment.CenterHorizontally,modifier=Modifier.clickable { openApp(context,app.packageName) }) {
                        AppBadge(app,Modifier.size(58.dp)){openApp(context,app.packageName)}
                        Text(app.name,color=Color.White,fontSize=11.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                    } }
                }
            }
        }
    }
}
private fun openApp(context:Context,pkg:String) { runCatching { context.packageManager.getLaunchIntentForPackage(pkg)?.let(context::startActivity) } }

@Composable private fun GlassRow(modifier:Modifier=Modifier,content:@Composable RowScope.()->Unit) {
    Row(modifier.background(Brush.linearGradient(listOf(Color.White.copy(.24f),Color.White.copy(.08f),Color(0x22FFB6A0))),RoundedCornerShape(27.dp))
        .border(1.dp,Color.White.copy(.30f),RoundedCornerShape(27.dp)),content=content)
}
@Composable private fun WidgetTile(label:String,icon:ImageVector) {
    Column(horizontalAlignment=Alignment.CenterHorizontally) {
        GlassRow(Modifier.size(92.dp)) { Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Icon(icon,null,tint=Color.White,modifier=Modifier.size(36.dp))} }
        Spacer(Modifier.height(6.dp)); Text(label,color=Color.White,fontSize=13.sp)
    }
}
@Composable private fun GlassGlyph(icon:ImageVector,label:String) {
    Column(horizontalAlignment=Alignment.CenterHorizontally) {
        Box(Modifier.size(43.dp).background(Color.White.copy(.13f),RoundedCornerShape(15.dp)).border(1.dp,Color.White.copy(.24f),RoundedCornerShape(15.dp)),contentAlignment=Alignment.Center){Icon(icon,null,tint=Color.White)}
        Text(label,color=Color.White,fontSize=10.sp)
    }
}
/**
 * Every installed app passes through the same icon treatment. A future hand-drawn
 * icon override can replace the source bitmap by package name, while unknown apps
 * still receive the exact same glass frame, crop, highlight and shadow treatment.
 */
@Composable private fun AppBadge(app:LaunchApp,modifier:Modifier=Modifier,onClick:()->Unit) {
    val shape = RoundedCornerShape(19.dp)
    Box(
        modifier
            .background(
                Brush.linearGradient(listOf(Color.White.copy(.30f), Color.White.copy(.10f), Color(0x44F3B7A0))),
                shape
            )
            .border(1.dp, Color.White.copy(.42f), shape)
            .clickable(onClick=onClick),
        contentAlignment=Alignment.Center
    ) {
        // Normalize legacy square icons and adaptive icons to one consistent silhouette.
        Image(
            BitmapPainter(app.icon.toBitmap().asImageBitmap()),
            contentDescription=app.name,
            modifier=Modifier
                .padding(7.dp)
                .fillMaxSize()
                .clip(RoundedCornerShape(13.dp))
        )
        // Thin glass sheen is applied to every icon, not only a short whitelist.
        Box(
            Modifier
                .matchParentSize()
                .padding(1.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(.17f), Color.Transparent, Color.Black.copy(.035f))
                    ),
                    RoundedCornerShape(18.dp)
                )
        )
    }
}
private fun Drawable.toBitmap():Bitmap {
    val b=Bitmap.createBitmap(96,96,Bitmap.Config.ARGB_8888); val c=Canvas(b); setBounds(0,0,96,96); draw(c); return b
}