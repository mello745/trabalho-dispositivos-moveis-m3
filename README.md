# Música nas Escolas

> Agenda, chamada e diário de aula do Música nas Escolas em um só lugar.

App Android para o projeto de extensão **Música nas Escolas**. No projeto, acadêmicos do curso de Música da Univali dão aulas de coral, instrumento e musicalização em escolas públicas de Itajaí.
- O **acadêmico** vê a agenda, faz a chamada e registra a aula pelo celular.
- O **coordenador** cadastra escolas, turmas, alunos e instrumentos, acompanha as aulas e gera o relatório do projeto sem retrabalho.

Trabalho da disciplina de Dispositivos Móveis, Univali.

## Equipe

- Gustavo Mello
- Heloisa Born
- Erick Franzman
- Kauan Leal
- Eduardo Fabeni

## Funcionalidades

| | Funcionalidade | Perfil |
|---|---|---|
| F1 | Seleção de perfil (Acadêmico ou Coordenador) | Todos |
| F2 | Início: as aulas de hoje, com status Pendente, Realizada ou Não realizada | Acadêmico |
| F3 | Agenda da semana, agrupada por dia | Acadêmico |
| F4 | Chamada: todos começam presentes, e o acadêmico desmarca quem faltou | Acadêmico |
| F5 | Diário: o que foi trabalhado e observações, ou "Não realizada" com o motivo | Acadêmico |
| F6 | Histórico da turma, da aula mais recente para a mais antiga | Acadêmico |
| F7 | Cadastros de escolas, turmas e alunos, e acadêmicos | Coordenador |
| F8 | Relatório por período e escola: aulas, alunos atendidos, horas por acadêmico e frequência. Pode ser compartilhado como texto | Coordenador |
| F9 | Instrumentos: acervo, empréstimos, devoluções atrasadas e falta de instrumentos por turma | Coordenador |
| — | Painel: resumo da semana, devoluções atrasadas e alunos com 3 faltas seguidas | Coordenador |

**Principais regras de negócio:**
- A chamada só pode ser feita no dia da aula ou depois (RN3).
- Uma aula realizada exige o conteúdo (RN4).
- O acadêmico edita a aula até 7 dias depois; após esse prazo, só o coordenador edita (RN5).
- As horas do acadêmico são a soma da duração das aulas realizadas (RN6).
- Nada é apagado, os cadastros são desativados (RN8).

O app é responsivo. Com 600 dp ou mais de largura (celular deitado ou tablet), as abas vão para uma barra lateral e as telas de Aula e Relatório ficam em duas colunas.

## Como rodar

Requisitos: Android Studio recente e JDK 17 ou mais novo.

1. Clone o repositório numa pasta **sem acento** e **fora do OneDrive**, por exemplo `C:\Projetos`.
   - O Android Gradle Plugin (AGP) recusa caminhos com acento no Windows.
   - A sincronização do OneDrive trava a pasta `build/`.
2. No Android Studio, abra a pasta com **File → Open** e espere o Gradle sync.
3. Escolha um emulador ou celular com Android 8.0 ou mais novo e clique em **Run**.

### Para testar ou apresentar
- Para ver uma aula pendente hoje, entre como **Acadêmico**. Escolha **Ana Beatriz Souza** numa terça-feira ou **Eduarda Costa** numa segunda-feira. A tabela de turmas fica em `DadosExemplo.kt`.
- Para ver o Painel com um instrumento atrasado e o Relatório, entre como **Coordenador**.
- Os dados ficam **só na memória**. Ao fechar o app, tudo volta ao cenário de exemplo, por isso não feche o app durante a apresentação.

## Tecnologias

- Kotlin, com as telas em XML (Views), Material Components 3 e ViewBinding.
- Navigation Component, com uma Activity só e um grafo de navegação por perfil.
- MVVM: ViewModel e SavedStateHandle, para os dados sobreviverem a girar a tela.
- Dados em memória, com um cenário fictício: 8 acadêmicos, 5 escolas, 10 turmas, cerca de 25 alunos por turma e 49 instrumentos.
- JUnit, nos testes das regras de negócio e dos cálculos do relatório.

Versões: AGP 9.5.1, Gradle 9.9.0, compileSdk e targetSdk 37, minSdk 26.

## Estrutura

```
app/src/main/java/br/univali/musicanasescolas
├── data/model        classes e enums (Escola, Turma, Aluno, Aula, Instrumento...)
├── data/sample       dados de exemplo (DadosExemplo.kt)
├── data/repository   Repositorio: o object único com as consultas e o salvamento
└── ui/               perfil, inicio, agenda, aula, turmas, cadastros, relatorio, painel
app/src/main/res/layout-w600dp   telas para celular deitado e tablet
app/src/test                     testes JUnit
docs/                            escopo, planejamento e casos de teste
```

## Testes

No Android Studio, use o painel Gradle e rode `app → Tasks → verification → test`. No terminal, rode este comando:

```
gradlew test
```

São 31 testes JUnit, sobre as regras RN2 a RN8, os cadastros, o relatório, os instrumentos e o painel.

Os casos de teste manuais estão em [`docs/03-casos-de-teste.md`](docs/03-casos-de-teste.md): casos positivos, negativos e de borda, o plano de responsividade e o registro de defeitos. O app foi conferido em celular pequeno, celular grande e tablet, em pé e deitado.

## Documentação

- [`docs/01-escopo.md`](docs/01-escopo.md): o problema, os perfis, as funcionalidades, as regras de negócio e os requisitos.
- [`docs/02-planejamento.md`](docs/02-planejamento.md): as fases, o modelo de dados, o design, as etapas de desenvolvimento e os testes.
- [`docs/03-casos-de-teste.md`](docs/03-casos-de-teste.md): os casos de teste, a responsividade e os defeitos.

## Limitações conhecidas

- Não há banco de dados. Os dados somem ao fechar o app, como decidido no escopo.
- Desativar uma escola ou um acadêmico não passa as turmas dele para outra pessoa. O coordenador precisa editar cada turma.
- Os dados de exemplo são fictícios. Os alunos têm só nome e turma, sem CPF, endereço ou foto.
