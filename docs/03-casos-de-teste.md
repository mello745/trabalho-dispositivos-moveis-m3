# Casos de teste: App Música nas Escolas

Atende à fase 4 do planejamento: casos de teste positivos, negativos e de borda de F1 a F9, plano de teste de responsividade e registro de defeitos.

Como ler a tabela:
- **Tipo**: P = positivo (o caminho normal funciona), N = negativo (o app recusa o que é errado), B = borda (situação rara ou no limite).
- **Verificado em**:
  - **JUnit** indica o teste automático em `app/src/test` (nome da classe e do método).
  - **Emulador** indica teste manual feito no emulador.
  - **A testar** é um caso escrito que ainda não foi executado.

Dados usados: o cenário fictício de `DadosExemplo.kt`, com a coordenadora Helena Prado, 8 acadêmicos, 5 escolas, 10 turmas, cerca de 25 alunos por turma e 49 instrumentos. A aula de hoje começa pendente.

Testes automáticos: `gradlew test`. São **31 testes, todos passando** (em 01/12/2026).

---

## F1. Seleção de perfil

| ID | Tipo | Como testar | Resultado esperado | Verificado em |
|---|---|---|---|---|
| CT-F1-01 | P | Tocar em "Entrar como Coordenador" | Abre o Painel, com as abas Painel, Cadastros e Relatório | Emulador |
| CT-F1-02 | P | Tocar em "Entrar como Acadêmico" e escolher um nome | Abre o Início, com as abas Início, Agenda e Turmas e só as aulas desse acadêmico | Emulador; JUnit `AgendaTest.semanaAgrupaPorDiaSoComAsTurmasDoAcademico` |
| CT-F1-03 | B | Desativar um acadêmico em Cadastros e abrir a lista "Quem é você?" | O acadêmico desativado não aparece na lista, mas continua cadastrado | JUnit `CadastrosTest.academicoValidaEmailEPeriodoEDesativarNaoApaga` |
| CT-F1-04 | P | Tocar no botão de sair, no topo | Volta para a seleção de perfil | Emulador |

## F2. Início (aulas de hoje)

| ID | Tipo | Como testar | Resultado esperado | Verificado em |
|---|---|---|---|---|
| CT-F2-01 | P | Entrar como Ana Beatriz numa terça-feira | Mostra a aula de Musicalização das 08:00, com o status "Pendente" e o botão "Fazer chamada" | Emulador |
| CT-F2-02 | P | Acadêmico com duas aulas no mesmo dia | As aulas aparecem em ordem de horário | JUnit `AgendaTest.aulasDoDiaOrdenadasPorHorario` |
| CT-F2-03 | B | Entrar num dia em que o acadêmico não tem aula | Mostra "Nenhuma aula hoje" | Emulador; JUnit `AgendaTest.diaSemTurmaFicaVazio` |
| CT-F2-04 | P | Salvar a aula de hoje e voltar ao Início | O cartão passa de "Pendente" para "Realizada" | Emulador |

## F3. Agenda semanal

| ID | Tipo | Como testar | Resultado esperado | Verificado em |
|---|---|---|---|---|
| CT-F3-01 | P | Abrir a aba Agenda | As aulas da semana aparecem agrupadas por dia, só as turmas do acadêmico | Emulador; JUnit `AgendaTest.semanaAgrupaPorDiaSoComAsTurmasDoAcademico` |
| CT-F3-02 | P | Olhar uma aula de um dia que já passou | Mostra o status registrado (Realizada ou Não realizada) | JUnit `AgendaTest.aulaPassadaVemComORegistro` |

## F4. Chamada

