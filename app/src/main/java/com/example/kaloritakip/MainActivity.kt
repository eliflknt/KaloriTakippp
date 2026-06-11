package com.example.kaloritakip

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    UgulamaNavigasyon()
                }
            }
        }
    }
}

@Composable
fun UgulamaNavigasyon() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val veritabani = remember { KaloriVeritabani.getDatabase(context) }
    val kaloriDao = veritabani.kaloriDao()

    NavHost(navController = navController, startDestination = "ana_ekran") {
        composable("ana_ekran") { AnaEkran(navController, kaloriDao) }
        composable("ekleme_ekrani") { EklemeEkrani(navController, kaloriDao) }
        composable("profil_ekrani") { ProfilEkrani(navController) }
    }
}

@Composable
fun AnaEkran(navController: NavController, kaloriDao: KaloriDao) {
    val kaloriListesi by kaloriDao.tumKalorileriGetir().collectAsState(initial = emptyList())
    val toplamKalori = kaloriListesi.sumOf { it.miktar }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Kalori Takip Uygulaması", fontSize = 24.sp, modifier = Modifier.padding(bottom = 16.dp))

        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "Bugün Alınan Toplam Kalori", fontSize = 16.sp)
                Text(text = "$toplamKalori kcal", fontSize = 28.sp, color = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Günün Öğünleri", fontSize = 18.sp, modifier = Modifier.align(Alignment.Start))

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(kaloriListesi) { kalori ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = kalori.yiyecekAdi, fontSize = 16.sp)
                    Text(text = "${kalori.miktar} kcal", fontSize = 16.sp)
                }
                HorizontalDivider()
            }
        }

        Button(
            onClick = { navController.navigate("ekleme_ekrani") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        ) {
            Text(text = "Kalori Ekle")
        }

        Button(
            onClick = { navController.navigate("profil_ekrani") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        ) {
            Text(text = "Profilime Git")
        }
    }
}

@Composable
fun EklemeEkrani(navController: NavController, kaloriDao: KaloriDao) {
    var yiyecekAdi by remember { mutableStateOf("") }
    var kaloriMiktari by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Yeni Öğün Ekle", fontSize = 22.sp, modifier = Modifier.padding(bottom = 16.dp))

        OutlinedTextField(
            value = yiyecekAdi,
            onValueChange = { yiyecekAdi = it },
            label = { Text("Yiyecek Adı") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = kaloriMiktari,
            onValueChange = { kaloriMiktari = it },
            label = { Text("Kalori (kcal)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val miktar = kaloriMiktari.toIntOrNull() ?: 0
                if (yiyecekAdi.isNotEmpty() && miktar > 0) {
                    coroutineScope.launch {
                        kaloriDao.kaloriEkle(Kalori(yiyecekAdi = yiyecekAdi, miktar = miktar))
                        navController.popBackStack()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Veritabanına Kaydet")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "İptal Et / Geri Dön")
        }
    }
}

@Composable
fun ProfilEkrani(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Profil Bilgileri", fontSize = 22.sp, modifier = Modifier.padding(bottom = 16.dp))
        Text(text = "Hedef: Sağlıklı Yaşam ve Kilo Yönetimi", fontSize = 16.sp)
        Text(text = "Durum: Aktif Takip Yapılıyor", fontSize = 16.sp, color = MaterialTheme.colorScheme.secondary)

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Ana Sayfaya Dön")
        }
    }
}