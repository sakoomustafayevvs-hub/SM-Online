package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CallEntity
import com.example.data.FriendEntity
import com.example.data.StatusEntity
import com.example.ui.ChatViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: ChatViewModel
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()
    val friendsList by viewModel.friendsList.collectAsState()
    val statusesList by viewModel.statusesList.collectAsState()
    val callsList by viewModel.callsList.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showMenuOverflow by remember { mutableStateOf(false) }
    var showNewStatusDialog by mutableStateOf(false)

    val tabs = listOf("ÇATLAR", "DOSTLAR", "STATUS", "ZƏNGLƏR")

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(WhatsAppTealDark)) {
                TopAppBar(
                    title = {
                        Text(
                            text = "SM Online",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    },
                    actions = {
                        // Display Current User's 6-digit Code Badge
                        currentUser?.let { user ->
                            Surface(
                                color = WhatsAppGreenAccent,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .clickable {
                                        viewModel.copyUserCodeToClipboard(context, user.userCode)
                                    }
                                    .testTag("user_code_top_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Kopyala",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "KOD: ${user.userCode}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Add Friend Quick Action Button
                        IconButton(
                            onClick = { viewModel.showAddFriendDialog = true },
                            modifier = Modifier.testTag("add_friend_top_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = "Arkadaş Ekle",
                                tint = Color.White
                            )
                        }

                        // Search Icon
                        IconButton(onClick = { viewModel.isSearching = !viewModel.isSearching }) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Axtar",
                                tint = Color.White
                            )
                        }

                        // Menu Overflow
                        IconButton(onClick = { showMenuOverflow = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Menyu",
                                tint = Color.White
                            )
                        }

                        DropdownMenu(
                            expanded = showMenuOverflow,
                            onDismissRequest = { showMenuOverflow = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Profilim və Kodum") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                onClick = {
                                    showMenuOverflow = false
                                    viewModel.showProfileScreen = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Arkadaş Ekle (6 Kod)") },
                                leadingIcon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                                onClick = {
                                    showMenuOverflow = false
                                    viewModel.showAddFriendDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Çıxış Et") },
                                leadingIcon = { Icon(Icons.Default.ExitToApp, contentDescription = null) },
                                onClick = {
                                    showMenuOverflow = false
                                    viewModel.logout()
                                }
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = WhatsAppTealDark
                    )
                )

                if (viewModel.isSearching) {
                    OutlinedTextField(
                        value = viewModel.searchQuery,
                        onValueChange = { viewModel.searchQuery = it },
                        placeholder = { Text("Axtarın...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )
                }

                // WhatsApp Tab Bar
                ScrollableTabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = WhatsAppTealDark,
                    contentColor = Color.White,
                    edgePadding = 0.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            height = 3.dp,
                            color = WhatsAppGreenAccent
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selectedTabIndex == index) WhatsAppGreenAccent else Color.White.copy(alpha = 0.7f)
                                    )
                                )
                            }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (selectedTabIndex == 0 || selectedTabIndex == 1) {
                ExtendedFloatingActionButton(
                    onClick = { viewModel.showAddFriendDialog = true },
                    containerColor = WhatsAppGreenAccent,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("add_friend_fab")
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = "Dost Əlavə Et")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Arkadaş Ekle", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTabIndex) {
                0 -> ChatsTab(viewModel = viewModel, friends = friendsList)
                1 -> FriendsTab(viewModel = viewModel, friends = friendsList)
                2 -> StatusTab(viewModel = viewModel, statuses = statusesList, onPostStatusClick = { showNewStatusDialog = true })
                3 -> CallsTab(viewModel = viewModel, calls = callsList)
            }
        }
    }

    if (showNewStatusDialog) {
        NewStatusDialog(
            viewModel = viewModel,
            onDismiss = { showNewStatusDialog = false }
        )
    }
}

@Composable
fun ChatsTab(
    viewModel: ChatViewModel,
    friends: List<FriendEntity>
) {
    val filteredFriends = remember(friends, viewModel.searchQuery) {
        if (viewModel.searchQuery.isBlank()) friends
        else friends.filter { it.name.contains(viewModel.searchQuery, ignoreCase = true) || it.friendCode.contains(viewModel.searchQuery) }
    }

    if (filteredFriends.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Chat,
                    contentDescription = null,
                    tint = WhatsAppTealDark,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Hələ ki heç bir çatınız yoxdur",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Aşağıdakı 'Arkadaş Ekle' düyməsini sıxın və dostunuzun 6 rəqəmli kodunu daxil edin!",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { viewModel.showAddFriendDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppTealDark)
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("6 Rəqəmli Kodla Əlavə Et")
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(filteredFriends, key = { it.friendCode }) { friend ->
                ChatItemRow(
                    friend = friend,
                    onClick = { viewModel.openChat(friend.friendCode) }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 72.dp),
                    color = Color.LightGray.copy(alpha = 0.3f)
                )
            }
        }
    }
}

