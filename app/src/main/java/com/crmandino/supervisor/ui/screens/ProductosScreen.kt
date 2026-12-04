package com.crmandino.supervisor.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.crmandino.supervisor.data.remote.dto.ProductoDto
import com.crmandino.supervisor.data.remote.dto.ProductoRequest
import com.crmandino.supervisor.ui.components.AccionIcono
import com.crmandino.supervisor.ui.components.BarraVidrio
import com.crmandino.supervisor.ui.components.BotonCapsula
import com.crmandino.supervisor.ui.components.BotonCapsulaSecundario
import com.crmandino.supervisor.ui.components.CampoVidrio
import com.crmandino.supervisor.ui.components.Capsula
import com.crmandino.supervisor.ui.components.ChipsVidrio
import com.crmandino.supervisor.ui.components.FondoAndino
import com.crmandino.supervisor.ui.components.MensajeVidrio
import com.crmandino.supervisor.ui.components.TarjetaVidrio
import com.crmandino.supervisor.ui.components.VacioVidrio
import com.crmandino.supervisor.ui.theme.AzulAndino
import com.crmandino.supervisor.ui.theme.DoradoInca
import com.crmandino.supervisor.ui.theme.GrisNeutro
import com.crmandino.supervisor.ui.theme.NieveAndina
import com.crmandino.supervisor.ui.theme.RojoError
import com.crmandino.supervisor.ui.theme.TextoSecundario
import com.crmandino.supervisor.ui.theme.TurquesaLago
import com.crmandino.supervisor.ui.theme.VerdeExito
import com.crmandino.supervisor.viewmodel.GestionViewModel
import java.io.ByteArrayOutputStream
import java.util.Locale

// Semana 16 · CRUD de productos con foto (rol administrador = supervisor).
// Lista → crear / editar (con foto de la cámara o la galería) → dar de baja o reactivar.
private val CATEGORIAS = linkedMapOf("LICENCIA" to "Licencia", "MODULO" to "Módulo", "SERVICIO" to "Servicio", "CAPACITACION" to "Capacitación")

