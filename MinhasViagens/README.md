# Minhas Viagens

Aplicativo Android desenvolvido para o **Projeto Final da disciplina de Programação para Dispositivos Móveis**.

O app organiza viagens planejadas e realizadas: destino, período, orçamento, status, anotações e um checklist do que levar. A tela inicial destaca a próxima viagem com uma contagem regressiva de dias.

## Funcionalidades

- Cadastrar viagens (destino, cidade/país, datas de ida e volta, orçamento, status e notas)
- Listar as viagens em ordem de data, com filtro por status (Planejada, Confirmada, Concluída)
- Destaque da próxima viagem com contagem regressiva
- Visualizar os detalhes de cada viagem (período, duração e orçamento)
- Editar e excluir viagens (com confirmação)
- Checklist "O que levar" por viagem: adicionar, marcar e remover itens, com barra de progresso
- Tema claro e escuro, de acordo com o sistema

## Requisitos atendidos

| Requisito | Implementação |
|---|---|
| Mínimo de 3 telas | `ListaScreen`, `FormularioScreen` (cadastro e edição) e `DetalhesScreen` |
| Navegação entre telas | Navigation Compose (`ui/Navegacao.kt`), com passagem de parâmetro (id) |
| Interface em Jetpack Compose | Todas as telas, com Material 3 |
| Cadastro de informações | `FormularioScreen`, com validação dos campos |
| Exibição em lista | `LazyColumn` com `Card` |
| Persistência local | Room: tabelas `viagens` e `itens_checklist` (chave estrangeira com exclusão em cascata) |
| Componentes visuais | `Card`, `OutlinedTextField`, `Button`, `LazyColumn`, `FilterChip`, `SegmentedButton`, `DatePicker`, `Checkbox`, `LinearProgressIndicator`, `AlertDialog`, `FloatingActionButton` |
| CRUD | Criar, listar, ver detalhes, editar e excluir |

## Tecnologias

- Kotlin
- Jetpack Compose e Material 3
- Navigation Compose
- Room (SQLite) com KSP
- Arquitetura MVVM: ViewModel, Repository, StateFlow e Flow

## Estrutura

```
app/src/main/java/br/com/minhasviagens/
├── MainActivity.kt
├── ViagemViewModel.kt         ViewModel (MVVM)
├── Datas.kt                   Formatação de datas, moeda e contagem regressiva
├── data/
│   ├── Viagem.kt              Entidade e enum de status
│   ├── ItemChecklist.kt       Entidade do checklist
│   ├── ViagemDao.kt           Consultas (CRUD)
│   ├── AppDatabase.kt         Banco Room
│   └── ViagemRepository.kt    Repositório
└── ui/
    ├── Navegacao.kt           Rotas e NavHost
    ├── theme/Theme.kt         Cores, tipografia e formas
    ├── components/            Componentes reutilizáveis
    └── screens/               ListaScreen, FormularioScreen, DetalhesScreen
```

## Como executar

1. No Android Studio, use **File > Open** e selecione esta pasta (a que contém `settings.gradle.kts`).
2. Aguarde a sincronização do Gradle.
3. Conecte o celular via USB com a depuração USB ativada, ou use um emulador.
4. Clique em **Run**.

Requer Android 7.0 (API 24) ou superior.
