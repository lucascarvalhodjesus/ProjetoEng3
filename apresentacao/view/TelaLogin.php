<?php
session_start();
require '../service/api.php';

$erro = '';
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    [$status, $usuario] = chamarApi('POST', '/autenticacao/login', [
        'login' => $_POST['login'] ?? '',
        'senha' => $_POST['senha'] ?? '',
    ]);
    if ($status === 200) {
        $_SESSION['usuario'] = $usuario;
        header('Location: inicio.php');
        exit;
    }
    $erro = $status === 401 ? 'Login ou senha inválidos.' : 'Sistema indisponível.';
}
?>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Controle de GS - Login</title>
    <link rel="stylesheet" href="../css/estilo.css">
</head>
<body>
<main class="caixa">
    <h1>Controle de GS</h1>
    <form method="post">
        <label for="login">Login</label>
        <input type="text" id="login" name="login" required autofocus>
        <label for="senha">Senha</label>
        <input type="password" id="senha" name="senha" required>
        <button type="submit" id="entrar">Entrar</button>
    </form>
    <?php if ($erro): ?>
        <p class="erro" id="erro" role="alert"><?= htmlspecialchars($erro) ?></p>
    <?php endif; ?>
</main>
</body>
</html>
