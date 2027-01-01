package com.example.spider_fin

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.spider_fin.data.repository.SpiderFinApp
import com.example.spider_fin.ui.navigation.SpiderFinRoot
import com.example.spider_fin.ui.theme.SpiderFinTheme
import com.example.spider_fin.ui.viewmodel.DashboardViewModel
import com.example.spider_fin.ui.viewmodel.WebBotViewModel
import com.example.spider_fin.util.Formatters

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as SpiderFinApp

        setContent {
            val dashVm: DashboardViewModel = viewModel(
                factory = DashboardViewModel.Factory(app.repository, app.prefs)
            )
            val botVm: WebBotViewModel = viewModel(
                factory = WebBotViewModel.Factory(app.repository)
            )
            val uiState by dashVm.uiState.collectAsState()

            SpiderFinTheme(amoledStealth = uiState.amoledStealth) {
                SpiderFinRoot(
                    dashboardVm = dashVm,
                    webBotVm = botVm,
                    onExportCsv = { txs ->
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/csv"
                            putExtra(Intent.EXTRA_SUBJECT, "Spider-Fin Ledger Export")
                            putExtra(Intent.EXTRA_TEXT, Formatters.toCsv(txs))
                        }
                        startActivity(Intent.createChooser(shareIntent, "Export CSV"))
                    }
                )
            }
        }
    }
}
