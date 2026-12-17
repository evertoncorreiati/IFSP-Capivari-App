<?php
// Endpoint REST único do GastoCerto.
// A operação é escolhida pelo método HTTP da requisição:
//   GET    transacoes.php                  -> lista todas
//   GET    transacoes.php?categoria=Lazer  -> lista filtrando por categoria
//   POST   transacoes.php   (JSON no corpo) -> insere
//   PUT    transacoes.php   (JSON no corpo) -> atualiza (precisa do id)
//   DELETE transacoes.php?id=5             -> exclui

header("Content-Type: application/json; charset=UTF-8");

require_once "conexao.php";

switch ($_SERVER["REQUEST_METHOD"]) {
    case "GET":
        listar($conn);
        break;
    case "POST":
        inserir($conn);
        break;
    case "PUT":
        atualizar($conn);
        break;
    case "DELETE":
        excluir($conn);
        break;
    default:
        responder(405, ["success" => false, "message" => "Método não permitido"]);
}

// ---------- Funções auxiliares ----------

function responder($status, $dados)
{
    http_response_code($status);
    echo json_encode($dados, JSON_UNESCAPED_UNICODE);
    exit;
}

function lerCorpoJson()
{
    $dados = json_decode(file_get_contents("php://input"), true);
    if (!is_array($dados)) {
        responder(400, ["success" => false, "message" => "JSON inválido"]);
    }
    return $dados;
}

function validarTransacao($dados)
{
    $obrigatorios = ["description", "amount", "date", "type", "category", "formaPagamento"];
    foreach ($obrigatorios as $campo) {
        if (!isset($dados[$campo]) || $dados[$campo] === "") {
            responder(400, ["success" => false, "message" => "Campo obrigatório: $campo"]);
        }
    }
    if (!in_array($dados["type"], ["INCOME", "EXPENSE"])) {
        responder(400, ["success" => false, "message" => "Tipo deve ser INCOME ou EXPENSE"]);
    }
    if ((float) $dados["amount"] <= 0) {
        responder(400, ["success" => false, "message" => "Valor deve ser maior que zero"]);
    }
}

// Converte uma linha do banco (snake_case) para o JSON que o app espera.
function linhaParaJson($linha)
{
    return [
        "id" => (int) $linha["id"],
        "description" => $linha["description"],
        "amount" => (float) $linha["amount"],
        "date" => $linha["date"],
        "type" => $linha["type"],
        "category" => $linha["category"],
        "observacao" => $linha["observacao"] ?? "",
        "formaPagamento" => $linha["forma_pagamento"]
    ];
}

// ---------- Operações CRUD ----------

function listar($conn)
{
    $categoria = $_GET["categoria"] ?? "";

    if ($categoria !== "") {
        $stmt = $conn->prepare("SELECT * FROM transacoes WHERE category = ? ORDER BY date DESC");
        $stmt->bind_param("s", $categoria);
    } else {
        $stmt = $conn->prepare("SELECT * FROM transacoes ORDER BY date DESC");
    }

    $stmt->execute();
    $resultado = $stmt->get_result();

    $lista = [];
    while ($linha = $resultado->fetch_assoc()) {
        $lista[] = linhaParaJson($linha);
    }

    responder(200, $lista);
}

function inserir($conn)
{
    $d = lerCorpoJson();
    validarTransacao($d);
    $observacao = $d["observacao"] ?? "";

    $stmt = $conn->prepare(
        "INSERT INTO transacoes (description, amount, date, type, category, observacao, forma_pagamento)
         VALUES (?, ?, ?, ?, ?, ?, ?)"
    );
    $stmt->bind_param(
        "sdsssss",
        $d["description"], $d["amount"], $d["date"], $d["type"],
        $d["category"], $observacao, $d["formaPagamento"]
    );

    if (!$stmt->execute()) {
        responder(500, ["success" => false, "message" => $stmt->error]);
    }

    responder(201, ["success" => true, "message" => "Transação criada", "id" => $conn->insert_id]);
}

function atualizar($conn)
{
    $d = lerCorpoJson();
    if (empty($d["id"])) {
        responder(400, ["success" => false, "message" => "Informe o id para atualizar"]);
    }
    validarTransacao($d);
    $observacao = $d["observacao"] ?? "";

    $stmt = $conn->prepare(
        "UPDATE transacoes
         SET description = ?, amount = ?, date = ?, type = ?, category = ?, observacao = ?, forma_pagamento = ?
         WHERE id = ?"
    );
    $stmt->bind_param(
        "sdsssssi",
        $d["description"], $d["amount"], $d["date"], $d["type"],
        $d["category"], $observacao, $d["formaPagamento"], $d["id"]
    );

    if (!$stmt->execute()) {
        responder(500, ["success" => false, "message" => $stmt->error]);
    }

    responder(200, ["success" => true, "message" => "Transação atualizada", "id" => (int) $d["id"]]);
}

function excluir($conn)
{
    $id = (int) ($_GET["id"] ?? 0);
    if ($id <= 0) {
        responder(400, ["success" => false, "message" => "Informe o id para excluir"]);
    }

    $stmt = $conn->prepare("DELETE FROM transacoes WHERE id = ?");
    $stmt->bind_param("i", $id);
    $stmt->execute();

    if ($stmt->affected_rows === 0) {
        responder(404, ["success" => false, "message" => "Transação não encontrada"]);
    }

    responder(200, ["success" => true, "message" => "Transação excluída", "id" => $id]);
}
