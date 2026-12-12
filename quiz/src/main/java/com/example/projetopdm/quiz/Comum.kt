package com.example.projetopdm.quiz

import android.Manifest
import android.app.ActivityManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Funções comuns usadas por vários ecrãs: os da minha parte e também as Definições e o SOS dos colegas.

/**
 * Evita que o conteúdo fique por baixo das barras do sistema (relógio, bateria, botões).
 * É igual ao código que o Android Studio põe na MainActivity, mas mantém o padding do XML.
 */
fun aplicarInsets(view: View) {
    val paddingEsquerda = view.paddingLeft
    val paddingCima = view.paddingTop
    val paddingDireita = view.paddingRight
    val paddingBaixo = view.paddingBottom

    ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
        val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        v.setPadding(
            paddingEsquerda + barras.left,
            paddingCima + barras.top,
            paddingDireita + barras.right,
            paddingBaixo + barras.bottom
        )
        insets
    }
}

/**
 * Ecrãs com conteúdo sensível: bloqueia capturas de ecrã e esconde o conteúdo
 * na lista de apps recentes.
 */
fun bloquearCapturas(activity: AppCompatActivity) {
    activity.window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
}

/** Seta "Voltar" do topo: fecha o ecrã atual e volta ao anterior. */
fun ativarBotaoVoltar(activity: AppCompatActivity) {
    val botao = activity.findViewById<View>(R.id.btnVoltar)
    botao.setOnClickListener {
        activity.finish()
    }
}

/**
 * Botão "Sair rápido": fecha a app e tira-a da lista de apps recentes,
 * para ninguém ver o último ecrã ao abrir essa lista.
 */
fun ativarSairRapido(activity: AppCompatActivity) {
    val botao = activity.findViewById<View>(R.id.btnSairRapido)
    botao.setOnClickListener {
        sairDaApp(activity)
    }

    // Enquanto o teclado está aberto, o botão esconde-se: senão sobe com o teclado
    // e tapa o resto do ecrã (por exemplo, o botão "Guardar" dos formulários).
    val raiz = activity.window.decorView
    raiz.viewTreeObserver.addOnGlobalLayoutListener {
        val insets = ViewCompat.getRootWindowInsets(raiz)
        val tecladoAberto = insets != null && insets.isVisible(WindowInsetsCompat.Type.ime())
        if (tecladoAberto) {
            botao.visibility = View.GONE
        } else {
            botao.visibility = View.VISIBLE
        }
    }
}

/**
 * Fecha a app toda e tira-a das apps recentes.
 * Não basta activity.finishAndRemoveTask(): num ecrã que não é o primeiro,
 * isso só fecha esse ecrã e a app volta ao anterior.
 */
fun sairDaApp(activity: AppCompatActivity) {
    val gestor = activity.getSystemService(ActivityManager::class.java)
    for (tarefa in gestor.appTasks) {
        tarefa.finishAndRemoveTask() // fecha todos os ecrãs desta tarefa e tira-a dos recentes
    }
}

/**
 * Abre outro ecrã ou outra app (marcador, SMS, SOS...).
 * Se não for possível, mostra uma mensagem em vez de a app fechar com erro.
 */
fun abrirOuAvisar(activity: AppCompatActivity, intent: Intent, mensagemErro: Int) {
    try {
        activity.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(activity, mensagemErro, Toast.LENGTH_SHORT).show()
    }
}

/** Abre o marcador do telemóvel com o número já escrito (não precisa de permissões). */
fun ligarPara(activity: AppCompatActivity, numero: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + numero))
    abrirOuAvisar(activity, intent, R.string.sem_app)
}

/** Abre as Definições (feitas pelos colegas, no módulo "app"). */
fun abrirDefinicoes(activity: AppCompatActivity) {
    // Usamos o nome do ecrã porque este módulo não depende do módulo "app"
    val definicoes = Intent()
    definicoes.setClassName(activity.packageName, "com.example.projetopdm.configuracoes.SettingsActivity")
    abrirOuAvisar(activity, definicoes, R.string.definicoes_indisponiveis)
}

