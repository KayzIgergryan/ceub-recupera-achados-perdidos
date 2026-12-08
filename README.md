# CEUB Recupera – Achados e Perdidos

Aplicativo Android **acadêmico e não oficial** para registrar objetos achados no campus, guardá-los em um ponto de coleta e acompanhar se já foram devolvidos. Usa dados fictícios e não acessa nenhum sistema institucional.

Integrante: Kauã Igergryan Machado de Sousa.

## Tecnologias
Kotlin · Jetpack Compose (Material 3) · SQLiteOpenHelper · Google ML Kit Text Recognition (modelo empacotado, On-device)

## Como abrir e gerar o APK
1. Abra o Android Studio e escolha **Open** na pasta que contém `settings.gradle.kts`.
2. Aguarde o Gradle Sync (precisa de internet nesta primeira vez).
3. Rode em emulador ou celular (API 23+).
4. APK: **Build > Build Bundle(s) / APK(s) > Build APK(s)** → `app/build/outputs/apk/debug/app-debug.apk`.

## Activities (6)
| Activity | Função |
|---|---|
| `MainActivity` | Painel inicial: indicadores (GROUP BY), atalhos e últimos registros |
| `CadastroActivity` | Registro de item com validação por campo; recebe dados do scanner via `putExtra` |
| `ListagemActivity` | Busca e filtro por situação; consulta com **INNER JOIN** |
| `DetalheActivity` | Editar, marcar como devolvido/reabrir e excluir (com confirmação) |
| `ScannerActivity` | Câmera, ML Kit, revisão do texto e envio ao cadastro |
| `PontosActivity` | CRUD dos pontos de coleta |

## Banco de dados (`recupera.db`)
- `pontos_coleta(id PK, nome, referencia, horario)`
- `itens(id PK, titulo, detalhes, situacao, registrado_em, texto_etiqueta, lido_por_ia, ponto_id FK → pontos_coleta.id)`
- Relacionamento 1:N com `ON DELETE RESTRICT` e `PRAGMA foreign_keys` ativado em `onConfigure`.
- `situacao` tem `CHECK` (`ENCONTRADO` ou `DEVOLVIDO`).
- INNER JOIN usado em `Banco.listarItens()` e `Banco.buscarItem()`:

```sql
SELECT i.id, i.titulo, i.detalhes, i.situacao, i.registrado_em, i.ponto_id,
       p.nome, p.referencia, p.horario, i.texto_etiqueta, i.lido_por_ia
FROM itens i INNER JOIN pontos_coleta p ON p.id = i.ponto_id
```

## IA On-device (ML Kit)
O usuário fotografa uma etiqueta; a foto é gravada em arquivo privado (FileProvider), reduzida e corrigida pela orientação EXIF, e processada pelo ML Kit **sem internet**. As linhas reconhecidas viram sugestões de nome do objeto; o usuário revisa/edita e envia ao cadastro, onde o texto da etiqueta é salvo junto ao item (`texto_etiqueta`, `lido_por_ia`). Há tratamento para câmera ausente, foto cancelada, falha e ausência de texto.

## Antes de entregar
- Teste em emulador/dispositivo, tire as capturas (telas, Database Inspector, scanner) e gere o APK.
- O ícone é uma arte própria do projeto, não a logomarca oficial do CEUB. Se a disciplina exigir a logomarca, adicione o arquivo autorizado em `res/drawable` e troque o `Image` em `MainActivity`.
- Declare na documentação o uso de IA generativa, conforme a seção 6.3 do enunciado.
- Os três pontos de coleta iniciais são exemplos fictícios.

## Gerar o APK sem Android Studio (GitHub Actions)
1. Crie um repositório no GitHub e envie o **conteúdo** desta pasta (o arquivo `settings.gradle.kts` deve ficar na raiz do repositório), incluindo `.github/workflows/build-apk.yml`.
2. Abra a aba **Actions**, aguarde o workflow "Gerar APK" ficar verde (cerca de 5 a 10 minutos).
3. Entre na execução, baixe o artefato **CEUB-Recupera-APK** (ZIP com o `app-debug.apk`) e instale no celular Android.
