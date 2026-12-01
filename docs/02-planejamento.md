# Planejamento: App Música nas Escolas

Versão 3, 30/11/2026. Base: 01-escopo.md e 00-contexto.md.

Decisões do grupo:
- O trabalho não terá entrevistas. Toda a base vem de fontes públicas na internet.
- App Android nativo em Kotlin, com telas em XML (exigência do professor).
- Sem banco de dados: dados em memória, com dados de exemplo.
- Prioridades: simples, bonito, funcional e responsivo.

## Ordem das fases

1. Escopo
2. Planejamento de montagem
3. Fluxo x Design
4. Validação
5. Desenvolvimento

Cada fase tem um entregável e um critério de saída. Só passamos para a próxima fase quando o critério de saída da anterior estiver cumprido.

---

## Fase 1: Escopo

Objetivo: definir o que o app faz e o que não faz.

| Tarefa | Entregável |
|---|---|
| Pesquisa documental sobre o projeto, o CMP e projetos parecidos | 00-contexto.md (feito) |
| Transformar as dificuldades em premissas com fontes | 00-contexto.md, seção 1 (feito) |
| Escrever o escopo do MVP com rastreabilidade funcionalidade x premissa | 01-escopo.md (feito, versão 2) |
| Apresentar o escopo ao professor da disciplina | Aprovação ou ajustes |

Critério de saída: cada funcionalidade do MVP ligada a pelo menos uma premissa com fonte, e escopo aprovado pelo professor.

### Como lidar com a falta de dados do projeto
- Usar o cenário de exemplo fictício (5 escolas, 10 turmas, 8 acadêmicos e cerca de 25 alunos por turma) para os dados de teste e o protótipo.
- Na apresentação, explicar o método: pesquisa documental, premissas e fontes.
- Se surgir informação nova na internet sobre o projeto, atualizar o 00-contexto.md e revisar o escopo.

---

## Fase 2: Planejamento de montagem

Objetivo: decidir como o app vai ser construído antes de desenhar e programar.

### 2.1 Tecnologia (definida)

| Item | Escolha | Para que serve |
|---|---|---|
| Ambiente | Android Studio | Onde o app é escrito, executado e testado no emulador |
| Linguagem | Kotlin | Lógica do app: regras, dados, ações dos botões |
| Telas | XML (Views) | Layout de cada tela |
| Componentes visuais | Material Components | Botões, campos, cartões e barra inferior com visual padronizado |
| Layout responsivo | ConstraintLayout | Posiciona os elementos uns em relação aos outros, e não em posições fixas |
| Listas | RecyclerView | Listas de aulas, alunos, turmas e escolas |
| Navegação | Navigation Component | Troca entre telas, com cada tela sendo um Fragment |
| Ligação XML x Kotlin | ViewBinding | Acessa os elementos do XML no Kotlin com segurança |
| Arquitetura | MVVM | Separa tela (View), lógica da tela (ViewModel) e dados (Repository) |
| Dados | Repositório em memória | Listas em Kotlin com dados de exemplo |

O que é MVVM, de forma simples:
- View (Fragment + XML): mostra os dados e recebe os toques do usuário.
- ViewModel: guarda o estado da tela e decide o que fazer em cada ação.
- Repository: a única classe que conhece os dados. Hoje são listas em memória. Se um dia for usado um banco, só o repositório muda.

Analogia: a View é o garçom, o ViewModel é o cozinheiro e o Repository é a despensa. O garçom não entra na despensa.

Ferramenta de design: Figma.
Versionamento: Git + GitHub, com uma branch por funcionalidade.
Organização das tarefas: um quadro Kanban (GitHub Projects ou Trello) com as colunas A fazer, Fazendo, Teste e Feito.

### 2.2 Modelo de dados (classes Kotlin)

Sem banco, cada entidade vira uma `data class` em Kotlin, e o repositório guarda listas dessas classes.