| ID | Tipo | Como testar | Resultado esperado | Verificado em |
|---|---|---|---|---|
| CT-F4-01 | P | Abrir "Fazer chamada", desmarcar 2 alunos, preencher o conteúdo e salvar | O contador mostra "24 de 26 presentes"; o app salva 26 presenças, das quais 2 são faltas | Emulador; JUnit `AulaTest.salvaChamadaComTodosPresentesMenosOsDesmarcados` |
| CT-F4-02 | N | Abrir a aula de uma data futura (RN3) | Mostra o aviso "Esta aula ainda não aconteceu..." e não deixa salvar, nem para o coordenador | JUnit `AulaTest.rn3NaoDeixaFazerChamadaDeDataFutura` |
| CT-F4-03 | N | Acadêmico abre a aula de uma turma que não é dele (RN2) | Mostra "Esta turma não é sua. Você pode ver, mas não editar." e desliga os campos | JUnit `AulaTest.rn2AcademicoNaoEditaTurmaDeOutro` |
| CT-F4-04 | B | Fazer a chamada de uma turma sem alunos | Aparece o aviso de turma sem alunos. "Realizada" não salva; "Não realizada" com motivo salva | JUnit `AulaTest.turmaSemAlunosSoSalvaComoNaoRealizada` |
| CT-F4-05 | B | Desmarcar alunos e girar o celular antes de salvar | As marcações e o texto digitado continuam | Emulador |
| CT-F4-06 | B | Desativar um aluno e abrir uma chamada nova e uma antiga | O aluno não aparece na chamada nova e continua na chamada antiga (RN8) | JUnit `CadastrosTest.alunoDesativadoSaiDaChamadaMasNaoEApagado` |
| CT-F4-07 | B | Cadastrar um aluno novo na turma e abrir a chamada | O aluno aparece em ordem alfabética, e não no fim da lista (defeito D-01) | Emulador; JUnit `AulaTest.chamadaEmOrdemAlfabeticaMesmoComAlunoCadastradoDepois` |

## F5. Diário de aula

| ID | Tipo | Como testar | Resultado esperado | Verificado em |
|---|---|---|---|---|
| CT-F5-01 | N | Marcar "Realizada" e salvar sem preencher "O que foi trabalhado" (RN4) | O app mostra "Conte o que foi trabalhado na aula" no campo e rola a tela até ele. A aula não é salva | Emulador; JUnit `AulaTest.rn4RealizadaExigeConteudo` |
| CT-F5-02 | N | Marcar "Não realizada" e salvar sem motivo | Mostra "Informe o motivo" | JUnit `AulaTest.naoRealizadaExigeMotivoESemChamada` |
| CT-F5-03 | P | Marcar "Não realizada", escrever o motivo e salvar | Salva sem chamada, e a aula aparece como "Não realizada" | JUnit `AulaTest.naoRealizadaExigeMotivoESemChamada` |
| CT-F5-04 | B | Acadêmico abre uma aula registrada há mais de 7 dias (RN5) | Mostra "Passaram mais de 7 dias desta aula. Só o coordenador pode editar."; para o coordenador, a aula continua editável | Emulador; JUnit `AulaTest.rn5AcademicoEditaAte7DiasDepoisSoOCoordenador` |
| CT-F5-05 | P | Editar uma aula já salva e salvar de novo | Substitui a chamada anterior, sem duplicar presenças | JUnit `DadosTest.salvarAulaNovaEEditarSubstituiPresencas` |

## F6. Histórico da turma

| ID | Tipo | Como testar | Resultado esperado | Verificado em |
|---|---|---|---|---|
| CT-F6-01 | P | Abrir a aba Turmas | Mostra só as turmas do acadêmico, na ordem dos dias da semana | Emulador; JUnit `HistoricoTest.turmasSoDoAcademicoNaOrdemDaSemana` |
| CT-F6-02 | P | Tocar numa turma | Lista as aulas da mais recente para a mais antiga, com conteúdo, observações e a presença (ex.: "22 de 25 presentes") | Emulador; JUnit `HistoricoTest.historicoDaMaisRecenteParaAMaisAntigaComPresenca` |
| CT-F6-03 | P | Tocar numa aula do histórico | Abre a tela Aula com as mesmas regras de edição (RN5) | Emulador |

## F7. Cadastros (somente coordenador)

