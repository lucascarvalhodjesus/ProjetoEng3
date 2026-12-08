<?php
function chamarApi($metodo, $caminho, $dados = [])
{
    $contexto = stream_context_create(['http' => [
        'method' => $metodo,
        'header' => 'Content-Type: application/json',
        'content' => $metodo === 'POST' ? json_encode($dados) : '',
        'ignore_errors' => true,
    ]]);
    $corpo = @file_get_contents('http://127.0.0.1:8080' . $caminho, false, $contexto);
    if ($corpo === false) {
        return [0, null];
    }
    $status = (int) substr($http_response_header[0], 9, 3);
    return [$status, json_decode($corpo, true)];
}
