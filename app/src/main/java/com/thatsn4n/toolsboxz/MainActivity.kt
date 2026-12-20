package com.thatsn4n.toolsboxz
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import com.thatsn4n.toolsboxz.ui.App
import com.thatsn4n.toolsboxz.ui.theme.ToolsTheme
import com.thatsn4n.toolsboxz.viewmodel.MainViewModel
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent { val vm: MainViewModel = viewModel(); val settings by vm.settings.collectAsStateWithLifecycle(); ToolsTheme(settings) { App(vm) } }
    }
}
