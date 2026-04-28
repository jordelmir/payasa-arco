package com.elysium369.payasaarco.feature.library

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elysium369.payasaarco.core.domain.model.Event
import com.elysium369.payasaarco.core.domain.model.EventStatus
import com.elysium369.payasaarco.core.ui.theme.PayasaColors
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun EventsScreen(
    events: List<Event>,
    onAddEvent: (Event) -> Unit,
    onUpdateStatus: (Long, EventStatus) -> Unit,
    onDeleteEvent: (Event) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    
    Box(modifier = modifier.fillMaxSize()) {
        if (events.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.EventBusy,
                    contentDescription = null,
                    tint = PayasaColors.NeonTurquoise.copy(alpha = 0.3f),
                    modifier = Modifier.size(80.dp)
                )
                Spacer(Modifier.height(16.dp))
                Text("No hay eventos agendados", color = PayasaColors.NeonTurquoise.copy(alpha = 0.5f))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 80.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(events) { event ->
                    EventItem(
                        event = event,
                        onUpdateStatus = { onUpdateStatus(event.id, it) },
                        onDelete = { onDeleteEvent(event) }
                    )
                }
            }
        }

        LargeFloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = PayasaColors.NeonPurple,
            contentColor = Color.White
        ) {
            Icon(Icons.Default.Add, contentDescription = "Agendar Evento")
        }
    }

    if (showAddDialog) {
        AddEventDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { 
                onAddEvent(it)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun EventItem(
    event: Event,
    onUpdateStatus: (EventStatus) -> Unit,
    onDelete: () -> Unit
) {
    val dateFormat = SimpleDateFormat("EEE, dd MMM yyyy - HH:mm", Locale.getDefault())
    val dateStr = dateFormat.format(Date(event.date))
    
    Surface(
        color = PayasaColors.MatrixBlack.copy(alpha = 0.6f),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, PayasaColors.NeonTurquoise.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(event.status)
                Spacer(Modifier.weight(1f))
                Text(
                    text = "$${event.price}",
                    color = PayasaColors.NeonTurquoise,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
            
            Spacer(Modifier.height(8.dp))
            Text(event.title, color = Color.White, style = MaterialTheme.typography.headlineSmall)
            
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, contentDescription = null, size = 16.dp, tint = PayasaColors.NeonPurple)
                Spacer(Modifier.width(8.dp))
                Text(event.clientName, color = PayasaColors.ChaosWhite.copy(alpha = 0.8f))
            }
            
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, size = 16.dp, tint = PayasaColors.NeonPink)
                Spacer(Modifier.width(8.dp))
                Text(event.location, color = PayasaColors.ChaosWhite.copy(alpha = 0.8f))
            }
            
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, contentDescription = null, size = 16.dp, tint = PayasaColors.NeonTurquoise)
                Spacer(Modifier.width(8.dp))
                Text(dateStr, color = PayasaColors.ChaosWhite.copy(alpha = 0.8f))
            }

            if (event.description.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    event.description,
                    color = PayasaColors.ChaosWhite.copy(alpha = 0.6f),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onUpdateStatus(EventStatus.CONFIRMED) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = PayasaColors.NeonTurquoise.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Confirmar", color = PayasaColors.NeonTurquoise, fontSize = 12.sp)
                }
                Button(
                    onClick = { onUpdateStatus(EventStatus.COMPLETED) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = PayasaColors.NeonPurple.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Finalizado", color = PayasaColors.NeonPurple, fontSize = 12.sp)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = PayasaColors.NeonPink.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: EventStatus) {
    val color = when (status) {
        EventStatus.PENDING -> PayasaColors.NeonTurquoise
        EventStatus.CONFIRMED -> PayasaColors.NeonPurple
        EventStatus.COMPLETED -> Color.Green
        EventStatus.CANCELLED -> PayasaColors.NeonPink
    }
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(status.name, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AddEventDialog(onDismiss: () -> Unit, onConfirm: (Event) -> Unit) {
    var title by remember { mutableStateOf("") }
    var client by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agendar Nuevo Evento") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { TextField(value = title, onValueChange = { title = it }, label = { Text("Título del Evento") }) }
                item { TextField(value = client, onValueChange = { client = it }, label = { Text("Nombre Cliente") }) }
                item { TextField(value = contact, onValueChange = { contact = it }, label = { Text("Contacto Cliente") }) }
                item { TextField(value = location, onValueChange = { location = it }, label = { Text("Lugar / Dirección") }) }
                item { TextField(value = price, onValueChange = { price = it }, label = { Text("Precio / Presupuesto") }) }
                item { TextField(value = description, onValueChange = { description = it }, label = { Text("Detalles Adicionales") }, modifier = Modifier.height(100.dp)) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(Event(
                    title = title,
                    clientName = client,
                    clientContact = contact,
                    date = System.currentTimeMillis(), // Placeholder for real picker
                    location = location,
                    description = description,
                    price = price.toDoubleOrNull() ?: 0.0
                ))
            }) { Text("AGENDAR") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCELAR") }
        }
    )
}

@Composable
private fun Icon(icon: androidx.compose.ui.graphics.vector.ImageVector, contentDescription: String?, size: androidx.compose.ui.unit.Dp, tint: Color) {
    androidx.compose.material3.Icon(icon, contentDescription, modifier = Modifier.size(size), tint = tint)
}