| Classe | Campos principais | Relação |
|---|---|---|
| Usuario | id, nome, email, perfil (ACADEMICO ou COORDENADOR), ativo | |
| Escola | id, nome, rede (MUNICIPAL ou ESTADUAL), endereco, contato, ativa | Tem várias turmas |
| Turma | id, escolaId, modalidade (CORAL, INSTRUMENTO ou MUSICALIZACAO), etapa (INFANTIL, FUNDAMENTAL ou MEDIO), diaSemana, horaInicio, horaFim, academicoId, ativa | Pertence a uma escola. Tem um acadêmico |
| Aluno | id, nome, turmaId, ativo | Pertence a uma turma |
| Aula | id, turmaId, academicoId, data, status (REALIZADA ou NAO_REALIZADA), conteudo, observacoes, motivo | Pertence a uma turma |
| Presenca | id, aulaId, alunoId, presente | Liga a aula ao aluno |
| Instrumento (F9) | id, tipo, patrimonio, escolaId (vazio = sede), estado (BOM, REPARO ou FORA_DE_USO), responsavelId, saida, devolucao, ativo | Fica numa escola ou na sede. Pode estar com um acadêmico |

Os valores em maiúsculo são `enum class`: um tipo com uma lista fechada de opções, que evita erros de digitação como "coral" e "Coral".

Duração da aula = horaFim - horaInicio da turma. É usada para somar as horas do acadêmico (RN6).

### 2.3 Dados de exemplo
Cenário fictício carregado ao abrir o app:
- 1 coordenador e 8 acadêmicos.
- 5 escolas (3 municipais e 2 estaduais).
- 10 turmas, com as três modalidades e as três etapas.
- Cerca de 25 alunos por turma, com nomes fictícios.
- Algumas aulas já registradas nas últimas semanas, para o histórico e o relatório terem conteúdo na demonstração.

### 2.4 Estrutura do projeto Android

```
app/src/main/
├── java/.../musicanasescolas/
│   ├── data/
│   │   ├── model/        (data classes e enums)
│   │   ├── sample/       (dados de exemplo)
│   │   └── repository/   (repositório em memória)
│   └── ui/
│       ├── perfil/       (seleção de perfil)
│       ├── inicio/       (aulas de hoje)
│       ├── agenda/
│       ├── aula/         (chamada e diário)
│       ├── turmas/       (lista e histórico)
│       ├── cadastros/    (escolas, turmas, alunos, acadêmicos)
│       └── relatorio/
└── res/
    ├── layout/           (XML das telas)
    ├── layout-land/      (variações para paisagem, quando necessário)
    ├── layout-sw600dp/   (variações para tablet, quando necessário)
    ├── navigation/       (mapa de navegação)
    └── values/           (colors.xml, themes.xml, dimens.xml, strings.xml)
```

### 2.5 Divisão de trabalho (sugestão para o grupo)

| Papel | Responsabilidade |
|---|---|
| Design | Fluxo, wireframes e protótipo no Figma, e os arquivos de estilo (colors, themes, dimens) |
| Telas | Layouts XML e Fragments |
| Dados e regras | Modelos, dados de exemplo, repositório, ViewModels e regras de negócio |
| QA | Casos de teste, testes em vários tamanhos de tela e registro de bugs |

Num grupo pequeno, uma pessoa pode acumular papéis. QA deve participar desde a fase 1, revisando os critérios de aceite.

Critério de saída: modelo de dados e dados de exemplo revisados pelo grupo, estrutura do projeto criada e tarefas no quadro.

---

## Fase 3: Fluxo x Design

Objetivo: desenhar o caminho do usuário e depois a aparência das telas.

### 3.1 Mapa de telas

Acadêmico:
```
Seleção de perfil → escolher o acadêmico
 └── Início (aulas de hoje)
      ├── Aula
      │    ├── Chamada
      │    └── Diário (conteúdo, observações ou "não realizada")
      ├── Agenda semanal
      └── Turmas
           └── Histórico da turma
```

Coordenador:
```
Seleção de perfil
 └── Painel (resumo da semana)
      ├── Escolas (lista, cadastro, edição)
      ├── Turmas (lista, cadastro, edição, alunos da turma)
      ├── Acadêmicos (lista, cadastro, edição)
      └── Relatório (filtros e compartilhar)
```

### 3.2 Fluxo principal (o mais usado)

```
Acadêmico abre o app
  → vê "Aulas de hoje"
  → toca na aula
  → faz a chamada (todos presentes, desmarca quem faltou)
  → preenche "O que foi trabalhado"
  → salva
  → volta ao Início com a aula marcada como realizada
```

Meta: no máximo 3 toques entre abrir o app e chegar à chamada.

### 3.3 Diretrizes de design (limpo e minimalista)

