package com.kmh.formatconvertor.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Transform
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.kmh.formatconvertor.convert.ConversionOutput
import com.kmh.formatconvertor.convert.ConverterRegistry
import com.kmh.formatconvertor.data.queryDisplayName
import com.kmh.formatconvertor.model.FormatCategory
import com.kmh.formatconvertor.model.FormatRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class FormatPickerTarget { SOURCE, TARGET }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormatConvertorApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    var category by remember { mutableStateOf(FormatRepository.categories.first()) }
    var sourceFormat by remember(category) { mutableStateOf(category.formats.first()) }
    var targetFormat by remember(category) {
        mutableStateOf(category.formats.getOrElse(1) { category.formats.first() })
    }

    var pickerTarget by remember { mutableStateOf<FormatPickerTarget?>(null) }
    var inputUri by remember { mutableStateOf<Uri?>(null) }
    var inputName by remember { mutableStateOf("尚未导入文件") }
    var output by remember { mutableStateOf<ConversionOutput?>(null) }
    var status by remember { mutableStateOf("导入文件后选择目标格式，即可开始转换。") }
    var busy by remember { mutableStateOf(false) }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            inputUri = uri
            output = null
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            inputName = queryDisplayName(context, uri)
            status = "已导入：$inputName"
        }
    }

    val exportMimeType = output?.mimeType ?: "application/octet-stream"
    val exportDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(exportMimeType)
    ) { uri ->
        val currentOutput = output
        if (uri != null && currentOutput != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { target ->
                    currentOutput.file.inputStream().use { source -> source.copyTo(target) }
                } ?: error("无法创建导出文件")
            }.onSuccess {
                status = "已导出到所选位置。"
                Toast.makeText(context, "导出完成", Toast.LENGTH_SHORT).show()
            }.onFailure {
                status = "导出失败：${it.message}"
            }
        }
    }

    fun swapFormats() {
        val oldSource = sourceFormat
        sourceFormat = targetFormat
        targetFormat = oldSource
    }

    fun convert() {
        val uri = inputUri
        if (uri == null) {
            status = "请先点击“导入”选择文件。"
            return
        }
        if (sourceFormat.equals(targetFormat, ignoreCase = true)) {
            status = "源格式和目标格式不能相同。"
            return
        }

        scope.launch {
            busy = true
            output = null
            status = "正在转换，请稍候…"
            try {
                val result = withContext(Dispatchers.IO) {
                    ConverterRegistry.convert(
                        context = context,
                        categoryId = category.id,
                        source = sourceFormat,
                        target = targetFormat,
                        input = uri
                    )
                }
                output = result
                status = "转换完成：${result.file.name}"
            } catch (error: Exception) {
                status = "转换失败：${error.message ?: "未知错误"}"
            } finally {
                busy = false
            }
        }
    }

    fun shareOutput() {
        val file = output?.file ?: return
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = output?.mimeType ?: "*/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "分享转换后的文件"))
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "格式转换",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)
                )
                FormatRepository.categories.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(item.title) },
                        selected = item.id == category.id,
                        onClick = {
                            category = item
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(item.icon, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(category.title) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Rounded.Menu, contentDescription = "展开分类边栏")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FormatSelectionCard(
                    sourceFormat = sourceFormat,
                    targetFormat = targetFormat,
                    onPickSource = { pickerTarget = FormatPickerTarget.SOURCE },
                    onPickTarget = { pickerTarget = FormatPickerTarget.TARGET },
                    onSwap = ::swapFormats
                )

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("当前文件", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = inputName,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = status,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ActionButton(
                        icon = Icons.Rounded.FileOpen,
                        label = "导入",
                        enabled = !busy,
                        modifier = Modifier.weight(1f),
                        onClick = { openDocumentLauncher.launch(category.mimeTypes) }
                    )
                    ActionButton(
                        icon = Icons.Rounded.Transform,
                        label = if (busy) "转换中" else "转换",
                        enabled = inputUri != null && !busy,
                        modifier = Modifier.weight(1f),
                        onClick = ::convert
                    )
                    ActionButton(
                        icon = Icons.Rounded.Download,
                        label = "导出",
                        enabled = output != null && !busy,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            output?.let { exportDocumentLauncher.launch(it.file.name) }
                        }
                    )
                    ActionButton(
                        icon = Icons.Rounded.Share,
                        label = "分享",
                        enabled = output != null && !busy,
                        modifier = Modifier.weight(1f),
                        onClick = ::shareOutput
                    )
                }

                Text(
                    text = "提示：图片模块已支持 JPG、PNG、WEBP、BMP 本地编码；视频、音频、文档等格式可在 ConverterRegistry 中接入对应引擎。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                    textAlign = TextAlign.Start
                )
            }
        }
    }

    val activePicker = pickerTarget
    if (activePicker != null) {
        FormatPickerSheet(
            category = category,
            selectedFormat = when (activePicker) {
                FormatPickerTarget.SOURCE -> sourceFormat
                FormatPickerTarget.TARGET -> targetFormat
            },
            onDismiss = { pickerTarget = null },
            onFormatSelected = { format ->
                when (activePicker) {
                    FormatPickerTarget.SOURCE -> {
                        if (format == targetFormat) targetFormat = sourceFormat
                        sourceFormat = format
                    }
                    FormatPickerTarget.TARGET -> {
                        if (format == sourceFormat) sourceFormat = targetFormat
                        targetFormat = format
                    }
                }
                pickerTarget = null
            }
        )
    }
}

@Composable
private fun FormatSelectionCard(
    sourceFormat: String,
    targetFormat: String,
    onPickSource: () -> Unit,
    onPickTarget: () -> Unit,
    onSwap: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FormatButton(
                label = "源格式",
                value = sourceFormat,
                modifier = Modifier.weight(1f),
                onClick = onPickSource
            )
            IconButton(onClick = onSwap) {
                Icon(
                    Icons.Rounded.SwapHoriz,
                    contentDescription = "交换源格式和目标格式",
                    modifier = Modifier.size(28.dp)
                )
            }
            FormatButton(
                label = "目标格式",
                value = targetFormat,
                modifier = Modifier.weight(1f),
                onClick = onPickTarget
            )
        }
    }
}

@Composable
private fun FormatButton(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(76.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ActionButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(68.dp),
        contentPadding = PaddingValues(6.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(21.dp))
            Spacer(Modifier.height(5.dp))
            Text(label, fontSize = 12.sp, maxLines = 1)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormatPickerSheet(
    category: FormatCategory,
    selectedFormat: String,
    onDismiss: () -> Unit,
    onFormatSelected: (String) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "选择格式",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 92.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(category.formats) { format ->
                    FilterChip(
                        selected = format == selectedFormat,
                        onClick = { onFormatSelected(format) },
                        label = {
                            Text(
                                format,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        },
                        leadingIcon = if (format == selectedFormat) {
                            {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else {
                            null
                        }
                    )
                }
            }
        }
    }
}
