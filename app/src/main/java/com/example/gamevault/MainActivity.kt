package com.example.gamevault

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF10131C)
private val CardColor = Color(0xFF1D2332)
private val Accent = Color(0xFF7C5CFC)
private val TextColor = Color(0xFFF1F1F5)

data class Game(
    val id: Int,
    val name: String,
    val genre: String,
    val year: Int,
    val platforms: String,
    val multiplayer: Boolean
)

data class AppUser(
    val username: String,
    val email: String,
    val password: String,
    val isAdmin: Boolean = false,
    val vault: List<Int> = emptyList(),
    val wishlist: List<Int> = emptyList(),
    val friends: List<String> = emptyList(),
    val publicVault: Boolean = true,
    val currentGame: String = ""
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Accent,
                    background = Background,
                    surface = CardColor
                )
            ) {
                GameVaultApp()
            }
        }
    }
}

@Composable
fun GameVaultApp() {
    val users = remember {
        mutableStateListOf(
            AppUser(
                username = "admin",
                email = "admin@gamevault.com",
                password = "admin123",
                isAdmin = true
            )
        )
    }

    val games = remember {
        mutableStateListOf(
            Game(1, "Minecraft", "Sandbox", 2011, "PC, PlayStation, Xbox, Switch, Mobile", true),
            Game(2, "Grand Theft Auto V", "Ação", 2013, "PC, PlayStation, Xbox", true),
            Game(3, "Red Dead Redemption 2", "Aventura", 2018, "PC, PlayStation, Xbox", false),
            Game(4, "The Witcher 3", "RPG", 2015, "PC, PlayStation, Xbox, Switch", false),
            Game(5, "Elden Ring", "RPG", 2022, "PC, PlayStation, Xbox", true),
            Game(6, "Rocket League", "Esporte", 2015, "PC, PlayStation, Xbox, Switch", true),
            Game(7, "God of War", "Ação", 2018, "PC, PlayStation", false),
            Game(8, "Fortnite", "Battle Royale", 2017, "PC, PlayStation, Xbox, Switch, Mobile", true),
            Game(9, "Terraria", "Sandbox", 2011, "PC, PlayStation, Xbox, Switch, Mobile", true),
            Game(10, "Hollow Knight", "Metroidvania", 2017, "PC, PlayStation, Xbox, Switch", false)
        )
    }

    var loggedUser by remember { mutableStateOf<String?>(null) }

    val currentUser = users.find { it.username == loggedUser }

    var selectedScreen by remember { mutableStateOf("Catálogo") }

    fun updateUser(transform: (AppUser) -> AppUser) {
        val index = users.indexOfFirst { it.username == loggedUser }
        if (index >= 0) {
            users[index] = transform(users[index])
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        if (currentUser == null) {
            LoginScreen(
                users = users,
                onLogin = { loggedUser = it }
            )
        } else {
            Scaffold(
                containerColor = Background,
                bottomBar = {
                    NavigationBar(
                        containerColor = CardColor
                    ) {
                        val screens = listOf(
                            "Catálogo",
                            "Meu Cofre",
                            "Desejos",
                            "Amigos",
                            "Perfil"
                        )

                        screens.forEach { screen ->
                            NavigationBarItem(
                                selected = selectedScreen == screen,
                                onClick = { selectedScreen = screen },
                                icon = {
                                    Text(
                                        when (screen) {
                                            "Catálogo" -> "🎮"
                                            "Meu Cofre" -> "📚"
                                            "Desejos" -> "⭐"
                                            "Amigos" -> "👥"
                                            else -> "👤"
                                        }
                                    )
                                },
                                label = { Text(screen, fontSize = 10.sp) }
                            )
                        }
                    }
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                ) {
                    Text(
                        "GameVault",
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        color = Accent
                    )

                    Text(
                        "Olá, ${currentUser.username}!",
                        color = TextColor
                    )

                    Spacer(Modifier.height(16.dp))

                    when (selectedScreen) {
                        "Catálogo" -> CatalogScreen(
                            games = games,
                            user = currentUser,
                            onAddVault = { id ->
                                updateUser {
                                    it.copy(vault = (it.vault + id).distinct())
                                }
                            },
                            onRemoveVault = { id ->
                                updateUser {
                                    it.copy(vault = it.vault - id)
                                }
                            },
                            onAddWishlist = { id ->
                                updateUser {
                                    it.copy(wishlist = (it.wishlist + id).distinct())
                                }
                            },
                            onRemoveWishlist = { id ->
                                updateUser {
                                    it.copy(wishlist = it.wishlist - id)
                                }
                            }
                        )

                        "Meu Cofre" -> GameListScreen(
                            title = "Meu Cofre",
                            games = games.filter { it.id in currentUser.vault },
                            emptyMessage = "Seu cofre ainda está vazio.",
                            actionLabel = "Remover do cofre",
                            onAction = { id ->
                                updateUser {
                                    it.copy(vault = it.vault - id)
                                }
                            }
                        )

                        "Desejos" -> GameListScreen(
                            title = "Lista de desejos",
                            games = games.filter { it.id in currentUser.wishlist },
                            emptyMessage = "Você ainda não adicionou jogos aos desejos.",
                            actionLabel = "Remover dos desejos",
                            onAction = { id ->
                                updateUser {
                                    it.copy(wishlist = it.wishlist - id)
                                }
                            }
                        )

                        "Amigos" -> FriendsScreen(
                            users = users,
                            games = games,
                            user = currentUser,
                            onAddFriend = { username ->
                                updateUser {
                                    it.copy(friends = (it.friends + username).distinct())
                                }
                            },
                            onRemoveFriend = { username ->
                                updateUser {
                                    it.copy(friends = it.friends - username)
                                }
                            }
                        )

                        "Perfil" -> ProfileScreen(
                            user = currentUser,
                            games = games,
                            onUpdateStatus = { status ->
                                updateUser { it.copy(currentGame = status) }
                            },
                            onUpdatePrivacy = { isPublic ->
                                updateUser { it.copy(publicVault = isPublic) }
                            },
                            onLogout = {
                                loggedUser = null
                                selectedScreen = "Catálogo"
                            },
                            onAddGame = { game ->
                                games.add(game)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(
    users: SnapshotStateList<AppUser>,
    onLogin: (String) -> Unit
) {
    var isRegister by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "GAMEVAULT",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Accent
        )

        Text(
            "Sua coleção de jogos em um só lugar.",
            color = TextColor
        )

        Spacer(Modifier.height(30.dp))

        Text(
            if (isRegister) "Criar conta" else "Entrar",
            fontSize = 23.sp,
            color = TextColor
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Nome de usuário") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        if (isRegister) {
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("E-mail") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Senha") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                val cleanUsername = username.trim()
                val cleanEmail = email.trim()

                if (cleanUsername.isBlank() || password.isBlank()) {
                    message = "Preencha usuário e senha."
                } else if (isRegister) {
                    if (cleanEmail.isBlank()) {
                        message = "Informe seu e-mail."
                    } else if (users.any {
                            it.username.equals(cleanUsername, true) ||
                                    it.email.equals(cleanEmail, true)
                        }) {
                        message = "Usuário ou e-mail já cadastrado."
                    } else {
                        users.add(
                            AppUser(
                                username = cleanUsername,
                                email = cleanEmail,
                                password = password
                            )
                        )
                        onLogin(cleanUsername)
                    }
                } else {
                    val user = users.find {
                        it.username.equals(cleanUsername, true) &&
                                it.password == password
                    }

                    if (user != null) {
                        onLogin(user.username)
                    } else {
                        message = "Usuário ou senha incorretos."
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isRegister) "Cadastrar" else "Entrar")
        }

        TextButton(
            onClick = {
                isRegister = !isRegister
                message = ""
            }
        ) {
            Text(
                if (isRegister) "Já tenho uma conta" else "Criar uma conta"
            )
        }

        if (message.isNotBlank()) {
            Text(message, color = Color(0xFFFF7777))
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Conta administrativa de demonstração:",
            color = TextColor,
            fontSize = 12.sp
        )
        Text(
            "Usuário: admin | Senha: admin123",
            color = TextColor,
            fontSize = 12.sp
        )
    }
}

@Composable
fun CatalogScreen(
    games: List<Game>,
    user: AppUser,
    onAddVault: (Int) -> Unit,
    onRemoveVault: (Int) -> Unit,
    onAddWishlist: (Int) -> Unit,
    onRemoveWishlist: (Int) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("") }
    var platform by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var multiplayerFilter by remember { mutableStateOf("Todos") }

    val filteredGames = games.filter { game ->
        game.name.contains(search, ignoreCase = true) &&
                (genre.isBlank() || game.genre.contains(genre, true)) &&
                (platform.isBlank() || game.platforms.contains(platform, true)) &&
                (year.isBlank() || game.year.toString().contains(year)) &&
                when (multiplayerFilter) {
                    "Sim" -> game.multiplayer
                    "Não" -> !game.multiplayer
                    else -> true
                }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text("Catálogo de jogos", fontSize = 22.sp, color = TextColor)

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            label = { Text("Pesquisar jogo") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = genre,
                onValueChange = { genre = it },
                label = { Text("Gênero") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = year,
                onValueChange = { year = it.filter(Char::isDigit) },
                label = { Text("Ano") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        OutlinedTextField(
            value = platform,
            onValueChange = { platform = it },
            label = { Text("Plataforma") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Text("Multiplayer", color = TextColor)

        Row {
            listOf("Todos", "Sim", "Não").forEach { option ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { multiplayerFilter = option },
                    horizontalArrangement = Arrangement.Start
                ) {
                    RadioButton(
                        selected = multiplayerFilter == option,
                        onClick = { multiplayerFilter = option }
                    )
                    Text(option, color = TextColor)
                }
            }
        }

        Text(
            "${filteredGames.size} jogo(s) encontrado(s)",
            color = TextColor
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredGames, key = { it.id }) { game ->
                GameCard(
                    game = game,
                    inVault = game.id in user.vault,
                    inWishlist = game.id in user.wishlist,
                    onAddVault = { onAddVault(game.id) },
                    onRemoveVault = { onRemoveVault(game.id) },
                    onAddWishlist = { onAddWishlist(game.id) },
                    onRemoveWishlist = { onRemoveWishlist(game.id) }
                )
            }
        }
    }
}

@Composable
fun GameCard(
    game: Game,
    inVault: Boolean,
    inWishlist: Boolean,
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
        colors = CardDefaults.cardColors(containerColor = CardColor)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                game.name,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextColor
            )

            Text(
                "${game.genre} • ${game.year}",
                color = TextColor
            )

            if (expanded) {
                Spacer(Modifier.height(8.dp))

                Text("Plataformas: ${game.platforms}", color = TextColor)
                Text(
                    "Multiplayer: ${if (game.multiplayer) "Sim" else "Não"}",
                    color = TextColor
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (inVault) onRemoveVault() else onAddVault()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (inVault) "Remover do cofre" else "Meu cofre")
                    }

                    OutlinedButton(
                        onClick = {
                            if (inWishlist) onRemoveWishlist() else onAddWishlist()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (inWishlist) "Remover desejo" else "Desejo")
                    }
                }
            } else {
                Text(
                    "Toque para ver detalhes",
                    color = Color.LightGray,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun GameListScreen(
    title: String,
    games: List<Game>,
    emptyMessage: String,
    actionLabel: String,
    onAction: (Int) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Text(title, fontSize = 22.sp, color = TextColor)

        if (games.isEmpty()) {
            Text(emptyMessage, color = TextColor)
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(games, key = { it.id }) { game ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = CardColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(
                                game.name,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextColor
                            )
                            Text(
                                "${game.genre} • ${game.year}",
                                color = TextColor
                            )
                            Text(
                                game.platforms,
                                color = TextColor
                            )
                            TextButton(
                                onClick = { onAction(game.id) }
                            ) {
                                Text(actionLabel)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FriendsScreen(
    users: List<AppUser>,
    games: List<Game>,
    user: AppUser,
    onAddFriend: (String) -> Unit,
    onRemoveFriend: (String) -> Unit
) {
    var usernameInput by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var selectedFriend by remember { mutableStateOf<String?>(null) }

    val friends = users.filter { it.username in user.friends }
    val friend = users.find { it.username == selectedFriend }

    Column(Modifier.fillMaxSize()) {
        Text("Amigos", fontSize = 22.sp, color = TextColor)

        OutlinedTextField(
            value = usernameInput,
            onValueChange = { usernameInput = it },
            label = { Text("Nome de usuário do amigo") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                val target = users.find {
                    it.username.equals(usernameInput.trim(), true)
                }

                when {
                    usernameInput.isBlank() -> {
                        message = "Digite um nome de usuário."
                    }
                    target == null -> {
                        message = "Usuário não encontrado."
                    }
                    target.username == user.username -> {
                        message = "Você não pode adicionar a si mesmo."
                    }
                    target.username in user.friends -> {
                        message = "Esse usuário já está na sua lista."
                    }
                    else -> {
                        onAddFriend(target.username)
                        message = "Amigo adicionado!"
                        usernameInput = ""
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Adicionar amigo")
        }

        if (message.isNotBlank()) {
            Text(message, color = TextColor)
        }

        Spacer(Modifier.height(12.dp))

        if (selectedFriend != null && friend != null) {
            TextButton(onClick = { selectedFriend = null }) {
                Text("← Voltar para amigos")
            }

            Text(
                "Perfil de ${friend.username}",
                fontSize = 20.sp,
                color = TextColor
            )

            Text(
                "Jogando atualmente: ${
                    friend.currentGame.ifBlank { "Nenhum jogo informado" }
                }",
                color = TextColor
            )

            Spacer(Modifier.height(8.dp))

            if (friend.publicVault) {
                Text("Cofre de jogos", color = TextColor)

                val friendGames = games.filter { it.id in friend.vault }

                if (friendGames.isEmpty()) {
                    Text("Esse cofre está vazio.", color = TextColor)
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f)
                    ) {
                        items(friendGames, key = { it.id }) { game ->
                            Text(
                                "🎮 ${game.name}",
                                color = TextColor,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            } else {
                Text(
                    "Esse usuário mantém o cofre privado.",
                    color = TextColor
                )
            }

            val commonGames = games.filter {
                it.id in user.vault && it.id in friend.vault
            }

            Spacer(Modifier.height(12.dp))

            Text("Jogos em comum: ${commonGames.size}", color = TextColor)

            commonGames.forEach {
                Text("• ${it.name}", color = TextColor)
            }
        } else {
            Text(
                "Sua lista de amigos:",
                color = TextColor,
                fontWeight = FontWeight.Bold
            )

            if (friends.isEmpty()) {
                Text(
                    "Você ainda não adicionou amigos.",
                    color = TextColor
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(friends, key = { it.username }) { item ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = CardColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                item.username,
                                color = TextColor,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Jogando: ${
                                    item.currentGame.ifBlank { "Nenhum" }
                                }",
                                color = TextColor
                            )

                            Row {
                                TextButton(
                                    onClick = {
                                        selectedFriend = item.username
                                    }
                                ) {
                                    Text("Ver perfil")
                                }

                                TextButton(
                                    onClick = {
                                        onRemoveFriend(item.username)
                                    }
                                ) {
                                    Text("Remover")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    user: AppUser,
    games: List<Game>,
    onUpdateStatus: (String) -> Unit,
    onUpdatePrivacy: (Boolean) -> Unit,
    onLogout: () -> Unit,
    onAddGame: (Game) -> Unit
) {
    var currentGameInput by remember(user.currentGame) {
        mutableStateOf(user.currentGame)
    }

    var gameName by remember { mutableStateOf("") }
    var gameGenre by remember { mutableStateOf("") }
    var gameYear by remember { mutableStateOf("") }
    var gamePlatforms by remember { mutableStateOf("") }
    var gameMultiplayer by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text("Meu perfil", fontSize = 22.sp, color = TextColor)

        Spacer(Modifier.height(12.dp))

        Text(
            user.username,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Accent
        )

        Text("E-mail: ${user.email}", color = TextColor)
        Text("Amigos: ${user.friends.size}", color = TextColor)
        Text("Jogos no cofre: ${user.vault.size}", color = TextColor)
        Text("Jogos desejados: ${user.wishlist.size}", color = TextColor)

        Spacer(Modifier.height(20.dp))

        Text(
            "O que você está jogando?",
            color = TextColor,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = currentGameInput,
            onValueChange = { currentGameInput = it },
            label = { Text("Jogo atual") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                onUpdateStatus(currentGameInput.trim())
                message = "Status atualizado!"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Salvar status")
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "Privacidade do cofre",
            color = TextColor,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                if (user.publicVault) "Cofre público" else "Cofre privado",
                color = TextColor
            )

            Switch(
                checked = user.publicVault,
                onCheckedChange = onUpdatePrivacy
            )
        }

        Text(
            "Quando privado, seus amigos não conseguem visualizar sua coleção.",
            color = Color.LightGray,
            fontSize = 12.sp
        )

        if (message.isNotBlank()) {
            Text(message, color = Color(0xFF80D8A0))
        }

        if (user.isAdmin) {
            Spacer(Modifier.height(24.dp))

            Divider(color = Color.Gray)

            Text(
                "Painel administrativo",
                fontSize = 21.sp,
                color = Accent,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Cadastrar novo jogo no catálogo",
                color = TextColor
            )

            OutlinedTextField(
                value = gameName,
                onValueChange = { gameName = it },
                label = { Text("Nome do jogo") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = gameGenre,
                onValueChange = { gameGenre = it },
                label = { Text("Gênero") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = gameYear,
                onValueChange = { gameYear = it.filter(Char::isDigit) },
                label = { Text("Ano de lançamento") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = gamePlatforms,
                onValueChange = { gamePlatforms = it },
                label = { Text("Plataformas (separadas por vírgula)") },
                modifier = Modifier.fillMaxWidth()
            )

            Row {
                Checkbox(
                    checked = gameMultiplayer,
                    onCheckedChange = { gameMultiplayer = it }
                )
                Text(
                    "Possui multiplayer",
                    color = TextColor,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            Button(
                onClick = {
                    val parsedYear = gameYear.toIntOrNull()

                    when {
                        gameName.isBlank() ||
                                gameGenre.isBlank() ||
                                gamePlatforms.isBlank() -> {
                            message = "Preencha todos os campos do jogo."
                        }

                        parsedYear == null ||
                                parsedYear !in 1950..2100 -> {
                            message = "Informe um ano válido."
                        }

                        games.any {
                            it.name.equals(gameName.trim(), true)
                        } -> {
                            message = "Esse jogo já está no catálogo."
                        }

                        else -> {
                            val nextId = (games.maxOfOrNull { it.id } ?: 0) + 1

                            onAddGame(
                                Game(
                                    id = nextId,
                                    name = gameName.trim(),
                                    genre = gameGenre.trim(),
                                    year = parsedYear,
                                    platforms = gamePlatforms.trim(),
                                    multiplayer = gameMultiplayer
                                )
                            )

                            gameName = ""
                            gameGenre = ""
                            gameYear = ""
                            gamePlatforms = ""
                            gameMultiplayer = false
                            message = "Jogo cadastrado com sucesso!"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cadastrar jogo")
            }
        }

        Spacer(Modifier.height(24.dp))

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sair da conta")
        }

        Spacer(Modifier.height(20.dp))
    }
}