| Item | Definição |
|---|---|
| Cor de destaque | #005C6A (azul-petróleo do site do CMP), usada só em botões principais e itens ativos |
| Texto | #333333 para texto principal, #6B6B6B para texto secundário |
| Fundo | #FFFFFF, com cartões em #F5F7F7 e divisores em #EDEDED |
| Estados | Verde discreto para "realizada", cinza para "pendente", vermelho só para erro |
| Fonte | Montserrat nos títulos e a fonte do sistema (Roboto) no corpo |
| Tamanhos de texto | Título 22 a 24 sp, corpo 16 sp, legenda 13 a 14 sp |
| Espaçamento | Grade de 8 dp (8, 16, 24, 32) |
| Áreas de toque | No mínimo 48 dp de altura |
| Componentes | Cartão de aula (MaterialCardView), lista com checkbox, botão principal, campo de texto, seletor de data, barra inferior com até 4 abas (BottomNavigationView) |
| Regra geral | Uma ação principal por tela, sem ícones decorativos, sem sombras fortes |

Unidades do Android:
- dp (density-independent pixel): medida de tamanho que se ajusta à densidade da tela. Usada em margens, larguras e alturas.
- sp (scale-independent pixel): igual ao dp, mas também respeita o tamanho de fonte que o usuário escolheu no celular. Usada só em texto.
- Nunca usar px, porque o tamanho muda de um celular para outro.

### 3.4 Do design para o XML
As decisões de design viram arquivos de recursos. Todas as telas usam esses arquivos, e nenhuma tela define cor ou tamanho "na mão".

| Arquivo | O que guarda | Exemplo |
|---|---|---|
| colors.xml | Paleta | `<color name="primaria">#005C6A</color>` |
| themes.xml | Tema Material do app, com cores e fontes aplicadas a todos os componentes | Botões já saem com a cor primária |
| dimens.xml | Espaçamentos e tamanhos de texto | `<dimen name="espaco_m">16dp</dimen>` |
| strings.xml | Todos os textos das telas | `<string name="titulo_inicio">Aulas de hoje</string>` |
| font/ | Arquivos da Montserrat | |

Vantagem: para mudar a cor do app inteiro, basta mudar uma linha no colors.xml.

### 3.5 Regras de responsividade
| Regra | Como aplicar |
|---|---|
| Layout flexível | ConstraintLayout nas telas, com elementos presos às bordas e entre si, sem posições fixas |
| Larguras | `match_parent` ou `0dp` com restrições, nunca largura fixa em telas inteiras |
| Conteúdo longo | Telas de formulário dentro de ScrollView ou NestedScrollView, para não cortar no modo paisagem |
| Listas | RecyclerView, que se ajusta a qualquer altura |
| Tablet | Em telas largas (sw600dp), limitar a largura do conteúdo ou mostrar a lista de cartões em 2 colunas |
| Paisagem | Testar todas as telas. Criar variação em layout-land só onde a tela ficar ruim |
| Texto | Nunca altura fixa em caixas de texto. Deixar crescer com `wrap_content` |

### 3.6 Etapas do design
1. Fluxo das telas (desenho simples de caixas e setas).
2. Wireframes em preto e branco, só com layout e conteúdo.
3. Mini design system no Figma: cores, fontes e componentes da tabela 3.3.
4. Telas finais com o design system aplicado, desenhadas para celular e com uma versão de tablet das telas principais.
5. Protótipo clicável do fluxo principal e do relatório.

Critério de saída: protótipo clicável do fluxo principal (Início → Chamada → Diário → Salvar) e da tela de relatório.

---

## Fase 4: Validação

Objetivo: confirmar, antes de programar, que o desenho resolve o problema e é fácil de usar.

