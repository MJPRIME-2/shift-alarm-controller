package com.mjprime.shiftalarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.mjprime.shiftalarm.data.ShiftRepositoryImpl
import com.mjprime.shiftalarm.data.local.AppDatabase
import com.mjprime.shiftalarm.domain.Profile
import com.mjprime.shiftalarm.domain.WeekDay
import com.mjprime.shiftalarm.ui.MainUiState
import com.mjprime.shiftalarm.ui.MainViewModel
import com.mjprime.shiftalarm.ui.theme.ShiftAlarmControllerTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "shift-db").build()
        val repo = ShiftRepositoryImpl(db.profileDao(), db.alarmDao(), db.scheduleDao())

        setContent {
            ShiftAlarmControllerTheme {
                val vm: MainViewModel = viewModel(factory = MainViewModelFactory(repo))
                val state by vm.uiState.collectAsState()
                val snackbar = remember { SnackbarHostState() }
                LaunchedEffect(state.message) {
                    state.message?.let {
                        snackbar.showSnackbar(it)
                        vm.clearMessage()
                    }
                }
                Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { p ->
                    MainScreen(
                        state = state,
                        onCreate = vm::createProfile,
                        onActivate = vm::activateProfile,
                        onAddAlarm = { vm.addAlarm(it, 7, 0) },
                        onSchedule = vm::schedule,
                        modifier = Modifier.padding(p)
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(
    state: MainUiState,
    onCreate: (String) -> Unit,
    onActivate: (Long) -> Unit,
    onAddAlarm: (Long) -> Unit,
    onSchedule: (WeekDay, Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var input by remember { mutableStateOf("") }
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Shift Alarm Controller", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("New profile name") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = { if (input.isNotBlank()) { onCreate(input); input = "" } }) { Text("Create Profile") }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.profiles) { profile ->
                ProfileCard(profile, onActivate, onAddAlarm, onSchedule)
            }
        }
    }
}

@Composable
private fun ProfileCard(
    profile: Profile,
    onActivate: (Long) -> Unit,
    onAddAlarm: (Long) -> Unit,
    onSchedule: (WeekDay, Long) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(profile.name, style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onActivate(profile.id) }) { Text(if (profile.active) "Active" else "Activate") }
                Button(onClick = { onAddAlarm(profile.id) }) { Text("Add 07:00") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onSchedule(WeekDay.MON, profile.id) }) { Text("Mon") }
                Button(onClick = { onSchedule(WeekDay.TUE, profile.id) }) { Text("Tue") }
                Button(onClick = { onSchedule(WeekDay.WED, profile.id) }) { Text("Wed") }
            }
        }
    }
}
