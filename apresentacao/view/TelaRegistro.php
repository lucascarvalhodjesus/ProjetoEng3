<?php
session_start();
require '../service/api.php';

if (!isset($_SESSION['usuario'])) {
    header('Location: TelaLogin.php');
    exit;
}

$erro = '';
$sucesso = '';
$numeroLote = trim($_GET['lote'] ?? '');

if (isset($_POST['numeroLote'])) {
    $numeroLote = $_POST['numeroLote'];
    [$status, $resposta] = chamarApi('POST', '/etapa/registrar', [
        'numeroLote' => $numeroLote,
        'descricao' => $_POST['descricao'] ?? '',
        'estacao' => $_POST['estacao'] ?? '',
        'peneira' => $_POST['peneiraEtapa'] ?? '',
        'resultado' => $_POST['resultado'] ?? '',
        'idTulha' => $_POST['tulha'] ?? '',
        'rota' => $_POST['rota'] ?? '',
        'idUsuario' => $_SESSION['usuario']['id'],
    ]);
    if ($status === 200) {
        $sucesso = 'Etapa registrada.';
    } elseif (isset($resposta['mensagem'])) {
        $erro = $resposta['mensagem'] . '.';
    } else {
        $erro = 'Sistema indisponível.';
    }
    $_POST = [];
} elseif ($_SERVER['REQUEST_METHOD'] === 'POST') {
    [$status, $resposta] = chamarApi('POST', '/lote/cadastrar', [
        'numero' => $_POST['numero'] ?? '',
        'numeroOs' => $_POST['numeroOs'] ?? '',
        'cliente' => $_POST['cliente'] ?? '',
        'dataEmissao' => $_POST['dataEmissao'] ?? '',
        'metas' => array_map(
            fn($peneira, $meta) => ['peneira' => $peneira, 'metaDefeitos' => $meta],
            $_POST['peneira'] ?? [],
            $_POST['metaDefeitos'] ?? []
        ),
        'idUsuario' => $_SESSION['usuario']['id'],
    ]);
    if ($status === 200) {
        $sucesso = 'Lote ' . $resposta['numero'] . ' cadastrado em ' . $resposta['dataEntrada'] . '.';
        $_POST = [];
    } elseif (isset($resposta['mensagem'])) {
        $erro = $resposta['mensagem'] . '.';
    } else {
        $erro = 'Sistema indisponível.';
    }
}

$lote = null;
$tulhas = [];
if ($numeroLote !== '') {
    [$status, $lote] = chamarApi('GET', '/lote/buscar?' . http_build_query(['numeroLote' => $numeroLote]));
    if ($status === 200) {
        [, $tulhas] = chamarApi('GET', '/etapa/tulhas');
        [, $timeline] = chamarApi('GET', '/consulta/timeline?' . http_build_query(['numeroLote' => $numeroLote]));
    } else {
        $lote = null;
        $erro = $status === 404 ? 'Lote não encontrado.' : 'Sistema indisponível.';
    }
}

function valor($campo, $indice = null)
{
    $v = $_POST[$campo] ?? '';
    if ($indice !== null) {
        $v = $v[$indice] ?? '';
    }
    return htmlspecialchars($v);
}
?>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Controle de GS - Registro</title>
    <link rel="stylesheet" href="../css/estilo.css">
