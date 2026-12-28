package com.tiketku.app.navigation

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tiketku.app.Graph
import com.tiketku.app.data.model.User
import com.tiketku.app.ui.components.*
import com.tiketku.app.ui.screens.*
import com.tiketku.app.ui.theme.LocalNeu
import com.tiketku.app.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

/** Daftar route. Seluruh perpindahan layar memakai Navigation Compose (REQ-NAV-1). */
object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val RESULTS = "results?asal={asal}&tujuan={tujuan}&tanggal={tanggal}&jenis={jenis}&min={min}&max={max}"
    const val DETAIL = "detail/{id}"
    const val BOOKING = "booking/{id}"
    const val ORDER = "order/{id}"
    const val HISTORY = "history"
    const val FILES = "files"
    const val FILE_VIEW = "fileview/{name}"
    const val PROFILE = "profile"
    const val A_DASH = "a_dash"
    const val A_RUTE = "a_rute"
    const val RUTE_DETAIL = "rute/{id}"
    const val A_JADWAL = "a_jadwal"
    const val A_USER = "a_user"

    private fun e(s: String) = Uri.encode(s)
    fun results(asal: String, tujuan: String, tanggal: String, jenis: String, min: String, max: String) =
        "results?asal=${e(asal)}&tujuan=${e(tujuan)}&tanggal=${e(tanggal)}&jenis=${e(jenis)}&min=${e(min)}&max=${e(max)}"
    fun detail(id: Int) = "detail/$id"
    fun ruteDetail(id: Int) = "rute/$id"
    fun booking(id: Int) = "booking/$id"
    fun order(id: Int) = "order/$id"
    fun fileView(name: String) = "fileview/${e(name)}"

    fun homeOf(user: User) = if (user.isAdmin) A_DASH else HOME
}

private fun NavController.resetTo(route: String) = navigate(route) { popUpTo(graph.id) { inclusive = true } }

private val tabRoutes = listOf(
    Routes.HOME, Routes.HISTORY, Routes.FILES, Routes.PROFILE,
    Routes.A_DASH, Routes.A_RUTE, Routes.A_JADWAL, Routes.A_USER,
)

/** Kembali ke Login dan buang state layar tab yang tersimpan, agar data akun lama tidak terbawa ke akun baru. */
private fun NavController.logoutTo(route: String) {
    resetTo(route)
    tabRoutes.forEach { clearBackStack(it) }
}

