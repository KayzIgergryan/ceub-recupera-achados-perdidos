package br.edu.ceub.recupera

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.DatabaseUtils
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Componente: Kauã Igergryan Machado de Sousa
// Modelos usados pelas telas e chaves dos Intents (putExtra / getExtra)

enum class Situacao(val rotulo: String) {
    ENCONTRADO("Encontrado"),
    DEVOLVIDO("Devolvido")
}

data class Ponto(
    val id: Int,
    val nome: String,
    val referencia: String,
    val horario: String,
    val totalItens: Int = 0
)

data class Item(
    val id: Int,
    val titulo: String,
    val detalhes: String,
    val situacao: Situacao,
    val registradoEm: String,
    val pontoId: Int,
    val pontoNome: String,
    val pontoReferencia: String,
    val pontoHorario: String,
    val textoEtiqueta: String?,
    val lidoPorIa: Boolean
)

data class Resumo(val encontrados: Int, val devolvidos: Int, val pontos: Int)

// nomes das chaves trocadas entre as Activities
object Extras {
    const val ITEM_ID = "extra_item_id"
    const val TITULO = "extra_titulo"
    const val DETALHES = "extra_detalhes"
    const val TEXTO_ETIQUETA = "extra_texto_etiqueta"
    const val LIDO_IA = "extra_lido_por_ia"
}

// data e hora no formato brasileiro, gravada como texto no registro
fun agora(): String = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).format(Date())

// Componente: Kauã Igergryan Machado de Sousa
// Banco SQLite do app: tabela pontos_coleta (1) -> itens (N), ligadas por itens.ponto_id (FK)
class Banco(contexto: Context) : SQLiteOpenHelper(contexto, NOME_BANCO, null, VERSAO) {

    companion object {
        private const val NOME_BANCO = "recupera.db"
        private const val VERSAO = 1

        // INNER JOIN: so aparecem itens que possuem um ponto de coleta valido
        private const val SELECT_ITEM =
            "SELECT i.id, i.titulo, i.detalhes, i.situacao, i.registrado_em, i.ponto_id, " +
                "p.nome, p.referencia, p.horario, i.texto_etiqueta, i.lido_por_ia " +
                "FROM itens i INNER JOIN pontos_coleta p ON p.id = i.ponto_id"
    }