</head>
<body>
<main class="caixa larga">
    <?php if ($sucesso): ?>
        <p class="sucesso" id="sucesso" role="status"><?= htmlspecialchars($sucesso) ?></p>
    <?php endif; ?>
    <?php if ($erro): ?>
        <p class="erro" id="erro" role="alert"><?= htmlspecialchars($erro) ?></p>
    <?php endif; ?>

    <h1>Cadastro de lote</h1>
    <form method="post" action="TelaRegistro.php">
        <label for="numero">Número do lote</label>
        <input type="text" id="numero" name="numero" maxlength="20" required value="<?= valor('numero') ?>">
        <label for="numeroOs">Número da OS</label>
        <input type="text" id="numeroOs" name="numeroOs" maxlength="20" required value="<?= valor('numeroOs') ?>">
        <label for="cliente">Cliente</label>
        <input type="text" id="cliente" name="cliente" maxlength="100" required value="<?= valor('cliente') ?>">
        <label for="dataEmissao">Data de emissão</label>
        <input type="text" id="dataEmissao" name="dataEmissao" placeholder="dd/mm/aaaa" required value="<?= valor('dataEmissao') ?>">
        <fieldset>
            <legend>Metas de defeitos por peneira</legend>
            <?php for ($i = 0; $i < 3; $i++): ?>
                <div class="linha">
                    <input type="text" id="peneira<?= $i ?>" name="peneira[]" maxlength="20" placeholder="Peneira" aria-label="Peneira <?= $i + 1 ?>" <?= $i === 0 ? 'required' : '' ?> value="<?= valor('peneira', $i) ?>">
                    <input type="text" id="metaDefeitos<?= $i ?>" name="metaDefeitos[]" placeholder="Meta" aria-label="Meta de defeitos <?= $i + 1 ?>" <?= $i === 0 ? 'required' : '' ?> value="<?= valor('metaDefeitos', $i) ?>">
                </div>
            <?php endfor; ?>
        </fieldset>
        <button type="submit" id="cadastrar">Cadastrar</button>
    </form>

    <h1>Registro de etapa</h1>
    <form method="get" action="TelaRegistro.php">
        <label for="buscaLote">Número do lote</label>
        <input type="text" id="buscaLote" name="lote" maxlength="20" required value="<?= htmlspecialchars($numeroLote) ?>">
        <button type="submit" id="buscar">Buscar</button>
    </form>

    <?php if ($lote): ?>
        <h2>Lote <?= htmlspecialchars($lote['numero']) ?></h2>
        <p>OS <?= htmlspecialchars($lote['numeroOs']) ?> - <?= htmlspecialchars($lote['cliente']) ?></p>
        <p>Situação: <strong id="situacao"><?= htmlspecialchars($lote['situacao']) ?></strong></p>
        <p>Retrabalhos: <strong id="retrabalhos"><?= htmlspecialchars($lote['retrabalhos']) ?></strong></p>
        <p>Metas de defeitos:
            <?php foreach ($lote['metas'] as $meta): ?>
                <span class="meta">peneira <?= htmlspecialchars($meta['peneira']) ?> = <?= htmlspecialchars($meta['metaDefeitos']) ?></span>
            <?php endforeach; ?>
        </p>

        <form method="post" action="TelaRegistro.php">
            <input type="hidden" name="numeroLote" value="<?= htmlspecialchars($lote['numero']) ?>">
            <label for="descricao">Etapa</label>
            <input type="text" id="descricao" name="descricao" maxlength="100">
            <label for="estacao">Estação</label>
            <select id="estacao" name="estacao">
                <option value="">Selecione</option>
                <option value="PENEIRAO">Peneirão</option>
                <option value="MESA">Mesa</option>
                <option value="ELETRONICA">Eletrônica</option>
            </select>
            <label for="peneiraEtapa">Peneira</label>
            <select id="peneiraEtapa" name="peneiraEtapa">
                <?php foreach ($lote['metas'] as $meta): ?>
                    <option><?= htmlspecialchars($meta['peneira']) ?></option>
                <?php endforeach; ?>
            </select>
            <label for="tulha">Tulha</label>
            <select id="tulha" name="tulha">
                <option value="">Selecione</option>
                <?php foreach ($tulhas ?? [] as $tulha): ?>
                    <option value="<?= $tulha['id'] ?>"><?= htmlspecialchars($tulha['codigo'] . ' - ' . $tulha['descricao']) ?></option>
                <?php endforeach; ?>
            </select>
            <label for="resultado">Resultado</label>
            <select id="resultado" name="resultado">
                <option value="">Selecione</option>
                <option value="OK">OK</option>
                <option value="REV">REV - reventilar</option>
                <option value="REC">REC - recatar</option>
            </select>
            <label for="rota">Rota de retrabalho</label>
            <input type="text" id="rota" name="rota" maxlength="100">
            <button type="submit" id="registrar">Registrar etapa</button>
        </form>

        <?php require 'timeline.php'; ?>
    <?php endif; ?>

    <a href="inicio.php" id="voltar">Voltar</a>
</main>
</body>
</html>