private fun NavController.openTab(route: String, root: String) = navigate(route) {
    popUpTo(root) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

private val userTabs = listOf(
    NavItem(Routes.HOME, "Beranda", Icons.Rounded.Home),
    NavItem(Routes.HISTORY, "Riwayat", Icons.Rounded.History),
    NavItem(Routes.FILES, "Tiket", Icons.Rounded.Description),
    NavItem(Routes.PROFILE, "Profil", Icons.Rounded.Person),
)
private val adminTabs = listOf(
    NavItem(Routes.A_DASH, "Dashboard", Icons.Rounded.GridView),
    NavItem(Routes.A_RUTE, "Rute", Icons.Rounded.AltRoute),
    NavItem(Routes.A_JADWAL, "Jadwal", Icons.Rounded.CalendarMonth),
    NavItem(Routes.A_USER, "Pengguna", Icons.Rounded.Group),
    NavItem(Routes.HISTORY, "Pesanan", Icons.Rounded.ConfirmationNumber),
)

@Composable
fun AppNav() {
    val auth: AuthViewModel = viewModel()
    val user by auth.user.collectAsState()
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val toast: (String) -> Unit = remember { { m -> scope.launch { snack.currentSnackbarData?.dismiss(); snack.showSnackbar(m) } } }

    // REQ-NAV-4: Refresh Token tidak valid -> kembali ke Login
    LaunchedEffect(Unit) {
        Graph.sessionExpired.collect { auth.onSessionExpired(); nav.logoutTo(Routes.LOGIN) }
    }

    val tabs = user?.let { if (it.isAdmin) adminTabs else userTabs }.orEmpty()
    val c = LocalNeu.current
    val context = LocalContext.current
    var showExitDialog by remember { mutableStateOf(false) }

    if (route == Routes.HOME || route == Routes.A_DASH) {
        BackHandler { showExitDialog = true }
    }

    CompositionLocalProvider(LocalToast provides toast) {
        CollectMessages(auth.message)
        if (showExitDialog) {
            ConfirmDialog(
                title = "Keluar aplikasi?",
                text = "Apakah Anda yakin ingin menutup aplikasi TiketKu?",
                confirmText = "Keluar",
                onConfirm = { (context as? Activity)?.finish() },
                onDismiss = { showExitDialog = false },
            )
        }
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snack) },
            bottomBar = {
                val u = user
                if (u != null && tabs.any { it.route == route }) {
                    NeuBottomBar(tabs, route) { nav.openTab(it.route, Routes.homeOf(u)) }
                }
            },
        ) { inner ->
            NavHost(nav, startDestination = Routes.SPLASH, modifier = Modifier.padding(inner)) {
                composable(Routes.SPLASH) {
                    SplashScreen(user) { u -> nav.resetTo(if (u == null) Routes.LOGIN else Routes.homeOf(u)) }
                }
                composable(Routes.LOGIN) {
                    LoginScreen(auth, onLoggedIn = { nav.resetTo(Routes.homeOf(it)) }, onRegister = { nav.navigate(Routes.REGISTER) })
                }
                composable(Routes.REGISTER) {
                    RegisterScreen(auth, onBack = { nav.popBackStack() }, onRegistered = { nav.popBackStack() })
                }

                // ---------- User ----------
                composable(Routes.HOME) {
                    user?.let { u ->
                        HomeScreen(u, onSearch = { a, t, d, j, mn, mx -> nav.navigate(Routes.results(a, t, d, j, mn, mx)) },
                            onProfile = { nav.openTab(Routes.PROFILE, Routes.HOME) })
                    }
                }
                composable(
                    Routes.RESULTS,
                    arguments = listOf("asal", "tujuan", "tanggal", "jenis", "min", "max").map {
                        navArgument(it) { type = NavType.StringType; defaultValue = "" }
                    },
                ) { e ->
                    fun arg(k: String) = e.arguments?.getString(k).orEmpty()
                    ResultsScreen(arg("asal"), arg("tujuan"), arg("tanggal"), arg("jenis"), arg("min"), arg("max"),
                        onBack = { nav.popBackStack() }, onDetail = { nav.navigate(Routes.detail(it)) })
                }
                composable(Routes.DETAIL, listOf(navArgument("id") { type = NavType.IntType })) { e ->
                    DetailJadwalScreen(e.arguments!!.getInt("id"), { nav.popBackStack() }) { nav.navigate(Routes.booking(it)) }
                }
                composable(Routes.BOOKING, listOf(navArgument("id") { type = NavType.IntType })) { e ->
                    BookingScreen(e.arguments!!.getInt("id"), user?.nama.orEmpty(), { nav.popBackStack() }) { orderId ->
                        // Setelah memesan, kembali ke Beranda sebagai dasar back stack lalu buka detail pesanan
                        nav.navigate(Routes.order(orderId)) { popUpTo(Routes.HOME) }
                    }
                }
                composable(Routes.ORDER, listOf(navArgument("id") { type = NavType.IntType })) { e ->
                    OrderScreen(e.arguments!!.getInt("id"), user?.isAdmin == true) { nav.popBackStack() }
                }
                composable(Routes.HISTORY) {
                    HistoryScreen(user?.isAdmin == true) { nav.navigate(Routes.order(it)) }
                }
                composable(Routes.FILES) { FilesScreen { nav.navigate(Routes.fileView(it)) } }
                composable(Routes.FILE_VIEW, listOf(navArgument("name") { type = NavType.StringType })) { e ->
                    FileViewScreen(e.arguments?.getString("name").orEmpty()) { nav.popBackStack() }
                }
                composable(Routes.PROFILE) {
                    ProfileScreen(auth, onBack = if (user?.isAdmin == true) ({ nav.popBackStack() }) else null,
                        onLoggedOut = { nav.logoutTo(Routes.LOGIN) })
                }

                // ---------- Admin (REQ-ROLE-2) ----------
                composable(Routes.A_DASH) { user?.let { AdminDashboardScreen(it) { nav.navigate(Routes.PROFILE) } } }
                composable(Routes.A_RUTE) { RuteAdminScreen(onDetail = { nav.navigate(Routes.ruteDetail(it)) }) }
                composable(Routes.RUTE_DETAIL, listOf(navArgument("id") { type = NavType.IntType })) { e ->
                    RuteDetailScreen(e.arguments!!.getInt("id")) { nav.popBackStack() }
                }
                composable(Routes.A_JADWAL) { JadwalAdminScreen() }
                composable(Routes.A_USER) { UserAdminScreen(user?.id ?: -1) }
            }
        }
    }
}
