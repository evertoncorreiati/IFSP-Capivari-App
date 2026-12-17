# GastoCerto

App Android de controle financeiro que consome uma API REST em PHP com banco MySQL.
Aluno: Everton Correia Silva

## Estrutura da entrega

```
GastoCerto/
├── GastoCertoApp/        Projeto Android (Kotlin + Jetpack Compose)
├── api/                  Backend PHP
│   ├── conexao.php       Conexão com o MySQL
│   └── transacoes.php    Endpoint REST único (GET, POST, PUT, DELETE)
└── database/
    └── gastocerto.sql    CREATE TABLE + INSERTs de teste
```

## Como rodar

**Banco:** abra o XAMPP, ligue Apache e MySQL, entre no phpMyAdmin e importe `database/gastocerto.sql`. Ele cria o banco `gastocerto` e a tabela `transacoes` com 9 registros.

**API:** copie a pasta `api` para `C:\xampp\htdocs\gastocerto\api`. Teste no navegador: `http://localhost/gastocerto/api/transacoes.php`.

**App:** abra a pasta `GastoCertoApp` no Android Studio, espere o Gradle sincronizar e rode no emulador. O app acessa `http://10.0.2.2/gastocerto/api/`, que é o localhost do computador visto pelo emulador.

## Endpoints

| Método | URL | Corpo | Ação |
|---|---|---|---|
| GET | `transacoes.php` | | Lista todas |
| GET | `transacoes.php?categoria=Lazer` | | Lista filtrando por categoria |
| POST | `transacoes.php` | JSON da transação | Insere e devolve o id gerado |
| PUT | `transacoes.php` | JSON com `id` | Atualiza |
| DELETE | `transacoes.php?id=5` | | Exclui (404 se não existir) |

Exemplo de JSON:

```json
{
  "id": 1,
  "description": "Mercado",
  "amount": 120.50,
  "date": "2026-05-20 14:30:00",
  "type": "EXPENSE",
  "category": "Alimentação",
  "observacao": "Compra do mês",
  "formaPagamento": "Crédito"
}
```

## Arquitetura (MVVM + Repository)

```
HomeScreen (Compose)
   │  observa uiState (StateFlow) / chama funções
HomeViewModel
   │  usa a interface TransactionRepository
TransactionRepositoryImpl  ── guarda a lista em MutableStateFlow
   │  converte com TransactionMapper (DTO <-> Domain)
GastoCertoApi (Retrofit + OkHttp com log)
   │  HTTP / JSON
transacoes.php  ──  MySQL (tabela transacoes)
```

**Pacotes do app (`com.everton.gastocerto`):**

`di` tem a injeção de dependências com Koin, separada em `NetworkModule` (OkHttp, log HTTP, Retrofit, API) e `AppModule` (repositório e ViewModel).

`data/remote` tem a interface Retrofit e os DTOs, que espelham o JSON da API.

`data/mapper` converte DTO em modelo de domínio e vice-versa. Por exemplo, `observacao` vira `note`, `formaPagamento` vira `paymentMethod`, `Double` vira `BigDecimal` e o texto da data vira `LocalDateTime`.

`data/repository` faz as chamadas à API e, depois de cada POST, PUT ou DELETE, recarrega a lista. Como a lista fica em um `StateFlow`, a tela se atualiza sozinha.

`domain` tem o modelo `Transaction`, as opções fixas de categoria e pagamento e a interface do repositório.

`ui/home` tem a tela, o `HomeUiState` (lista, filtro, loading e erro) e o `HomeViewModel`, que expõe um `StateFlow<HomeUiState>` e trata erros de rede com try/catch, mostrando uma Snackbar em vez de fechar o app.

**Logs HTTP:** no Logcat, filtre pela tag `GastoCertoHttp` para ver cada requisição e resposta com o corpo JSON.

## Funcionalidade extra: filtro por categoria

Na tela principal há uma linha de chips (Todas, Alimentação, Transporte...). Ao tocar em um chip, o ViewModel guarda a categoria escolhida e pede ao repositório uma nova lista. O Retrofit envia `GET transacoes.php?categoria=...`, e o PHP faz `SELECT ... WHERE category = ?` com prepared statement.

O filtro é feito no servidor, então só chegam ao app os dados necessários. O card de saldo passa a mostrar entradas, saídas e saldo apenas da categoria selecionada. Depois de inserir, editar ou excluir, o repositório recarrega usando o mesmo filtro ativo, e a tela continua coerente.