| ID | Tipo | Como testar | Resultado esperado | Verificado em |
|---|---|---|---|---|
| CT-F7-01 | N | Entrar como acadêmico e procurar os cadastros (RN7) | As abas do acadêmico não têm Cadastros, e o grafo de navegação dele não tem essas telas | Emulador |
| CT-F7-02 | N | Salvar uma escola sem nome ou sem rede | Mostra "Campo obrigatório" ou "Escolha uma opção" no campo, e a tela rola até ele | Emulador; JUnit `CadastrosTest.escolaExigeNomeERede` |
| CT-F7-03 | N | Salvar um acadêmico com o e-mail "iris@" ou com período 11 | Mostra "E-mail inválido" ou "Informe um período de 1 a 10" | Emulador; JUnit `CadastrosTest.academicoValidaEmailEPeriodoEDesativarNaoApaga` |
| CT-F7-04 | N | Salvar uma turma vazia, ou com o fim antes do início | Mostra "Escolha uma opção" ou "O fim precisa ser depois do início" | Emulador; JUnit `CadastrosTest.turmaValidaHorarioEEditarNaoDuplica` |
| CT-F7-05 | P | Editar uma turma e salvar | Altera a turma existente, sem criar outra | JUnit `CadastrosTest.turmaValidaHorarioEEditarNaoDuplica` |
| CT-F7-06 | N | Adicionar um aluno com o nome em branco | Mostra "Campo obrigatório" | JUnit `CadastrosTest.alunoDesativadoSaiDaChamadaMasNaoEApagado` |
| CT-F7-07 | B | Desligar "Ativo" numa escola, turma, aluno ou acadêmico (RN8) | O registro some das escolhas, mas continua na lista de cadastro e no histórico | JUnit `CadastrosTest` (3 testes) |
| CT-F7-08 | B | Escolher a hora no relógio e girar o celular antes de confirmar | O relógio volta aberto e, ao confirmar, a hora vai para o campo | Emulador |
| CT-F7-09 | B | Cadastrar escola, acadêmico e aluno com nomes muito longos (80 a 90 letras) | O nome quebra em várias linhas nas listas, nos cartões, na chamada e no relatório. Só é cortado com "…" no subtítulo do topo e no menu suspenso. Nada se sobrepõe, nem no celular pequeno deitado | Emulador |

## F8. Relatório (somente coordenador)

| ID | Tipo | Como testar | Resultado esperado | Verificado em |
|---|---|---|---|---|
| CT-F8-01 | P | Abrir o Relatório com o filtro padrão (últimos 30 dias, todas as escolas) | Mostra as aulas realizadas e não realizadas, os alunos atendidos, as horas por acadêmico e a frequência por turma | Emulador |
| CT-F8-02 | P | Filtrar por uma escola | Os totais batem com as aulas daquela escola no período | JUnit `RelatorioTest.totaisBatemComAsAulasDoPeriodoEFiltroDeEscola` |
| CT-F8-03 | B | Escolher um período sem nenhuma aula | Mostra "Nenhuma aula registrada no período" e a sugestão de trocar o filtro | Emulador; JUnit `RelatorioTest.periodoSemAulasDizIssoNoTexto` |
| CT-F8-04 | P | Conferir as horas (RN6) | São a soma da duração das aulas realizadas, por exemplo "4h30" | JUnit `RelatorioTest.horasFormatadas` e `totaisBatem...` |
| CT-F8-05 | P | Tocar em "Compartilhar resumo" | Abre o menu de compartilhar do Android com o texto do relatório | Emulador |
| CT-F8-06 | N | Abrir o calendário do período e tentar escolher uma data futura | As datas futuras ficam bloqueadas | A testar |
| CT-F8-07 | B | Mudar o filtro e girar o celular | O período e a escola escolhidos continuam | A testar |

## F9. Instrumentos e Painel (somente coordenador)

| ID | Tipo | Como testar | Resultado esperado | Verificado em |
|---|---|---|---|---|
| CT-F9-01 | N | Salvar um instrumento sem tipo, sem patrimônio ou com um patrimônio repetido | Mostra "Campo obrigatório" ou "Já existe um instrumento com este número" | JUnit `InstrumentosTest.instrumentoValidaCamposEEmprestimo` |
| CT-F9-02 | N | Emprestar um instrumento com saída no futuro, ou com devolução antes da saída | Mostra "A saída não pode ser no futuro" ou "A devolução não pode ser antes da saída" | JUnit `InstrumentosTest.instrumentoValidaCamposEEmprestimo` |
| CT-F9-03 | P | Conferir a falta por turma no Relatório | Falta = alunos ativos menos instrumentos em bom estado e ativos da escola (nunca negativa) | Emulador; JUnit `InstrumentosTest.faltaPorTurmaContaSoOsBonsEAtivos` |
| CT-F9-04 | P | Abrir o Painel | Mostra o resumo da semana, o MNE-049 com Henrique e a devolução atrasada, e os alunos com 3 faltas seguidas | Emulador; JUnit `InstrumentosTest` (3 testes) |
| CT-F9-05 | P | Tocar nos atrasados, registrar a devolução (Ninguém) e voltar ao Painel | O instrumento sai da lista de atrasados | Emulador |
| CT-F9-06 | P | Abrir Cadastros → Instrumentos | A lista mostra primeiro os atrasados, depois os emprestados e por último os desativados | Emulador |

