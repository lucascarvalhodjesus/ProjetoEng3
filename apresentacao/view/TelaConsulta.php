<?php
session_start();
require '../service/api.php';

if (!isset($_SESSION['usuario'])) {
    header('Location: TelaLogin.php');
    exit;
}

$erro = '';
$filtro = trim($_GET['filtro'] ?? '');
$numeroLote = trim($_GET['lote'] ?? '');

$lotes = [];
if ($filtro !== '') {
    [$status, $lotes] = chamarApi('GET', '/consulta/lotes?' . http_build_query(['filtro' => $filtro]));
    if ($status !== 200) {
        $lotes = [];
        $erro = 'Sistema indisponível.';
    } elseif (!$lotes) {
        $erro = 'Nenhum lote encontrado.';
    }
}

$timeline = null;
if ($numeroLote !== '') {
    [$status, $timeline] = chamarApi('GET', '/consulta/timeline?' . http_build_query(['numeroLote' => $numeroLote]));
    if ($status !== 200) {
        $timeline = null;
        $erro = $status === 404 ? 'Lote não encontrado.' : 'Sistema indisponível.';
    }
}

[$status, $andamento] = chamarApi('GET', '/consulta/andamento');
if ($status !== 200) {
    $andamento = [];
    $erro = 'Sistema indisponível.';
}

function tabelaLotes($id, $titulo, $lotes)
{
    ?>
    <table id="<?= $id ?>">
        <caption><?= $titulo ?></caption>
        <thead>
        <tr><th>Lote</th><th>OS</th><th>Cliente</th><th>Entrada</th><th>Situação</th><th></th></tr>
        </thead>
        <tbody>
        <?php foreach ($lotes as $lote): ?>
            <tr>
                <td><?= htmlspecialchars($lote['numero']) ?></td>
                <td><?= htmlspecialchars($lote['numeroOs']) ?></td>
                <td><?= htmlspecialchars($lote['cliente']) ?></td>
                <td><?= htmlspecialchars($lote['dataEntrada']) ?></td>
                <td><?= htmlspecialchars($lote['situacao']) ?></td>
                <td><a href="TelaConsulta.php?<?= htmlspecialchars(http_build_query(['lote' => $lote['numero']])) ?>">Histórico</a></td>
            </tr>
        <?php endforeach; ?>
        </tbody>
    </table>
    <?php
}
?>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Controle de GS - Consulta</title>
    <link rel="stylesheet" href="../css/estilo.css">
</head>
<body>
<main class="caixa larga">
    <h1>Consulta de lotes</h1>
    <form method="get" action="TelaConsulta.php">
        <label for="filtro">Número do lote, número da OS ou data de entrada (dd/mm/aaaa)</label>
        <input type="text" id="filtro" name="filtro" maxlength="20" required value="<?= htmlspecialchars($filtro) ?>">
        <button type="submit" id="consultar">Consultar</button>
    </form>

    <?php if ($erro): ?>
        <p class="erro" id="erro" role="alert"><?= htmlspecialchars($erro) ?></p>
    <?php endif; ?>

    <?php if ($lotes): ?>
        <?php tabelaLotes('lotes', 'Resultado da consulta', $lotes); ?>
    <?php endif; ?>

    <?php if ($timeline !== null): ?>
        <h2>Lote <?= htmlspecialchars($numeroLote) ?></h2>
        <?php require 'timeline.php'; ?>
    <?php endif; ?>

    <?php tabelaLotes('andamento', 'Lotes em andamento', $andamento); ?>

    <a href="inicio.php" id="voltar">Voltar</a>
</main>
</body>
</html>
