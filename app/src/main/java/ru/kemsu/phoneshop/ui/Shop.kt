package ru.kemsu.phoneshop.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import ru.kemsu.phoneshop.R
import ru.kemsu.phoneshop.data.*
import java.text.SimpleDateFormat
import java.util.*

private val ink = Color(0xFF162C31)
private val lime = Color(0xFFB9F774)
private val paper = Color(0xFFF4F6F5)
private val muted = Color(0xFF536568)
private val radius = RoundedCornerShape(20.dp)
private fun price(cents: Long) = "$" + String.format(Locale.US, "%,.2f", cents / 100.0)
private val tabs = listOf(
    Triple("catalog", "Каталог", Icons.Outlined.GridView),
    Triple("cart", "Корзина", Icons.Outlined.ShoppingBag),
    Triple("orders", "Заказы", Icons.AutoMirrored.Outlined.ReceiptLong)
)

@Composable
fun Shop(vm: ShopViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: "catalog"
    val cart by vm.cart.collectAsStateWithLifecycle()
    val notice by vm.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(notice) {
        notice?.let { snackbar.showSnackbar(it); vm.message.value = null }
    }
    fun go(path: String) {
        nav.navigate(path) {
            popUpTo("catalog") { saveState = false }
            launchSingleTop = true
        }
    }
    MaterialTheme(colorScheme = lightColorScheme(
        primary = ink, onPrimary = Color.White, secondaryContainer = lime,
        onSecondaryContainer = ink, background = paper, surface = Color.White,
        onSurface = ink, onBackground = ink, surfaceTint = Color.Transparent
    )) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = paper),
                    navigationIcon = {
                        if (route.startsWith("phone/")) IconButton({ nav.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (route == "catalog") {
                                Image(painterResource(R.drawable.shop), null, Modifier.size(32.dp))
                                Spacer(Modifier.width(10.dp))
                            }
                            Text(when(route) {
                                "catalog" -> "PhoneShop"
                                "cart" -> "Корзина"
                                "orders" -> "Мои заказы"
                                else -> "Смартфон"
                            }, fontWeight = FontWeight.Bold)
                        }
                    },
                    actions = {
                        if (route == "catalog") IconButton(vm::refresh) {
                            Icon(Icons.Outlined.Refresh, "Обновить")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    tabs.forEach { (path, label, icon) ->
                        NavigationBarItem(selected = route == path, onClick = { go(path) },
                            icon = {
                                BadgedBox(badge = {
                                    if (path == "cart" && cart.count > 0) Badge { Text(cart.count.toString()) }
                                }) { Icon(icon, null) }
                            }, label = { Text(label) })
                    }
                }
            }
        ) { padding ->
            NavHost(nav, "catalog", Modifier.padding(padding)) {
                composable("catalog") {
                    val state by vm.catalog.collectAsStateWithLifecycle()
                    Catalog(state, vm) { nav.navigate("phone/$it") }
                }
                composable("phone/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) {
                    val id = requireNotNull(it.arguments).getInt("id")
                    val flow = remember(id) { vm.detail(id) }
                    val state by flow.collectAsStateWithLifecycle(DetailUiState(null, true))
                    Details(state, vm) { go("cart") }
                }
                composable("cart") { Cart(cart, vm) { go("catalog") } }
                composable("orders") {
                    val state by vm.history.collectAsStateWithLifecycle()
                    Orders(state) { go("catalog") }
                }
            }
        }
    }
}

@Composable
private fun Empty(title: String, action: String, click: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        Text(title, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(16.dp))
        Button(click) { Text(action) }
    }
}