@Composable
fun ProductosScreen(vm: GestionViewModel, onAtras: () -> Unit) {
    val productos by vm.productosAdmin.collectAsState()
    var editando by remember { mutableStateOf<ProductoDto?>(null) }
    var nuevo by rememberSaveable { mutableStateOf(false) }
    var porBorrar by remember { mutableStateOf<ProductoDto?>(null) }
    LaunchedEffect(Unit) { vm.refrescarProductosAdmin() }

    if (nuevo || editando != null) {
        FormularioProducto(vm, editando, onCerrar = { nuevo = false; editando = null })
        return
    }

    FondoAndino {
        Column(Modifier.fillMaxSize()) {
            BarraVidrio("Productos", "${productos.count { it.activo != false }} activos · catálogo que ven las 3 apps", onAtras = onAtras) {
                AccionIcono(Icons.Filled.Refresh, "Actualizar", { vm.refrescarProductosAdmin() })
            }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                vm.mensaje?.let { m -> item { MensajeVidrio(m, vm.mensajeEsError, vm::cerrarMensaje) } }
                item {
                    BotonCapsula("Nuevo producto", { nuevo = true }, Modifier.fillMaxWidth(), icono = Icons.Filled.Add, color = TurquesaLago)
                }
                if (productos.isEmpty()) item { VacioVidrio(Icons.Filled.Inventory2, "Cargando productos…", null) }
                items(productos, key = { it.id }) { p ->
                    TarjetaVidrio(onClick = { editando = p }, relleno = 12.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FotoProducto(vm, p, 64)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(p.nombre ?: "", style = MaterialTheme.typography.titleMedium)
                                Text("${p.codigo} · ${CATEGORIAS[p.categoria] ?: p.categoria}", style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Capsula(soles(p.precio), AzulAndino)
                                    if (p.activo == false) Capsula("De baja", GrisNeutro) else Capsula("Activo", VerdeExito)
                                }
                            }
                            if (p.activo == false) {
                                AccionIcono(Icons.Filled.Restore, "Reactivar", { vm.guardarProducto(p.id, p.aRequest(activo = true), null) {} }, TurquesaLago)
                            } else {
                                AccionIcono(Icons.Filled.Edit, "Editar", { editando = p })
                                AccionIcono(Icons.Filled.Delete, "Dar de baja", { porBorrar = p }, RojoError)
                            }
                        }
                    }
                }
                item {
                    Text("Dar de baja no borra la fila: el producto figura en cotizaciones antiguas. Solo deja de aparecer en el catálogo.",
                        style = MaterialTheme.typography.labelMedium, color = TextoSecundario)
                }
            }
        }
    }

    porBorrar?.let { p ->
        AlertDialog(
            onDismissRequest = { porBorrar = null },
            title = { Text("¿Dar de baja ${p.codigo}?") },
            text = { Text("\"${p.nombre}\" dejará de aparecer en el catálogo del Portal y del Vendedor. Puedes reactivarlo después.") },
            confirmButton = { TextButton(onClick = { vm.bajaProducto(p.id, p.codigo); porBorrar = null }) { Text("Dar de baja", color = RojoError) } },
            dismissButton = { TextButton(onClick = { porBorrar = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun FotoProducto(vm: GestionViewModel, p: ProductoDto, tamano: Int) {
    val imagen by produceState<ImageBitmap?>(initialValue = null, p.id, p.actualizadoEn, p.tieneFoto) {
        value = if (p.tieneFoto == true) vm.fotoProducto(p.id)?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() } else null
    }
    Box(Modifier.size(tamano.dp).clip(RoundedCornerShape(14.dp)).background(NieveAndina), contentAlignment = Alignment.Center) {
        val img = imagen
        if (img != null) Image(img, p.nombre, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else androidx.compose.material3.Icon(Icons.Filled.Inventory2, null, tint = DoradoInca)
    }
}

@Composable
private fun FormularioProducto(vm: GestionViewModel, p: ProductoDto?, onCerrar: () -> Unit) {
    val contexto = LocalContext.current
    var codigo by rememberSaveable { mutableStateOf(p?.codigo ?: "") }
    var nombre by rememberSaveable { mutableStateOf(p?.nombre ?: "") }
    var categoria by rememberSaveable { mutableStateOf(p?.categoria ?: "MODULO") }
    var precio by rememberSaveable { mutableStateOf(p?.precio?.let { String.format(Locale.US, "%.2f", it) } ?: "") }
    var margen by rememberSaveable { mutableStateOf(p?.margenPct?.let { String.format(Locale.US, "%.0f", it) } ?: "50") }
    var descripcion by rememberSaveable { mutableStateOf(p?.descripcion ?: "") }
    var fotoNueva by remember { mutableStateOf<Bitmap?>(null) }
    var errores by remember { mutableStateOf(mapOf<String, String>()) }

    // Sensor: cámara (miniatura directa, sin permisos extra) y galería
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp -> if (bmp != null) fotoNueva = bmp }
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { u -> contexto.contentResolver.openInputStream(u)?.use { BitmapFactory.decodeStream(it) } }?.let { fotoNueva = it }
    }

    val fotoActual by produceState<ImageBitmap?>(initialValue = null, p?.id) {
        value = if (p?.tieneFoto == true) vm.fotoProducto(p.id)?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() } else null
    }

    fun guardar() {
        val e = mutableMapOf<String, String>()
        val cod = codigo.trim().uppercase()
        val pre = precio.replace(',', '.').toDoubleOrNull()
        val mar = margen.replace(',', '.').toDoubleOrNull()
        if (!Regex("^[A-Z0-9-]{3,12}$").matches(cod)) e["codigo"] = "3 a 12 letras, números o guiones (ej. CHAT-01)"
        if (nombre.trim().length < 3) e["nombre"] = "Escribe el nombre (mínimo 3 letras)"
        if (pre == null || pre < 0) e["precio"] = "Precio no válido"
        if (mar == null || mar < 0 || mar > 100) e["margen"] = "Entre 0 y 100"
        errores = e
        if (e.isNotEmpty()) return
        val req = ProductoRequest(cod, nombre.trim(), categoria, pre!!, mar!!, descripcion.trim().ifBlank { null }, true)
        vm.guardarProducto(p?.id, req, fotoNueva?.let { comprimir(it) }, onCerrar)
    }

    FondoAndino {
        Column(Modifier.fillMaxSize()) {
            BarraVidrio(if (p == null) "Nuevo producto" else "Editar ${p.codigo}", "Se publica en el catálogo de las 3 apps", onAtras = onCerrar)
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                vm.mensaje?.let { m -> item { MensajeVidrio(m, vm.mensajeEsError, vm::cerrarMensaje) } }
                item {
                    TarjetaVidrio {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(96.dp).clip(RoundedCornerShape(18.dp)).background(NieveAndina), contentAlignment = Alignment.Center) {
                                val img = fotoNueva?.asImageBitmap() ?: fotoActual
                                if (img != null) Image(img, "Foto del producto", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                else androidx.compose.material3.Icon(Icons.Filled.Inventory2, null, tint = DoradoInca, modifier = Modifier.size(40.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                BotonCapsulaSecundario("Cámara", { camara.launch(null) }, Modifier.fillMaxWidth(), icono = Icons.Filled.PhotoCamera)
                                BotonCapsulaSecundario("Galería", { galeria.launch("image/*") }, Modifier.fillMaxWidth(), icono = Icons.Filled.PhotoLibrary)
                            }
                        }
                        if (fotoNueva != null) {
                            Spacer(Modifier.height(6.dp))
                            Text("Foto nueva lista: se sube al guardar.", style = MaterialTheme.typography.labelMedium, color = VerdeExito)
                        }
                    }
                }
                item {
                    TarjetaVidrio {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            CampoVidrio(codigo, { codigo = it.uppercase() }, "Código", error = errores["codigo"])
                            CampoVidrio(nombre, { nombre = it }, "Nombre", error = errores["nombre"])
                            Text("Categoría", style = MaterialTheme.typography.labelLarge, color = TextoSecundario)
                            ChipsVidrio(CATEGORIAS.values.toList(), CATEGORIAS[categoria], { etiqueta ->
                                categoria = CATEGORIAS.entries.first { it.value == etiqueta }.key
                            })
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                CampoVidrio(precio, { precio = it }, "Precio (S/)", Modifier.weight(1f), error = errores["precio"],
                                    teclado = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                                CampoVidrio(margen, { margen = it }, "Margen %", Modifier.weight(1f), error = errores["margen"],
                                    teclado = KeyboardOptions(keyboardType = KeyboardType.Number))
                            }
                            CampoVidrio(descripcion, { descripcion = it.take(300) }, "Descripción (opcional)", lineas = 3)
                        }
                    }
                }
                item {
                    BotonCapsula(if (p == null) "Crear producto" else "Guardar cambios", { guardar() }, Modifier.fillMaxWidth(),
                        icono = Icons.Filled.Save, color = TurquesaLago, cargando = vm.cargando)
                }
            }
        }
    }
}

// La foto se reduce a máx. 800 px y JPEG 80 % antes de subirla (pesa ~60–120 KB)
private fun comprimir(bmp: Bitmap): ByteArray {
    val escala = minOf(1f, 800f / maxOf(bmp.width, bmp.height))
    val chica = if (escala < 1f) Bitmap.createScaledBitmap(bmp, (bmp.width * escala).toInt(), (bmp.height * escala).toInt(), true) else bmp
    return ByteArrayOutputStream().use { chica.compress(Bitmap.CompressFormat.JPEG, 80, it); it.toByteArray() }
}

private fun ProductoDto.aRequest(activo: Boolean) =
    ProductoRequest(codigo ?: "", nombre ?: "", categoria ?: "MODULO", precio ?: 0.0, margenPct ?: 0.0, descripcion, activo)

private fun soles(v: Double?): String = "S/ " + String.format(Locale.US, "%,.2f", v ?: 0.0)
