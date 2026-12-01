# Música nas Escolas (app Android)

Kotlin + XML (Views), Navigation, ViewBinding, MVVM, dados em memória.
Escopo, planejamento e casos de teste: pasta `docs/` (`03-casos-de-teste.md` traz os casos de F1 a F9,
o plano de responsividade e o registro de defeitos).

Versões: AGP 9.5.1, Gradle 9.9.0, compileSdk/targetSdk 37, minSdk 26, JDK 17+.

## Como abrir
1. Android Studio > File > Open > selecione esta pasta.
2. Espere o Gradle sync terminar.
3. Escolha um emulador e clique em Run.

## Onde fica
Esta pasta fica em `C:\Projetos`, fora do OneDrive e sem acento no caminho:
- Dentro do OneDrive, o build falha porque a sincronização trava a pasta `build/`.
- O AGP recusa caminhos com acento no Windows (ex.: "Dispositivos-móveis").
Para entregar, copie a pasta SEM `build/`, `.gradle/`, `.idea/` e `.kotlin/`.

## Estrutura (seção 2.4 do planejamento)
```
br.univali.musicanasescolas
├── data/model, data/sample, data/repository
└── ui/perfil, inicio, agenda, aula, turmas, cadastros, relatorio, painel
```
Já existe:
- Tema e recursos (cores, espaçamentos, textos).
- Etapa 2 (F1): seleção de perfil. O acadêmico escolhe o nome numa lista. Cada perfil tem o seu grafo
  (`nav_academico`, `nav_coordenador`) e a sua barra inferior: Início/Agenda/Turmas ou Painel/Cadastros/Relatório.
  O botão no topo troca o perfil.
- Etapa 3 (F2, F3): Início (aulas de hoje) e Agenda (semana por dia), com status Pendente/Realizada/Não realizada.
  `ui/agenda/AgendaViewModel.kt` monta as aulas; `AulaAdapter` desenha os cartões; 2 colunas em telas largas.
- Etapa 4 (F4, F5): tela Aula com chamada (todos presentes, desmarca quem faltou) e diário
  (conteúdo obrigatório, observações) ou "Não realizada" com motivo. Regras RN2 a RN5 em
  `ui/aula/AulaViewModel.kt`, testadas em `AulaTest.kt`. As marcações sobrevivem a girar a tela.
  A barra inferior some nas telas internas, para sobrar espaço.
- Etapa 5 (F6): aba Turmas → Histórico da turma (aulas da mais recente para a mais antiga, com
  conteúdo, observações e presença). Tocar numa aula abre a tela Aula, com as mesmas regras de edição.
- Etapa 6 (F7, só coordenador): aba Cadastros → Escolas, Turmas e alunos, Acadêmicos. Lista + botão Novo,
  formulários com validação (`ui/cadastros/CadastrosViewModel.kt`, testada em `CadastrosTest.kt`).
  Nada é apagado (RN8): a chave "Ativo" desativa; aluno desativado sai da chamada, mas fica no histórico.
  Na turma, "Alunos da turma" adiciona alunos e liga/desliga cada um.
- Etapa 7 (F8): aba Relatório. Filtro de período (padrão: últimos 30 dias) e de escola; mostra aulas realizadas
  e não realizadas, alunos atendidos, horas por acadêmico (RN6) e frequência média por turma. "Compartilhar
  resumo" manda o mesmo conteúdo como texto. Cálculos em `ui/relatorio/RelatorioViewModel.kt`, testados em `RelatorioTest.kt`.
- Etapa 7.1 (F9 e Painel, incluída depois do MVP): Cadastros → Instrumentos (tipo, patrimônio, onde fica, estado,
  com quem está e datas; os emprestados aparecem primeiro). O Relatório mostra a falta de instrumentos por turma de
  Instrumento. O Painel, início do coordenador, mostra o resumo da semana, os instrumentos com devolução atrasada e
  os alunos com 3 faltas seguidas (`ui/painel/PainelViewModel.kt`, testado em `InstrumentosTest.kt`).
- Etapa 8 (responsividade e acabamento). Com 600dp ou mais de largura (celular deitado, tablet), pasta `res/layout-w600dp/`:
  as abas vão para uma barra lateral (mesmo id `barraInferior`); Aula e Relatório viram duas colunas
  (controles e botão à esquerda, chamada ou seções à direita, cada lado com a sua rolagem; na Aula o
  Salvar fica no fim da coluna da esquerda, para os campos do diário caberem no celular pequeno deitado); Cadastros e as listas
  usam 2 colunas. A chamada usa 2 colunas a partir de 720dp (`values-w720dp`). Relógio e calendário dos formulários
  continuam valendo depois de girar a tela. Erro de validação: a tela rola até o campo e a mensagem (`mostrarErro`). Ícone do app: nota musical (`mipmap-anydpi/ic_launcher.xml`).
  Conferido no emulador em celular pequeno (360×640dp), médio (411×914dp) e tablet (800×1280dp), em pé e deitado.
- `data/model/Modelos.kt`: as classes e enums da seção 2.2.
- `data/sample/DadosExemplo.kt`: o cenário fictício (8 acadêmicos, 5 escolas, 10 turmas, ~25 alunos por turma,
  as aulas das 3 últimas semanas e 49 instrumentos, um deles emprestado e atrasado). A aula de hoje fica pendente, para a demonstração.
- `data/repository/Repositorio.kt`: o `object` único com as consultas e o `salvarAula`.
- `app/src/test/`: 31 testes JUnit (`gradlew test`), das regras RN2 a RN8, do relatório, dos cadastros e dos instrumentos.
- A chamada lista os alunos em ordem alfabética, mesmo os cadastrados depois.
