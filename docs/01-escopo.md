# Escopo: App Música nas Escolas

Versão 3, 30/11/2026. Status: escopo baseado em pesquisa documental, sem entrevistas.

Definições técnicas: app Android nativo em Kotlin, com telas em XML, sem banco de dados (dados em memória).

---

## 1. Visão geral

### Problema
O Música nas Escolas leva aulas de coral, instrumento e musicalização a escolas públicas de Itajaí. As aulas são dadas por acadêmicos de Música da Univali.

Relatos publicados de projetos parecidos e as regras de extensão das universidades mostram quatro dificuldades recorrentes. São as premissas do trabalho:
- P1: organizar a agenda e a ida dos acadêmicos às escolas.
- P2: controlar a frequência e as horas de quem participa.
- P3: dar continuidade ao trabalho quando o acadêmico muda (a bolsa é anual).
- P4: montar os relatórios exigidos pela universidade.

Depois do MVP entrou também a P6, que estava fora do escopo (seção 5):
- P6: saber quantos instrumentos o projeto tem, onde estão, em que estado e onde faltam.

As evidências de cada premissa estão em 00-contexto.md, seção 1.

### Objetivo do app
Um app simples para o acadêmico ver a agenda, fazer a chamada e registrar a aula pelo celular, e para o coordenador acompanhar tudo e gerar o relatório do projeto sem retrabalho.

### Frase de resumo
"Agenda, chamada e diário de aula do Música nas Escolas em um só lugar."

### Inspiração
O portal do Conservatório de Música Popular de Itajaí (CMP): informação organizada, horários publicados por semestre, pedidos e acompanhamento online e identidade visual limpa.

---

## 2. Usuários (perfis)

| Perfil | Quem é | O que precisa |
|---|---|---|
| Acadêmico | Estudante de Música que dá as aulas | Saber onde e quando dá aula, fazer a chamada, registrar a aula |
| Coordenador | Professor responsável pelo projeto | Cadastrar escolas, turmas e acadêmicos, acompanhar as aulas, gerar relatórios |

O perfil "Escola" ficou fora do MVP para manter o app simples. Ver seção 5.

---

## 3. Funcionalidades do MVP

MVP (Produto Mínimo Viável) é a menor versão do app que já resolve o problema principal.

### Rastreabilidade: funcionalidade x premissa
Cada funcionalidade precisa resolver pelo menos uma premissa. Funcionalidade sem premissa não entra no MVP.

| Funcionalidade | Premissa que resolve |
|---|---|
| F1 Seleção de perfil | Base para as demais (cada perfil vê só o que precisa) |
| F2 Início e F3 Agenda | P1 |
| F4 Chamada | P2 |
| F5 Diário de aula | P2, P3 |
| F6 Histórico da turma | P3 |
| F7 Cadastros | P1 (a agenda nasce das turmas cadastradas) |
| F8 Relatório | P2, P4 |
| F9 Instrumentos | P6 |

### F1. Seleção de perfil
- Tela de entrada com duas opções: "Entrar como Acadêmico" e "Entrar como Coordenador".
- Ao escolher Acadêmico, o usuário escolhe qual acadêmico é, a partir da lista dos dados de exemplo.
- O app mostra telas diferentes para cada perfil.
- Não há senha. É uma simulação de login para a demonstração.

### F2. Início (aulas de hoje)
- O acadêmico vê as aulas do dia: escola, turma, modalidade e horário.
- Cada aula tem um botão para abrir a chamada.

### F3. Agenda semanal
- Lista das aulas da semana, agrupadas por dia.
- A agenda é montada a partir das turmas em que o acadêmico está.

### F4. Chamada
- Lista de alunos da turma com a opção presente ou ausente.
- Todos começam como presentes, e o acadêmico desmarca quem faltou. É mais rápido na sala.
- Salvar a chamada.