@Composable
private fun Catalog(state: CatalogUiState, vm: ShopViewModel, open: (Int) -> Unit) {
    val grid = rememberLazyGridState()
    Column(Modifier.padding(horizontal = 16.dp)) {
        OutlinedTextField(state.query, vm::search, Modifier.fillMaxWidth(), singleLine = true,
            shape = radius, placeholder = { Text("Поиск по модели или бренду") },
            leadingIcon = { Icon(Icons.Outlined.Search, null) },
            trailingIcon = {
                if (state.query.isNotEmpty()) IconButton({ vm.search("") }) {
                    Icon(Icons.Outlined.Close, "Очистить")
                }
            }, colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color(0xFFD4DDDA),
                unfocusedContainerColor = Color.White, focusedContainerColor = Color.White))
        if (state.hasCache) LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp)) {
            items(listOf("") + state.brands) { brand ->
                FilterChip(state.brand == brand, { vm.filter(brand) },
                    label = { Text(brand.ifEmpty { "Все" }) }, shape = RoundedCornerShape(24.dp))
            }
        }
        when (val sync = state.sync) {
            Sync.Loading -> LinearProgressIndicator(Modifier.fillMaxWidth())
            is Sync.Failure -> Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(sync.message + if (state.hasCache) ". Показаны сохранённые данные" else "",
                    Modifier.weight(1f), color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                TextButton(vm::refresh) { Text("Повторить") }
            }
            Sync.Ready -> Unit
        }
        if (state.hasCache && state.rows.isEmpty()) {
            Empty("Ничего не найдено", "Сбросить фильтры") { vm.search(""); vm.filter("") }
        } else if (state.hasCache) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 12.dp)) {
                Text("Смартфоны", fontWeight = FontWeight.Bold, fontSize = 24.sp)
                Spacer(Modifier.width(10.dp))
                Text(state.rows.size.toString(), color = muted)
            }
            LazyVerticalGrid(GridCells.Adaptive(154.dp), state = grid,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)) {
                items(state.rows, key = { it.phone.id }) { row ->
                    val phone = row.phone
                    Surface(onClick = { open(phone.id) }, shape = radius) {
                        Column(Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(phone.brand, color = muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                Icon(Icons.Outlined.Star, null, Modifier.size(15.dp), tint = Color(0xFFCB8200))
                                Text(" ${phone.rating}", fontSize = 12.sp)
                            }
                            Photo(phone, 135)
                            Text(phone.title, fontWeight = FontWeight.SemiBold, minLines = 2,
                                maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 19.sp)
                            Text(price(phone.cents), fontWeight = FontWeight.Bold, fontSize = 19.sp)
                            Spacer(Modifier.height(8.dp))
                            Buy(row, vm)
                        }
                    }
                }
            }
        }
    }
}

private val previews = mapOf(
    "https://cdn.dummyjson.com/product-images/smartphones/iphone-5s/thumbnail.webp" to R.drawable.phone_121,
    "https://cdn.dummyjson.com/product-images/smartphones/iphone-6/thumbnail.webp" to R.drawable.phone_122,
    "https://cdn.dummyjson.com/product-images/smartphones/iphone-13-pro/thumbnail.webp" to R.drawable.phone_123,
    "https://cdn.dummyjson.com/product-images/smartphones/iphone-x/thumbnail.webp" to R.drawable.phone_124,
    "https://cdn.dummyjson.com/product-images/smartphones/oppo-a57/thumbnail.webp" to R.drawable.phone_125,
    "https://cdn.dummyjson.com/product-images/smartphones/oppo-f19-pro-plus/thumbnail.webp" to R.drawable.phone_126,
    "https://cdn.dummyjson.com/product-images/smartphones/oppo-k1/thumbnail.webp" to R.drawable.phone_127,
    "https://cdn.dummyjson.com/product-images/smartphones/realme-c35/thumbnail.webp" to R.drawable.phone_128,
    "https://cdn.dummyjson.com/product-images/smartphones/realme-x/thumbnail.webp" to R.drawable.phone_129,
    "https://cdn.dummyjson.com/product-images/smartphones/realme-xt/thumbnail.webp" to R.drawable.phone_130,
    "https://cdn.dummyjson.com/product-images/smartphones/samsung-galaxy-s7/thumbnail.webp" to R.drawable.phone_131,
    "https://cdn.dummyjson.com/product-images/smartphones/samsung-galaxy-s8/thumbnail.webp" to R.drawable.phone_132,
    "https://cdn.dummyjson.com/product-images/smartphones/samsung-galaxy-s10/thumbnail.webp" to R.drawable.phone_133,
    "https://cdn.dummyjson.com/product-images/smartphones/vivo-s1/thumbnail.webp" to R.drawable.phone_134,
    "https://cdn.dummyjson.com/product-images/smartphones/vivo-v9/thumbnail.webp" to R.drawable.phone_135,
    "https://cdn.dummyjson.com/product-images/smartphones/vivo-x21/thumbnail.webp" to R.drawable.phone_136,
)

