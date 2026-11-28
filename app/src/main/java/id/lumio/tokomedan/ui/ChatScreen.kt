package id.lumio.tokomedan.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.lumio.tokomedan.agent.OrderTools

@Composable
fun ChatScreen(vm: ChatViewModel = viewModel()) {
    var input by remember { mutableStateOf("") }
    val pending = OrderTools.pendingCancel

    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text("Toko Medan Assistant", style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f))
            AssistChip(onClick = {}, label = { Text(vm.engineLabel) })
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(vm.messages) { m ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(m.from, style = MaterialTheme.typography.labelMedium)
                        Text(m.text)
                    }
                }
            }
        }

        // Step 5b: only this button performs the irreversible action.
        if (pending != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 8.dp)) {
                Button(onClick = vm::confirmCancel) { Text("Confirm cancel $pending") }
                OutlinedButton(onClick = vm::dismissCancel) { Text("Keep order") }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = input, onValueChange = { input = it },
                placeholder = { Text("Is A123 here yet?") },
                modifier = Modifier.weight(1f)
            )
            Button(enabled = !vm.busy, onClick = { vm.send(input); input = "" }) { Text("Send") }
        }
        OutlinedButton(enabled = !vm.busy, onClick = vm::hybridDemo,
            modifier = Modifier.padding(top = 8.dp)) { Text("Step 2: hybrid demo") }
    }
}