    // sem isso o SQLite ignora a chave estrangeira
    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE pontos_coleta (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT NOT NULL,
                referencia TEXT NOT NULL,
                horario TEXT NOT NULL
            )"""
        )
        db.execSQL(
            """CREATE TABLE itens (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                titulo TEXT NOT NULL,
                detalhes TEXT NOT NULL,
                situacao TEXT NOT NULL DEFAULT 'ENCONTRADO'
                    CHECK (situacao IN ('ENCONTRADO', 'DEVOLVIDO')),
                registrado_em TEXT NOT NULL,
                texto_etiqueta TEXT,
                lido_por_ia INTEGER NOT NULL DEFAULT 0,
                ponto_id INTEGER NOT NULL,
                FOREIGN KEY (ponto_id) REFERENCES pontos_coleta (id) ON DELETE RESTRICT
            )"""
        )
        // pontos ficticios apenas para o app nascer com opcoes de escolha
        semear(db, "Secretaria (exemplo)", "Térreo, perto da recepção", "Seg a sex, 8h às 21h")
        semear(db, "Biblioteca (exemplo)", "Balcão de atendimento", "Seg a sex, 7h às 22h")
        semear(db, "Portaria (exemplo)", "Entrada principal", "24 horas")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // versao 1: nada a migrar
    }

    private fun semear(db: SQLiteDatabase, nome: String, referencia: String, horario: String) {
        val v = ContentValues().apply {
            put("nome", nome); put("referencia", referencia); put("horario", horario)
        }
        db.insert("pontos_coleta", null, v)
    }

    // ---------- pontos de coleta ----------

    fun inserirPonto(nome: String, referencia: String, horario: String): Long {
        val v = ContentValues().apply {
            put("nome", nome); put("referencia", referencia); put("horario", horario)
        }
        return writableDatabase.insert("pontos_coleta", null, v)
    }

    fun atualizarPonto(id: Int, nome: String, referencia: String, horario: String): Int {
        val v = ContentValues().apply {
            put("nome", nome); put("referencia", referencia); put("horario", horario)
        }
        return writableDatabase.update("pontos_coleta", v, "id = ?", arrayOf(id.toString()))
    }

    // LEFT JOIN so para contar quantos itens cada ponto guarda (inclui pontos vazios)
    fun listarPontos(): List<Ponto> {
        val sql = "SELECT p.id, p.nome, p.referencia, p.horario, COUNT(i.id) " +
            "FROM pontos_coleta p LEFT JOIN itens i ON i.ponto_id = p.id " +
            "GROUP BY p.id ORDER BY p.nome COLLATE NOCASE"
        val lista = mutableListOf<Ponto>()
        readableDatabase.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) {
                lista.add(Ponto(c.getInt(0), c.getString(1), c.getString(2), c.getString(3), c.getInt(4)))
            }
        }
        return lista
    }

    private fun contarItensDoPonto(id: Int): Long =
        DatabaseUtils.queryNumEntries(readableDatabase, "itens", "ponto_id = ?", arrayOf(id.toString()))

    // um ponto so pode ser apagado se nao guarda nenhum item (integridade referencial)
    fun excluirPonto(id: Int): Boolean {
        if (contarItensDoPonto(id) > 0) return false
        return try {
            writableDatabase.delete("pontos_coleta", "id = ?", arrayOf(id.toString())) > 0
        } catch (e: SQLiteConstraintException) {
            false
        }
    }

    // ---------- itens ----------

    fun inserirItem(
        titulo: String, detalhes: String, pontoId: Int,
        textoEtiqueta: String?, lidoPorIa: Boolean
    ): Long {
        val v = ContentValues().apply {
            put("titulo", titulo)
            put("detalhes", detalhes)
            put("situacao", Situacao.ENCONTRADO.name)
            put("registrado_em", agora())
            put("texto_etiqueta", textoEtiqueta)
            put("lido_por_ia", if (lidoPorIa) 1 else 0)
            put("ponto_id", pontoId)
        }
        return writableDatabase.insert("itens", null, v)
    }

    fun atualizarItem(id: Int, titulo: String, detalhes: String, pontoId: Int): Int {
        val v = ContentValues().apply {
            put("titulo", titulo); put("detalhes", detalhes); put("ponto_id", pontoId)
        }
        return writableDatabase.update("itens", v, "id = ?", arrayOf(id.toString()))
    }

    fun alterarSituacao(id: Int, situacao: Situacao): Int {
        val v = ContentValues().apply { put("situacao", situacao.name) }
        return writableDatabase.update("itens", v, "id = ?", arrayOf(id.toString()))
    }

    fun excluirItem(id: Int): Int =
        writableDatabase.delete("itens", "id = ?", arrayOf(id.toString()))

    fun buscarItem(id: Int): Item? {
        readableDatabase.rawQuery("$SELECT_ITEM WHERE i.id = ?", arrayOf(id.toString())).use { c ->
            return if (c.moveToFirst()) c.paraItem() else null
        }
    }

    // consulta principal da listagem: INNER JOIN + filtros opcionais de busca e situacao
    fun listarItens(busca: String = "", situacao: Situacao? = null): List<Item> {
        val condicoes = mutableListOf<String>()
        val args = mutableListOf<String>()
        if (busca.isNotBlank()) {
            condicoes.add("(i.titulo LIKE ? OR i.detalhes LIKE ? OR p.nome LIKE ?)")
            val termo = "%${busca.trim()}%"
            repeat(3) { args.add(termo) }
        }
        if (situacao != null) {
            condicoes.add("i.situacao = ?")
            args.add(situacao.name)
        }
        val where = if (condicoes.isEmpty()) "" else " WHERE " + condicoes.joinToString(" AND ")
        val lista = mutableListOf<Item>()
        readableDatabase.rawQuery("$SELECT_ITEM$where ORDER BY i.id DESC", args.toTypedArray()).use { c ->
            while (c.moveToNext()) lista.add(c.paraItem())
        }
        return lista
    }

    fun resumo(): Resumo {
        var encontrados = 0
        var devolvidos = 0
        readableDatabase.rawQuery("SELECT situacao, COUNT(*) FROM itens GROUP BY situacao", null).use { c ->
            while (c.moveToNext()) {
                when (c.getString(0)) {
                    Situacao.ENCONTRADO.name -> encontrados = c.getInt(1)
                    Situacao.DEVOLVIDO.name -> devolvidos = c.getInt(1)
                }
            }
        }
        val pontos = DatabaseUtils.queryNumEntries(readableDatabase, "pontos_coleta").toInt()
        return Resumo(encontrados, devolvidos, pontos)
    }

    private fun Cursor.paraItem() = Item(
        id = getInt(0),
        titulo = getString(1),
        detalhes = getString(2),
        situacao = Situacao.valueOf(getString(3)),
        registradoEm = getString(4),
        pontoId = getInt(5),
        pontoNome = getString(6),
        pontoReferencia = getString(7),
        pontoHorario = getString(8),
        textoEtiqueta = getString(9),
        lidoPorIa = getInt(10) == 1
    )
}