| Atividade | Como fazer | Resultado esperado |
|---|---|---|
| Teste de usabilidade com colegas | Mostrar o protótipo a 3 a 5 colegas da turma, cada um no papel de acadêmico, e pedir que façam a chamada e registrem a aula sem ajuda. Anotar onde travam e quanto tempo levam | Ninguém trava no fluxo principal, e a chamada leva menos de 1 minuto |
| Teste do perfil coordenador | Um colega no papel de coordenador cadastra uma turma e gera o relatório | Consegue gerar o relatório sem ajuda |
| Validação do relatório por comparação | Comparar os campos do relatório (F8) com os formulários de relatório de extensão pesquisados (UFF, UDESC, UFFS, UFS) | O relatório tem período, atividades, horas por participante e público atendido |
| Revisão do escopo | Conferir a rastreabilidade: cada funcionalidade resolve uma premissa com fonte | Funcionalidades sem premissa saem do MVP |
| Casos de teste | Escrever casos positivos, negativos e de borda para F1 a F8 | Documento de casos de teste pronto antes do código |
| Plano de teste de responsividade | Definir os emuladores: celular pequeno (5"), celular grande (6,7"), tablet (10") e modo paisagem | Lista de dispositivos e telas a conferir em cada um |

Exemplos de casos de borda a cobrir:
- Turma sem alunos cadastrados.
- Chamada de uma data futura.
- Acadêmico tentando acessar uma turma que não é dele.
- Aula editada depois de 7 dias.
- Relatório de um período sem nenhuma aula.
- Aluno desativado no meio do semestre (precisa continuar no histórico).
- Nome de aluno ou escola muito longo (não pode quebrar o layout).
- Girar o celular no meio da chamada (as marcações não podem se perder).

Critério de saída: protótipo ajustado com o retorno dos testes e casos de teste escritos.

---

## Fase 5: Desenvolvimento

Objetivo: construir o MVP em partes pequenas, testando cada uma.

### 5.1 Ordem de construção

| Etapa | Entrega | Depende de |
|---|---|---|
| 1 | Projeto criado no Android Studio, tema e recursos (colors, themes, dimens, strings, fonte), modelos, dados de exemplo e repositório em memória | Fase 2 e 3 |
| 2 | Seleção de perfil e navegação base com a barra inferior (F1) | Etapa 1 |
| 3 | Início e Agenda (F2, F3) | Etapa 2 |
| 4 | Chamada e Diário (F4, F5) | Etapa 3 |
| 5 | Histórico da turma (F6) | Etapa 4 |
| 6 | Cadastros do coordenador (F7) | Etapa 2 |
| 7 | Relatório e compartilhar (F8) | Etapa 4 |
| 7.1 | Instrumentos (F9) e Painel do coordenador: resumo da semana, instrumentos atrasados e alunos com 3 faltas seguidas | Etapas 6 e 7 |
| 8 | Responsividade (paisagem e tablet), ajustes visuais, testes finais e preparação da apresentação | Todas |

A ordem prioriza o fluxo principal do acadêmico. Como os dados de exemplo já trazem escolas, turmas e alunos, a chamada pode ser feita antes de existirem as telas de cadastro.

Ponto técnico importante: os dados ficam no repositório, que deve existir uma única vez enquanto o app está aberto (um objeto único, `object` em Kotlin). Se cada tela criar o seu próprio repositório, uma tela não vê o que a outra salvou.

### 5.2 Como cada etapa é concluída
1. Desenvolver numa branch própria.
2. Testar com os casos da fase 4.
3. Registrar bugs no quadro (título, descrição, passos, resultado esperado).
4. Corrigir e testar de novo.
5. Juntar na branch principal só depois de passar nos testes.

### 5.3 Testes
- Testes manuais com os casos de teste da fase 4, em todas as etapas.
- Testes de responsividade nos emuladores definidos na fase 4, ao fim de cada etapa.
- Testes unitários com JUnit para as regras de negócio (RN3, RN4, RN5, RN6) e para os cálculos do relatório. Como os dados estão em memória, esses testes são simples de escrever.
- Opcional: testes de interface automatizados com Espresso no fluxo principal (Início → Chamada → Diário → Salvar). Bom para praticar automação de QA.

Critério de saída: F1 a F9 funcionando, casos de teste passando e app pronto para a apresentação.

---

## Cronograma sugerido

Datas relativas. Ajustar quando soubermos o prazo de entrega.

| Semana | Fase |
|---|---|
| 1 | Fase 1: aprovação do escopo com o professor. Fase 2: modelo de dados, dados de exemplo e estrutura do projeto |
| 2 | Fase 3: fluxo, wireframes e design system |
| 3 | Fase 3: telas finais e protótipo. Fase 4: testes com usuários e casos de teste |
| 4 | Fase 5: etapas 1 a 3 |
| 5 | Fase 5: etapas 4 a 6 |
| 6 | Fase 5: etapas 7 e 8 e apresentação |

---

## Próximos passos imediatos
1. Confirmar o prazo de entrega e a composição do grupo.
2. Apresentar o escopo e o método (pesquisa documental) ao professor.
3. Começar a fase 3: fluxo das telas e wireframes.
