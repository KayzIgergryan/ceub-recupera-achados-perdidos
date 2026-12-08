package br.edu.ceub.recupera

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File
import java.io.IOException

// Componente: Kauã Igergryan Machado de Sousa
// Camera + Google ML Kit (Text Recognition On-device). O usuario revisa o texto e envia ao cadastro.
class ScannerActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TemaRecupera {
                val contexto = LocalContext.current

                var caminhoPendente by rememberSaveable { mutableStateOf<String?>(null) }
                var foto by remember { mutableStateOf<Bitmap?>(null) }
                var textoLido by rememberSaveable { mutableStateOf("") }
                var titulo by rememberSaveable { mutableStateOf("") }
                var processando by remember { mutableStateOf(false) }
                var aviso by remember { mutableStateOf<Aviso?>(null) }
                var tentouEnviar by rememberSaveable { mutableStateOf(false) }

                // reconhecedor de texto do ML Kit: o modelo vem dentro do app, sem internet
                val reconhecedor = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
                DisposableEffect(reconhecedor) { onDispose { reconhecedor.close() } }

                // linhas do texto lido viram sugestoes de nome para o objeto
                val sugestoes = textoLido.lines().map { it.trim() }.filter { it.length >= 3 }.distinct().take(8)

                // abre o app de camera gravando a foto no arquivo criado abaixo
                val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { tirouFoto ->
                    val caminho = caminhoPendente
                    if (!tirouFoto || caminho == null) {
                        aviso = Aviso("Nenhuma foto foi capturada.", false)
                    } else {
                        val imagem = carregarBitmap(caminho)
                        if (imagem == null) {
                            aviso = Aviso("Não foi possível abrir a foto tirada.", false)
                        } else {
                            foto = imagem
                            processando = true
                            aviso = null
                            // ML Kit processa a imagem localmente e devolve blocos/linhas de texto
                            reconhecedor.process(InputImage.fromBitmap(imagem, 0))
                                .addOnSuccessListener { resultado ->
                                    processando = false
                                    val lido = resultado.text.trim()
                                    if (lido.isBlank()) {
                                        textoLido = ""
                                        aviso = Aviso("Nenhum texto foi encontrado. Aproxime a câmera da etiqueta e tente de novo.", false)
                                    } else {
                                        textoLido = lido
                                        if (titulo.isBlank()) {
                                            titulo = lido.lines().map { it.trim() }.firstOrNull { it.length >= 3 }.orEmpty().take(60)
                                        }
                                        aviso = Aviso("Texto reconhecido! Revise e corrija antes de enviar.", true)
                                    }
                                }
                                .addOnFailureListener {
                                    processando = false
                                    aviso = Aviso("Falha ao reconhecer o texto. Tente novamente.", false)
                                }
                        }
                    }
                }

                TelaBase("Ler etiqueta", "Reconhecimento de texto no aparelho", aoVoltar = { finish() }) {

                    Surface(shape = RoundedCornerShape(12.dp), color = RoxoSuave, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "1. Fotografe a etiqueta  •  2. Revise o texto  •  3. Envie para o cadastro.\n" +
                                "O processamento é On-device: a foto não sai do aparelho.",
                            color = Roxo,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    // Componente: Kauã Igergryan Machado de Sousa
                    BotaoPrimario("Fotografar etiqueta", icone = Icons.Default.CameraAlt, habilitado = !processando) {
                        try {
                            // arquivo temporario privado onde a camera grava a foto
                            val pasta = File(contexto.cacheDir, "capturas").apply { mkdirs() }
                            val arquivo = File.createTempFile("etiqueta_", ".jpg", pasta)
                            caminhoPendente = arquivo.absolutePath
                            val uri = FileProvider.getUriForFile(contexto, "${contexto.packageName}.fileprovider", arquivo)
                            camera.launch(uri)
                        } catch (e: ActivityNotFoundException) {
                            aviso = Aviso("Nenhum aplicativo de câmera encontrado neste aparelho.", false)
                        } catch (e: IOException) {
                            aviso = Aviso("Não foi possível preparar o arquivo da foto.", false)
                        }
                    }

                    // Componente: Kauã Igergryan Machado de Sousa (foto capturada)
                    foto?.let { bitmap ->
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Foto da etiqueta",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp).clip(RoundedCornerShape(12.dp))
                        )
                    }

                    if (processando) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CircularProgressIndicator(Modifier.size(22.dp), color = Magenta, strokeWidth = 3.dp)
                            Text("Lendo o texto da imagem...")
                        }
                    }

                    CaixaAviso(aviso)

                    // so mostra a revisao depois que ha texto reconhecido
                    if (textoLido.isNotBlank()) {
                        TituloSecao("Revise o que foi lido")

                        // Componente: Kauã Igergryan Machado de Sousa
                        OutlinedTextField(
                            value = textoLido,
                            onValueChange = { textoLido = it },
                            label = { Text("Texto reconhecido (editável)") },
                            minLines = 4,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Toque na linha que melhor nomeia o objeto:", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            sugestoes.forEach { linha ->
                                FilterChip(
                                    selected = titulo == linha.take(60),
                                    onClick = { titulo = linha.take(60) },
                                    label = { Text(linha, maxLines = 1) },
                                    colors = coresChip()
                                )
                            }
                        }

                        // Componente: Kauã Igergryan Machado de Sousa
                        OutlinedTextField(
                            value = titulo,
                            onValueChange = { titulo = it },
                            label = { Text("Nome do objeto") },
                            singleLine = true,
                            isError = tentouEnviar && titulo.isBlank(),
                            supportingText = if (tentouEnviar && titulo.isBlank()) {
                                { Text("Informe o nome do objeto.") }
                            } else null,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Componente: Kauã Igergryan Machado de Sousa (integra o resultado da IA com o cadastro via Intent extras)
                        BotaoPrimario("Enviar para o cadastro", icone = Icons.Default.Check) {
                            tentouEnviar = true
                            if (titulo.isNotBlank()) {
                                val tela = Intent(contexto, CadastroActivity::class.java)
                                tela.putExtra(Extras.TITULO, titulo.trim())
                                tela.putExtra(Extras.DETALHES, textoLido.trim())
                                tela.putExtra(Extras.TEXTO_ETIQUETA, textoLido.trim())
                                tela.putExtra(Extras.LIDO_IA, true)
                                startActivity(tela)
                                finish()
                            }
                        }
                    }
                }
            }
        }
    }

    // le a foto do arquivo, reduz o tamanho e corrige a rotacao registrada pela camera (EXIF)
    private fun carregarBitmap(caminho: String, ladoMaximo: Int = 1600): Bitmap? {
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(caminho, limites)
        var amostra = 1
        while (maxOf(limites.outWidth, limites.outHeight) / amostra > ladoMaximo) amostra *= 2

        val opcoes = BitmapFactory.Options().apply { inSampleSize = amostra }
        val bitmap = BitmapFactory.decodeFile(caminho, opcoes) ?: return null

        val graus = try {
            when (ExifInterface(caminho).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }
        } catch (e: IOException) {
            0
        }
        if (graus == 0) return bitmap
        val matriz = Matrix().apply { postRotate(graus.toFloat()) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matriz, true)
    }
}
