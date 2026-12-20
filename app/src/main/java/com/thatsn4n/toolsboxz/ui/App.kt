package com.thatsn4n.toolsboxz.ui
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.*
import com.thatsn4n.toolsboxz.R
import com.thatsn4n.toolsboxz.model.*
import com.thatsn4n.toolsboxz.ui.components.*
import com.thatsn4n.toolsboxz.viewmodel.MainViewModel

@Composable fun App(vm: MainViewModel) {
    val s by vm.settings.collectAsStateWithLifecycle(); val msg by vm.message.collectAsStateWithLifecycle(); val busy by vm.busy.collectAsStateWithLifecycle()
    val en = s.language == "en"; val nav = rememberNavController(); val entry by nav.currentBackStackEntryAsState(); val route = entry?.destination?.route ?: "home"
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(msg) { if(msg.isNotEmpty()) { snackbar.showSnackbar(msg); vm.clearMessage() } }
    val tabs = listOf(Triple("home", if(en) "Home" else "Beranda", Icons.Default.Home), Triple("tools", "Tools", Icons.Default.Apps), Triple("favorites", if(en) "Favorites" else "Favorit", Icons.Default.Favorite), Triple("settings", if(en) "Settings" else "Pengaturan", Icons.Default.Settings))
    fun go(r: String) { nav.navigate(r) { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } }
    Scaffold(bottomBar={ NavigationBar { tabs.forEach { (r, label, icon) -> NavigationBarItem(selected=route==r, onClick={ go(r) }, icon={ Icon(icon,null) }, label={ Text(label) }) } } }, snackbarHost={ SnackbarHost(snackbar) }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            NavHost(navController=nav, startDestination="home") {
                composable("home") { CatalogPage(s, vm, home=true, favorites=false, open={ nav.navigate("detail/$it") }, goTools={ go("tools") }, goSettings={ go("settings") }) }
                composable("tools") { CatalogPage(s, vm, home=false, favorites=false, open={ nav.navigate("detail/$it") }, goTools={}, goSettings={ go("settings") }) }
                composable("favorites") { CatalogPage(s, vm, home=false, favorites=true, open={ nav.navigate("detail/$it") }, goTools={ go("tools") }, goSettings={ go("settings") }) }
                composable("settings") { SettingsPage(s, vm) }
                composable("detail/{id}") { back ->
                    val t = Catalog.all.find { it.id == back.arguments?.getString("id") }
                    if(t != null && CoreTools.supports(t.id)) CoreTools.Screen(t, vm, en) { nav.popBackStack() }
                    else if(t != null) Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement=Arrangement.spacedBy(16.dp)) {
                        TextButton(onClick={ nav.popBackStack() }) { Icon(Icons.Default.ArrowBack,null); Text(if(en) "Back" else "Kembali") }
                        Icon(categoryIcon(t.category),null,Modifier.size(48.dp), tint=MaterialTheme.colorScheme.primary)
                        Text(t.name(en), style=MaterialTheme.typography.headlineMedium)
                        Text(if(en) "Planned for a later stage. This tool is not available yet." else "Direncanakan untuk tahap berikutnya. Alat ini belum tersedia.")
                        Button(onClick={ vm.favorite(t.id) }) { Icon(Icons.Default.Favorite,null); Text(if(t.id in s.favorites) (if(en) "Remove favorite" else "Hapus favorit") else (if(en) "Add favorite" else "Tambah favorit")) }
                    }
                }
            }
            if(busy) CircularProgressIndicator(Modifier.align(Alignment.Center))
        }
    }
}
@Composable private fun CatalogPage(s: Settings, vm: MainViewModel, home: Boolean, favorites: Boolean, open: (String)->Unit, goTools: ()->Unit, goSettings: ()->Unit) {
    val en=s.language=="en"; var query by remember { mutableStateOf("") }; var category by remember { mutableStateOf("All") }
    val cats=Catalog.all.map { it.category }.distinct()
    val filtered=Catalog.all.filter { (!favorites || it.id in s.favorites) && (category=="All" || it.category==category) && (it.name(en).contains(query,true) || it.category.contains(query,true)) }
    fun show(id: String) { vm.visit(id); open(id) }
    LazyVerticalGrid(columns=GridCells.Fixed(3), modifier=Modifier.fillMaxSize(), contentPadding=PaddingValues(16.dp), horizontalArrangement=Arrangement.spacedBy(10.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
        item(span={ GridItemSpan(maxLineSpan) }) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                if(home) { Icon(painterResource(R.drawable.logo),null,Modifier.size(64.dp)); Column(Modifier.weight(1f)) { Text("N4N ToolsBoxz",style=MaterialTheme.typography.headlineSmall); Text("All-in-One Offline Utilities",style=MaterialTheme.typography.bodySmall) }; IconButton(onClick=goSettings) { Icon(Icons.Default.Settings, if(en) "Settings" else "Pengaturan") } }
                else Text(if(favorites) (if(en) "Favorites" else "Favorit") else "Tools",style=MaterialTheme.typography.headlineMedium)
            }
        }
        item(span={ GridItemSpan(maxLineSpan) }) { OutlinedTextField(value=query,onValueChange={query=it}, modifier=Modifier.fillMaxWidth(), singleLine=true, leadingIcon={Icon(Icons.Default.Search,null)}, trailingIcon={ if(query.isNotEmpty()) IconButton(onClick={query=""}) { Icon(Icons.Default.Clear,null) } }, placeholder={Text(if(en) "Search tools" else "Cari fitur")}, shape=RoundedCornerShape(20.dp)) }
        if(home && query.isEmpty()) {
            item(span={ GridItemSpan(maxLineSpan) }) { Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primaryContainer), shape=RoundedCornerShape(22.dp), modifier=Modifier.fillMaxWidth().clickable { goTools() }) { Column(Modifier.padding(20.dp)) { Text(if(en) "Explore tools" else "Jelajahi Tools",style=MaterialTheme.typography.titleLarge); Text(if(en) "Offline utility catalog" else "Katalog utilitas offline") } } }
            item(span={ GridItemSpan(maxLineSpan) }) { Text(if(en) "Popular tools" else "Tools populer",style=MaterialTheme.typography.titleLarge) }
            items(listOf("Daily-0","QR-0","Image-0").mapNotNull { id -> Catalog.all.find { it.id==id } }) { t -> ToolCard(t,en) { show(t.id) } }
            val recent= s.recent.mapNotNull { id -> Catalog.all.find { it.id==id } }
            if(recent.isNotEmpty()) { item(span={ GridItemSpan(maxLineSpan) }) { Text(if(en) "Recently used" else "Terakhir dibuka",style=MaterialTheme.typography.titleLarge) }; items(recent) { t -> ToolCard(t,en) { show(t.id) } } }
            val fav=Catalog.all.filter { it.id in s.favorites }
            if(fav.isNotEmpty()) { item(span={ GridItemSpan(maxLineSpan) }) { Text(if(en) "Favorite tools" else "Tools favorit",style=MaterialTheme.typography.titleLarge) }; items(fav) { t -> ToolCard(t,en) { show(t.id) } } }
        }
        if(!favorites) item(span={ GridItemSpan(maxLineSpan) }) { Column { Text(if(en) "Categories" else "Kategori",style=MaterialTheme.typography.titleLarge); Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)) { (listOf("All")+cats).forEach { c -> FilterChip(selected=category==c,onClick={category=c},label={Text(c)}) } } } }
        if(filtered.isEmpty()) item(span={ GridItemSpan(maxLineSpan) }) { Text(if(en) "No tools found" else "Tidak ada tools") }
        items(filtered) { t -> ToolCard(t,en) { show(t.id) } }
    }
}
@Composable private fun SettingsPage(s: Settings, vm: MainViewModel) {
    val en=s.language=="en"; var confirm by remember { mutableStateOf<android.net.Uri?>(null) }
    val save=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { if(it!=null) vm.backup(it) }
    val load=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { if(it!=null) confirm=it }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Text(if(en) "Settings" else "Pengaturan",style=MaterialTheme.typography.headlineMedium)
        Text(if(en) "Appearance" else "Tampilan",style=MaterialTheme.typography.titleLarge)
        ChoiceRow(listOf("system","dark","light"),s.mode,{ when(it) { "system" -> "System"; "dark" -> "Dark"; else -> "Light" } },vm::mode)
        Text(if(en) "Language" else "Bahasa",style=MaterialTheme.typography.titleLarge)
        ChoiceRow(listOf("id","en"),s.language,{if(it=="id") "Indonesia" else "English"},vm::language)
        Text(if(en) "Accent" else "Warna aksen",style=MaterialTheme.typography.titleLarge)
        ChoiceRow(listOf("blue","purple","teal"),s.accent,{it},vm::accent)
        HorizontalDivider()
        Button(onClick={save.launch("n4n-settings.json")}) { Text(if(en) "Local backup" else "Backup lokal") }
        OutlinedButton(onClick={load.launch(arrayOf("application/json","text/plain"))}) { Text(if(en) "Restore backup" else "Restore backup") }
        HorizontalDivider()
        Text("N4N ToolsBoxz",style=MaterialTheme.typography.titleLarge); Text("Version 1.0.0\nDeveloper: Thats N4N\nAll-in-One Offline Utilities")
    }
    confirm?.let { uri -> AlertDialog(onDismissRequest={confirm=null},title={Text(if(en) "Restore settings?" else "Pulihkan pengaturan?")},text={Text(if(en) "Current settings and favorites will be replaced." else "Pengaturan dan favorit saat ini akan diganti.")},confirmButton={TextButton(onClick={confirm=null; vm.restore(uri)}) {Text(if(en) "Restore" else "Pulihkan")}},dismissButton={TextButton(onClick={confirm=null}) {Text(if(en) "Cancel" else "Batal")}}) }
}
@Composable private fun ChoiceRow(values: List<String>, selected: String, label: (String)->String, change: (String)->Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) { values.forEach { FilterChip(selected=it==selected,onClick={change(it)},label={Text(label(it))}) } }
}
