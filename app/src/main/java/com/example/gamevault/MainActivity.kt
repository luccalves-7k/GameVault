package com.example.gamevault

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF10131C)
private val CardColor = Color(0xFF1B2030)
private val Accent = Color(0xFF8067F5)

data class Game(
    val name: String,
    val genre: String,
    val year: Int,
    val platforms: String
)

private val gameCatalog = listOf(
    Game("Minecraft", "Sandbox", 2011, "PC, Console e Mobile"),
    Game("Grand Theft Auto V", "Ação / Mundo aberto", 2013, "PC, PlayStation e Xbox"),
    Game("Red Dead Redemption 2", "Ação / Aventura", 2018, "PC, PlayStation e Xbox"),
    Game("The Witcher 3", "RPG", 2015, "PC, PlayStation e Xbox"),
    Game("God of War", "Ação / Aventura", 2018, "PC e PlayStation"),
    Game("Hollow Knight", "Metroidvania", 2017, "PC e Console"),
    Game("Elden Ring", "RPG / Ação", 2022, "PC, PlayStation e Xbox"),
    Game("Rocket League", "Esporte", 2015, "PC e Console"),
    Game("Cyberpunk 2077", "RPG / Ação", 2020, "PC, PlayStation e Xbox"),
    Game("Resident Evil 4", "Terror / Ação", 2023, "PC, PlayStation e Xbox")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Accent,
                    background = Background,
                    surface = CardColor,
                    onSurface = Color.White
                )
            ) {
                GameVaultApp()
            }
        }
    }
}

@Composable
fun GameVaultApp() {
    var loggedIn by remember { mutableStateOf(false) }
    var isRegister by remember { mutableStateOf(false) }

    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val vault = remember { mutableStateListOf<Game>() }
    val wishlist = remember { mutableStateListOf<Game>() }

    if (!loggedIn) {
        LoginScreen(
            isRegister = isRegister,
            username = username,
            email = email,
            password = password,
            message = message,
            onUsernameChange = { username = it },
            onEmailChange = { email = it },
            onPasswordChange = { password = it },
            onToggleRegister = {
                isRegister = !isRegister
                message = ""
            },
            onSubmit = {
                message = when {
                    email.isBlank() || password.isBlank() ->
                        "Preencha e-mail e senha."

                    isRegister && username.isBlank() ->
                        "Informe seu nome de usuário."

                    else -> {
                        loggedIn = true
                        ""
                    }
                }
            }
        )
    } else {
        HomeScreen(
            vault = vault,
            wishlist = wishlist,
            onLogout = { loggedIn = false }
        )
    }
}

@Composable
fun LoginScreen(
    isRegister: Boolean,
    username: String,
    email: String,
    password: String,
    message: String,
    onUsernameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onToggleRegister: () -> Unit,
    onSubmit: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Accent, RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "GV",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                "GameVault",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Sua coleção de jogos em um só lugar.",
                color = Color.LightGray
            )

            Spacer(modifier = Modifier.height(30.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = CardColor
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        if (isRegister) "Criar conta" else "Bem-vindo de volta!",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    if (isRegister) {
                        OutlinedTextField(
                            value = username,
                            onValueChange = onUsernameChange,
                            label = { Text("Nome de usuário") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = onEmailChange,
                        label = { Text("E-mail") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = onPasswordChange,
                        label = { Text("Senha") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation()
                    )

                    Button(
                        onClick = onSubmit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(if (isRegister) "Cadastrar" else "Entrar")
                    }

                    if (message.isNotEmpty()) {
                        Text(message, color = Color(0xFFFFC857))
                    }

                    TextButton(
                        onClick = onToggleRegister,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (isRegister)
                                "Já possui conta? Entrar"
                            else
                                "Não possui conta? Cadastre-se"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    vault: SnapshotStateList<Game>,
    wishlist: SnapshotStateList<Game>,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("Catálogo") }
    var search by remember { mutableStateOf("") }

    val currentGames = when (selectedTab) {
        "Meu Cofre" -> vault.toList()
        "Desejos" -> wishlist.toList()
        else -> gameCatalog
    }

    val filteredGames = currentGames.filter {
        it.name.contains(search, ignoreCase = true)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "GAMEVAULT",
                        color = Accent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    TextButton(onClick = onLogout) {
                        Text("Sair")
                    }
                }

                Text(
                    when (selectedTab) {
                        "Meu Cofre" -> "Minha coleção"
                        "Desejos" -> "Lista de desejos"
                        else -> "Explore seus jogos."
                    },
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Buscar jogos...") },
                    singleLine = true
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    selectedTab,
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "${filteredGames.size} jogos",
                    color = Color.LightGray
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredGames.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Nenhum jogo encontrado.",
                        color = Color.LightGray
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(
                        horizontal = 20.dp,
                        vertical = 8.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredGames, key = { it.name }) { game ->
                        GameCard(
                            game = game,
                            selectedTab = selectedTab,
                            onAddVault = {
                                if (game !in vault) vault.add(game)
                                wishlist.remove(game)
                            },
                            onRemoveVault = { vault.remove(game) },
                            onAddWishlist = {
                                if (game !in wishlist && game !in vault) {
                                    wishlist.add(game)
                                }
                            },
                            onRemoveWishlist = { wishlist.remove(game) }
                        )
                    }
                }
            }

            NavigationBar(
                containerColor = CardColor
            ) {
                listOf("Catálogo", "Meu Cofre", "Desejos").forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = {
                            selectedTab = tab
                            search = ""
                        },
                        icon = {},
                        label = { Text(tab, fontSize = 11.sp) }
                    )
                }
            }
        }
    }
}

@Composable
fun GameCard(
    game: Game,
    selectedTab: String,
    onAddVault: () -> Unit,
    onRemoveVault: () -> Unit,
    onAddWishlist: () -> Unit,
    onRemoveWishlist: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(
            containerColor = CardColor
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                game.name,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                "${game.genre} • ${game.year}",
                color = Color.LightGray,
                fontSize = 13.sp
            )

            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    "Plataformas: ${game.platforms}",
                    color = Color.White,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                when (selectedTab) {
                    "Catálogo" -> {
                        Button(
                            onClick = onAddVault,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Adicionar ao meu cofre")
                        }

                        OutlinedButton(
                            onClick = onAddWishlist,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Adicionar aos desejos")
                        }
                    }

                    "Meu Cofre" -> {
                        OutlinedButton(
                            onClick = onRemoveVault,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Remover do cofre")
                        }
                    }

                    "Desejos" -> {
                        OutlinedButton(
                            onClick = onRemoveWishlist,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Remover dos desejos")
                        }

                        Button(
                            onClick = onAddVault,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Adicionar ao meu cofre")
                        }
                    }
                }
            } else {
                Text(
                    "Toque para ver detalhes",
                    color = Accent,
                    fontSize = 12.sp
                )
            }
        }
    }
}