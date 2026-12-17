package com.example.myrpc

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { Screen() } }
    }
}

@Composable
fun Screen() {
    val ctx = LocalContext.current
    val store = remember { TemplateStore(ctx) }
    var list by remember { mutableStateOf(store.load().ifEmpty { defaultTemplates }) }
    var sel by remember { mutableStateOf(list.first()) }
    var details by remember { mutableStateOf(sel.details) }
    var state by remember { mutableStateOf(sel.state) }
    var running by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }

    val perm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) perm.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("القوالب", style = MaterialTheme.typography.headlineSmall)
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(list) { t ->
                Card(
                    Modifier.fillMaxWidth().clickable { sel = t; details = t.details; state = t.state },
                    colors = CardDefaults.cardColors(
                        containerColor = if (t == sel) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(t.name)
                        if (t == sel && list.size > 1) TextButton(onClick = {
                            list = list - t; store.save(list); sel = list.first()
                        }) { Text("حذف") }
                    }
                }
            }
        }
        OutlinedButton(onClick = { showAdd = true }, Modifier.fillMaxWidth()) { Text("+ إضافة قالب") }
        OutlinedTextField(details, { details = it }, label = { Text("Details") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state, { state = it }, label = { Text("State") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = {
                val i = Intent(ctx, RpcService::class.java)
                if (running) { ctx.stopService(i); running = false }
                else {
                    i.putExtra("name", sel.name).putExtra("appId", sel.appId)
                        .putExtra("large", sel.largeImage).putExtra("small", sel.smallImage)
                        .putExtra("details", details).putExtra("state", state)
                    ctx.startForegroundService(i); running = true
                }
            },
            Modifier.fillMaxWidth()
        ) { Text(if (running) "إيقاف" else "تشغيل ${sel.name}") }
    }

    if (showAdd) AddDialog(onDismiss = { showAdd = false }) { t ->
        list = list + t; store.save(list); sel = t; details = t.details; state = t.state; showAdd = false
    }
}

@Composable
fun AddDialog(onDismiss: () -> Unit, onAdd: (Template) -> Unit) {
    var name by remember { mutableStateOf("") }
    var appId by remember { mutableStateOf("") }
    var large by remember { mutableStateOf("") }
    var small by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("قالب جديد") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("اسم اللعبة") }, singleLine = true)
                OutlinedTextField(appId, { appId = it }, label = { Text("Application ID") }, singleLine = true)
                OutlinedTextField(large, { large = it }, label = { Text("مفتاح الصورة الكبيرة") }, singleLine = true)
                OutlinedTextField(small, { small = it }, label = { Text("مفتاح الصورة الصغيرة (اختياري)") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank() && appId.isNotBlank(),
                onClick = { onAdd(Template(name.trim(), appId.trim(), large.trim(), small.trim())) }) { Text("إضافة") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