@Composable
fun ChatItemRow(
    friend: FriendEntity,
    onClick: () -> Unit
) {
    val avatarColor = remember(friend.avatarColorHex) {
        try { Color(android.graphics.Color.parseColor(friend.avatarColorHex)) }
        catch (e: Exception) { WhatsAppTealDark }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(avatarColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = friend.name.take(1).uppercase(),
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            if (friend.isOnline) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(WhatsAppGreenAccent)
                        .border(2.dp, Color.White, CircleShape)
                        .align(Alignment.BottomEnd)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = friend.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        color = WhatsAppTealDark.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = friend.friendCode,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = WhatsAppTealDark,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }

                Text(
                    text = "14:20",
                    style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = friend.statusMessage,
                style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray),
                maxLines = 1
            )
        }
    }
}

@Composable
fun FriendsTab(
    viewModel: ChatViewModel,
    friends: List<FriendEntity>
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            // Quick Add Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.showAddFriendDialog = true },
                colors = CardDefaults.cardColors(containerColor = WhatsAppTealDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(WhatsAppGreenAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Yeni Arkadaş Ekle",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "6 rəqəmli koda əsasən dost tapın",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f))
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "DOST SİYAHISI (${friends.size})",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = WhatsAppTealDark
                ),
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        items(friends, key = { it.friendCode }) { friend ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val avatarColor = remember(friend.avatarColorHex) {
                        try { Color(android.graphics.Color.parseColor(friend.avatarColorHex)) }
                        catch (e: Exception) { WhatsAppTealDark }
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(avatarColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = friend.name.take(1).uppercase(),
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = friend.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = WhatsAppGreenAccent.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "KOD: ${friend.friendCode}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = WhatsAppTealDark,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = friend.statusMessage,
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                        )
                    }

                    IconButton(onClick = { viewModel.openChat(friend.friendCode) }) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = "Çat Başlat",
                            tint = WhatsAppTealDark
                        )
                    }

                    IconButton(onClick = { viewModel.deleteFriend(friend) }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Sil",
                            tint = Color.Red.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusTab(
    viewModel: ChatViewModel,
    statuses: List<StatusEntity>,
    onPostStatusClick: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // My Status Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onPostStatusClick),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(WhatsAppTealDark),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Status Əlavə Et", tint = Color.White)
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = "Mənim Statusum",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Status hekayəsi paylaşmaq üçün toxunun",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "YENİLƏNMİŞ STATUSLAR",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = WhatsAppTealDark
                )
            )
        }

        items(statuses, key = { it.id }) { st ->
            val bg = remember(st.bgColorHex) {
                try { Color(android.graphics.Color.parseColor(st.bgColorHex)) }
                catch (e: Exception) { WhatsAppTealDark }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = bg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = st.userName.take(1).uppercase(),
                                style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = st.userName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = st.text,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun CallsTab(
    viewModel: ChatViewModel,
    calls: List<CallEntity>
) {
    if (calls.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = null,
                    tint = WhatsAppTealDark,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Hələ zəng tarixçəniz yoxdur",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(calls, key = { it.id }) { call ->
                val format = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (call.isVideo) Icons.Default.Videocam else Icons.Default.Call,
                            contentDescription = null,
                            tint = WhatsAppTealDark
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = call.friendName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "KOD: ${call.friendCode} • ${format.format(Date(call.timestamp))}",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NewStatusDialog(
    viewModel: ChatViewModel,
    onDismiss: () -> Unit
) {
    var statusText by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf("#075E54") }
    val colors = listOf("#075E54", "#128C7E", "#E91E63", "#9C27B0", "#3F51B5", "#FF9800")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni Status Paylaş") },
        text = {
            Column {
                OutlinedTextField(
                    value = statusText,
                    onValueChange = { statusText = it },
                    label = { Text("Fikrinizi yazın...") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    colors.forEach { c ->
                        val col = Color(android.graphics.Color.parseColor(c))
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(col)
                                .clickable { selectedColor = c }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (statusText.isNotBlank()) {
                        viewModel.postStatus(statusText, selectedColor)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppTealDark)
            ) {
                Text("Paylaş")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Ləğv Et")
            }
        }
    )
}