---

## Casos de borda pedidos no planejamento (fase 4)

| Caso | Onde está |
|---|---|
| Turma sem alunos cadastrados | CT-F4-04 |
| Chamada de uma data futura | CT-F4-02 |
| Acadêmico tentando acessar uma turma que não é dele | CT-F4-03 |
| Aula editada depois de 7 dias | CT-F5-04 |
| Relatório de um período sem nenhuma aula | CT-F8-03 |
| Aluno desativado no meio do semestre | CT-F4-06, CT-F7-07 |
| Nome de aluno ou escola muito longo | CT-F7-09 |
| Girar o celular no meio da chamada | CT-F4-05 |

---

## Plano de teste de responsividade

Emulador base: Medium Phone, API 37. Os outros tamanhos foram simulados com `adb shell wm size` e `wm density`.

| Dispositivo | Tamanho | Como simular | Em pé | Deitado |
|---|---|---|---|---|
| Celular pequeno (5") | 360×640 dp | `wm size 720x1280` e `wm density 320` | Passou | Passou |
| Celular grande (6,7") | 411×914 dp | Medium Phone, sem mudança | Passou | Passou (ver observação 1) |
| Tablet (10") | 800×1280 dp | `wm size 1600x2560` e `wm density 320` | Passou | Passou |

Telas conferidas em cada tamanho: Perfil, Início, Agenda, Turmas, Histórico, Aula, Painel, Cadastros, as listas e formulários de cadastro e o Relatório.

O que conferir:
- Nada cortado nem sobreposto.
- Botão principal alcançável.
- Áreas de toque com 48 dp ou mais.
- Erro de validação visível.
- Relógio e calendário continuam valendo depois de girar a tela.

Observações:
1. No celular grande deitado, o botão Salvar da Aula fica no fim da coluna da esquerda. É preciso rolar um pouco para chegar a ele. Foi uma escolha para os campos do diário caberem no celular pequeno deitado.
2. Com 600 dp ou mais de largura, as abas viram uma barra lateral, e a Aula e o Relatório viram duas colunas. A chamada usa 2 colunas a partir de 720 dp.

---

## Registro de defeitos

Defeitos encontrados nos testes e já corrigidos.

| ID | Onde | Defeito | Correção | Teste que cobre |
|---|---|---|---|---|
| D-01 | Chamada (F4) | Um aluno cadastrado depois aparecia no fim da chamada, e não em ordem alfabética | A chamada agora é ordenada pelo nome (`AulaViewModel.alunos`) | CT-F4-07 |
| D-02 | Formulários (F7, F9) | Depois de girar a tela com o relógio ou o calendário aberto, a escolha não ia para o campo | O app religa o relógio e o calendário pela etiqueta de cada campo (`Campos.kt`) | CT-F7-08 |
| D-03 | Aula e formulários, no celular pequeno deitado | A mensagem de erro ficava escondida atrás do botão | `mostrarErro` rola até o campo inteiro, com a mensagem | CT-F5-01, CT-F7-02 |
| D-04 | Aula, no celular pequeno deitado | O botão "Não realizada" aparecia cortado, e a coluna fixa de 340 dp apertava a chamada | Menos margem nos botões; a coluna passou a ter 45% da largura, até 340 dp | Responsividade |
| D-05 | Tablet | As abas da barra lateral ficavam no meio da altura | As abas agora começam no topo | Responsividade |

## Limitações conhecidas (não são defeitos)

- Os dados ficam só na memória e somem ao fechar o app, como decidido no escopo. Não feche o app durante a apresentação.
- Desativar uma escola ou um acadêmico não passa as turmas dele para outra pessoa. O coordenador edita cada turma.
- Na tela larga, marcar "Não realizada" deixa a coluna da direita vazia, porque não há chamada.
- O texto digitado pelo `adb shell input text` passa pelo corretor do teclado do emulador. Nos testes, "Escola" virou "Escolar". Isso é do teclado, não do app.