/**
 * Diz se já há contactos de confiança guardados nas Definições.
 *
 * Os colegas guardam os contactos na base de dados "projeto_pdm_db", tabela "contactos".
 * Aqui só contamos quantos existem: não escrevemos nem alteramos nada.
 * Se os colegas mudarem o nome da base de dados ou da tabela, é preciso mudar aqui também
 * (até lá, a app comporta-se como se não houvesse contactos).
 */
fun temContactosDeConfianca(activity: AppCompatActivity): Boolean {
    val ficheiro = activity.getDatabasePath("projeto_pdm_db")
    if (!ficheiro.exists()) {
        return false // as Definições ainda nunca guardaram nada
    }
    try {
        // Abre em modo normal (o modo "só leitura" pode falhar com bases de dados do Room),
        // mas só faz uma leitura.
        val baseDados = SQLiteDatabase.openDatabase(ficheiro.path, null, SQLiteDatabase.OPEN_READWRITE)
        val cursor = baseDados.rawQuery("SELECT COUNT(*) FROM contactos", null)
        cursor.moveToFirst()
        val total = cursor.getInt(0)
        cursor.close()
        baseDados.close()
        return total > 0
    } catch (e: Exception) {
        return false
    }
}

// ===================== Mensagem rápida (SOS dos colegas) =====================

/** Autorizações de que o SOS precisa: enviar SMS e saber a localização. */
val PERMISSOES_SOS = arrayOf(
    Manifest.permission.SEND_SMS,
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

/** Diz se a app pode enviar SMS. Sem isto o SOS não consegue avisar ninguém. */
fun temPermissaoSms(activity: AppCompatActivity): Boolean {
    return ContextCompat.checkSelfPermission(activity, Manifest.permission.SEND_SMS) ==
        PackageManager.PERMISSION_GRANTED
}

/** Diz se a app pode saber a localização (exata ou aproximada). É opcional. */
fun temPermissaoLocalizacao(activity: AppCompatActivity): Boolean {
    val permitido = PackageManager.PERMISSION_GRANTED
    val exata = ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) == permitido
    val aproximada = ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION) == permitido
    return exata || aproximada
}

/**
 * Diz se há uma morada de referência guardada nas Definições.
 * Os colegas guardam-na em SharedPreferences "configuracoes_sos", chave "local_referencia".
 */
fun temMoradaReferencia(activity: AppCompatActivity): Boolean {
    val preferencias = activity.getSharedPreferences("configuracoes_sos", Context.MODE_PRIVATE)
    val morada = preferencias.getString("local_referencia", "")
    return morada != null && morada.isNotBlank()
}

/**
 * Diz se a mensagem rápida está pronta: contactos guardados e autorização de SMS.
 * (A localização não é obrigatória: sem ela, o SOS usa a morada de referência.)
 */
fun mensagemRapidaPronta(activity: AppCompatActivity): Boolean {
    return temContactosDeConfianca(activity) && temPermissaoSms(activity)
}

/** Abre o ecrã SOS feito pelos colegas. */
fun abrirSos(activity: AppCompatActivity) {
    // Usamos o nome do ecrã porque este módulo não depende do módulo "app"
    val sos = Intent()
    sos.setClassName(activity.packageName, "com.example.projetopdm.sos.ui.SosActivity")
    abrirOuAvisar(activity, sos, R.string.sos_por_ligar)
}

/**
 * Explica porque é que a app precisa de autorização e, se a pessoa aceitar,
 * mostra os pedidos normais do Android.
 */