@Composable
private fun Photo(phone: Phone, height: Int) {
    val preview = painterResource(previews[phone.thumbnail] ?: R.drawable.shop)
    AsyncImage(phone.thumbnail, null, Modifier.fillMaxWidth().height(height.dp).padding(6.dp),
        placeholder = preview, error = preview)
}

@Composable
private fun Buy(row: Line, vm: ShopViewModel) {
    val p = row.phone
    if (row.quantity == 0) {
        Button({ vm.change(p.id, 1) }, Modifier.fillMaxWidth(), enabled = p.stock > 0,
            colors = ButtonDefaults.buttonColors(containerColor = lime, contentColor = ink),
            contentPadding = PaddingValues(horizontal = 4.dp)) {
            Text(if (p.stock > 0) "В корзину" else "Нет в наличии", fontWeight = FontWeight.Bold)
        }
    } else Row(Modifier.fillMaxWidth().background(paper, radius),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        IconButton({ vm.change(p.id, -1) }) {
            Icon(if (row.quantity == 1) Icons.Outlined.Delete else Icons.Outlined.Remove, "Уменьшить количество")
        }
        Text(row.quantity.toString(), fontWeight = FontWeight.Bold)
        IconButton({ vm.change(p.id, 1) }, enabled = row.quantity < p.stock) {
            Icon(Icons.Outlined.Add, "Добавить ещё")
        }
    }
}

@Composable
private fun Details(state: DetailUiState, vm: ShopViewModel, cart: () -> Unit) {
    val row = state.line
    if (row == null) {
        if (state.loading) LinearProgressIndicator() else Text("Товар недоступен")
        return
    }
    val p = row.phone
    Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = radius) { Photo(p, 245) }
        Text("${p.brand}   •   ★ ${p.rating}   •   Остаток: ${p.stock} шт.", color = muted)
        Text(p.title, fontWeight = FontWeight.Bold, fontSize = 26.sp)
        Text(price(p.cents), fontWeight = FontWeight.Bold, fontSize = 24.sp)
        Buy(row, vm)
        if (row.quantity > 0) Button(cart, Modifier.fillMaxWidth()) { Text("Перейти в корзину") }
        Text("Описание", fontWeight = FontWeight.Bold)
        Text(p.description, color = muted)
    }
}

@Composable
private fun Cart(state: CartUiState, vm: ShopViewModel, catalog: () -> Unit) {
    var confirm by rememberSaveable { mutableStateOf(false) }
    if (state.lines.isEmpty()) {
        Empty("Корзина пуста", "К смартфонам", catalog)
        return
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(state.lines, key = { it.phone.id }) { row ->
            Surface(shape = radius) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(100.dp)) { Photo(row.phone, 110) }
                    Column(Modifier.weight(1f)) {
                        Text(row.phone.title, fontWeight = FontWeight.Bold)
                        Text(price(row.phone.cents * row.quantity))
                        if (row.quantity > row.phone.stock) Text("Доступно: ${row.phone.stock}", color = Color.Red)
                        Buy(row, vm)
                    }
                }
            }
        }
        item {
            Text("Итого   ${price(state.total)}", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Учебный заказ без оплаты и доставки", color = muted)
            Button({ confirm = true }, Modifier.fillMaxWidth(), enabled = state.valid && !state.busy) {
                Text("Оформить заказ")
            }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false },
        title = { Text("Подтвердить заказ?") },
        text = { Text("Количество: ${state.count}\nСумма: ${price(state.total)}\nЗаказ сохранится на устройстве.") },
        confirmButton = { TextButton({ confirm = false; vm.checkout(state.lines) }, enabled = state.valid) { Text("Подтвердить") } },
        dismissButton = { TextButton({ confirm = false }) { Text("Отмена") } })
}

@Composable
private fun Orders(state: HistoryUiState, catalog: () -> Unit) {
    if (state.loading) LinearProgressIndicator()
    else if (state.orders.isEmpty()) Empty("Заказов пока нет", "К смартфонам", catalog)
    else LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(state.orders, key = { it.id }) { order ->
            Surface(shape = radius, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Заказ №${order.id}", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale.getDefault()).format(Date(order.created)), color = muted)
                    Text(order.items)
                    HorizontalDivider()
                    Text(price(order.total), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
