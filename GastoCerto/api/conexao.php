<?php
// Conexão com o MySQL usada por todos os endpoints da API.

$host = "localhost";
$usuario = "root";
$senha = "";
$banco = "gastocerto";

mysqli_report(MYSQLI_REPORT_OFF);

$conn = new mysqli($host, $usuario, $senha, $banco);

if ($conn->connect_error) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Erro ao conectar no banco de dados"
    ]);
    exit;
}

// Garante que acentos (Alimentação, Saúde...) cheguem corretos no app.
$conn->set_charset("utf8mb4");