### F5. Diário de aula
- Na mesma aula: campo de texto "O que foi trabalhado" (obrigatório) e "Observações" (opcional).
- A aula fica registrada como realizada com data, acadêmico e turma.
- Opção de marcar a aula como "Não realizada", com motivo (feriado, escola fechada, etc.).

### F6. Histórico da turma
- Lista das aulas já dadas, com conteúdo e presença.
- Serve para o acadêmico novo saber o que já foi feito.

### F7. Cadastros (somente coordenador)
- Escolas: nome, rede (municipal ou estadual), endereço e contato.
- Turmas: escola, modalidade (Coral, Instrumento ou Musicalização), etapa (Infantil, Fundamental ou Médio), dia da semana, horário e acadêmico responsável.
- Alunos: nome e turma.
- Acadêmicos: nome, e-mail e período no curso.

### F8. Relatório (somente coordenador)
- Filtro por período (data inicial e final) e por escola.
- Mostra aulas realizadas e não realizadas, total de horas por acadêmico, alunos atendidos e frequência média por turma.
- Botão "Compartilhar" que envia o resumo do relatório como texto (por WhatsApp, e-mail, etc.), usando o compartilhamento padrão do Android.

### F9. Instrumentos (somente coordenador, depois do MVP)
- Acervo: tipo, número de patrimônio, local (escola ou sede do projeto) e estado (Bom, Precisa de reparo ou Fora de uso). Desativar em vez de apagar (RN8).
- Com quem está: responsável atual (acadêmico ou escola), data de saída e devolução prevista. O Painel mostra os atrasados.
- Falta por turma: compara os alunos ativos das turmas de Instrumento com os instrumentos em bom estado da escola. Entra no relatório (F8).
- O app mostra a falta, mas não a resolve: serve de dado para pedir doação ou verba.

---

## 4. Regras de negócio

Regras definidas pelo grupo, com base no funcionamento comum de projetos de extensão. Não há fonte oficial do Música nas Escolas para elas.

| # | Regra |
|---|---|
| RN1 | Uma turma pertence a uma escola e tem um acadêmico responsável |
| RN2 | O acadêmico só vê e edita as turmas em que está |
| RN3 | A chamada só pode ser feita no dia da aula ou depois, nunca antes |
| RN4 | Uma aula só conta como realizada se tiver chamada e conteúdo preenchidos |
| RN5 | Aula registrada pode ser editada pelo acadêmico em até 7 dias. Depois disso, só o coordenador edita |
| RN6 | Horas do acadêmico = soma da duração das aulas realizadas |
| RN7 | Só o coordenador cadastra, edita ou desativa escolas, turmas, alunos e acadêmicos |
| RN8 | Nenhum registro é apagado. Cadastros são desativados para manter o histórico |

---

## 5. Fora do escopo (fica para depois)

| Item | Motivo |
|---|---|
| Banco de dados e dados salvos ao fechar o app | Não é necessário para um trabalho acadêmico. O acesso aos dados fica numa classe repositório, para facilitar trocar por um banco depois |
| Login com e-mail e senha | Sem banco não há onde guardar usuários. Substituído pela seleção de perfil |
| Exportar relatório em PDF ou CSV | Substituído pelo compartilhamento em texto |
| Perfil para a escola | Aumenta telas e permissões. Pode vir numa versão 2 |
| Comunicação e avisos para as escolas (P5) | Pouca evidência nas fontes pesquisadas. O WhatsApp já resolve em parte |
| Histórico completo de empréstimos e pedidos de material (P6) | Versão 2. A F9 cobre o acervo, com quem está e a falta por turma. A falta de instrumentos em si o app não resolve: citar como limitação |
| Banco de planos de aula e materiais | Bom para a versão 2, junto com o histórico |
| Notas e avaliação dos alunos | O projeto não é um curso formal como o CMP |
| Fotos das aulas | Envolve imagem de menores (LGPD). Só entra com autorização definida |
| Notificações push | Não é essencial no MVP |

---

## 6. Requisitos não funcionais

