package com.twentyseven.shortclick

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import okhttp3.*
import org.json.*

data class AppShortcut(val id:String,val name:String,val path:String,val category:String)
class MainViewModel: ViewModel() {
    var ip by mutableStateOf(""); var connected by mutableStateOf(false); var shortcuts by mutableStateOf(listOf<AppShortcut>()); private var socket: WebSocket?=null
    fun connect() { socket?.cancel(); val url="ws://${ip.removePrefix("ws://").removeSuffix("/ws")}/ws"; socket=OkHttpClient().newWebSocket(Request.Builder().url(url).build(),object:WebSocketListener(){ override fun onOpen(w:WebSocket,r:Response){connected=true}; override fun onClosed(w:WebSocket,c:Int,r:String){connected=false}; override fun onFailure(w:WebSocket,t:Throwable,r:Response?){connected=false}; override fun onMessage(w:WebSocket,text:String){ try { val a=JSONObject(text).optJSONArray("data")?:return; shortcuts=(0 until a.length()).map{val x=a.getJSONObject(it);AppShortcut(x.getString("id"),x.getString("name"),x.getString("path"),x.getString("category"))} } catch(_:Exception){} }}) }
    fun open(s:AppShortcut){socket?.send(JSONObject(mapOf("action" to "open","path" to s.path)).toString())}
}
class MainActivity: ComponentActivity(){override fun onCreate(b:Bundle?){super.onCreate(b);setContent{App()}}}
@Composable fun App(vm:MainViewModel=viewModel()){ MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFF7C5CFC),background=Color(0xFF0A0A0B),surface=Color(0xFF1C1C1E))){var search by remember{mutableStateOf("")};Column(Modifier.fillMaxSize().background(Color(0xFF0A0A0B)).padding(18.dp)){Text("27ShortClick",style=MaterialTheme.typography.headlineMedium,color=Color.White);Spacer(Modifier.height(14.dp));OutlinedTextField(vm.ip,{vm.ip=it},label={Text("PC IP (example: 192.168.1.10:8765)")},modifier=Modifier.fillMaxWidth());Button({vm.connect()},Modifier.fillMaxWidth().padding(vertical=8.dp)){Text(if(vm.connected)"Connected" else "Connect")};OutlinedTextField(search,{search=it},label={Text("Search shortcuts")},modifier=Modifier.fillMaxWidth());Spacer(Modifier.height(14.dp));Text(if(vm.connected)"● Connected" else "● Not connected",color=if(vm.connected)Color.Green else Color.Red);LazyVerticalGrid(columns=GridCells.Fixed(3),contentPadding=PaddingValues(top=14.dp),horizontalArrangement=Arrangement.spacedBy(10.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){items(vm.shortcuts.filter{it.name.contains(search,true)}){s->Card({vm.open(s)},shape=RoundedCornerShape(16.dp),modifier=Modifier.height(105.dp)){Box(Modifier.fillMaxSize().padding(10.dp)){Text(s.name,color=Color.White)}}}}}}}}