fun pedirPermissoesSos(activity: AppCompatActivity, pedidoPermissoes: ActivityResultLauncher<Array<String>>) {
    MaterialAlertDialogBuilder(activity)
        .setTitle(R.string.falta_passo_titulo)
        .setMessage(R.string.falta_passo_texto)
        .setPositiveButton(R.string.autorizar) { _, _ -> pedidoPermissoes.launch(PERMISSOES_SOS) }
        .setNegativeButton(R.string.agora_nao, null)
        .show()
}

/**
 * "Mensagem rápida": abre o SOS só quando está tudo pronto.
 * 1. Se não houver contactos de confiança, oferece-se para abrir as Definições.
 * 2. Se faltar a autorização de SMS, pede-a primeiro (junto com a de localização).
 * 3. Se estiver tudo pronto, abre o SOS.
 */
fun abrirSosOuAvisar(activity: AppCompatActivity, pedidoPermissoes: ActivityResultLauncher<Array<String>>) {
    if (!temContactosDeConfianca(activity)) {
        MaterialAlertDialogBuilder(activity)
            .setTitle(R.string.aviso_sem_contactos_titulo)
            .setMessage(R.string.aviso_sem_contactos_texto)
            .setPositiveButton(R.string.configurar_agora) { _, _ -> abrirDefinicoes(activity) }
            .setNegativeButton(R.string.agora_nao, null)
            .show()
    } else if (!temPermissaoSms(activity)) {
        pedirPermissoesSos(activity, pedidoPermissoes)
    } else {
        avisarSeNaoHouverLocalizacao(activity)
        abrirSos(activity)
    }
}

/** Se a mensagem for sair sem localização nenhuma, avisa (sem impedir o envio). */
fun avisarSeNaoHouverLocalizacao(activity: AppCompatActivity) {
    if (!temPermissaoLocalizacao(activity) && !temMoradaReferencia(activity)) {
        Toast.makeText(activity, R.string.aviso_sem_localizacao, Toast.LENGTH_LONG).show()
    }
}

/**
 * Chamar depois de a pessoa responder aos pedidos de autorização.
 * Se autorizou o SMS, abre o SOS. Se recusou, explica e oferece-se para abrir as definições
 * do Android (depois de recusar duas vezes, o Android já não volta a perguntar).
 */
fun depoisDoPedidoDePermissoes(activity: AppCompatActivity, abrirSosSeAutorizado: Boolean) {
    if (temPermissaoSms(activity)) {
        if (abrirSosSeAutorizado) {
            avisarSeNaoHouverLocalizacao(activity)
            abrirSos(activity)
        }
    } else {
        MaterialAlertDialogBuilder(activity)
            .setTitle(R.string.sem_autorizacao_titulo)
            .setMessage(R.string.sem_autorizacao_texto)
            .setPositiveButton(R.string.abrir_definicoes_android) { _, _ ->
                val definicoesApp = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                definicoesApp.data = Uri.fromParts("package", activity.packageName, null)
                abrirOuAvisar(activity, definicoesApp, R.string.sem_app)
            }
            .setNegativeButton(R.string.agora_nao, null)
            .show()
    }
}

/**
 * Cartão que abre e fecha: tocar no [cabecalho] mostra ou esconde o [corpo] e vira a [seta].
 * O TalkBack diz "aberto" ou "fechado" depois do título.
 */
fun ativarAbrirFechar(activity: AppCompatActivity, cabecalho: View, corpo: View, seta: ImageView) {
    ViewCompat.setStateDescription(cabecalho, activity.getString(R.string.estado_fechado))
    cabecalho.setOnClickListener {
        if (corpo.visibility == View.VISIBLE) {
            corpo.visibility = View.GONE
            seta.rotation = 0f
            ViewCompat.setStateDescription(cabecalho, activity.getString(R.string.estado_fechado))
        } else {
            corpo.visibility = View.VISIBLE
            seta.rotation = 180f
            ViewCompat.setStateDescription(cabecalho, activity.getString(R.string.estado_aberto))
        }
    }
}
