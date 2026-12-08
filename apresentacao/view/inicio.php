<?php
session_start();
if (!isset($_SESSION['usuario'])) {
    header('Location: TelaLogin.php');
    exit;
}
$usuario = $_SESSION['usuario'];
?>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Controle de GS</title>
    <link rel="stylesheet" href="../css/estilo.css">
</head>
<body>
<main class="caixa">
    <h1>Controle de GS</h1>
    <p id="usuario"><?= htmlspecialchars($usuario['nome']) ?></p>
    <a href="TelaRegistro.php" id="registro">Registro de lote e etapa</a>
    <a href="TelaConsulta.php" id="consulta">Consulta de lotes</a>
    <a href="sair.php" id="sair">Sair</a>
</main>
</body>
</html>