| # | Requisito |
|---|---|
| RNF1 | App Android nativo, escrito em Kotlin, com as telas em XML |
| RNF2 | Responsivo: as telas se adaptam a celulares pequenos e grandes, a tablets e ao modo paisagem, sem cortar conteúdo nem sobrepor elementos |
| RNF3 | Design simples, bonito e funcional: poucas cores, uma ação principal por tela, textos curtos, visual consistente entre as telas |
| RNF4 | Desempenho de uso: a chamada de uma turma de 30 alunos leva menos de 1 minuto |
| RNF5 | Acessibilidade básica: contraste adequado, texto do corpo com no mínimo 16 sp, áreas de toque com no mínimo 48 dp |
| RNF6 | Dados de exemplo com nomes fictícios. Alunos com só nome e turma, sem CPF, endereço ou foto |
| RNF7 | Funciona sem internet, já que os dados ficam no próprio app |
| RNF8 | Interface em português |

---

## 7. Critérios de aceite do MVP (resumo)

| Funcionalidade | Critério |
|---|---|
| F1 Seleção de perfil | Ao escolher Acadêmico, vê só as próprias turmas. Ao escolher Coordenador, vê o painel e os cadastros |
| F2 Início | Mostra só as aulas do dia do acadêmico logado. Sem aulas, mostra "Nenhuma aula hoje" |
| F4 Chamada | Salva presença de todos os alunos. Não deixa salvar a chamada de uma data futura |
| F5 Diário | Não salva aula realizada sem o campo "O que foi trabalhado" |
| F7 Cadastros | Acadêmico não acessa as telas de cadastro |
| F8 Relatório | Totais batem com as aulas registradas no período filtrado. O compartilhamento abre o menu do Android com o texto do resumo |
| F9 Instrumentos | Acadêmico não acessa o cadastro. A falta por turma = alunos ativos menos instrumentos em bom estado da escola |
| Responsividade | Todas as telas funcionam sem cortes em celular pequeno, celular grande, tablet e paisagem |

Os casos de teste detalhados (positivos, negativos e de borda) ficam para a fase de validação.

---

## 8. Premissas, riscos e decisões pendentes

### Premissas de funcionamento
- O projeto tem turmas fixas por semestre, com dia e horário definidos.
- Cada turma tem um acadêmico responsável.
- O acadêmico tem celular Android.
- Cenário de exemplo para dados de teste (fictício): 5 escolas, 10 turmas, 8 acadêmicos e cerca de 25 alunos por turma.

### Riscos
| Risco | Impacto | Como reduzir |
|---|---|---|
| As dificuldades reais do projeto serem outras | O app resolve um problema que o projeto não tem | Basear cada funcionalidade em fontes (rastreabilidade) e deixar claro na apresentação que o trabalho usa fontes públicas |
| Fechar o app durante a apresentação | O que foi registrado na demonstração se perde | Não fechar o app durante a demonstração. Ter os dados de exemplo preparados para mostrar todas as telas |
| Telas quebrando em outros tamanhos | Visual ruim na apresentação | Usar ConstraintLayout, medidas em dp e sp, e testar em vários tamanhos no emulador |
| Escopo crescer durante o trabalho | Não entregar no prazo | Respeitar a seção 5. Novas ideias vão para o backlog |

### Limitação do trabalho
- O escopo não foi validado com o Música nas Escolas. Ele se apoia em fontes públicas sobre projetos parecidos e nas regras de extensão de outras universidades.
- Sem banco de dados, os registros feitos no app se perdem quando ele é fechado. O app sempre recomeça com os dados de exemplo.

### Decisões tomadas
| Decisão | Definição |
|---|---|
| Linguagem | Kotlin (exigência do professor) |
| Telas | XML |
| Dados | Em memória, com dados de exemplo fixos no código |
| Login | Seleção de perfil, sem senha |

### Decisões pendentes (dependem do grupo ou do professor)
1. Prazo de entrega do trabalho.
2. Quem está no grupo e quem faz o quê.
